package kr.co.meta_m.metahub_mlink.core.model.menu

import kotlinx.serialization.Serializable

@Serializable
data class Menu(
    val menuName: String,
    val menuRoute: String,
    val menuIconUrl: String = "",
    val mainMenuFlag: Boolean = false
)