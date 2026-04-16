package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenCheckResponse(
    @SerialName("state")
    val state: String
)
