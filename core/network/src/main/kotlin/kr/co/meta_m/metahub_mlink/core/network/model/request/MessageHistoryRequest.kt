@file:OptIn(InternalSerializationApi::class)
package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT

@Serializable
data class MessageHistoryRequest(
    val projCd: String = "",
    val teamCd: String = "",
    val userCd: String,
    val startDate: String,
    val endtDate: String,
    val type: String,
    val destPhone: String = "",
    val sendPhone: String = "",
    val pageNo: String,
    val pageRow: String = PAGE_ROW_COUNT
)