package com.controlederotas2.app.domain

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

const val FIXED_TRIP_PAY = 275.0
const val FREE_KM = 100
const val KM_PAY = 0.75
const val STOP_PAY = 0.30
const val SUNDAY_BONUS = 40.0
const val DEFAULT_HOLIDAY_BONUS = 40.0
const val PAYMENT_TOLERANCE = 0.005

enum class HomePeriod(val label: String) {
    TOTAL("Total"),
    FIRST_FORTNIGHT("1ª Quinzena"),
    SECOND_FORTNIGHT("2ª Quinzena")
}

fun HomePeriod.range(month: YearMonth): ClosedRange<LocalDate> = when (this) {
    HomePeriod.TOTAL -> month.atDay(1)..month.atEndOfMonth()
    HomePeriod.FIRST_FORTNIGHT -> month.atDay(1)..month.atDay(15)
    HomePeriod.SECOND_FORTNIGHT -> month.atDay(16)..month.atEndOfMonth()
}

fun LocalTrip.isWorkDay(): Boolean = city.trim() != NOT_WORKED_CITY

fun LocalTrip.holidayBonusAmount(): Double =
    holidayBonus ?: if (date in holidayDates(date.year)) DEFAULT_HOLIDAY_BONUS else 0.0

data class ComparisonState(val difference: Double, val state: ComparisonStatus) {
    enum class ComparisonStatus { LESS, MORE, EQUAL }
}

fun compareQuantity(mine: Double, rodaCoop: Double?): ComparisonState? {
    if (rodaCoop == null) return null
    val difference = rodaCoop - mine
    val status = when {
        difference > PAYMENT_TOLERANCE -> ComparisonState.ComparisonStatus.MORE
        difference < -PAYMENT_TOLERANCE -> ComparisonState.ComparisonStatus.LESS
        else -> ComparisonState.ComparisonStatus.EQUAL
    }
    return ComparisonState(difference, status)
}

data class MonthlyNetPoint(
    val label: String,
    val net: Double,
    val expenses: Double
)

data class HomeDashboard(
    val month: YearMonth,
    val period: HomePeriod,
    val net: Double,
    val gross: Double,
    val expenses: Double,
    val gasolineCost: Double,
    val otherCost: Double,
    val baseEarnings: Double,
    val kilometerEarnings: Double,
    val stopEarnings: Double,
    val sundayBonus: Double,
    val holidayBonus: Double,
    val tripCount: Int,
    val totalKilometers: Int,
    val totalStops: Int,
    val sundayDates: List<LocalDate>,
    val holidayDates: List<LocalDate>,
    val billingGross: Double?,
    val billingAdditional: Double?,
    val billingKilometers: Double?,
    val billingTrips: Int?,
    val billingStops: Int?,
    val chart: List<MonthlyNetPoint>,
    val netTrendPercent: Double?
) {
    val additionalBonus: Double get() = sundayBonus + holidayBonus
    val shortage: Double? get() = billingGross?.let { gross - it }
    val billingDifference: ComparisonState? get() = compareQuantity(gross, billingGross)
    val additionalDifference: ComparisonState? get() = compareQuantity(additionalBonus, billingAdditional)
    val kilometerDifference: ComparisonState? get() = compareQuantity(totalKilometers.toDouble(), billingKilometers)
    val tripDifference: ComparisonState? get() = compareQuantity(tripCount.toDouble(), billingTrips?.toDouble())
    val stopDifference: ComparisonState? get() = compareQuantity(totalStops.toDouble(), billingStops?.toDouble())
}

private fun workedTrips(
    trips: List<LocalTrip>,
    start: LocalDate,
    end: LocalDate
): List<LocalTrip> = trips.filter { it.date in start..end && it.isWorkDay() }

private fun expectedGross(trips: List<LocalTrip>): Double {
    val base = trips.size * FIXED_TRIP_PAY
    val km = trips.sumOf { (it.kilometers - FREE_KM).coerceAtLeast(0) * KM_PAY }
    val stops = trips.sumOf { it.stops * STOP_PAY }
    val sundays = trips.map { it.date }.distinct().count { it.dayOfWeek == DayOfWeek.SUNDAY }
    val holidays = trips.sumOf { it.holidayBonusAmount() }
    return base + km + stops + sundays * SUNDAY_BONUS + holidays
}

private fun totalExpenses(trips: List<LocalTrip>): Double =
    trips.sumOf { it.gasolineCost + it.otherCost }

private fun monthLabel(month: YearMonth): String {
    val names = listOf(
        "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
        "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    )
    return names[month.monthValue - 1]
}

fun computeHome(
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    month: YearMonth = YearMonth.now(),
    period: HomePeriod = HomePeriod.TOTAL
): HomeDashboard {
    val range = period.range(month)
    val worked = workedTrips(trips, range.start, range.endInclusive)

    val baseEarnings = worked.size * FIXED_TRIP_PAY
    val kilometerEarnings = worked.sumOf { (it.kilometers - FREE_KM).coerceAtLeast(0) * KM_PAY }
    val stopEarnings = worked.sumOf { it.stops * STOP_PAY }
    val sundayDates = worked.map { it.date }.distinct()
        .filter { it.dayOfWeek == DayOfWeek.SUNDAY }
        .sorted()
    val sundayBonus = sundayDates.size * SUNDAY_BONUS
    val holidayDatesWorked = worked.filter { it.holidayBonusAmount() > 0.0 }
        .map { it.date }.distinct().sorted()
    val holidayBonus = worked.sumOf { it.holidayBonusAmount() }
    val gross = baseEarnings + kilometerEarnings + stopEarnings + sundayBonus + holidayBonus

    val gasolineCost = worked.sumOf { it.gasolineCost }
    val otherCost = worked.sumOf { it.otherCost }
    val expenses = gasolineCost + otherCost

    val billingInPeriod = billing.filter { it.date in range.start..range.endInclusive }
    val hasBilling = billingInPeriod.isNotEmpty()
    val expectedAdditional = sundayBonus + holidayBonus
    val billingAdditional = if (!hasBilling) {
        null
    } else {
        billingInPeriod.sumOf { record ->
            val dom = record.domFeriado
            when {
                dom != null && dom > 0.0 -> dom
                dom != null -> dom
                expectedAdditional > 0.0 && (record.incentive ?: 0.0) > 0.0 -> record.incentive ?: 0.0
                else -> 0.0
            }
        }
    }

    val chart = (6 downTo 0).map { monthsAgo ->
        val chartMonth = month.minusMonths(monthsAgo.toLong())
        val chartRange = HomePeriod.TOTAL.range(chartMonth)
        val chartTrips = workedTrips(trips, chartRange.start, chartRange.endInclusive)
        val chartGross = expectedGross(chartTrips)
        val chartExpenses = totalExpenses(chartTrips)
        MonthlyNetPoint(
            label = monthLabel(chartMonth),
            net = chartGross - chartExpenses,
            expenses = chartExpenses
        )
    }

    val previousMonth = month.minusMonths(1)
    val previousRange = period.range(previousMonth)
    val previousTrips = workedTrips(trips, previousRange.start, previousRange.endInclusive)
    val previousNet = expectedGross(previousTrips) - totalExpenses(previousTrips)
    val currentNet = gross - expenses
    val trend = if (abs(previousNet) > PAYMENT_TOLERANCE) {
        ((currentNet - previousNet) / previousNet) * 100.0
    } else {
        null
    }

    return HomeDashboard(
        month = month,
        period = period,
        net = currentNet,
        gross = gross,
        expenses = expenses,
        gasolineCost = gasolineCost,
        otherCost = otherCost,
        baseEarnings = baseEarnings,
        kilometerEarnings = kilometerEarnings,
        stopEarnings = stopEarnings,
        sundayBonus = sundayBonus,
        holidayBonus = holidayBonus,
        tripCount = worked.size,
        totalKilometers = worked.sumOf { it.kilometers },
        totalStops = worked.sumOf { it.stops },
        sundayDates = sundayDates,
        holidayDates = holidayDatesWorked,
        billingGross = billingInPeriod.takeIf { hasBilling }?.sumOf { it.total },
        billingAdditional = billingAdditional,
        billingKilometers = billingInPeriod.takeIf { hasBilling }?.sumOf { it.kilometers },
        billingTrips = billingInPeriod.takeIf { hasBilling }?.size,
        billingStops = billingInPeriod.takeIf { hasBilling }?.sumOf { it.stops },
        chart = chart,
        netTrendPercent = trend
    )
}

fun formatCurrency(value: Double): String =
    "R$ %,.2f".format(java.util.Locale("pt", "BR"), value)

fun formatCompactCurrency(value: Double): String {
    val absValue = abs(value)
    return when {
        absValue >= 1000.0 -> "R$ %.0f mil".format(java.util.Locale("pt", "BR"), value / 1000.0)
        else -> "R$ %.0f".format(java.util.Locale("pt", "BR"), value)
    }
}

fun formatKilometers(value: Double): String =
    if (abs(value - value.toLong()) < 0.01) {
        "%,d".format(java.util.Locale("pt", "BR"), value.toLong()).replace('.', '.') + " km"
    } else {
        "%,.1f".format(java.util.Locale("pt", "BR"), value) + " km"
    }

fun formatInteger(value: Int): String =
    "%,d".format(java.util.Locale("pt", "BR"), value)
