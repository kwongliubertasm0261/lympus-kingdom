package com.Bikciku4.Vassax.presentation.game

import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.domain.model.EchoRecording
import com.Bikciku4.Vassax.domain.model.GateState
import com.Bikciku4.Vassax.domain.model.SiteLayout
import com.Bikciku4.Vassax.domain.model.TraceStyle

enum class GameStatus { IDLE, LISTENING, RECORDING, DISAGREE, UNMARKED, WALKING }

data class GameUiState(
    val siteIndex: Int = 0,
    val siteNameRes: Int = 0,
    val layout: SiteLayout? = null,
    val markers: List<GateState> = emptyList(),
    val selectedStation: Int = -1,
    val recordings: List<EchoRecording> = emptyList(),
    val compareFirst: Int = -1,
    val compareSecond: Int = -1,
    val charges: Int = 0,
    val seals: Int = GameConfig.STABILITY_SEALS,
    val remainingMs: Long = 0L,
    val totalMs: Long = 1L,
    val traceStyle: TraceStyle = TraceStyle.BARS,
    val pulseStation: Int = -1,
    val pulseDurationMs: Int = 0,
    val playheadStation: Int = -1,
    val playheadBeat: Int = -1,
    val pilgrimActive: Boolean = false,
    val pilgrimDurationMs: Int = 0,
    val shakeTick: Int = 0,
    val disagreeing: Set<Int> = emptySet(),
    val revealedGate: Int = -1,
    val status: GameStatus = GameStatus.IDLE,
    val pauseDialog: Boolean = false,
    val resonance: Float = 1f,
    val finished: Boolean = false
) {
    val gateCount: Int get() = markers.size
    val gatesMarked: Int get() = markers.count { it != GateState.UNKNOWN }
    val tremorFraction: Float
        get() = if (totalMs <= 0L) 0f else remainingMs.toFloat() / totalMs.toFloat()
    val tremorWarning: Boolean get() = remainingMs in 1L until GameConfig.TREMOR_WARNING_MS
    val maxBeats: Int
        get() = (recordings.maxOfOrNull { it.beats } ?: 8) + 2
}
