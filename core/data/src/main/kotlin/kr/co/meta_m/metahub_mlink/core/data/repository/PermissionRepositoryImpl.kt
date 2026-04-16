package kr.co.meta_m.metahub_mlink.core.data.repository

import kr.co.meta_m.metahub_mlink.core.data.util.commitNonCancellable
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import javax.inject.Inject

internal class PermissionRepositoryImpl @Inject constructor(
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : PermissionRepository {
    override suspend fun setFirstExecutionState() =
        commitNonCancellable {
            appConfigPreferenceDataSource.saveFirstExecutionState(false)
        }
}