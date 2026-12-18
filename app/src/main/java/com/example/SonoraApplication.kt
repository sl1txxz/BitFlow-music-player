package com.example

import android.app.Application
import com.example.data.local.SonoraDatabase
import com.example.data.lyrics.FirebaseLyricsTranslator
import com.example.data.lyrics.LyricsRepository
import com.example.data.lyrics.LyricsTranslator
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.MusicRepository
import com.example.data.sync.DeviceMusicScanner
import com.example.player.PlaybackController

class SonoraApplication : Application() {

    lateinit var database: SonoraDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var musicRepository: MusicRepository
        private set

    lateinit var lyricsRepository: LyricsRepository
        private set

    lateinit var lyricsTranslator: LyricsTranslator
        private set

    lateinit var playbackController: PlaybackController
        private set

    override fun onCreate() {
        super.onCreate()
        database = SonoraDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        val scanner = DeviceMusicScanner(this)
        musicRepository = MusicRepository(
            dao = database.musicDao(),
            scanner = scanner,
            prefsRepository = preferencesRepository
        )
        lyricsRepository = LyricsRepository(database.musicDao())
        lyricsTranslator = FirebaseLyricsTranslator()
        playbackController = PlaybackController(
            context = this,
            repository = musicRepository
        )
    }
}
