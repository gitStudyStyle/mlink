package kr.co.meta_m.metahub_mlink.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kr.co.meta_m.metahub_mlink.core.common.Constants.STATE_FLOW_STOP_TIMEOUT
import kr.co.meta_m.metahub_mlink.core.data.repository.HomeRepository
import javax.inject.Inject

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    homeRepository: HomeRepository
) : ViewModel() {
    val companyName: StateFlow<String> =
        homeRepository
            .getCompanyName()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = ""
            )
}