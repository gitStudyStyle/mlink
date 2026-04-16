package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.LoginRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.UpdateLoginStateRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.UpdateTokenRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.LoginResponse
import kr.co.meta_m.metahub_mlink.core.network.service.LoginApiService
import javax.inject.Inject

internal class LoginNetworkDataSourceImpl @Inject constructor(
    private val loginApiService: LoginApiService
) : LoginNetworkDataSource {
    override suspend fun login(
        id: String,
        password: String,
        fcmToken: String,
        projCd: String,
        hpNo: String
    ): ApiResponse<BaseResponse<LoginResponse>> {
        val requestBody =
            LoginRequest(
                projCd = projCd,
                userCd = id,
                userPs = password,
                fcmToken = fcmToken,
                hpNo = hpNo
            )
        return loginApiService.login(requestBody)
    }

    override suspend fun updateLoginState(
        projCd: String,
        userCd: String,
        mobileLoginYn: String
    ): ApiResponse<BaseResponse<Unit>> {
        val requestBody = UpdateLoginStateRequest(
            projCd = projCd,
            userCd = userCd,
            mobileLoginYn = mobileLoginYn
        )
        return loginApiService.updateLoginState(requestBody)
    }

    override suspend fun updateToken(
        projCd: String,
        userCd: String,
        fcmToken: String,
        time: String
    ): ApiResponse<BaseResponse<Unit>> {
        val requestBody = UpdateTokenRequest(
            projCd = projCd,
            userCd = userCd,
            fcmToken = fcmToken,
            time = time
        )
        return loginApiService.updateToken(requestBody)
    }
}