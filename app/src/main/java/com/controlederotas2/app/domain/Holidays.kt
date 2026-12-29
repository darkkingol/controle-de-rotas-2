package com.controlederotas2.app.domain

import java.time.LocalDate

internal fun holidayDates(year: Int): Set<LocalDate> {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = (h + l - 7 * m + 114) % 31 + 1
    val easter = LocalDate.of(year, month, day)
    return setOf(
        LocalDate.of(year, 1, 1),
        LocalDate.of(year, 4, 21),
        LocalDate.of(year, 5, 1),
        LocalDate.of(year, 9, 7),
        LocalDate.of(year, 10, 12),
        LocalDate.of(year, 11, 2),
        LocalDate.of(year, 11, 15),
        LocalDate.of(year, 11, 20),
        LocalDate.of(year, 12, 25),
        easter.minusDays(2),
        easter.plusDays(60)
    )
}
