package com.Bikciku4.Vassax.presentation.menu

data class MenuUiState(
    val bestScore: Int = 0,
    val sitesCleared: Int = 0,
    val gatesRead: Int = 0,
    val highestSite: Int = 0,
    val selectedSite: Int = 0
)
