@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult

@Serializable
data class LoginResponse(
    @SerialName("userInfo")
    val userInfo: UserInfo? = null,
    @SerialName("menuInfo")
    val menuList: List<MenuInfoResponse> = emptyList()
)

@Serializable
data class UserInfo(
    @SerialName("userNm")
    val userName: String = ""
)

fun LoginResponse.toDomain(): LoginResult =
    LoginResult(
        userName = userInfo?.userName ?: "",
        menuList =
            menuList
                .filter { it.menuLevel > 0 }
                .map { it.toDomain() }
    )