package com.controlederotas2.app.auth

interface AuthRepository {
    suspend fun restoreSession(): Boolean
    suspend fun signIn(email: String, password: String, rememberAccess: Boolean)
    suspend fun signUp(email: String, password: String)
    suspend fun signOut()
}
