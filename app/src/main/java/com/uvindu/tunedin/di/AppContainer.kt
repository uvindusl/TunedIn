package com.uvindu.tunedin.di

import android.content.Context
import com.uvindu.tunedin.audio.router.DeviceRouter
import com.uvindu.tunedin.data.db.DatabaseSeeder
import com.uvindu.tunedin.data.db.TunedInUserDatabase
import com.uvindu.tunedin.data.prefs.SettingsDataStore
import com.uvindu.tunedin.data.repository.DeviceBindingRepository
import com.uvindu.tunedin.data.repository.IemRepository
import com.uvindu.tunedin.data.repository.PresetRepository
import com.uvindu.tunedin.data.repository.TargetRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: TunedInUserDatabase by lazy {
        TunedInUserDatabase.getInstance(appContext)
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(appContext)
    }

    val iemRepository: IemRepository by lazy {
        IemRepository(database.iemDao())
    }

    val targetRepository: TargetRepository by lazy {
        TargetRepository(database.targetDao())
    }

    val presetRepository: PresetRepository by lazy {
        PresetRepository(database.presetDao())
    }

    val deviceBindingRepository: DeviceBindingRepository by lazy {
        DeviceBindingRepository(database.deviceBindingDao())
    }

    val deviceRouter: DeviceRouter by lazy {
        DeviceRouter(appContext)
    }

    val databaseSeeder: DatabaseSeeder by lazy {
        DatabaseSeeder(
            iemRepository = iemRepository,
            targetRepository = targetRepository,
            presetRepository = presetRepository,
        )
    }
}
