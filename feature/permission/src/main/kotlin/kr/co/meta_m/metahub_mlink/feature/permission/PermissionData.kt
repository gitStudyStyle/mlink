package kr.co.meta_m.metahub_mlink.feature.permission

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Stable

@Stable
internal data class PermissionData(
    @param:DrawableRes val icon: Int,
    val title: String,
    val description: String,
    val permission: String
) {
    companion object {
        fun getPermissionList(
            permissionIconList: List<Int>,
            permissionNameList: List<String>,
            permissionDescriptionList: List<String>,
            permissionList: List<String>
        ) = permissionIconList.indices.map { index ->
            PermissionData(
                icon = permissionIconList[index],
                title = permissionNameList[index],
                description = permissionDescriptionList[index],
                permission = permissionList[index]
            )
        }
    }
}