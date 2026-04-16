package kr.co.meta_m.metahub_mlink.core.playercontroller

import android.content.ContentUris
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import java.io.File
import javax.inject.Inject

internal class PlayerControllerImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : PlayerController {
    private val _state = MutableStateFlow(PlaybackUiState())
    override val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val mediaPlayer = MediaPlayer()
    private val scope = CoroutineScope(Dispatchers.Default)
    private var tickerJob: Job? = null

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val audioAttrs =
        AudioAttributes
            .Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    private val focusRequest: AudioFocusRequest =
        AudioFocusRequest
            .Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(audioAttrs)
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pauseInternal()

                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                        runCatching { mediaPlayer.setVolume(0.2f, 0.2f) }

                    AudioManager.AUDIOFOCUS_GAIN ->
                        runCatching { mediaPlayer.setVolume(1f, 1f) }
                }
            }
            .build()

    override fun select(item: RecordingFile) {
        _state.value =
            _state.value.copy(
                selected = item,
                isPlaying = false,
                durationMillis = 0,
                currentPositionMillis = 0
            )
        startPlayback(item)
    }

    override fun togglePlayPause() {
        val st = _state.value
        if (st.selected == null) return
        if (st.isPlaying) pauseInternal() else resumeInternal()
    }

    override fun onStop() {
        pauseInternal()
    }

    override fun clear() {
        stopTicker()
        runCatching { mediaPlayer.reset() }
        abandonFocus()
        _state.value =
            _state.value.copy(
                selected = null,
                isPlaying = false,
                durationMillis = 0,
                currentPositionMillis = 0
            )
    }

    private fun resolvePlayableUri(item: RecordingFile): Uri? {
        return findUriByFileName(item.name)
    }

    private fun findUriByFileName(fileName: String): Uri? {
        val contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val recordFilePath = runBlocking {
            appConfigPreferenceDataSource.getRecordFilePath().first()
        }.trimStart('/')

        // Android Q 이상: RELATIVE_PATH + DISPLAY_NAME으로 검색
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.Audio.Media._ID)
            val selection = "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf("%$recordFilePath%", fileName)

            runCatching {
                context.contentResolver.query(
                    contentUri,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        return ContentUris.withAppendedId(contentUri, id)
                    }
                }
            }
        } else {
            // Android Q 미만: DATA 경로로 검색
            val projection = arrayOf(MediaStore.Audio.Media._ID)
            val selection = "${MediaStore.Audio.Media.DATA} LIKE ? AND ${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf("%$recordFilePath%", fileName)

            runCatching {
                context.contentResolver.query(
                    contentUri,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        return ContentUris.withAppendedId(contentUri, id)
                    }
                }
            }
        }

        // 경로로 못 찾으면 파일명만으로 재검색
        val fallbackProjection = arrayOf(MediaStore.Audio.Media._ID)
        val fallbackSelection = "${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
        val fallbackArgs = arrayOf(fileName)

        return runCatching {
            context.contentResolver.query(
                contentUri,
                fallbackProjection,
                fallbackSelection,
                fallbackArgs,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                    ContentUris.withAppendedId(contentUri, id)
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun startPlayback(item: RecordingFile) {
        runCatching { mediaPlayer.reset() }
        mediaPlayer.setAudioAttributes(audioAttrs)

        val granted = audioManager.requestAudioFocus(focusRequest)
        if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return

        val uri = resolvePlayableUri(item)
        if (uri == null) {
            scope.launch(Dispatchers.Main) {
                Toast.makeText(context, "녹취파일을 찾을 수 없습니다", Toast.LENGTH_SHORT).show()
            }
            abandonFocus()
            _state.value =
                _state.value.copy(
                    selected = null,
                    isPlaying = false,
                    durationMillis = 0,
                    currentPositionMillis = 0
                )
            return
        }

        runCatching { mediaPlayer.setDataSource(context, uri) }
        mediaPlayer.setOnPreparedListener { player ->
            _state.value =
                _state.value.copy(
                    durationMillis = player.duration,
                    isPlaying = true,
                    currentPositionMillis = 0
                )
            player.start()
            startTicker()
        }
        mediaPlayer.setOnCompletionListener {
            stopTicker()
            _state.value =
                _state.value.copy(
                    isPlaying = false,
                    currentPositionMillis = _state.value.durationMillis
                )
            abandonFocus()
        }
        runCatching { mediaPlayer.prepareAsync() }
    }

    private fun resumeInternal() {
        if (_state.value.selected == null) return
        runCatching { mediaPlayer.start() }
        _state.value = _state.value.copy(isPlaying = true)
        startTicker()
    }

    private fun pauseInternal() {
        runCatching { if (mediaPlayer.isPlaying) mediaPlayer.pause() }
        _state.value = _state.value.copy(isPlaying = false)
        stopTicker()
        abandonFocus()
    }

    private fun startTicker() {
        stopTicker()
        tickerJob =
            scope.launch {
                while (_state.value.isPlaying) {
                    val pos = runCatching { mediaPlayer.currentPosition }.getOrDefault(0)
                    _state.value = _state.value.copy(currentPositionMillis = pos)
                    delay(200)
                }
            }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun abandonFocus() {
        runCatching { audioManager.abandonAudioFocusRequest(focusRequest) }
    }
}