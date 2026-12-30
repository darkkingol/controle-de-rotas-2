package com.controlederotas2.app.ui.update

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.controlederotas2.app.BuildConfig
import com.controlederotas2.app.data.update.UpdateInfo
import com.controlederotas2.app.data.update.UpdateManager
import com.controlederotas2.app.data.update.markCheckedToday
import com.controlederotas2.app.data.update.markSkippedVersion
import com.controlederotas2.app.data.update.shouldCheckAutomatically
import com.controlederotas2.app.data.update.skippedVersion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data class Available(val info: UpdateInfo) : UpdateUiState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateUiState
    data class Ready(val info: UpdateInfo, val file: File, val permissionNeeded: Boolean = false) : UpdateUiState
    data class UpToDate(val currentVersion: String) : UpdateUiState
    data class Error(val message: String, val info: UpdateInfo?) : UpdateUiState
}

class UpdateViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    fun checkOnOpen() {
        val context = getApplication<Application>()
        if (!shouldCheckAutomatically(context)) return
        markCheckedToday(context)
        viewModelScope.launch {
            val info = runCatching { UpdateManager.checkLatest(BuildConfig.VERSION_NAME) }.getOrNull()
                ?: return@launch
            if (skippedVersion(context) == info.version) return@launch
            _state.value = UpdateUiState.Available(info)
        }
    }

    fun checkNow() {
        viewModelScope.launch {
            if (_state.value is UpdateUiState.Downloading) return@launch
            _state.value = UpdateUiState.Idle
            runCatching { UpdateManager.checkLatest(BuildConfig.VERSION_NAME) }
                .onSuccess { info ->
                    _state.value = if (info != null) {
                        UpdateUiState.Available(info)
                    } else {
                        UpdateUiState.UpToDate(BuildConfig.VERSION_NAME)
                    }
                }
                .onFailure {
                    _state.value = UpdateUiState.Error(
                        "Não foi possível verificar atualizações. Verifique sua conexão.",
                        null
                    )
                }
        }
    }

    fun download() {
        val available = _state.value as? UpdateUiState.Available ?: return
        val info = available.info
        _state.value = UpdateUiState.Downloading(info, 0f)
        viewModelScope.launch {
            runCatching {
                UpdateManager.downloadApk(getApplication(), info) { progress ->
                    _state.value = UpdateUiState.Downloading(info, progress)
                }
            }.onSuccess { file ->
                _state.value = UpdateUiState.Ready(info, file)
            }.onFailure { error ->
                _state.value = UpdateUiState.Error(
                    error.localizedMessage ?: "Não foi possível baixar a atualização.",
                    info
                )
            }
        }
    }

    fun install() {
        val ready = _state.value as? UpdateUiState.Ready ?: return
        viewModelScope.launch {
            val started = withContext(Dispatchers.Main) {
                runCatching { UpdateManager.installApk(getApplication(), ready.file) }
                    .getOrDefault(false)
            }
            if (started) {
                _state.value = UpdateUiState.Idle
            } else {
                _state.value = ready.copy(permissionNeeded = true)
            }
        }
    }

    fun retry() {
        val current = _state.value
        if (current is UpdateUiState.Error && current.info == null) {
            checkNow()
        } else {
            download()
        }
    }

    fun dismiss() {
        val current = _state.value
        if (current is UpdateUiState.Downloading) return
        if (current is UpdateUiState.Available) {
            markSkippedVersion(getApplication(), current.info.version)
        }
        _state.value = UpdateUiState.Idle
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer { UpdateViewModel(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!) }
        }
    }
}
