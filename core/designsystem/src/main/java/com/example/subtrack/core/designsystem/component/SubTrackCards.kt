package com.example.subtrack.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.theme.SubTrackTheme

@Composable
fun SubTrackSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SubTrackTheme.colors.cardSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clip(SubTrackTheme.shapes.card).clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = SubTrackTheme.shapes.card,
        color = containerColor,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(SubTrackTheme.spacing.md),
            content = content,
        )
    }
}

/**
 * Figma-faithful Header Summary Metrics block (Monthly vs Annual + progress bar).
 */
@Composable
fun SubTrackMetricHeaderCard(
    primaryLabel: String,
    primaryValue: String,
    secondaryLabel: String,
    secondaryValue: String,
    progressFraction: Float,
    progressCaption: String,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "$primaryLabel $primaryValue, $secondaryLabel $secondaryValue, $progressCaption"
            },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SubTrackCaptionText(
                    text = primaryLabel,
                    color = colors.onHeaderMuted,
                )
                Spacer(modifier = Modifier.height(2.dp))
                SubTrackDisplayText(
                    text = primaryValue,
                    color = colors.onHeader,
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(42.dp)
                    .background(colors.onHeader.copy(alpha = 0.25f)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = SubTrackTheme.spacing.md),
            ) {
                SubTrackCaptionText(
                    text = secondaryLabel,
                    color = colors.onHeaderMuted,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = secondaryValue,
                    style = SubTrackTheme.typography.displayMedium,
                    color = if (colors.isDark) colors.iconTileLightBlue else colors.textAmountExpense,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(SubTrackTheme.spacing.sm))
        SubTrackProgressBar(
            progress = progressFraction,
            caption = progressCaption,
        )
    }
}

@Composable
fun SubTrackProgressBar(
    progress: Float,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "ProgressBarFill",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = caption },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(SubTrackTheme.shapes.buttonPill)
                .background(colors.progressTrack),
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(SubTrackTheme.shapes.buttonPill)
                        .background(colors.progressIndicator),
                )
            }
            val captionColor = if (animatedProgress > 0.78f) {
                if (colors.isDark) colors.onPrimary else colors.sheetSurface
            } else {
                colors.textPrimary
            }
            Text(
                text = caption,
                style = SubTrackTheme.typography.caption,
                color = captionColor,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
fun SubTrackSubscriptionRow(
    title: String,
    subtitle: String,
    amountText: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTileColor: Color = SubTrackTheme.colors.iconTileBlue,
    statusLabel: String? = null,
    statusColor: Color = SubTrackTheme.colors.statusActive,
    trailingCaption: String? = null,
) {
    val colors = SubTrackTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SubTrackTheme.shapes.iconTile)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(SubTrackTheme.shapes.iconTile)
                .background(iconTileColor),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SubTrackSubtitleText(
                    text = title,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (!statusLabel.isNullOrBlank()) {
                    SubTrackStatusBadge(label = statusLabel, color = statusColor)
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            SubTrackCaptionText(
                text = subtitle,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            SubTrackAmountText(
                text = amountText,
                isExpenseHighlight = true,
            )
            if (!trailingCaption.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                SubTrackCaptionText(
                    text = trailingCaption,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
fun SubTrackCategoryTile(
    name: String,
    amountText: String,
    countText: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileColor: Color = SubTrackTheme.colors.iconTileLightBlue,
) {
    val colors = SubTrackTheme.colors
    Column(
        modifier = modifier
            .clip(SubTrackTheme.shapes.categoryTile)
            .background(colors.cardSurface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(SubTrackTheme.shapes.iconTile)
                .background(tileColor),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        SubTrackSubtitleText(
            text = name,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(2.dp))
        SubTrackAmountText(
            text = amountText,
            isExpenseHighlight = false,
        )
        SubTrackCaptionText(
            text = countText,
            color = colors.textSecondary,
        )
    }
}

@Composable
fun SubTrackStatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(SubTrackTheme.shapes.chip)
            .background(color.copy(alpha = 0.16f))
            .semantics { contentDescription = "Status: $label" }
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = SubTrackTheme.typography.caption,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun SubTrackCategoryBarChart(
    items: List<CategoryChartEntry>,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEach { entry ->
            val animatedFraction by animateFloatAsState(
                targetValue = entry.fraction.coerceIn(0.02f, 1f),
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                label = "CategoryBarFill",
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${entry.label}: ${entry.amountLabel}, ${(entry.fraction * 100).toInt()} percent"
                    },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SubTrackBodyText(text = entry.label)
                    SubTrackCaptionText(
                        text = "${entry.amountLabel} (${(entry.fraction * 100).toInt()}%)",
                        color = colors.textPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(SubTrackTheme.shapes.chip)
                        .background(colors.cardSurface),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .fillMaxHeight()
                            .clip(SubTrackTheme.shapes.chip)
                            .background(entry.barColor),
                    )
                }
            }
        }
    }
}

data class CategoryChartEntry(
    val label: String,
    val amountLabel: String,
    val fraction: Float,
    val barColor: Color,
)

@Composable
fun SubTrackEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val colors = SubTrackTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(SubTrackTheme.spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(SubTrackTheme.shapes.categoryTile)
                .background(colors.cardSurface),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        SubTrackTitleText(
            text = title,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SubTrackParagraphText(
            text = subtitle,
            textAlign = TextAlign.Center,
        )
        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            SubTrackPrimaryButton(
                text = primaryActionLabel,
                onClick = onPrimaryAction,
            )
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(10.dp))
            SubTrackSecondaryButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction,
            )
        }
    }
}

@Composable
fun SubTrackConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    val colors = SubTrackTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = SubTrackTheme.shapes.dialog,
        containerColor = colors.sheetSurface,
        title = {
            SubTrackTitleText(
                text = title,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            SubTrackParagraphText(
                text = message,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isDestructive) {
                    SubTrackDangerButton(text = confirmText, onClick = onConfirm)
                } else {
                    SubTrackPrimaryButton(text = confirmText, onClick = onConfirm)
                }
                SubTrackSecondaryButton(text = dismissText, onClick = onDismiss)
            }
        },
    )
}
