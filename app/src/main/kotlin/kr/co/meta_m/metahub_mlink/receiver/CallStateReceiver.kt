package kr.co.meta_m.metahub_mlink.receiver

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.worker.CallEventWorker
import kr.co.meta_m.metahub_mlink.worker.CallEventWorker.Companion.KEY_ACTION
import kr.co.meta_m.metahub_mlink.worker.CallEventWorker.Companion.KEY_DIRECTION
import kr.co.meta_m.metahub_mlink.worker.CallEventWorker.Companion.KEY_NUMBER
import kotlin.concurrent.Volatile

class CallStateReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context?,
        intent: Intent?
    ) {
        if (context == null || intent == null) return
        if (TelephonyManager.ACTION_PHONE_STATE_CHANGED != intent.action) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return

        val previousState = lastCallState
        val currentState = state

        // 전화 수신/발신 판단
        if (previousState == TelephonyManager.EXTRA_STATE_IDLE &&
            currentState == TelephonyManager.EXTRA_STATE_RINGING
        ) {
            lastCallDirection = CallDirection.Inbound
        } else if (previousState == TelephonyManager.EXTRA_STATE_IDLE &&
            currentState == TelephonyManager.EXTRA_STATE_OFFHOOK
        ) {
            lastCallDirection = CallDirection.Outbound
        }
        val hasPermission = hasPermission(context)
        val customerNumber =
            if (hasPermission) {
                intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: ""
            } else {
                ""
            }

        when (currentState) {
            TelephonyManager.EXTRA_STATE_RINGING -> {
                lastIncomingNumber = customerNumber.ifBlank { lastIncomingNumber }

                if(customerNumber.isNotBlank()){

                    enqueueCallWorker(
                        context = context,
                        action = CallEventWorker.ACTION_INBOUND_RINGING,
                        number = customerNumber
                    )
                }
            }

            TelephonyManager.EXTRA_STATE_OFFHOOK -> {

                if (lastCallDirection == CallDirection.Inbound) {

                    if (currentState == previousState) return // 중복호출 방지

                    enqueueCallWorker(
                        context = context,
                        action = CallEventWorker.ACTION_INBOUND_OFFHOOK,
                        number = lastIncomingNumber.orEmpty()
                    )

                } else if (lastCallDirection == CallDirection.Outbound) {

                    lastOutBoundNumber = customerNumber.ifBlank { lastOutBoundNumber }

                    enqueueCallWorker(
                        context = context,
                        action = CallEventWorker.ACTION_OUTBOUND_OFFHOOK,
                        number = lastOutBoundNumber.orEmpty()
                    )
                }
            }

            TelephonyManager.EXTRA_STATE_IDLE -> {
                val number = when (lastCallDirection) {
                    CallDirection.Inbound -> lastIncomingNumber.orEmpty()
                    CallDirection.Outbound -> lastOutBoundNumber.orEmpty()
                    else -> ""
                }

                enqueueCallWorker(
                    context = context,
                    action = CallEventWorker.ACTION_CALL_IDLE,
                    number = number,
                    direction = lastCallDirection.name
                )

                lastCallDirection = CallDirection.Unknown
                lastIncomingNumber = null
                lastOutBoundNumber = null
            }
        }

        lastCallState = currentState
    }

    private fun enqueueCallWorker(
        context: Context,
        action: String,
        number: String,
        direction: String = ""
    ) {
        val work =
            OneTimeWorkRequestBuilder<CallEventWorker>()
                .setInputData(
                    workDataOf(
                        KEY_ACTION to action,
                        KEY_NUMBER to number,
                        KEY_DIRECTION to direction
                    )
                ).build()
        WorkManager.getInstance(context).enqueue(work)
    }

    private fun hasPermission(context: Context): Boolean =
        hasPermission(context, Manifest.permission.READ_CALL_LOG) ||
                (
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.P &&
                                hasPermission(
                                    context,
                                    Manifest.permission.READ_PHONE_STATE
                                )
                        )

    private fun hasPermission(
        ctx: Context,
        perm: String
    ): Boolean = ContextCompat.checkSelfPermission(ctx, perm) == android.content.pm.PackageManager.PERMISSION_GRANTED

    companion object {
        @Volatile
        private var lastCallState: String = TelephonyManager.EXTRA_STATE_IDLE

        @Volatile
        private var lastCallDirection: CallDirection = CallDirection.Unknown

        @Volatile
        private var lastIncomingNumber: String? = null

        @Volatile
        private var lastOutBoundNumber: String? = null
    }
}
