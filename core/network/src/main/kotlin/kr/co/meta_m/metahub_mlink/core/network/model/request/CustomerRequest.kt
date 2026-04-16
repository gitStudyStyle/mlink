@file:OptIn(InternalSerializationApi::class)
package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT

@Serializable
data class CustomerRequest(
    val projCd: String = "",
    val mallId: String = "",
    val loginUserId: String,
    val name: String = "",
    val phone: String = "",
    val pageNo: String,
    val pageRow: String = PAGE_ROW_COUNT
)