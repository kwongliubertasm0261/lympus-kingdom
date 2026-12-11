package com.Bikciku4.Vassax.core.navigation

import com.Bikciku4.Vassax.domain.model.RoundResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val siteIndex: Int, val attempt: Int) : Screen
    data class Result(val round: RoundResult) : Screen
    data object Rules : Screen
    data object Settings : Screen
}
