package kr.co.meta_m.metahub_mlink.feature.callhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.data.repository.CallHistoryRepository
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlayerController
import javax.inject.Inject

@HiltViewModel
internal class CallHistoryViewModel @Inject constructor(
    private val callHistoryRepository: CallHistoryRepository,
    private val playerController: PlayerController
) : ViewModel() {
    private val query = MutableStateFlow("")

    val paging: Flow<PagingData<CallHistoryItem>> =
        query
            .flatMapLatest { phoneNumber -> callHistoryRepository.fetchCallHistoryList(phoneNumber) }
            .cachedIn(viewModelScope)

    val playback = playerController.state

    sealed class Event {
        data object RecordingNotFound : Event()
    }

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 1)
    val events: SharedFlow<Event> = _events.asSharedFlow()

    fun searchByPhoneNumber(phoneNumber: String) {
        query.value = phoneNumber
    }

    fun resetSearch() {
        query.value = ""
    }

    fun playFromCall(item: CallHistoryItem) {
        viewModelScope.launch(Dispatchers.IO) {
            playerController.onStop()

            val match =
                runCatching {
                    callHistoryRepository.findRecordingForCall(
                        phoneNumber = item.phoneNumber,
                        callStartDate = item.callStartDate
                    )
                }.getOrNull()
            if (match != null) {
                playerController.select(match)
            } else {
                playerController.clear()
                _events.tryEmit(Event.RecordingNotFound)
            }
        }
    }

    fun togglePlayPause() = playerController.togglePlayPause()

    fun onStop() = playerController.onStop()
}