package com.example.subtrack.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.theme.SubTrackTheme

@Composable
fun SubTrackTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorText: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    readOnly: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = SubTrackTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        SubTrackSubtitleText(
            text = label,
            color = colors.textPrimary,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = !errorText.isNullOrBlank(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = SubTrackTheme.typography.body,
                    color = colors.inputPlaceholder,
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }
            } else {
                null
            },
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            textStyle = SubTrackTheme.typography.body.copy(color = colors.textPrimary),
            shape = SubTrackTheme.shapes.inputField,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.inputBackground,
                unfocusedContainerColor = colors.inputBackground,
                disabledContainerColor = colors.inputBackground.copy(alpha = 0.6f),
                errorContainerColor = colors.inputBackground,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = colors.danger,
                cursorColor = colors.primary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (!errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            SubTrackCaptionText(
                text = errorText,
                color = colors.danger,
            )
        }
    }
}

@Composable
fun SubTrackSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = SubTrackTheme.typography.body,
                color = colors.inputPlaceholder,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = colors.textSecondary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = colors.textSecondary,
                    )
                }
            }
        },
        textStyle = SubTrackTheme.typography.body.copy(color = colors.textPrimary),
        shape = SubTrackTheme.shapes.buttonPill,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.inputBackground,
            unfocusedContainerColor = colors.inputBackground,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = colors.primary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Figma Switch-2 / Switch-3 / Switch-4 segmented control.
 * Track: #DFF7E2 / #0E3E3E (22.dp radius)
 * Selected thumb: #00D09E (18.dp radius)
 */
@Composable
fun <T> SubTrackSegmentedSwitch(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(SubTrackTheme.shapes.segmentedTrack)
            .background(colors.cardSurface)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.primary else Color.Transparent,
                label = "SegmentBg",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) colors.onPrimary else colors.textPrimary,
                label = "SegmentText",
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(SubTrackTheme.shapes.segmentedThumb)
                    .background(bgColor)
                    .clickable(role = Role.Tab, onClick = { onSelect(value) })
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    text = label,
                    style = SubTrackTheme.typography.subtitle,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SubTrackToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = SubTrackTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            uncheckedThumbColor = colors.textSecondary,
            uncheckedTrackColor = colors.cardSurface,
            uncheckedBorderColor = colors.divider,
        ),
    )
}

@Composable
fun SubTrackFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SubTrackTheme.colors
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.cardSurface,
        label = "FilterChipBg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.textPrimary,
        label = "FilterChipText",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(SubTrackTheme.shapes.chip)
            .background(bgColor)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = SubTrackTheme.typography.subtext,
            color = textColor,
            maxLines = 1,
        )
    }
}
