package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalScreenWidth = compositionLocalOf { 0.dp }

object ScreenSize {
    private val TABLET_MIN_WIDTH = 600.dp

    fun isTablet(width: Dp) = width >= TABLET_MIN_WIDTH
}