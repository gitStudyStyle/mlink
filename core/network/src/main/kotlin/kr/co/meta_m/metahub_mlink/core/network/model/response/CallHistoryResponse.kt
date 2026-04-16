@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistory
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem

@Serializable
data class CallHistoryResponse(
    @SerialName("list")
    val callHistoryList: List<CallHistoryItemResponse> = emptyList(),
    val pageNo: String = "0",
    val pageRow: String = "0",
    val totalRows: String = "0",
    val totalPages: String = "0"
)

fun CallHistoryResponse.toDomain(): CallHistory =
    CallHistory(
        callHistoryList = callHistoryList.map { it.toDomain() },
        pageNo = pageNo,
        pageRow = pageRow,
        totalRows = totalRows,
        totalPages = totalPages
    )

@Serializable
data class CallHistoryItemResponse(
    val projCd: String = "",
    val callSeq: String = "",
    val ioDivi: String = "",
    val callStartDate: String = "",
    val callEndDate: String = "",
    val userCd: String = "",
    val userNm: String = "",
    val phone: String = "",
    val custId: String = "",
    val uid: String = "",
    val memo: String = ""
)

fun CallHistoryItemResponse.toDomain() =
    CallHistoryItem(
        phoneNumber = phone,
        userName = userNm,
        callInOut = ioDivi,
        callStartDate = callStartDate,
        callEndDate = callEndDate,
        custId = custId,
        memo = memo
    )