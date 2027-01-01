package com.controlederotas2.app.domain

import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.remote.PortalTrip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ComparisonCalculatorTest {

    private fun localTrip(
        date: LocalDate,
        kilometers: Int = 180,
        stops: Int = 62,
        city: String = "Curitiba"
    ) = LocalTrip(
        date = date,
        kilometers = kilometers,
        stops = stops,
        gasolineCost = 0.0,
        holidayBonus = 2.70,
        city = city
    )

    private fun portalTrip(
        date: LocalDate,
        handle: Long = 3428390L,
        route: String = "500521435",
        situacao: String = "Ag Cooperado",
        kilometers: Double = 0.0,
        stops: Int = 62,
        total: Double = 294.39
    ) = PortalTrip(
        date = date,
        routeNumber = route,
        portalHandle = handle,
        situacao = situacao,
        kilometers = kilometers,
        stops = stops,
        total = total
    )

    @Test
    fun pairsLocalTripAndPortalTripOnSameDate() {
        val date = LocalDate.of(2026, 12, 29)
        val local = localTrip(date, kilometers = 180, stops = 62)
        val portal = portalTrip(date, total = 294.39)

        val result = compareTripsByDate(listOf(local), listOf(portal), 2026)
        val card = result.single()

        assertEquals(date, card.date)
        assertEquals(356.30, card.localGross, 0.001)
        assertEquals(180, card.localKm)
        assertEquals(62, card.localStops)
        assertEquals(1, card.localTripCount)
        assertEquals(294.39, card.portalGross!!, 0.001)
        assertEquals(-61.91, card.valueDiff!!, 0.001)
        assertEquals(-180.0, card.kmDiff!!, 0.001)
        assertEquals(0, card.stopsDiff)
        assertTrue(canApproveInPortal(portal))
        assertEquals(1, card.portalTrips.size)
    }

    @Test
    fun sumsMultiplePortalTripsOnSameDate() {
        val date = LocalDate.of(2026, 12, 29)
        val first = portalTrip(date, handle = 1L, route = "100", total = 100.00)
        val second = portalTrip(
            date,
            handle = 2L,
            route = "200",
            situacao = "Ag Faturamento",
            total = 50.25
        )

        val card = compareTripsByDate(
            listOf(localTrip(date, kilometers = 100, stops = 20)),
            listOf(first, second),
            2026
        ).single()

        assertEquals(2, card.portalTrips.size)
        assertEquals(150.25, card.portalGross!!, 0.001)
        assertTrue(canApproveInPortal(card.portalTrips[0]))
        assertFalse(canApproveInPortal(card.portalTrips[1]))
    }

    @Test
    fun localWithoutPortalHasNullDiffs() {
        val date = LocalDate.of(2026, 12, 26)
        val card = compareTripsByDate(listOf(localTrip(date)), emptyList(), 2026).single()

        assertEquals(356.30, card.localGross, 0.001)
        assertNull(card.portalGross)
        assertNull(card.valueDiff)
        assertNull(card.kmDiff)
        assertNull(card.stopsDiff)
        assertTrue(card.portalTrips.isEmpty())
    }

    @Test
    fun portalWithoutLocalHasLocalZeroAndNullLocalValues() {
        val date = LocalDate.of(2026, 12, 29)
        val card = compareTripsByDate(emptyList(), listOf(portalTrip(date)), 2026).single()

        assertEquals(0, card.localTripCount)
        assertEquals(0.0, card.localGross, 0.001)
        assertEquals(0, card.localKm)
        assertEquals(0, card.localStops)
        assertNotNull(card.portalGross)
        assertEquals(294.39, card.portalGross!!, 0.001)
        assertNull(card.valueDiff)
        assertNull(card.kmDiff)
        assertNull(card.stopsDiff)
    }

    @Test
    fun nonWorkedTripDoesNotSumLocalValues() {
        val date = LocalDate.of(2026, 12, 29)
        val notWorked = localTrip(date, city = "Não trabalhei")
        val worked = localTrip(date, city = "Curitiba")

        val card = compareTripsByDate(
            listOf(notWorked, worked),
            listOf(portalTrip(date)),
            2026
        ).single()

        assertEquals(1, card.localTripCount)
        assertEquals(356.30, card.localGross, 0.001)

        val onlyNotWorked = compareTripsByDate(listOf(notWorked), emptyList(), 2026)
        assertTrue(onlyNotWorked.isEmpty())
    }

    @Test
    fun filtersByYearAndSortsDescending() {
        val older = LocalDate.of(2025, 12, 29)
        val newer = LocalDate.of(2026, 12, 30)
        val middle = LocalDate.of(2026, 1, 5)

        val result = compareTripsByDate(
            listOf(localTrip(older), localTrip(middle)),
            listOf(portalTrip(newer), portalTrip(older)),
            2026
        )

        assertEquals(listOf(newer, middle), result.map { it.date })
    }

    @Test
    fun approvedStatusCannotBeApprovedAgain() {
        val date = LocalDate.of(2026, 12, 29)
        listOf("Ag Faturamento", "Recibo Pago", "Ag Recibo").forEach { status ->
            val trip = portalTrip(date, situacao = status)
            assertFalse(status, canApproveInPortal(trip))
        }
        assertTrue(canApproveInPortal(portalTrip(date, situacao = "ag cooperado")))
        assertFalse(canApproveInPortal(portalTrip(date, handle = 0L)))
    }

    @Test
    fun preservesCentsInDifferences() {
        val date = LocalDate.of(2026, 12, 29)
        val card = compareTripsByDate(
            listOf(localTrip(date)),
            listOf(portalTrip(date, total = 294.38)),
            2026
        ).single()

        assertEquals(-61.92, card.valueDiff!!, 0.0001)
    }
}
