package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.RecordUpdateRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.FileResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap

interface FileApiService {
    @Multipart
    @POST("/api/v1/record/upload/face")
    suspend fun uploadFaceToFaceRecordFile(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part file: MultipartBody.Part
    ): ApiResponse<FileResponse>

    @Multipart
    @POST("/api/v1/record/upload")
    suspend fun uploadNormalRecordFile(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part file: MultipartBody.Part
    ): ApiResponse<FileResponse>

    @POST("/api/v1/call/callLogUpdate")
    suspend fun updateRecord(
        @Body requestBody: RecordUpdateRequest
    ): ApiResponse<BaseResponse<FileResponse>>
}