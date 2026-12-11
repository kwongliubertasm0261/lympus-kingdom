package com.Bikciku4.Vassax.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.util.ScoreFormat
import com.Bikciku4.Vassax.domain.model.RoundOutcome
import com.Bikciku4.Vassax.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ScoreRow(val labelRes: Int, val value: String)

data class GameOverUiState(
    val solved: Boolean = false,
    val titleRes: Int = R.string.result_solved_title,
    val subtitleRes: Int = R.string.result_solved_sub,
    val rows: List<ScoreRow> = emptyList(),
    val total: Int = 0,
    val best: Int = 0,
    val isNewBest: Boolean = false,
    val hasNextSite: Boolean = false
)

class GameOverViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun bind(result: RoundResult) {
        val breakdown = result.breakdown
        val rows = ArrayList<ScoreRow>(5)
        if (breakdown.base > 0) {
            rows.add(ScoreRow(R.string.score_site, ScoreFormat.grouped(breakdown.base)))
        }
        if (breakdown.timeBonus > 0) {
            rows.add(ScoreRow(R.string.score_time, ScoreFormat.grouped(breakdown.timeBonus)))
        }
        if (breakdown.chargeBonus > 0) {
            rows.add(ScoreRow(R.string.score_pulses, ScoreFormat.grouped(breakdown.chargeBonus)))
        }
        if (breakdown.sealBonus > 0) {
            rows.add(ScoreRow(R.string.score_seals, ScoreFormat.grouped(breakdown.sealBonus)))
        }
        if (breakdown.multiplier > 1f) {
            rows.add(ScoreRow(R.string.score_resonance, ScoreFormat.multiplier(breakdown.multiplier)))
        }
        _state.value = GameOverUiState(
            solved = result.outcome == RoundOutcome.SOLVED,
            titleRes = when (result.outcome) {
                RoundOutcome.SOLVED -> R.string.result_solved_title
                RoundOutcome.RIDGE_SHIFTED -> R.string.result_ridge_title
                RoundOutcome.SEALS_SPENT -> R.string.result_seals_title
            },
            subtitleRes = when (result.outcome) {
                RoundOutcome.SOLVED -> R.string.result_solved_sub
                RoundOutcome.RIDGE_SHIFTED -> R.string.result_ridge_sub
                RoundOutcome.SEALS_SPENT -> R.string.result_seals_sub
            },
            rows = rows,
            total = breakdown.total,
            best = result.best,
            isNewBest = result.isNewBest,
            hasNextSite = result.hasNextSite
        )
    }
}
