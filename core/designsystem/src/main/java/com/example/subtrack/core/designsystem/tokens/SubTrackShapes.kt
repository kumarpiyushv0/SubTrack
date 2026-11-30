package com.example.subtrack.core.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Figma Shape tokens:
 * - Curved content sheet: topStart=44dp, topEnd=44dp (scaled from 70px on 430px artboard)
 * - Bottom Navigation Bar: topStart=36dp, topEnd=36dp
 * - Pill Button: 30dp
 * - Segmented Switch Track: 22dp, Active Pill: 18dp
 * - Input Field & Icon Tile: 18dp
 * - Card: 24dp
 * - Modal Dialog: 28dp
 */
@Immutable
data class SubTrackShapes(
    val sheetTop: Shape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp),
    val bottomBarTop: Shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
    val bottomBarPill: Shape = RoundedCornerShape(18.dp),
    val buttonPill: Shape = RoundedCornerShape(30.dp),
    val segmentedTrack: Shape = RoundedCornerShape(22.dp),
    val segmentedThumb: Shape = RoundedCornerShape(18.dp),
    val inputField: Shape = RoundedCornerShape(18.dp),
    val iconTile: Shape = RoundedCornerShape(18.dp),
    val categoryTile: Shape = RoundedCornerShape(24.dp),
    val card: Shape = RoundedCornerShape(24.dp),
    val dialog: Shape = RoundedCornerShape(28.dp),
    val chip: Shape = RoundedCornerShape(50),
)

val LocalSubTrackShapes = staticCompositionLocalOf { SubTrackShapes() }
