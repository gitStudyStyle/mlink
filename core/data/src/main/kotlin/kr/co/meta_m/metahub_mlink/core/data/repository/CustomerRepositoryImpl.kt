package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT
import kr.co.meta_m.metahub_mlink.core.data.paging.CustomerPagingSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import kr.co.meta_m.metahub_mlink.core.network.datasource.CustomerNetworkDataSource
import javax.inject.Inject

internal class CustomerRepositoryImpl @Inject constructor(
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val customerNetworkDataSource: CustomerNetworkDataSource
) : CustomerRepository {
    override fun fetchCustomerList(
        name: String,
        phone: String
    ): Flow<PagingData<CustomerInfo>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = PAGE_ROW_COUNT.toInt(),
                    initialLoadSize = PAGE_ROW_COUNT.toInt(),
                    prefetchDistance = 1,
                    enablePlaceholders = false
                ),
            pagingSourceFactory = {
                CustomerPagingSource(
                    provideLoginId = { loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first() },
                    provideProjCd = { loginPreferenceDataSource.getProjCd().firstOrEmpty() },
                    customerName = name,
                    phoneNumber = phone,
                    network = customerNetworkDataSource
                )
            }
        ).flow
}