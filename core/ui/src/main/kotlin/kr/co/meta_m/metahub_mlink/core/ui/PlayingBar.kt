package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun PlayingBar(
    fileName: String,
    progress: Float,
    isPlaying: Boolean,
    currentTimeMillis: Int,
    durationMillis: Int,
    onPlayPause: () -> Unit,
    onSend: () -> Unit,
    showFileSend: Boolean = true
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(color = M_White)
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatMilliSecond(currentTimeMillis),
                style = MLinkTheme.typography.notoSansRegular12
            )
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .height(4.dp)
            )
            Text(
                text = formatMilliSecond(durationMillis),
                style = MLinkTheme.typography.notoSansRegular12
            )
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fileName,
                modifier =
                    Modifier
                        .weight(1f)
                        .basicMarquee(),
                maxLines = 1,
                style = MLinkTheme.typography.notoSansMedium16
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter =
                        painterResource(
                            if (isPlaying) {
                                R.drawable.core_ui_pause
                            } else {
                                R.drawable.core_ui_play
                            }
                        ),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clickable { onPlayPause() }
                )

                if (showFileSend) {
                    Image(
                        painter = painterResource(R.drawable.core_ui_upload),
                        contentDescription = null,
                        modifier =
                            Modifier
                                .size(24.dp)
                                .clickable { onSend() }
                    )
                }
            }
        }
    }
}

private fun formatMilliSecond(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@DevicePreviews
@Composable
private fun PlayingBarPreview() {
    MetahubMlinkTheme {
        PlayingBar(
            fileName = "test",
            progress = 0.5f,
            isPlaying = true,
            currentTimeMillis = 30000,
            durationMillis = 60000,
            onPlayPause = {},
            onSend = {}
        )
    }
}