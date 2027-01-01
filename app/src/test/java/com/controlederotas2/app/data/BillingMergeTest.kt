package com.controlederotas2.app.data

import com.controlederotas2.app.data.local.BillingEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingMergeTest {

    private fun entity(
        id: Long = 0,
        date: String = "2026-12-29",
        handle: Long? = 3428390L,
        route: String? = "500521435",
        total: Double = 294.39,
        situacao: String? = "Ag Cooperado"
    ) = BillingEntity(
        id = id,
        date = date,
        kilometers = 0.0,
        stops = 62,
        total = total,
        domFeriado = null,
        incentive = null,
        routeNumber = route,
        portalHandle = handle,
        situacao = situacao
    )

    @Test
    fun emptyIncomingNeverPlansUpsertsOrWipe() {
        val existing = listOf(entity(id = 1), entity(id = 2, handle = 2L, route = "2"))
        assertTrue(planBillingUpserts(existing, emptyList()).isEmpty())
    }

    @Test
    fun matchingHandleUpdatesExistingRowInsteadOfDuplicating() {
        val existing = listOf(entity(id = 7, total = 100.0, situacao = "Ag Cooperado"))
        val incoming = listOf(entity(id = 0, total = 150.0, situacao = "Ag Faturamento"))

        val planned = planBillingUpserts(existing, incoming)

        assertEquals(1, planned.size)
        assertEquals(7L, planned.single().id)
        assertEquals(150.0, planned.single().total, 0.001)
        assertEquals("Ag Faturamento", planned.single().situacao)
    }

    @Test
    fun unmatchedExistingRowsArePreserved() {
        val existing = listOf(
            entity(id = 1, handle = 1L, route = "1"),
            entity(id = 2, handle = 2L, route = "2")
        )
        val incoming = listOf(entity(id = 0, handle = 3L, route = "3"))

        val planned = planBillingUpserts(existing, incoming)

        assertEquals(1, planned.size)
        assertEquals(0L, planned.single().id)
        assertEquals(3L, planned.single().portalHandle)
    }

    @Test
    fun recordsWithoutHandleMatchByDateAndRoute() {
        val existing = listOf(entity(id = 5, date = "2026-12-29", handle = null, route = "ABC"))
        val incoming = listOf(entity(id = 0, date = "2026-12-29", handle = null, route = "ABC"))

        val planned = planBillingUpserts(existing, incoming)

        assertEquals(5L, planned.single().id)
    }

    @Test
    fun legacyRowWithoutHandleMatchedByDateAndRoute() {
        val existing = listOf(
            entity(id = 9, date = "2026-12-29", handle = null, route = "500521435")
        )
        val incoming = listOf(
            entity(id = 0, date = "2026-12-29", handle = 3428390L, route = "500521435")
        )

        val plan = planBillingMerge(existing, incoming)

        assertEquals(1, plan.upserts.size)
        assertEquals(9L, plan.upserts.single().id)
        assertEquals(3428390L, plan.upserts.single().portalHandle)
        assertTrue(plan.deleteIds.isEmpty())
    }

    @Test
    fun duplicateLegacyAndHandledRowsOnSameDateRouteAreDeduplicated() {
        val existing = listOf(
            entity(id = 1, date = "2026-12-29", handle = null, route = "500521435", total = 100.0),
            entity(id = 2, date = "2026-12-29", handle = 3428390L, route = "500521435", total = 100.0)
        )
        val incoming = listOf(
            entity(id = 0, date = "2026-12-29", handle = 3428390L, route = "500521435", total = 294.39)
        )

        val plan = planBillingMerge(existing, incoming)

        assertEquals(1, plan.upserts.size)
        assertEquals(2L, plan.upserts.single().id)
        assertEquals(294.39, plan.upserts.single().total, 0.001)
        assertEquals(listOf(1L), plan.deleteIds)
    }

    @Test
    fun incomingDuplicatesWithinBatchAreDeduplicated() {
        val incoming = listOf(
            entity(id = 0, date = "2026-12-29", handle = 3428390L, route = "500521435", total = 100.0),
            entity(id = 0, date = "2026-12-29", handle = 3428390L, route = "500521435", total = 150.0)
        )

        val plan = planBillingMerge(emptyList(), incoming)

        assertEquals(1, plan.upserts.size)
        assertEquals(0L, plan.upserts.single().id)
        assertEquals(150.0, plan.upserts.single().total, 0.001)
        assertTrue(plan.deleteIds.isEmpty())
    }

    @Test
    fun partialCloudSnapshotNeverPlansDeletionOfOlderRows() {
        val existing = listOf(
            entity(
                id = 1,
                date = "2026-12-01",
                handle = 111L,
                route = "R1",
                total = 200.0,
                situacao = "Ag Faturamento"
            ),
            entity(
                id = 2,
                date = "2026-12-29",
                handle = 222L,
                route = "R2",
                total = 250.0,
                situacao = "Ag Cooperado"
            )
        )
        val incoming = listOf(
            entity(
                id = 0,
                date = "2026-12-29",
                handle = 222L,
                route = "R2",
                total = 280.0,
                situacao = "Ag Faturamento"
            )
        )

        val plan = planBillingCloudPush(existing, incoming)

        assertEquals(1, plan.upsertsWithHandle.size)
        assertEquals(222L, plan.upsertsWithHandle.single().portalHandle)
        assertEquals(280.0, plan.upsertsWithHandle.single().total, 0.001)
        assertTrue(plan.upsertsWithHandle.none { it.portalHandle == 111L })
        assertTrue(plan.insertsWithoutHandle.isEmpty())
        assertTrue(plan.updatesWithoutHandle.isEmpty())
    }

    @Test
    fun remoteBillingMappingPreservesRemoteId() {
        val remote = RemoteBilling(
            id = 42L,
            date = "2026-12-29",
            kilometers = 0.0,
            stops = 10,
            total = 100.0
        )

        assertEquals(42L, remote.toEntity().id)
    }

    @Test
    fun cloudPushWithoutHandleUpdatesExistingRemoteRowInsteadOfInsert() {
        val existing = listOf(
            entity(
                id = 42,
                date = "2026-12-29",
                handle = null,
                route = "ABC",
                total = 100.0
            )
        )
        val incoming = listOf(
            entity(
                id = 0,
                date = "2026-12-29",
                handle = null,
                route = "ABC",
                total = 150.0
            )
        )

        val plan = planBillingCloudPush(existing, incoming)

        assertTrue(plan.insertsWithoutHandle.isEmpty())
        assertEquals(1, plan.updatesWithoutHandle.size)
        assertEquals(42L, plan.updatesWithoutHandle.single().first)
        assertEquals(150.0, plan.updatesWithoutHandle.single().second.total, 0.001)
    }

    @Test
    fun distinctHandlesSameDateRouteAreBothPreserved() {
        val incoming = listOf(
            entity(id = 0, date = "2026-12-29", handle = 111L, route = "500521435", total = 100.0),
            entity(id = 0, date = "2026-12-29", handle = 222L, route = "500521435", total = 200.0)
        )

        val localPlan = planBillingMerge(emptyList(), incoming)
        val cloudPlan = planBillingCloudPush(emptyList(), incoming)

        assertEquals(2, localPlan.upserts.size)
        assertEquals(setOf(111L, 222L), localPlan.upserts.map { it.portalHandle }.toSet())
        assertEquals(2, cloudPlan.upsertsWithHandle.size)
        assertEquals(setOf(111L, 222L), cloudPlan.upsertsWithHandle.map { it.portalHandle }.toSet())
    }

    @Test
    fun repeatedLocalPullWithLegacyWithoutHandleOrRouteKeepsSingleRow() {
        val legacy = entity(
            id = 15,
            date = "2026-12-20",
            handle = null,
            route = null,
            total = 123.45
        )
        val incoming = entity(
            id = 0,
            date = "2026-12-20",
            handle = null,
            route = null,
            total = 123.45
        )

        val plan = planBillingMerge(listOf(legacy), listOf(incoming))

        assertEquals(1, plan.upserts.size)
        assertEquals(15L, plan.upserts.single().id)
        assertEquals(123.45, plan.upserts.single().total, 0.001)
        assertTrue(plan.deleteIds.isEmpty())
    }

    @Test
    fun repeatedCloudPushWithLegacyWithoutHandleOrRouteUpdatesInsteadOfInserting() {
        val existing = listOf(
            entity(
                id = 42,
                date = "2026-12-20",
                handle = null,
                route = null,
                total = 123.45
            )
        )
        val incoming = listOf(
            entity(
                id = 0,
                date = "2026-12-20",
                handle = null,
                route = null,
                total = 123.45
            )
        )

        val plan = planBillingCloudPush(existing, incoming)

        assertTrue(plan.insertsWithoutHandle.isEmpty())
        assertEquals(1, plan.updatesWithoutHandle.size)
        assertEquals(42L, plan.updatesWithoutHandle.single().first)
    }

    @Test
    fun legacyWithoutRouteDistinctValuesAreNotCollapsed() {
        val incoming = listOf(
            entity(id = 0, date = "2026-12-20", handle = null, route = null, total = 100.0),
            entity(id = 0, date = "2026-12-20", handle = null, route = null, total = 200.0)
        )

        val localPlan = planBillingMerge(emptyList(), incoming)
        val cloudPlan = planBillingCloudPush(emptyList(), incoming)

        assertEquals(2, localPlan.upserts.size)
        assertEquals(2, cloudPlan.insertsWithoutHandle.size)
    }
}
