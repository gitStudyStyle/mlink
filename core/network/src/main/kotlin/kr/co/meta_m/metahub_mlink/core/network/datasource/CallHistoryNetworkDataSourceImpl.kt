package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallHistoryRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallHistoryResponse
import kr.co.meta_m.metahub_mlink.core.network.service.CallHistoryApiService
import javax.inject.Inject

internal class CallHistoryNetworkDataSourceImpl @Inject constructor(
    private val callHistoryApiService: CallHistoryApiService
) : CallHistoryNetworkDataSource {
    override suspend fun fetchCallHistory(
        projCd: String,
        userCd: String,
        phoneNumber: String,
        custNm: String,
        fromDt: String,
        toDt: String,
        pageNo: String
    ): ApiResponse<BaseResponse<CallHistoryResponse>> {
        val requestBody =
            CallHistoryRequest(
                projCd = projCd,
                userCd = userCd,
                custNm = custNm,
                phone = phoneNumber,
                fromDt = fromDt,
                toDt = toDt,
                pageNo = pageNo
            )
        return callHistoryApiService.fetchCallHistoryList(requestBody)
    }
}