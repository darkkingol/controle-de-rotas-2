package com.controlederotas2.app.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `restores remembered session on start`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = true)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.isAuthenticated == true)
    }

    @Test
    fun `shows login when there is no remembered session`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.isAuthenticated == false)
    }

    @Test
    fun `signs in with trimmed email and remembered access`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.onEmailChange("  motorista@exemplo.com ")
        viewModel.onPasswordChange("123456")
        viewModel.onRememberAccessChange(false)
        viewModel.submit()
        advanceUntilIdle()

        assertEquals("motorista@exemplo.com", repository.lastSignInEmail)
        assertEquals("123456", repository.lastSignInPassword)
        assertEquals(false, repository.lastRememberAccess)
        assertTrue(viewModel.isAuthenticated == true)
        assertFalse(viewModel.uiState.busy)
    }

    @Test
    fun `shows mapped error when sign in fails`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        repository.signInError = IllegalStateException("Invalid login credentials")
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.onEmailChange("motorista@exemplo.com")
        viewModel.onPasswordChange("senha-errada")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals("E-mail ou senha incorretos.", viewModel.uiState.errorMessage)
        assertFalse(viewModel.uiState.busy)
        assertTrue(viewModel.isAuthenticated == false)
    }

    @Test
    fun `does not call repository when form is invalid`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.onEmailChange("email-invalido")
        viewModel.onPasswordChange("123")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(0, repository.signInCalls)
        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun `sign up asks for email confirmation and clears passwords`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.toggleMode()
        assertEquals(AuthMode.SIGN_UP, viewModel.uiState.mode)

        viewModel.onEmailChange("motorista@exemplo.com")
        viewModel.onPasswordChange("123456")
        viewModel.onPasswordConfirmationChange("123456")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(1, repository.signUpCalls)
        assertEquals(AuthMode.EMAIL_CONFIRMATION, viewModel.uiState.mode)
        assertEquals("", viewModel.uiState.password)
        assertEquals("", viewModel.uiState.passwordConfirmation)
        assertEquals(
            "Conta criada. Confirme o e-mail recebido antes de fazer login.",
            viewModel.uiState.confirmationMessage
        )
        assertFalse(viewModel.isAuthenticated == true)
    }

    @Test
    fun `leaving email confirmation returns to sign in and clears messages`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.toggleMode()
        viewModel.onEmailChange("motorista@exemplo.com")
        viewModel.onPasswordChange("123456")
        viewModel.onPasswordConfirmationChange("123456")
        viewModel.submit()
        advanceUntilIdle()

        viewModel.toggleMode()

        assertEquals(AuthMode.SIGN_IN, viewModel.uiState.mode)
        assertNull(viewModel.uiState.confirmationMessage)
        assertNull(viewModel.uiState.errorMessage)
        assertEquals("motorista@exemplo.com", viewModel.uiState.email)
    }

    @Test
    fun `editing a field clears previous error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = false)
        repository.signInError = IllegalStateException("Invalid login credentials")
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.onEmailChange("motorista@exemplo.com")
        viewModel.onPasswordChange("senha-errada")
        viewModel.submit()
        advanceUntilIdle()
        assertEquals("E-mail ou senha incorretos.", viewModel.uiState.errorMessage)

        viewModel.onPasswordChange("outra-senha")
        assertNull(viewModel.uiState.errorMessage)
    }

    @Test
    fun `sign out clears authentication and form passwords`() = runTest(dispatcher) {
        val repository = FakeAuthRepository(restoredSession = true)
        val viewModel = LoginViewModel(repository)
        advanceUntilIdle()

        viewModel.signOut()
        advanceUntilIdle()

        assertEquals(1, repository.signOutCalls)
        assertTrue(viewModel.isAuthenticated == false)
        assertEquals("", viewModel.uiState.password)
        assertEquals(AuthMode.SIGN_IN, viewModel.uiState.mode)
    }

    private class FakeAuthRepository(
        private val restoredSession: Boolean
    ) : AuthRepository {
        var signInCalls = 0
        var signUpCalls = 0
        var signOutCalls = 0
        var lastSignInEmail: String? = null
        var lastSignInPassword: String? = null
        var lastRememberAccess: Boolean? = null
        var signInError: Throwable? = null
        var signUpError: Throwable? = null

        override suspend fun restoreSession(): Boolean = restoredSession

        override suspend fun signIn(email: String, password: String, rememberAccess: Boolean) {
            signInCalls++
            lastSignInEmail = email
            lastSignInPassword = password
            lastRememberAccess = rememberAccess
            signInError?.let { throw it }
        }

        override suspend fun signUp(email: String, password: String) {
            signUpCalls++
            signUpError?.let { throw it }
        }

        override suspend fun signOut() {
            signOutCalls++
        }
    }
}
