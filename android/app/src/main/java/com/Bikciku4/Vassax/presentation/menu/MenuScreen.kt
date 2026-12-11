package com.Bikciku4.Vassax.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.EchoTeal
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.LockedBorder
import com.Bikciku4.Vassax.core.theme.LockedFill
import com.Bikciku4.Vassax.core.theme.LockedText
import com.Bikciku4.Vassax.core.theme.StoneRaised
import com.Bikciku4.Vassax.core.theme.StoneWarm
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import com.Bikciku4.Vassax.core.ui.PrimaryButton
import com.Bikciku4.Vassax.core.ui.SecondaryButton
import com.Bikciku4.Vassax.core.ui.StatCard
import com.Bikciku4.Vassax.core.util.ScoreFormat

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.onEnter()
    }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        onSettings = onSettings,
        onSelectSite = menuViewModel::onSelectSite
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onSelectSite: (Int) -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }
    val sheetOffset by animateFloatAsState(
        targetValue = if (revealed) 0f else 36f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "sheetOffset"
    )
    val heroAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "heroAlpha"
    )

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
                            Color(0x3D0B0B0F),
                            Color(0x8A0B0B0F),
                            Color(0xE6131019),
                            Color(0xF21C1C24)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.40f)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(220.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(TempleGold.copy(alpha = 0.16f), Color.Transparent)
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = stringResource(R.string.cd_shrine),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(118.dp)
                        .graphicsLayer { alpha = heroAlpha }
                )
            }
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color(0xF21C1C24),
                border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.22f)),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.60f)
                    .graphicsLayer { translationY = sheetOffset }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(LightGold.copy(alpha = 0.30f))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.menu_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = LightGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.menu_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    StatsBlock(state = state)
                    Spacer(modifier = Modifier.height(16.dp))
                    SiteStrip(
                        highestSite = state.highestSite,
                        selectedSite = state.selectedSite,
                        onSelectSite = onSelectSite
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = stringResource(R.string.play),
                        onClick = { onPlay(state.selectedSite) },
                        iconRes = R.drawable.ic_play,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(
                            text = stringResource(R.string.game_rules),
                            onClick = onRules,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.settings),
                            onClick = onSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private data class StatEntry(
    val label: String,
    val value: String,
    val accent: Color,
    val raw: Int
)

@Composable
private fun StatsBlock(state: MenuUiState) {
    val bestLabel = stringResource(R.string.stat_best_echo)
    val clearedLabel = stringResource(R.string.stat_sites_cleared)
    val gatesLabel = stringResource(R.string.stat_gates_read)
    val visible = ArrayList<StatEntry>(3)
    if (state.bestScore > 0) {
        visible.add(
            StatEntry(bestLabel, ScoreFormat.grouped(state.bestScore), LightGold, state.bestScore)
        )
    }
    if (state.sitesCleared > 0) {
        visible.add(
            StatEntry(clearedLabel, state.sitesCleared.toString(), TempleGold, state.sitesCleared)
        )
    }
    if (state.gatesRead > 0) {
        visible.add(
            StatEntry(gatesLabel, state.gatesRead.toString(), EchoTeal, state.gatesRead)
        )
    }
    if (visible.size < 2) {
        Text(
            text = stringResource(R.string.menu_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (item in visible) {
            StatCard(
                label = item.label,
                value = item.value,
                accent = item.accent,
                rawValue = item.raw,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SiteStrip(
    highestSite: Int,
    selectedSite: Int,
    onSelectSite: (Int) -> Unit
) {
    val lockedLabel = stringResource(R.string.state_locked)
    val selectedLabel = stringResource(R.string.state_selected)
    val readyLabel = stringResource(R.string.state_ready)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (column in 0 until 4) {
                    val index = row * 4 + column
                    if (index >= GameConfig.SITE_COUNT) continue
                    val unlocked = index <= highestSite
                    val chosen = index == selectedSite
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            !unlocked -> LockedFill
                            chosen -> StoneWarm
                            else -> StoneRaised
                        },
                        border = BorderStroke(
                            width = if (chosen && unlocked) 2.dp else 1.dp,
                            color = when {
                                !unlocked -> LockedBorder
                                chosen -> LightGold
                                else -> TempleGold.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .semantics {
                                stateDescription = when {
                                    !unlocked -> lockedLabel
                                    chosen -> selectedLabel
                                    else -> readyLabel
                                }
                            }
                            .let { base ->
                                if (unlocked) {
                                    base.clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectSite(index) }
                                } else {
                                    base
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!unlocked) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_lock),
                                    contentDescription = null,
                                    tint = LockedText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = stringResource(R.string.site_chip, index + 1),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) LightGold else LockedText
                            )
                        }
                    }
                }
            }
        }
    }
}
