package kr.co.meta_m.metahub_mlink

import android.content.Intent
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import androidx.core.net.toUri
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.common.result.onFailure
import kr.co.meta_m.metahub_mlink.core.common.result.onSuccess
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.di.ApplicationEntryPoint
import timber.log.Timber

class MlinkFirebaseMessagingService : FirebaseMessagingService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        serviceScope.launch {
            
            // FCM 토큰 저장
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                ApplicationEntryPoint::class.java
            )
            val loginRepository = entryPoint.loginRepository()
            
            loginRepository.saveFCMToken(token)
            
            // FCM 토큰 업데이트 API 호출
            try {
                val loginId = loginRepository.getLoginId().first()
                val projCd = loginRepository.getProjCd().first()
                
                if (loginId.isNotEmpty() && projCd.isNotEmpty()) {
                    // id에서 프로젝트 코드 파싱 (형식: "id@projCd")
                    val actualId = loginId.split("@", limit = 2).first()
                    
                    loginRepository.updateToken(projCd, actualId, token)
                        .onSuccess {

                        }
                        .onFailure { errorMessage, code ->

                        }
                } else {

                }
            } catch (e: Exception) {
                FileLogger.logToFile(
                    this@MlinkFirebaseMessagingService,
                    "Error updating FCM token: ${e.message}"
                )
            }
        }
    }

    /**
     * - RemoteMessage에 data만 있을 경우 Background 에서 이벤트 수신 가능
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // notification
        remoteMessage.notification?.let { notification ->

        }

        // data
        if (remoteMessage.data.isNotEmpty()) {

            remoteMessage.data.forEach {
                Timber.d("Message data = key : ${it.key}, value : ${it.value}")
            }
            remoteMessage.data[FCM_DATA_KEY_EVENT_TYPE]?.let { action ->
                when (action) {
                    FCM_EVENT_TYPE_ANSWER_CALL -> answerIncomingCall()
                    FCM_EVENT_TYPE_ACCEPT_RING -> answerIncomingCall()

                    FCM_EVENT_TYPE_CALL -> {
                        remoteMessage.data[FCM_DATA_KEY_CUSTOMER_TEL_NUMBER]?.filter { it.isDigit() }?.let { number ->
                            actionCall(number)
                        }
                    }

                    FCM_EVENT_TYPE_HANG_UP -> {
                        Timber.e("FCM_EVENT_TYPE_HANG_UP!!!!!!!!!")
                        hangupCall()
                    }

                    FCM_EVENT_TYPE_SEND_MESSAGE -> {
                        remoteMessage.data[FCM_DATA_KEY_CUSTOMER_TEL_NUMBER]?.filter { it.isDigit() }?.let { number ->
                            remoteMessage.data[FCM_DATA_KEY_MESSAGE]?.let { msg ->
                                if (msg.isNotEmpty()) {
                                    sendMessage(
                                        telNumber = number,
                                        message = msg
                                    )
                                } else {
                                    Timber.e("sendMessage failed // message is empty")
                                }
                            }
                        }
                    }
                    else -> {
                        Timber.e("Unknown FCM action: $action")
                    }
                }
            }
        }
    }

    private fun actionCall(telNumber: String) {
        val intent =
            Intent(Intent.ACTION_CALL).apply {
                data = "tel:$telNumber".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        runCatching {
            startActivity(intent)
        }.onFailure { Timber.e(it, "actionCall failed") }
    }

    @Suppress("DEPRECATION", "MissingPermission")
    private fun hangupCall() {
        val telecomManager = getSystemService(TelecomManager::class.java)
        val telephonyManager = getSystemService(TelephonyManager::class.java)

        val isInCall = telecomManager?.isInCall;
        val callState = telephonyManager?.callState;

        val isOngoing =
            (telecomManager?.isInCall == true) ||
                    (telephonyManager?.callState == TelephonyManager.CALL_STATE_OFFHOOK) ||
                    (telephonyManager?.callState == TelephonyManager.CALL_STATE_RINGING)

        if (!isOngoing) {
            return
        }

        val success =
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    telecomManager?.endCall() == true
                } else {
                    endCallLegacy()
                }
            }.getOrDefault(false)

        if (!success) {
            serviceScope.launch {
                FileLogger.logToFile(this@MlinkFirebaseMessagingService, "hangup failed")
            }
        }
    }

    @Suppress("PrivateApi", "SoonBlockedPrivateApi", "MissingPermission", "DEPRECATION")
    private fun endCallLegacy(): Boolean =
        runCatching {
            val tm = getSystemService(TelephonyManager::class.java) ?: return false
            val getITel =
                TelephonyManager::class.java
                    .getDeclaredMethod("getITelephony")
                    .apply { isAccessible = true }
            val iTelephony = getITel.invoke(tm)
            val clazz = Class.forName("com.android.internal.telephony.ITelephony")
            val end = clazz.getMethod("endCall")
            (end.invoke(iTelephony) as? Boolean) == true
        }.onFailure {
            Timber.e(it, "endCallLegacy failed")
        }.getOrDefault(false)

    @Suppress("DEPRECATION", "MissingPermission")
    private fun answerIncomingCall() {
        val telephonyManager = getSystemService(TelephonyManager::class.java)
        val isRinging = telephonyManager?.callState == TelephonyManager.CALL_STATE_RINGING
        if (!isRinging) {
            Timber.d("No ringing call to answer.")
            return
        }

        val telecomManager = getSystemService(TelecomManager::class.java)
        runCatching {
            telecomManager.acceptRingingCall()
        }.onFailure {
            Timber.e(it, "acceptRingingCall failed")
        }
    }

    @Suppress("DEPRECATION")
    private fun sendMessage(
        telNumber: String,
        message: String
    ) {
        val smsManager =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                SmsManager.getDefault()
            }

        runCatching {
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(telNumber, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(telNumber, null, message, null, null)
            }
        }.onFailure { Timber.e(it, "sendMessage failed") }
    }

    private companion object {
        private const val FCM_DATA_KEY_EVENT_TYPE = "evtType"
        private const val FCM_DATA_KEY_CUSTOMER_TEL_NUMBER = "custTelNo"
        private const val FCM_DATA_KEY_MY_TEL_NUMBER = "myTellNo"
        private const val FCM_DATA_KEY_MESSAGE_TYPE = "msgType"
        private const val FCM_DATA_KEY_MESSAGE = "msg"

        private const val FCM_EVENT_TYPE_CALL = "dial"
        private const val FCM_EVENT_TYPE_ANSWER_CALL = "answer"
        private const val FCM_EVENT_TYPE_ACCEPT_RING = "acceptring"

        private const val FCM_EVENT_TYPE_HANG_UP = "hangup"
        private const val FCM_EVENT_TYPE_SEND_MESSAGE = "sendMsg"
    }
}