package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallProcessResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallStateCheckResponse

interface CallProcessNetworkDataSource {
    suspend fun callStateCheck(projCd: String, userCd: String, div: String): ApiResponse<BaseResponse<CallStateCheckResponse>>

    suspend fun beforeCallProcess(
        projCd: String,
        userCd: String,
        myTelNo: String,
        custTelNo: String,
        idx: String,
        uid: String? = null,
        type: String,
        state: String,
        createdAt: String
    ): ApiResponse<BaseResponse<CallProcessResponse>>

    suspend fun afterCallProcess(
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
    ): ApiResponse<BaseResponse<CallProcessResponse>>
}