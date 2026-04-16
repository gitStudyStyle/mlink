package kr.co.meta_m.metahub_mlink.worker

import android.annotation.SuppressLint
import android.content.Context
import android.provider.CallLog
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kr.co.meta_m.metahub_mlink.core.common.Constants
import kr.co.meta_m.metahub_mlink.core.data.repository.CallProcessRepository
import kr.co.meta_m.metahub_mlink.di.ReceiverEntryPoint
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.receiver.CallDirection
import kr.co.meta_m.metahub_mlink.ui.CallOverlay
import timber.log.Timber
import kotlinx.coroutines.runBlocking


class CallEventWorker @AssistedInject constructor(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    private fun getCallProcessRepository(): CallProcessRepository {
        val entryPointAccessor = EntryPointAccessors.fromApplication(applicationContext, ReceiverEntryPoint::class.java)
        return entryPointAccessor.callProcessRepository()
    }

    override suspend fun doWork(): Result {
        val action = inputData.getString(KEY_ACTION).orEmpty()
        val number = inputData.getString(KEY_NUMBER).orEmpty()
        val direction = inputData.getString(KEY_DIRECTION).orEmpty()

        // NonCancellable: Worker가 OS에 의해 중지되어도 통화 처리 로직이 끝까지 실행되도록 보장
        // 특정 기종(공격적 전력 관리)에서 Worker 코루틴이 취소되어
        // networkAwareQueue.execute()의 await()가 CancellationException을 throw하는 문제 방지
        withContext(NonCancellable) {
            when (action) {
                ACTION_INBOUND_RINGING -> {
                    val res =
                        getCallProcessRepository().inboundRinging(
                            customerTelNumber = number,
                            myTelNumber = getMyPhoneNumber()
                        )
                    res.customerName?.let { name ->
                        if (name != Constants.NOT_AVAILABLE && getCallProcessRepository().isPopUpEnabled()) {
                            withContext(Dispatchers.Main) {
                                CallOverlay.show(applicationContext, name, number)
                            }
                        }
                    }
                }

                ACTION_INBOUND_OFFHOOK -> {
                    getCallProcessRepository().inboundOffhook(
                        customerTelNumber = number,
                        myTelNumber = getMyPhoneNumber()
                    )
                }

                ACTION_OUTBOUND_OFFHOOK -> {
                    val outNum = number.ifBlank { "Unknown" }

                    val res =
                        getCallProcessRepository().outboundOffhook(
                            customerTelNumber = outNum,
                            myTelNumber = getMyPhoneNumber()
                        )
                    res.customerName?.let { name ->
                        if (name != Constants.NOT_AVAILABLE && getCallProcessRepository().isPopUpEnabled()) {
                            withContext(Dispatchers.Main) {
                                CallOverlay.show(applicationContext, name, outNum)
                            }
                        }
                    }
                }

                ACTION_CALL_IDLE -> {
                    withContext(Dispatchers.Main) {
                        CallOverlay.hide(applicationContext)
                    }
                    var finalNumber =
                        if (direction == CallDirection.Outbound.name) {
                            val out = number.ifBlank { getLastOutgoingNumber() }
                            out
                        } else {
                            number
                        }

                    finalNumber = finalNumber.ifBlank { "Unknown" }

                    getCallProcessRepository().onIdleFinalize(
                        myTelNumber = getMyPhoneNumber(),
                        direction = direction,
                        customerTelNumber = finalNumber
                    )
                }
            }
        }
        return Result.success()
    }

    private suspend fun getLastOutgoingNumber(windowMs: Long = 3 * 60 * 60_000): String =
        runCatching {
            delay(2000)
            val contentResolver = applicationContext.contentResolver
            val now = System.currentTimeMillis()
            val cursor =
                contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.TYPE, CallLog.Calls.DATE),
                    "${CallLog.Calls.TYPE}=? AND ${CallLog.Calls.DATE}>=?",
                    arrayOf(CallLog.Calls.OUTGOING_TYPE.toString(), (now - windowMs).toString()),
                    "${CallLog.Calls.DATE} DESC"
                )
            cursor?.use {
                if (it.moveToFirst()) {
                    it
                        .getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                        ?.filter { ch -> ch.isDigit() }
                        .orEmpty()
                } else {
                    ""
                }
            } ?: ""
        }.getOrDefault("")

    @SuppressLint("MissingPermission", "HardwareIds")
    private fun getMyPhoneNumber(): String =
        runCatching {
            val telephonyManager =
                applicationContext.getSystemService(Context.TELEPHONY_SERVICE) as android.telephony.TelephonyManager
            val digits = telephonyManager.line1Number.orEmpty().filter { it.isDigit() }
            if (digits.startsWith("82") && digits.length > 2) {
                val national = digits.drop(2)
                if (national.startsWith("0")) national else "0$national"
            } else {
                digits
            }
        }.getOrDefault("")

    companion object {
        const val KEY_ACTION = "action"
        const val KEY_NUMBER = "number"
        const val KEY_DIRECTION = "direction"

        const val ACTION_INBOUND_RINGING = "INBOUND_RINGING"
        const val ACTION_INBOUND_OFFHOOK = "INBOUND_OFFHOOK"
        const val ACTION_OUTBOUND_OFFHOOK = "OUTBOUND_OFFHOOK"
        const val ACTION_CALL_IDLE = "CALL_IDLE"
    }
}
