package com.earscroll.app

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("earscroll", Context.MODE_PRIVATE)
    fun step(c: Context) = p(c).getInt("step", 60).coerceIn(10, 90)
    fun duration(c: Context) = p(c).getInt("duration", 350).coerceIn(100, 800)
    fun interval(c: Context) = p(c).getInt("interval", 1400).coerceIn(500, 5000)
    fun reverse(c: Context) = p(c).getBoolean("reverse", false)
    fun vibrate(c: Context) = p(c).getBoolean("vibrate", false)
    fun save(c: Context, key: String, value: Any) {
        p(c).edit().apply {
            when (value) { is Int -> putInt(key, value); is Boolean -> putBoolean(key, value) }
        }.apply()
    }
}
