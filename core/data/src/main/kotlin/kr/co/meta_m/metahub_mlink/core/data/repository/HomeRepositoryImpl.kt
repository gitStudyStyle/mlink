package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import javax.inject.Inject

internal class HomeRepositoryImpl @Inject constructor(
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : HomeRepository {
    override fun getCompanyName(): Flow<String> = appConfigPreferenceDataSource.getCompanyName()
}