package com.example.zd7_v4

import android.content.Context
import android.content.SharedPreferences

object AuthManager {
    private const val PREF_NAME = "auth_prefs"
    private const val KEY_LOGGED_IN = "logged_in"
    private const val KEY_EMAIL = "email"
    private const val KEY_ROLE = "role"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveAuth(context: Context, email: String, role: String) {
        prefs(context).edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LOGGED_IN, false)

    fun getUserRole(context: Context): String? =
        prefs(context).getString(KEY_ROLE, null)

    fun getUserEmail(context: Context): String? =
        prefs(context).getString(KEY_EMAIL, null)

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }
}