package kr.co.meta_m.metahub_mlink.core.common.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 파일 로깅 유틸리티 클래스
 * 특정 용량을 초과하면 자동으로 새 파일로 로테이션
 * 내부 스토리지에 저장
 */
object FileLogger {
    private const val LOG_DIR_NAME = "call_logs"
    private const val LOG_FILE_PREFIX = "call_event_log"
    private const val LOG_FILE_EXTENSION = ".txt"
    private const val MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024 // 5MB

    /**
     * 로그를 파일에 기록
     * @param context Android Context
     * @param message 기록할 로그 메시지
     */
    suspend fun logToFile(context: Context, message: String) {
        withContext(Dispatchers.IO) {
            try {
                val logDir = getLogDirectory(context)
                val logFile = getCurrentLogFile(logDir)
                
                // 파일 크기 확인 및 로테이션
                val fileToWrite = if (logFile.exists() && logFile.length() >= MAX_FILE_SIZE_BYTES) {
                    rotateLogFile(logDir)
                } else {
                    logFile
                }

                // 로그 메시지 포맷팅 (타임스탬프 추가)
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.KOREA).format(Date())
                val formattedMessage = "[$timestamp] $message\n\n"

                // 파일에 쓰기 (append 모드)
                FileWriter(fileToWrite, true).use { writer ->
                    writer.append(formattedMessage)
                    writer.flush()
                }

                Timber.e(message)

            } catch (e: IOException) {
                // 파일 쓰기 실패 시 무시 (로그는 선택적 기능)
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 로그 디렉토리 가져오기 (내부 스토리지)
     */
    private fun getLogDirectory(context: Context): File {
        val logDir = File(context.filesDir, LOG_DIR_NAME)
        if (!logDir.exists()) {
            logDir.mkdirs()
        }
        return logDir
    }

    /**
     * 현재 로그 파일 가져오기
     */
    private fun getCurrentLogFile(logDir: File): File {
        // 기존 로그 파일 중 가장 최신 파일 찾기
        val existingFiles = logDir.listFiles { file ->
            file.name.startsWith(LOG_FILE_PREFIX) && file.name.endsWith(LOG_FILE_EXTENSION)
        }?.sortedByDescending { it.lastModified() }

        return if (existingFiles.isNullOrEmpty()) {
            // 첫 번째 로그 파일 생성
            File(logDir, "$LOG_FILE_PREFIX${0}$LOG_FILE_EXTENSION")
        } else {
            // 가장 최신 파일 반환
            existingFiles.first()
        }
    }

    /**
     * 로그 파일 로테이션 (새 파일 생성)
     */
    private fun rotateLogFile(logDir: File): File {
        // 기존 파일들의 인덱스 확인
        val existingFiles = logDir.listFiles { file ->
            file.name.startsWith(LOG_FILE_PREFIX) && file.name.endsWith(LOG_FILE_EXTENSION)
        } ?: emptyArray()

        // 최대 인덱스 찾기
        var maxIndex = -1
        existingFiles.forEach { file ->
            val index = extractIndexFromFileName(file.name)
            if (index > maxIndex) {
                maxIndex = index
            }
        }

        // 새 인덱스로 파일 생성
        val newIndex = maxIndex + 1
        return File(logDir, "$LOG_FILE_PREFIX$newIndex$LOG_FILE_EXTENSION")
    }

    /**
     * 파일명에서 인덱스 추출
     * 예: "call_event_log5.txt" -> 5
     */
    private fun extractIndexFromFileName(fileName: String): Int {
        return try {
            val prefixLength = LOG_FILE_PREFIX.length
            val extensionLength = LOG_FILE_EXTENSION.length
            val indexString = fileName.substring(prefixLength, fileName.length - extensionLength)
            indexString.toIntOrNull() ?: 0
        } catch (e: Exception) {
            0
        }
    }

    /**
     * 모든 로그 파일 읽기 (최신순)
     */
    suspend fun readAllLogs(context: Context): String {
        return withContext(Dispatchers.IO) {
            try {
                val logDir = getLogDirectory(context)
                val logFiles = logDir.listFiles { file ->
                    file.name.startsWith(LOG_FILE_PREFIX) && file.name.endsWith(LOG_FILE_EXTENSION)
                }

                val allLogs = StringBuilder()
                logFiles.forEach { file ->
                    file.readText().let { content ->
                        allLogs.append(content)
                    }
                }
                allLogs.toString().ifEmpty { "로그가 없습니다." }
            } catch (e: Exception) {
                "로그를 읽는 중 오류가 발생했습니다: ${e.message}"
            }
        }
    }

    /**
     * 로그 파일 목록 가져오기 (디버깅용)
     */
    fun getLogFiles(context: Context): List<File> {
        val logDir = getLogDirectory(context)
        return logDir.listFiles { file ->
            file.name.startsWith(LOG_FILE_PREFIX) && file.name.endsWith(LOG_FILE_EXTENSION)
        }?.sortedByDescending { it.lastModified() }?.toList() ?: emptyList()
    }

    /**
     * 모든 로그 파일 삭제 (선택적 기능)
     */
    suspend fun clearAllLogs(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val logDir = getLogDirectory(context)
                logDir.listFiles()?.forEach { it.delete() }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

