package com.Bikciku4.Vassax.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.AlertRed
import com.Bikciku4.Vassax.core.theme.EchoTeal
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.SealedGrey
import com.Bikciku4.Vassax.core.theme.StoneDot
import com.Bikciku4.Vassax.core.theme.StoneGroove
import com.Bikciku4.Vassax.core.theme.StoneHighlight
import com.Bikciku4.Vassax.core.theme.StoneWarm
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import com.Bikciku4.Vassax.core.ui.BeatTrace
import com.Bikciku4.Vassax.core.ui.ChipRow
import com.Bikciku4.Vassax.core.ui.HeaderAction
import com.Bikciku4.Vassax.core.ui.PrimaryButton
import com.Bikciku4.Vassax.core.ui.ScreenHeader
import com.Bikciku4.Vassax.core.ui.SecondaryButton
import com.Bikciku4.Vassax.core.ui.StatusChip
import com.Bikciku4.Vassax.core.ui.TraceSeries
import com.Bikciku4.Vassax.core.ui.TremorBar
import com.Bikciku4.Vassax.core.util.ScoreFormat
import com.Bikciku4.Vassax.domain.model.EchoRecording
import com.Bikciku4.Vassax.domain.model.GateState
import com.Bikciku4.Vassax.domain.model.RoundResult
import com.Bikciku4.Vassax.domain.model.SiteLayout
import com.Bikciku4.Vassax.presentation.dialog.PauseDialog
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    siteIndex: Int,
    attempt: Int,
    onMenu: () -> Unit,
    onRules: () -> Unit,
    onResult: (RoundResult) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(siteIndex, attempt) {
        gameViewModel.enter(siteIndex, attempt)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.RoundFinished -> onResult(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onMenu = onMenu,
        onPause = gameViewModel::openPause,
        onResume = gameViewModel::closePause,
        onRules = onRules,
        onSelectStation = gameViewModel::onSelectStation,
        onCycleGate = gameViewModel::onCycleGate,
        onDropPulse = gameViewModel::onDropPulse,
        onVerify = gameViewModel::onVerify,
        onOracle = gameViewModel::onOracleHint,
        onPromote = gameViewModel::onPromoteTrace
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRules: () -> Unit,
    onSelectStation: (Int) -> Unit,
    onCycleGate: (Int) -> Unit,
    onDropPulse: () -> Unit,
    onVerify: () -> Unit,
    onOracle: () -> Unit,
    onPromote: (Int) -> Unit
) {
    val title = if (state.siteNameRes != 0) {
        stringResource(state.siteNameRes)
    } else {
        stringResource(R.string.site_one)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xD90B0B0F),
                            Color(0xE6141418),
                            if (state.tremorWarning) Color(0xF22A1416) else Color(0xF21C1C24)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = title,
                subtitle = stringResource(
                    R.string.game_gates_marked,
                    state.gatesMarked,
                    state.gateCount
                ),
                onBack = onMenu,
                trailing = {
                    HeaderAction(
                        iconRes = R.drawable.icon_pause,
                        description = stringResource(R.string.cd_pause),
                        onClick = onPause
                    )
                }
            )
            TremorBar(
                progress = state.tremorFraction,
                warning = state.tremorWarning,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )
            val layout = state.layout
            if (layout != null) {
                MapArea(
                    state = state,
                    layout = layout,
                    onSelectStation = onSelectStation,
                    onCycleGate = onCycleGate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            RecordingsStrip(state = state, onPromote = onPromote)
            ControlsBlock(
                state = state,
                onDropPulse = onDropPulse,
                onVerify = onVerify,
                onOracle = onOracle
            )
        }
        if (state.pauseDialog) {
            PauseDialog(
                onResume = onResume,
                onRules = onRules,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun MapArea(
    state: GameUiState,
    layout: SiteLayout,
    onSelectStation: (Int) -> Unit,
    onCycleGate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTick) {
        if (state.shakeTick > 0) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(GameConfig.FLASH_MS.toInt() / 4, easing = LinearEasing))
            shake.snapTo(0f)
        }
    }
    val pulseProgress by animateFloatAsState(
        targetValue = if (state.pulseStation >= 0) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (state.pulseStation >= 0) state.pulseDurationMs.coerceAtLeast(120) else 1,
            easing = LinearEasing
        ),
        label = "pulseProgress"
    )
    val pilgrimProgress by animateFloatAsState(
        targetValue = if (state.pilgrimActive) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (state.pilgrimActive) state.pilgrimDurationMs.coerceAtLeast(240) else 1,
            easing = LinearEasing
        ),
        label = "pilgrimProgress"
    )

    BoxWithConstraints(
        modifier = modifier.graphicsLayer {
            translationX = sin(shake.value * 9f) * 14f
        }
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val padPx = with(density) { GameConfig.MAP_PAD_DP.dp.toPx() }
        val hitPx = with(density) { GameConfig.HIT_RADIUS_DP.dp.toPx() }
        val centers = remember(layout, widthPx, heightPx) {
            nodeCenters(layout, widthPx, heightPx, padPx)
        }
        val gateCenters = remember(layout, centers) {
            layout.gates.map { gate ->
                val edge = layout.edgeOf(gate.edgeId)
                val a = centers[edge.from]
                val b = centers[edge.to]
                Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
            }
        }
        val stationNodes = remember(layout) { layout.stations.associateBy { it.nodeId } }
        val highlighted = remember(state.selectedStation, state.compareFirst, state.compareSecond, layout) {
            buildHighlight(layout, state.selectedStation, state.compareFirst, state.compareSecond)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(layout, widthPx, heightPx) {
                    detectTapGestures { position ->
                        var bestGate = -1
                        var bestGateDistance = hitPx
                        gateCenters.forEachIndexed { index, center ->
                            val distance = (center - position).getDistance()
                            if (distance < bestGateDistance) {
                                bestGateDistance = distance
                                bestGate = index
                            }
                        }
                        if (bestGate >= 0) {
                            onCycleGate(bestGate)
                            return@detectTapGestures
                        }
                        var bestStation = -1
                        var bestStationDistance = hitPx * 1.2f
                        layout.stations.forEach { station ->
                            val distance = (centers[station.nodeId] - position).getDistance()
                            if (distance < bestStationDistance) {
                                bestStationDistance = distance
                                bestStation = station.index
                            }
                        }
                        if (bestStation >= 0) onSelectStation(bestStation)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (edge in layout.edges) {
                    val a = centers[edge.from]
                    val b = centers[edge.to]
                    drawLine(StoneGroove, a, b, strokeWidth = 13f)
                    drawLine(
                        StoneHighlight,
                        Offset(a.x, a.y - 2f),
                        Offset(b.x, b.y - 2f),
                        strokeWidth = 2.5f
                    )
                }
                for (entry in highlighted) {
                    val edge = layout.edgeOf(entry.key)
                    drawLine(
                        color = entry.value.copy(alpha = 0.8f),
                        start = centers[edge.from],
                        end = centers[edge.to],
                        strokeWidth = 7f
                    )
                }
                if (state.pulseStation >= 0 && pulseProgress > 0f) {
                    val route = layout.stations[state.pulseStation].routeNodes
                    val point = pathPoint(route.map { centers[it] }, pulseProgress)
                    if (point != null) {
                        drawCircle(LightGold, radius = 11f, center = point)
                        drawCircle(
                            LightGold.copy(alpha = 0.3f),
                            radius = 22f,
                            center = point
                        )
                    }
                }
                if (state.pilgrimActive && pilgrimProgress > 0f) {
                    val point = pathPoint(layout.pilgrimPath.map { centers[it] }, pilgrimProgress)
                    if (point != null) {
                        drawCircle(EchoTeal, radius = 12f, center = point)
                        drawCircle(
                            EchoTeal.copy(alpha = 0.35f),
                            radius = 26f,
                            center = point,
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }

            for (node in layout.nodes) {
                val center = centers[node.id]
                when {
                    node.id == layout.shrineA || node.id == layout.shrineB -> ShrineNode(
                        label = if (node.id == layout.shrineA) {
                            stringResource(R.string.shrine_a)
                        } else {
                            stringResource(R.string.shrine_b)
                        },
                        modifier = Modifier.nodeOffset(center, GameConfig.SHRINE_SIZE_DP, density)
                    )

                    stationNodes.containsKey(node.id) -> {
                        val station = stationNodes.getValue(node.id)
                        SteleNode(
                            index = station.index,
                            selected = state.selectedStation == station.index,
                            recorded = state.recordings.any { it.stationIndex == station.index },
                            flagged = state.disagreeing.contains(station.index),
                            modifier = Modifier.nodeOffset(center, GameConfig.NODE_SIZE_DP, density)
                        )
                    }

                    else -> Box(
                        modifier = Modifier
                            .nodeOffset(center, 14, density)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(StoneDot)
                    )
                }
            }

            layout.gates.forEachIndexed { index, gate ->
                GateNode(
                    weight = gate.weight,
                    marker = state.markers.getOrElse(index) { GateState.UNKNOWN },
                    revealed = state.revealedGate == index,
                    modifier = Modifier.nodeOffset(gateCenters[index], GameConfig.GATE_SIZE_DP, density)
                )
            }
        }
    }
}

private fun Modifier.nodeOffset(center: Offset, sizeDp: Int, density: androidx.compose.ui.unit.Density): Modifier {
    val half = with(density) { sizeDp.dp.toPx() } / 2f
    return this.offset {
        IntOffset((center.x - half).roundToInt(), (center.y - half).roundToInt())
    }
}

@Composable
private fun ShrineNode(label: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.sprite_4),
            contentDescription = stringResource(R.string.cd_shrine),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(GameConfig.SHRINE_SIZE_DP.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LightGold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset { IntOffset(0, 30) }
        )
    }
}

@Composable
private fun SteleNode(
    index: Int,
    selected: Boolean,
    recorded: Boolean,
    flagged: Boolean,
    modifier: Modifier = Modifier
) {
    val ring = when {
        flagged -> AlertRed
        selected -> EchoTeal
        recorded -> TempleGold
        else -> Color.Transparent
    }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "steleScale"
    )
    Box(
        modifier = modifier
            .size(GameConfig.NODE_SIZE_DP.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        if (ring != Color.Transparent) {
            Box(
                modifier = Modifier
                    .size(GameConfig.NODE_SIZE_DP.dp)
                    .clip(CircleShape)
                    .background(ring.copy(alpha = 0.16f))
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_stele),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size((GameConfig.NODE_SIZE_DP - 6).dp)
                .alpha(if (selected) 1f else 0.88f)
        )
        if (recorded) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(EchoTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.mark_done),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
private fun GateNode(
    weight: Int,
    marker: GateState,
    revealed: Boolean,
    modifier: Modifier = Modifier
) {
    val openLabel = stringResource(R.string.state_open)
    val sealedLabel = stringResource(R.string.state_sealed)
    val unmarkedLabel = stringResource(R.string.state_unmarked)
    val ring = when (marker) {
        GateState.OPEN -> TempleGold
        GateState.SEALED -> SealedGrey
        GateState.UNKNOWN -> SealedGrey.copy(alpha = 0.7f)
    }
    Box(
        modifier = modifier
            .size(GameConfig.GATE_SIZE_DP.dp)
            .semantics {
                stateDescription = when (marker) {
                    GateState.OPEN -> openLabel
                    GateState.SEALED -> sealedLabel
                    GateState.UNKNOWN -> unmarkedLabel
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(GameConfig.GATE_SIZE_DP.dp)
                .clip(CircleShape)
                .background(
                    if (marker == GateState.OPEN) {
                        TempleGold.copy(alpha = if (revealed) 0.34f else 0.22f)
                    } else {
                        Color.Black.copy(alpha = 0.45f)
                    }
                )
        )
        Image(
            painter = painterResource(
                if (marker == GateState.SEALED) R.drawable.sprite_3 else R.drawable.sprite_2
            ),
            contentDescription = stringResource(R.string.cd_gate, weight),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size((GameConfig.GATE_SIZE_DP - 8).dp)
                .alpha(if (marker == GateState.UNKNOWN) 0.42f else 1f)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(14, -10) }
                .size(20.dp)
                .clip(CircleShape)
                .background(StoneWarm),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (marker == GateState.UNKNOWN) {
                    stringResource(R.string.gate_unknown)
                } else {
                    weight.toString()
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (marker == GateState.UNKNOWN) TextMuted else LightGold
            )
        }
        Box(
            modifier = Modifier
                .size(GameConfig.GATE_SIZE_DP.dp)
                .border(2.dp, ring, CircleShape)
        )
    }
}

@Composable
private fun RecordingsStrip(state: GameUiState, onPromote: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = Color(0xF2141418),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        if (state.recordings.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.game_empty_strip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
            return@Surface
        }
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.compareFirst >= 0 && state.compareSecond >= 0) {
                item {
                    CompareCard(state = state)
                }
            }
            items(state.recordings) { recording ->
                TraceCard(
                    recording = recording,
                    state = state,
                    onPromote = onPromote
                )
            }
        }
    }
}

@Composable
private fun TraceCard(
    recording: EchoRecording,
    state: GameUiState,
    onPromote: (Int) -> Unit
) {
    val promoted = state.compareFirst == recording.stationIndex ||
        state.compareSecond == recording.stationIndex
    val flagged = state.disagreeing.contains(recording.stationIndex)
    val accent = when {
        flagged -> AlertRed
        state.compareSecond == recording.stationIndex -> TempleGold
        else -> EchoTeal
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (promoted) StoneWarm else Color(0xFF17171D),
        border = BorderStroke(if (promoted) 2.dp else 1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .width(118.dp)
            .height(124.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onPromote(recording.stationIndex) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.stele_label, recording.stationIndex + 1),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            BeatTrace(
                series = listOf(
                    TraceSeries(
                        routeBeats = recording.routeLength,
                        openWeights = recording.openWeights,
                        color = accent
                    )
                ),
                maxBeats = state.maxBeats,
                style = state.traceStyle,
                playheadBeat = if (state.playheadStation == recording.stationIndex) {
                    state.playheadBeat
                } else {
                    -1
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.trace_beats, recording.beats),
                style = MaterialTheme.typography.labelSmall,
                color = EchoTeal
            )
            Text(
                text = stringResource(R.string.trace_route, recording.routeLength),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = stringResource(R.string.trace_delta, recording.delta),
                style = MaterialTheme.typography.labelSmall,
                color = LightGold
            )
        }
    }
}

@Composable
private fun CompareCard(state: GameUiState) {
    val first = state.recordings.firstOrNull { it.stationIndex == state.compareFirst }
    val second = state.recordings.firstOrNull { it.stationIndex == state.compareSecond }
    if (first == null || second == null) return
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StoneWarm,
        border = BorderStroke(1.dp, LightGold.copy(alpha = 0.5f)),
        modifier = Modifier
            .width(186.dp)
            .height(124.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            BeatTrace(
                series = listOf(
                    TraceSeries(first.routeLength, first.openWeights, EchoTeal),
                    TraceSeries(second.routeLength, second.openWeights, TempleGold, 0.85f)
                ),
                maxBeats = state.maxBeats,
                style = state.traceStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.delta_difference,
                    abs(first.delta - second.delta)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = LightGold
            )
        }
    }
}

@Composable
private fun ControlsBlock(
    state: GameUiState,
    onDropPulse: () -> Unit,
    onVerify: () -> Unit,
    onOracle: () -> Unit
) {
    val chips = ArrayList<StatusChip>(3)
    if (state.seals > 0) {
        chips.add(StatusChip(stringResource(R.string.chip_seals, state.seals), LightGold))
    }
    if (state.charges > 0) {
        chips.add(
            StatusChip(
                text = stringResource(R.string.chip_pulses, state.charges),
                accent = EchoTeal,
                iconRes = R.drawable.sprite_5
            )
        )
    }
    if (state.resonance > 1f) {
        chips.add(
            StatusChip(
                text = stringResource(
                    R.string.chip_resonance,
                    ScoreFormat.multiplier(state.resonance)
                ),
                accent = TempleGold
            )
        )
    }
    val dropEnabled = state.selectedStation >= 0 &&
        state.charges > 0 &&
        !state.finished &&
        state.status != GameStatus.RECORDING &&
        state.recordings.none { it.stationIndex == state.selectedStation }

    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = Color(0xF21C1C24),
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ChipRow(chips = chips)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusText(state),
                style = MaterialTheme.typography.labelSmall,
                color = when (state.status) {
                    GameStatus.DISAGREE, GameStatus.UNMARKED -> AlertRed
                    else -> TextSecondary
                },
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    text = stringResource(R.string.drop_pulse),
                    onClick = onDropPulse,
                    enabled = dropEnabled,
                    height = 56,
                    accent = EchoTeal,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.go),
                    onClick = onVerify,
                    height = 56,
                    modifier = Modifier.weight(1f)
                )
            }
            if (state.charges > 0 && state.gatesMarked < state.gateCount) {
                TextButton(
                    onClick = onOracle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = stringResource(R.string.oracle_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun statusText(state: GameUiState): String = when (state.status) {
    GameStatus.DISAGREE -> stringResource(R.string.status_disagree)
    GameStatus.UNMARKED -> stringResource(R.string.status_unmarked)
    GameStatus.WALKING -> stringResource(R.string.status_walking)
    GameStatus.LISTENING, GameStatus.RECORDING -> stringResource(R.string.status_listening)
    GameStatus.IDLE -> stringResource(R.string.controls_caption)
}

private fun nodeCenters(
    layout: SiteLayout,
    widthPx: Float,
    heightPx: Float,
    padPx: Float
): List<Offset> {
    val spanX = (widthPx - 2f * padPx).coerceAtLeast(1f)
    val spanY = (heightPx - 2f * padPx).coerceAtLeast(1f)
    val stepX = if (layout.cols > 1) spanX / (layout.cols - 1) else 0f
    val stepY = if (layout.rows > 1) spanY / (layout.rows - 1) else 0f
    return layout.nodes.map { node ->
        Offset(padPx + node.col * stepX, padPx + node.row * stepY)
    }
}

private fun buildHighlight(
    layout: SiteLayout,
    selected: Int,
    first: Int,
    second: Int
): Map<Int, Color> {
    val result = LinkedHashMap<Int, Color>()
    if (first in layout.stations.indices) {
        layout.stations[first].routeEdges.forEach { result[it] = EchoTeal }
    }
    if (second in layout.stations.indices) {
        layout.stations[second].routeEdges.forEach { result[it] = TempleGold }
    }
    if (result.isEmpty() && selected in layout.stations.indices) {
        layout.stations[selected].routeEdges.forEach { result[it] = EchoTeal }
    }
    return result
}

private fun pathPoint(points: List<Offset>, progress: Float): Offset? {
    if (points.size < 2) return points.firstOrNull()
    val segments = points.size - 1
    val scaled = (progress.coerceIn(0f, 1f) * segments)
    val index = scaled.toInt().coerceAtMost(segments - 1)
    val local = scaled - index
    val a = points[index]
    val b = points[index + 1]
    return Offset(a.x + (b.x - a.x) * local, a.y + (b.y - a.y) * local)
}
