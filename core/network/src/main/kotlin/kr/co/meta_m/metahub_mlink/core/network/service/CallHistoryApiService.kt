package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallHistoryRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallHistoryResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CallHistoryApiService {
    @POST("/api/v1/call/getCallHis")
    suspend fun fetchCallHistoryList(
        @Body requestBody: CallHistoryRequest
    ): ApiResponse<BaseResponse<CallHistoryResponse>>
}