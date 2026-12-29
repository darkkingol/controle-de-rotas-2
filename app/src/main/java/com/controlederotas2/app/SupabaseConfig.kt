package com.controlederotas2.app

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseConfig {
    private val normalizedUrl: String
        get() = BuildConfig.SUPABASE_URL
            .trim()
            .removeSuffix("/")
            .removeSuffix("/rest/v1")

    val isConfigured: Boolean
        get() = normalizedUrl.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    val client: SupabaseClient by lazy {
        require(normalizedUrl.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()) {
            "Supabase não configurado em local.properties"
        }
        createSupabaseClient(
            supabaseUrl = normalizedUrl,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
