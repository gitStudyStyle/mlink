package kr.co.meta_m.metahub_mlink.core.playercontroller

import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

data class PlaybackUiState(
    val selected: RecordingFile? = null,
    val isPlaying: Boolean = false,
    val durationMillis: Int = 0,
    val currentPositionMillis: Int = 0
)