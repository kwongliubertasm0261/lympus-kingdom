package com.Bikciku4.Vassax.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.navigation.Screen
import com.Bikciku4.Vassax.core.theme.BasaltBlack
import com.Bikciku4.Vassax.presentation.game.GameScreen
import com.Bikciku4.Vassax.presentation.gameover.GameOverScreen
import com.Bikciku4.Vassax.presentation.menu.MenuScreen
import com.Bikciku4.Vassax.presentation.rules.RulesPanel
import com.Bikciku4.Vassax.presentation.settings.SettingsPanel
import com.Bikciku4.Vassax.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) { appViewModel.back() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBlack)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(420)) + scaleIn(initialScale = 0.96f, animationSpec = tween(420)))
                    .togetherWith(fadeOut(tween(260)))
            },
            label = "screen"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.navigate(Screen.Menu) }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { site -> appViewModel.navigate(Screen.Game(site, 0)) },
                    onRules = { appViewModel.navigate(Screen.Rules) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    siteIndex = current.siteIndex,
                    attempt = current.attempt,
                    onMenu = { appViewModel.toMenu() },
                    onRules = { appViewModel.navigate(Screen.Rules) },
                    onResult = { result -> appViewModel.replaceTop(Screen.Result(result)) }
                )

                is Screen.Result -> GameOverScreen(
                    round = current.round,
                    onReplay = {
                        appViewModel.replaceTop(
                            Screen.Game(current.round.siteIndex, current.round.attempt + 1)
                        )
                    },
                    onNextSite = {
                        appViewModel.replaceTop(
                            Screen.Game(current.round.siteIndex + 1, 0)
                        )
                    },
                    onMenu = { appViewModel.toMenu() }
                )

                is Screen.Rules -> RulesPanel(onBack = { appViewModel.back() })

                is Screen.Settings -> SettingsPanel(onBack = { appViewModel.back() })
            }
        }
    }
}
