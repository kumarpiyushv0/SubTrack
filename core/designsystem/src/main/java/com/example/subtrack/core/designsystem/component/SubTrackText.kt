package com.example.subtrack.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.subtrack.core.designsystem.theme.SubTrackTheme

@Composable
fun SubTrackDisplayText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.onHeader,
    textAlign: TextAlign? = TextAlign.Center,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.displayLarge,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackTitleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.textPrimary,
    textAlign: TextAlign? = TextAlign.Center,
    maxLines: Int = 2,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.titleMedium,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackSubtitleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.textPrimary,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.subtitle,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackBodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.textPrimary,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.body,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackParagraphText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.textSecondary,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.paragraph,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackCaptionText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SubTrackTheme.colors.textSecondary,
    textAlign: TextAlign? = null,
    maxLines: Int = 2,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.caption,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun SubTrackAmountText(
    text: String,
    modifier: Modifier = Modifier,
    isExpenseHighlight: Boolean = true,
    color: Color = if (isExpenseHighlight) SubTrackTheme.colors.textAmountExpense else SubTrackTheme.colors.textAmountPositive,
) {
    Text(
        text = text,
        style = SubTrackTheme.typography.subtitle,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
