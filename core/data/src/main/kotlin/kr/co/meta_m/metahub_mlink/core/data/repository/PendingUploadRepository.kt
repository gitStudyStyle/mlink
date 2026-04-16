package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload

interface PendingUploadRepository {
    fun observePending(): Flow<List<PendingNormalUpload>>

    suspend fun uploadAllPending(): Int

    suspend fun uploadByNames(names: List<String>): Int
}