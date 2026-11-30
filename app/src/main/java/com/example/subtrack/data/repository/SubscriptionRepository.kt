package com.example.subtrack.data.repository

import androidx.room.withTransaction
import com.example.subtrack.data.local.CategoryDao
import com.example.subtrack.data.local.SubTrackDatabase
import com.example.subtrack.data.local.SubscriptionDao
import com.example.subtrack.data.local.toDomain
import com.example.subtrack.data.local.toEntity
import com.example.subtrack.domain.billing.NextBillingDateCalculator
import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.DefaultCategories
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.domain.reminders.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class SubscriptionRepository(
    private val database: SubTrackDatabase,
    private val subscriptionDao: SubscriptionDao,
    private val categoryDao: CategoryDao,
    private val reminderScheduler: ReminderScheduler,
) {
    fun observeSubscriptions(): Flow<List<Subscription>> =
        subscriptionDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeSubscription(id: String): Flow<Subscription?> =
        subscriptionDao.observeById(id).map { it?.toDomain() }

    fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun ensureBuiltInCategories() {
        if (categoryDao.getAllOnce().isEmpty()) {
            categoryDao.upsertAll(DefaultCategories.builtIn.map { it.toEntity() })
        }
    }

    suspend fun addCustomCategory(name: String, iconKey: String = "category"): Category {
        val current = categoryDao.getAllOnce()
        val category = Category(
            id = "custom_${UUID.randomUUID()}",
            name = name.trim(),
            iconKey = iconKey,
            isBuiltIn = false,
            sortOrder = (current.maxOfOrNull { it.sortOrder } ?: 10) + 1,
        )
        categoryDao.upsert(category.toEntity())
        return category
    }

    suspend fun saveSubscription(subscription: Subscription) {
        val updated = subscription.copy(updatedAt = Instant.now())
        subscriptionDao.upsert(updated.toEntity())
        syncReminder(updated)
    }

    suspend fun updateStatus(id: String, newStatus: SubscriptionStatus) {
        val existing = subscriptionDao.getById(id)?.toDomain() ?: return
        val updated = existing.copy(
            status = newStatus,
            updatedAt = Instant.now(),
        )
        subscriptionDao.upsert(updated.toEntity())
        syncReminder(updated)
    }

    suspend fun confirmRenewal(id: String) {
        val existing = subscriptionDao.getById(id)?.toDomain() ?: return
        val nextDate = NextBillingDateCalculator.advanceDate(
            fromDate = existing.nextBillingDate,
            unit = existing.intervalUnit,
            count = existing.intervalCount,
        )
        val updated = existing.copy(
            status = SubscriptionStatus.ACTIVE,
            nextBillingDate = nextDate,
            updatedAt = Instant.now(),
        )
        subscriptionDao.upsert(updated.toEntity())
        syncReminder(updated)
    }

    suspend fun convertTrialToPaid(id: String) {
        val existing = subscriptionDao.getById(id)?.toDomain() ?: return
        val newAmount = existing.expectedFirstChargeMinor ?: existing.amountMinor
        val startFrom = existing.expectedFirstChargeDate ?: existing.trialEndDate ?: existing.nextBillingDate
        val nextDate = NextBillingDateCalculator.advanceDate(
            fromDate = startFrom,
            unit = existing.intervalUnit,
            count = existing.intervalCount,
        )
        val updated = existing.copy(
            amountMinor = newAmount,
            status = SubscriptionStatus.ACTIVE,
            nextBillingDate = nextDate,
            trialEndDate = null,
            expectedFirstChargeMinor = null,
            expectedFirstChargeDate = null,
            updatedAt = Instant.now(),
        )
        subscriptionDao.upsert(updated.toEntity())
        syncReminder(updated)
    }

    suspend fun deleteSubscription(id: String) {
        subscriptionDao.deleteById(id)
        reminderScheduler.cancelReminder(id)
    }

    suspend fun seedSampleData(currencyCode: String) {
        val today = LocalDate.now()
        val factor = if (currencyCode == "INR") 100L else 10L
        val samples = listOf(
            Subscription(
                id = "sample_netflix",
                name = "Netflix",
                amountMinor = if (currencyCode == "INR") 19900L else 1549L,
                currencyCode = currencyCode,
                intervalUnit = BillingIntervalUnit.MONTH,
                intervalCount = 1,
                nextBillingDate = today.plusDays(3),
                categoryId = "entertainment",
                paymentMethodLabel = "UPI Autopay",
                status = SubscriptionStatus.ACTIVE,
                reminderLeadDays = 1,
                notes = "Mobile / Basic plan",
                isSample = true,
            ),
            Subscription(
                id = "sample_spotify",
                name = "Spotify",
                amountMinor = if (currencyCode == "INR") 11900L else 1099L,
                currencyCode = currencyCode,
                intervalUnit = BillingIntervalUnit.MONTH,
                intervalCount = 1,
                nextBillingDate = today.plusDays(8),
                categoryId = "music",
                paymentMethodLabel = "Debit Card",
                status = SubscriptionStatus.ACTIVE,
                reminderLeadDays = 3,
                isSample = true,
            ),
            Subscription(
                id = "sample_cloud",
                name = "Google One",
                amountMinor = if (currencyCode == "INR") 13000L else 199L,
                currencyCode = currencyCode,
                intervalUnit = BillingIntervalUnit.MONTH,
                intervalCount = 1,
                nextBillingDate = today.plusDays(12),
                categoryId = "cloud",
                paymentMethodLabel = "Credit Card",
                status = SubscriptionStatus.ACTIVE,
                reminderLeadDays = 3,
                isSample = true,
            ),
            Subscription(
                id = "sample_figma_trial",
                name = "Design Studio Pro",
                amountMinor = 0L,
                currencyCode = currencyCode,
                intervalUnit = BillingIntervalUnit.MONTH,
                intervalCount = 1,
                nextBillingDate = today.plusDays(5),
                categoryId = "productivity",
                paymentMethodLabel = "Virtual Card",
                status = SubscriptionStatus.TRIAL,
                trialEndDate = today.plusDays(5),
                expectedFirstChargeMinor = 999L * factor / 10L,
                expectedFirstChargeDate = today.plusDays(5),
                reminderLeadDays = 1,
                notes = "Free 14-day trial — review before conversion",
                isSample = true,
            ),
        )
        subscriptionDao.upsertAll(samples.map { it.toEntity() })
        samples.forEach { syncReminder(it) }
    }

    suspend fun clearSampleData() {
        val current = subscriptionDao.getAllOnce().filter { it.isSample }
        subscriptionDao.deleteSampleData()
        current.forEach { reminderScheduler.cancelReminder(it.id) }
    }

    suspend fun replaceAllData(subscriptions: List<Subscription>, categories: List<Category>) {
        val existing = subscriptionDao.getAllOnce()
        database.withTransaction {
            subscriptionDao.deleteAll()
            categoryDao.deleteCustomCategories()
            categoryDao.upsertAll(categories.map { it.toEntity() })
            subscriptionDao.upsertAll(subscriptions.map { it.toEntity() })
        }
        existing.forEach { reminderScheduler.cancelReminder(it.id) }
        subscriptions.forEach { syncReminder(it) }
    }

    suspend fun mergeData(subscriptions: List<Subscription>, categories: List<Category>) {
        database.withTransaction {
            categoryDao.upsertAll(categories.map { it.toEntity() })
            subscriptionDao.upsertAll(subscriptions.map { it.toEntity() })
        }
        subscriptions.forEach { syncReminder(it) }
    }

    suspend fun deleteAllData() {
        val existing = subscriptionDao.getAllOnce()
        subscriptionDao.deleteAll()
        categoryDao.deleteCustomCategories()
        existing.forEach { reminderScheduler.cancelReminder(it.id) }
    }

    suspend fun getAllOnce(): List<Subscription> = subscriptionDao.getAllOnce().map { it.toDomain() }

    suspend fun getAllCategoriesOnce(): List<Category> = categoryDao.getAllOnce().map { it.toDomain() }

    private fun syncReminder(subscription: Subscription) {
        val leadDays = subscription.reminderLeadDays
        val isRemindable = subscription.status == SubscriptionStatus.ACTIVE ||
            subscription.status == SubscriptionStatus.TRIAL
        if (!isRemindable || leadDays == null) {
            reminderScheduler.cancelReminder(subscription.id)
        } else {
            reminderScheduler.scheduleReminder(subscription)
        }
    }
}
