package com.Bikciku4.Vassax.domain.repository

import com.Bikciku4.Vassax.domain.model.AppSettings
import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.model.TremorPressure

interface SettingsRepository {
    fun load(): AppSettings
    fun setAudioEchoes(enabled: Boolean)
    fun setTraceStyle(style: TraceStyle)
    fun setTremorPressure(pressure: TremorPressure)
}
