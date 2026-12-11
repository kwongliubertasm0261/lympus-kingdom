package com.Bikciku4.Vassax.domain.audio

enum class BeatKind { ROUTE, GATE, RETURN }

interface PulsePlayer {
    fun beat(kind: BeatKind)
    fun release()
}
