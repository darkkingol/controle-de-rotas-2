package com.controlederotas2.app.domain

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HistoryExportTest {

    private fun trip(day: Int, city: String = "Cidade", km: Int = 100, stops: Int = 0, gasoline: Double = 0.0, other: Double = 0.0) =
        LocalTrip(
            date = LocalDate.of(2026, 12, day),
            kilometers = km,
            stops = stops,
            city = city,
            gasolineCost = gasoline,
            otherCost = other
        )

    @Test
    fun monthExcelContainsTripsTotalsAndEscapesHtml() {
        val trips = listOf(
            trip(day = 1, city = "A < B & C"),
            trip(day = 2, city = "Não trabalhei")
        )
        val billing = listOf(
            BillingRecord(date = LocalDate.of(2026, 12, 1), kilometers = 100.0, stops = 0, total = 300.0)
        )
        val history = computeYearHistory(trips, billing, 2026)
        val bytes = buildMonthExcel(history.months.single(), trips)
        val html = bytes.toString(Charsets.UTF_8)

        assertTrue(html.contains("Histórico Dezembro 2026"))
        assertTrue(html.contains("A &lt; B &amp; C"))
        assertTrue(html.contains("Não trabalhei"))
        assertTrue(html.contains("Total do mês"))
        assertTrue(html.contains("RodaCoop"))
        assertTrue(html.contains("275.00"))
    }

    @Test
    fun yearExcelListsMonthsAndTotal() {
        val trips = listOf(trip(1), trip(2))
        val history = computeYearHistory(trips, emptyList(), 2026)
        val html = buildYearExcel(history).toString(Charsets.UTF_8)

        assertTrue(html.contains("Histórico anual 2026"))
        assertTrue(html.contains("Dezembro/2026"))
        assertTrue(html.contains("Total do ano"))
        assertTrue(html.contains("550.00"))
        assertFalse(html.contains("Novembro/2026"))
    }

    @Test
    fun escapeHtmlHandlesSpecialCharacters() {
        assertTrue(escapeHtml("a < b > c & d") == "a &lt; b &gt; c &amp; d")
    }
}
