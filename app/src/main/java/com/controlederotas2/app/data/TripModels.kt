package com.controlederotas2.app.data

import java.time.LocalDate

data class LocalTrip(
    val date: LocalDate,
    val kilometers: Int,
    val stops: Int,
    val gasolineCost: Double,
    val otherCost: Double = 0.0,
    val holidayBonus: Double? = null,
    val city: String = "",
    val printOne: String? = null,
    val printTwo: String? = null,
    val printThree: String? = null,
    val id: Long = 0,
    val remoteId: Long? = null
)

data class TripDraft(
    val date: String,
    val city: String,
    val kilometers: String,
    val stops: String,
    val gasoline: String,
    val otherCost: String,
    val holidayBonus: String,
    val printOne: String?,
    val printTwo: String?,
    val printThree: String?
)

data class BillingRecord(
    val date: LocalDate,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    val domFeriado: Double? = null,
    val incentive: Double? = null,
    val routeNumber: String? = null,
    val portalHandle: Long? = null,
    val situacao: String? = null,
    val quinzena: String? = null,
    val operacao: String? = null,
    val tipoViagem: String? = null,
    val apuradoEm: String? = null
)
