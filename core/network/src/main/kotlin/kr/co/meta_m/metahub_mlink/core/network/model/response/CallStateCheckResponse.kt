@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.callprocess.CallStateCheck

@Serializable
data class CallStateCheckResponse(
    val state: Boolean = false,
    val agentState: Boolean = false
)

fun CallStateCheckResponse.toDomain(): CallStateCheck = CallStateCheck(
    state = state,
    agentState = agentState
)