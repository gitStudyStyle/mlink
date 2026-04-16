package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.CustomerRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CustomerResponse
import kr.co.meta_m.metahub_mlink.core.network.service.CustomerApiService
import javax.inject.Inject

internal class CustomerNetworkDataSourceImpl @Inject constructor(
    private val customerApiService: CustomerApiService
) : CustomerNetworkDataSource {
    override suspend fun fetchCustomerList(
        projCd: String,
        loginUserId: String,
        name: String,
        phone: String,
        pageNo: String
    ): ApiResponse<BaseResponse<CustomerResponse>> {
        val requestBody =
            CustomerRequest(
                projCd = projCd,
                mallId = projCd,
                loginUserId = loginUserId,
                name = name,
                phone = phone,
                pageNo = pageNo
            )
        return customerApiService.fetchCustomerList(requestBody)
    }
}