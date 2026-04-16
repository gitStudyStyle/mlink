package kr.co.meta_m.metahub_mlink.core.model.record

data class RecordingFile(
    val mediaId: Long,
    val name: String,
    val durationMillis: Long,
    val dateAddedSec: Long,
    val relativePath: String?,
    val dataPath: String?,
    val contentUriString: String?
)