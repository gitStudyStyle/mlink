@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class UpdateTokenRequest(
    val projCd: String,
    val userCd: String,
    val fcmToken: String,
    val time: String
)
