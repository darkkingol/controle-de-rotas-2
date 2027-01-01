package com.controlederotas2.app.data.remote

import com.controlederotas2.app.data.BillingRecord
import java.time.LocalDate

data class PortalTrip(
    val date: LocalDate,
    val routeNumber: String,
    val portalHandle: Long,
    val situacao: String,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    val domFeriado: Double? = null,
    val incentive: Double? = null,
    val quinzena: String? = null,
    val operacao: String? = null,
    val tipoViagem: String? = null,
    val apuradoEm: String? = null
)

fun PortalTrip.toBillingRecord(): BillingRecord = BillingRecord(
    date = date,
    kilometers = kilometers,
    stops = stops,
    total = total,
    domFeriado = domFeriado,
    incentive = incentive,
    routeNumber = routeNumber,
    portalHandle = portalHandle,
    situacao = situacao,
    quinzena = quinzena,
    operacao = operacao,
    tipoViagem = tipoViagem,
    apuradoEm = apuradoEm
)
