package com.Bikciku4.Vassax.data.audio

import android.media.AudioManager
import android.media.ToneGenerator
import com.Bikciku4.Vassax.domain.audio.BeatKind
import com.Bikciku4.Vassax.domain.audio.PulsePlayer

class ToneGeneratorPulsePlayer : PulsePlayer {

    private var generator: ToneGenerator? = null

    private fun generator(): ToneGenerator? {
        val existing = generator
        if (existing != null) return existing
        val created = runCatching {
            ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME)
        }.getOrNull()
        generator = created
        return created
    }

    override fun beat(kind: BeatKind) {
        val tone = when (kind) {
            BeatKind.ROUTE -> ToneGenerator.TONE_PROP_BEEP
            BeatKind.GATE -> ToneGenerator.TONE_DTMF_5
            BeatKind.RETURN -> ToneGenerator.TONE_PROP_ACK
        }
        runCatching { generator()?.startTone(tone, DURATION_MS) }
    }

    override fun release() {
        runCatching { generator?.release() }
        generator = null
    }

    private companion object {
        const val VOLUME = 70
        const val DURATION_MS = 60
    }
}
