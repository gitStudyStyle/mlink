package kr.co.meta_m.metahub_mlink.core.model.call

import kotlinx.serialization.Serializable

@Serializable
data class CallHistory(
    val callHistoryList: List<CallHistoryItem>,
    val pageNo: String,
    val pageRow: String,
    val totalRows: String,
    val totalPages: String
)

@Serializable
data class CallHistoryItem(
    val phoneNumber: String = "",
    val userName: String = "",
    val callInOut: String = "",
    val callStartDate: String = "",
    val callEndDate: String = "",
    val custId: String = "",
    val memo: String = ""
)