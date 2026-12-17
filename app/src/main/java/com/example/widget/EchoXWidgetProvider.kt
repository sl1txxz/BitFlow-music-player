package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.SonoraApplication
import com.example.data.local.SongEntity
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.extractAlbumArtPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class EchoXWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                for (widgetId in appWidgetIds) {
                    val options = appWidgetManager.getAppWidgetOptions(widgetId)
                    renderAndPushWidget(context, appWidgetManager, widgetId, options)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                renderAndPushWidget(context, appWidgetManager, appWidgetId, newOptions)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_PLAY_PAUSE -> {
                val pendingResult = goAsync()
                scope.launch(Dispatchers.Main.immediate) {
                    try {
                        val app = context.applicationContext as? SonoraApplication ?: return@launch
                        val controller = app.playbackController
                        val songs = if (controller.state.value.queue.isEmpty()) {
                            kotlinx.coroutines.withContext(Dispatchers.IO) {
                                app.musicRepository.getAllSongsSnapshot()
                            }
                        } else {
                            emptyList()
                        }
                        controller.toggleOrStartFromWidget(songs)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_SKIP_NEXT -> {
                val pendingResult = goAsync()
                scope.launch(Dispatchers.Main.immediate) {
                    try {
                        val app = context.applicationContext as? SonoraApplication ?: return@launch
                        val controller = app.playbackController
                        val songs = if (controller.state.value.queue.isEmpty()) {
                            kotlinx.coroutines.withContext(Dispatchers.IO) {
                                app.musicRepository.getAllSongsSnapshot()
                            }
                        } else {
                            emptyList()
                        }
                        controller.skipNextOrStartFromWidget(songs)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.echoexpressive.music.app.action.WIDGET_TOGGLE_PLAY_PAUSE"
        const val ACTION_SKIP_NEXT = "com.echoexpressive.music.app.action.WIDGET_SKIP_NEXT"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun updateAllWidgets(
            context: Context,
            song: SongEntity? = null,
            isPlaying: Boolean? = null
        ) {
            val appWidgetManager = runCatching { AppWidgetManager.getInstance(context) }.getOrNull() ?: return
            val componentName = ComponentName(context, EchoXWidgetProvider::class.java)
            val widgetIds = runCatching { appWidgetManager.getAppWidgetIds(componentName) }.getOrNull() ?: return
            if (widgetIds.isEmpty()) return

            scope.launch {
                for (widgetId in widgetIds) {
                    val options = runCatching { appWidgetManager.getAppWidgetOptions(widgetId) }.getOrNull()
                    renderAndPushWidget(
                        context = context,
                        appWidgetManager = appWidgetManager,
                        appWidgetId = widgetId,
                        options = options,
                        overrideSong = song,
                        overridePlaying = isPlaying
                    )
                }
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = runCatching { AppWidgetManager.getInstance(context) }.getOrNull() ?: return false
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, EchoXWidgetProvider::class.java)
            return runCatching {
                appWidgetManager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
        }

        private suspend fun renderAndPushWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            options: Bundle?,
            overrideSong: SongEntity? = null,
            overridePlaying: Boolean? = null
        ) {
            val app = context.applicationContext as? SonoraApplication
            val playbackState = app?.playbackController?.state?.value
            val resolvedSong = overrideSong
                ?: playbackState?.currentSong
                ?: runCatching { app?.musicRepository?.getAllSongsSnapshot()?.firstOrNull() }.getOrNull()
            val resolvedPlaying = overridePlaying ?: playbackState?.isPlaying ?: false

            val palette: AlbumArtPalette? = resolvedSong?.artUri?.let { uri ->
                extractAlbumArtPalette(context, uri)
            }

            val density = context.resources.displayMetrics.density.coerceAtLeast(1.5f)
            val widthDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 320)
                ?.takeIf { it > 0 } ?: 320
            val heightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 148)
                ?.takeIf { it > 0 } ?: 148
            val widthPx = (widthDp * density).toInt().coerceIn(420, 860)
            val heightPx = (heightDp * density).toInt().coerceIn(190, 420)

            val bitmaps = EchoXWidgetRenderer.render(
                context = context,
                title = resolvedSong?.title ?: "ECHOX\nREADY",
                artist = resolvedSong?.artist ?: "Tap to open music",
                isPlaying = resolvedPlaying,
                palette = palette,
                targetWidthPx = widthPx,
                targetHeightPx = heightPx
            )

            val views = RemoteViews(context.packageName, R.layout.widget_echox_player).apply {
                setImageViewBitmap(R.id.widget_bg_image, bitmaps.background)
                setImageViewBitmap(R.id.widget_left_card, bitmaps.leftCard)
                setImageViewBitmap(R.id.widget_play_pause_card, bitmaps.playPauseCard)
                setImageViewBitmap(R.id.widget_next_card, bitmaps.nextCard)

                setContentDescription(
                    R.id.widget_left_card,
                    resolvedSong?.let { "${it.title} by ${it.artist}" } ?: "Open EchoX"
                )
                setContentDescription(
                    R.id.widget_play_pause_card,
                    if (resolvedPlaying) "Pause" else "Play"
                )
                setContentDescription(R.id.widget_next_card, "Next track")

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    100,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_left_card, openAppIntent)

                val playPauseIntent = PendingIntent.getBroadcast(
                    context,
                    101,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_TOGGLE_PLAY_PAUSE
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_play_pause_card, playPauseIntent)

                val nextIntent = PendingIntent.getBroadcast(
                    context,
                    102,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_SKIP_NEXT
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_next_card, nextIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
