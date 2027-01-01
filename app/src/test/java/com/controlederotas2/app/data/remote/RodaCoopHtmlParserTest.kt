package com.controlederotas2.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RodaCoopHtmlParserTest {

    private fun fixture(): String =
        javaClass.classLoader!!.getResourceAsStream("rodacoop_faturamento_fixture.html")
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
            ?: error("Fixture não encontrada")

    @Test
    fun parsesPendingAndApprovedRows() {
        val trips = RodaCoopHtmlParser.parseTrips(fixture())
        assertTrue(trips.size >= 2)

        val first = trips[0]
        assertEquals("Ag Cooperado", first.situacao)
        assertEquals(3428390L, first.portalHandle)
        assertEquals("500521435", first.routeNumber)
        assertEquals(LocalDate.of(2026, 12, 29), first.date)
        assertEquals(62, first.stops)
        assertEquals(294.39, first.total, 0.001)
        assertEquals(0.0, first.kilometers, 0.001)
        assertEquals("2ª Quinzena", first.quinzena)
        assertEquals("DISTRIBUICAO", first.operacao)
        assertEquals("Distribuição", first.tipoViagem)
        assertEquals("30/12/2026", first.apuradoEm)
        assertNull(first.domFeriado)
        assertNull(first.incentive)
    }

    @Test
    fun parsesApprovedRowKeepsHandleFromHiddenButton() {
        val trips = RodaCoopHtmlParser.parseTrips(fixture())
        val approved = trips.firstOrNull { it.situacao == "Ag Faturamento" }
        assertNotNull(approved)
        assertEquals(3428391L, approved!!.portalHandle)
        assertEquals("499883322", approved.routeNumber)
        assertEquals(LocalDate.of(2026, 12, 28), approved.date)
        assertEquals(84.0, approved.kilometers, 0.001)
        assertEquals(34, approved.stops)
        assertEquals(309.79, approved.total, 0.001)
    }

    @Test
    fun parsesBrazilianNumbersAndNullOptionalValues() {
        val trips = RodaCoopHtmlParser.parseTrips(fixture())
        val thousands = trips.firstOrNull { it.portalHandle == 3428392L }
        assertNotNull(thousands)
        assertEquals(1234.56, thousands!!.total, 0.001)
        assertNull(thousands.quinzena)
        assertNull(thousands.operacao)
        assertNull(thousands.tipoViagem)
        assertNull(thousands.apuradoEm)
        assertNull(thousands.domFeriado)
        assertNull(thousands.incentive)
    }

    @Test
    fun parseHiddenInputsExtractsViewStateAndEventValidation() {
        val hidden = RodaCoopHtmlParser.parseHiddenInputs(fixture())
        assertEquals(
            "/wEPDwUKMTIzNDU2Nzg5MA9kFgICAw9kFgICBQ8WAh4EVGV4dAUFdGVzdGU=",
            hidden["__VIEWSTATE"]
        )
        assertEquals("/wEdAA+/abcDEF1234567890==", hidden["__EVENTVALIDATION"])
        assertEquals("", hidden["__EVENTTARGET"])
        assertEquals("ABCD1234", hidden["__VIEWSTATEGENERATOR"])
        assertEquals("xyz987", hidden["__PREVIOUSPAGE"])
    }

    @Test
    fun ignoresMalformedRowWithoutHandle() {
        val trips = RodaCoopHtmlParser.parseTrips(fixture())
        assertEquals(3, trips.size)
        assertTrue(trips.none { it.routeNumber == "500521438" })
    }

    @Test
    fun parsesBrazilianNumbersIncludingThousandsWithoutDecimal() {
        assertEquals(1234.0, RodaCoopHtmlParser.parseNumber("1.234")!!, 0.001)
        assertEquals(1234.56, RodaCoopHtmlParser.parseNumber("1.234,56")!!, 0.001)
        assertEquals(294.39, RodaCoopHtmlParser.parseNumber("294,39")!!, 0.001)
        assertEquals(62.0, RodaCoopHtmlParser.parseNumber("62")!!, 0.001)
        assertNull(RodaCoopHtmlParser.parseNumber("abc"))
        assertNull(RodaCoopHtmlParser.parseNumber("1.23"))
        assertNull(RodaCoopHtmlParser.parseNumber(""))
    }

    @Test
    fun ignoresRowWithInvalidRequiredCell() {
        val broken = fixture().replace(">294,39<", "><")
            .replace(">0,00<", ">abc<", ignoreCase = false)
        // A primeira ocorrência (km da linha 1) vira inválida junto com o total.
        val trips = RodaCoopHtmlParser.parseTrips(broken)
        assertEquals(2, trips.size)
        assertTrue(trips.none { it.portalHandle == 3428390L })
    }
}
