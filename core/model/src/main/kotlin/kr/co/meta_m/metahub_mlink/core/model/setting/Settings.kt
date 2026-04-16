package kr.co.meta_m.metahub_mlink.core.model.setting

import kotlinx.serialization.Serializable

@Serializable
data class Settings(
    val recordFilePath: String,
    val autoFileSendDelay: Long,
    val autoFileSendEnabled: Boolean,
    val popUpEnabled: Boolean,
    val companyName: String
)