package com.example.subtrack.core.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SubTrackSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val screenHorizontal: Dp = 24.dp,
    val sheetTopPadding: Dp = 28.dp,
    val bottomBarHeight: Dp = 80.dp,
)

val LocalSubTrackSpacing = staticCompositionLocalOf { SubTrackSpacing() }
