package kr.co.meta_m.metahub_mlink.feature.recordings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCircularLoadingDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkInputDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTab
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTabRow
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlaybackUiState
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.FileListItem
import kr.co.meta_m.metahub_mlink.core.ui.FileListItemChecker
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView
import kr.co.meta_m.metahub_mlink.core.ui.PlayingBar

// TODO: 대면건 서버 개발 완료 후 주석 해제
// private const val TAB_INDEX_ALL = 0
private const val TAB_INDEX_NORMAL = 0 // 현재는 일반 탭만 사용하므로 0으로 변경
// private const val TAB_INDEX_FACE_TO_FACE = 2

@Composable
fun RecordingsScreen(modifier: Modifier = Modifier) {
    val viewModel: RecordingsViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val playback = viewModel.playback.collectAsStateWithLifecycle().value
    val uploading = viewModel.uploading.collectAsStateWithLifecycle().value
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordingsViewModel.Event.UploadSuccess -> {
                    Toast.makeText(context, R.string.feature_recordings_upload_success, Toast.LENGTH_SHORT).show()
                    viewModel.refresh() // 업로드 성공 시 목록 재조회
                }

                is RecordingsViewModel.Event.UploadFailed -> {
                    Toast.makeText(context, R.string.feature_recordings_upload_failed, Toast.LENGTH_SHORT).show()
                    viewModel.refresh() // 업로드 실패 시 목록 재조회
                }
            }
        }
    }

    RecordingsScreenContents(
        modifier = modifier,
        fileListAll = uiState.all,
        fileListNormal = uiState.normal,
        fileListFaceToFace = uiState.faceToFace, // TODO: 대면건 서버 개발 완료 후 사용
        playback = playback,
        onSelect = { viewModel.select(it) },
        onToggle = { viewModel.togglePlayPause() },
        onUpload = { name -> viewModel.uploadFile(name) },
        onStopByLifecycle = { viewModel.onStop() },
        uploading = uploading
    )
}

@Composable
private fun RecordingsScreenContents(
    modifier: Modifier = Modifier,
    fileListAll: List<RecordingFile> = emptyList(),
    fileListNormal: List<RecordingFile> = emptyList(),
    fileListFaceToFace: List<RecordingFile> = emptyList(),
    playback: PlaybackUiState = PlaybackUiState(),
    onSelect: (RecordingFile) -> Unit = {},
    onToggle: () -> Unit = {},
    onUpload: (String) -> Unit = {},
    onStopByLifecycle: () -> Unit = {},
    uploading: Boolean = false
) {
    var showFileUploadDialog by remember { mutableStateOf(false) }
    var showNormalConfirmDialog by remember { mutableStateOf(false) }
    var customerName by rememberSaveable { mutableStateOf("") }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(color = M_White)
    ) {
        val coroutineScope = rememberCoroutineScope()
        val tabs = stringArrayResource(R.array.feature_recordings_tabs)
        val pagerState =
            rememberPagerState(
                pageCount = { tabs.size },
                initialPageOffsetFraction = 0f,
                initialPage = 0
            )
        val tabIndex = pagerState.currentPage

        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner) {
            val observer =
                LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) onStopByLifecycle()
                }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        MlinkTopAppBar(title = stringResource(R.string.feature_recordings_title))

        MlinkTabRow {
            tabs.forEachIndexed { index, title ->
                MlinkTab(
                    title = title,
                    selected = index == tabIndex,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    useLightBackground = true,
                    useAutoWidth = true
                )
            }
        }

        RecordingPager(
            pagerState = pagerState,
            fileListAll = fileListAll,
            fileListNormal = fileListNormal,
            fileListFaceToFace = fileListFaceToFace,
            selectedFile = playback.selected,
            onSelectedFile = { item -> onSelect(item) },
            modifier = Modifier.weight(1f)
        )

        if (playback.selected != null) {
            PlayingBar(
                fileName = playback.selected?.name ?: "",
                progress =
                    if (playback.durationMillis > 0) {
                        playback.currentPositionMillis.toFloat() / playback.durationMillis.toFloat()
                    } else {
                        0f
                    },
                isPlaying = playback.isPlaying,
                currentTimeMillis = playback.currentPositionMillis,
                durationMillis = playback.durationMillis,
                onPlayPause = onToggle,
                onSend = {
                    val selectedFile = playback.selected
                    // TODO: 대면건 서버 개발 완료 후 주석 해제
                    /*
                    if (selectedFile != null && fileListNormal.any { it.mediaId == selectedFile.mediaId }) {
                    */
                        // 현재는 일반건만 사용
                        showNormalConfirmDialog = true
                    /*
                    } else {
                        // 대면건: 기존 입력 다이얼로그
                        showFileUploadDialog = true
                    }
                    */
                }
            )
        }
    }

    if (uploading) {
        MlinkCircularLoadingDialog()
    }

    // 일반건 확인 다이얼로그
    if (showNormalConfirmDialog) {
        MlinkCommonDialog(
            text = "전송하시겠습니까?",
            confirmButtonText = "예",
            onConfirmButtonClick = {
                showNormalConfirmDialog = false
                onUpload("") // 일반건은 고객명 없이 전송
            },
            dismissButtonText = "아니오",
            onDismissButtonClick = { showNormalConfirmDialog = false },
            properties =
                DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
            onDismissRequest = { showNormalConfirmDialog = false }
        )
    }

    // TODO: 대면건 서버 개발 완료 후 주석 해제
    /*
    // 대면건 입력 다이얼로그
    if (showFileUploadDialog) {
        MlinkInputDialog(
            text = stringResource(R.string.feature_recordings_customer_name),
            onValueChange = { customerName = it },
            placeholder = stringResource(R.string.feature_recordings_customer_name_stringholder),
            confirmButtonText = stringResource(R.string.feature_recordings_send_file),
            onConfirmButtonClick = { name ->
                customerName = name
                showFileUploadDialog = false
                onUpload(name)
            },
            dismissButtonText = stringResource(android.R.string.cancel),
            onDismissButtonClick = { showFileUploadDialog = false },
            properties =
                DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
            onDismissRequest = { showFileUploadDialog = false }
        )
    }
    */
}

@Composable
private fun RecordingPager(
    pagerState: PagerState,
    fileListAll: List<RecordingFile>,
    fileListNormal: List<RecordingFile>,
    fileListFaceToFace: List<RecordingFile>,
    selectedFile: RecordingFile?,
    onSelectedFile: (RecordingFile) -> Unit,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        userScrollEnabled = true
    ) { pageIndex ->
        RecordingList(
            fileList =
                when (pageIndex) {
                    TAB_INDEX_NORMAL -> fileListNormal
                    // TODO: 대면건 서버 개발 완료 후 주석 해제
                    /*
                    TAB_INDEX_ALL -> fileListAll
                    TAB_INDEX_FACE_TO_FACE -> fileListFaceToFace
                    */
                    else -> fileListNormal // 현재는 일반건만 표시
                },
            selectedFile = selectedFile,
            onSelectedFile = onSelectedFile
        )
    }
}

@Composable
private fun RecordingList(
    fileList: List<RecordingFile>,
    selectedFile: RecordingFile?,
    onSelectedFile: (RecordingFile) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
    ) {
        if (fileList.isEmpty()) {
            MlinkEmptyView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(fileList.size) { index ->
                    val item = fileList[index]
                    val isSelected = selectedFile?.mediaId == item.mediaId

                    FileListItem(
                        fileName = item.name,
                        checker = FileListItemChecker.RadioButton,
                        isChecked = isSelected,
                        onClick = {
                            onSelectedFile(item)
                        }
                    )
                    if (index < fileList.size - 1) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = M_Line02
                        )
                    }
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun RecordingsScreenPreview() {
    MetahubMlinkTheme {
        RecordingsScreenContents()
    }
}