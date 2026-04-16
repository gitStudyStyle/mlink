package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CustomerResponse

interface CustomerNetworkDataSource {
    suspend fun fetchCustomerList(
        projCd: String,
        loginUserId: String,
        name: String,
        phone: String,
        pageNo: String
    ): ApiResponse<BaseResponse<CustomerResponse>>
}