package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.LoginResponse

interface LoginNetworkDataSource {
    suspend fun login(
        id: String,
        password: String,
        fcmToken: String,
        projCd: String,
        hpNo: String
    ): ApiResponse<BaseResponse<LoginResponse>>

    suspend fun updateLoginState(
        projCd: String,
        userCd: String,
        mobileLoginYn: String
    ): ApiResponse<BaseResponse<Unit>>

    suspend fun updateToken(
        projCd: String,
        userCd: String,
        fcmToken: String,
        time: String
    ): ApiResponse<BaseResponse<Unit>>
}