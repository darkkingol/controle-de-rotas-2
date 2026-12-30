package com.controlederotas2.app.domain

import com.controlederotas2.app.data.LocalTrip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TripFormTest {
    private val today = LocalDate.of(2026, 12, 30)

    private fun input(
        date: LocalDate? = today,
        city: String = "Cidade",
        kilometers: String = "180",
        stops: String = "14",
        gasoline: String = "95,00",
        other: String = "10,00",
        holiday: String = ""
    ) = TripFormInput(date, city, kilometers, stops, gasoline, other, holiday)

    @Test
    fun acceptsTripWithoutAnyPhoto() {
        val result = validateTripForm(input(), null, null, null, today = today)

        assertTrue(result is TripFormResult.Valid)
        val trip = (result as TripFormResult.Valid).trip
        assertEquals(180, trip.kilometers)
        assertEquals(14, trip.stops)
        assertEquals(95.0, trip.gasolineCost, 0.001)
        assertEquals(10.0, trip.otherCost, 0.001)
        assertEquals(0.0, trip.holidayBonus!!, 0.001)
        assertNull(trip.printOne)
        assertNull(trip.printTwo)
        assertNull(trip.printThree)
    }

    @Test
    fun acceptsTripWithPhotosAndTrimsCity() {
        val result = validateTripForm(
            input(city = "  Cidade  "),
            "file:///one.jpg",
            "file:///two.jpg",
            "file:///three.jpg",
            today = today
        )

        val trip = (result as TripFormResult.Valid).trip
        assertEquals("Cidade", trip.city)
        assertEquals("file:///one.jpg", trip.printOne)
        assertEquals("file:///two.jpg", trip.printTwo)
        assertEquals("file:///three.jpg", trip.printThree)
    }

    @Test
    fun blankMoneyFieldsBecomeZero() {
        val result = validateTripForm(
            input(gasoline = "", other = "", holiday = ""),
            null,
            null,
            null,
            today = today
        )

        val trip = (result as TripFormResult.Valid).trip
        assertEquals(0.0, trip.gasolineCost, 0.001)
        assertEquals(0.0, trip.otherCost, 0.001)
        assertEquals(0.0, trip.holidayBonus!!, 0.001)
    }

    @Test
    fun rejectsFutureDate() {
        val result = validateTripForm(input(date = today.plusDays(1)), null, null, null, today = today)
        assertEquals(TripFormResult.Invalid("A data não pode ser posterior ao dia atual."), result)
    }

    @Test
    fun rejectsMissingDate() {
        val result = validateTripForm(input(date = null), null, null, null, today = today)
        assertEquals(TripFormResult.Invalid("Selecione uma data válida."), result)
    }

    @Test
    fun rejectsBlankCity() {
        val result = validateTripForm(input(city = "  "), null, null, null, today = today)
        assertEquals(TripFormResult.Invalid("Informe a cidade / local da rota."), result)
    }

    @Test
    fun rejectsReservedNotWorkedCity() {
        val result = validateTripForm(input(city = NOT_WORKED_CITY), null, null, null, today = today)
        assertEquals(
            TripFormResult.Invalid("Use o botão Não trabalhei para registrar um dia sem viagem."),
            result
        )
    }

    @Test
    fun rejectsMissingKilometersAndStops() {
        assertEquals(
            TripFormResult.Invalid("Informe os quilômetros."),
            validateTripForm(input(kilometers = ""), null, null, null, today = today)
        )
        assertEquals(
            TripFormResult.Invalid("Informe o total de paradas."),
            validateTripForm(input(stops = ""), null, null, null, today = today)
        )
    }

    @Test
    fun rejectsNonNumericMoney() {
        val result = validateTripForm(input(gasoline = "abc"), null, null, null, today = today)
        assertEquals(
            TripFormResult.Invalid("Digite valores válidos para as despesas e adicionais."),
            result
        )
    }

    @Test
    fun rejectsNegativeMoney() {
        val result = validateTripForm(input(holiday = "-40"), null, null, null, today = today)
        assertEquals(TripFormResult.Invalid("Os valores não podem ser negativos."), result)
    }

    @Test
    fun editingPreservesIdentity() {
        val editing = LocalTrip(
            date = today,
            kilometers = 100,
            stops = 1,
            gasolineCost = 0.0,
            city = "Antiga",
            id = 42,
            remoteId = 900
        )
        val result = validateTripForm(input(city = "Nova"), null, null, null, editing, today)
        val trip = (result as TripFormResult.Valid).trip
        assertEquals(42L, trip.id)
        assertEquals(900L, trip.remoteId)
        assertEquals("Nova", trip.city)
    }

    @Test
    fun notWorkedDayAcceptsValidDate() {
        val result = validateNotWorkedDay(today, today)
        val trip = (result as TripFormResult.Valid).trip
        assertEquals(NOT_WORKED_CITY, trip.city)
        assertEquals(0, trip.kilometers)
        assertEquals(0.0, trip.holidayBonus!!, 0.001)
    }

    @Test
    fun notWorkedDayRejectsFutureDate() {
        val result = validateNotWorkedDay(today.plusDays(1), today)
        assertEquals(TripFormResult.Invalid("A data não pode ser posterior ao dia atual."), result)
    }

    @Test
    fun expectedTripPayIncludesKmStopsSundayAndHoliday() {
        val sunday = LocalTrip(
            date = LocalDate.of(2026, 12, 6),
            kilometers = 200,
            stops = 10,
            gasolineCost = 100.0,
            city = "Cidade",
            holidayBonus = 40.0
        )
        val expected = 275.0 + 100 * 0.75 + 10 * 0.30 + 40.0 + 40.0
        assertEquals(expected, expectedTripPay(sunday), 0.001)
        assertEquals(
            0.0,
            expectedTripPay(sunday.copy(city = NOT_WORKED_CITY)),
            0.001
        )
    }

    @Test
    fun formatsAndParsesBrazilianDateAndMoney() {
        assertEquals("30/12/2026", formatTripDate(today))
        assertEquals(today, parseTripDate("30/12/2026"))
        assertNull(parseTripDate("2026-12-30"))
        assertEquals("40,00", formatMoneyInput(40.0))
        assertEquals("", formatMoneyInput(0.0))
    }
}
