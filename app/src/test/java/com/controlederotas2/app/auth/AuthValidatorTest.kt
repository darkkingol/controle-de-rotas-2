package com.controlederotas2.app.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun `accepts email with surrounding spaces`() {
        assertTrue(AuthValidator.isValidEmail("  motorista@exemplo.com  "))
    }

    @Test
    fun `rejects email without at sign or domain`() {
        assertFalse(AuthValidator.isValidEmail("motorista.exemplo.com"))
        assertFalse(AuthValidator.isValidEmail("motorista@exemplo"))
        assertFalse(AuthValidator.isValidEmail(""))
    }

    @Test
    fun `sign in requires valid email and password with six characters`() {
        assertFalse(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_IN,
                email = "invalido",
                password = "123456",
                passwordConfirmation = "",
                busy = false
            )
        )
        assertFalse(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_IN,
                email = "motorista@exemplo.com",
                password = "12345",
                passwordConfirmation = "",
                busy = false
            )
        )
        assertTrue(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_IN,
                email = "motorista@exemplo.com",
                password = "123456",
                passwordConfirmation = "",
                busy = false
            )
        )
    }

    @Test
    fun `sign up also requires matching confirmation`() {
        assertFalse(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_UP,
                email = "motorista@exemplo.com",
                password = "123456",
                passwordConfirmation = "654321",
                busy = false
            )
        )
        assertTrue(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_UP,
                email = "motorista@exemplo.com",
                password = "123456",
                passwordConfirmation = "123456",
                busy = false
            )
        )
    }

    @Test
    fun `busy form and email confirmation never submit`() {
        assertFalse(
            AuthValidator.canSubmit(
                mode = AuthMode.SIGN_IN,
                email = "motorista@exemplo.com",
                password = "123456",
                passwordConfirmation = "",
                busy = true
            )
        )
        assertFalse(
            AuthValidator.canSubmit(
                mode = AuthMode.EMAIL_CONFIRMATION,
                email = "motorista@exemplo.com",
                password = "123456",
                passwordConfirmation = "",
                busy = false
            )
        )
    }

    @Test
    fun `mismatch is shown only during sign up after typing confirmation`() {
        assertFalse(AuthValidator.passwordsMismatch(AuthMode.SIGN_IN, "123456", "654321"))
        assertFalse(AuthValidator.passwordsMismatch(AuthMode.SIGN_UP, "123456", ""))
        assertTrue(AuthValidator.passwordsMismatch(AuthMode.SIGN_UP, "123456", "654321"))
        assertFalse(AuthValidator.passwordsMismatch(AuthMode.SIGN_UP, "123456", "123456"))
    }
}
