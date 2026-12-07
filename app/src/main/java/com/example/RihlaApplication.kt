package com.example

import android.app.Application
import com.example.audio.OfflineAudioEngine
import com.example.data.local.RihlaDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.ProgressRepository

class RihlaApplication : Application() {
    val database: RihlaDatabase by lazy { RihlaDatabase.getInstance(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val curriculumRepository: CurriculumRepository by lazy { CurriculumRepository(this) }
    val progressRepository: ProgressRepository by lazy { ProgressRepository(database.rihlaDao()) }
    val audioEngine: OfflineAudioEngine by lazy { OfflineAudioEngine(this) }

    override fun onTerminate() {
        super.onTerminate()
        audioEngine.release()
    }
}
