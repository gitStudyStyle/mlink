package kr.co.meta_m.metahub_mlink.core.data.repository

import kr.co.meta_m.metahub_mlink.core.model.callprocess.InboundResult
import kr.co.meta_m.metahub_mlink.core.model.callprocess.OutboundResult

interface CallProcessRepository {
    suspend fun inboundRinging(
        customerTelNumber: String,
        myTelNumber: String
    ): InboundResult

    suspend fun inboundOffhook(
        customerTelNumber: String,
        myTelNumber: String
    )

    suspend fun outboundOffhook(
        customerTelNumber: String,
        myTelNumber: String
    ): OutboundResult

    suspend fun onIdleFinalize(
        myTelNumber: String,
        direction: String,
        customerTelNumber: String?
    )

    suspend fun updateRecord(
        projCd: String,
        uid: String,
        recFileNm: String,
        updatedAt: String
    )

    suspend fun isPopUpEnabled(): Boolean
}