package kr.co.meta_m.metahub_mlink.core.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo

interface CustomerRepository {
    fun fetchCustomerList(
        name: String = "",
        phone: String = ""
    ): Flow<PagingData<CustomerInfo>>
}