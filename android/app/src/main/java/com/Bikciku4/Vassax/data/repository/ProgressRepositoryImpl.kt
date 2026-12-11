package com.Bikciku4.Vassax.data.repository

import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.data.local.AppPreferences
import com.Bikciku4.Vassax.domain.model.Progress
import com.Bikciku4.Vassax.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val prefs: AppPreferences) : ProgressRepository {

    override fun load(): Progress = Progress(
        bestScore = prefs.bestScore,
        sitesCleared = prefs.sitesCleared,
        gatesRead = prefs.gatesRead,
        highestSite = prefs.highestSite,
        selectedSite = prefs.selectedSite.coerceIn(0, prefs.highestSite),
        resonance = prefs.resonance
    )

    override fun selectSite(index: Int) {
        prefs.selectedSite = index.coerceIn(0, prefs.highestSite)
    }

    override fun recordGatesRead(count: Int) {
        prefs.gatesRead = prefs.gatesRead + count
    }

    override fun recordRun(
        siteIndex: Int,
        solved: Boolean,
        total: Int,
        resonance: Float
    ): Progress {
        if (total > prefs.bestScore) prefs.bestScore = total
        prefs.resonance = resonance
        if (solved) {
            prefs.sitesCleared = prefs.sitesCleared + 1
            val next = (siteIndex + 1).coerceAtMost(GameConfig.SITE_COUNT - 1)
            if (next > prefs.highestSite) prefs.highestSite = next
        }
        return load()
    }

    override fun clear() {
        prefs.clearProgress()
    }
}
