package kr.co.meta_m.metahub_mlink.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.common.Constants.STATE_FLOW_STOP_TIMEOUT
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.MainRepository
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult
import javax.inject.Inject

@HiltViewModel
internal class MainViewModel @Inject constructor(
    mainRepository: MainRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {
    val menuData: StateFlow<LoginResult?> =
        mainRepository
            .getMenuData()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = null
            )

    fun logout() {
        viewModelScope.launch {
            loginRepository.saveMobileLoginYn("N")
        }
    }
}