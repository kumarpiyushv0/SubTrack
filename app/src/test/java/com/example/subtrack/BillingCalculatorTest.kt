package com.example.subtrack

import com.example.subtrack.data.backup.BackupSerializer
import com.example.subtrack.domain.billing.BillingCalculator
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.billing.NextBillingDateCalculator
import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.DefaultCategories
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BillingCalculatorTest {

    private fun sub(
        id: String = "1",
        amountMinor: Long = 10000L,
        currency: String = "INR",
        unit: BillingIntervalUnit = BillingIntervalUnit.MONTH,
        count: Int = 1,
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
    ) = Subscription(
        id = id,
        name = "Service $id",
        amountMinor = amountMinor,
        currencyCode = currency,
        intervalUnit = unit,
        intervalCount = count,
        nextBillingDate = LocalDate.of(2026, 12, 1),
        status = status,
    )

    @Test
    fun annualizedFormulasMatchPlanSpec() {
        assertEquals(52000L, BillingCalculator.annualizedMinor(sub(amountMinor = 1000L, unit = BillingIntervalUnit.WEEK, count = 1)))
        assertEquals(12000L, BillingCalculator.annualizedMinor(sub(amountMinor = 1000L, unit = BillingIntervalUnit.MONTH, count = 1)))
        assertEquals(4000L, BillingCalculator.annualizedMinor(sub(amountMinor = 1000L, unit = BillingIntervalUnit.MONTH, count = 3)))
        assertEquals(2000L, BillingCalculator.annualizedMinor(sub(amountMinor = 1000L, unit = BillingIntervalUnit.MONTH, count = 6)))
        assertEquals(1000L, BillingCalculator.annualizedMinor(sub(amountMinor = 1000L, unit = BillingIntervalUnit.YEAR, count = 1)))
    }

    @Test
    fun archivedCancelledPausedAndZeroTrialExcludedFromTotals() {
        val list = listOf(
            sub(id = "a", amountMinor = 10000L, status = SubscriptionStatus.ACTIVE),
            sub(id = "b", amountMinor = 50000L, status = SubscriptionStatus.ARCHIVED),
            sub(id = "c", amountMinor = 50000L, status = SubscriptionStatus.CANCELLED),
            sub(id = "d", amountMinor = 50000L, status = SubscriptionStatus.PAUSED),
            sub(id = "e", amountMinor = 0L, status = SubscriptionStatus.TRIAL),
        )
        val totals = BillingCalculator.calculateTotals(list, "INR")
        assertEquals(10000L, totals.monthlyMinor)
        assertEquals(120000L, totals.annualMinor)
        assertEquals(1, totals.activeCount)
        assertEquals(1, totals.trialCount)
    }

    @Test
    fun mixedCurrenciesAreSeparatedFromReportingTotal() {
        val list = listOf(
            sub(id = "inr", amountMinor = 19900L, currency = "INR"),
            sub(id = "usd", amountMinor = 1000L, currency = "USD"),
        )
        val totals = BillingCalculator.calculateTotals(list, "INR")
        assertEquals(19900L, totals.monthlyMinor)
        assertEquals(1000L, totals.otherCurrencyTotals["USD"])
    }

    @Test
    fun monthEndAndLeapYearDateAdvancement() {
        val jan31 = LocalDate.of(2024, 1, 31)
        assertEquals(LocalDate.of(2024, 2, 29), NextBillingDateCalculator.advanceDate(jan31, BillingIntervalUnit.MONTH, 1))

        val feb29 = LocalDate.of(2024, 2, 29)
        assertEquals(LocalDate.of(2025, 2, 28), NextBillingDateCalculator.advanceDate(feb29, BillingIntervalUnit.YEAR, 1))
    }

    @Test
    fun minorUnitParsingAndFormatting() {
        assertEquals(19900L, CurrencyFormatter.toMinorUnits("199", "INR"))
        assertEquals(1549L, CurrencyFormatter.toMinorUnits("15.49", "USD"))
    }

    @Test
    fun backupRoundTripPreservesRecords() {
        val subs = listOf(sub(id = "sub1", amountMinor = 29900L))
        val json = BackupSerializer.exportToJson(subs, DefaultCategories.builtIn)
        val parsed = BackupSerializer.parseAndValidate(json)
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().subscriptions.size)
        assertEquals(29900L, parsed.getOrThrow().subscriptions.first().amountMinor)
    }
}
