package com.controlederotas2.app.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.TripDraft
import com.controlederotas2.app.data.TripRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DraftUiState(
    val loaded: Boolean = false,
    val draft: TripDraft? = null
)

class TripsViewModel(
    private val repository: TripRepository
) : ViewModel() {

    val trips: StateFlow<List<LocalTrip>> = repository.trips.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val draftState: StateFlow<DraftUiState> = repository.draft
        .map { DraftUiState(loaded = true, draft = it) }
        .onStart { emit(DraftUiState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DraftUiState()
        )

    val billing: StateFlow<List<BillingRecord>> = repository.billing.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun syncFromSupabase(userId: String) {
        viewModelScope.launch {
            runCatching { repository.pullFromSupabase(userId) }
        }
    }

    fun addTrip(trip: LocalTrip) {
        viewModelScope.launch { repository.addTrip(trip) }
    }

    fun updateTrip(trip: LocalTrip) {
        viewModelScope.launch { repository.updateTrip(trip) }
    }

    fun deleteTrip(trip: LocalTrip) {
        viewModelScope.launch { repository.deleteTrip(trip) }
    }

    fun saveDraft(draft: TripDraft) {
        viewModelScope.launch { repository.saveDraft(draft) }
    }

    fun clearDraft() {
        viewModelScope.launch { repository.clearDraft() }
    }

    companion object {
        fun factory(repository: TripRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { TripsViewModel(repository) }
        }
    }
}
