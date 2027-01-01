package com.controlederotas2.app.domain

import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.remote.PortalTrip
import java.time.LocalDate

data class TripComparison(
    val date: LocalDate,
    val localGross: Double,
    val localKm: Int,
    val localStops: Int,
    val localTripCount: Int,
    val portalTrips: List<PortalTrip>
) {
    val hasLocal: Boolean get() = localTripCount > 0
    val hasPortal: Boolean get() = portalTrips.isNotEmpty()
    val portalGross: Double? get() = if (hasPortal) portalTrips.sumOf { it.total } else null
    val portalKm: Double? get() = if (hasPortal) portalTrips.sumOf { it.kilometers } else null
    val portalStops: Int? get() = if (hasPortal) portalTrips.sumOf { it.stops } else null
    val valueDiff: Double? get() = if (hasLocal && hasPortal) portalGross!! - localGross else null
    val kmDiff: Double? get() = if (hasLocal && hasPortal) portalKm!! - localKm.toDouble() else null
    val stopsDiff: Int? get() = if (hasLocal && hasPortal) portalStops!! - localStops else null
}

fun compareTripsByDate(
    trips: List<LocalTrip>,
    portalTrips: List<PortalTrip>,
    year: Int
): List<TripComparison> {
    val localByDate = trips
        .asSequence()
        .filter { it.date.year == year && it.isWorkDay() }
        .groupBy { it.date }

    val portalByDate = portalTrips
        .asSequence()
        .filter { it.date.year == year }
        .groupBy { it.date }

    val dates = (localByDate.keys + portalByDate.keys).toSortedSet(compareByDescending { it })

    return dates.map { date ->
        val localTrips = localByDate[date].orEmpty()
        val portalOnDate = portalByDate[date].orEmpty()
        TripComparison(
            date = date,
            localGross = localTrips.sumOf { monthTripGross(it) },
            localKm = localTrips.sumOf { it.kilometers },
            localStops = localTrips.sumOf { it.stops },
            localTripCount = localTrips.size,
            portalTrips = portalOnDate.sortedWith(compareBy({ it.routeNumber }, { it.portalHandle }))
        )
    }
}

fun canApproveInPortal(trip: PortalTrip): Boolean =
    trip.situacao.equals("Ag Cooperado", ignoreCase = true) && trip.portalHandle > 0
