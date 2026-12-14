package com.example.player

import android.app.PendingIntent
import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ProviderInfo
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSourceBitmapLoader
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CacheBitmapLoader
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val sessionContext = buildMediaSessionContext(this)
        mediaSession = MediaSession.Builder(sessionContext, player)
            .setBitmapLoader(CacheBitmapLoader(DataSourceBitmapLoader.Builder(this).build()))
            .setSessionActivity(sessionActivityIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    internal companion object {
        private const val CAR_CONNECTION_AUTHORITY = "androidx.car.app.connection"
        private const val CAR_CONNECTION_COLUMN = "CarConnectionState"

        internal fun buildMediaSessionContext(base: Context): Context {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return base

            val hasCarConnectionProvider = runCatching {
                base.packageManager.resolveContentProvider(CAR_CONNECTION_AUTHORITY, 0) != null
            }.getOrDefault(false)
            if (hasCarConnectionProvider) return base

            val appContext = base.applicationContext ?: base
            val realResolver = appContext.contentResolver
            val proxyProvider = CarConnectionFallbackProvider(realResolver).apply {
                attachInfo(
                    appContext,
                    ProviderInfo().apply {
                        authority = "$CAR_CONNECTION_AUTHORITY;settings;media"
                        packageName = appContext.packageName
                        name = CarConnectionFallbackProvider::class.java.name
                        exported = false
                    }
                )
            }
            val wrappedResolver = ContentResolver.wrap(proxyProvider)
            return object : ContextWrapper(appContext) {
                override fun getApplicationContext(): Context = this
                override fun getContentResolver(): ContentResolver = wrappedResolver
            }
        }
    }

    internal class CarConnectionFallbackProvider(
        private val realResolver: ContentResolver
    ) : ContentProvider() {

        override fun onCreate(): Boolean = true

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?
        ): Cursor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) {
                return MatrixCursor(arrayOf(CAR_CONNECTION_COLUMN))
            }
            return runCatching {
                realResolver.query(uri, projection, selection, selectionArgs, sortOrder)
            }.getOrNull()
        }

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            queryArgs: Bundle?,
            cancellationSignal: CancellationSignal?
        ): Cursor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) {
                return MatrixCursor(arrayOf(CAR_CONNECTION_COLUMN))
            }
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching {
                    realResolver.query(uri, projection, queryArgs, cancellationSignal)
                }.getOrNull()
            } else {
                super.query(uri, projection, queryArgs, cancellationSignal)
            }
        }

        override fun call(authority: String, method: String, arg: String?, extras: Bundle?): Bundle? {
            if (authority == CAR_CONNECTION_AUTHORITY) return null
            val targetUri = Uri.Builder().scheme(ContentResolver.SCHEME_CONTENT).authority(authority).build()
            return runCatching {
                realResolver.call(targetUri, method, arg, extras)
            }.getOrNull()
        }

        override fun call(method: String, arg: String?, extras: Bundle?): Bundle? = null

        override fun getType(uri: Uri): String? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return runCatching { realResolver.getType(uri) }.getOrNull()
        }

        override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openAssetFileDescriptor(uri, mode)
        }

        override fun openAssetFile(
            uri: Uri,
            mode: String,
            signal: CancellationSignal?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openAssetFileDescriptor(uri, mode, signal)
        }

        override fun openTypedAssetFile(
            uri: Uri,
            mimeTypeFilter: String,
            opts: Bundle?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openTypedAssetFileDescriptor(uri, mimeTypeFilter, opts)
        }

        override fun openTypedAssetFile(
            uri: Uri,
            mimeTypeFilter: String,
            opts: Bundle?,
            signal: CancellationSignal?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openTypedAssetFileDescriptor(uri, mimeTypeFilter, opts, signal)
        }

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openFileDescriptor(uri, mode)
        }

        override fun openFile(
            uri: Uri,
            mode: String,
            signal: CancellationSignal?
        ): ParcelFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openFileDescriptor(uri, mode, signal)
        }

        override fun insert(uri: Uri, values: ContentValues?): Uri? = null

        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            selectionArgs: Array<out String>?
        ): Int = 0
    }
}
