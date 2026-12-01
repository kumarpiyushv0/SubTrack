package com.example.subtrack.domain.billing

import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

data class SpendTotals(
    val reportingCurrency: String,
    val monthlyMinor: Long,
    val annualMinor: Long,
    val activeCount: Int,
    val trialCount: Int,
    val needsReviewCount: Int,
    val otherCurrencyTotals: Map<String, Long>,
)

/**
 * Decimal-safe monetary calculations in minor currency units.
 * Never sums unlike currencies into one unlabeled total.
 */
object BillingCalculator {

    fun annualizedMinor(subscription: Subscription): Long {
        if (subscription.status == SubscriptionStatus.ARCHIVED ||
            subscription.status == SubscriptionStatus.CANCELLED ||
            subscription.status == SubscriptionStatus.PAUSED
        ) {
            return 0L
        }
        if (subscription.status == SubscriptionStatus.TRIAL && subscription.amountMinor == 0L) {
            return 0L
        }
        return annualizedMinor(
            amountMinor = subscription.amountMinor,
            unit = subscription.intervalUnit,
            count = subscription.intervalCount,
        )
    }

    fun annualizedMinor(
        amountMinor: Long,
        unit: BillingIntervalUnit,
        count: Int,
    ): Long {
        if (amountMinor <= 0L || count <= 0) return 0L
        val amount = BigDecimal.valueOf(amountMinor)
        val divisor = BigDecimal.valueOf(count.toLong())
        val multiplier = when (unit) {
            BillingIntervalUnit.DAY -> BigDecimal.valueOf(365L)
            BillingIntervalUnit.WEEK -> BigDecimal.valueOf(52L)
            BillingIntervalUnit.MONTH -> BigDecimal.valueOf(12L)
            BillingIntervalUnit.YEAR -> BigDecimal.ONE
        }
        return amount.multiply(multiplier)
            .divide(divisor, 0, RoundingMode.HALF_UP)
            .toLong()
    }

    fun monthlyEquivalentMinor(subscription: Subscription): Long {
        val annual = annualizedMinor(subscription)
        return monthlyEquivalentFromAnnual(annual)
    }

    fun monthlyEquivalentFromAnnual(annualMinor: Long): Long {
        if (annualMinor <= 0L) return 0L
        return BigDecimal.valueOf(annualMinor)
            .divide(BigDecimal.valueOf(12L), 0, RoundingMode.HALF_UP)
            .toLong()
    }

    fun calculateTotals(
        subscriptions: List<Subscription>,
        reportingCurrency: String,
    ): SpendTotals {
        val activeOrReview = subscriptions.filter {
            it.status == SubscriptionStatus.ACTIVE || it.status == SubscriptionStatus.NEEDS_REVIEW
        }
        val trialCount = subscriptions.count { it.status == SubscriptionStatus.TRIAL }
        val needsReviewCount = subscriptions.count { it.status == SubscriptionStatus.NEEDS_REVIEW }

        var reportingAnnual = 0L
        val otherAnnual = linkedMapOf<String, Long>()

        for (sub in activeOrReview) {
            val annual = annualizedMinor(sub)
            if (sub.currencyCode.equals(reportingCurrency, ignoreCase = true)) {
                reportingAnnual += annual
            } else {
                otherAnnual[sub.currencyCode] = (otherAnnual[sub.currencyCode] ?: 0L) + annual
            }
        }

        val reportingMonthly = monthlyEquivalentFromAnnual(reportingAnnual)
        val otherMonthly = otherAnnual.mapValues { (_, ann) -> monthlyEquivalentFromAnnual(ann) }

        return SpendTotals(
            reportingCurrency = reportingCurrency,
            monthlyMinor = reportingMonthly,
            annualMinor = reportingAnnual,
            activeCount = activeOrReview.size,
            trialCount = trialCount,
            needsReviewCount = needsReviewCount,
            otherCurrencyTotals = otherMonthly,
        )
    }
}

object CurrencyFormatter {

    val supportedCurrencies: List<String> = listOf("INR", "USD", "EUR", "GBP", "AUD", "CAD", "SGD", "JPY")

    fun fractionDigits(currencyCode: String): Int = runCatching {
        Currency.getInstance(currencyCode).defaultFractionDigits.coerceAtLeast(0)
    }.getOrDefault(2)

    fun toMinorUnits(majorAmount: String, currencyCode: String): Long? {
        val trimmed = majorAmount.trim()
        if (trimmed.isEmpty()) return null
        val decimal = trimmed.toBigDecimalOrNull() ?: return null
        if (decimal < BigDecimal.ZERO) return null
        val digits = fractionDigits(currencyCode)
        return decimal.movePointRight(digits)
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    }

    fun toMajorInputString(amountMinor: Long, currencyCode: String): String {
        val digits = fractionDigits(currencyCode)
        val bd = BigDecimal.valueOf(amountMinor).movePointLeft(digits)
        return bd.stripTrailingZeros().toPlainString()
    }

    fun format(amountMinor: Long, currencyCode: String): String {
        val digits = fractionDigits(currencyCode)
        val major = BigDecimal.valueOf(amountMinor).movePointLeft(digits)
        val locale = when (currencyCode.uppercase(Locale.US)) {
            "INR" -> Locale.Builder().setLanguage("en").setRegion("IN").build()
            "USD" -> Locale.US
            "GBP" -> Locale.UK
            "EUR" -> Locale.GERMANY
            "JPY" -> Locale.JAPAN
            else -> Locale.getDefault()
        }
        return runCatching {
            val nf = NumberFormat.getCurrencyInstance(locale)
            nf.currency = Currency.getInstance(currencyCode)
            val isWhole = major.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0
            nf.maximumFractionDigits = if (isWhole) 0 else digits
            nf.minimumFractionDigits = if (isWhole) 0 else digits
            nf.format(major)
        }.getOrElse {
            "$currencyCode ${major.toPlainString()}"
        }
    }
}
