package com.Bikciku4.Vassax.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val BEAT_MS = 90L
    const val SEGMENT_BEATS = 1
    const val PULSE_SEGMENT_MS = 220L
    const val TREMOR_TENSE_MS = 75_000L
    const val TREMOR_CALM_MS = 150_000L
    const val TREMOR_WARNING_MS = 20_000L
    const val TREMOR_TICK_MS = 1000L
    const val STABILITY_SEALS = 2
    const val SITE_COUNT = 8
    const val MAX_GENERATION_TRIES = 20
    const val SCORE_BASE = 500
    const val SCORE_PER_SECOND = 5
    const val SCORE_PER_CHARGE = 120
    const val SCORE_PER_SEAL = 250
    const val RESONANCE_STEP = 0.25f
    const val RESONANCE_CAP = 2.0f
    const val FLASH_MS = 900L
    const val MAP_PAD_DP = 28
    const val NODE_SIZE_DP = 44
    const val SHRINE_SIZE_DP = 52
    const val GATE_SIZE_DP = 40
    const val HIT_RADIUS_DP = 26
    val GATE_WEIGHTS = intArrayOf(2, 3, 5, 7)
}
