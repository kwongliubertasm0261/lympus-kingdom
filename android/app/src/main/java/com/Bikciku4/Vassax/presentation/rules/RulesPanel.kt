package com.Bikciku4.Vassax.presentation.rules

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.EchoTeal
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import com.Bikciku4.Vassax.core.ui.BeatTrace
import com.Bikciku4.Vassax.core.ui.ScreenHeader
import com.Bikciku4.Vassax.core.ui.SecondaryButton
import com.Bikciku4.Vassax.core.ui.StoneCard
import com.Bikciku4.Vassax.core.ui.TraceSeries
import com.Bikciku4.Vassax.data.sample.RuleCard
import com.Bikciku4.Vassax.data.sample.SampleData

@Composable
fun RulesPanel(onBack: () -> Unit) {
    val rulesViewModel: RulesViewModel = viewModel(factory = ServiceLocator.factory)
    val state by rulesViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        rulesViewModel.onEnter()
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
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE60B0B0F),
                            Color(0xF2141418),
                            Color(0xF50E1118)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.game_rules),
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SampleData.ruleCards) { card ->
                    RuleRow(card = card)
                }
                item {
                    StoneCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.rules_example_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = LightGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.rules_example_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                item {
                    StoneCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.rules_legend_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = LightGold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BeatTrace(
                            series = listOf(
                                TraceSeries(
                                    routeBeats = 4,
                                    openWeights = listOf(7),
                                    color = EchoTeal
                                )
                            ),
                            maxBeats = 14,
                            style = state.traceStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.legend_route),
                            style = MaterialTheme.typography.labelSmall,
                            color = EchoTeal
                        )
                        Text(
                            text = stringResource(R.string.legend_gate),
                            style = MaterialTheme.typography.labelSmall,
                            color = TempleGold
                        )
                        Text(
                            text = stringResource(R.string.legend_return),
                            style = MaterialTheme.typography.labelSmall,
                            color = LightGold
                        )
                    }
                }
            }
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onBack,
                height = 56,
                accent = LightGold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RuleRow(card: RuleCard) {
    StoneCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(card.spriteRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(card.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = LightGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(card.bodyRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }
    }
}
