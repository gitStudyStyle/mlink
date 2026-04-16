package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallAfterProcessRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallBeforeProcessRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallStateCheckRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallProcessResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallStateCheckResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CallProcessApiService {
    @POST("api/v1/call/stateCheck")
    suspend fun checkCallState(
        @Body request: CallStateCheckRequest
    ): ApiResponse<BaseResponse<CallStateCheckResponse>>

    @POST("api/v1/call/bfProcess")
    suspend fun beforeCallProcess(
        @Body request: CallBeforeProcessRequest
    ): ApiResponse<BaseResponse<CallProcessResponse>>

    @POST("api/v1/call/afProcess")
    suspend fun afterCallProcess(
        @Body request: CallAfterProcessRequest
    ): ApiResponse<BaseResponse<CallProcessResponse>>
}