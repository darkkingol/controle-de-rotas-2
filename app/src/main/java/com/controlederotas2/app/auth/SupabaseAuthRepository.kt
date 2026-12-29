package com.controlederotas2.app.auth

import android.content.Context
import com.controlederotas2.app.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first

class SupabaseAuthRepository(context: Context) : AuthRepository {

    private val preferences = context.applicationContext.getSharedPreferences(
        AUTH_PREFERENCES,
        Context.MODE_PRIVATE
    )

    override suspend fun restoreSession(): Boolean {
        if (!SupabaseConfig.isConfigured) return false

        val auth = SupabaseConfig.client.auth
        val sessionStatus = auth.sessionStatus.first { it !is SessionStatus.Initializing }
        val currentUser = auth.currentUserOrNull()
        if (currentUser != null && preferences.getBoolean(KEY_REMEMBER_ACCESS, false)) {
            return true
        }
        if (sessionStatus is SessionStatus.Authenticated) {
            runCatching { auth.signOut() }
        }
        return false
    }

    override suspend fun signIn(email: String, password: String, rememberAccess: Boolean) {
        requireConfigured()
        SupabaseConfig.client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        preferences.edit()
            .putBoolean(KEY_REMEMBER_ACCESS, rememberAccess)
            .apply()
    }

    override suspend fun signUp(email: String, password: String) {
        requireConfigured()
        SupabaseConfig.client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signOut() {
        if (!SupabaseConfig.isConfigured) return
        SupabaseConfig.client.auth.signOut()
        preferences.edit()
            .putBoolean(KEY_REMEMBER_ACCESS, false)
            .apply()
    }

    private fun requireConfigured() {
        if (!SupabaseConfig.isConfigured) {
            throw IllegalStateException("Supabase não configurado em local.properties")
        }
    }

    private companion object {
        const val AUTH_PREFERENCES = "auth_preferences"
        const val KEY_REMEMBER_ACCESS = "remember_access"
    }
}
