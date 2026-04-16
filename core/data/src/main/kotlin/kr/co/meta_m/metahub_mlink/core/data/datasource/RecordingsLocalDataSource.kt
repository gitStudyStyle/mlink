package kr.co.meta_m.metahub_mlink.core.data.datasource

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

interface RecordingsLocalDataSource {
    fun getRecordFilePath(): Flow<String>

    suspend fun queryNormalRecordings(recordPath: String): List<RecordingFile>
}