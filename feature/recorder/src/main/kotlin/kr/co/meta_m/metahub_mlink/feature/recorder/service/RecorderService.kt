package kr.co.meta_m.metahub_mlink.feature.recorder.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Intent
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import androidx.core.net.toUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.notifications.RecorderNotification
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.feature.recorder.R
import kr.co.meta_m.metahub_mlink.feature.recorder.RecorderState
import kr.co.meta_m.metahub_mlink.feature.recorder.RecorderStateBus
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecorderService : Service() {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    private var mediaStoreUri: Uri? = null

    private var parcelFileDescriptor: ParcelFileDescriptor? = null
    private var recordingStartTimeMillis: Long = 0L

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ticketJob: Job? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_START -> startRecording()
            ACTION_STOP -> stopRecording()
            ACTION_DELETE -> recordingStopAndDelete()
            ACTION_RESET -> recorderReset()
        }
        return START_STICKY
    }

    private fun startRecording() {
        if (recorder != null) return

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.KOREA).format(Date())
        val fileName = "mlink_$timeStamp.m4a"

        val mediaRecorder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, AUDIO_MIME_TYPE)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, recordingsRelativePath() + "/Mlink")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            val resolver = contentResolver
            mediaStoreUri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            parcelFileDescriptor = mediaStoreUri?.let { resolver.openFileDescriptor(it, "w") }

            val fileDescription =
                parcelFileDescriptor?.fileDescriptor ?: run {
                    mediaStoreUri?.let { runCatching { resolver.delete(it, null, null) } }
                    return
                }

            runCatching {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mediaRecorder.setAudioSamplingRate(AUDIO_SAMPLING_RATE)
                mediaRecorder.setAudioEncodingBitRate(AUDIO_ENCODING_BIT_RATE)
                mediaRecorder.setAudioChannels(AUDIO_CHANNEL_MONO)
                mediaRecorder.setOutputFile(fileDescription)
                mediaRecorder.prepare()
                mediaRecorder.start()
            }.onSuccess {
                recorder = mediaRecorder
                showNotification()
            }.onFailure {
                runCatching { mediaRecorder.release() }
                mediaStoreUri?.let { runCatching { resolver.delete(it, null, null) } }
                mediaStoreUri = null
                runCatching { parcelFileDescriptor?.close() }
                parcelFileDescriptor = null
            }
        } else {
            val dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir
            outputFile = File(dir, fileName)

            runCatching {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mediaRecorder.setAudioSamplingRate(AUDIO_SAMPLING_RATE)
                mediaRecorder.setAudioEncodingBitRate(AUDIO_ENCODING_BIT_RATE)
                mediaRecorder.setAudioChannels(AUDIO_CHANNEL_MONO)
                mediaRecorder.setOutputFile(outputFile!!.absolutePath)
                mediaRecorder.prepare()
                mediaRecorder.start()
            }.onSuccess {
                recorder = mediaRecorder
                showNotification()
            }.onFailure {
                runCatching { mediaRecorder.release() }
                outputFile = null
            }
        }
    }

    private fun showNotification() {
        recordingStartTimeMillis = System.currentTimeMillis()
        RecorderStateBus.setRecorderState(RecorderState.RECORDING)
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                putExtra(NavigationRoutes.EXTRA_MAIN_ROUTE, NavigationRoutes.RECORDER.route)
            } ?: Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(packageName)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                putExtra(NavigationRoutes.EXTRA_MAIN_ROUTE, NavigationRoutes.RECORDER.route)
            }
        val contentPendingIntent =
            PendingIntent.getActivity(
                this,
                REQ_CONTENT,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val stopPendingIntent =
            PendingIntent.getService(
                this,
                REQ_STOP,
                Intent(this, RecorderService::class.java).apply {
                    action = ACTION_STOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val deletePendingIntent =
            PendingIntent.getService(
                this,
                REQ_DELETE,
                Intent(this, RecorderService::class.java).apply {
                    action = ACTION_DELETE
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        startForeground(
            RecorderNotification.NOTIFICATION_ID,
            RecorderNotification.buildRecording(
                context = this,
                contentTitle = getString(R.string.feature_recorder_notification_content_title),
                contentText = getString(R.string.feature_recorder_notification_content_string),
                startTimeMillis = recordingStartTimeMillis,
                contentIntent = contentPendingIntent,
                stopActionTitle = getString(R.string.feature_recorder_stop_recording),
                stopActionIntent = stopPendingIntent,
                deleteActionTitle = getString(R.string.feature_recorder_file_delete),
                deleteActionIntent = deletePendingIntent
            )
        )
        startTicket()
    }

    private fun stopRecording() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        RecorderStateBus.setRecorderState(RecorderState.RECORDING_COMPLETED)

        ticketJob?.cancel()
        ticketJob = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { parcelFileDescriptor?.close() }
            parcelFileDescriptor = null
            mediaStoreUri?.let { uri ->
                val values =
                    ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }
                runCatching { contentResolver.update(uri, values, null, null) }
                RecorderStateBus.setMediaUriString(uri.toString())
            }
            mediaStoreUri = null
        } else {
            outputFile?.let { file ->
                android.media.MediaScannerConnection.scanFile(
                    this,
                    arrayOf(file.absolutePath),
                    arrayOf(AUDIO_MIME_TYPE),
                    null
                )
                RecorderStateBus.setFilePath(file.absolutePath)
            }
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun recordingStopAndDelete() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        RecorderStateBus.setRecorderState(RecorderState.IDLE)

        ticketJob?.cancel()
        ticketJob = null
        RecorderStateBus.resetElapsedMillis()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { parcelFileDescriptor?.close() }
            parcelFileDescriptor = null

            val targetUri: Uri? =
                mediaStoreUri ?: RecorderStateBus.mediaUriString.value?.let {
                    runCatching { it.toUri() }.getOrNull()
                }
            targetUri?.let { uri ->
                runCatching { contentResolver.delete(uri, null, null) }
            }
            mediaStoreUri = null
            RecorderStateBus.clearFilePath()
        } else {
            val path = outputFile?.absolutePath ?: RecorderStateBus.filePath.value
            path?.let { runCatching { File(it).delete() } }
            outputFile = null
            RecorderStateBus.clearFilePath()
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startTicket() {
        ticketJob?.cancel()
        ticketJob =
            serviceScope.launch {
                while (isActive && recorder != null) {
                    val elapsed = System.currentTimeMillis() - recordingStartTimeMillis
                    RecorderStateBus.setElapsedMillis(elapsed)
                    delay(200L)
                }
            }
    }

    private fun recorderReset() {
        RecorderStateBus.setRecorderState(RecorderState.IDLE)
        RecorderStateBus.resetElapsedMillis()
    }

    @SuppressLint("InlinedApi")
    private fun recordingsRelativePath(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Environment.DIRECTORY_RECORDINGS
        } else {
            Environment.DIRECTORY_MUSIC
        }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        ticketJob?.cancel()
        ticketJob = null
        serviceScope.coroutineContext.cancel()
    }

    companion object {
        const val ACTION_START = "kr.co.meta_m.metahub_mlink.feature.recorder.service.action.START"
        const val ACTION_STOP = "kr.co.meta_m.metahub_mlink.feature.recorder.service.action.STOP"
        const val ACTION_DELETE = "kr.co.meta_m.metahub_mlink.feature.recorder.service.action.DELETE"
        const val ACTION_RESET = "kr.co.meta_m.metahub_mlink.feature.recorder.service.action.RESET"

        private const val AUDIO_SAMPLING_RATE = 48_000
        private const val AUDIO_ENCODING_BIT_RATE = 160_000
        private const val AUDIO_CHANNEL_MONO = 1
        private const val AUDIO_MIME_TYPE = "audio/mp4"

        private const val REQ_STOP = 101
        private const val REQ_DELETE = 102
        private const val REQ_CONTENT = 103
    }
}