package com.Bikciku4.Vassax.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.model.TremorPressure
import com.Bikciku4.Vassax.domain.repository.ProgressRepository
import com.Bikciku4.Vassax.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun onEnter() {
        reload()
    }

    fun onToggleAudio(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAudioEchoes(enabled)
            _state.update { it.copy(audioEchoes = enabled) }
        }
    }

    fun onTraceStyle(style: TraceStyle) {
        viewModelScope.launch {
            settingsRepository.setTraceStyle(style)
            _state.update { it.copy(traceStyle = style) }
        }
    }

    fun onTremorPressure(pressure: TremorPressure) {
        viewModelScope.launch {
            settingsRepository.setTremorPressure(pressure)
            _state.update { it.copy(tremorPressure = pressure) }
        }
    }

    fun onAskReset() {
        _state.update { it.copy(resetDialog = true) }
    }

    fun onCancelReset() {
        _state.update { it.copy(resetDialog = false) }
    }

    fun onConfirmReset() {
        viewModelScope.launch {
            progressRepository.clear()
            _state.update { it.copy(resetDialog = false, cleared = true) }
        }
    }

    private fun reload() {
        val settings = settingsRepository.load()
        _state.update {
            it.copy(
                audioEchoes = settings.audioEchoes,
                traceStyle = settings.traceStyle,
                tremorPressure = settings.tremorPressure
            )
        }
    }
}
