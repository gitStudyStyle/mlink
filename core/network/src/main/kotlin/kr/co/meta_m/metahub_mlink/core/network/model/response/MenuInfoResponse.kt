@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.menu.Menu

@Serializable
data class MenuInfoResponse(
    @SerialName("level")
    val menuLevel: Int,
    @SerialName("targetId")
    val menuRoute: String,
    @SerialName("program")
    val menuIconUrl: String,
    @SerialName("menuNm")
    val menuName: String,
    @SerialName("mainFlag")
    val mainMenuFlag: Boolean
)

fun MenuInfoResponse.toDomain(): Menu =
    Menu(
        menuName = menuName,
        menuRoute = menuRoute,
        menuIconUrl = menuIconUrl,
        mainMenuFlag = mainMenuFlag
    )