package com.Bikciku4.Vassax.data.local

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    var bestScore: Int
        get() = prefs.getInt(KEY_BEST, 0)
        set(value) = prefs.edit().putInt(KEY_BEST, value).apply()

    var sitesCleared: Int
        get() = prefs.getInt(KEY_CLEARED, 0)
        set(value) = prefs.edit().putInt(KEY_CLEARED, value).apply()

    var gatesRead: Int
        get() = prefs.getInt(KEY_GATES, 0)
        set(value) = prefs.edit().putInt(KEY_GATES, value).apply()

    var highestSite: Int
        get() = prefs.getInt(KEY_HIGHEST, 0)
        set(value) = prefs.edit().putInt(KEY_HIGHEST, value).apply()

    var selectedSite: Int
        get() = prefs.getInt(KEY_SELECTED, 0)
        set(value) = prefs.edit().putInt(KEY_SELECTED, value).apply()

    var resonance: Float
        get() = prefs.getFloat(KEY_RESONANCE, 1f)
        set(value) = prefs.edit().putFloat(KEY_RESONANCE, value).apply()

    var audioEchoes: Boolean
        get() = prefs.getBoolean(KEY_AUDIO, true)
        set(value) = prefs.edit().putBoolean(KEY_AUDIO, value).apply()

    var traceStyle: Int
        get() = prefs.getInt(KEY_TRACE, 0)
        set(value) = prefs.edit().putInt(KEY_TRACE, value).apply()

    var tremorPressure: Int
        get() = prefs.getInt(KEY_TREMOR, 0)
        set(value) = prefs.edit().putInt(KEY_TREMOR, value).apply()

    fun clearProgress() {
        prefs.edit()
            .remove(KEY_BEST)
            .remove(KEY_CLEARED)
            .remove(KEY_GATES)
            .remove(KEY_HIGHEST)
            .remove(KEY_SELECTED)
            .remove(KEY_RESONANCE)
            .apply()
    }

    private companion object {
        const val STORE = "olympus_kingdom_prefs"
        const val KEY_BEST = "best_score"
        const val KEY_CLEARED = "sites_cleared"
        const val KEY_GATES = "gates_read"
        const val KEY_HIGHEST = "highest_site"
        const val KEY_SELECTED = "selected_site"
        const val KEY_RESONANCE = "resonance"
        const val KEY_AUDIO = "audio_echoes"
        const val KEY_TRACE = "trace_style"
        const val KEY_TREMOR = "tremor_pressure"
    }
}
