package com.Bikciku4.Vassax.data.repository

import com.Bikciku4.Vassax.data.local.AppPreferences
import com.Bikciku4.Vassax.domain.model.AppSettings
import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.model.TremorPressure
import com.Bikciku4.Vassax.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val prefs: AppPreferences) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        audioEchoes = prefs.audioEchoes,
        traceStyle = TraceStyle.entries[prefs.traceStyle.coerceIn(0, TraceStyle.entries.lastIndex)],
        tremorPressure = TremorPressure.entries[
            prefs.tremorPressure.coerceIn(0, TremorPressure.entries.lastIndex)
        ]
    )

    override fun setAudioEchoes(enabled: Boolean) {
        prefs.audioEchoes = enabled
    }

    override fun setTraceStyle(style: TraceStyle) {
        prefs.traceStyle = style.ordinal
    }

    override fun setTremorPressure(pressure: TremorPressure) {
        prefs.tremorPressure = pressure.ordinal
    }
}
