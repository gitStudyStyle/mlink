package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.data.util.commitNonCancellable
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import javax.inject.Inject

internal class SplashRepositoryImpl @Inject constructor(
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : SplashRepository {
    override fun getFirstExecutionState(): Flow<Boolean> = appConfigPreferenceDataSource.getFirstExecutionState()

    override fun getCompanyName(): Flow<String> = appConfigPreferenceDataSource.getCompanyName()

    override fun getFCMToken(): Flow<String> = appConfigPreferenceDataSource.getFCMToken()

    override suspend fun saveFCMToken(token: String) =
        commitNonCancellable {
            appConfigPreferenceDataSource.saveFCMToken(token)
        }
}