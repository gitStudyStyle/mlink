package kr.co.meta_m.metahub_mlink.feature.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.data.repository.MessagesRepository
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.message.MessageType
import javax.inject.Inject

@HiltViewModel
internal class MessagesViewModel @Inject constructor(
    private val messagesRepository: MessagesRepository
) : ViewModel() {
    val smsPaging: Flow<PagingData<MessageHistoryItem>> =
        messagesRepository.fetchMessageList(type = MessageType.SMS.type)
    val lmsPaging: Flow<PagingData<MessageHistoryItem>> =
        messagesRepository.fetchMessageList(type = MessageType.LMS.type)

    fun sendMessageLog(
        senderNumber: String,
        item: MessageHistoryItem
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            messagesRepository.sendMessageLog(
                type = item.msgType,
                contents = item.msg,
                destNumber = item.destNumber,
                senderNumber = senderNumber
            )
        }
    }
}