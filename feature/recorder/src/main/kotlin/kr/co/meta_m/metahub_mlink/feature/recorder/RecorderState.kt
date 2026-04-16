package kr.co.meta_m.metahub_mlink.feature.recorder

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class RecorderState {
    IDLE,
    RECORDING,
    RECORDING_COMPLETED
}

/**
 * - RecorderService의 실제 RecorderState를 RecorderViewModel에 전달.
 * - RecorderScreen은 RecorderViewModel을 통해 RecorderState를 구독하고 화면 갱신.
 * - RecorderNotification 및 RecorderScreen과 실제 녹음을 담당하는 RecorderService가 RecorderState를 참조하여 녹음 상태를 관리.
 */
internal object RecorderStateBus {
    private val _state = MutableStateFlow(RecorderState.IDLE)
    val state = _state.asStateFlow()

    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis = _elapsedMillis.asStateFlow()

    private val _filePath = MutableStateFlow<String?>(null)
    val filePath = _filePath.asStateFlow()

    private val _mediaUriString = MutableStateFlow<String?>(null)
    val mediaUriString = _mediaUriString.asStateFlow()

    fun setFilePath(filePath: String?) {
        _filePath.value = filePath
    }

    fun setMediaUriString(mediaUriString: String?) {
        _mediaUriString.value = mediaUriString
    }

    fun clearFilePath() {
        _filePath.value = null
        _mediaUriString.value = null
    }

    fun setRecorderState(state: RecorderState) {
        _state.value = state
    }

    fun setElapsedMillis(elapsedMillis: Long) {
        _elapsedMillis.value = elapsedMillis
    }

    fun resetElapsedMillis() {
        _elapsedMillis.value = 0L
    }
}