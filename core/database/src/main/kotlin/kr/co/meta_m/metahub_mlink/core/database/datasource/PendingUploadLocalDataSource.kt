package kr.co.meta_m.metahub_mlink.core.database.datasource

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload

interface PendingUploadLocalDataSource {
    fun observeAll(): Flow<List<PendingNormalUpload>>

    suspend fun getAll(): List<PendingNormalUpload>

    suspend fun upsert(item: PendingNormalUpload): Long

    suspend fun deleteByIds(ids: List<Long>)
}