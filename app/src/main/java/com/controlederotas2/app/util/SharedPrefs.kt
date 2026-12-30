package com.controlederotas2.app.util

import android.content.Context
import android.content.SharedPreferences

object SharedPrefs {
    private const val PREFS_NAME = "rodaoop_prefs"

    fun getBoolean(context: Context, key: String, default: Boolean = false): Boolean {
        return context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).getBoolean(key, default)
    }

    fun setBoolean(context: Context, key: String, value: Boolean) {
        context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).edit().putBoolean(key, value).apply()
    }

    fun getDouble(context: Context, key: String, default: Double = 0.0): Double {
        return context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).getFloat(key, default.toFloat()).toDouble()
    }

    fun setDouble(context: Context, key: String, value: Double) {
        context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).edit().putFloat(key, value.toFloat()).apply()
    }

    fun getString(context: Context, key: String, default: String = ""): String {
        return context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).getString(key, default)!!
    }

    fun setString(context: Context, key: String, value: String) {
        context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE).edit().putString(key, value).apply()
    }
}