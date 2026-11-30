package com.example.subtrack.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.theme.SubTrackTheme

/**
 * Figma 1 - A - Launch Splash Screen:
 * - Light Mode: #00D09E background, #093030 / #FFFFFF emblem & title
 * - Dark Mode: #052224 background, #00D09E / #F1FFF3 emblem & title
 */
@Composable
fun SubTrackSplashScreen(
    appName: String = "SubTrack",
    tagline: String = "Control your recurring payments",
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        )
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.headerBackground),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value),
        ) {
            SubTrackBrandMark(
                badgeColor = if (colors.isDark) colors.cardSurface else Color(0xFF093030),
                barAccentColor = colors.primary,
                arrowColor = Color.White,
                modifier = Modifier.size(112.dp),
            )
            Spacer(modifier = Modifier.height(20.dp))
            SubTrackDisplayText(
                text = appName,
                color = if (colors.isDark) colors.textPrimary else Color.White,
            )
            Spacer(modifier = Modifier.height(6.dp))
            SubTrackBodyText(
                text = tagline,
                color = if (colors.isDark) colors.onHeaderMuted else Color(0xFF093030).copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
fun SubTrackBrandMark(
    badgeColor: Color,
    barAccentColor: Color,
    arrowColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = w * 0.22f

        drawRoundRect(
            color = badgeColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner),
        )

        val barWidth = w * 0.11f
        val baseBottom = h * 0.78f

        // Bar 1
        drawRoundRect(
            color = barAccentColor,
            topLeft = Offset(w * 0.22f, h * 0.56f),
            size = Size(barWidth, baseBottom - h * 0.56f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        // Bar 2
        drawRoundRect(
            color = barAccentColor,
            topLeft = Offset(w * 0.44f, h * 0.44f),
            size = Size(barWidth, baseBottom - h * 0.44f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        // Bar 3
        drawRoundRect(
            color = arrowColor,
            topLeft = Offset(w * 0.66f, h * 0.32f),
            size = Size(barWidth, baseBottom - h * 0.32f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Upward trend arrow
        val arrowPath = Path().apply {
            moveTo(w * 0.24f, h * 0.44f)
            lineTo(w * 0.49f, h * 0.30f)
            lineTo(w * 0.74f, h * 0.22f)
        }
        drawPath(
            path = arrowPath,
            color = arrowColor,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val headPath = Path().apply {
            moveTo(w * 0.62f, h * 0.18f)
            lineTo(w * 0.75f, h * 0.22f)
            lineTo(w * 0.70f, h * 0.33f)
        }
        drawPath(
            path = headPath,
            color = arrowColor,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
