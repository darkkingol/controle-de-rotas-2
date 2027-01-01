package com.controlederotas2.app.ui.comparison

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.controlederotas2.app.SupabaseConfig
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.TripRepository
import com.controlederotas2.app.data.remote.PortalResult
import com.controlederotas2.app.data.remote.PortalTrip
import com.controlederotas2.app.data.remote.RodaCoopGateway
import com.controlederotas2.app.data.remote.RodaCoopPortalClient
import com.controlederotas2.app.data.remote.toBillingRecord
import com.controlederotas2.app.domain.canApproveInPortal
import com.controlederotas2.app.util.RodaCoopCredentialStore
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ComparisonUiState(
    val syncing: Boolean = false,
    val approvingHandle: Long? = null,
    val message: String? = null,
    val isError: Boolean = false
) {
    val isBusy: Boolean get() = syncing || approvingHandle != null
}

class ComparisonViewModel internal constructor(
    private val replaceBilling: suspend (List<BillingRecord>) -> Unit,
    private val pushBilling: suspend (List<BillingRecord>) -> PushOutcome,
    private val gateway: RodaCoopGateway,
    private val credentialProvider: suspend () -> Pair<String, String>?,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    constructor(repository: TripRepository, appContext: Context) : this(
        replaceBilling = { records -> repository.replaceBilling(records) },
        pushBilling = { records ->
            val userId = try {
                SupabaseConfig.client.auth.currentUserOrNull()?.id
            } catch (e: Throwable) {
                null
            }
            if (userId.isNullOrBlank()) {
                PushOutcome.NoSession
            } else {
                val result = try {
                    repository.pushBillingToSupabase(userId, records)
                } catch (e: Throwable) {
                    null
                }
                if (result == null || result.isFailure) {
                    PushOutcome.Failed
                } else {
                    PushOutcome.Success
                }
            }
        },
        gateway = RodaCoopPortalClient(),
        credentialProvider = {
            withContext(Dispatchers.IO) {
                val username = RodaCoopCredentialStore.getUsername(appContext)
                val password = RodaCoopCredentialStore.getPassword(appContext)
                if (username.isNullOrBlank() || password.isNullOrBlank()) {
                    null
                } else {
                    username to password
                }
            }
        }
    )

    private val _uiState = MutableStateFlow(ComparisonUiState())
    val uiState: StateFlow<ComparisonUiState> = _uiState.asStateFlow()

    fun syncFromPortal() {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(syncing = true, message = null, isError = false)
        }
        viewModelScope.launch {
            val credentials = credentialProvider()
            if (credentials == null) {
                _uiState.update {
                    it.copy(
                        syncing = false,
                        message = "Salve usuário e senha do RodaCoop em Ajustes.",
                        isError = true
                    )
                }
                return@launch
            }
            val (username, password) = credentials
            val result = withContext(ioDispatcher) {
                gateway.fetchTrips(username, password)
            }
            when (result) {
                is PortalResult.Success -> {
                    if (result.data.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                syncing = false,
                                message = "Nenhuma viagem reconhecida na página do portal RodaCoop.",
                                isError = true
                            )
                        }
                        return@launch
                    }
                    val records = result.data.map { it.toBillingRecord() }
                    val saved = withContext(ioDispatcher) { runCatching { replaceBilling(records) } }
                    if (saved.isFailure) {
                        _uiState.update {
                            it.copy(
                                syncing = false,
                                message = "Não foi possível salvar os dados da RodaCoop.",
                                isError = true
                            )
                        }
                        return@launch
                    }
                    val pushOutcome = withContext(ioDispatcher) { pushToSupabase(records) }
                    val pushFailed = pushOutcome == PushOutcome.Failed
                    _uiState.update {
                        it.copy(
                            syncing = false,
                            message = if (pushFailed) {
                                "Dados da RodaCoop atualizados, mas não foi possível sincronizar com a nuvem."
                            } else {
                                "Dados da RodaCoop atualizados."
                            },
                            isError = pushFailed
                        )
                    }
                }
                is PortalResult.InvalidCredentials -> {
                    _uiState.update {
                        it.copy(
                            syncing = false,
                            message = "Usuário ou senha do RodaCoop inválidos.",
                            isError = true
                        )
                    }
                }
                is PortalResult.Error -> {
                    _uiState.update {
                        it.copy(
                            syncing = false,
                            message = result.message,
                            isError = true
                        )
                    }
                }
            }
        }
    }

    fun approveTrip(trip: PortalTrip) {
        if (!canApproveInPortal(trip)) {
            _uiState.update {
                it.copy(
                    message = "Viagem não está disponível para aprovação.",
                    isError = true
                )
            }
            return
        }
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(
                approvingHandle = trip.portalHandle,
                message = null,
                isError = false
            )
        }
        viewModelScope.launch {
            val credentials = credentialProvider()
            if (credentials == null) {
                _uiState.update {
                    it.copy(
                        approvingHandle = null,
                        message = "Salve usuário e senha do RodaCoop em Ajustes.",
                        isError = true
                    )
                }
                return@launch
            }
            val (username, password) = credentials
            val result = withContext(ioDispatcher) {
                gateway.approveTrip(username, password, trip)
            }
            when (result) {
                is PortalResult.Success -> {
                    val refreshed = withContext(ioDispatcher) {
                        refreshLocalData(username, password)
                    }
                    val message = when (refreshed) {
                        RefreshOutcome.OK -> "Viagem aprovada no portal RodaCoop."
                        RefreshOutcome.PUSH_FAILED ->
                            "Viagem aprovada no portal RodaCoop, mas não foi possível sincronizar com a nuvem."
                        RefreshOutcome.FAILED ->
                            "Viagem aprovada no portal RodaCoop, mas os dados locais não foram atualizados."
                    }
                    _uiState.update {
                        it.copy(
                            approvingHandle = null,
                            message = message,
                            isError = refreshed != RefreshOutcome.OK
                        )
                    }
                }
                is PortalResult.InvalidCredentials -> {
                    _uiState.update {
                        it.copy(
                            approvingHandle = null,
                            message = "Usuário ou senha do RodaCoop inválidos.",
                            isError = true
                        )
                    }
                }
                is PortalResult.Error -> {
                    _uiState.update {
                        it.copy(
                            approvingHandle = null,
                            message = result.message,
                            isError = true
                        )
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, isError = false) }
    }

    private suspend fun refreshLocalData(
        username: String,
        password: String
    ): RefreshOutcome {
        return when (val result = gateway.fetchTrips(username, password)) {
            is PortalResult.Success -> {
                if (result.data.isEmpty()) return RefreshOutcome.FAILED
                val records = result.data.map { it.toBillingRecord() }
                val saved = withContext(ioDispatcher) { runCatching { replaceBilling(records) } }
                if (saved.isFailure) return RefreshOutcome.FAILED
                when (withContext(ioDispatcher) { pushToSupabase(records) }) {
                    PushOutcome.Failed -> RefreshOutcome.PUSH_FAILED
                    else -> RefreshOutcome.OK
                }
            }
            else -> RefreshOutcome.FAILED
        }
    }

    private suspend fun pushToSupabase(records: List<BillingRecord>): PushOutcome {
        if (records.isEmpty()) return PushOutcome.NoSession
        return pushBilling(records)
    }

    private enum class RefreshOutcome { OK, PUSH_FAILED, FAILED }

    internal enum class PushOutcome { NoSession, Success, Failed }

    companion object {
        fun factory(repository: TripRepository, appContext: Context): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ComparisonViewModel(repository, appContext) }
            }
    }
}
