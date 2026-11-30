package com.example.subtrack.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackConfirmDialog
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackDangerButton
import com.example.subtrack.core.designsystem.component.SubTrackFilterChip
import com.example.subtrack.core.designsystem.component.SubTrackParagraphText
import com.example.subtrack.core.designsystem.component.SubTrackPrimaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSecondaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSegmentedSwitch
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTextButton
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.component.SubTrackToggleSwitch
import com.example.subtrack.core.designsystem.component.SubTrackTopBar
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.data.backup.ImportMode
import com.example.subtrack.data.backup.ParsedBackup
import com.example.subtrack.data.reminders.NotificationHelper
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.model.ThemeMode
import com.example.subtrack.ui.viewmodel.MainUiState
import com.example.subtrack.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    pendingImport: ParsedBackup?,
) {
    val colors = SubTrackTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (raw != null) {
                viewModel.prepareImport(raw)
            }
        }
    }

    SubTrackCurvedScaffold(
        topBar = {
            SubTrackTopBar(
                title = "Settings & Privacy",
                subtitle = "Offline-first • Local storage",
            )
        },
    ) {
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
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Appearance")
                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackSegmentedSwitch(
                        options = ThemeMode.entries.map { it to it.label },
                        selected = uiState.settings.themeMode,
                        onSelect = viewModel::setThemeMode,
                    )
                }
            }

            item {
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Reporting Currency")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackCaptionText(text = "Used for dashboard and insights totals.")
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CurrencyFormatter.supportedCurrencies.forEach { code ->
                            SubTrackFilterChip(
                                label = code,
                                selected = uiState.settings.reportingCurrency == code,
                                onClick = { viewModel.setReportingCurrency(code) },
                            )
                        }
                    }
                }
            }

            item {
                SubTrackSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SubTrackTitleText(text = "Renewal Reminders")
                            SubTrackCaptionText(
                                text = if (hasPermission) {
                                    "Best-effort local notifications enabled."
                                } else {
                                    "Notification permission not granted."
                                },
                            )
                        }
                        SubTrackToggleSwitch(
                            checked = uiState.settings.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setNotificationsEnabled(enabled)
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                        )
                    }

                    if (!hasPermission) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SubTrackTextButton(
                            text = "Open System Notification Settings",
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            color = colors.primary,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackCaptionText(text = "Default Reminder Lead Time")
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(null to "Off", 0 to "On day", 1 to "1d before", 3 to "3d before", 7 to "7d before").forEach { (days, label) ->
                            SubTrackFilterChip(
                                label = label,
                                selected = uiState.settings.defaultReminderLeadDays == days,
                                onClick = { viewModel.setDefaultReminderLeadDays(days) },
                            )
                        }
                    }
                }
            }

            item {
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Backup & Restore")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "Export a versioned JSON backup of your subscriptions and categories. No sensitive payment credentials are ever stored or exported.",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SubTrackPrimaryButton(
                        text = "Export JSON Backup",
                        onClick = { exportLauncher.launch("subtrack_backup.json") },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackSecondaryButton(
                        text = "Import / Restore Backup",
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    )
                }
            }

            item {
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Privacy & About")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "SubTrack stores all data locally on your device. Reminders are best-effort and do not guarantee merchant billing dates or automatic cancellation.",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SubTrackCaptionText(text = "SubTrack v1.0 • Offline-First MVP")
                }
            }

            item {
                SubTrackDangerButton(
                    text = "Delete All Local Data",
                    onClick = { showDeleteAllDialog = true },
                )
            }
        }
    }

    if (pendingImport != null) {
        SubTrackConfirmDialog(
            title = "Restore Backup",
            message = "Found ${pendingImport.subscriptions.size} subscriptions and ${pendingImport.categories.size} categories (exported ${pendingImport.exportedAt}). Replace existing data or merge?",
            confirmText = "Replace All Existing Data",
            dismissText = "Merge with Existing",
            onConfirm = { viewModel.confirmImport(ImportMode.REPLACE) },
            onDismiss = { viewModel.confirmImport(ImportMode.MERGE) },
        )
    }

    if (showDeleteAllDialog) {
        SubTrackConfirmDialog(
            title = "Delete All Local Data?",
            message = "This permanently deletes all subscriptions, custom categories, and pending reminders from this device.",
            confirmText = "Delete Everything",
            dismissText = "Cancel",
            isDestructive = true,
            onConfirm = {
                showDeleteAllDialog = false
                viewModel.deleteAllLocalData()
            },
            onDismiss = { showDeleteAllDialog = false },
        )
    }
}
