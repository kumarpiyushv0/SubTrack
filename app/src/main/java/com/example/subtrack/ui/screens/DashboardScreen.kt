package com.example.subtrack.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.CategoryChartEntry
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackCategoryBarChart
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackEmptyState
import com.example.subtrack.core.designsystem.component.SubTrackFloatingAddButton
import com.example.subtrack.core.designsystem.component.SubTrackIconActionButton
import com.example.subtrack.core.designsystem.component.SubTrackMetricHeaderCard
import com.example.subtrack.core.designsystem.component.SubTrackParagraphText
import com.example.subtrack.core.designsystem.component.SubTrackSecondaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSegmentedSwitch
import com.example.subtrack.core.designsystem.component.SubTrackSubscriptionRow
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTextButton
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.ui.common.categoryIcon
import com.example.subtrack.ui.common.categoryTileColor
import com.example.subtrack.ui.common.formatShort
import com.example.subtrack.ui.common.statusBadgeColor
import com.example.subtrack.ui.viewmodel.MainUiState

private enum class DashboardWindow(val label: String) {
    DAYS_7("7 Days"),
    DAYS_30("30 Days"),
    TRIALS("Trials"),
}

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onAddSubscription: () -> Unit,
    onSeedSampleData: () -> Unit,
    onClearSampleData: () -> Unit,
    onOpenSubscription: (String) -> Unit,
    onConfirmRenewal: (String) -> Unit,
    onConvertTrial: (String) -> Unit,
    onSeeAllSubscriptions: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = SubTrackTheme.colors
    var selectedWindow by remember { mutableStateOf(DashboardWindow.DAYS_7) }
    val catMap = remember(uiState.categories) { uiState.categories.associateBy { it.id } }

    val monthlyFormatted = CurrencyFormatter.format(uiState.totals.monthlyMinor, uiState.totals.reportingCurrency)
    val annualFormatted = CurrencyFormatter.format(uiState.totals.annualMinor, uiState.totals.reportingCurrency)

    val activeTotal = uiState.totals.activeCount
    val trialTotal = uiState.totals.trialCount
    val upcomingFraction = if (activeTotal > 0) {
        (uiState.upcoming7Days.size.toFloat() / activeTotal.toFloat()).coerceIn(0.15f, 1f)
    } else {
        0f
    }

    val trialLabel = if (trialTotal == 1) "1 trial" else "$trialTotal trials"
    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = "Hi, Welcome Back",
                subtitle = "SubTrack • Local & Private",
                actions = {
                    SubTrackIconActionButton(
                        icon = Icons.Rounded.Notifications,
                        contentDescription = "Reminder Settings",
                        onClick = onOpenSettings,
                        containerColor = if (colors.isDark) colors.cardSurface else colors.sheetSurface.copy(alpha = 0.85f),
                        badgeCount = uiState.dueForReview.size,
                    )
                },
            )
        },
        headerContent = {
            SubTrackMetricHeaderCard(
                primaryLabel = "Monthly Estimate (${uiState.totals.reportingCurrency})",
                primaryValue = monthlyFormatted,
                secondaryLabel = "Annual Estimate",
                secondaryValue = annualFormatted,
                progressFraction = upcomingFraction,
                progressCaption = "$activeTotal active • $trialLabel",
            )
        },
        floatingActionButton = {
            SubTrackFloatingAddButton(
                onClick = onAddSubscription,
                contentDescription = "Add Subscription",
            )
        },
    ) {
        if (uiState.subscriptions.isEmpty()) {
            SubTrackEmptyState(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                title = "No subscriptions yet",
                subtitle = "Add your recurring services to see monthly totals, upcoming renewals, and trial reminders.",
                primaryActionLabel = "Add subscription",
                onPrimaryAction = onAddSubscription,
                secondaryActionLabel = "Explore with sample data",
                onSecondaryAction = onSeedSampleData,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = SubTrackTheme.spacing.screenHorizontal,
                    end = SubTrackTheme.spacing.screenHorizontal,
                    top = SubTrackTheme.spacing.sheetTopPadding,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (uiState.hasSampleData) {
                    item {
                        SubTrackSurfaceCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    SubTrackBodyText(text = "Sample data is active")
                                    SubTrackCaptionText(text = "Remove sample items anytime.")
                                }
                                SubTrackTextButton(
                                    text = "Remove",
                                    onClick = onClearSampleData,
                                    color = colors.danger,
                                )
                            }
                        }
                    }
                }

                if (uiState.dueForReview.isNotEmpty()) {
                    item {
                        SubTrackSurfaceCard(containerColor = colors.statusNeedsReview.copy(alpha = 0.14f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = colors.statusNeedsReview,
                                )
                                SubTrackTitleText(
                                    text = "${uiState.dueForReview.size} due for review",
                                    color = colors.textPrimary,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            SubTrackParagraphText(
                                text = "Confirm whether passed renewal or trial dates renewed or converted.",
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            uiState.dueForReview.take(2).forEach { sub ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        SubTrackBodyText(text = sub.name)
                                        SubTrackCaptionText(text = "Date: ${sub.nextBillingDate.formatShort()}")
                                    }
                                    SubTrackTextButton(
                                        text = if (sub.status == SubscriptionStatus.TRIAL) "Converted" else "Renewed",
                                        onClick = {
                                            if (sub.status == SubscriptionStatus.TRIAL) {
                                                onConvertTrial(sub.id)
                                            } else {
                                                onConfirmRenewal(sub.id)
                                            }
                                        },
                                        color = colors.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.totals.otherCurrencyTotals.isNotEmpty()) {
                    item {
                        SubTrackSurfaceCard {
                            SubTrackCaptionText(
                                text = "Other currencies (excluded from ${uiState.totals.reportingCurrency} total):",
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val text = uiState.totals.otherCurrencyTotals.entries.joinToString(" • ") { (code, amt) ->
                                "${CurrencyFormatter.format(amt, code)}/mo"
                            }
                            SubTrackBodyText(text = text)
                        }
                    }
                }

                item {
                    SubTrackSegmentedSwitch(
                        options = DashboardWindow.entries.map { it to it.label },
                        selected = selectedWindow,
                        onSelect = { selectedWindow = it },
                    )
                }

                val displayList: List<Subscription> = when (selectedWindow) {
                    DashboardWindow.DAYS_7 -> uiState.upcoming7Days
                    DashboardWindow.DAYS_30 -> uiState.upcoming30Days
                    DashboardWindow.TRIALS -> uiState.trialsEndingSoon
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SubTrackTitleText(
                            text = when (selectedWindow) {
                                DashboardWindow.DAYS_7 -> "Upcoming (7 Days)"
                                DashboardWindow.DAYS_30 -> "Upcoming (30 Days)"
                                DashboardWindow.TRIALS -> "Active Free Trials"
                            },
                        )
                        SubTrackTextButton(
                            text = "See all",
                            onClick = onSeeAllSubscriptions,
                            color = colors.primary,
                        )
                    }
                }

                if (displayList.isEmpty()) {
                    item {
                        SubTrackSurfaceCard {
                            SubTrackParagraphText(
                                text = "Nothing scheduled in this window.",
                            )
                        }
                    }
                } else {
                    items(displayList, key = { it.id }) { sub ->
                        val category = catMap[sub.categoryId]
                        val dateText = if (sub.status == SubscriptionStatus.TRIAL && sub.trialEndDate != null) {
                            "Trial ends ${sub.trialEndDate.formatShort()}"
                        } else {
                            "${sub.nextBillingDate.formatShort()} • ${sub.intervalDisplayLabel()}"
                        }
                        SubTrackSubscriptionRow(
                            title = sub.name,
                            subtitle = dateText,
                            amountText = CurrencyFormatter.format(sub.amountMinor, sub.currencyCode),
                            icon = categoryIcon(category?.iconKey),
                            iconTileColor = categoryTileColor(category?.iconKey),
                            statusLabel = sub.status.label,
                            statusColor = statusBadgeColor(sub.status),
                            onClick = { onOpenSubscription(sub.id) },
                        )
                    }
                }

                if (uiState.categoryBreakdown.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        SubTrackSurfaceCard {
                            SubTrackTitleText(text = "Spending by Category")
                            Spacer(modifier = Modifier.height(4.dp))
                            SubTrackCaptionText(text = "Monthly equivalent in ${uiState.totals.reportingCurrency}")
                            Spacer(modifier = Modifier.height(12.dp))
                            SubTrackCategoryBarChart(
                                items = uiState.categoryBreakdown.take(5).map { item ->
                                    CategoryChartEntry(
                                        label = item.category.name,
                                        amountLabel = CurrencyFormatter.format(
                                            item.monthlyMinor,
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

                item {
                    SubTrackSecondaryButton(
                        text = "View All Subscriptions (${uiState.subscriptions.size})",
                        onClick = onSeeAllSubscriptions,
                    )
                }
            }
        }
    }
}
