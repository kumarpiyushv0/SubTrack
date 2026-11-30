package com.example.subtrack.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.example.subtrack.core.designsystem.tokens.DarkSubTrackColors
import com.example.subtrack.core.designsystem.tokens.LightSubTrackColors
import com.example.subtrack.core.designsystem.tokens.LocalSubTrackColors
import com.example.subtrack.core.designsystem.tokens.LocalSubTrackShapes
import com.example.subtrack.core.designsystem.tokens.LocalSubTrackSpacing
import com.example.subtrack.core.designsystem.tokens.LocalSubTrackTypography
import com.example.subtrack.core.designsystem.tokens.SubTrackColors
import com.example.subtrack.core.designsystem.tokens.SubTrackShapes
import com.example.subtrack.core.designsystem.tokens.SubTrackSpacing
import com.example.subtrack.core.designsystem.tokens.SubTrackTypographyTokens
import com.example.subtrack.core.designsystem.tokens.toMaterialTypography

object SubTrackTheme {
    val colors: SubTrackColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSubTrackColors.current

    val typography: SubTrackTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalSubTrackTypography.current

    val shapes: SubTrackShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalSubTrackShapes.current

    val spacing: SubTrackSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSubTrackSpacing.current
}

@Composable
fun SubTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val subTrackColors = if (darkTheme) DarkSubTrackColors else LightSubTrackColors
    val typographyTokens = SubTrackTypographyTokens()
    val shapes = SubTrackShapes()
    val spacing = SubTrackSpacing()

    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = subTrackColors.primary,
            onPrimary = subTrackColors.onPrimary,
            background = subTrackColors.headerBackground,
            onBackground = subTrackColors.textPrimary,
            surface = subTrackColors.sheetSurface,
            onSurface = subTrackColors.textPrimary,
            surfaceVariant = subTrackColors.cardSurface,
            onSurfaceVariant = subTrackColors.textSecondary,
            error = subTrackColors.danger,
            onError = subTrackColors.onDanger,
        )
    } else {
        lightColorScheme(
            primary = subTrackColors.primary,
            onPrimary = subTrackColors.onPrimary,
            background = subTrackColors.headerBackground,
            onBackground = subTrackColors.textPrimary,
            surface = subTrackColors.sheetSurface,
            onSurface = subTrackColors.textPrimary,
            surfaceVariant = subTrackColors.cardSurface,
            onSurfaceVariant = subTrackColors.textSecondary,
            error = subTrackColors.danger,
            onError = subTrackColors.onDanger,
        )
    }

    CompositionLocalProvider(
        LocalSubTrackColors provides subTrackColors,
        LocalSubTrackTypography provides typographyTokens,
        LocalSubTrackShapes provides shapes,
        LocalSubTrackSpacing provides spacing,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typographyTokens.toMaterialTypography(),
            content = content,
        )
    }
}
