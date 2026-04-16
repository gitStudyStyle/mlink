package kr.co.meta_m.metahub_mlink.core.network.service

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.LoginRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.UpdateLoginStateRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.UpdateTokenRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApiService {
    @POST("/api/v1/user/login")
    suspend fun login(
        @Body requestBody: LoginRequest
    ): ApiResponse<BaseResponse<LoginResponse>>

    @POST("/api/v1/user/updateLoginState")
    suspend fun updateLoginState(
        @Body requestBody: UpdateLoginStateRequest
    ): ApiResponse<BaseResponse<Unit>>

    @POST("/api/v1/token/update")
    suspend fun updateToken(
        @Body requestBody: UpdateTokenRequest
    ): ApiResponse<BaseResponse<Unit>>
}