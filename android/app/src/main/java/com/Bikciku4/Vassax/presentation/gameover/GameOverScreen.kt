package com.Bikciku4.Vassax.presentation.gameover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.AlertRed
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.OnGoldLabel
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import com.Bikciku4.Vassax.core.ui.PrimaryButton
import com.Bikciku4.Vassax.core.ui.SecondaryButton
import com.Bikciku4.Vassax.core.ui.StoneCard
import com.Bikciku4.Vassax.core.util.ScoreFormat
import com.Bikciku4.Vassax.domain.model.RoundResult

@Composable
fun GameOverScreen(
    round: RoundResult,
    onReplay: () -> Unit,
    onNextSite: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(round) {
        gameOverViewModel.bind(round)
    }

    GameOverContent(
        state = state,
        onReplay = onReplay,
        onNextSite = onNextSite,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    state: GameOverUiState,
    onReplay: () -> Unit,
    onNextSite: () -> Unit,
    onMenu: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        entered = true
    }
    val emblemScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.4f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "emblemScale"
    )
    val total by animateIntAsState(
        targetValue = if (entered) state.total else 0,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "total"
    )

    val backdrop = if (state.solved) {
        listOf(Color(0xF00B0B0F), Color(0xF21E1A14), Color(0xF5241B0D))
    } else {
        listOf(Color(0xF00B0B0F), Color(0xF21A1416), Color(0xF52A1416))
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
                .background(Brush.verticalGradient(backdrop))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier.size(170.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    if (state.solved) TempleGold.copy(alpha = 0.24f)
                                    else AlertRed.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = stringResource(R.string.cd_medallion),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(118.dp)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(state.titleRes),
                style = MaterialTheme.typography.displaySmall,
                color = if (state.solved) LightGold else AlertRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(state.subtitleRes),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            StoneCard(modifier = Modifier.fillMaxWidth()) {
                for (row in state.rows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(row.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = row.value,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(TempleGold.copy(alpha = 0.55f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.score_total),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = ScoreFormat.grouped(total),
                        style = MaterialTheme.typography.displaySmall,
                        color = LightGold
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (state.isNewBest) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TempleGold
                ) {
                    Text(
                        text = stringResource(R.string.new_best),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGoldLabel,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            } else if (state.best > 0) {
                Text(
                    text = stringResource(R.string.best_value, ScoreFormat.grouped(state.best)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (state.solved && state.hasNextSite) {
                PrimaryButton(
                    text = stringResource(R.string.next_site),
                    onClick = onNextSite,
                    height = 58,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.play_again),
                    onClick = onReplay,
                    height = 52,
                    accent = LightGold,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = if (state.solved) {
                        stringResource(R.string.play_again)
                    } else {
                        stringResource(R.string.try_again)
                    },
                    onClick = onReplay,
                    iconRes = R.drawable.ic_play,
                    height = 58,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.menu),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
