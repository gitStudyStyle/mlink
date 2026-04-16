package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT
import kr.co.meta_m.metahub_mlink.core.data.paging.MessageHistoryPagingSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.core.network.datasource.MessageNetworkDataSource
import javax.inject.Inject

internal class MessagesRepositoryImpl @Inject constructor(
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val messageNetworkDataSource: MessageNetworkDataSource
) : MessagesRepository {
    override fun fetchMessageList(type: String): Flow<PagingData<MessageHistoryItem>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = PAGE_ROW_COUNT.toInt(),
                    initialLoadSize = PAGE_ROW_COUNT.toInt(),
                    prefetchDistance = 1,
                    enablePlaceholders = false
                ),
            pagingSourceFactory = {
                MessageHistoryPagingSource(
                    provideLoginId = { loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first() },
                    provideProjCd = { loginPreferenceDataSource.getProjCd().firstOrEmpty() },
                    type = type,
                    network = messageNetworkDataSource
                )
            }
        ).flow

    override suspend fun sendMessageLog(
        type: String,
        contents: String,
        destNumber: String,
        senderNumber: String
    ) {
        val loginId = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()
        messageNetworkDataSource.sendMessage(
            projCd = projCd,
            loginId = loginId,
            type = type,
            contents = contents,
            destNumber = destNumber,
            senderNumber = senderNumber
        )
    }
}