package com.controlederotas2.app.domain

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HomeCalculatorTest {
    private val month = YearMonth.of(2026, 12)

    private fun trip(
        day: Int,
        km: Int = 100,
        stops: Int = 0,
        gasoline: Double = 0.0,
        other: Double = 0.0,
        city: String = "Cidade",
        holiday: Double? = null
    ) = LocalTrip(
        date = LocalDate.of(2026, 12, day),
        kilometers = km,
        stops = stops,
        gasolineCost = gasoline,
        otherCost = other,
        holidayBonus = holiday,
        city = city
    )

    @Test
    fun computesExpectedGrossWithKmStopsAndBonuses() {
        val trips = listOf(
            trip(day = 1, km = 200, stops = 10, holiday = 40.0),
            trip(day = 6, km = 300, stops = 20), // domingo
            trip(day = 2, km = 50, stops = 0, city = "Não trabalhei")
        )
        val result = computeHome(trips, emptyList(), month, HomePeriod.TOTAL)

        assertEquals(2, result.tripCount)
        assertEquals(2 * 275.0, result.baseEarnings, 0.001)
        assertEquals((200 - 100) * 0.75 + (300 - 100) * 0.75, result.kilometerEarnings, 0.001)
        assertEquals(30 * 0.30, result.stopEarnings, 0.001)
        assertEquals(40.0, result.sundayBonus, 0.001)
        assertEquals(40.0, result.holidayBonus, 0.001)
        assertEquals(550.0 + 225.0 + 9.0 + 40.0 + 40.0, result.gross, 0.001)
    }

    @Test
    fun usesDefaultHolidayBonusForNationalHoliday() {
        val trips = listOf(trip(day = 25))
        val result = computeHome(trips, emptyList(), month, HomePeriod.TOTAL)
        assertEquals(40.0, result.holidayBonus, 0.001)
        assertEquals(listOf(LocalDate.of(2026, 12, 25)), result.holidayDates)
    }

    @Test
    fun subtractsGasolineAndOtherCostsFromNet() {
        val trips = listOf(trip(day = 1, gasoline = 100.0, other = 25.0))
        val result = computeHome(trips, emptyList(), month, HomePeriod.TOTAL)
        assertEquals(125.0, result.expenses, 0.001)
        assertEquals(275.0 - 125.0, result.net, 0.001)
    }

    @Test
    fun filtersByFortnight() {
        val trips = listOf(trip(day = 10), trip(day = 15), trip(day = 16), trip(day = 31))
        val first = computeHome(trips, emptyList(), month, HomePeriod.FIRST_FORTNIGHT)
        val second = computeHome(trips, emptyList(), month, HomePeriod.SECOND_FORTNIGHT)
        assertEquals(2, first.tripCount)
        assertEquals(2, second.tripCount)
    }

    @Test
    fun comparesBillingTotalsAndReportsShortage() {
        val trips = listOf(trip(day = 1, km = 100, stops = 0))
        val billing = listOf(
            BillingRecord(date = LocalDate.of(2026, 12, 1), kilometers = 90.0, stops = 0, total = 250.0)
        )
        val result = computeHome(trips, billing, month, HomePeriod.TOTAL)
        assertEquals(250.0, result.billingGross!!, 0.001)
        assertEquals(25.0, result.shortage!!, 0.001)
        assertEquals(ComparisonState.ComparisonStatus.LESS, result.billingDifference!!.state)
        assertEquals(-10.0, result.kilometerDifference!!.difference, 0.001)
    }

    @Test
    fun sumsMultipleBillingRecordsPerPeriod() {
        val trips = listOf(trip(day = 1), trip(day = 2))
        val billing = listOf(
            BillingRecord(date = LocalDate.of(2026, 12, 1), kilometers = 100.0, stops = 1, total = 275.0),
            BillingRecord(date = LocalDate.of(2026, 12, 2), kilometers = 100.0, stops = 1, total = 280.0)
        )
        val result = computeHome(trips, billing, month, HomePeriod.TOTAL)
        assertEquals(555.0, result.billingGross!!, 0.001)
        assertEquals(2, result.billingTrips)
        assertTrue(result.shortage!! < 0.0)
        assertEquals(ComparisonState.ComparisonStatus.MORE, result.billingDifference!!.state)
    }

    @Test
    fun billingIsNullWhenNoRecordsInPeriod() {
        val result = computeHome(emptyList(), emptyList(), month, HomePeriod.TOTAL)
        assertNull(result.billingGross)
        assertNull(result.shortage)
        assertNull(result.kilometerDifference)
    }

    @Test
    fun chartUsesNetInsteadOfGross() {
        val trips = listOf(trip(day = 1, gasoline = 100.0))
        val result = computeHome(trips, emptyList(), month, HomePeriod.TOTAL)
        val december = result.chart.last()
        assertEquals("Dez", december.label)
        assertEquals(175.0, december.net, 0.001)
        assertEquals(100.0, december.expenses, 0.001)
    }
}
