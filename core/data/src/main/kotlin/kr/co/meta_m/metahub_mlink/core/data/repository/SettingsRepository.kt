package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.setting.Settings

interface SettingsRepository {
    suspend fun saveSettingState(settings: Settings)

    fun getSettingState(): Flow<Settings>
}