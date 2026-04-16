@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val code: String,
    val message: String,
    val data: T
)