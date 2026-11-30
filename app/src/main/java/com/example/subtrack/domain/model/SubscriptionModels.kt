package com.example.subtrack.domain.model

import java.time.Instant
import java.time.LocalDate

enum class BillingIntervalUnit {
    DAY,
    WEEK,
    MONTH,
    YEAR,
}

enum class BillingPreset(
    val label: String,
    val unit: BillingIntervalUnit,
    val count: Int,
) {
    WEEKLY("Weekly", BillingIntervalUnit.WEEK, 1),
    MONTHLY("Monthly", BillingIntervalUnit.MONTH, 1),
    QUARTERLY("Quarterly", BillingIntervalUnit.MONTH, 3),
    HALF_YEARLY("Half-yearly", BillingIntervalUnit.MONTH, 6),
    YEARLY("Yearly", BillingIntervalUnit.YEAR, 1),
    CUSTOM("Custom", BillingIntervalUnit.MONTH, 1),
    ;

    companion object {
        fun from(unit: BillingIntervalUnit, count: Int): BillingPreset = when {
            unit == BillingIntervalUnit.WEEK && count == 1 -> WEEKLY
            unit == BillingIntervalUnit.MONTH && count == 1 -> MONTHLY
            unit == BillingIntervalUnit.MONTH && count == 3 -> QUARTERLY
            unit == BillingIntervalUnit.MONTH && count == 6 -> HALF_YEARLY
            unit == BillingIntervalUnit.YEAR && count == 1 -> YEARLY
            else -> CUSTOM
        }
    }
}

enum class SubscriptionStatus(val label: String) {
    ACTIVE("Active"),
    TRIAL("Trial"),
    PAUSED("Paused"),
    CANCELLED("Cancelled"),
    ARCHIVED("Archived"),
    NEEDS_REVIEW("Needs Review"),
}

data class Subscription(
    val id: String,
    val name: String,
    val amountMinor: Long,
    val currencyCode: String,
    val intervalUnit: BillingIntervalUnit,
    val intervalCount: Int,
    val nextBillingDate: LocalDate,
    val startDate: LocalDate? = null,
    val categoryId: String? = null,
    val paymentMethodLabel: String? = null,
    val status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
    val trialEndDate: LocalDate? = null,
    val expectedFirstChargeMinor: Long? = null,
    val expectedFirstChargeDate: LocalDate? = null,
    val reminderLeadDays: Int? = null,
    val notes: String? = null,
    val websiteUrl: String? = null,
    val isSample: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
) {
    fun intervalDisplayLabel(): String {
        val preset = BillingPreset.from(intervalUnit, intervalCount)
        return if (preset != BillingPreset.CUSTOM) {
            preset.label
        } else {
            val unitText = intervalUnit.name.lowercase().let {
                if (intervalCount == 1) it else "${it}s"
            }
            "Every $intervalCount $unitText"
        }
    }
}

data class Category(
    val id: String,
    val name: String,
    val iconKey: String,
    val isBuiltIn: Boolean = true,
    val sortOrder: Int = 0,
)

object DefaultCategories {
    val builtIn: List<Category> = listOf(
        Category("entertainment", "Entertainment", "movie", true, 1),
        Category("music", "Music", "music", true, 2),
        Category("productivity", "Productivity", "work", true, 3),
        Category("cloud", "Cloud Storage", "cloud", true, 4),
        Category("shopping", "Shopping", "shopping", true, 5),
        Category("education", "Education", "school", true, 6),
        Category("fitness", "Fitness", "fitness", true, 7),
        Category("gaming", "Gaming", "games", true, 8),
        Category("utilities", "Utilities", "bolt", true, 9),
        Category("other", "Other", "category", true, 10),
    )
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

data class UserSettings(
    val reportingCurrency: String = "INR",
    val defaultReminderLeadDays: Int? = 3,
    val notificationsEnabled: Boolean = true,
    val defaultDashboardPeriod: DashboardPeriod = DashboardPeriod.MONTHLY,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
)

enum class DashboardPeriod(val label: String) {
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
}
