@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class CallAfterProcessRequest(
    val projCd: String = "",
    val userCd: String,
    val myTelNo: String,
    val custTelNo: String,
    val idx: String,
    val type: String,
    val uid: String,
    val state: String,
    val updatedAt: String,
    val recFileNm: String
)