@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class RecordingsRequest(
    val projCd: String,
    val counsId: String = "",
    val pageNo: Int = 0,
    val pageRow: Int = 50
)

