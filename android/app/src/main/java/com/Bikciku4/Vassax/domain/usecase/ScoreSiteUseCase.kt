package com.Bikciku4.Vassax.domain.usecase

import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.domain.model.ScoreBreakdown
import kotlin.math.roundToInt

class ScoreSiteUseCase {

    operator fun invoke(
        remainingMs: Long,
        timeBonusEnabled: Boolean,
        charges: Int,
        seals: Int,
        multiplier: Float
    ): ScoreBreakdown {
        val seconds = (remainingMs / 1000L).toInt().coerceAtLeast(0)
        val timeBonus = if (timeBonusEnabled) seconds * GameConfig.SCORE_PER_SECOND else 0
        val chargeBonus = charges.coerceAtLeast(0) * GameConfig.SCORE_PER_CHARGE
        val sealBonus = seals.coerceAtLeast(0) * GameConfig.SCORE_PER_SEAL
        val siteScore = GameConfig.SCORE_BASE + timeBonus + chargeBonus + sealBonus
        return ScoreBreakdown(
            base = GameConfig.SCORE_BASE,
            timeBonus = timeBonus,
            chargeBonus = chargeBonus,
            sealBonus = sealBonus,
            multiplier = multiplier,
            total = (siteScore * multiplier).roundToInt()
        )
    }
}
