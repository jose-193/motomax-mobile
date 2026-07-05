package com.example.parcial_sebastiangranoblesardila.util


import android.content.Context

object TokenManager {

    private const val KEY = "AUTH_TOKEN"

    fun save(context: Context, token: String) {
        val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        prefs.edit().putString(KEY, token).apply()
    }

    fun get(context: Context): String? {
        val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        return prefs.getString(KEY, null)
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
