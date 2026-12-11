package com.Bikciku4.Vassax.domain.model

data class MapNode(val id: Int, val col: Int, val row: Int)

data class MapEdge(val id: Int, val from: Int, val to: Int, val gateIndex: Int)

enum class GateState { UNKNOWN, OPEN, SEALED }

data class GateSlot(
    val index: Int,
    val edgeId: Int,
    val weight: Int,
    val open: Boolean
)

data class Station(
    val index: Int,
    val nodeId: Int,
    val routeEdges: List<Int>,
    val routeNodes: List<Int>,
    val gateIndices: List<Int>
) {
    val routeLength: Int get() = routeEdges.size
}

data class SiteLayout(
    val cols: Int,
    val rows: Int,
    val nodes: List<MapNode>,
    val edges: List<MapEdge>,
    val gates: List<GateSlot>,
    val stations: List<Station>,
    val shrineA: Int,
    val shrineB: Int,
    val pilgrimPath: List<Int>,
    val seed: Long
) {
    fun edgeOf(id: Int): MapEdge = edges[id]
    fun nodeOf(id: Int): MapNode = nodes[id]
}

data class SiteSpec(
    val index: Int,
    val nameRes: Int,
    val cols: Int,
    val rows: Int,
    val stationCount: Int,
    val gateCount: Int,
    val charges: Int
)

data class EchoRecording(
    val stationIndex: Int,
    val routeLength: Int,
    val beats: Int,
    val delta: Int,
    val openWeights: List<Int>
)

enum class TraceStyle { BARS, WAVE }

enum class TremorPressure { TENSE, CALM }

enum class RoundOutcome { SOLVED, RIDGE_SHIFTED, SEALS_SPENT }

data class ScoreBreakdown(
    val base: Int,
    val timeBonus: Int,
    val chargeBonus: Int,
    val sealBonus: Int,
    val multiplier: Float,
    val total: Int
)

data class RoundResult(
    val outcome: RoundOutcome,
    val siteIndex: Int,
    val attempt: Int,
    val breakdown: ScoreBreakdown,
    val isNewBest: Boolean,
    val best: Int,
    val hasNextSite: Boolean
)

data class Progress(
    val bestScore: Int,
    val sitesCleared: Int,
    val gatesRead: Int,
    val highestSite: Int,
    val selectedSite: Int,
    val resonance: Float
)

data class AppSettings(
    val audioEchoes: Boolean,
    val traceStyle: TraceStyle,
    val tremorPressure: TremorPressure
)
