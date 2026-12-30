package com.controlederotas2.app.domain

import com.controlederotas2.app.data.LocalTrip
import java.time.format.DateTimeFormatter
import java.util.Locale

private val exportDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val exportMonthNames = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
)

fun escapeHtml(value: String): String =
    value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

private fun excelNumber(value: Double): String =
    "%.2f".format(Locale.US, value)

private fun htmlCell(tag: String, value: String): String =
    "<$tag>${escapeHtml(value)}</$tag>"

private fun htmlRow(cells: List<String>, header: Boolean = false): String {
    val tag = if (header) "th" else "td"
    return "<tr>${cells.joinToString("") { htmlCell(tag, it) }}</tr>"
}

fun monthTripGross(trip: LocalTrip): Double {
    if (!trip.isWorkDay()) return 0.0
    val kmValue = (trip.kilometers - FREE_KM).coerceAtLeast(0) * KM_PAY
    val stopValue = trip.stops * STOP_PAY
    val sundayValue = if (trip.date.dayOfWeek == java.time.DayOfWeek.SUNDAY) SUNDAY_BONUS else 0.0
    return FIXED_TRIP_PAY + kmValue + stopValue + sundayValue + trip.holidayBonusAmount()
}

fun monthDisplayName(monthNumber: Int): String =
    exportMonthNames.getOrElse(monthNumber - 1) { monthNumber.toString() }

fun buildMonthExcel(
    summary: HistoryMonthSummary,
    trips: List<LocalTrip>
): ByteArray {
    val monthTrips = trips
        .filter { java.time.YearMonth.from(it.date) == summary.month }
        .sortedByDescending { it.date }
    val content = buildString {
        appendLine("<html><head><meta charset=\"UTF-8\"></head><body><table>")
        appendLine(
            htmlRow(
                listOf(
                    "Histórico ${monthDisplayName(summary.month.monthValue)} ${summary.month.year}"
                ),
                header = true
            )
        )
        appendLine(
            htmlRow(
                listOf(
                    "Data", "Cidade", "KM", "Paradas", "Bruto",
                    "Gasolina", "Outros custos", "Líquido"
                ),
                header = true
            )
        )
        monthTrips.forEach { trip ->
            val worked = trip.isWorkDay()
            val gross = monthTripGross(trip)
            val expenses = if (worked) trip.gasolineCost + trip.otherCost else 0.0
            appendLine(
                htmlRow(
                    listOf(
                        trip.date.format(exportDateFormatter),
                        if (worked) trip.city else "Não trabalhei",
                        if (worked) trip.kilometers.toString() else "0",
                        if (worked) trip.stops.toString() else "0",
                        excelNumber(gross),
                        excelNumber(if (worked) trip.gasolineCost else 0.0),
                        excelNumber(if (worked) trip.otherCost else 0.0),
                        excelNumber(gross - expenses)
                    )
                )
            )
        }
        appendLine(
            htmlRow(
                listOf(
                    "Total do mês",
                    "${summary.tripCount} viagens",
                    summary.totalKilometers.toString(),
                    summary.totalStops.toString(),
                    excelNumber(summary.gross),
                    excelNumber(summary.gasolineCost),
                    excelNumber(summary.otherCost),
                    excelNumber(summary.net)
                ),
                header = true
            )
        )
        summary.billingGross?.let { billingGross ->
            appendLine(
                htmlRow(
                    listOf(
                        "RodaCoop",
                        "",
                        "",
                        "",
                        excelNumber(billingGross),
                        "",
                        "",
                        summary.billingDifference?.let { formatSignedCurrency(it.difference) }.orEmpty()
                    )
                )
            )
        }
        appendLine("</table></body></html>")
    }
    return content.toByteArray(Charsets.UTF_8)
}

fun buildYearExcel(history: YearHistory): ByteArray {
    val content = buildString {
        appendLine("<html><head><meta charset=\"UTF-8\"></head><body><table>")
        appendLine(htmlRow(listOf("Histórico anual ${history.year}"), header = true))
        appendLine(
            htmlRow(
                listOf(
                    "Mês", "Viagens", "KM", "Paradas", "Bruto", "Despesas",
                    "Líquido", "RodaCoop", "Diferença"
                ),
                header = true
            )
        )
        history.months.forEach { month ->
            appendLine(
                htmlRow(
                    listOf(
                        "${monthDisplayName(month.month.monthValue)}/${month.month.year}",
                        month.tripCount.toString(),
                        month.totalKilometers.toString(),
                        month.totalStops.toString(),
                        excelNumber(month.gross),
                        excelNumber(month.expenses),
                        excelNumber(month.net),
                        month.billingGross?.let(::excelNumber).orEmpty(),
                        month.billingDifference?.let { formatSignedCurrency(it.difference) }.orEmpty()
                    )
                )
            )
        }
        appendLine(
            htmlRow(
                listOf(
                    "Total do ano",
                    history.tripCount.toString(),
                    history.totalKilometers.toString(),
                    history.totalStops.toString(),
                    excelNumber(history.gross),
                    excelNumber(history.expenses),
                    excelNumber(history.net),
                    history.billingGross?.let(::excelNumber).orEmpty(),
                    history.billingDifference?.let { formatSignedCurrency(it.difference) }.orEmpty()
                ),
                header = true
            )
        )
        appendLine("</table></body></html>")
    }
    return content.toByteArray(Charsets.UTF_8)
}
