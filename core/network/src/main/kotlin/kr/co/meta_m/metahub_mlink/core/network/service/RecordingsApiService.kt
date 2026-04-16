package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.RecordingsRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.RecordingsResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface RecordingsApiService {
    @POST("/api/v1/record/list")
    suspend fun fetchRecordingsList(
        @Body requestBody: RecordingsRequest
    ): ApiResponse<BaseResponse<RecordingsResponse>>
}

