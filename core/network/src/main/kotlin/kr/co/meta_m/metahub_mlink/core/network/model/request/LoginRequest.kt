@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.request

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val projCd: String = "",
    val userCd: String,
    val userPs: String,
    val fcmToken: String,
    val hpNo: String = ""
)