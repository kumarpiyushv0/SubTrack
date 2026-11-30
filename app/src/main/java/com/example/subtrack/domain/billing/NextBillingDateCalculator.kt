package com.example.subtrack.domain.billing

import com.example.subtrack.domain.model.BillingIntervalUnit
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Centralized calendar-based recurrence & reminder date calculations.
 */
object NextBillingDateCalculator {

    fun advanceDate(
        fromDate: LocalDate,
        unit: BillingIntervalUnit,
        count: Int,
    ): LocalDate {
        require(count > 0) { "Interval count must be positive" }
        return when (unit) {
            BillingIntervalUnit.DAY -> fromDate.plusDays(count.toLong())
            BillingIntervalUnit.WEEK -> fromDate.plusWeeks(count.toLong())
            BillingIntervalUnit.MONTH -> fromDate.plusMonths(count.toLong())
            BillingIntervalUnit.YEAR -> fromDate.plusYears(count.toLong())
        }
    }

    fun advanceUntilOnOrAfter(
        fromDate: LocalDate,
        targetFloor: LocalDate,
        unit: BillingIntervalUnit,
        count: Int,
    ): LocalDate {
        var current = fromDate
        while (current.isBefore(targetFloor)) {
            current = advanceDate(current, unit, count)
        }
        return current
    }

    fun computeReminderDate(
        targetDate: LocalDate,
        leadDays: Int,
    ): LocalDate = targetDate.minusDays(leadDays.coerceAtLeast(0).toLong())

    fun daysUntil(
        targetDate: LocalDate,
        today: LocalDate = LocalDate.now(),
    ): Long = ChronoUnit.DAYS.between(today, targetDate)
}
