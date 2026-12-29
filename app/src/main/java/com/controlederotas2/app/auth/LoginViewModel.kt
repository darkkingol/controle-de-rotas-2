package com.controlederotas2.app.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthFormState())
    val formState: StateFlow<AuthFormState> = _uiState.asStateFlow()
    val uiState: AuthFormState get() = _uiState.value

    private val _authenticationState = MutableStateFlow<Boolean?>(null)
    val authenticationState: StateFlow<Boolean?> = _authenticationState.asStateFlow()
    val isAuthenticated: Boolean? get() = _authenticationState.value

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            runCatching { repository.restoreSession() }
                .onSuccess { _authenticationState.value = it }
                .onFailure {
                    _authenticationState.value = false
                    _uiState.value = _uiState.value.copy(
                        errorMessage = AuthErrorMapper.messageFor(it)
                    )
                }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.value = _uiState.value.copy(passwordConfirmation = value, errorMessage = null)
    }

    fun onRememberAccessChange(checked: Boolean) {
        _uiState.value = _uiState.value.copy(rememberAccess = checked)
    }

    fun toggleMode() {
        val current = _uiState.value
        if (current.busy) return

        val nextMode = when (current.mode) {
            AuthMode.SIGN_IN -> AuthMode.SIGN_UP
            AuthMode.SIGN_UP, AuthMode.EMAIL_CONFIRMATION -> AuthMode.SIGN_IN
        }
        _uiState.value = current.copy(
            mode = nextMode,
            password = "",
            passwordConfirmation = "",
            errorMessage = null,
            confirmationMessage = null
        )
    }

    fun submit() {
        val current = _uiState.value
        if (!current.canSubmit) return

        val email = current.email.trim()
        _uiState.value = current.copy(busy = true, errorMessage = null, confirmationMessage = null)

        viewModelScope.launch {
            runCatching {
                when (current.mode) {
                    AuthMode.SIGN_IN -> repository.signIn(
                        email = email,
                        password = current.password,
                        rememberAccess = current.rememberAccess
                    )

                    AuthMode.SIGN_UP -> repository.signUp(
                        email = email,
                        password = current.password
                    )

                    AuthMode.EMAIL_CONFIRMATION -> Unit
                }
            }.onSuccess {
                if (current.mode == AuthMode.SIGN_UP) {
                    _uiState.value = _uiState.value.copy(
                        mode = AuthMode.EMAIL_CONFIRMATION,
                        email = email,
                        password = "",
                        passwordConfirmation = "",
                        busy = false,
                        confirmationMessage =
                            "Conta criada. Confirme o e-mail recebido antes de fazer login."
                    )
                } else {
                    _uiState.value = _uiState.value.copy(busy = false)
                    _authenticationState.value = true
                }
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    busy = false,
                    errorMessage = AuthErrorMapper.messageFor(error)
                )
            }
        }
    }

    fun signOut() {
        val current = _uiState.value
        _uiState.value = current.copy(busy = true, errorMessage = null)

        viewModelScope.launch {
            runCatching { repository.signOut() }
            _uiState.value = AuthFormState(
                email = current.email,
                rememberAccess = true,
                errorMessage = null
            )
            _authenticationState.value = false
        }
    }

    companion object {
        fun factory(repository: AuthRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(repository) }
        }
    }
}
