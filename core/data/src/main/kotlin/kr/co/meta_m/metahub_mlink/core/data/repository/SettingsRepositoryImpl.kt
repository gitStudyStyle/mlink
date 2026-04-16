package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kr.co.meta_m.metahub_mlink.core.data.util.commitNonCancellable
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.setting.Settings
import javax.inject.Inject

internal class SettingsRepositoryImpl @Inject constructor(
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : SettingsRepository {
    override suspend fun saveSettingState(settings: Settings) {
        commitNonCancellable {
            settings.run {
                appConfigPreferenceDataSource.saveRecordFilePath(recordFilePath)
                appConfigPreferenceDataSource.saveAutoFileSendDelay(autoFileSendDelay)
                appConfigPreferenceDataSource.saveAutoFileSendEnable(autoFileSendEnabled)
                appConfigPreferenceDataSource.savePopUpEnable(popUpEnabled)
                appConfigPreferenceDataSource.saveCompanyName(companyName)
            }
        }
    }

    override fun getSettingState(): Flow<Settings> =
        combine(
            appConfigPreferenceDataSource.getRecordFilePath(),
            appConfigPreferenceDataSource.getAutoFileSendDelay(),
            appConfigPreferenceDataSource.getAutoFileSendEnable(),
            appConfigPreferenceDataSource.getPopUpEnable(),
            appConfigPreferenceDataSource.getCompanyName()
        ) { recordFilePath, autoFileSendDelay, autoFileSendEnabled, popUpEnabled, companyName ->
            Settings(
                recordFilePath = recordFilePath,
                autoFileSendDelay = autoFileSendDelay,
                autoFileSendEnabled = autoFileSendEnabled,
                popUpEnabled = popUpEnabled,
                companyName = companyName
            )
        }
}