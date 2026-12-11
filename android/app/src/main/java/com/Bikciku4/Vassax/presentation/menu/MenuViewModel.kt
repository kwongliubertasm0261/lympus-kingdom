package com.Bikciku4.Vassax.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bikciku4.Vassax.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun onEnter() {
        reload()
    }

    fun onSelectSite(index: Int) {
        viewModelScope.launch {
            progressRepository.selectSite(index)
            _state.update { it.copy(selectedSite = index) }
        }
    }

    private fun reload() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            _state.update {
                it.copy(
                    bestScore = progress.bestScore,
                    sitesCleared = progress.sitesCleared,
                    gatesRead = progress.gatesRead,
                    highestSite = progress.highestSite,
                    selectedSite = progress.selectedSite
                )
            }
        }
    }
}
