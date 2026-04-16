package kr.co.meta_m.metahub_mlink.core.playercontroller

import kotlinx.coroutines.flow.StateFlow
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

interface
PlayerController {
    val state: StateFlow<PlaybackUiState>

    fun select(item: RecordingFile)

    fun togglePlayPause()

    fun onStop()

    fun clear()
}