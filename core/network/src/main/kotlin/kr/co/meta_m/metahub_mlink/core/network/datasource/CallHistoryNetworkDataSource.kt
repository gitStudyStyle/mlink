package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.CallHistoryResponse

interface CallHistoryNetworkDataSource {
    suspend fun fetchCallHistory(
        projCd: String,
        userCd: String,
        phoneNumber: String,
        custNm: String,
        fromDt: String,
        toDt: String,
        pageNo: String
    ): ApiResponse<BaseResponse<CallHistoryResponse>>
}