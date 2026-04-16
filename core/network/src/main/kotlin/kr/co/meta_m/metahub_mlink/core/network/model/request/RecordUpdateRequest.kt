@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class RecordUpdateRequest(
    val projCd: String,
    val uid: String,
    val recFileNm: String,
    val updatedAt: String
)
