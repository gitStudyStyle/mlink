package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT
import kr.co.meta_m.metahub_mlink.core.data.paging.CallHistoryPagingSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallHistoryNetworkDataSource
import javax.inject.Inject

internal class ConsultationsRepositoryImpl @Inject constructor(
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val callHistoryNetworkDataSource: CallHistoryNetworkDataSource
) : ConsultationsRepository {
    override fun fetchConsultationList(
        phoneNumber: String,
        customerName: String
    ): Flow<PagingData<CallHistoryItem>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = PAGE_ROW_COUNT.toInt(),
                    initialLoadSize = PAGE_ROW_COUNT.toInt(),
                    prefetchDistance = 1,
                    enablePlaceholders = false
                ),
            pagingSourceFactory = {
                CallHistoryPagingSource(
                    provideLoginId = { loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first() },
                    provideProjCd = { loginPreferenceDataSource.getProjCd().firstOrEmpty() },
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    network = callHistoryNetworkDataSource
                )
            }
        ).flow
}