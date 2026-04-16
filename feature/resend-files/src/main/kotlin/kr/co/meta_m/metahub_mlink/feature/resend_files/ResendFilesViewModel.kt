package kr.co.meta_m.metahub_mlink.feature.resend_files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.data.repository.PendingUploadRepository
import javax.inject.Inject

@HiltViewModel
internal class ResendFilesViewModel @Inject constructor(
    private val pendingUploadRepository: PendingUploadRepository
) : ViewModel() {
    val fileNames: StateFlow<List<String>> =
        pendingUploadRepository
            .observePending()
            .map { list -> list.map { it.recFileNm } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun resendSelected(names: List<String>) {
        viewModelScope.launch {
            pendingUploadRepository.uploadByNames(names)
        }
    }
}