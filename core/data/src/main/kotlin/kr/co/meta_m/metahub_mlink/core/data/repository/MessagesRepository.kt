package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem

interface MessagesRepository {
    fun fetchMessageList(type: String): Flow<PagingData<MessageHistoryItem>>

    suspend fun sendMessageLog(
        type: String,
        contents: String,
        destNumber: String,
        senderNumber: String
    )
}