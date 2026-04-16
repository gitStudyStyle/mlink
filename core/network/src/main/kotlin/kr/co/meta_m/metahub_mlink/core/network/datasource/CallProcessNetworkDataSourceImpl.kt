package kr.co.meta_m.metahub_mlink.core.network.datasource

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallAfterProcessRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallBeforeProcessRequest
import kr.co.meta_m.metahub_mlink.core.network.model.request.CallStateCheckRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallProcessResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallStateCheckResponse
import kr.co.meta_m.metahub_mlink.core.network.service.CallProcessApiService
import timber.log.Timber
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class CallProcessNetworkDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val callProcessApiService: CallProcessApiService,
    private val loginPreferenceDataSource: LoginPreferenceDataSource
) : CallProcessNetworkDataSource {
    override suspend fun callStateCheck(projCd: String, userCd: String, div: String): ApiResponse<BaseResponse<CallStateCheckResponse>> {
        val currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val requestBody = CallStateCheckRequest(
            projCd = projCd,
            userCd = userCd,
            div = div,
            time = currentTime
        )

        val mobileLoginYn = loginPreferenceDataSource.getMobileLoginYn().first()
        if (mobileLoginYn != "Y") {
            runBlocking {
                FileLogger.logToFile(
                    context,
                    "Mobile login is not completed - div: $div, mobileLoginYn: $mobileLoginYn"
                )
            }
            return ApiResponse.Error(
                code = "MOBILE_NOT_LOGINED",
                message = "Mobile login is not completed"
            )
        }

        return callProcessApiService.checkCallState(requestBody)
    }

    override suspend fun beforeCallProcess(
        projCd: String,
        userCd: String,
        myTelNo: String,
        custTelNo: String,
        idx: String,
        uid: String?,
        type: String,
        state: String,
        createdAt: String
    ): ApiResponse<BaseResponse<CallProcessResponse>> {
        val requestBody =
            CallBeforeProcessRequest(
                projCd = projCd,
                userCd = userCd,
                myTelNo = myTelNo,
                custTelNo = custTelNo,
                idx = idx,
                uid = uid,
                type = type,
                state = state,
                createdAt = createdAt
            )
        return callProcessApiService.beforeCallProcess(requestBody)
    }

    override suspend fun afterCallProcess(
        projCd: String,
        userCd: String,
        myTelNo: String,
        custTelNo: String,
        idx: String,
        type: String,
        uid: String,
        state: String,
        updatedAt: String,
        recFileNm: String
    ): ApiResponse<BaseResponse<CallProcessResponse>> {
        val requestBody =
            CallAfterProcessRequest(
                projCd = projCd,
                userCd = userCd,
                myTelNo = myTelNo,
                custTelNo = custTelNo,
                idx = idx,
                type = type,
                uid = uid,
                state = state,
                updatedAt = updatedAt,
                recFileNm = recFileNm
            )
        return callProcessApiService.afterCallProcess(requestBody)
    }
}