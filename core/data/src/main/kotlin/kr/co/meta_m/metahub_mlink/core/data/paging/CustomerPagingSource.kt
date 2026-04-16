package kr.co.meta_m.metahub_mlink.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import kr.co.meta_m.metahub_mlink.core.network.datasource.CustomerNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.toDomain

class CustomerPagingSource(
    private val provideLoginId: suspend () -> String,
    private val provideProjCd: suspend () -> String,
    private val customerName: String = "",
    private val phoneNumber: String = "",
    private val network: CustomerNetworkDataSource
) : PagingSource<Int, CustomerInfo>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CustomerInfo> {
        val page = params.key ?: 0
        return when (
            val res =
                network.fetchCustomerList(
                    projCd = provideProjCd(),
                    loginUserId = provideLoginId(),
                    name = customerName,
                    phone = phoneNumber,
                    pageNo = page.toString()
                )
        ) {
            is ApiResponse.Success -> {
                val customerList = res.data.data.toDomain()
                val items = customerList.customerInfoList
                val totalPages = customerList.totalPages.toIntOrNull() ?: 0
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

    override fun getRefreshKey(state: PagingState<Int, CustomerInfo>): Int? =
        state.anchorPosition?.let { position ->
            val page = state.closestPageToPosition(position)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
}