package kr.co.meta_m.metahub_mlink.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.common.Constants.STATE_FLOW_STOP_TIMEOUT
import kr.co.meta_m.metahub_mlink.core.data.repository.SettingsRepository
import kr.co.meta_m.metahub_mlink.core.model.setting.Settings
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val settingValues: StateFlow<Settings?> =
        settingsRepository
            .getSettingState()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = null
            )

    fun saveSettings(settings: Settings) {
        viewModelScope.launch {
            settingsRepository.saveSettingState(settings)
        }
    }
}