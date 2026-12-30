package com.controlederotas2.app.data

import com.controlederotas2.app.data.local.DraftEntity
import com.controlederotas2.app.data.local.TripDao
import com.controlederotas2.app.data.local.TripEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TripRepository(private val dao: TripDao) {

    val trips: Flow<List<LocalTrip>> =
        dao.observeTrips().map { entities -> entities.map { it.toModel() } }

    val draft: Flow<TripDraft?> =
        dao.observeDraft().map { it?.toModel() }

    suspend fun addTrip(trip: LocalTrip): Long = dao.insertTrip(trip.toEntity())

    suspend fun updateTrip(trip: LocalTrip): Int = dao.updateTrip(trip.toEntity())

    suspend fun deleteTrip(trip: LocalTrip): Int = dao.deleteTrip(trip.id)

    suspend fun saveDraft(draft: TripDraft) = dao.saveDraft(draft.toEntity())

    suspend fun clearDraft() = dao.clearDraft()
}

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
