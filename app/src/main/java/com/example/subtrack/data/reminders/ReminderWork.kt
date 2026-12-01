package com.example.subtrack.data.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.subtrack.MainActivity
import com.example.subtrack.R
import com.example.subtrack.data.datastore.SettingsRepository
import com.example.subtrack.data.local.SubscriptionDao
import com.example.subtrack.data.local.toDomain
import com.example.subtrack.domain.billing.NextBillingDateCalculator
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.domain.reminders.ReminderScheduler
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_ID = "subtrack_renewals"
    const val EXTRA_SUBSCRIPTION_ID = "extra_subscription_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Renewal & Trial Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Best-effort reminders before subscription renewals and trial end dates."
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun postReminderNotification(
        context: Context,
        subscriptionId: String,
        serviceName: String,
        isTrial: Boolean,
        targetDate: LocalDate,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_SUBSCRIPTION_ID, subscriptionId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            subscriptionId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (isTrial) {
            "Trial ending soon: $serviceName"
        } else {
            "Upcoming renewal: $serviceName"
        }
        val body = if (isTrial) {
            "Trial ends on $targetDate. Review whether to keep or cancel."
        } else {
            "Scheduled renewal on $targetDate."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_subtrack)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(subscriptionId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }
}

class WorkManagerReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    private fun workName(subscriptionId: String) = "subtrack_reminder_$subscriptionId"

    override fun scheduleReminder(subscription: Subscription) {
        val leadDays = subscription.reminderLeadDays ?: return
        val targetDate = if (subscription.status == SubscriptionStatus.TRIAL) {
            subscription.trialEndDate ?: subscription.nextBillingDate
        } else {
            subscription.nextBillingDate
        }
        val reminderDate = NextBillingDateCalculator.computeReminderDate(targetDate, leadDays)
        val reminderDateTime = LocalDateTime.of(reminderDate, LocalTime.of(9, 0))
        val now = LocalDateTime.now()

        if (reminderDateTime.isBefore(now)) {
            if (targetDate.isBefore(LocalDate.now())) {
                cancelReminder(subscription.id)
                return
            }
        }

        val delayMillis = Duration.between(now, reminderDateTime).toMillis().coerceAtLeast(0L)
        val inputData = Data.Builder()
            .putString(RenewalReminderWorker.KEY_SUBSCRIPTION_ID, subscription.id)
            .build()

        val request = OneTimeWorkRequestBuilder<RenewalReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(subscription.id),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    override fun cancelReminder(subscriptionId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(subscriptionId))
    }
}

class RenewalReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val subscriptionDao: SubscriptionDao,
    private val settingsRepository: SettingsRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val subscriptionId = inputData.getString(KEY_SUBSCRIPTION_ID) ?: return Result.failure()
        val settings = settingsRepository.settings.first()
        if (!settings.notificationsEnabled) return Result.success()

        val sub = subscriptionDao.getById(subscriptionId)?.toDomain() ?: return Result.success()
        if (sub.status != SubscriptionStatus.ACTIVE && sub.status != SubscriptionStatus.TRIAL) {
            return Result.success()
        }

        val isTrial = sub.status == SubscriptionStatus.TRIAL
        val targetDate = if (isTrial) (sub.trialEndDate ?: sub.nextBillingDate) else sub.nextBillingDate
        NotificationHelper.postReminderNotification(
            context = applicationContext,
            subscriptionId = sub.id,
            serviceName = sub.name,
            isTrial = isTrial,
            targetDate = targetDate,
        )
        return Result.success()
    }

    companion object {
        const val KEY_SUBSCRIPTION_ID = "subscription_id"
    }
}
