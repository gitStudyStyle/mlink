@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistory
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem

@Serializable
data class MessageHistoryResponse(
    @SerialName("list")
    val messageHistoryList: List<MessageHistoryItemResponse> = emptyList(),
    val pageNo: String = "0",
    val pageRow: String = "0",
    val totalRows: String = "0",
    val totalPages: String = "0"
)

fun MessageHistoryResponse.toDomain(): MessageHistory =
    MessageHistory(
        messageHistoryList = messageHistoryList.map { it.toDomain() },
        pageNo = pageNo,
        pageRow = pageRow,
        totalRows = totalRows,
        totalPages = totalPages
    )

@Serializable
data class MessageHistoryItemResponse(
    val projCd: String = "",
    val sendTime: String = "",
    val sendNumber: String = "",
    val destNumber: String = "",
    val msgType: String = "",
    val subject: String = "",
    val msg: String = "",
    val status: String = "",
    val senderNm: String = ""
)

fun MessageHistoryItemResponse.toDomain() =
    MessageHistoryItem(
        sendTime = sendTime,
        sendNumber = sendNumber,
        destNumber = destNumber,
        msgType = msgType,
        subject = subject,
        msg = msg,
        senderNm = senderNm
    )