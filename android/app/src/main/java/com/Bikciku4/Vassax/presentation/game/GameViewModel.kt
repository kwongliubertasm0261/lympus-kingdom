package com.Bikciku4.Vassax.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.data.sample.SampleData
import com.Bikciku4.Vassax.domain.audio.BeatKind
import com.Bikciku4.Vassax.domain.audio.PulsePlayer
import com.Bikciku4.Vassax.domain.model.GateState
import com.Bikciku4.Vassax.domain.model.RoundOutcome
import com.Bikciku4.Vassax.domain.model.RoundResult
import com.Bikciku4.Vassax.domain.model.TremorPressure
import com.Bikciku4.Vassax.domain.repository.ProgressRepository
import com.Bikciku4.Vassax.domain.repository.SettingsRepository
import com.Bikciku4.Vassax.domain.usecase.GenerateSiteUseCase
import com.Bikciku4.Vassax.domain.usecase.MeasureEchoUseCase
import com.Bikciku4.Vassax.domain.usecase.ScoreSiteUseCase
import com.Bikciku4.Vassax.domain.usecase.VerifyRouteUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface GameEvent {
    data class RoundFinished(val result: RoundResult) : GameEvent
}

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val pulsePlayer: PulsePlayer,
    private val generateSite: GenerateSiteUseCase,
    private val measureEcho: MeasureEchoUseCase,
    private val verifyRoute: VerifyRouteUseCase,
    private val scoreSite: ScoreSiteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var tremorJob: Job? = null
    private var playbackJob: Job? = null
    private var resolveJob: Job? = null
    private var loadedSite = -1
    private var loadedAttempt = -1
    private var audioEnabled = true
    private var attemptNumber = 0
    private var sealLost = false

    fun enter(siteIndex: Int, attempt: Int) {
        if (loadedSite != siteIndex || loadedAttempt != attempt) {
            prepareSite(siteIndex, attempt)
        } else if (!_state.value.finished && !_state.value.pauseDialog) {
            runTremor()
        }
    }

    fun pause() {
        tremorJob?.cancel()
        tremorJob = null
    }

    fun openPause() {
        if (_state.value.finished) return
        pause()
        _state.update { it.copy(pauseDialog = true) }
    }

    fun closePause() {
        _state.update { it.copy(pauseDialog = false) }
        if (!_state.value.finished) runTremor()
    }

    fun onSelectStation(index: Int) {
        val current = _state.value
        if (current.finished || current.pauseDialog) return
        _state.update {
            it.copy(
                selectedStation = index,
                status = GameStatus.LISTENING,
                disagreeing = emptySet()
            )
        }
    }

    fun onCycleGate(index: Int) {
        val current = _state.value
        if (current.finished || current.pauseDialog) return
        if (index !in current.markers.indices) return
        val next = when (current.markers[index]) {
            GateState.UNKNOWN -> GateState.OPEN
            GateState.OPEN -> GateState.SEALED
            GateState.SEALED -> GateState.UNKNOWN
        }
        val updated = current.markers.toMutableList()
        updated[index] = next
        _state.update {
            it.copy(
                markers = updated,
                disagreeing = emptySet(),
                revealedGate = index,
                status = if (it.status == GameStatus.LISTENING) it.status else GameStatus.IDLE
            )
        }
    }

    fun onDropPulse() {
        val current = _state.value
        val layout = current.layout ?: return
        if (current.finished || current.pauseDialog) return
        if (current.status == GameStatus.RECORDING) return
        val station = current.selectedStation
        if (station < 0 || current.charges <= 0) return
        if (current.recordings.any { it.stationIndex == station }) return

        val recording = measureEcho(layout, station)
        val travel = (layout.stations[station].routeLength * GameConfig.PULSE_SEGMENT_MS).toInt()
        _state.update {
            it.copy(
                charges = it.charges - 1,
                pulseStation = station,
                pulseDurationMs = travel,
                status = GameStatus.RECORDING
            )
        }
        progressRepository.recordGatesRead(layout.stations[station].gateIndices.size)

        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            delay(travel.toLong())
            _state.update {
                it.copy(
                    pulseStation = -1,
                    recordings = it.recordings + recording,
                    playheadStation = station,
                    playheadBeat = 0
                )
            }
            var beat = 1
            while (beat <= recording.beats + 1) {
                delay(GameConfig.BEAT_MS)
                _state.update { it.copy(playheadBeat = beat) }
                if (audioEnabled) {
                    val kind = when {
                        beat > recording.beats -> BeatKind.RETURN
                        beat > recording.routeLength -> BeatKind.GATE
                        else -> BeatKind.ROUTE
                    }
                    pulsePlayer.beat(kind)
                }
                beat += 1
            }
            _state.update {
                it.copy(
                    playheadStation = -1,
                    playheadBeat = -1,
                    status = GameStatus.LISTENING
                )
            }
        }
    }

    fun onPromoteTrace(stationIndex: Int) {
        val current = _state.value
        if (current.finished || current.pauseDialog) return
        when (stationIndex) {
            current.compareFirst -> _state.update {
                it.copy(compareFirst = it.compareSecond, compareSecond = -1)
            }

            current.compareSecond -> _state.update { it.copy(compareSecond = -1) }
            else -> _state.update {
                if (it.compareFirst < 0) {
                    it.copy(compareFirst = stationIndex)
                } else {
                    it.copy(compareSecond = stationIndex)
                }
            }
        }
    }

    fun onOracleHint() {
        val current = _state.value
        val layout = current.layout ?: return
        if (current.finished || current.pauseDialog || current.charges <= 0) return
        val target = current.markers.indices.firstOrNull {
            current.markers[it] == GateState.UNKNOWN
        } ?: return
        val updated = current.markers.toMutableList()
        updated[target] = if (layout.gates[target].open) GateState.OPEN else GateState.SEALED
        _state.update {
            it.copy(
                markers = updated,
                charges = it.charges - 1,
                revealedGate = target,
                disagreeing = emptySet()
            )
        }
    }

    fun onVerify() {
        val current = _state.value
        val layout = current.layout ?: return
        if (current.finished || current.pauseDialog) return
        if (current.status == GameStatus.WALKING) return

        val outcome = verifyRoute(layout, current.markers, current.recordings)
        if (outcome.correct) {
            val walkMs = (layout.pilgrimPath.size * GameConfig.PULSE_SEGMENT_MS).toInt()
            _state.update {
                it.copy(
                    status = GameStatus.WALKING,
                    pilgrimActive = true,
                    pilgrimDurationMs = walkMs
                )
            }
            resolveJob?.cancel()
            resolveJob = viewModelScope.launch {
                delay(walkMs.toLong() + 260L)
                finishRound(RoundOutcome.SOLVED)
            }
            return
        }

        sealLost = true
        _state.update {
            it.copy(
                seals = it.seals - 1,
                shakeTick = it.shakeTick + 1,
                disagreeing = outcome.disagreeing,
                resonance = 1f,
                status = if (outcome.hasUnmarked) GameStatus.UNMARKED else GameStatus.DISAGREE
            )
        }
        resolveJob?.cancel()
        resolveJob = viewModelScope.launch {
            delay(GameConfig.FLASH_MS)
            if (_state.value.seals <= 0) {
                finishRound(RoundOutcome.SEALS_SPENT)
            } else {
                _state.update {
                    it.copy(disagreeing = emptySet(), status = GameStatus.IDLE)
                }
            }
        }
    }

    override fun onCleared() {
        tremorJob?.cancel()
        playbackJob?.cancel()
        resolveJob?.cancel()
        pulsePlayer.release()
        super.onCleared()
    }

    private fun prepareSite(siteIndex: Int, attempt: Int) {
        tremorJob?.cancel()
        tremorJob = null
        playbackJob?.cancel()
        resolveJob?.cancel()
        loadedSite = siteIndex
        loadedAttempt = attempt
        attemptNumber = attempt
        sealLost = false

        val spec = SampleData.siteAt(siteIndex)
        val settings = settingsRepository.load()
        val progress = progressRepository.load()
        audioEnabled = settings.audioEchoes
        val total = if (settings.tremorPressure == TremorPressure.TENSE) {
            GameConfig.TREMOR_TENSE_MS
        } else {
            GameConfig.TREMOR_CALM_MS
        }
        val layout = generateSite(spec, attempt)
        _state.value = GameUiState(
            siteIndex = siteIndex,
            siteNameRes = spec.nameRes,
            layout = layout,
            markers = List(layout.gates.size) { GateState.UNKNOWN },
            charges = spec.charges,
            seals = GameConfig.STABILITY_SEALS,
            remainingMs = total,
            totalMs = total,
            traceStyle = settings.traceStyle,
            resonance = progress.resonance,
            status = GameStatus.IDLE
        )
        runTremor()
    }

    private fun runTremor() {
        if (tremorJob != null) return
        tremorJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TREMOR_TICK_MS)
                val current = _state.value
                if (current.finished || current.pauseDialog) continue
                val left = current.remainingMs - GameConfig.TREMOR_TICK_MS
                if (left <= 0L) {
                    _state.update { it.copy(remainingMs = 0L) }
                    finishRound(RoundOutcome.RIDGE_SHIFTED)
                    return@launch
                }
                _state.update { it.copy(remainingMs = left) }
            }
        }
    }

    private fun finishRound(outcome: RoundOutcome) {
        val current = _state.value
        if (current.finished) return
        tremorJob?.cancel()
        tremorJob = null
        playbackJob?.cancel()
        _state.update { it.copy(finished = true, pilgrimActive = false) }

        val solved = outcome == RoundOutcome.SOLVED
        val settings = settingsRepository.load()
        val breakdown = scoreSite(
            remainingMs = current.remainingMs,
            timeBonusEnabled = settings.tremorPressure == TremorPressure.TENSE,
            charges = current.charges,
            seals = current.seals,
            multiplier = current.resonance
        )
        val before = progressRepository.load()
        val nextResonance = if (solved && !sealLost) {
            (current.resonance + GameConfig.RESONANCE_STEP).coerceAtMost(GameConfig.RESONANCE_CAP)
        } else {
            1f
        }
        val awarded = if (solved) breakdown.total else 0
        progressRepository.recordRun(current.siteIndex, solved, awarded, nextResonance)
        val result = RoundResult(
            outcome = outcome,
            siteIndex = current.siteIndex,
            attempt = attemptNumber,
            breakdown = breakdown,
            isNewBest = solved && breakdown.total > before.bestScore,
            best = maxOf(before.bestScore, awarded),
            hasNextSite = solved && current.siteIndex + 1 < GameConfig.SITE_COUNT
        )
        loadedSite = -1
        loadedAttempt = -1
        viewModelScope.launch {
            eventChannel.send(GameEvent.RoundFinished(result))
        }
    }
}
