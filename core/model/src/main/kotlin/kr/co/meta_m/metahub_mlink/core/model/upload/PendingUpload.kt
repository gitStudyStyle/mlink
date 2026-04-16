package kr.co.meta_m.metahub_mlink.core.model.upload

data class PendingNormalUpload(
    val id: Long = 0L,
    val projCd: String,
    val uid: String,
    val recFileNm: String,
    val uploadPath: String
)