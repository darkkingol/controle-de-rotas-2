package com.controlederotas2.app.auth

enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
    EMAIL_CONFIRMATION
}

data class AuthFormState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val rememberAccess: Boolean = true,
    val busy: Boolean = false,
    val errorMessage: String? = null,
    val confirmationMessage: String? = null
) {
    val eyebrow: String
        get() = when (mode) {
            AuthMode.SIGN_IN -> "Acesso à conta"
            AuthMode.SIGN_UP -> "Novo acesso"
            AuthMode.EMAIL_CONFIRMATION -> "Quase lá"
        }

    val heading: String
        get() = when (mode) {
            AuthMode.SIGN_IN -> "Bem-vindo de volta"
            AuthMode.SIGN_UP -> "Crie sua conta"
            AuthMode.EMAIL_CONFIRMATION -> "Confirme seu e-mail"
        }

    val subheading: String
        get() = when (mode) {
            AuthMode.SIGN_IN -> "Entre para continuar de onde parou."
            AuthMode.SIGN_UP -> "Leva menos de um minuto. Depois confirme o e-mail."
            AuthMode.EMAIL_CONFIRMATION -> "Enviamos um link de confirmação para o seu e-mail."
        }

    val primaryLabel: String
        get() = when (mode) {
            AuthMode.SIGN_UP -> "Criar conta"
            AuthMode.EMAIL_CONFIRMATION -> "Voltar para o login"
            AuthMode.SIGN_IN -> "Entrar"
        }

    val secondaryLabel: String
        get() = when (mode) {
            AuthMode.SIGN_IN -> "Criar conta"
            AuthMode.SIGN_UP -> "Já tenho uma conta"
            AuthMode.EMAIL_CONFIRMATION -> "Voltar para o login"
        }

    val showPasswordFields: Boolean
        get() = mode != AuthMode.EMAIL_CONFIRMATION

    val showRememberAccess: Boolean
        get() = mode == AuthMode.SIGN_IN

    val canSubmit: Boolean
        get() = AuthValidator.canSubmit(
            mode = mode,
            email = email,
            password = password,
            passwordConfirmation = passwordConfirmation,
            busy = busy
        )

    val passwordsMismatch: Boolean
        get() = AuthValidator.passwordsMismatch(mode, password, passwordConfirmation)
}

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 6

    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidEmail(value: String): Boolean =
        EMAIL_REGEX.matches(value.trim())

    fun canSubmit(
        mode: AuthMode,
        email: String,
        password: String,
        passwordConfirmation: String,
        busy: Boolean
    ): Boolean {
        if (busy || mode == AuthMode.EMAIL_CONFIRMATION) return false
        if (!isValidEmail(email)) return false
        if (password.length < MIN_PASSWORD_LENGTH) return false
        return mode != AuthMode.SIGN_UP || password == passwordConfirmation
    }

    fun passwordsMismatch(
        mode: AuthMode,
        password: String,
        passwordConfirmation: String
    ): Boolean =
        mode == AuthMode.SIGN_UP &&
            passwordConfirmation.isNotEmpty() &&
            password != passwordConfirmation
}

object AuthErrorMapper {
    fun messageFor(error: Throwable): String {
        val raw = error.message.orEmpty()
        val message = raw.lowercase()
        return when {
            "não configurado" in message || "not configured" in message ->
                "Serviço de acesso não configurado. Preencha SUPABASE_URL e SUPABASE_ANON_KEY em local.properties e gere o app novamente."

            "email_not_confirmed" in message ->
                "E-mail ainda não confirmado. Verifique sua caixa de entrada e confirme o cadastro."

            "invalid login credentials" in message || "invalid_credentials" in message ->
                "E-mail ou senha incorretos."

            "already registered" in message || "email_exists" in message || "user_already_exists" in message ->
                "Este e-mail já está cadastrado. Entre com sua senha."

            "weak_password" in message || "password should be" in message ->
                "A senha é muito fraca. Use pelo menos 6 caracteres."

            "rate limit" in message || "over_email_send_rate_limit" in message || "too many requests" in message ->
                "Muitas tentativas. Aguarde alguns minutos e tente novamente."

            "unable to resolve host" in message ||
                "failed to connect" in message ||
                "unknownhost" in message ||
                "no address associated" in message ||
                "timeout" in message ||
                "network" in message ->
                "Sem conexão com a internet. Verifique sua rede e tente novamente."

            else ->
                "Não foi possível concluir o acesso. Verifique os dados e a conexão com a internet."
        }
    }
}
