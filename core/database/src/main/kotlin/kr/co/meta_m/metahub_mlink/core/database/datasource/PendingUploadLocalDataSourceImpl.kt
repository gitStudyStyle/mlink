package kr.co.meta_m.metahub_mlink.core.database.datasource

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.database.dao.PendingUploadDao
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload
import javax.inject.Inject

class PendingUploadLocalDataSourceImpl @Inject constructor(
    private val dao: PendingUploadDao
) : PendingUploadLocalDataSource {
    override fun observeAll(): Flow<List<PendingNormalUpload>> = dao.observeAll()

    override suspend fun getAll(): List<PendingNormalUpload> = dao.getAll()

    override suspend fun upsert(item: PendingNormalUpload): Long = dao.upsert(item)

    override suspend fun deleteByIds(ids: List<Long>) = dao.deleteByIds(ids)
}