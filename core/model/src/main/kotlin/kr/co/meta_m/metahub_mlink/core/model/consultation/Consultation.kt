package kr.co.meta_m.metahub_mlink.core.model.consultation

import kotlinx.serialization.Serializable

@Serializable
data class Consultation(
    val name: String,
    val consultationName: String,
    val consultationDate: String
)