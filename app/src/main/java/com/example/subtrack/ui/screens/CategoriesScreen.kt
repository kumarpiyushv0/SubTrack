package com.example.subtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackCategoryTile
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackIconActionButton
import com.example.subtrack.core.designsystem.component.SubTrackPrimaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSecondaryButton
import com.example.subtrack.core.designsystem.component.SubTrackTextField
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.BillingCalculator
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.ui.common.categoryIcon
import com.example.subtrack.ui.common.categoryTileColor
import com.example.subtrack.ui.viewmodel.MainUiState

@Composable
fun CategoriesScreen(
    uiState: MainUiState,
    onSelectCategory: (String) -> Unit,
    onAddCustomCategory: (String) -> Unit,
) {
    val colors = SubTrackTheme.colors
    var showNewDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    val activeByCategory = remember(uiState.subscriptions, uiState.settings.reportingCurrency) {
        uiState.subscriptions
            .filter {
                it.status == SubscriptionStatus.ACTIVE || it.status == SubscriptionStatus.TRIAL ||
                    it.status == SubscriptionStatus.NEEDS_REVIEW
            }
            .groupBy { it.categoryId ?: "other" }
    }

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = "Categories",
                subtitle = "${uiState.categories.size} categories",
                actions = {
                    SubTrackIconActionButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "New Category",
                        onClick = { showNewDialog = true },
                        containerColor = if (colors.isDark) colors.cardSurface else colors.sheetSurface.copy(alpha = 0.85f),
                    )
                },
            )
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SubTrackTheme.spacing.screenHorizontal,
                end = SubTrackTheme.spacing.screenHorizontal,
                top = SubTrackTheme.spacing.sheetTopPadding,
                bottom = 32.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.categories, key = { it.id }) { cat ->
                val list = activeByCategory[cat.id].orEmpty()
                val monthlyReporting = list
                    .filter { it.currencyCode.equals(uiState.settings.reportingCurrency, ignoreCase = true) }
                    .sumOf { BillingCalculator.monthlyEquivalentMinor(it) }
                SubTrackCategoryTile(
                    name = cat.name,
                    amountText = CurrencyFormatter.format(monthlyReporting, uiState.settings.reportingCurrency),
                    countText = "${list.size} active",
                    icon = categoryIcon(cat.iconKey),
                    tileColor = categoryTileColor(cat.iconKey),
                    onClick = { onSelectCategory(cat.id) },
                )
            }
        }
    }

    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            shape = SubTrackTheme.shapes.dialog,
            containerColor = colors.sheetSurface,
            title = { SubTrackTitleText(text = "New Category") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SubTrackTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = "Category Name",
                        placeholder = "e.g., AI Tools, News",
                    )
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubTrackPrimaryButton(
                        text = "Save",
                        onClick = {
                            if (newCategoryName.isNotBlank()) {
                                onAddCustomCategory(newCategoryName.trim())
                                newCategoryName = ""
                                showNewDialog = false
                            }
                        },
                    )
                    SubTrackSecondaryButton(
                        text = "Cancel",
                        onClick = { showNewDialog = false },
                    )
                }
            },
        )
    }
}
