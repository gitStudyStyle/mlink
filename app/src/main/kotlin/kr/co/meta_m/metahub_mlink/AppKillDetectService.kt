package kr.co.meta_m.metahub_mlink

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.core.notifications.SessionNotification
import kr.co.meta_m.metahub_mlink.di.ApplicationEntryPoint
import timber.log.Timber

class AppKillDetectService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("AppKillDetectService - onStartCommand (FGS)")
        startForeground(
            SessionNotification.NOTIFICATION_ID,
            SessionNotification.buildSession(this)
        )
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // 사용자가 Recent에서 스와이프하여 앱을 제거할 때 호출됨
        Timber.e("onTaskRemoved - app removed from recent apps")
        updateLoginState(shouldCallApi = true, caller = "onTaskRemoved")
        stopSelf()
    }

    override fun onDestroy() {
        Timber.e("AppKillDetectService - onDestroy")
        // 로컬 저장만 수행 (메인 스레드에서 네트워크 호출하면 ANR 발생)
        // 서버 동기화는 onTaskRemoved() 또는 Splash 안전망에서 처리
        updateLoginState(shouldCallApi = false, caller = "onDestroy")
        super.onDestroy()
    }

    private fun updateLoginState(shouldCallApi: Boolean, caller: String) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                ApplicationEntryPoint::class.java
            )

            runBlocking {
                val loginYn = entryPoint.loginRepository().getMobileLoginYn().first()
                if (loginYn == "Y") {
                    entryPoint.loginRepository().saveMobileLoginYn("N", shouldCallApi = shouldCallApi)
                    Timber.e("mobileLoginYn set to 'N' - triggered by $caller (apiCall=$shouldCallApi)")
                    FileLogger.logToFile(
                        applicationContext,
                        "mobileLoginYn set to 'N' - triggered by $caller (apiCall=$shouldCallApi)"
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to save mobileLoginYn ($caller)")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
