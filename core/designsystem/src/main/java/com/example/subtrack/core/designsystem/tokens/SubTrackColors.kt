package com.example.subtrack.core.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact Figma color palette tokens from:
 * - Light Mode (node 7020:3430)
 * - Dark Mode (node 7388:3143)
 */
object SubTrackPalette {
    val MainGreen = Color(0xFF00D09E)
    val BackgroundGreenWhite = Color(0xFFF1FFF3)
    val LightGreen = Color(0xFFDFF7E2)
    val LettersAndIcons = Color(0xFF093030)
    val BackgroundDarkMode = Color(0xFF052224)
    val DarkModeGreenBar = Color(0xFF0E3E3E)
    val DarkModeGreenBlack = Color(0xFF031314)
    val LightBlueButton = Color(0xFF6DB6FE)
    val BlueButton = Color(0xFF3299FF)
    val OceanBlueButton = Color(0xFF0068FF)
    val PureWhite = Color(0xFFFFFFFF)
    val DarkText = Color(0xFF252525)

    // Semantic status colors harmonized with the FinWise palette
    val StatusActive = Color(0xFF00D09E)
    val StatusTrial = Color(0xFF3299FF)
    val StatusPaused = Color(0xFFF5A623)
    val StatusCancelled = Color(0xFFE05252)
    val StatusArchived = Color(0xFF7A8F8F)
    val StatusNeedsReview = Color(0xFFFF7A45)
}

@Immutable
data class SubTrackColors(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val headerBackground: Color,
    val onHeader: Color,
    val onHeaderMuted: Color,
    val sheetSurface: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val bottomBarSurface: Color,
    val bottomBarSelectedContainer: Color,
    val bottomBarSelectedIcon: Color,
    val bottomBarUnselectedIcon: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textAmountPositive: Color,
    val textAmountExpense: Color,
    val inputBackground: Color,
    val inputPlaceholder: Color,
    val divider: Color,
    val progressTrack: Color,
    val progressIndicator: Color,
    val iconTileLightBlue: Color,
    val iconTileBlue: Color,
    val iconTileOceanBlue: Color,
    val statusActive: Color,
    val statusTrial: Color,
    val statusPaused: Color,
    val statusCancelled: Color,
    val statusArchived: Color,
    val statusNeedsReview: Color,
    val danger: Color,
    val onDanger: Color,
)

val LightSubTrackColors = SubTrackColors(
    isDark = false,
    primary = SubTrackPalette.MainGreen,
    onPrimary = SubTrackPalette.LettersAndIcons,
    headerBackground = SubTrackPalette.MainGreen,
    onHeader = SubTrackPalette.LettersAndIcons,
    onHeaderMuted = SubTrackPalette.LettersAndIcons.copy(alpha = 0.72f),
    sheetSurface = SubTrackPalette.BackgroundGreenWhite,
    cardSurface = SubTrackPalette.LightGreen,
    cardSurfaceElevated = SubTrackPalette.PureWhite,
    bottomBarSurface = SubTrackPalette.LightGreen,
    bottomBarSelectedContainer = SubTrackPalette.MainGreen,
    bottomBarSelectedIcon = SubTrackPalette.LettersAndIcons,
    bottomBarUnselectedIcon = SubTrackPalette.LettersAndIcons,
    textPrimary = SubTrackPalette.LettersAndIcons,
    textSecondary = SubTrackPalette.LettersAndIcons.copy(alpha = 0.68f),
    textAmountPositive = SubTrackPalette.LettersAndIcons,
    textAmountExpense = SubTrackPalette.OceanBlueButton,
    inputBackground = SubTrackPalette.LightGreen,
    inputPlaceholder = SubTrackPalette.LettersAndIcons.copy(alpha = 0.45f),
    divider = SubTrackPalette.MainGreen.copy(alpha = 0.30f),
    progressTrack = SubTrackPalette.BackgroundGreenWhite,
    progressIndicator = SubTrackPalette.BackgroundDarkMode,
    iconTileLightBlue = SubTrackPalette.LightBlueButton,
    iconTileBlue = SubTrackPalette.BlueButton,
    iconTileOceanBlue = SubTrackPalette.OceanBlueButton,
    statusActive = SubTrackPalette.StatusActive,
    statusTrial = SubTrackPalette.StatusTrial,
    statusPaused = SubTrackPalette.StatusPaused,
    statusCancelled = SubTrackPalette.StatusCancelled,
    statusArchived = SubTrackPalette.StatusArchived,
    statusNeedsReview = SubTrackPalette.StatusNeedsReview,
    danger = SubTrackPalette.StatusCancelled,
    onDanger = SubTrackPalette.PureWhite,
)

val DarkSubTrackColors = SubTrackColors(
    isDark = true,
    primary = SubTrackPalette.MainGreen,
    onPrimary = SubTrackPalette.BackgroundDarkMode,
    headerBackground = SubTrackPalette.BackgroundDarkMode,
    onHeader = SubTrackPalette.BackgroundGreenWhite,
    onHeaderMuted = SubTrackPalette.LightGreen.copy(alpha = 0.72f),
    sheetSurface = SubTrackPalette.LettersAndIcons,
    cardSurface = SubTrackPalette.DarkModeGreenBar,
    cardSurfaceElevated = SubTrackPalette.DarkModeGreenBlack,
    bottomBarSurface = SubTrackPalette.DarkModeGreenBar,
    bottomBarSelectedContainer = SubTrackPalette.MainGreen,
    bottomBarSelectedIcon = SubTrackPalette.BackgroundDarkMode,
    bottomBarUnselectedIcon = SubTrackPalette.BackgroundGreenWhite,
    textPrimary = SubTrackPalette.BackgroundGreenWhite,
    textSecondary = SubTrackPalette.LightGreen.copy(alpha = 0.72f),
    textAmountPositive = SubTrackPalette.MainGreen,
    textAmountExpense = SubTrackPalette.LightBlueButton,
    inputBackground = SubTrackPalette.DarkModeGreenBar,
    inputPlaceholder = SubTrackPalette.LightGreen.copy(alpha = 0.45f),
    divider = SubTrackPalette.DarkModeGreenBar,
    progressTrack = SubTrackPalette.DarkModeGreenBar,
    progressIndicator = SubTrackPalette.MainGreen,
    iconTileLightBlue = SubTrackPalette.LightBlueButton,
    iconTileBlue = SubTrackPalette.BlueButton,
    iconTileOceanBlue = SubTrackPalette.OceanBlueButton,
    statusActive = SubTrackPalette.StatusActive,
    statusTrial = SubTrackPalette.LightBlueButton,
    statusPaused = SubTrackPalette.StatusPaused,
    statusCancelled = SubTrackPalette.StatusCancelled,
    statusArchived = SubTrackPalette.StatusArchived,
    statusNeedsReview = SubTrackPalette.StatusNeedsReview,
    danger = SubTrackPalette.StatusCancelled,
    onDanger = SubTrackPalette.PureWhite,
)

val LocalSubTrackColors = staticCompositionLocalOf { LightSubTrackColors }
