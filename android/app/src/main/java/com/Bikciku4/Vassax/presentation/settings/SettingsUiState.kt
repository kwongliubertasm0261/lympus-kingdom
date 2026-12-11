package com.Bikciku4.Vassax.presentation.settings

import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.model.TremorPressure

data class SettingsUiState(
    val audioEchoes: Boolean = true,
    val traceStyle: TraceStyle = TraceStyle.BARS,
    val tremorPressure: TremorPressure = TremorPressure.TENSE,
    val resetDialog: Boolean = false,
    val cleared: Boolean = false
)
