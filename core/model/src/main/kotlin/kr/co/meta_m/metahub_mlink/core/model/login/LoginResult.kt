package kr.co.meta_m.metahub_mlink.core.model.login

import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.menu.Menu

@Serializable
data class LoginResult(
    val userName: String,
    val menuList: List<Menu>
)