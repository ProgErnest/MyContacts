package com.example.contactapp.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun sauvegarderSession(userId: Int, nom: String) {
        prefs.edit()
            .putInt("user_id", userId)
            .putString("user_nom", nom)
            .putBoolean("connecte", true)
            .apply()
    }

    fun estConnecte(): Boolean = prefs.getBoolean("connecte", false)
    fun getUserId(): Int = prefs.getInt("user_id", -1)
    fun getUserNom(): String = prefs.getString("user_nom", "") ?: ""

    fun deconnexion() {
        prefs.edit().clear().apply()
    }
}