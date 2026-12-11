package com.Bikciku4.Vassax.domain.usecase

import com.Bikciku4.Vassax.domain.model.EchoRecording
import com.Bikciku4.Vassax.domain.model.GateState
import com.Bikciku4.Vassax.domain.model.SiteLayout

data class VerifyOutcome(
    val correct: Boolean,
    val hasUnmarked: Boolean,
    val disagreeing: Set<Int>
)

class VerifyRouteUseCase {

    operator fun invoke(
        layout: SiteLayout,
        markers: List<GateState>,
        recordings: List<EchoRecording>
    ): VerifyOutcome {
        val hasUnmarked = markers.any { it == GateState.UNKNOWN }
        val correct = !hasUnmarked && layout.gates.indices.all { index ->
            (markers[index] == GateState.OPEN) == layout.gates[index].open
        }
        val disagreeing = recordings.filter { recording ->
            val station = layout.stations[recording.stationIndex]
            val predicted = station.gateIndices
                .filter { markers[it] == GateState.OPEN }
                .sumOf { layout.gates[it].weight }
            predicted != recording.delta
        }.map { it.stationIndex }.toSet()
        return VerifyOutcome(correct, hasUnmarked, disagreeing)
    }
}
