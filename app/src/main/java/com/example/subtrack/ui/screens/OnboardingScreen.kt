package com.example.subtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.subtrack.core.designsystem.component.SubTrackBodyText
import com.example.subtrack.core.designsystem.component.SubTrackCaptionText
import com.example.subtrack.core.designsystem.component.SubTrackCurvedScaffold
import com.example.subtrack.core.designsystem.component.SubTrackDisplayText
import com.example.subtrack.core.designsystem.component.SubTrackFilterChip
import com.example.subtrack.core.designsystem.component.SubTrackParagraphText
import com.example.subtrack.core.designsystem.component.SubTrackPrimaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSecondaryButton
import com.example.subtrack.core.designsystem.component.SubTrackSurfaceCard
import com.example.subtrack.core.designsystem.component.SubTrackTextButton
import com.example.subtrack.core.designsystem.component.SubTrackTitleText
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.billing.CurrencyFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialCurrency: String,
    onFinishWithAdd: (currencyCode: String) -> Unit,
    onFinishWithSample: (currencyCode: String) -> Unit,
    onSkip: (currencyCode: String) -> Unit,
) {
    val colors = SubTrackTheme.colors
    var step by remember { mutableIntStateOf(0) }
    var selectedCurrency by remember { mutableStateOf(initialCurrency) }

    SubTrackCurvedScaffold(
        headerContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = SubTrackTheme.spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SubTrackDisplayText(
                    text = if (step == 0) "SubTrack" else "Your Preferences",
                    color = colors.onHeader,
                )
                Spacer(modifier = Modifier.height(6.dp))
                SubTrackBodyText(
                    text = if (step == 0) {
                        "Never be surprised by a recurring charge."
                    } else {
                        "Private, offline-first, and no account required."
                    },
                    color = colors.onHeaderMuted,
                    textAlign = TextAlign.Center,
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (step == 0) {
                SubTrackSurfaceCard {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackTitleText(text = "100% Local & Private")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "Your subscriptions stay on your device. SubTrack never asks for bank logins, SMS access, or card numbers.",
                    )
                }

                SubTrackSurfaceCard {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = colors.iconTileBlue,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SubTrackTitleText(text = "Trial & Renewal Alerts")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "Track free trials separately from paid plans and get best-effort reminders before renewal dates.",
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                SubTrackPrimaryButton(
                    text = "Continue",
                    onClick = { step = 1 },
                )
                SubTrackTextButton(
                    text = "Skip for now",
                    onClick = { onSkip(selectedCurrency) },
                )
            } else {
                SubTrackSurfaceCard {
                    SubTrackTitleText(text = "Reporting Currency")
                    Spacer(modifier = Modifier.height(6.dp))
                    SubTrackParagraphText(
                        text = "Choose your primary currency for monthly and annual totals. You can change this anytime in Settings.",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CurrencyFormatter.supportedCurrencies.forEach { code ->
                            SubTrackFilterChip(
                                label = code,
                                selected = selectedCurrency == code,
                                onClick = { selectedCurrency = code },
                            )
                        }
                    }
                }

                SubTrackSurfaceCard {
                    SubTrackCaptionText(
                        text = "Reminder notifications are optional and best-effort via Android WorkManager. We'll ask for notification permission only when you enable reminders.",
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                SubTrackPrimaryButton(
                    text = "Add my first subscription",
                    onClick = { onFinishWithAdd(selectedCurrency) },
                )
                SubTrackSecondaryButton(
                    text = "Explore with sample data",
                    onClick = { onFinishWithSample(selectedCurrency) },
                )
                SubTrackTextButton(
                    text = "Go to Dashboard",
                    onClick = { onSkip(selectedCurrency) },
                )
            }
        }
    }
}
