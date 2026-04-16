package kr.co.meta_m.metahub_mlink.core.network.retry

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkMonitor @Inject constructor(
    context: Context
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val appContext: Context = context

    // 콜백 기반 상태 추적 (race condition 방지). 초기값은 실제 연결 상태로 설정.
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private fun queryCurrentConnectivity(): Boolean {
        try {
            val network = connectivityManager.activeNetwork ?: return false
            val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
            
            // 네트워크 능력 확인: 인터넷 접근 가능하고 실제로 검증됨
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            
            // 추가 확인: 연결된 네트워크 타입 확인
            val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || 
                              caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                              caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            
            val result = hasInternet && isValidated && hasTransport
            
            runBlocking {
                FileLogger.logToFile(appContext, "[NetworkMonitor] queryCurrentConnectivity: hasInternet=$hasInternet, isValidated=$isValidated, hasTransport=$hasTransport, result=$result")
            }
            
            return result
        } catch (e: Exception) {
            runBlocking {
                FileLogger.logToFile(appContext, "[NetworkMonitor] queryCurrentConnectivity exception: ${e.message}")
            }
            return false
        }
    }

    val networkAvailable: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                runBlocking {
                    FileLogger.logToFile(appContext, "[NetworkMonitor] Network available")
                }
                _isConnected.value = true
                trySend(true) 
            }

            override fun onLost(network: Network) {
                // onLost는 특정 네트워크가 끊긴 것이므로, 다른 네트워크가 있는지 확인
                // 약간의 지연을 두고 확인 (시스템이 상태를 업데이트할 시간 제공)
                runBlocking {
                    kotlinx.coroutines.delay(500) // 0.5초 대기
                    val otherConnectivity = queryCurrentConnectivity()
                    FileLogger.logToFile(appContext, "[NetworkMonitor] Network lost, otherConnectivity: $otherConnectivity")
                    _isConnected.value = otherConnectivity
                    if(!otherConnectivity) {
                        trySend(false)
                    }
                }
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val isConnected = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                _isConnected.value = isConnected
                if(!isConnected) {
                    runBlocking {
                        FileLogger.logToFile(appContext, "[NetworkMonitor] onCapabilitiesChanged isConnected: $isConnected")
                    }
                }
                trySend(isConnected)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        // 초기 상태: 콜백 호출 전에도 실제 연결 상태로 설정 (안 하면 기본 true라서 onAvailable 로그 없이 processQueue 실행됨)
        val initial = queryCurrentConnectivity()
        _isConnected.value = initial
        trySend(initial)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    /**
     * 현재 연결 상태 반환 (콜백 기반 상태 사용)
     */
    fun isCurrentlyConnected(): Boolean = _isConnected.value
}

