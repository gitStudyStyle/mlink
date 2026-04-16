package kr.co.meta_m.metahub_mlink.feature.callhistory

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkOutlinedTextField
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlaybackUiState
import kr.co.meta_m.metahub_mlink.core.ui.CallHistoryListItem
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView
import kr.co.meta_m.metahub_mlink.core.ui.PlayingBar

@Composable
fun CallHistoryScreen(modifier: Modifier = Modifier) {
    val viewModel: CallHistoryViewModel = hiltViewModel()
    val pagingItems = viewModel.paging.collectAsLazyPagingItems()
    val playback = viewModel.playback.collectAsStateWithLifecycle(null).value
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is CallHistoryViewModel.Event.RecordingNotFound) {
                Toast
                    .makeText(context, R.string.feature_call_history_not_found_recording_file, Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) viewModel.onStop()
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    CallHistoryScreenContents(
        modifier = modifier,
        pagingItems = pagingItems,
        onSearch = {
            val phoneNumber = it.trim()
            viewModel.searchByPhoneNumber(phoneNumber)
        },
        onClearSearch = {
            viewModel.resetSearch()
        },
        onClickCallItem = {
            viewModel.playFromCall(it)
        },
        playback = playback ?: PlaybackUiState(),
        onToggle = { viewModel.togglePlayPause() }
    )
}

@Composable
private fun CallHistoryScreenContents(
    modifier: Modifier = Modifier,
    pagingItems: LazyPagingItems<CallHistoryItem>,
    onSearch: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onClickCallItem: (CallHistoryItem) -> Unit = {},
    playback: PlaybackUiState,
    onToggle: () -> Unit = {}
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_call_history_title)
        )
        MlinkOutlinedTextField(
            placeholder = stringResource(R.string.feature_call_history_search_textfield_placeholder),
            keyboardType = KeyboardType.Phone,
            onSearch = onSearch,
            onClear = onClearSearch
        )
        CallList(
            pagingItems = pagingItems,
            onClickCallItem = onClickCallItem,
            modifier = Modifier.weight(1f)
        )
        playback.selected?.let { recordingFile ->
            PlayingBar(
                fileName = recordingFile.name,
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
                onSend = {},
                showFileSend = false
            )
        }
    }
}

@Composable
private fun CallList(
    pagingItems: LazyPagingItems<CallHistoryItem>,
    onClickCallItem: (CallHistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCall by rememberSaveable { mutableIntStateOf(-1) }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
    ) {
        if (pagingItems.itemCount == 0) {
            MlinkEmptyView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(pagingItems.itemCount, key = { it }) { index ->
                    val item = pagingItems[index]
                    item?.let {
                        CallHistoryListItem(
                            callHistory = it,
                            isChecked = selectedCall == index,
                            onClick = {
                                selectedCall = index
                                onClickCallItem(it)
                            }
                        )
                    }
                    if (index < pagingItems.itemCount - 1) {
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