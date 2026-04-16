package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.MessageHistoryRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.MessageHistoryResponse
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PartMap

interface MessageApiService {
    @POST("/api/v1/sms/getHistory")
    suspend fun fetchMessageHistoryList(
        @Body requestBody: MessageHistoryRequest
    ): ApiResponse<BaseResponse<MessageHistoryResponse>>

    @Multipart
    @POST("/api/v1/sms/send")
    suspend fun sendMessageLog(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>
    )
}