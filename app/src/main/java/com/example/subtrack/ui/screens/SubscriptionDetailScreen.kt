package com.example.subtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackConfirmDialog
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackDangerButton
import com.example.subtrack.core.designsystem.component.SubTrackDisplayText
import com.example.subtrack.core.designsystem.component.SubTrackIconActionButton
import com.example.subtrack.core.designsystem.component.SubTrackParagraphText
import com.example.subtrack.core.designsystem.component.SubTrackPrimaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSecondaryButton
import com.example.subtrack.core.designsystem.component.SubTrackStatusBadge
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.BillingCalculator
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.ui.common.formatShort
import com.example.subtrack.ui.common.statusBadgeColor

@Composable
fun SubscriptionDetailScreen(
    subscription: Subscription?,
    category: Category?,
    onBack: () -> Unit,
    onEdit: (Subscription) -> Unit,
    onConfirmRenewal: (String) -> Unit,
    onConvertTrial: (String) -> Unit,
    onUpdateStatus: (String, SubscriptionStatus) -> Unit,
    onDelete: (String) -> Unit,
) {
    val colors = SubTrackTheme.colors
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    if (subscription == null) {
        SubTrackCurvedScaffold(
            topBar = { SubTrackTopBar(title = "Details", onBackClick = onBack) },
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SubTrackTitleText(text = "Subscription not found")
            }
        }
        return
    }

    val monthlyEq = BillingCalculator.monthlyEquivalentMinor(subscription)
    val annualEq = BillingCalculator.annualizedMinor(subscription)

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = subscription.name,
                subtitle = category?.name ?: "Subscription",
                onBackClick = onBack,
                actions = {
                    SubTrackIconActionButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Edit Subscription",
                        onClick = { onEdit(subscription) },
                        containerColor = if (colors.isDark) colors.cardSurface else colors.sheetSurface.copy(alpha = 0.85f),
                    )
                },
            )
        },
        headerContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    SubTrackDisplayText(
                        text = CurrencyFormatter.format(subscription.amountMinor, subscription.currencyCode),
                        color = colors.onHeader,
                    )
                    SubTrackCaptionText(
                        text = subscription.intervalDisplayLabel(),
                        color = colors.onHeaderMuted,
                    )
                }
                SubTrackStatusBadge(
                    label = subscription.status.label,
                    color = statusBadgeColor(subscription.status),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = SubTrackTheme.spacing.screenHorizontal,
                    vertical = SubTrackTheme.spacing.sheetTopPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SubTrackSurfaceCard {
                DetailRow("Next Billing Date", subscription.nextBillingDate.formatShort())
                DetailRow(
                    "Monthly Estimate",
                    CurrencyFormatter.format(monthlyEq, subscription.currencyCode),
                )
                DetailRow(
                    "Annual Estimate",
                    CurrencyFormatter.format(annualEq, subscription.currencyCode),
                )
                DetailRow(
                    "Reminder",
                    when (val days = subscription.reminderLeadDays) {
                        null -> "Disabled"
                        0 -> "On renewal day"
                        else -> "$days day(s) before"
                    },
                )
                if (!subscription.paymentMethodLabel.isNullOrBlank()) {
                    DetailRow("Payment Label", subscription.paymentMethodLabel)
                }
            }

            if (subscription.status == SubscriptionStatus.TRIAL) {
                SubTrackSurfaceCard(containerColor = colors.statusTrial.copy(alpha = 0.14f)) {
                    SubTrackTitleText(text = "Free Trial")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "Trial ends ${subscription.trialEndDate?.formatShort() ?: subscription.nextBillingDate.formatShort()}. Confirm below once you decide.",
                    )
                    if (subscription.expectedFirstChargeMinor != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SubTrackBodyText(
                            text = "Expected paid price: ${
                                CurrencyFormatter.format(subscription.expectedFirstChargeMinor, subscription.currencyCode)
                            }",
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SubTrackPrimaryButton(
                        text = "Confirm Converted to Paid",
                        onClick = { onConvertTrial(subscription.id) },
                    )
                }
            }

            if (subscription.status == SubscriptionStatus.ACTIVE ||
                subscription.status == SubscriptionStatus.NEEDS_REVIEW
            ) {
                SubTrackPrimaryButton(
                    text = "Confirm Renewed (Advance Date)",
                    onClick = { onConfirmRenewal(subscription.id) },
                )
            }

            if (subscription.status == SubscriptionStatus.PAUSED) {
                SubTrackPrimaryButton(
                    text = "Resume Subscription",
                    onClick = { onUpdateStatus(subscription.id, SubscriptionStatus.ACTIVE) },
                )
            } else if (subscription.status == SubscriptionStatus.ACTIVE) {
                SubTrackSecondaryButton(
                    text = "Pause",
                    onClick = { onUpdateStatus(subscription.id, SubscriptionStatus.PAUSED) },
                )
            }

            if (subscription.status != SubscriptionStatus.CANCELLED) {
                SubTrackSecondaryButton(
                    text = "Mark as Cancelled",
                    onClick = { showCancelDialog = true },
                )
            }

            if (subscription.status != SubscriptionStatus.ARCHIVED) {
                SubTrackSecondaryButton(
                    text = "Archive",
                    onClick = { onUpdateStatus(subscription.id, SubscriptionStatus.ARCHIVED) },
                )
            } else {
                SubTrackSecondaryButton(
                    text = "Restore from Archive",
                    onClick = { onUpdateStatus(subscription.id, SubscriptionStatus.ACTIVE) },
                )
            }

            if (!subscription.notes.isNullOrBlank()) {
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Notes")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(text = subscription.notes)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            SubTrackDangerButton(
                text = "Delete Subscription",
                onClick = { showDeleteDialog = true },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showCancelDialog) {
        SubTrackConfirmDialog(
            title = "Mark as Cancelled?",
            message = "This stops future reminders in SubTrack and preserves your record. Remember to cancel directly with the merchant.",
            confirmText = "Mark Cancelled",
            dismissText = "Keep Active",
            onConfirm = {
                showCancelDialog = false
                onUpdateStatus(subscription.id, SubscriptionStatus.CANCELLED)
            },
            onDismiss = { showCancelDialog = false },
        )
    }

    if (showDeleteDialog) {
        SubTrackConfirmDialog(
            title = "Delete ${subscription.name}?",
            message = "This permanently removes the record and cancels any pending reminders. Consider Archiving if you want to keep history.",
            confirmText = "Delete Permanently",
            dismissText = "Cancel",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDelete(subscription.id)
                onBack()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SubTrackCaptionText(text = label)
        SubTrackBodyText(text = value)
    }
}
