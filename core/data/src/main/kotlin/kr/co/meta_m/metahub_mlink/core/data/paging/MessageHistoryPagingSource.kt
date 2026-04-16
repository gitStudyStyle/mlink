package kr.co.meta_m.metahub_mlink.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kr.co.meta_m.metahub_mlink.core.common.Constants.BEFORE_DATE_MONTHS_TO_SUBTRACT
import kr.co.meta_m.metahub_mlink.core.common.Constants.DATE_FORMAT
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.core.network.datasource.MessageNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.toDomain
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MessageHistoryPagingSource(
    private val provideLoginId: suspend () -> String,
    private val provideProjCd: suspend () -> String,
    private val type: String,
    private val network: MessageNetworkDataSource
) : PagingSource<Int, MessageHistoryItem>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MessageHistoryItem> {
        val page = params.key ?: 0
        val formatter = DateTimeFormatter.ofPattern(DATE_FORMAT)
        val endDate = LocalDate.now().format(formatter)
        val startDate = LocalDate.now().minusMonths(BEFORE_DATE_MONTHS_TO_SUBTRACT).format(formatter)

        return when (
            val res =
                network.fetchMessageList(
                    projCd = provideProjCd(),
                    loginId = provideLoginId(),
                    type = type,
                    startDate = startDate,
                    endDate = endDate,
                    pageNo = page.toString()
                )
        ) {
            is ApiResponse.Success -> {
                val messageHistory = res.data.data.toDomain()
                val items = messageHistory.messageHistoryList
                val totalPages = messageHistory.totalPages.toIntOrNull() ?: 0
                val nextKey = if (page + 1 < totalPages) page + 1 else null
                val preKey = if (page > 0) page - 1 else null
                LoadResult.Page(
                    data = items,
                    prevKey = preKey,
                    nextKey = nextKey
                )
            }

            is ApiResponse.Error -> LoadResult.Error(IllegalStateException())

            is ApiResponse.Exception -> LoadResult.Error(res.e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MessageHistoryItem>): Int? =
        state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
}