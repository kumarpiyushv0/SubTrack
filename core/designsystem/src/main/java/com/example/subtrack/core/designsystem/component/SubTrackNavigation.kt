package com.example.subtrack.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.theme.SubTrackTheme

@Immutable
data class SubTrackBottomNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * Signature Figma screen shell:
 * - Header background (#00D09E in Light, #052224 in Dark)
 * - Top bar + optional header summary content
 * - Curved top sheet (#F1FFF3 in Light, #093030 in Dark) with 44.dp top corner radius
 */
@Composable
fun SubTrackCurvedScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    headerContent: (@Composable ColumnScope.() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable BoxScopeWrapper.() -> Unit,
) {
    val colors = SubTrackTheme.colors
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.headerBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.headerBackground)
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                topBar()
            }
            if (headerContent != null) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(
                            horizontal = SubTrackTheme.spacing.screenHorizontal,
                            vertical = SubTrackTheme.spacing.sm,
                        ),
                    content = headerContent,
                )
            }
            Spacer(modifier = Modifier.height(SubTrackTheme.spacing.xs))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = SubTrackTheme.shapes.sheetTop,
                color = colors.sheetSurface,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                        BoxScopeWrapper(this).content()
                    }
                }
            }
        }
    }
}

class BoxScopeWrapper(private val scope: androidx.compose.foundation.layout.BoxScope) :
    androidx.compose.foundation.layout.BoxScope by scope

/**
 * Figma-faithful Top Bar with optional back button, centered title, and trailing actions.
 */
@Composable
fun SubTrackTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = SubTrackTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = SubTrackTheme.spacing.screenHorizontal,
                vertical = SubTrackTheme.spacing.md,
            ),
    ) {
        if (onBackClick != null) {
            SubTrackIconActionButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBackClick,
                containerColor = if (colors.isDark) colors.cardSurface else colors.sheetSurface.copy(alpha = 0.85f),
                iconTint = colors.textPrimary,
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SubTrackTitleText(
                text = title,
                color = colors.onHeader,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (!subtitle.isNullOrBlank()) {
                SubTrackCaptionText(
                    text = subtitle,
                    color = colors.onHeaderMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/**
 * Strict Figma Bottom Navigation Bar:
 * - Rounded top corners (36.dp)
 * - Light: #DFF7E2 bar, #00D09E active pill, #093030 icons
 * - Dark: #0E3E3E bar, #00D09E active pill, #052224 active icon / #F1FFF3 inactive icon
 */
@Composable
fun SubTrackBottomNavBar(
    items: List<SubTrackBottomNavItem>,
    selectedId: String,
    onSelect: (SubTrackBottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SubTrackTheme.shapes.bottomBarTop,
        color = colors.bottomBarSurface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                val pillColor by animateColorAsState(
                    targetValue = if (selected) colors.bottomBarSelectedContainer else Color.Transparent,
                    label = "BottomNavPillColor",
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) colors.bottomBarSelectedIcon else colors.bottomBarUnselectedIcon,
                    label = "BottomNavIconTint",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "BottomNavIconScale",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 56.dp, height = 48.dp)
                        .clip(SubTrackTheme.shapes.bottomBarPill)
                        .background(pillColor)
                        .semantics { contentDescription = item.label }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(item) },
                        ),
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(26.dp)
                            .scale(iconScale),
                    )
                }
            }
        }
        }
    }
}
