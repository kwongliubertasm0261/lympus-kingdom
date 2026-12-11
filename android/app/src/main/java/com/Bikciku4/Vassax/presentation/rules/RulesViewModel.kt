package com.Bikciku4.Vassax.presentation.rules

import androidx.lifecycle.ViewModel
import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RulesUiState(val traceStyle: TraceStyle = TraceStyle.BARS)

class RulesViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RulesUiState())
    val state: StateFlow<RulesUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun onEnter() {
        reload()
    }

    private fun reload() {
        _state.value = RulesUiState(settingsRepository.load().traceStyle)
    }
}
