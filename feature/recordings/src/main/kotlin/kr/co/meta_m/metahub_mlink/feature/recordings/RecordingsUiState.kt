package kr.co.meta_m.metahub_mlink.feature.recordings

import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

internal data class RecordingsUiState(
    val all: List<RecordingFile> = emptyList(),
    val normal: List<RecordingFile> = emptyList(),
    val faceToFace: List<RecordingFile> = emptyList()
)