package com.Bikciku4.Vassax.domain.usecase

import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.domain.model.EchoRecording
import com.Bikciku4.Vassax.domain.model.SiteLayout

class MeasureEchoUseCase {

    operator fun invoke(layout: SiteLayout, stationIndex: Int): EchoRecording {
        val station = layout.stations[stationIndex]
        val openWeights = station.gateIndices
            .filter { layout.gates[it].open }
            .map { layout.gates[it].weight }
        val route = station.routeLength * GameConfig.SEGMENT_BEATS
        val delta = openWeights.sum()
        return EchoRecording(
            stationIndex = stationIndex,
            routeLength = route,
            beats = route + delta,
            delta = delta,
            openWeights = openWeights
        )
    }
}
