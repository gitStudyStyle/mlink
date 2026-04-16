package kr.co.meta_m.metahub_mlink.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme =
    lightColorScheme(
        primary = M_Blue01,
        secondary = M_Blue02,
        tertiary = M_Blue03
    )

@Composable
fun MetahubMlinkTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMLinkTypography provides Typography) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            content = content
        )
    }
}

object MLinkTheme {
    val typography: MlinkTypography
        @Composable
        get() = LocalMLinkTypography.current
}