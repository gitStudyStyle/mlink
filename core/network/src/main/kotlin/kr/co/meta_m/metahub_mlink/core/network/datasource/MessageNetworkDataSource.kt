package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.MessageHistoryResponse

interface MessageNetworkDataSource {
    suspend fun fetchMessageList(
        projCd: String,
        loginId: String,
        type: String,
        startDate: String,
        endDate: String,
        pageNo: String
    ): ApiResponse<BaseResponse<MessageHistoryResponse>>

    suspend fun sendMessage(
        projCd: String,
        loginId: String,
        type: String,
        contents: String,
        destNumber: String,
        senderNumber: String
    )
}