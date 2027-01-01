package com.controlederotas2.app.ui.comparison

import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.remote.PortalResult
import com.controlederotas2.app.data.remote.PortalTrip
import com.controlederotas2.app.data.remote.RodaCoopGateway
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ComparisonViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun trip(
        handle: Long = 3428390L,
        situacao: String = "Ag Cooperado"
    ) = PortalTrip(
        date = LocalDate.of(2026, 12, 29),
        routeNumber = "500521435",
        portalHandle = handle,
        situacao = situacao,
        kilometers = 10.0,
        stops = 33,
        total = 356.30
    )

    private class FakeGateway(
        private val fetch: suspend () -> PortalResult<List<PortalTrip>>,
        private val approve: suspend () -> PortalResult<Unit> = { PortalResult.Success(Unit) }
    ) : RodaCoopGateway {
        var fetchCalls = 0
        var approveCalls = 0

        override suspend fun fetchTrips(
            username: String,
            password: String
        ): PortalResult<List<PortalTrip>> {
            fetchCalls++
            return fetch()
        }

        override suspend fun approveTrip(
            username: String,
            password: String,
            trip: PortalTrip
        ): PortalResult<Unit> {
            approveCalls++
            return approve()
        }
    }

    @Test
    fun emptySyncDoesNotReplaceLocalBilling() = runTest {
        var replaceCalls = 0
        val gateway = FakeGateway(fetch = { PortalResult.Success(emptyList()) })
        val viewModel = ComparisonViewModel(
            replaceBilling = { replaceCalls++ },
            pushBilling = { ComparisonViewModel.PushOutcome.Success },
            gateway = gateway,
            credentialProvider = { "user" to "pass" },
            ioDispatcher = StandardTestDispatcher(testScheduler)
        )

        viewModel.syncFromPortal()
        advanceUntilIdle()

        assertEquals(0, replaceCalls)
        val state = viewModel.uiState.value
        assertFalse(state.syncing)
        assertTrue(state.isError)
        assertEquals(
            "Nenhuma viagem reconhecida na página do portal RodaCoop.",
            state.message
        )
    }

    @Test
    fun syncWithPushFailureReportsNonFatalWarning() = runTest {
        var replaceCalls = 0
        val gateway = FakeGateway(fetch = { PortalResult.Success(listOf(trip())) })
        val viewModel = ComparisonViewModel(
            replaceBilling = { records ->
                replaceCalls++
                assertEquals(1, records.size)
            },
            pushBilling = { ComparisonViewModel.PushOutcome.Failed },
            gateway = gateway,
            credentialProvider = { "user" to "pass" },
            ioDispatcher = StandardTestDispatcher(testScheduler)
        )

        viewModel.syncFromPortal()
        advanceUntilIdle()

        assertEquals(1, replaceCalls)
        val state = viewModel.uiState.value
        assertFalse(state.syncing)
        assertTrue(state.isError)
        assertEquals(
            "Dados da RodaCoop atualizados, mas não foi possível sincronizar com a nuvem.",
            state.message
        )
    }

    @Test
    fun approveIsIgnoredWhileSyncIsRunning() = runTest {
        val gate = CompletableDeferred<PortalResult<List<PortalTrip>>>()
        val gateway = FakeGateway(fetch = { gate.await() })
        var replaceCalls = 0
        val viewModel = ComparisonViewModel(
            replaceBilling = { replaceCalls++ },
            pushBilling = { ComparisonViewModel.PushOutcome.Success },
            gateway = gateway,
            credentialProvider = { "user" to "pass" },
            ioDispatcher = StandardTestDispatcher(testScheduler)
        )

        viewModel.syncFromPortal()
        runCurrent()
        assertTrue(viewModel.uiState.value.syncing)

        viewModel.approveTrip(trip())
        runCurrent()

        assertEquals(0, gateway.approveCalls)
        assertNull(viewModel.uiState.value.approvingHandle)
        assertTrue(viewModel.uiState.value.syncing)

        gate.complete(PortalResult.Success(listOf(trip())))
        advanceUntilIdle()

        assertEquals(1, replaceCalls)
        val state = viewModel.uiState.value
        assertFalse(state.syncing)
        assertNull(state.approvingHandle)
        assertEquals("Dados da RodaCoop atualizados.", state.message)
        assertFalse(state.isError)
    }

    @Test
    fun syncIsIgnoredWhileApprovalIsRunning() = runTest {
        val approveGate = CompletableDeferred<PortalResult<Unit>>()
        val gateway = FakeGateway(
            fetch = { PortalResult.Success(listOf(trip(situacao = "Ag Faturamento"))) },
            approve = { approveGate.await() }
        )
        var replaceCalls = 0
        val viewModel = ComparisonViewModel(
            replaceBilling = { replaceCalls++ },
            pushBilling = { ComparisonViewModel.PushOutcome.Success },
            gateway = gateway,
            credentialProvider = { "user" to "pass" },
            ioDispatcher = StandardTestDispatcher(testScheduler)
        )

        viewModel.approveTrip(trip())
        runCurrent()
        assertEquals(3428390L, viewModel.uiState.value.approvingHandle)

        viewModel.syncFromPortal()
        runCurrent()

        assertEquals(0, gateway.fetchCalls)
        assertFalse(viewModel.uiState.value.syncing)
        assertEquals(3428390L, viewModel.uiState.value.approvingHandle)

        approveGate.complete(PortalResult.Success(Unit))
        advanceUntilIdle()

        assertEquals(1, gateway.fetchCalls)
        assertEquals(1, replaceCalls)
        val state = viewModel.uiState.value
        assertNull(state.approvingHandle)
        assertFalse(state.syncing)
        assertEquals("Viagem aprovada no portal RodaCoop.", state.message)
        assertFalse(state.isError)
    }
}
