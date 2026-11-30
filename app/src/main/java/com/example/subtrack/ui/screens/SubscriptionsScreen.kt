package com.example.subtrack.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackEmptyState
import com.example.subtrack.core.designsystem.component.SubTrackFilterChip
import com.example.subtrack.core.designsystem.component.SubTrackFloatingAddButton
import com.example.subtrack.core.designsystem.component.SubTrackSearchBar
import com.example.subtrack.core.designsystem.component.SubTrackSubscriptionRow
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.ui.common.categoryIcon
import com.example.subtrack.ui.common.categoryTileColor
import com.example.subtrack.ui.common.formatShort
import com.example.subtrack.ui.common.statusBadgeColor
import com.example.subtrack.ui.viewmodel.MainUiState
import com.example.subtrack.ui.viewmodel.SubscriptionSortOption
import com.example.subtrack.ui.viewmodel.SubscriptionsFilterState

@Composable
fun SubscriptionsScreen(
    uiState: MainUiState,
    filterState: SubscriptionsFilterState,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (SubscriptionStatus?) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onSortOptionChange: (SubscriptionSortOption) -> Unit,
    onClearAllFilters: () -> Unit,
    onAddSubscription: () -> Unit,
    onOpenSubscription: (String) -> Unit,
) {
    val catMap = remember(uiState.categories) { uiState.categories.associateBy { it.id } }

    val filtered = remember(
        uiState.subscriptions,
        filterState,
    ) {
        val q = filterState.searchQuery.trim().lowercase()
        uiState.subscriptions
            .filter { sub ->
                val matchesQuery = q.isEmpty() ||
                    sub.name.lowercase().contains(q) ||
                    (sub.notes?.lowercase()?.contains(q) == true) ||
                    (catMap[sub.categoryId]?.name?.lowercase()?.contains(q) == true)
                val matchesStatus = filterState.selectedStatus == null || sub.status == filterState.selectedStatus
                val matchesCat = filterState.selectedCategoryId == null || sub.categoryId == filterState.selectedCategoryId
                matchesQuery && matchesStatus && matchesCat
            }
            .let { list ->
                when (filterState.sortOption) {
                    SubscriptionSortOption.NEXT_RENEWAL -> list.sortedBy { it.nextBillingDate }
                    SubscriptionSortOption.HIGHEST_AMOUNT -> list.sortedByDescending { it.amountMinor }
                    SubscriptionSortOption.LOWEST_AMOUNT -> list.sortedBy { it.amountMinor }
                    SubscriptionSortOption.ALPHABETICAL -> list.sortedBy { it.name.lowercase() }
                    SubscriptionSortOption.RECENTLY_ADDED -> list.sortedByDescending { it.createdAt }
                }
            }
    }

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = "Subscriptions",
                subtitle = "${filtered.size} of ${uiState.subscriptions.size} records",
            )
        },
        floatingActionButton = {
            SubTrackFloatingAddButton(
                onClick = onAddSubscription,
                contentDescription = "Add Subscription",
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = SubTrackTheme.spacing.sheetTopPadding),
        ) {
            SubTrackSearchBar(
                query = filterState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search service, notes, or category",
                modifier = Modifier.padding(horizontal = SubTrackTheme.spacing.screenHorizontal),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = SubTrackTheme.spacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SubTrackFilterChip(
                    label = "All",
                    selected = filterState.selectedStatus == null && filterState.selectedCategoryId == null,
                    onClick = onClearAllFilters,
                )
                SubscriptionStatus.entries.forEach { status ->
                    SubTrackFilterChip(
                        label = status.label,
                        selected = filterState.selectedStatus == status,
                        onClick = {
                            onStatusFilterChange(if (filterState.selectedStatus == status) null else status)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = SubTrackTheme.spacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SubTrackCaptionText(
                    text = "Sort:",
                    modifier = Modifier.padding(top = 8.dp),
                )
                SubscriptionSortOption.entries.forEach { option ->
                    SubTrackFilterChip(
                        label = option.label,
                        selected = filterState.sortOption == option,
                        onClick = { onSortOptionChange(option) },
                    )
                }
            }

            if (filterState.selectedCategoryId != null) {
                val catName = catMap[filterState.selectedCategoryId]?.name ?: "Category"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SubTrackTheme.spacing.screenHorizontal, vertical = 6.dp),
                ) {
                    SubTrackFilterChip(
                        label = "Category: $catName ✕",
                        selected = true,
                        onClick = { onCategoryFilterChange(null) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                SubTrackEmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching subscriptions",
                    subtitle = "Try clearing filters or add a new subscription.",
                    primaryActionLabel = if (filterState.selectedStatus != null ||
                        filterState.selectedCategoryId != null ||
                        filterState.searchQuery.isNotBlank()
                    ) {
                        "Clear filters"
                    } else {
                        "Add subscription"
                    },
                    onPrimaryAction = if (filterState.selectedStatus != null ||
                        filterState.selectedCategoryId != null ||
                        filterState.searchQuery.isNotBlank()
                    ) {
                        onClearAllFilters
                    } else {
                        onAddSubscription
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = SubTrackTheme.spacing.screenHorizontal,
                        end = SubTrackTheme.spacing.screenHorizontal,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filtered, key = { it.id }) { sub ->
                        val cat = catMap[sub.categoryId]
                        SubTrackSubscriptionRow(
                            title = sub.name,
                            subtitle = "${sub.nextBillingDate.formatShort()} • ${sub.intervalDisplayLabel()}",
                            amountText = CurrencyFormatter.format(sub.amountMinor, sub.currencyCode),
                            icon = categoryIcon(cat?.iconKey),
                            iconTileColor = categoryTileColor(cat?.iconKey),
                            statusLabel = sub.status.label,
                            statusColor = statusBadgeColor(sub.status),
                            trailingCaption = sub.paymentMethodLabel,
                            onClick = { onOpenSubscription(sub.id) },
                        )
                    }
                }
            }
        }
    }
}
