package com.Bikciku4.Vassax.core.di

import android.content.Context
import com.Bikciku4.Vassax.data.audio.ToneGeneratorPulsePlayer
import com.Bikciku4.Vassax.data.local.AppPreferences
import com.Bikciku4.Vassax.data.repository.ProgressRepositoryImpl
import com.Bikciku4.Vassax.data.repository.SettingsRepositoryImpl

object ServiceLocator {

    private var factoryRef: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factoryRef != null) return
        val preferences = AppPreferences(context.applicationContext)
        factoryRef = AppViewModelFactory(
            progressRepository = ProgressRepositoryImpl(preferences),
            settingsRepository = SettingsRepositoryImpl(preferences),
            pulsePlayer = ToneGeneratorPulsePlayer()
        )
    }

    val factory: AppViewModelFactory
        get() = checkNotNull(factoryRef)
}
