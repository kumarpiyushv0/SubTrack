package com.example.subtrack.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackFilterChip
import com.example.subtrack.core.designsystem.component.SubTrackParagraphText
import com.example.subtrack.core.designsystem.component.SubTrackPrimaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSegmentedSwitch
import com.example.subtrack.core.designsystem.component.SubTrackSubtitleText
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTextField
import com.example.subtrack.core.designsystem.component.SubTrackToggleSwitch
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.data.reminders.NotificationHelper
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.BillingPreset
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.ui.common.formatShort
import com.example.subtrack.ui.viewmodel.SubscriptionFormState
import com.example.subtrack.ui.viewmodel.SubscriptionFormViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditSubscriptionScreen(
    formState: SubscriptionFormState,
    formViewModel: SubscriptionFormViewModel,
    categories: List<Category>,
    existingSubscriptions: List<Subscription>,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val colors = SubTrackTheme.colors
    val context = LocalContext.current
    var showNextDatePicker by remember { mutableStateOf(false) }
    var showTrialEndPicker by remember { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionDeniedNote = !granted
    }

    val reminderChoices = listOf(
        null to "Off",
        0 to "On day",
        1 to "1d before",
        3 to "3d before",
        7 to "7d before",
    )

    val paymentLabels = listOf("UPI", "Credit Card", "Debit Card", "Wallet", "NetBanking", "Other")

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = if (formState.editingId == null) "Add Subscription" else "Edit Subscription",
                onBackClick = onBack,
            )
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SubTrackTextField(
                value = formState.name,
                onValueChange = { formViewModel.updateName(it, existingSubscriptions) },
                label = "Service Name",
                placeholder = "e.g., Netflix, Spotify, iCloud",
                errorText = formState.nameError,
            )

            if (formState.duplicateNameWarning) {
                SubTrackCaptionText(
                    text = "Note: You already have an active subscription with this name.",
                    color = colors.statusNeedsReview,
                )
            }

            SubTrackTextField(
                value = formState.amountInput,
                onValueChange = formViewModel::updateAmount,
                label = if (formState.isTrial) "Current Trial Amount (${formState.currencyCode})" else "Price (${formState.currencyCode})",
                placeholder = "0.00",
                errorText = formState.amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTrackSubtitleText(text = "Currency")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CurrencyFormatter.supportedCurrencies.forEach { code ->
                        SubTrackFilterChip(
                            label = code,
                            selected = formState.currencyCode == code,
                            onClick = { formViewModel.updateCurrency(code) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTrackSubtitleText(text = "Billing Frequency")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BillingPreset.entries.forEach { preset ->
                        SubTrackFilterChip(
                            label = preset.label,
                            selected = formState.preset == preset,
                            onClick = { formViewModel.updatePreset(preset) },
                        )
                    }
                }
            }

            if (formState.preset == BillingPreset.CUSTOM) {
                SubTrackSurfaceCard(modifier = Modifier.animateContentSize()) {
                    SubTrackSubtitleText(text = "Custom Interval")
                    Spacer(modifier = Modifier.height(8.dp))
                    SubTrackTextField(
                        value = formState.customIntervalCount,
                        onValueChange = formViewModel::updateCustomCount,
                        label = "Repeat Every",
                        errorText = formState.customCountError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackSegmentedSwitch(
                        options = listOf(
                            BillingIntervalUnit.DAY to "Days",
                            BillingIntervalUnit.WEEK to "Weeks",
                            BillingIntervalUnit.MONTH to "Months",
                            BillingIntervalUnit.YEAR to "Years",
                        ),
                        selected = formState.customIntervalUnit,
                        onSelect = formViewModel::updateCustomUnit,
                    )
                }
            }

            SubTrackSurfaceCard(modifier = Modifier.animateContentSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SubTrackSubtitleText(text = "Free Trial")
                        SubTrackCaptionText(text = "Track trial end separately before paid conversion.")
                    }
                    SubTrackToggleSwitch(
                        checked = formState.isTrial,
                        onCheckedChange = formViewModel::updateTrialEnabled,
                    )
                }

                if (formState.isTrial) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTrialEndPicker = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            SubTrackCaptionText(text = "Trial End Date")
                            SubTrackBodyText(text = formState.trialEndDate.formatShort())
                        }
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Select Trial End Date",
                            tint = colors.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SubTrackTextField(
                        value = formState.expectedFirstChargeInput,
                        onValueChange = formViewModel::updateExpectedFirstCharge,
                        label = "Expected Paid Amount After Trial (optional)",
                        placeholder = "e.g., 499",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
            }

            if (!formState.isTrial) {
                SubTrackSurfaceCard(onClick = { showNextDatePicker = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            SubTrackCaptionText(text = "Next Billing Date")
                            Spacer(modifier = Modifier.height(2.dp))
                            SubTrackSubtitleText(text = formState.nextBillingDate.formatShort())
                        }
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Select Next Billing Date",
                            tint = colors.primary,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTrackSubtitleText(text = "Renewal Reminder (Best-effort)")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    reminderChoices.forEach { (days, label) ->
                        SubTrackFilterChip(
                            label = label,
                            selected = formState.reminderLeadDays == days,
                            onClick = {
                                formViewModel.updateReminderLeadDays(days)
                                if (days != null &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                        )
                    }
                }
                if (permissionDeniedNote) {
                    SubTrackParagraphText(
                        text = "Notifications are currently denied. Reminders are saved, and you can enable permission anytime in Settings.",
                        color = colors.statusNeedsReview,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTrackSubtitleText(text = "Category")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        SubTrackFilterChip(
                            label = cat.name,
                            selected = formState.categoryId == cat.id,
                            onClick = { formViewModel.updateCategory(cat.id) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTrackSubtitleText(text = "Payment Label (no card numbers)")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    paymentLabels.forEach { label ->
                        SubTrackFilterChip(
                            label = label,
                            selected = formState.paymentMethodLabel == label,
                            onClick = {
                                val next = if (formState.paymentMethodLabel == label) "" else label
                                formViewModel.updatePaymentLabel(next)
                            },
                        )
                    }
                }
            }

            SubTrackTextField(
                value = formState.notes,
                onValueChange = formViewModel::updateNotes,
                label = "Notes (optional)",
                placeholder = "Plan tier, cancellation notes, etc.",
                singleLine = false,
            )

            Spacer(modifier = Modifier.height(8.dp))

            SubTrackPrimaryButton(
                text = if (formState.editingId == null) "Save Subscription" else "Update Subscription",
                isLoading = formState.isSaving,
                onClick = { formViewModel.save(onSaved) },
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showNextDatePicker) {
        SubTrackDatePickerDialog(
            initialDate = formState.nextBillingDate,
            onConfirm = {
                formViewModel.updateNextBillingDate(it)
                showNextDatePicker = false
            },
            onDismiss = { showNextDatePicker = false },
        )
    }

    if (showTrialEndPicker) {
        SubTrackDatePickerDialog(
            initialDate = formState.trialEndDate,
            onConfirm = {
                formViewModel.updateTrialEndDate(it)
                showTrialEndPicker = false
            },
            onDismiss = { showTrialEndPicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubTrackDatePickerDialog(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis ?: initialMillis
                    val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    onConfirm(date)
                },
            ) { Text("Select") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    ) {
        DatePicker(state = state)
    }
}
