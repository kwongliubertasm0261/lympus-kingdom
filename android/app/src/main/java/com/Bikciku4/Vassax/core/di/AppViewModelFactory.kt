package com.Bikciku4.Vassax.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.Bikciku4.Vassax.domain.audio.PulsePlayer
import com.Bikciku4.Vassax.domain.repository.ProgressRepository
import com.Bikciku4.Vassax.domain.repository.SettingsRepository
import com.Bikciku4.Vassax.domain.usecase.GenerateSiteUseCase
import com.Bikciku4.Vassax.domain.usecase.MeasureEchoUseCase
import com.Bikciku4.Vassax.domain.usecase.ScoreSiteUseCase
import com.Bikciku4.Vassax.domain.usecase.VerifyRouteUseCase
import com.Bikciku4.Vassax.presentation.app.AppViewModel
import com.Bikciku4.Vassax.presentation.game.GameViewModel
import com.Bikciku4.Vassax.presentation.gameover.GameOverViewModel
import com.Bikciku4.Vassax.presentation.menu.MenuViewModel
import com.Bikciku4.Vassax.presentation.rules.RulesViewModel
import com.Bikciku4.Vassax.presentation.settings.SettingsViewModel
import com.Bikciku4.Vassax.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val pulsePlayer: PulsePlayer
) : ViewModelProvider.Factory {

    private val generateSite = GenerateSiteUseCase()
    private val measureEcho = MeasureEchoUseCase()
    private val verifyRoute = VerifyRouteUseCase()
    private val scoreSite = ScoreSiteUseCase()

    override fun <T : ViewModel> create(modelClass: Class<T>): T = build(modelClass)

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        build(modelClass)

    @Suppress("UNCHECKED_CAST")
    private fun <T : ViewModel> build(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository)

            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progressRepository = progressRepository,
                settingsRepository = settingsRepository,
                pulsePlayer = pulsePlayer,
                generateSite = generateSite,
                measureEcho = measureEcho,
                verifyRoute = verifyRoute,
                scoreSite = scoreSite
            )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel()
            modelClass.isAssignableFrom(RulesViewModel::class.java) ->
                RulesViewModel(settingsRepository)

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository, progressRepository)

            else -> AppViewModel()
        }
        return created as T
    }
}
