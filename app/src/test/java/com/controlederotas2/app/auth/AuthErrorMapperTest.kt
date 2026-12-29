package com.controlederotas2.app.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorMapperTest {

    @Test
    fun `explains unconfirmed email`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("email_not_confirmed")
        )
        assertEquals(
            "E-mail ainda não confirmado. Verifique sua caixa de entrada e confirme o cadastro.",
            message
        )
    }

    @Test
    fun `explains invalid credentials`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("Invalid login credentials")
        )
        assertEquals("E-mail ou senha incorretos.", message)
    }

    @Test
    fun `explains email already registered`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("User already registered: email_exists")
        )
        assertEquals("Este e-mail já está cadastrado. Entre com sua senha.", message)
    }

    @Test
    fun `explains weak password`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("weak_password")
        )
        assertEquals("A senha é muito fraca. Use pelo menos 6 caracteres.", message)
    }

    @Test
    fun `explains rate limit`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("over_email_send_rate_limit")
        )
        assertEquals("Muitas tentativas. Aguarde alguns minutos e tente novamente.", message)
    }

    @Test
    fun `explains network failure`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("Unable to resolve host: no address associated with hostname")
        )
        assertEquals("Sem conexão com a internet. Verifique sua rede e tente novamente.", message)
    }

    @Test
    fun `explains missing supabase configuration`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("Supabase não configurado em local.properties")
        )
        assertEquals(
            "Serviço de acesso não configurado. Preencha SUPABASE_URL e SUPABASE_ANON_KEY em local.properties e gere o app novamente.",
            message
        )
    }

    @Test
    fun `falls back to generic message for unknown errors`() {
        val message = AuthErrorMapper.messageFor(
            IllegalStateException("algo inesperado")
        )
        assertEquals(
            "Não foi possível concluir o acesso. Verifique os dados e a conexão com a internet.",
            message
        )
    }
}
