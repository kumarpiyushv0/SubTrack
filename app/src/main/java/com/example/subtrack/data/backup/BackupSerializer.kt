package com.example.subtrack.data.backup

import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAt: String,
    val subscriptions: List<BackupSubscription>,
    val categories: List<BackupCategory> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class BackupSubscription(
    val id: String,
    val name: String,
    val amountMinor: Long,
    val currencyCode: String,
    val intervalUnit: String,
    val intervalCount: Int,
    val nextBillingDate: String,
    val startDate: String? = null,
    val categoryId: String? = null,
    val paymentMethodLabel: String? = null,
    val status: String,
    val trialEndDate: String? = null,
    val expectedFirstChargeMinor: Long? = null,
    val expectedFirstChargeDate: String? = null,
    val reminderLeadDays: Int? = null,
    val notes: String? = null,
    val websiteUrl: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class BackupCategory(
    val id: String,
    val name: String,
    val iconKey: String,
    val isBuiltIn: Boolean,
    val sortOrder: Int,
)

data class ParsedBackup(
    val schemaVersion: Int,
    val exportedAt: String,
    val subscriptions: List<Subscription>,
    val categories: List<Category>,
)

enum class ImportMode {
    REPLACE,
    MERGE,
}

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun exportToJson(
        subscriptions: List<Subscription>,
        categories: List<Category>,
    ): String {
        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAt = Instant.now().toString(),
            subscriptions = subscriptions.filterNot { it.isSample }.map { sub ->
                BackupSubscription(
                    id = sub.id,
                    name = sub.name,
                    amountMinor = sub.amountMinor,
                    currencyCode = sub.currencyCode,
                    intervalUnit = sub.intervalUnit.name,
                    intervalCount = sub.intervalCount,
                    nextBillingDate = sub.nextBillingDate.toString(),
                    startDate = sub.startDate?.toString(),
                    categoryId = sub.categoryId,
                    paymentMethodLabel = sub.paymentMethodLabel,
                    status = sub.status.name,
                    trialEndDate = sub.trialEndDate?.toString(),
                    expectedFirstChargeMinor = sub.expectedFirstChargeMinor,
                    expectedFirstChargeDate = sub.expectedFirstChargeDate?.toString(),
                    reminderLeadDays = sub.reminderLeadDays,
                    notes = sub.notes,
                    websiteUrl = sub.websiteUrl,
                    createdAt = sub.createdAt.toString(),
                    updatedAt = sub.updatedAt.toString(),
                )
            },
            categories = categories.map { cat ->
                BackupCategory(
                    id = cat.id,
                    name = cat.name,
                    iconKey = cat.iconKey,
                    isBuiltIn = cat.isBuiltIn,
                    sortOrder = cat.sortOrder,
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun parseAndValidate(rawJson: String): Result<ParsedBackup> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        require(payload.schemaVersion in 1..BackupPayload.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${payload.schemaVersion}"
        }
        val subs = payload.subscriptions.map { item ->
            require(item.name.isNotBlank()) { "Subscription name cannot be blank" }
            require(item.amountMinor >= 0L) { "Negative amount in backup" }
            Subscription(
                id = item.id,
                name = item.name,
                amountMinor = item.amountMinor,
                currencyCode = item.currencyCode,
                intervalUnit = BillingIntervalUnit.valueOf(item.intervalUnit),
                intervalCount = item.intervalCount.coerceAtLeast(1),
                nextBillingDate = LocalDate.parse(item.nextBillingDate),
                startDate = item.startDate?.let(LocalDate::parse),
                categoryId = item.categoryId,
                paymentMethodLabel = item.paymentMethodLabel,
                status = SubscriptionStatus.valueOf(item.status),
                trialEndDate = item.trialEndDate?.let(LocalDate::parse),
                expectedFirstChargeMinor = item.expectedFirstChargeMinor,
                expectedFirstChargeDate = item.expectedFirstChargeDate?.let(LocalDate::parse),
                reminderLeadDays = item.reminderLeadDays,
                notes = item.notes,
                websiteUrl = item.websiteUrl,
                isSample = false,
                createdAt = runCatching { Instant.parse(item.createdAt) }.getOrDefault(Instant.now()),
                updatedAt = runCatching { Instant.parse(item.updatedAt) }.getOrDefault(Instant.now()),
            )
        }
        val cats = payload.categories.map { cat ->
            Category(
                id = cat.id,
                name = cat.name,
                iconKey = cat.iconKey,
                isBuiltIn = cat.isBuiltIn,
                sortOrder = cat.sortOrder,
            )
        }
        ParsedBackup(
            schemaVersion = payload.schemaVersion,
            exportedAt = payload.exportedAt,
            subscriptions = subs,
            categories = cats,
        )
    }
}
