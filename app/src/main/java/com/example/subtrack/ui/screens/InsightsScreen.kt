package com.example.subtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.CategoryChartEntry
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackCategoryBarChart
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackDisplayText
import com.example.subtrack.core.designsystem.component.SubTrackEmptyState
import com.example.subtrack.core.designsystem.component.SubTrackMetricHeaderCard
import com.example.subtrack.core.designsystem.component.SubTrackSegmentedSwitch
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.BillingCalculator
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.DashboardPeriod
import com.example.subtrack.ui.common.categoryTileColor
import com.example.subtrack.ui.viewmodel.MainUiState

@Composable
fun InsightsScreen(
    uiState: MainUiState,
    onAddSubscription: () -> Unit,
) {
    val colors = SubTrackTheme.colors
    var period by remember(uiState.settings.defaultDashboardPeriod) {
        mutableStateOf(uiState.settings.defaultDashboardPeriod)
    }

    val primaryTotal = if (period == DashboardPeriod.MONTHLY) {
        uiState.totals.monthlyMinor
    } else {
        uiState.totals.annualMinor
    }

    val upcoming7Total = remember(uiState.upcoming7Days, uiState.totals.reportingCurrency) {
        uiState.upcoming7Days
            .filter { it.currencyCode.equals(uiState.totals.reportingCurrency, ignoreCase = true) }
            .sumOf { it.amountMinor }
    }
    val upcoming30Total = remember(uiState.upcoming30Days, uiState.totals.reportingCurrency) {
        uiState.upcoming30Days
            .filter { it.currencyCode.equals(uiState.totals.reportingCurrency, ignoreCase = true) }
            .sumOf { it.amountMinor }
    }

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(title = "Insights")
        },
        headerContent = {
            SubTrackMetricHeaderCard(
                primaryLabel = "${period.label} Recurring (${uiState.totals.reportingCurrency})",
                primaryValue = CurrencyFormatter.format(primaryTotal, uiState.totals.reportingCurrency),
                secondaryLabel = "Next 30 Days",
                secondaryValue = CurrencyFormatter.format(upcoming30Total, uiState.totals.reportingCurrency),
                progressFraction = if (uiState.totals.activeCount > 0) 1f else 0f,
                progressCaption = "${uiState.totals.activeCount} active plans",
            )
        },
    ) {
        if (uiState.subscriptions.isEmpty()) {
            SubTrackEmptyState(
                icon = Icons.Rounded.PieChart,
                title = "No spending data yet",
                subtitle = "Add subscriptions to unlock category breakdowns and upcoming forecasts.",
                primaryActionLabel = "Add subscription",
                onPrimaryAction = onAddSubscription,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = SubTrackTheme.spacing.screenHorizontal,
                    end = SubTrackTheme.spacing.screenHorizontal,
                    top = SubTrackTheme.spacing.sheetTopPadding,
                    bottom = 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    SubTrackSegmentedSwitch(
                        options = DashboardPeriod.entries.map { it to it.label },
                        selected = period,
                        onSelect = { period = it },
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SubTrackSurfaceCard(modifier = Modifier.weight(1f)) {
                            SubTrackCaptionText(text = "Upcoming 7 Days")
                            Spacer(modifier = Modifier.height(4.dp))
                            SubTrackDisplayText(
                                text = CurrencyFormatter.format(upcoming7Total, uiState.totals.reportingCurrency),
                                color = colors.textPrimary,
                            )
                            SubTrackCaptionText(text = "${uiState.upcoming7Days.size} renewals")
                        }
                        SubTrackSurfaceCard(modifier = Modifier.weight(1f)) {
                            SubTrackCaptionText(text = "Upcoming 30 Days")
                            Spacer(modifier = Modifier.height(4.dp))
                            SubTrackDisplayText(
                                text = CurrencyFormatter.format(upcoming30Total, uiState.totals.reportingCurrency),
                                color = colors.textPrimary,
                            )
                            SubTrackCaptionText(text = "${uiState.upcoming30Days.size} renewals")
                        }
                    }
                }

                if (uiState.categoryBreakdown.isNotEmpty()) {
                    item {
                        SubTrackSurfaceCard {
                            SubTrackTitleText(text = "Category Breakdown")
                            Spacer(modifier = Modifier.height(4.dp))
                            SubTrackCaptionText(
                                text = "${period.label} equivalent in ${uiState.totals.reportingCurrency}",
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            SubTrackCategoryBarChart(
                                items = uiState.categoryBreakdown.map { item ->
                                    val displayAmount = if (period == DashboardPeriod.MONTHLY) {
                                        item.monthlyMinor
                                    } else {
                                        item.monthlyMinor * 12L
                                    }
                                    CategoryChartEntry(
                                        label = "${item.category.name} (${item.subscriptionCount})",
                                        amountLabel = CurrencyFormatter.format(
                                            displayAmount,
                                            uiState.totals.reportingCurrency,
                                        ),
                                        fraction = item.shareFraction,
                                        barColor = categoryTileColor(item.category.iconKey),
                                    )
                                },
                            )
                        }
                    }
                }

                if (uiState.totals.otherCurrencyTotals.isNotEmpty()) {
                    item {
                        SubTrackSurfaceCard {
                            SubTrackTitleText(text = "Other Currencies")
                            Spacer(modifier = Modifier.height(6.dp))
                            SubTrackCaptionText(
                                text = "Kept separate to avoid mixing exchange rates.",
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            uiState.totals.otherCurrencyTotals.forEach { (code, monthlyAmt) ->
                                val shown = if (period == DashboardPeriod.MONTHLY) monthlyAmt else monthlyAmt * 12L
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    SubTrackBodyText(text = code)
                                    SubTrackBodyText(text = CurrencyFormatter.format(shown, code))
                                }
                            }
                        }
                    }
                }

                item {
                    SubTrackSurfaceCard {
                        SubTrackTitleText(text = "Calculation Transparency")
                        Spacer(modifier = Modifier.height(6.dp))
                        SubTrackCaptionText(
                            text = "Weekly plans are annualized as 52×, Monthly as 12×, Quarterly as 4×, Half-yearly as 2×, and Yearly as 1×. Archived, paused, and cancelled plans are excluded from forward totals.",
                        )
                    }
                }
            }
        }
    }
}
