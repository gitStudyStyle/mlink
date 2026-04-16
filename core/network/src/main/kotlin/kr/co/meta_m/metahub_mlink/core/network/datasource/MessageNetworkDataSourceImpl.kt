package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.MessageHistoryRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.MessageHistoryResponse
import kr.co.meta_m.metahub_mlink.core.network.service.MessageApiService
import kr.co.meta_m.metahub_mlink.core.network.util.toPlain
import javax.inject.Inject

internal class MessageNetworkDataSourceImpl @Inject constructor(
    private val messageApiService: MessageApiService
) : MessageNetworkDataSource {
    override suspend fun fetchMessageList(
        projCd: String,
        loginId: String,
        type: String,
        startDate: String,
        endDate: String,
        pageNo: String
    ): ApiResponse<BaseResponse<MessageHistoryResponse>> {
        val requestBody =
            MessageHistoryRequest(
                projCd = projCd,
                userCd = loginId,
                type = type,
                startDate = startDate,
                endtDate = endDate,
                pageNo = pageNo
            )
        return messageApiService.fetchMessageHistoryList(requestBody)
    }

    override suspend fun sendMessage(
        projCd: String,
        loginId: String,
        type: String,
        contents: String,
        destNumber: String,
        senderNumber: String
    ) {
        val parts =
            mapOf(
                "projCd" to projCd.toPlain(),
                "sendChannel" to "Mobile".toPlain(),
                "ioFlag" to "O".toPlain(),
                "type" to type.toPlain(),
                "message" to contents.toPlain(),
                "status" to "0".toPlain(),
                "destNumber" to destNumber.toPlain(),
                "sendNumber" to senderNumber.toPlain(),
                "senderId" to loginId.toPlain()
            )
        messageApiService.sendMessageLog(parts)
    }
}