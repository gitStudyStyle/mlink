package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem

interface ConsultationsRepository {
    fun fetchConsultationList(
        phoneNumber: String = "",
        customerName: String = ""
    ): Flow<PagingData<CallHistoryItem>>
}