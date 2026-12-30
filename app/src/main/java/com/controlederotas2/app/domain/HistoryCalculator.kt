package com.controlederotas2.app.domain

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import java.time.LocalDate
import java.time.YearMonth

data class HistoryMonthSummary(
    val month: YearMonth,
    val gross: Double,
    val expenses: Double,
    val gasolineCost: Double,
    val otherCost: Double,
    val net: Double,
    val tripCount: Int,
    val totalKilometers: Int,
    val totalStops: Int,
    val billingGross: Double?,
    val billingDifference: ComparisonState?
)

data class YearHistory(
    val year: Int,
    val months: List<HistoryMonthSummary>,
    val gross: Double,
    val expenses: Double,
    val net: Double,
    val tripCount: Int,
    val totalKilometers: Int,
    val totalStops: Int,
    val billingGross: Double?,
    val billingDifference: ComparisonState?
)

private fun computeMonthSummary(
    month: YearMonth,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>
): HistoryMonthSummary {
    val dashboard = computeHome(trips, billing, month, HomePeriod.TOTAL)
    return HistoryMonthSummary(
        month = month,
        gross = dashboard.gross,
        expenses = dashboard.expenses,
        gasolineCost = dashboard.gasolineCost,
        otherCost = dashboard.otherCost,
        net = dashboard.net,
        tripCount = dashboard.tripCount,
        totalKilometers = dashboard.totalKilometers,
        totalStops = dashboard.totalStops,
        billingGross = dashboard.billingGross,
        billingDifference = dashboard.billingDifference
    )
}

fun computeYearHistory(
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    year: Int
): YearHistory {
    val allMonths = (12 downTo 1).map { monthNumber ->
        val month = YearMonth.of(year, monthNumber)
        month to computeMonthSummary(month, trips, billing)
    }
    val activeMonths = allMonths
        .filter { (month, _) ->
            trips.any { YearMonth.from(it.date) == month } ||
                billing.any { YearMonth.from(it.date) == month }
        }
        .map { it.second }

    val gross = allMonths.sumOf { it.second.gross }
    val expenses = allMonths.sumOf { it.second.expenses }
    val net = allMonths.sumOf { it.second.net }
    val tripCount = allMonths.sumOf { it.second.tripCount }
    val totalKilometers = allMonths.sumOf { it.second.totalKilometers }
    val totalStops = allMonths.sumOf { it.second.totalStops }

    val yearBilling = billing
        .filter { it.date.year == year }
        .takeIf { it.isNotEmpty() }
        ?.sumOf { it.total }

    return YearHistory(
        year = year,
        months = activeMonths,
        gross = gross,
        expenses = expenses,
        net = net,
        tripCount = tripCount,
        totalKilometers = totalKilometers,
        totalStops = totalStops,
        billingGross = yearBilling,
        billingDifference = compareQuantity(gross, yearBilling)
    )
}

fun historyYears(
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    currentYear: Int = LocalDate.now().year
): List<Int> = buildSet {
    add(currentYear)
    trips.forEach { add(it.date.year) }
    billing.forEach { add(it.date.year) }
}.sortedDescending()

fun formatSignedCurrency(value: Double): String {
    val sign = when {
        value > PAYMENT_TOLERANCE -> "+"
        value < -PAYMENT_TOLERANCE -> "−"
        else -> ""
    }
    return "$sign${formatCurrency(kotlin.math.abs(value))}"
}
