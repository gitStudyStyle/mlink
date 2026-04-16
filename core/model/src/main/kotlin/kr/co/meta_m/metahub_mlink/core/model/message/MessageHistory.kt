package kr.co.meta_m.metahub_mlink.core.model.message

import kotlinx.serialization.Serializable

sealed class MessageType(
    val type: String
) {
    object SMS : MessageType("SMS")

    object LMS : MessageType("LMS")
}

@Serializable
data class MessageHistory(
    val messageHistoryList: List<MessageHistoryItem>,
    val pageNo: String,
    val pageRow: String,
    val totalRows: String,
    val totalPages: String
)

@Serializable
data class MessageHistoryItem(
    val sendTime: String,
    val sendNumber: String,
    val destNumber: String,
    val msgType: String,
    val subject: String,
    val msg: String,
    val senderNm: String
)