package com.example

import android.app.Application
import com.example.audio.QuranAudioPlayer
import com.example.data.local.NoorDatabase
import com.example.data.local.NoorPreferencesDataStore
import com.example.data.repository.NoorRepository
import com.example.notifications.NoorNotificationHelper
import com.example.notifications.NoorReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoorApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: NoorDatabase by lazy { NoorDatabase.getInstance(this) }
    val prefsDataStore: NoorPreferencesDataStore by lazy { NoorPreferencesDataStore(this) }
    val repository: NoorRepository by lazy { NoorRepository(database, prefsDataStore) }
    val audioPlayer: QuranAudioPlayer by lazy { QuranAudioPlayer() }

    override fun onCreate() {
        super.onCreate()
        NoorNotificationHelper.ensureChannels(this)
        appScope.launch {
            repository.ensureSeeded()
            val settings = prefsDataStore.settingsFlow.first()
            NoorReminderScheduler.scheduleSmartReminders(
                context = this@NoorApplication,
                enabled = settings.notificationsEnabled,
                intervalMinutes = settings.dhikrIntervalMinutes,
                morningEveningEnabled = settings.morningEveningAdhkarAlert,
                wirdEnabled = settings.dailyWirdAlertEnabled
            )
        }
    }
}
