package kr.co.meta_m.metahub_mlink.core.network.retry

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.LinkedList
import java.util.Queue
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 네트워크 인식 순서 보장 큐
 * 
 * - 네트워크 끊기면 대기, 복구되면 순서대로 실행
 * - FIFO 순서 보장
 * - 앱 살아있는 동안만 유지 (메모리 기반)
 */
@Singleton
class NetworkAwareQueue @Inject constructor(
    @ApplicationContext private val context: Context,
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope
) {
    private val queue: Queue<QueuedTask> = LinkedList()
    private val mutex = Mutex()
    
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()
    
    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()
    
    // 큐 처리 중복 방지
    private val processingMutex = Mutex()

    init {
        // 네트워크 복구 시 큐 처리 시작 (debounce 적용으로 불안정한 신호 무시)
        scope.launch {
            @OptIn(kotlinx.coroutines.FlowPreview::class)
            networkMonitor.networkAvailable
                .debounce(NETWORK_STABILIZATION_DELAY_MS) // 네트워크 상태가 안정될 때까지 대기
                .filter { it }
                .collect {
                    FileLogger.logToFile(context, "[NetworkAwareQueue] Network stabilized, processing queue...")
                    delay(DNS_REFRESH_DELAY_MS) // DNS 캐시 갱신 대기
                    processQueueSafe()
                }
        }
    }

    /**
     * 작업을 큐에 추가하고 즉시 실행 시도
     * 네트워크 에러 시 자동으로 큐에 남아서 복구 시 재시도
     */
    @Suppress("UNCHECKED_CAST")
    suspend fun <T> execute(
        taskId: String,
        block: suspend () -> T
    ): Result<T> {
        val task = QueuedTask(taskId) {
            block() as Any
        }
        
        mutex.withLock {
            queue.add(task)
            updatePendingCount()
        }
        
        FileLogger.logToFile(context, "[execute] Task enqueued: $taskId. Queue size: ${queue.size}")
        
        // 백그라운드에서 큐 처리 시작
        scope.launch { processQueueSafe() }
        
        // 결과 대기 (누가 처리하든 결과를 받음)
        return task.deferred.await() as Result<T>
    }

    /**
     * fire-and-forget 방식으로 작업 추가
     * 결과를 기다리지 않고 바로 리턴
     */
    suspend fun enqueue(
        taskId: String,
        block: suspend () -> Unit
    ) {
        val task = QueuedTask(taskId) { block() }
        
        mutex.withLock {
            queue.add(task)
            updatePendingCount()
        }
        
        FileLogger.logToFile(context, "[enqueue] Task enqueued (fire-and-forget): $taskId. Queue size: ${queue.size}")
        
        // 백그라운드에서 처리 (중복 실행 방지)
        scope.launch { processQueueSafe() }
    }

    /**
     * 네트워크 복구될 때까지 대기 (안정화 포함)
     */
    private suspend fun waitForNetworkRecovery() {
        // 이미 연결되어 있으면 바로 리턴 (하지만 안정화 대기는 함)
        if (!networkMonitor.isCurrentlyConnected()) {
            FileLogger.logToFile(context, "[waitForNetworkRecovery] Waiting for network signal...")
            networkMonitor.networkAvailable
                .filter { it }
                .first()
        }
        
        // 네트워크 안정화 대기 (debounce 역할)
        FileLogger.logToFile(context, "[waitForNetworkRecovery] Network signal received, waiting for stabilization...")
        delay(NETWORK_STABILIZATION_DELAY_MS)
        
        // 안정화 후 다시 확인 - 아직도 연결 안되면 재대기
        if (!networkMonitor.isCurrentlyConnected()) {
            FileLogger.logToFile(context, "[waitForNetworkRecovery] Still not connected after stabilization, waiting again...")
            waitForNetworkRecovery() // 재귀 호출
        }
    }

    /**
     * 중복 실행 방지된 큐 처리
     */
    private suspend fun processQueueSafe() {
        // 이미 처리 중이면 스킵
        if (!processingMutex.tryLock()) {
            return
        }
        
        try {
            processQueue()
        } finally {
            processingMutex.unlock()
        }
    }

    private suspend fun processQueue() {
        while (true) {
            val task = mutex.withLock { queue.peek() } ?: break
            
            // 이미 완료된 task면 스킵 (다른 곳에서 처리됨)
            if (task.deferred.isCompleted) {
                mutex.withLock {
                    queue.poll()
                    updatePendingCount()
                }
                continue
            }
            
            if (!networkMonitor.isCurrentlyConnected()) {
                FileLogger.logToFile(context, "[processQueue] Network unavailable, waiting for recovery...")
                // Mutex 해제하고 네트워크 복구 대기
                processingMutex.unlock()
                waitForNetworkRecovery()
                processingMutex.lock()
                FileLogger.logToFile(context, "[processQueue] Network recovered, continuing...")
                continue
            }
            
            _isProcessing.value = true
            
            try {
                FileLogger.logToFile(context, "[processQueue] Executing task: taskId=${task.id}")
                val result = task.block()

                // ApiResponse.Exception(네트워크 예외)인 경우 → 네트워크 오류로 간주하고 재시도
                val networkException = (result as? ApiResponse.Exception<*>)?.e?.takeIf {
                    it is UnknownHostException || it is ConnectException
                }

                if (networkException != null) {
                    val errorType = networkException::class.simpleName
                    val errorMsg = networkException.message ?: "no message"
                    FileLogger.logToFile(context, "[processQueue] task: ${task.id}, error: $errorType - $errorMsg, waiting for recovery...")
                    // Mutex 해제하고 네트워크 복구 대기
                    processingMutex.unlock()
                    waitForNetworkRecovery()
                    processingMutex.lock()
                    FileLogger.logToFile(context, "[processQueue] Network recovered, retrying task: ${task.id}")
                    continue
                }

                // 성공 - 결과 전달 및 큐에서 제거
                FileLogger.logToFile(context, "[processQueue] Task completed: ${task.id}")
                task.deferred.complete(Result.success(result))
                mutex.withLock {
                    queue.poll()
                    updatePendingCount()
                }

                
            } catch (e: UnknownHostException) {
                FileLogger.logToFile(context, "[processQueue] Network error (UnknownHostException) on task ${task.id}, waiting for recovery...")
                // Mutex 해제하고 네트워크 복구 대기
                processingMutex.unlock()
                waitForNetworkRecovery()
                processingMutex.lock()
                FileLogger.logToFile(context, "[processQueue] Network recovered, retrying task: ${task.id}")
                // while 루프 계속 - 같은 task 재시도
                continue
                
            } catch (e: ConnectException) {
                FileLogger.logToFile(context, "[processQueue] Network error (ConnectException) on task ${task.id}, waiting for recovery...")
                // Mutex 해제하고 네트워크 복구 대기
                processingMutex.unlock()
                waitForNetworkRecovery()
                processingMutex.lock()
                FileLogger.logToFile(context, "[processQueue] Network recovered, retrying task: ${task.id}")
                // while 루프 계속 - 같은 task 재시도
                continue
                
            } catch (e: Exception) {
                // 기타 에러 - 결과 전달 및 큐에서 제거
                FileLogger.logToFile(context, "[processQueue] Task failed: ${task.id} - ${e.message}")
                task.deferred.complete(Result.failure(e))
                mutex.withLock {
                    queue.poll()
                    updatePendingCount()
                }
            }
        }
        
        _isProcessing.value = false
    }

    private fun updatePendingCount() {
        _pendingCount.value = queue.size
    }

    /**
     * 큐 비우기
     */
    suspend fun clear() {
        mutex.withLock {
            queue.clear()
            updatePendingCount()
        }
        FileLogger.logToFile(context, "[NetworkAwareQueue] Queue cleared")
    }

    /**
     * 특정 전화번호와 관련된 beforeCallProcess 작업이 큐에 있는지 확인
     */
    suspend fun hasBeforeCallProcessTask(startWith: String): Boolean {
        return mutex.withLock {
            queue.any { task ->
                task.id.contains(startWith)
            }
        }
    }

    private class QueuedTask(
        val id: String,
        val deferred: CompletableDeferred<Result<Any>> = CompletableDeferred(),
        val block: suspend () -> Any
    )

    companion object {
        private const val DNS_REFRESH_DELAY_MS = 1000L
        private const val NETWORK_STABILIZATION_DELAY_MS = 2000L // 네트워크 안정화 대기
    }
}

/**
 * 네트워크 사용 불가 예외
 * 작업이 큐에 등록되었고, 네트워크 복구 시 자동 재시도됨
 */
class NetworkUnavailableException(message: String) : Exception(message)
