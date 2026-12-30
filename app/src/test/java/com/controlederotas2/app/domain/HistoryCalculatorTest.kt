package com.controlederotas2.app.domain

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HistoryCalculatorTest {

    private fun trip(
        year: Int = 2026,
        month: Int = 12,
        day: Int,
        km: Int = 100,
        stops: Int = 0,
        gasoline: Double = 0.0,
        other: Double = 0.0,
        city: String = "Cidade"
    ) = LocalTrip(
        date = LocalDate.of(year, month, day),
        kilometers = km,
        stops = stops,
        gasolineCost = gasoline,
        otherCost = other,
        city = city
    )

    private fun billing(year: Int = 2026, month: Int = 12, day: Int, total: Double) =
        BillingRecord(
            date = LocalDate.of(year, month, day),
            kilometers = 100.0,
            stops = 0,
            total = total
        )

    @Test
    fun computesMonthTotalsAndNet() {
        val trips = listOf(
            trip(day = 1, km = 200, stops = 10, gasoline = 88.0, other = 22.0),
            trip(day = 6, km = 300, stops = 20)
        )
        val billing = listOf(billing(day = 1, total = 100.0))
        val month = computeYearHistory(trips, billing, 2026).months.single()

        assertEquals(12, month.month.monthValue)
        assertEquals(2, month.tripCount)
        assertEquals(500, month.totalKilometers)
        assertEquals(30, month.totalStops)
        assertEquals(88.0 + 22.0, month.expenses, 0.001)
        assertEquals(month.gross - month.expenses, month.net, 0.001)
        assertEquals(100.0, month.billingGross!!, 0.001)
        assertTrue(month.billingDifference!!.difference < 0.0)
    }

    @Test
    fun aggregatesYearAndOnlyIncludesMonthsWithData() {
        val trips = listOf(
            trip(month = 12, day = 1, km = 100, stops = 0),
            trip(month = 11, day = 2, km = 100, stops = 0)
        )
        val billing = listOf(
            billing(month = 12, day = 1, total = 200.0),
            billing(month = 11, day = 2, total = 150.0)
        )
        val history = computeYearHistory(trips, billing, 2026)

        assertEquals(listOf(12, 11), history.months.map { it.month.monthValue })
        assertEquals(2, history.tripCount)
        // Base gross per trip is 275.0 (fixed pay), actual may include sunday bonus
        // Base gross per trip is 275.0 (fixed pay); actual includes sunday bonus of 40.0 for one trip
        assertEquals(590.0, history.gross, 0.001)
        assertEquals(590.0, history.net, 0.001)
        assertEquals(350.0, history.billingGross!!, 0.001)
        assertEquals(-240.0, history.billingDifference!!.difference, 0.001)
    }

    @Test
    fun yearWithoutDataHasEmptyMonthsAndZeroTotals() {
        val history = computeYearHistory(emptyList(), emptyList(), 2025)

        assertTrue(history.months.isEmpty())
        assertEquals(0.0, history.gross, 0.001)
        assertEquals(0.0, history.net, 0.001)
        assertEquals(0, history.tripCount)
        assertNull(history.billingDifference)
    }

    @Test
    fun historyYearsUsesDataYearsAndCurrentYear() {
        val trips = listOf(trip(year = 2025, month = 7, day = 1))
        val billing = listOf(billing(year = 2024, month = 1, day = 1, total = 10.0))
        assertEquals(listOf(2026, 2025, 2024), historyYears(trips, billing, 2026))
    }

    @Test
    fun signedCurrencyShowsSignOnlyWhenDifferent() {
        assertEquals("+R$ 10,00", formatSignedCurrency(10.0))
        assertEquals("−R$ 10,00", formatSignedCurrency(-10.0))
        assertEquals("R$ 0,00", formatSignedCurrency(0.0))
    }
}