package com.example.starwarsrandomcharacter

import android.content.Context

object CoinManager {
    private const val PREFS_NAME = "game_prefs"
    private const val KEY_COINS = "coins_count"

    fun getCoins(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_COINS, 0)
    }

    fun addCoins(context: Context, amount: Int = 1) {
        val current = getCoins(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_COINS, current + amount).apply()
    }

    fun spendCoins(context: Context, cost: Int): Boolean {
        val current = getCoins(context)
        if (current < cost) {
            return false
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_COINS, current - cost).apply()
        return true
    }
}
