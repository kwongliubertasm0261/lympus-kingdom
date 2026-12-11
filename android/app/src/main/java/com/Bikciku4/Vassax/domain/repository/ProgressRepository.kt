package com.Bikciku4.Vassax.domain.repository

import com.Bikciku4.Vassax.domain.model.Progress

interface ProgressRepository {
    fun load(): Progress
    fun selectSite(index: Int)
    fun recordGatesRead(count: Int)
    fun recordRun(siteIndex: Int, solved: Boolean, total: Int, resonance: Float): Progress
    fun clear()
}
