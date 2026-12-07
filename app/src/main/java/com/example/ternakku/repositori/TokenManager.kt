package com.example.ternakku.repositori

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("ternak_prefs", Context.MODE_PRIVATE)

    fun saveSession(token: String, username: String) {
        prefs.edit().putString("token", token).putString("username", username).apply()
    }

    fun getToken(): String? = prefs.getString("token", null)
    fun getUsername(): String? = prefs.getString("username", null)
    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()
    fun clear() = prefs.edit().clear().apply()
}