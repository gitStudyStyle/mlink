package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.CustomerRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CustomerResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CustomerApiService {
    @POST("/api/v1/customer/list")
    suspend fun fetchCustomerList(
        @Body requestBody: CustomerRequest
    ): ApiResponse<BaseResponse<CustomerResponse>>
}