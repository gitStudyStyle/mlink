package kr.co.meta_m.metahub_mlink.feature.customer.management.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.paging.compose.LazyPagingItems
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlaybackUiState
import kr.co.meta_m.metahub_mlink.core.ui.CallHistoryListItem
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView
import kr.co.meta_m.metahub_mlink.core.ui.PlayingBar

@Composable
internal fun CallHistoryScreen(
    modifier: Modifier = Modifier,
    pagingItems: LazyPagingItems<CallHistoryItem>,
    playback: PlaybackUiState,
    onToggle: () -> Unit = {},
    onClickCallItem: (CallHistoryItem) -> Unit = {},
    onStopByLifecycle: () -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) onStopByLifecycle()
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onStopByLifecycle()
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(color = M_White)
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxSize()
        ) {
            if (pagingItems.itemCount == 0) {
                MlinkEmptyView()
            } else {
                var selectedItem = rememberSaveable { mutableIntStateOf(-1) }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    items(pagingItems.itemCount, key = { it }) { index ->
                        val item = pagingItems[index]
                        item?.let {
                            CallHistoryListItem(
                                callHistory = it,
                                onClick = {
                                    selectedItem.intValue = index
                                    onClickCallItem(it)
                                },
                                isChecked = selectedItem.intValue == index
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
                onSend = { },
                showFileSend = false
            )
        }
    }
}