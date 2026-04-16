package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * EdgeToEdge 대응을 위한 Surface
 */
@Composable
fun SingleScreenSurface(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    content: @Composable () -> Unit
) {
    Surface(
        modifier =
            modifier
                .background(color)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        color = color
    ) {
        content()
    }
}