package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R

@Composable
fun NetworkOfflineOverlay(
    isNetworkAvailable: Boolean,
    modifier: Modifier = Modifier,
    onRefreshClick: (() -> Unit)? = null
) {
    if (!isNetworkAvailable) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(enabled = onRefreshClick != null) { 
                    onRefreshClick?.invoke()
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.core_designsystem_ic_no_wifi_bl),
                contentDescription = "Network Disconnected",
                modifier = Modifier.size(120.dp)
            )
        }
    }
}
