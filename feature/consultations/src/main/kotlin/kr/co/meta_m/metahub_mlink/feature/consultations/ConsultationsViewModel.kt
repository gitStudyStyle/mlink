package kr.co.meta_m.metahub_mlink.feature.consultations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kr.co.meta_m.metahub_mlink.core.data.repository.ConsultationsRepository
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import javax.inject.Inject

@HiltViewModel
internal class ConsultationsViewModel @Inject constructor(
    private val consultationRepository: ConsultationsRepository
) : ViewModel() {
    private val query = MutableStateFlow("")

    val paging: Flow<PagingData<CallHistoryItem>> =
        query
            .flatMapLatest { name -> consultationRepository.fetchConsultationList(name) }
            .cachedIn(viewModelScope)

    fun searchByName(name: String) {
        query.value = name
    }

    fun resetSearch() {
        query.value = ""
    }
}