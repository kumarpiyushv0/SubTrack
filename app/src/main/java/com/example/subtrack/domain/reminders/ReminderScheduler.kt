package com.example.subtrack.domain.reminders

import com.example.subtrack.domain.model.Subscription

interface ReminderScheduler {
    fun scheduleReminder(subscription: Subscription)
    fun cancelReminder(subscriptionId: String)
}
