package com.example

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.audio.WaveformRepository
import com.example.data.local.SonoraDatabase
import com.example.data.lyrics.LyricsRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.MusicRepository
import com.example.data.sync.DeviceMusicScanner
import com.example.player.PlaybackController

class SonoraApplication : Application(), ImageLoaderFactory {

    lateinit var database: SonoraDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var musicRepository: MusicRepository
        private set

    lateinit var lyricsRepository: LyricsRepository
        private set

    lateinit var waveformRepository: WaveformRepository
        private set

    lateinit var playbackController: PlaybackController
        private set

    override fun onCreate() {
        super.onCreate()
        runCatching {
            java.util.logging.Logger.getLogger("org.jaudiotagger").level = java.util.logging.Level.OFF
        }
        database = SonoraDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        val scanner = DeviceMusicScanner(this)
        musicRepository = MusicRepository(
            dao = database.musicDao(),
            scanner = scanner,
            preferencesRepository = preferencesRepository
        )
        lyricsRepository = LyricsRepository(database.musicDao())
        waveformRepository = WaveformRepository(this, database.musicDao())
        playbackController = PlaybackController(this, musicRepository)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(64L * 1024L * 1024L)
                    .build()
            }
            .allowHardware(true)
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}
