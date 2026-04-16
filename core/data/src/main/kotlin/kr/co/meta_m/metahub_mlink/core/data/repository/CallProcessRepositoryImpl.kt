package kr.co.meta_m.metahub_mlink.core.data.repository

import android.content.Context
import android.provider.CallLog
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.core.data.datasource.RecordingsLocalDataSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.database.datasource.PendingUploadLocalDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.callprocess.InboundResult
import kr.co.meta_m.metahub_mlink.core.model.callprocess.OutboundResult
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallProcessNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.CustomerNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.FileNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.toDomain
import kr.co.meta_m.metahub_mlink.core.network.retry.NetworkAwareQueue
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

class CallProcessRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val callProcessNetworkDataSource: CallProcessNetworkDataSource,
    private val customerNetworkDataSource: CustomerNetworkDataSource,
    private val recordingsLocalDataSource: RecordingsLocalDataSource,
    private val pendingLocal: PendingUploadLocalDataSource,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource,
    private val fileNetworkDataSource: FileNetworkDataSource,
    private val networkAwareQueue: NetworkAwareQueue
) : CallProcessRepository {
    private val uidByPhone = ConcurrentHashMap<String, String>()
    private val connectedByPhone = ConcurrentHashMap<String, Boolean>()
    private val idxByPhone = ConcurrentHashMap<String, String>()

    @Volatile
    private var lastPhone: String = ""

    @Volatile
    private var lastType: String = "Inbound"

    override suspend fun inboundRinging(
        customerTelNumber: String,
        myTelNumber: String
    ): InboundResult {
        lastPhone = customerTelNumber
        lastType = "Inbound"
        val userCd = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        if (userCd.isBlank()) return InboundResult(null)
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()

        // stateCheck - 네트워크 복구 시 자동 재시도
        val stateCheckTaskId = "IB_RING_BF_SC_${customerTelNumber}"
        val stateCheckResult = networkAwareQueue.execute(taskId = stateCheckTaskId) {
            callProcessNetworkDataSource.callStateCheck(projCd, userCd, "bfProcess Inbound Ring")
        }
        
        
        val stateCheck = stateCheckResult.getOrNull()?.let { response ->
            when (response) {
                is ApiResponse.Success -> response.data.data.toDomain()
                is ApiResponse.Error -> null
                is ApiResponse.Exception -> null
            }
        }

        FileLogger.logToFile(context, "stateCheck: ${stateCheck.toString()}")
        if (stateCheck == null || !stateCheck.state || !stateCheck.agentState) {
            return InboundResult(null)
        }

        return coroutineScope {
            val now = nowString()
            val idx = newIdx().also { idxByPhone[customerTelNumber] = it }
            
            // beforeCallProcess - 네트워크 복구 시 자동 재시도
            val bfResult = networkAwareQueue.execute(
                taskId = "IB_RING_BF_${customerTelNumber}"
            ) {
                callProcessNetworkDataSource.beforeCallProcess(
                    projCd = projCd,
                    userCd = userCd,
                    myTelNo = myTelNumber,
                    custTelNo = customerTelNumber,
                    idx = idx,
                    type = "Inbound",
                    state = "Ring",
                    createdAt = now
                )
            }
            
            // fetchCustomerList - 네트워크 복구 시 자동 재시도
            val customerResult = networkAwareQueue.execute(
                taskId = "IB_RING_BF_CL_${customerTelNumber}"
            ) {
                customerNetworkDataSource.fetchCustomerList(
                    projCd = projCd,
                    loginUserId = userCd,
                    name = "",
                    phone = customerTelNumber,
                    pageNo = "0"
                )
            }

            bfResult.getOrNull()?.let { bfRes ->
                when (bfRes) {
                    is ApiResponse.Success -> {
                        val uid = bfRes.data.data.toDomain()
                        uidByPhone[customerTelNumber] = uid
                        connectedByPhone[customerTelNumber] = true
                    }
                    is ApiResponse.Error -> {
                        connectedByPhone[customerTelNumber] = false
                        FileLogger.logToFile(context, "[inboundRinging] beforeCallProcess Error - code: ${bfRes.code}, message: ${bfRes.message}, customerTelNumber: $customerTelNumber")
                    }
                    is ApiResponse.Exception -> {
                        connectedByPhone[customerTelNumber] = false
                        FileLogger.logToFile(context, "[inboundRinging] beforeCallProcess Exception - ${bfRes.e.message}, customerTelNumber: $customerTelNumber")
                    }
                }
            }
            
            val name = customerResult.getOrNull()?.let { cr ->
                when (cr) {
                    is ApiResponse.Success ->
                        cr.data.data
                            .toDomain()
                            .customerInfoList
                            .firstOrNull()
                            ?.customerName
                    else -> null
                }
            }
            InboundResult(customerName = name)
        }
    }

    override suspend fun inboundOffhook(
        customerTelNumber: String,
        myTelNumber: String
    ) {
        lastPhone = customerTelNumber
        lastType = "Inbound"
        val userCd = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        if (userCd.isBlank()) return
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()

        // IB_RING_BF_ 관련 큐가 존재하면 완료될 때까지 대기
        if (networkAwareQueue.hasBeforeCallProcessTask("IB_RING_BF_")) {
            FileLogger.logToFile(context, "[inboundOffhook] IB_RING_BF_가 아직 실행 중입니다. 완료될 때까지 대기합니다. customerTelNumber=$customerTelNumber")
            
            val maxWaitTime = 100_000L
            val checkInterval = 1000L
            var waitedTime = 0L

            val matchesPhone: (String) -> Boolean = { key ->
                tailEquals(key.filter { ch -> ch.isDigit() }, customerTelNumber)
            }


            while (waitedTime < maxWaitTime) {
                // connectedByPhone: true=성공, false=실패, null=아직 처리 안됨
                val bfResult = connectedByPhone.entries
                    .firstOrNull { matchesPhone(it.key) }?.value
                
                if (!networkAwareQueue.hasBeforeCallProcessTask("IB_RING_BF_")) {
                    when (bfResult) {
                        true -> {
                            FileLogger.logToFile(context, "[inboundOffhook] IB_RING_BF_ 완료됨. 대기 시간: ${waitedTime}ms, customerTelNumber=$customerTelNumber")
                            break
                        }
                        false -> {
                            FileLogger.logToFile(context, "[inboundOffhook] IB_RING_BF_ 실패로 종료. customerTelNumber=$customerTelNumber")
                            break
                        }
                        null -> {
                            // 아직 connectedByPhone에 저장 안됨, 아래에서 대기
                        }
                    }
                }
                delay(checkInterval)
                waitedTime += checkInterval
            }
            
            val bfResult = connectedByPhone.entries
                    .firstOrNull { matchesPhone(it.key) }?.value

            if (waitedTime >= maxWaitTime) {
                FileLogger.logToFile(context, "[inboundOffhook] IB_RING_BF_ 대기 시간 초과 (${maxWaitTime}ms). customerTelNumber=$customerTelNumber, bfResult=$bfResult")
            }
        }

        val now = nowString()
        val idx = idxByPhone[customerTelNumber].orEmpty()
        val uid = uidByPhone[customerTelNumber]

        // stateCheck - 네트워크 복구 시 자동 재시도
        val stateCheckResult = networkAwareQueue.execute(
            taskId = "IB_CONN_BF_SC_${customerTelNumber}"
        ) {
            callProcessNetworkDataSource.callStateCheck(projCd, userCd, "bfProcess Inbound Connect")
        }
        
        val stateCheck = stateCheckResult.getOrNull()?.let { response ->
            when (response) {
                is ApiResponse.Success -> response.data.data.toDomain()
                is ApiResponse.Error -> null
                is ApiResponse.Exception -> null
            }
        }

        FileLogger.logToFile(context, "stateCheck: ${stateCheck.toString()}")
        if (stateCheck == null || !stateCheck.state || !stateCheck.agentState) {
            return
        }

        // beforeCallProcess - 네트워크 복구 시 자동 재시도
        val bfResult = networkAwareQueue.execute(
            taskId = "IB_CONN_BF_${customerTelNumber}"
        ) {
            callProcessNetworkDataSource.beforeCallProcess(
                projCd = projCd,
                userCd = userCd,
                myTelNo = myTelNumber,
                custTelNo = customerTelNumber,
                idx = idx,
                uid = uid,
                type = "Inbound",
                state = "Connect",
                createdAt = now
            )
        }
        
        bfResult.getOrNull()?.let { bfRes ->
            when (bfRes) {
                is ApiResponse.Success -> {
                }
                else -> {
                    FileLogger.logToFile(context, "[inboundOffhook] beforeCallProcess FAILED")
                }
            }
        }
    }

    override suspend fun outboundOffhook(
        customerTelNumber: String,
        myTelNumber: String
    ): OutboundResult {
        // "Unknown" 체크
        if (customerTelNumber == "Unknown") return OutboundResult(null)

        lastPhone = customerTelNumber
        lastType = "Outbound"
        val userCd = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        if (userCd.isBlank()) return OutboundResult(null)
        if (customerTelNumber.isBlank()) return OutboundResult(null)
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()

        // 중복 호출 방지: 이미 해당 키가 존재하면 return
        if (uidByPhone.containsKey(customerTelNumber)) {
            return OutboundResult(null)
        }
    
        // 키만 저장하고 api 호출은 하지 않기 위해 
        uidByPhone[customerTelNumber] = "BEFORE_API_CALL"

        // stateCheck - 네트워크 복구 시 자동 재시도
        val stateCheckResult = networkAwareQueue.execute(
            taskId = "OB_RING_BF_SC_${customerTelNumber}"
        ) {
            callProcessNetworkDataSource.callStateCheck(projCd, userCd, "bfProcess Outbound Ring")
        }

        val stateCheck = stateCheckResult.getOrNull()?.let { sc ->
            when (sc) {
                is ApiResponse.Success -> sc.data.data.toDomain()
                is ApiResponse.Error -> null
                is ApiResponse.Exception -> null
            }
        }

        FileLogger.logToFile(context, "stateCheck: ${stateCheck.toString()}")
        if (stateCheck == null || !stateCheck.state || !stateCheck.agentState) {
            return OutboundResult(null)
        }

        return coroutineScope {
            val now = nowString()
            val idx = newIdx().also { idxByPhone[customerTelNumber] = it }
                        
            // beforeCallProcess - 네트워크 복구 시 자동 재시도
            val bfResult = networkAwareQueue.execute(
                taskId = "OB_RING_BF_${customerTelNumber}"
            ) {
                callProcessNetworkDataSource.beforeCallProcess(
                    projCd = projCd,
                    userCd = userCd,
                    myTelNo = myTelNumber,
                    custTelNo = customerTelNumber,
                    idx = idx,
                    type = "Outbound",
                    state = "Ring",
                    createdAt = now
                )
            }

            bfResult.getOrNull()?.let { bfRes ->
                when (bfRes) {
                    is ApiResponse.Success -> {
                        val uid = bfRes.data.data.toDomain()
                        uidByPhone[customerTelNumber] = uid
                        connectedByPhone[customerTelNumber] = true
                    }
                    is ApiResponse.Error -> {
                        FileLogger.logToFile(context, "[outboundOffhook] beforeCallProcess Error - code: ${bfRes.code}, message: ${bfRes.message}, customerTelNumber: $customerTelNumber")
                    }
                    is ApiResponse.Exception -> {
                        FileLogger.logToFile(context, "[outboundOffhook] beforeCallProcess Exception - ${bfRes.e.message}, customerTelNumber: $customerTelNumber")
                    }
                }
            }
            
            // fetchCustomerList - 네트워크 복구 시 자동 재시도
            val customerResult = networkAwareQueue.execute(
                taskId = "OB_RING_BF_CL_${customerTelNumber}"
            ) {
                customerNetworkDataSource.fetchCustomerList(
                    projCd = projCd,
                    loginUserId = userCd,
                    name = "",
                    phone = customerTelNumber,
                    pageNo = "0"
                )
            }
            
            val name = customerResult.getOrNull()?.let { cr ->
                when (cr) {
                    is ApiResponse.Success ->
                        cr.data.data
                            .toDomain()
                            .customerInfoList
                            .firstOrNull()
                            ?.customerName
                    else -> null
                }
            }
            OutboundResult(customerName = name)
        }
    }

    override suspend fun onIdleFinalize(
        myTelNumber: String,
        direction: String,
        customerTelNumber: String?
    ) {
        if(direction == "Unknown") return;
        val userCd = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        if (userCd.isBlank()) return
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()

        val phone = customerTelNumber.orEmpty().filter { it.isDigit() }
        if (phone.isBlank()) return

        val isOutbound = direction == "Outbound"
        val type = if (isOutbound) "Outbound" else "Inbound"


        // 전화번호 매칭 람다
        val matchesPhone: (String) -> Boolean = { key ->
            tailEquals(key.filter { ch -> ch.isDigit() }, phone)
        }


        var isBfSuccess = connectedByPhone.entries
            .firstOrNull { matchesPhone(it.key) }?.value == true


        // beforeCallProcess와 관련된 작업이 큐에  있으면 완료될 때까지 대기
        if (networkAwareQueue.hasBeforeCallProcessTask("_BF_") || !isBfSuccess) {
            FileLogger.logToFile(context, "[onIdleFinalize] _BF_가 아직 실행 중입니다. 완료될 때까지 대기합니다. phone=$phone")
            
            val maxWaitTime = 100_000L
            val checkInterval = 1000L
            var waitedTime = 0L

            while (waitedTime < maxWaitTime) {
                delay(checkInterval)
                waitedTime += checkInterval
                
                
                isBfSuccess = connectedByPhone.entries
                    .firstOrNull { matchesPhone(it.key) }?.value == true
                

                val isWaitingForApi = uidByPhone.entries
                    .firstOrNull { matchesPhone(it.key) }?.value == "BEFORE_API_CALL"
                
                if (isBfSuccess && !isWaitingForApi) {
                    FileLogger.logToFile(context, "[onIdleFinalize] _BF_ 완료됨. 대기 시간: ${waitedTime}ms, phone=$phone, uidByPhone: ${uidByPhone.toString()}")
                    break
                }
            }

            val isWaitingForApi = uidByPhone.entries
                .firstOrNull { matchesPhone(it.key) }?.value == "BEFORE_API_CALL"
            if (!networkAwareQueue.hasBeforeCallProcessTask("_BF_") && isWaitingForApi) {
                FileLogger.logToFile(context, "[onIdleFinalize] _BF_ 작업이 완료되었지만 성공하지 못했습니다. phone=$phone, uidByPhone: ${uidByPhone.toString()}")
            }
            
            if (waitedTime >= maxWaitTime) {
                FileLogger.logToFile(context, "[onIdleFinalize] _BF_ 대기 시간 초과 (${maxWaitTime}ms). phone=$phone")
            }
        }


        // connectedByPhone에서 beforeCallProcess 정상 처리 여부 확인
        val idxKey = popKeyByTailMatch(idxByPhone, phone)
        val uidKey = popKeyByTailMatch(uidByPhone, phone)
        val idx = idxKey?.second ?: ""
        val uid = uidKey?.second ?: ""

        // 최종 확인
        isBfSuccess = connectedByPhone.entries
            .firstOrNull { matchesPhone(it.key) }?.value == true

        // 저장값 초기화
        uidByPhone.clear()
        connectedByPhone.clear()    

        if (!isBfSuccess) {
            FileLogger.logToFile(context, "[onIdleFinalize] beforeCallProcess가 정상 처리되지 않아 afterCallProcess를 호출하지 않습니다. phone=$phone")
            return
        }

        val now = nowString()

        FileLogger.logToFile(context, "onIdleFinalize phone=$phone, type=$type, uid=$uid, idx=$idx")

        val taskId = "AF_${phone}_${uid}"
        networkAwareQueue.execute(
            taskId = taskId
        ) {
            callProcessNetworkDataSource.afterCallProcess(
                projCd = projCd,
                userCd = userCd,
                myTelNo = myTelNumber,
                custTelNo = phone,
                idx = idx,
                type = type,
                uid = uid,
                state = "Ring",
                updatedAt = now,
                recFileNm = ""
            )

            FileLogger.logToFile(context, "[afterCallProcess] Completed via NetworkAwareQueue - taskId: $taskId")
        }

        
        delay(10000) // 10초 대기 후 connected 및 파일명 체크

        val connected =
            if (isOutbound) {
                wasRecentOutgoingConnectedTo(phone)
            } else {
                wasRecentIncomingConnectedTo(phone)
            }

        if(connected){ 
            val recordPath = recordingsLocalDataSource.getRecordFilePath().firstOrEmpty() 
            val files = recordingsLocalDataSource.queryNormalRecordings(recordPath) 
            val nowMs = System.currentTimeMillis() 
            val phoneTail = phone.filter { it.isDigit() }.takeLast(8) 
            val recentFiles = files.filter { 
                val fileMs = it.dateAddedSec * 1000
                kotlin.math.abs(nowMs - fileMs) <= 2 * 60_000 
            }    

            val recFileNm = recentFiles.maxByOrNull { it.dateAddedSec }?.name ?: ""

            networkAwareQueue.execute(
                taskId = "AF_${phone}_${uid}_UPDATE_RECORD"
            ) {
                updateRecord(
                    projCd = projCd,
                    uid = uid,
                    recFileNm = recFileNm,
                    updatedAt = now
                )
            }
        }
       
        delay(1000)
        FileLogger.logToFile(context, "==============================")

    }

    override suspend fun updateRecord(
        projCd: String,
        uid: String,
        recFileNm: String,
        updatedAt: String
    ) {
        fileNetworkDataSource.updateRecord(
            projCd = projCd,
            uid = uid,
            recFileNm = recFileNm,
            updatedAt = updatedAt
        )
    }

    override suspend fun isPopUpEnabled() = appConfigPreferenceDataSource.getPopUpEnable().first()

    private suspend fun wasRecentOutgoingConnectedTo(
        number: String,
        windowMs: Long = 2 * 60_000,
        maxCallDurationMs: Long = 60 * 60_000,
        maxRetries: Int = 10,
        retryIntervalMs: Long = 500
    ): Boolean {

        repeat(maxRetries) { attempt ->

            val found = runCatching {

                val cr = context.contentResolver
                val now = System.currentTimeMillis()
                val timeFrom = now - (windowMs + maxCallDurationMs)

                FileLogger.logToFile(
                    context,
                    "[findOB Connect] attempt=${attempt + 1}/$maxRetries now=$now timeFrom=$timeFrom windowMs=$windowMs"
                )

                cr.query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DATE,
                        CallLog.Calls.DURATION
                    ),
                    "${CallLog.Calls.TYPE}=? AND ${CallLog.Calls.DATE}>=?",
                    arrayOf(
                        CallLog.Calls.OUTGOING_TYPE.toString(),
                        timeFrom.toString()
                    ),
                    "${CallLog.Calls.DATE} DESC"
                )?.use { c ->

                    val target = number.filter { it.isDigit() }
                    val tail = 8
                    val targetTail = target.takeLast(tail)

                    FileLogger.logToFile(
                        context,
                        "[findOB Connect] cursor count=${c.count} targetTail=$targetTail"
                    )
                    var index = 0
                    while (c.moveToNext()) {
                        index = index+1
                        val date = c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DATE))
                        val duration = c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DURATION))
                        val endTime = date + (duration * 1000)

                        val lastNumRaw = c.getString(
                            c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                        ) ?: ""

                        val lastNum = lastNumRaw.filter { it.isDigit() }
                        val lastNumTail = lastNum.takeLast(tail)

                        val withinWindow = endTime >= (now - windowMs)
                        val numberMatch = lastNumTail == targetTail
                        val connected = duration > 0

                        if(index <= 2 && numberMatch && duration == 0L) {
                            FileLogger.logToFile(
                                context,
                                "[findOB Connect] DETECTED MISSED/NOT CONNECTED call → stop retry"
                            )
                            return@use false
                        }

                        if (index <= 2 && withinWindow && connected && numberMatch) {
                            FileLogger.logToFile(
                                context,
                                "[findOB Connect] SUCCESS matched endTime=$endTime"
                            )
                            return@use true
                        }
                    }

                    false
                } ?: false

            }.getOrDefault(false)

            FileLogger.logToFile(
                context,
                "[findOB Connect] attempt=${attempt + 1}/$maxRetries result=$found"
            )

            if (found) return true
            if (attempt < maxRetries - 1) delay(retryIntervalMs)
        }

        FileLogger.logToFile(
            context,
            "[findOB Connect] FINAL result=false after $maxRetries attempts"
        )

        return false
    }

    private suspend fun wasRecentIncomingConnectedTo(
        number: String,
        windowMs: Long = 2 * 60_000
    ): Boolean {
        return runCatching {
            val cr = context.contentResolver
            val now = System.currentTimeMillis()
            val timeFrom = now - windowMs
            cr
                .query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.TYPE, CallLog.Calls.DATE, CallLog.Calls.DURATION),
                    "${CallLog.Calls.TYPE}=? AND ${CallLog.Calls.DATE}>=? AND ${CallLog.Calls.DURATION}>0",
                    arrayOf(CallLog.Calls.INCOMING_TYPE.toString(), timeFrom.toString()),
                    "${CallLog.Calls.DATE} DESC"
                )?.use { c ->
                    val count = c.count
                    if (!c.moveToFirst()) {
                        return false
                    }
                    
                    val lastNum = c.getString(c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)).filter { it.isDigit() }
                    val matches = tailEquals(lastNum, number)
                    
                    val callDate = c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DATE))
                    val callDuration = c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DURATION))
                    
                    matches
                } ?: run {
                    false
                }
        }.getOrDefault(false).also { result ->
        }
    }

    private fun tailEquals(
        a: String,
        b: String,
        tail: Int = 8
    ): Boolean {
        val aTail = a.takeLast(tail)
        val bTail = b.takeLast(tail)
        val result = aTail == bTail
        return result
    }

    private fun <V> popKeyByTailMatch(
        map: ConcurrentHashMap<String, V>,
        phone: String,
        tail: Int = 8
    ): Pair<String, V>? {
        val entry =
            map.entries.firstOrNull { tailEquals(it.key.filter { ch -> ch.isDigit() }, phone, tail) } ?: return null
        map.remove(entry.key)
        return entry.key to entry.value
    }

    private fun nowString(): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    private fun newIdx(): String = (10000..99999).random().toString()
}