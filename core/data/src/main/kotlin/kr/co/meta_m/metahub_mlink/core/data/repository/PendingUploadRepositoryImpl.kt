package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.database.datasource.PendingUploadLocalDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload
import kr.co.meta_m.metahub_mlink.core.network.datasource.FileNetworkDataSource
import timber.log.Timber
import javax.inject.Inject

internal class PendingUploadRepositoryImpl @Inject constructor(
    private val pendingUploadLocalDataSource: PendingUploadLocalDataSource,
    private val fileNetworkDataSource: FileNetworkDataSource,
    private val loginPreferenceDataSource: LoginPreferenceDataSource
) : PendingUploadRepository {
    override fun observePending(): Flow<List<PendingNormalUpload>> =
        pendingUploadLocalDataSource
            .observeAll()
            .distinctUntilChanged()

    override suspend fun uploadAllPending(): Int {
        Timber.e("uploadAllPending")
        val all = pendingUploadLocalDataSource.getAll()
        Timber.e("uploadAllPending : List = $all")
        var success = 0
        val successIds = mutableListOf<Long>()
        for (e in all) {
            val ok =
                when (
                    fileNetworkDataSource.uploadNormalFile(
                        projCd = e.projCd,
                        uid = e.uid,
                        recFileNm = e.recFileNm,
                        uploadPath = e.uploadPath
                    )
                ) {
                    is ApiResponse.Success -> true
                    else -> false
                }
            if (ok) {
                success++
                successIds += e.id
            }
        }
        if (successIds.isNotEmpty()) pendingUploadLocalDataSource.deleteByIds(successIds)
        return success
    }

    override suspend fun uploadByNames(names: List<String>): Int {
        val all = pendingUploadLocalDataSource.getAll().filter { names.contains(it.recFileNm) }
        var success = 0
        val successIds = mutableListOf<Long>()
        for (e in all) {
            val ok =
                when (
                    fileNetworkDataSource.uploadNormalFile(
                        projCd = e.projCd,
                        uid = e.uid,
                        recFileNm = e.recFileNm,
                        uploadPath = e.uploadPath
                    )
                ) {
                    is ApiResponse.Success -> true
                    else -> false
                }
            if (ok) {
                success++
                successIds += e.id
            }
        }
        if (successIds.isNotEmpty()) pendingUploadLocalDataSource.deleteByIds(successIds)
        return success
    }
}