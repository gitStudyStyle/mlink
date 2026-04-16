@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT

@Serializable
data class CallHistoryRequest(
    val projCd: String = "",
    val userCd: String,
    val custNm: String = "",
    val phone: String = "",
    val fromDt: String,
    val toDt: String,
    val pageNo: String,
    val pageRow: String = PAGE_ROW_COUNT
)