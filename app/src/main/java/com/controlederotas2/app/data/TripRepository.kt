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

    suspend fun replaceBilling(records: List<BillingRecord>) {
        if (records.isEmpty()) return
        val incoming = records.map { it.toEntity() }
        val existing = dao.getBillingSnapshot()
        val plan = planBillingMerge(existing, incoming)
        if (plan.upserts.isNotEmpty() || plan.deleteIds.isNotEmpty()) {
            dao.applyBillingPlan(plan.upserts, plan.deleteIds)
        }
    }

    /**
     * Envia billing para a nuvem em modo upsert-only: nunca apaga registros
     * ausentes no snapshot recebido, pois a pagina do portal pode listar apenas
     * um periodo padrao. Registros com portalHandle usam upsert atomico com
     * conflito em (user_id, portal_handle), garantido por indice unico. Registros
     * sem handle ainda sao atualizados/inseridos em chamadas separadas; falha no
     * meio nao remove dados, apenas deixa o envio parcial para a proxima sync.
     */
    suspend fun pushBillingToSupabase(
        userId: String,
        records: List<BillingRecord>
    ): Result<Unit> {
        if (userId.isBlank()) return Result.success(Unit)
        if (records.isEmpty()) return Result.success(Unit)
        return runCatching {
            val client = SupabaseConfig.client
            val existing = client.from("billing_records").select {
                filter { eq("user_id", userId) }
            }.decodeList<RemoteBilling>().map { it.toEntity() }
            val plan = planBillingCloudPush(existing, records.map { it.toEntity() })

            if (plan.upsertsWithHandle.isNotEmpty()) {
                client.from("billing_records").upsert(
                    plan.upsertsWithHandle.map { it.toRemoteInsert(userId) }
                ) {
                    onConflict = "user_id,portal_handle"
                }
            }
            if (plan.insertsWithoutHandle.isNotEmpty()) {
                client.from("billing_records").insert(
                    plan.insertsWithoutHandle.map { it.toRemoteInsert(userId) }
                )
            }
            plan.updatesWithoutHandle.forEach { (id, record) ->
                client.from("billing_records").update(record.toRemoteInsert(userId)) {
                    filter { eq("id", id) }
                }
            }
        }
    }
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
        if (remoteBilling.isNotEmpty()) {
            val incoming = remoteBilling.map { remote ->
                BillingEntity(
                    date = remote.date.take(10),
                    kilometers = remote.kilometers,
                    stops = remote.stops,
                    total = remote.total,
                    domFeriado = remote.domFeriado,
                    incentive = remote.incentive,
                    routeNumber = remote.routeNumber,
                    portalHandle = remote.portalHandle,
                    situacao = remote.situacao,
                    quinzena = remote.quinzena,
                    operacao = remote.operacao,
                    tipoViagem = remote.tipoViagem,
                    apuradoEm = remote.apuradoEm
                )
            }
            val existing = dao.getBillingSnapshot()
            val plan = planBillingMerge(existing, incoming)
            if (plan.upserts.isNotEmpty() || plan.deleteIds.isNotEmpty()) {
                dao.applyBillingPlan(plan.upserts, plan.deleteIds)
            }
        }
    }
}

internal fun billingIdentity(portalHandle: Long?, date: String, routeNumber: String?): String =
    portalHandle?.takeIf { it > 0L }?.let { "h:$it" }
        ?: "d:${date.take(10)}:${routeNumber?.trim().orEmpty()}"

internal fun billingIdentity(record: BillingEntity): String =
    billingIdentity(record.portalHandle, record.date, record.routeNumber)

internal data class BillingLocalPlan(
    val upserts: List<BillingEntity>,
    val deleteIds: List<Long>
)

internal data class BillingCloudPlan(
    val upsertsWithHandle: List<BillingEntity>,
    val insertsWithoutHandle: List<BillingEntity>,
    val updatesWithoutHandle: List<Pair<Long, BillingEntity>>
)

private fun hasPortalHandle(record: BillingEntity): Boolean =
    (record.portalHandle ?: 0L) > 0L

private fun legacyMatchKey(record: BillingEntity): String {
    val date = record.date.take(10)
    val route = record.routeNumber?.trim().orEmpty()
    if (route.isNotEmpty()) return "dr:$date:$route"
    // Legado sem handle e sem rota nao tem chave natural: usa impressao dos
    // campos para casar registros equivalentes sem colapsar valores distintos.
    return "fp:$date:${record.total}:${record.stops}:${record.kilometers}:"
}

private fun dedupeKey(record: BillingEntity): String {
    val handle = record.portalHandle?.takeIf { it > 0L }
    if (handle != null) return "h:$handle"
    return legacyMatchKey(record)
}

/**
 * Deduplica o lote recebido sem colapsar handles distintos: usa h:<handle>
 * quando ha handle, data+rota para legado sem handle com rota e impressao dos
 * campos para legado sem handle e sem rota. Mantem o ultimo valor recebido.
 */
internal fun dedupeBillingIncoming(records: List<BillingEntity>): List<BillingEntity> {
    if (records.size <= 1) return records
    val byKey = linkedMapOf<String, BillingEntity>()
    records.forEach { record ->
        byKey[dedupeKey(record)] = record
    }
    return byKey.values.toList()
}

/**
 * Merge local nao destrutivo para registros desconhecidos, mas remove apenas
 * duplicatas redundantes da mesma chave logica que seriam somadas duas vezes
 * na comparacao. Linha legada sem handle e reaproveitada por id quando
 * equivalente (mesma data+rota ou mesma impressao para legado sem rota).
 */
internal fun planBillingMerge(
    existing: List<BillingEntity>,
    incoming: List<BillingEntity>
): BillingLocalPlan {
    if (incoming.isEmpty()) return BillingLocalPlan(emptyList(), emptyList())
    val deduped = dedupeBillingIncoming(incoming)
    val usedExistingIds = mutableSetOf<Long>()
    val upserts = deduped.map { record ->
        val handle = record.portalHandle?.takeIf { it > 0L }
        val legacyKey = legacyMatchKey(record)
        val match = if (handle != null) {
            existing.firstOrNull { it.id !in usedExistingIds && it.portalHandle == handle }
                ?: existing.firstOrNull {
                    it.id !in usedExistingIds &&
                        !hasPortalHandle(it) &&
                        legacyMatchKey(it) == legacyKey
                }
        } else {
            existing.firstOrNull {
                it.id !in usedExistingIds &&
                    !hasPortalHandle(it) &&
                    legacyMatchKey(it) == legacyKey
            }
        }
        if (match != null) {
            usedExistingIds.add(match.id)
            record.copy(id = match.id)
        } else {
            record.copy(id = 0)
        }
    }

    val incomingHandles = deduped.mapNotNull { it.portalHandle?.takeIf { h -> h > 0L } }.toSet()
    val handledLegacyKeys = deduped.filter(::hasPortalHandle).map(::legacyMatchKey).toSet()
    val unhandledLegacyKeys = deduped.filterNot(::hasPortalHandle).map(::legacyMatchKey).toSet()
    val deleteIds = existing.filter { row ->
        row.id > 0 && row.id !in usedExistingIds
    }.filter { row ->
        if (hasPortalHandle(row)) {
            row.portalHandle in incomingHandles
        } else {
            val key = legacyMatchKey(row)
            key in handledLegacyKeys || key in unhandledLegacyKeys
        }
    }.map { it.id }

    return BillingLocalPlan(upserts = upserts, deleteIds = deleteIds)
}

internal fun planBillingUpserts(
    existing: List<BillingEntity>,
    incoming: List<BillingEntity>
): List<BillingEntity> = planBillingMerge(existing, incoming).upserts

/**
 * Planeja envio cloud sem nenhuma remocao. Registros com handle vao para
 * upsert com conflict target; sem handle sao atualizados por id remoto quando
 * equivalentes (data+rota ou impressao para legado sem rota) ou inseridos.
 */
internal fun planBillingCloudPush(
    existing: List<BillingEntity>,
    incoming: List<BillingEntity>
): BillingCloudPlan {
    val deduped = dedupeBillingIncoming(incoming)
    val upsertsWithHandle = deduped.filter(::hasPortalHandle)
    val unhandled = deduped.filterNot(::hasPortalHandle)
    val existingUnhandled = existing.filterNot(::hasPortalHandle)
    val existingHandledLegacyKeys = existing
        .filter(::hasPortalHandle)
        .map(::legacyMatchKey)
        .toSet()
    val usedIds = mutableSetOf<Long>()
    val inserts = mutableListOf<BillingEntity>()
    val updates = mutableListOf<Pair<Long, BillingEntity>>()

    unhandled.forEach { record ->
        val legacyKey = legacyMatchKey(record)
        val match = existingUnhandled.firstOrNull {
            it.id > 0 &&
                it.id !in usedIds &&
                legacyMatchKey(it) == legacyKey
        }
        when {
            match != null -> {
                usedIds.add(match.id)
                updates += match.id to record
            }
            legacyKey in existingHandledLegacyKeys -> Unit
            else -> inserts += record
        }
    }

    return BillingCloudPlan(
        upsertsWithHandle = upsertsWithHandle,
        insertsWithoutHandle = inserts,
        updatesWithoutHandle = updates
    )
}
internal fun RemoteBilling.toEntity() = BillingEntity(
    id = id ?: 0,
    date = date.take(10),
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
private fun BillingEntity.toRemoteInsert(userId: String) = RemoteBillingInsert(
    userId = userId,
    date = date.take(10),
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
internal data class RemoteBilling(
    val id: Long? = null,
    val date: String,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    @SerialName("dom_feriado") val domFeriado: Double? = null,
    val incentive: Double? = null,
    @SerialName("route_number") val routeNumber: String? = null,
    @SerialName("portal_handle") val portalHandle: Long? = null,
    val situacao: String? = null,
    val quinzena: String? = null,
    val operacao: String? = null,
    @SerialName("tipo_viagem") val tipoViagem: String? = null,
    @SerialName("apurado_em") val apuradoEm: String? = null
)

@Serializable
private data class RemoteBillingInsert(
    @SerialName("user_id") val userId: String,
    val date: String,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    @SerialName("dom_feriado") val domFeriado: Double? = null,
    val incentive: Double? = null,
    @SerialName("route_number") val routeNumber: String? = null,
    @SerialName("portal_handle") val portalHandle: Long? = null,
    val situacao: String? = null,
    val quinzena: String? = null,
    val operacao: String? = null,
    @SerialName("tipo_viagem") val tipoViagem: String? = null,
    @SerialName("apurado_em") val apuradoEm: String? = null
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

private fun BillingRecord.toEntity() = BillingEntity(
    date = date.toString(),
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

private fun BillingEntity.toModel() = BillingRecord(
    date = LocalDate.parse(date),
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
