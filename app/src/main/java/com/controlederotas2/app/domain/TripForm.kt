package com.controlederotas2.app.domain

import com.controlederotas2.app.data.LocalTrip
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

const val NOT_WORKED_CITY = "Não trabalhei"

private val tripDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale("pt", "BR"))

fun formatTripDate(date: LocalDate): String = date.format(tripDateFormatter)

fun parseTripDate(text: String): LocalDate? =
    runCatching { LocalDate.parse(text.trim(), tripDateFormatter) }.getOrNull()

fun formatMoneyInput(value: Double): String {
    if (value == 0.0) return ""
    return "%.2f".format(Locale("pt", "BR"), value)
}

data class TripFormInput(
    val date: LocalDate?,
    val city: String,
    val kilometers: String,
    val stops: String,
    val gasolineCost: String,
    val otherCost: String,
    val holidayBonus: String
)

sealed interface TripFormResult {
    data class Valid(val trip: LocalTrip) : TripFormResult
    data class Invalid(val message: String) : TripFormResult
}

private fun parseMoney(raw: String): Double? {
    val text = raw.trim().replace(',', '.')
    if (text.isEmpty()) return 0.0
    return text.toDoubleOrNull()?.takeIf { it.isFinite() }
}

fun validateTripForm(
    input: TripFormInput,
    printOne: String?,
    printTwo: String?,
    printThree: String?,
    editing: LocalTrip? = null,
    today: LocalDate = LocalDate.now()
): TripFormResult {
    val date = input.date
        ?: return TripFormResult.Invalid("Selecione uma data válida.")
    if (date.isAfter(today)) {
        return TripFormResult.Invalid("A data não pode ser posterior ao dia atual.")
    }

    val city = input.city.trim()
    if (city.isEmpty()) {
        return TripFormResult.Invalid("Informe a cidade / local da rota.")
    }
    if (city.equals(NOT_WORKED_CITY, ignoreCase = true)) {
        return TripFormResult.Invalid("Use o botão Não trabalhei para registrar um dia sem viagem.")
    }

    val kilometers = input.kilometers.trim().toIntOrNull()
        ?: return TripFormResult.Invalid("Informe os quilômetros.")
    if (kilometers < 0) {
        return TripFormResult.Invalid("Os quilômetros não podem ser negativos.")
    }

    val stops = input.stops.trim().toIntOrNull()
        ?: return TripFormResult.Invalid("Informe o total de paradas.")
    if (stops < 0) {
        return TripFormResult.Invalid("As paradas não podem ser negativas.")
    }

    val gasoline = parseMoney(input.gasolineCost)
    val other = parseMoney(input.otherCost)
    val holiday = parseMoney(input.holidayBonus)
    if (gasoline == null || other == null || holiday == null) {
        return TripFormResult.Invalid("Digite valores válidos para as despesas e adicionais.")
    }
    if (gasoline < 0.0 || other < 0.0 || holiday < 0.0) {
        return TripFormResult.Invalid("Os valores não podem ser negativos.")
    }

    return TripFormResult.Valid(
        LocalTrip(
            date = date,
            kilometers = kilometers,
            stops = stops,
            gasolineCost = gasoline,
            otherCost = other,
            holidayBonus = holiday,
            city = city,
            printOne = printOne,
            printTwo = printTwo,
            printThree = printThree,
            id = editing?.id ?: 0,
            remoteId = editing?.remoteId
        )
    )
}

fun validateNotWorkedDay(
    date: LocalDate?,
    today: LocalDate = LocalDate.now()
): TripFormResult {
    if (date == null) {
        return TripFormResult.Invalid("Selecione uma data válida.")
    }
    if (date.isAfter(today)) {
        return TripFormResult.Invalid("A data não pode ser posterior ao dia atual.")
    }
    return TripFormResult.Valid(
        LocalTrip(
            date = date,
            kilometers = 0,
            stops = 0,
            gasolineCost = 0.0,
            otherCost = 0.0,
            holidayBonus = 0.0,
            city = NOT_WORKED_CITY
        )
    )
}

fun expectedTripPay(trip: LocalTrip): Double {
    if (!trip.isWorkDay()) return 0.0
    val kilometerPay = (trip.kilometers - FREE_KM).coerceAtLeast(0) * KM_PAY
    val stopPay = trip.stops * STOP_PAY
    val sundayPay = if (trip.date.dayOfWeek == java.time.DayOfWeek.SUNDAY) SUNDAY_BONUS else 0.0
    return FIXED_TRIP_PAY + kilometerPay + stopPay + sundayPay + trip.holidayBonusAmount()
}
