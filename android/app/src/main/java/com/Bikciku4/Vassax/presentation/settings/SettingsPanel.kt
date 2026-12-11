package com.Bikciku4.Vassax.presentation.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.AlertRed
import com.Bikciku4.Vassax.core.theme.EchoTeal
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.LockedBorder
import com.Bikciku4.Vassax.core.theme.OnGoldLabel
import com.Bikciku4.Vassax.core.theme.StoneRaised
import com.Bikciku4.Vassax.core.theme.StoneWarm
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import com.Bikciku4.Vassax.core.ui.ScreenHeader
import com.Bikciku4.Vassax.core.ui.SecondaryButton
import com.Bikciku4.Vassax.core.ui.StoneCard
import com.Bikciku4.Vassax.domain.model.TraceStyle
import com.Bikciku4.Vassax.domain.model.TremorPressure
import com.Bikciku4.Vassax.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onBack: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        settingsViewModel.onEnter()
    }

    val onLabel = stringResource(R.string.state_on)
    val offLabel = stringResource(R.string.state_off)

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
                            Color(0xF21A1620),
                            Color(0xF5120F16)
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
                title = stringResource(R.string.settings),
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.setting_audio),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                        Switch(
                            checked = state.audioEchoes,
                            onCheckedChange = settingsViewModel::onToggleAudio,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnGoldLabel,
                                checkedTrackColor = TempleGold,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = StoneRaised
                            ),
                            modifier = Modifier.semantics {
                                stateDescription = if (state.audioEchoes) onLabel else offLabel
                            }
                        )
                    }
                }
                StoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.setting_trace),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SegmentChip(
                            label = stringResource(R.string.trace_bars),
                            selected = state.traceStyle == TraceStyle.BARS,
                            accent = EchoTeal,
                            onClick = { settingsViewModel.onTraceStyle(TraceStyle.BARS) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentChip(
                            label = stringResource(R.string.trace_wave),
                            selected = state.traceStyle == TraceStyle.WAVE,
                            accent = EchoTeal,
                            onClick = { settingsViewModel.onTraceStyle(TraceStyle.WAVE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                StoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.setting_tremor),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SegmentChip(
                            label = stringResource(R.string.tremor_tense),
                            selected = state.tremorPressure == TremorPressure.TENSE,
                            accent = TempleGold,
                            onClick = { settingsViewModel.onTremorPressure(TremorPressure.TENSE) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentChip(
                            label = stringResource(R.string.tremor_calm),
                            selected = state.tremorPressure == TremorPressure.CALM,
                            accent = TempleGold,
                            onClick = { settingsViewModel.onTremorPressure(TremorPressure.CALM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedButton(
                    onClick = settingsViewModel::onAskReset,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reset_progress),
                        style = MaterialTheme.typography.titleSmall,
                        color = AlertRed
                    )
                }
                if (state.cleared) {
                    Text(
                        text = stringResource(R.string.progress_cleared),
                        style = MaterialTheme.typography.labelSmall,
                        color = LightGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(62.dp)
                )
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
        if (state.resetDialog) {
            ConfirmResetDialog(
                onConfirm = settingsViewModel::onConfirmReset,
                onCancel = settingsViewModel::onCancelReset
            )
        }
    }
}

@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) StoneWarm else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else LockedBorder
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else TextMuted
            )
        }
    }
}
