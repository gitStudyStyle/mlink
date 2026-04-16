package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

interface CallHistoryRepository {
    fun fetchCallHistoryList(
        phoneNumber: String = "",
        customerName: String = ""
    ): Flow<PagingData<CallHistoryItem>>

    suspend fun findRecordingForCall(
        phoneNumber: String,
        callStartDate: String
    ): RecordingFile?
}