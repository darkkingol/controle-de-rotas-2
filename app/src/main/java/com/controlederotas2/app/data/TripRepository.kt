package com.controlederotas2.app.data

import com.controlederotas2.app.SupabaseConfig
import com.controlederotas2.app.data.local.BillingEntity
import com.controlederotas2.app.data.local.DraftEntity
import com.controlederotas2.app.data.local.TripDao
import com.controlederotas2.app.data.local.TripEntity
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

class TripRepository(private val dao: TripDao) {

    val trips: Flow<List<LocalTrip>> =
        dao.observeTrips().map { entities -> entities.map { it.toModel() } }

    val draft: Flow<TripDraft?> =
        dao.observeDraft().map { it?.toModel() }

    val billing: Flow<List<BillingRecord>> =
        dao.observeBilling().map { entities -> entities.map { it.toModel() } }

    suspend fun addTrip(trip: LocalTrip): Long = dao.insertTrip(trip.toEntity())

    suspend fun updateTrip(trip: LocalTrip): Int = dao.updateTrip(trip.toEntity())

    suspend fun deleteTrip(trip: LocalTrip): Int = dao.deleteTrip(trip.id)

    suspend fun saveDraft(draft: TripDraft) = dao.saveDraft(draft.toEntity())

    suspend fun clearDraft() = dao.clearDraft()

    suspend fun pullFromSupabase(userId: String) {
        val client = SupabaseConfig.client
        val remoteTrips = client.from("trips").select {
            filter { eq("user_id", userId) }
        }.decodeList<RemoteTrip>()
        remoteTrips.forEach { remote ->
            val existing = dao.findTripByRemoteId(remote.id)
            dao.upsertTrip(
                TripEntity(
                    id = existing?.id ?: 0,
                    remoteId = remote.id,
                    date = remote.tripDate.take(10),
                    city = remote.city,
                    kilometers = remote.kilometers,
                    stops = remote.stops,
                    gasolineCost = remote.fuelCost,
                    otherCost = remote.expense,
                    holidayBonus = remote.holidayBonus,
                    printOne = remote.printOneUrl.cleanUrl(),
                    printTwo = remote.printTwoUrl.cleanUrl(),
                    printThree = remote.printThreeUrl.cleanUrl()
                )
            )
        }

        val remoteBilling = client.from("billing_records").select {
            filter { eq("user_id", userId) }
        }.decodeList<RemoteBilling>()
        dao.clearBilling()
        if (remoteBilling.isNotEmpty()) {
            dao.insertBilling(
                remoteBilling.map { remote ->
                    BillingEntity(
                        date = remote.date.take(10),
                        kilometers = remote.kilometers,
                        stops = remote.stops,
                        total = remote.total,
                        domFeriado = remote.domFeriado,
                        incentive = remote.incentive,
                        routeNumber = remote.routeNumber
                    )
                }
            )
        }
    }
}

private fun String?.cleanUrl(): String? =
    this?.trim()?.takeIf { it.isNotBlank() }

@Serializable
private data class RemoteTrip(
    val id: Long,
    @SerialName("trip_date") val tripDate: String,
    val city: String,
    val kilometers: Int,
    val stops: Int,
    val expense: Double,
    @SerialName("fuel_cost") val fuelCost: Double,
    @SerialName("holiday_bonus") val holidayBonus: Double? = null,
    @SerialName("print_one_url") val printOneUrl: String? = null,
    @SerialName("print_two_url") val printTwoUrl: String? = null,
    @SerialName("print_three_url") val printThreeUrl: String? = null
)

@Serializable
private data class RemoteBilling(
    val date: String,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    @SerialName("dom_feriado") val domFeriado: Double? = null,
    val incentive: Double? = null,
    @SerialName("route_number") val routeNumber: String? = null
)

private fun LocalTrip.toEntity() = TripEntity(
    id = id,
    remoteId = remoteId,
    date = date.toString(),
    city = city,
    kilometers = kilometers,
    stops = stops,
    gasolineCost = gasolineCost,
    otherCost = otherCost,
    holidayBonus = holidayBonus,
    printOne = printOne,
    printTwo = printTwo,
    printThree = printThree
)

private fun TripEntity.toModel() = LocalTrip(
    date = LocalDate.parse(date),
    kilometers = kilometers,
    stops = stops,
    gasolineCost = gasolineCost,
    otherCost = otherCost,
    holidayBonus = holidayBonus,
    city = city,
    printOne = printOne,
    printTwo = printTwo,
    printThree = printThree,
    id = id,
    remoteId = remoteId
)

private fun TripDraft.toEntity() = DraftEntity(
    date = date,
    city = city,
    kilometers = kilometers,
    stops = stops,
    gasoline = gasoline,
    otherCost = otherCost,
    holidayBonus = holidayBonus,
    printOne = printOne,
    printTwo = printTwo,
    printThree = printThree
)

private fun DraftEntity.toModel() = TripDraft(
    date = date,
    city = city,
    kilometers = kilometers,
    stops = stops,
    gasoline = gasoline,
    otherCost = otherCost,
    holidayBonus = holidayBonus,
    printOne = printOne,
    printTwo = printTwo,
    printThree = printThree
)

private fun BillingEntity.toModel() = BillingRecord(
    date = LocalDate.parse(date),
    kilometers = kilometers,
    stops = stops,
    total = total,
    domFeriado = domFeriado,
    incentive = incentive,
    routeNumber = routeNumber
)
