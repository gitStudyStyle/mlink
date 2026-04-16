package kr.co.meta_m.metahub_mlink.feature.recorder

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat.startForegroundService
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.isActive
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkInputDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkLabel
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue03
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.feature.recorder.service.RecorderService

@Composable
fun RecorderScreen(modifier: Modifier = Modifier) {
    val viewModel: RecorderViewModel = hiltViewModel()
    val recorderState by viewModel.state.collectAsStateWithLifecycle()
    val elapsedMillis by viewModel.elapsedTime.collectAsStateWithLifecycle()

    RecorderScreenContents(
        modifier = modifier,
        recorderState = recorderState,
        elapsedMillis = elapsedMillis
    )
}

@Composable
private fun RecorderScreenContents(
    modifier: Modifier = Modifier,
    recorderState: RecorderState = RecorderState.IDLE,
    elapsedMillis: Long = 0L
) {
    val context = LocalContext.current
    var showRecorderStateResetDialog by remember { mutableStateOf(false) }
    var showFileUploadDialog by remember { mutableStateOf(false) }
    var customerName by rememberSaveable { mutableStateOf("") }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        /**
         * - 현재 Recording State에 따라 blink 여부를 결정하도록 수정
         * - Recording State를 Hoisting 하여 상위 Compose 함수에서 State 처리
         * - Recording 시 Notification 출력
         * - Recording 시 Background Process 고려
         * - WorkManager 를 통한 녹음 및 Notification 에서 WorkManager 제어 방법 검토
         * - 녹음 완료 시 파일업로드, 파일삭제 Process
         */

        MlinkTopAppBar(title = stringResource(R.string.feature_recorder_title))

        MlinkLabel(
            title =
                when (recorderState) {
                    RecorderState.IDLE -> stringResource(R.string.feature_recorder_state_idle)
                    RecorderState.RECORDING -> stringResource(R.string.feature_recorder_state_recording)
                    RecorderState.RECORDING_COMPLETED -> stringResource(R.string.feature_recorder_state_complete)
                }
        )

        RecorderContent(
            modifier = Modifier.weight(1f),
            recorderState = recorderState,
            elapsedMillis = elapsedMillis
        )

        RecorderButton(
            recorderState = recorderState,
            onRecordStart = {
                // 녹음 시작
                startRecording(context)
            },
            onRecordStop = {
                // 녹음 정지
                stopRecording(context)
            },
            onRecordReset = {
                showRecorderStateResetDialog = true
            },
            onRecordUpload = {
                showFileUploadDialog = true
            }
        )
    }

    if (showRecorderStateResetDialog) {
        MlinkCommonDialog(
            text = stringResource(R.string.feature_recorder_state_reset_dialog_title),
            confirmButtonText = stringResource(R.string.feature_recorder_file_delete),
            onConfirmButtonClick = {
                showRecorderStateResetDialog = false
                val intent =
                    Intent(context, RecorderService::class.java).apply {
                        setAction(RecorderService.ACTION_DELETE)
                    }
                context.startService(intent)
            },
            dismissButtonText = stringResource(R.string.feature_recorder_reset),
            onDismissButtonClick = {
                showRecorderStateResetDialog = false
                resetRecording(context)
            },
            properties =
                DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
            onDismissRequest = { showRecorderStateResetDialog = false }
        )
    }

    if (showFileUploadDialog) {
        MlinkInputDialog(
            text = stringResource(R.string.feature_recorder_customer_name),
            onValueChange = { customerName = it },
            placeholder = stringResource(R.string.feature_recorder_customer_name_stringholder),
            confirmButtonText = stringResource(R.string.feature_recorder_file_send_dialog_send),
            onConfirmButtonClick = { name ->
                customerName = name
                showFileUploadDialog = false
                resetRecording(context)
            },
            dismissButtonText = stringResource(R.string.feature_recorder_file_send_dialog_cancel),
            onDismissButtonClick = {
                showFileUploadDialog = false
            },
            properties =
                DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
            onDismissRequest = { showFileUploadDialog = false }
        )
    }
}

@Composable
private fun RecorderContent(
    modifier: Modifier = Modifier,
    recorderState: RecorderState = RecorderState.IDLE,
    elapsedMillis: Long = 0L
) {
    val context = LocalContext.current
    Column(
        modifier =
            modifier
                .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier =
                Modifier
                    .padding(top = 76.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 23.dp),
            contentAlignment = Alignment.Center
        ) {
            val onAlpha = remember { Animatable(0f) }
            LaunchedEffect(recorderState) {
                if (recorderState == RecorderState.RECORDING) {
                    while (isActive) {
                        onAlpha.animateTo(
                            targetValue = 0.2f,
                            animationSpec =
                                tween(
                                    durationMillis = 350,
                                    easing = LinearEasing
                                )
                        )
                        onAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec =
                                tween(
                                    durationMillis = 350,
                                    easing = LinearEasing
                                )
                        )
                    }
                } else {
                    onAlpha.snapTo(0f)
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(66.12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.feature_recorder_audio_wave_off),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(66.12.dp)
                            .alpha(1f),
                    contentScale = ContentScale.FillBounds
                )

                if (recorderState == RecorderState.RECORDING) {
                    Image(
                        painter = painterResource(R.drawable.feature_recorder_audio_wave_on),
                        contentDescription = null,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(66.12.dp)
                                .alpha(onAlpha.value),
                        contentScale = ContentScale.FillBounds
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .size(167.35.dp)
                        .border(
                            width = 1.dp,
                            color = M_Blue02,
                            shape = CircleShape
                        )
                        .padding(21.dp)
                        .background(
                            color = M_Blue01,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable {
                            when (recorderState) {
                                RecorderState.IDLE -> {
                                    startRecording(context)
                                }

                                RecorderState.RECORDING -> {
                                    stopRecording(context)
                                }

                                RecorderState.RECORDING_COMPLETED -> {}
                            }
                        },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.feature_recorder_ic),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .size(
                                width = 34.dp,
                                height = 52.7.dp
                            )
                )
            }
        }

        Text(
            text =
                if (recorderState == RecorderState.IDLE) {
                    stringResource(R.string.feature_recorder_duration_idle)
                } else {
                    formatElapsed(elapsedMillis)
                },
            modifier =
                Modifier
                    .padding(top = 20.dp),
            style = MLinkTheme.typography.robotoMedium20,
            color = M_Text01
        )

        if (recorderState == RecorderState.RECORDING || recorderState == RecorderState.RECORDING_COMPLETED) {
            Text(
                text =
                    if (recorderState == RecorderState.RECORDING) {
                        stringResource(R.string.feature_recorder_state_recording)
                    } else {
                        stringResource(R.string.feature_recorder_state_complete)
                    },
                modifier =
                    Modifier
                        .padding(top = 7.dp),
                style = MLinkTheme.typography.notoSansMedium16,
                color = M_Blue03
            )
        }
    }
}

@Composable
private fun RecorderButton(
    recorderState: RecorderState = RecorderState.IDLE,
    onRecordStart: () -> Unit = {},
    onRecordStop: () -> Unit = {},
    onRecordReset: () -> Unit = {},
    onRecordUpload: () -> Unit = {}
) {
    Row(
        modifier =
            Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp)
                .fillMaxWidth()
                .height(52.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (recorderState == RecorderState.RECORDING_COMPLETED) {
            MlinkButton(
                onClick = { onRecordReset() },
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
            ) {
                Text(
                    text = stringResource(R.string.feature_recorder_reset),
                    style = MLinkTheme.typography.notoSansSemibold16
                )
            }

            MlinkButton(
                onClick = { onRecordUpload() },
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
            ) {
                Text(
                    text = stringResource(R.string.feature_recorder_file_upload),
                    style = MLinkTheme.typography.notoSansSemibold16
                )
            }
        } else {
            MlinkButton(
                onClick = {
                    if (recorderState == RecorderState.RECORDING) {
                        onRecordStop()
                    } else {
                        onRecordStart()
                    }
                },
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
            ) {
                Text(
                    text =
                        if (recorderState == RecorderState.RECORDING) {
                            stringResource(R.string.feature_recorder_stop_recording)
                        } else {
                            stringResource(R.string.feature_recorder_start_recording)
                        },
                    style = MLinkTheme.typography.notoSansSemibold16
                )
            }
        }
    }
}

private fun startRecording(context: Context) {
    val intent =
        Intent(context, RecorderService::class.java).apply {
            setAction(RecorderService.ACTION_START)
        }
    startForegroundService(context, intent)
}

private fun stopRecording(context: Context) {
    val intent =
        Intent(context, RecorderService::class.java).apply {
            setAction(RecorderService.ACTION_STOP)
        }
    context.startService(intent)
}

private fun resetRecording(context: Context) {
    val intent =
        Intent(context, RecorderService::class.java).apply {
            setAction(RecorderService.ACTION_RESET)
        }
    context.startService(intent)
}

private fun formatElapsed(elapsedMillis: Long): String {
    val totalSeconds = (elapsedMillis / 1000).coerceAtLeast(0)
    val hour = totalSeconds / 3600
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d:%02d".format(hour, minutes, seconds)
}

@DevicePreviews
@Composable
private fun RecorderScreenPreview() {
    MetahubMlinkTheme {
        RecorderScreenContents()
    }
}