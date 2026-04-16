package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

interface RecordingsRepository {
    fun getRecordFilePath(): Flow<String>

    suspend fun queryNormalRecordings(recordPath: String): List<RecordingFile>

    suspend fun queryFaceToFaceRecordings(): List<RecordingFile>
    
    suspend fun fetchRecordingsFromApi(
        pageNo: Int = 0,
        pageRow: Int = 50
    ): List<RecordingFile>
}