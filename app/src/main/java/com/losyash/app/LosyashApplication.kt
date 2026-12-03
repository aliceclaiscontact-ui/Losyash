package com.losyash.app

import android.app.Application
import com.losyash.app.data.LosyashDatabase
import com.losyash.app.data.LosyashRepository
import com.losyash.app.data.SettingsStore

class LosyashApplication : Application() {
    val database by lazy { LosyashDatabase.get(this) }
    val repository by lazy { LosyashRepository(database) }
    val settingsStore by lazy { SettingsStore(this) }
}
