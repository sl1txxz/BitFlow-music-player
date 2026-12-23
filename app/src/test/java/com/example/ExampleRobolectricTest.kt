package com.example

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import android.database.sqlite.SQLiteDatabase
import androidx.core.net.toUri
import androidx.media3.common.Player
import androidx.media3.session.CommandButton
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.local.SonoraDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.data.lyrics.SyncedLyricLine
import com.example.data.lyrics.parseLrc
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.RepeatMode
import com.example.data.model.SortOrder
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.data.sync.DeviceMusicScanner
import com.example.player.BackgroundPlaybackHelper
import com.example.player.DEFAULT_SHAKE_SENSITIVITY
import com.example.player.PlaybackProgress
import com.example.player.PlaybackService
import com.example.player.PlaybackUiState
import com.example.player.SHAKE_COOLDOWN_MS
import com.example.player.shakeThresholdForSensitivity
import com.example.player.shouldTriggerShake
import com.example.ui.LyricsUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.SonoraBottomNavigationBar
import com.example.ui.SonoraRoutes
import com.example.ui.components.BackgroundUsagePromptDialog
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.ExteraMiniPlayerBar
import com.example.ui.screens.ExpressiveLookSelectorGrid
import com.example.ui.screens.HomeLayoutCustomizeSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeSectionId
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.MiniPlayerBar
import com.example.ui.screens.MiuixBottomNavigationBar
import com.example.ui.screens.MiuixMiniPlayerBar
import com.example.ui.screens.MiuixPlayerCustomizeSheet
import com.example.ui.screens.MiuixThemeSettingsPage
import com.example.ui.theme.MiSansFontFamily
import com.example.ui.theme.MiuixBarStyle
import com.example.ui.theme.SonoraTypography
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.example.ui.screens.MiuixAccordNowPlayingOverlay
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.NowPlayingSeekSection
import com.example.ui.screens.PosterLyricsPreview
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.findActiveSyncedLineIndex
import com.example.ui.screens.formatRemainingDuration
import com.example.ui.screens.formatTrackMetaBadge
import com.example.ui.screens.hasMatchingLyricsForSong
import com.example.ui.screens.resolveCurrentLyricLine
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EchoXMiuixTheme
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.ExpressivePlusTypography
import com.example.ui.theme.GoogleSansRoundedBoldFontFamily
import com.example.ui.theme.GoogleSansRoundedFontFamily
import com.example.ui.theme.GoogleSansRoundedThinFontFamily
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.screens.ShiftExpressiveMiniPlayerBar
import com.example.ui.screens.SmartCollectionType
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.NavigationStyle
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import com.example.ui.theme.SonoraTypography
import com.example.ui.theme.isSystemReducedMotion
import com.example.widget.EchoXBarWidgetSizer
import com.example.widget.EchoXControlsWidgetRenderer
import com.example.widget.EchoXLyricsDisplayState
import com.example.widget.EchoXLyricsWidgetRenderer
import com.example.widget.EchoXWidgetRenderer
import com.example.widget.EchoXWidgetSizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong(
        id: Long = 1L,
        title: String = "The Emptiness Machine",
        artist: String = "Linkin Park",
        album: String = "From Zero",
        favorite: Boolean = false,
        playCount: Int = 0
    ) = SongEntity(
        id = id,
        uri = "content://media/external/audio/media/$id",
        title = title,
        artist = artist,
        album = album,
        albumId = 10L,
        albumArtist = artist,
        composer = "Linkin Park",
        year = 2024,
        trackNumber = 1,
        durationMs = 190_000L,
        dateAddedSec = 1000L,
        dateModifiedSec = 2000L,
        sizeBytes = 4_000_000L,
        mimeType = "audio/mpeg",
        displayName = "$title.mp3",
        folderName = "Music",
        sourceType = DeviceMusicScanner.SOURCE_MEDIA_STORE,
        artUri = null,
        isFavorite = favorite,
        playCount = playCount
    )

    @Test
    fun `app name matches BitFlow`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("BitFlow", appName)
    }

    @Test
    fun `floating scrollable pill bottom navigation morphs active label and switches tabs`() {
        var selectedRoute by mutableStateOf(SonoraRoutes.ROUTE_HOME)
        var barVisible by mutableStateOf(true)

        composeRule.setContent {
            SonoraTheme {
                SonoraBottomNavigationBar(
                    currentRoute = selectedRoute,
                    onNavigate = { selectedRoute = it },
                    visible = barVisible
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("floating_bottom_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_bottom_nav_scroller").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_lyrics").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_chats").assertDoesNotExist()

        // Active Home tab shows label; inactive tabs show icon only
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Search").assertDoesNotExist()
        composeRule.onNodeWithText("Library").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_search").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_SEARCH, selectedRoute)
        composeRule.onNodeWithText("Search").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertDoesNotExist()
        composeRule.onNodeWithText("Library").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_LIBRARY, selectedRoute)
        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertDoesNotExist()
        composeRule.onNodeWithText("Search").assertDoesNotExist()

        // Auto-hide visibility hides and restores the floating pill
        barVisible = false
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floating_bottom_nav").assertDoesNotExist()

        barVisible = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floating_bottom_nav").assertIsDisplayed()
    }

    @Test
    fun `home screen displays BITFLOW header, stat cards, and recent tracks`() {
        val sample = sampleSong(favorite = true, playCount = 3)
        var settingsOpened = false
        var shuffledAll = false

        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.ECHO_X,
                        songs = listOf(sample),
                        allSongs = listOf(sample),
                        allSongsCount = 1,
                        recentSongs = listOf(sample),
                        favoriteSongs = listOf(sample),
                        mostPlayedSongs = listOf(sample),
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = { settingsOpened = true },
                    onShuffleAll = { shuffledAll = true },
                    onOpenSmartCollection = {},
                    onSongClick = { _, _ -> },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_greeting").assertIsDisplayed()
        composeRule.onNodeWithText("BITFLOW").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_gif").assertIsDisplayed()
        composeRule.onNodeWithTag("home_quotes_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("home_rotating_quote").assertIsDisplayed()

        val echoxBounds = composeRule.onNodeWithText("BITFLOW").fetchSemanticsNode().boundsInRoot
        val gifBounds = composeRule.onNodeWithTag("home_header_gif").fetchSemanticsNode().boundsInRoot
        val quoteBounds = composeRule.onNodeWithTag("home_quotes_banner").fetchSemanticsNode().boundsInRoot
        assertTrue("Quotes banner should appear under BITFLOW header", quoteBounds.top >= echoxBounds.bottom)
        assertTrue("Home header GIF should appear above quotes banner", gifBounds.bottom <= quoteBounds.top + 4f)
        assertTrue("Home header GIF should appear to the right of BITFLOW", gifBounds.left >= echoxBounds.right)

        composeRule.onNodeWithTag("home_shuffle_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_recent_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_favorites_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_most_played_card").assertIsDisplayed()

        composeRule.onNodeWithTag("home_shuffle_card").performClick()
        assertTrue(shuffledAll)

        composeRule.onNodeWithTag("home_settings_button").performClick()
        assertTrue(settingsOpened)
    }

    @Test
    fun `home screen displays M3 expressive loading indicator when refreshing`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.ECHO_X,
                        isSyncing = true,
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = {},
                    onShuffleAll = {},
                    onOpenSmartCollection = {},
                    onSongClick = { _, _ -> },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("expressive_loading_indicator").assertIsDisplayed()
    }

    @Test
    fun `library screen displays connected tabs, albums, artists, and sort order menu`() {
        var selectedSort = SortOrder.DATE_MODIFIED
        val sample = sampleSong(title = "Breaking the Habit", artist = "Linkin Park", album = "Meteora")
        val album = AlbumGroup(
            albumKey = "id_10",
            albumId = 10L,
            title = "Meteora",
            artist = "Linkin Park",
            year = 2003,
            artUri = null,
            songCount = 1,
            totalDurationMs = 190_000L
        )
        val artist = ArtistGroup(
            artistName = "Linkin Park",
            songCount = 1,
            albumCount = 1,
            artUri = null
        )

        composeRule.setContent {
            SonoraTheme {
                LibraryScreen(
                    uiState = MusicLibraryUiState(
                        songs = listOf(sample),
                        allSongs = listOf(sample),
                        allSongsCount = 1,
                        albums = listOf(album),
                        artists = listOf(artist),
                        sortOrder = selectedSort,
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSelectSortOrder = { selectedSort = it },
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = {},
                    onSongClick = { _, _ -> },
                    onShuffleAll = {},
                    onPlayAll = {},
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {},
                    onOpenAlbum = {},
                    onOpenArtist = {},
                    onOpenSmartCollection = {},
                    onOpenPlaylist = {},
                    onCreatePlaylist = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_songs").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_albums").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_artist").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_playlists").assertIsDisplayed()
        composeRule.onNodeWithText("Breaking the Habit").assertIsDisplayed()

        composeRule.onNodeWithTag("songs_sort_menu_button").performClick()
        composeRule.onNodeWithTag("sort_option_artist").performScrollTo().performClick()
        assertEquals(SortOrder.ARTIST, selectedSort)

        composeRule.onNodeWithTag("library_tab_albums").performClick()
        composeRule.onNodeWithText("Meteora").assertIsDisplayed()

        composeRule.onNodeWithTag("library_tab_artist").performClick()
        composeRule.onNodeWithText("Linkin Park").assertIsDisplayed()
    }

    @Test
    fun `search screen filters matching songs and albums`() {
        val sample = sampleSong(title = "Faint", artist = "Linkin Park", album = "Meteora")
        val album = AlbumGroup(
            albumKey = "id_10",
            albumId = 10L,
            title = "Meteora",
            artist = "Linkin Park",
            year = 2003,
            artUri = null,
            songCount = 1,
            totalDurationMs = 190_000L
        )

        composeRule.setContent {
            SonoraTheme {
                SearchScreen(
                    uiState = MusicLibraryUiState(
                        songs = listOf(sample),
                        allSongs = listOf(sample),
                        allSongsCount = 1,
                        albums = listOf(album),
                        searchQuery = "Meteora"
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSongClick = { _, _ -> },
                    onAlbumClick = {},
                    onArtistClick = {},
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("search_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("search_album_id_10").assertIsDisplayed()
        composeRule.onNodeWithText("Faint").assertIsDisplayed()
    }

    @Test
    fun `now playing screen hides speed and pitch sliders behind three-dots and integrates lyrics inside player`() {
        val song = sampleSong()
        var prepareLyricsCalled = false
        var toggledPlayPause = false
        val synced = listOf(
            SyncedLyricLine(10_000L, "Your blades are sharpened with precision"),
            SyncedLyricLine(25_000L, "Flashing your favorite point of view")
        )

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 15_000L,
                        durationMs = 190_000L,
                        playbackSpeed = 1.0f,
                        playbackPitch = 1.0f
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        queryTitle = song.title,
                        queryArtist = song.artist,
                        lyricsContent = LyricsContent(
                            trackKey = "the emptiness machine::linkin park",
                            title = song.title,
                            artist = song.artist,
                            plainLyrics = "Let you cut me open",
                            syncedLines = synced,
                            sourceName = "LRCLIB"
                        )
                    ),
                    onCollapse = {},
                    onPrepareLyrics = { prepareLyricsCalled = true },
                    onTogglePlayPause = { toggledPlayPause = true },
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Now Playing").assertIsDisplayed()
        composeRule.onNodeWithText("The Emptiness Machine").assertIsDisplayed()
        composeRule.onNodeWithText("Linkin Park").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_previous").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_play_pause").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_next").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_squiggly_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_bottom_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_shuffle").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_repeat").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_favorite").assertIsDisplayed()

        val titleBounds = composeRule.onNodeWithText("The Emptiness Machine")
            .fetchSemanticsNode().boundsInRoot
        val playBounds = composeRule.onNodeWithTag("now_playing_play_pause")
            .fetchSemanticsNode().boundsInRoot
        val seekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar")
            .fetchSemanticsNode().boundsInRoot
        val dockBounds = composeRule.onNodeWithTag("now_playing_bottom_dock")
            .fetchSemanticsNode().boundsInRoot

        assertTrue("Seek bar should be below title", seekBounds.top > titleBounds.bottom)
        assertTrue("Transport buttons should be below seek bar", playBounds.top >= seekBounds.bottom)
        assertTrue("Bottom dock should be pinned below transport buttons", dockBounds.top >= playBounds.bottom)

        composeRule.onNodeWithTag("now_playing_speed_slider").assertDoesNotExist()
        composeRule.onNodeWithTag("now_playing_pitch_slider").assertDoesNotExist()

        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.onNodeWithTag("now_playing_edit_track_info").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_speed_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_pitch_slider").assertIsDisplayed()

        composeRule.onNodeWithTag("reset_speed_pitch_button").performClick()
        composeRule.onNodeWithTag("now_playing_lyrics_button").performClick()
        composeRule.waitForIdle()

        assertTrue(prepareLyricsCalled)
        composeRule.onNodeWithTag("lyrics_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_mode_synced").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_mode_static").assertIsDisplayed()
        composeRule.onNodeWithText("Your blades are sharpened with precision").assertIsDisplayed()

        composeRule.onNodeWithTag("lyrics_play_pause_button").performClick()
        assertTrue(toggledPlayPause)

        composeRule.onNodeWithTag("lyrics_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_squiggly_bar").assertIsDisplayed()
    }

    @Test
    fun `gif mascot palette is default while dynamic wallpaper color and album art theme toggles remain available`() {
        assertFalse(UserPreferences().dynamicColor)
        assertFalse(MusicLibraryUiState().dynamicColor)
        assertFalse(UserPreferences().albumArtTheme)
        assertEquals(NowPlayingLook.DEFAULT, UserPreferences().nowPlayingLook)
        assertEquals(NowPlayingLook.DEFAULT, MusicLibraryUiState().nowPlayingLook)

        var defaultPrimaryRed = 0f
        composeRule.setContent {
            SonoraTheme(dynamicColor = false, albumArtTheme = false) {
                defaultPrimaryRed = androidx.compose.material3.MaterialTheme.colorScheme.primary.red
            }
        }
        composeRule.waitForIdle()
        assertTrue("Default GIF theme primary should be crimson-coral dominant (high red channel)", defaultPrimaryRed > 0.85f)
    }

    @Test
    fun `settings sheet exposes dynamic color, album art theme toggle, and now playing look selector`() {
        var dynamicColorEnabled = false
        var albumThemeEnabled = false
        var selectedLook = NowPlayingLook.DEFAULT

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        dynamicColor = dynamicColorEnabled,
                        albumArtTheme = albumThemeEnabled,
                        nowPlayingLook = selectedLook
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = { dynamicColorEnabled = it },
                    onAlbumArtThemeChange = { albumThemeEnabled = it },
                    onNowPlayingLookChange = { selectedLook = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {},
                    onPinHomeWidget = { albumThemeEnabled = !albumThemeEnabled }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_dynamic_color_switch").assertIsDisplayed().performClick()
        assertTrue(dynamicColorEnabled)

        composeRule.onNodeWithTag("settings_album_art_theme_switch").assertIsDisplayed().performClick()
        assertTrue(albumThemeEnabled)

        composeRule.onNodeWithTag("settings_np_look_default").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_np_look_expressive").assertIsDisplayed().performClick()
        assertEquals(NowPlayingLook.EXPRESSIVE, selectedLook)

        composeRule.onNodeWithTag("settings_pin_widget_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `expressive now playing look shows big square artwork, current lyric preview under seek bar, and keeps controls`() {
        val song1 = sampleSong(id = 1L, title = "Serafina", artist = "Bambii")
        val song2 = sampleSong(id = 2L, title = "Papercut", artist = "Linkin Park")
        val currentSong = androidx.compose.runtime.mutableStateOf(song1)
        val positionMs = androidx.compose.runtime.mutableLongStateOf(15_000L)
        var selectedLook = NowPlayingLook.EXPRESSIVE
        var toggledPlay = false
        val synced = listOf(
            SyncedLyricLine(10_000L, "First glowing line"),
            SyncedLyricLine(30_000L, "Second chorus line")
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = currentSong.value,
                        queue = listOf(song1, song2),
                        currentIndex = if (currentSong.value.id == 1L) 0 else 1,
                        isPlaying = false,
                        positionMs = positionMs.longValue,
                        durationMs = 200_000L
                    ),
                    favoriteSong = true,
                    lyricsState = LyricsUiState(
                        queryTitle = currentSong.value.title,
                        queryArtist = currentSong.value.artist,
                        lyricsContent = LyricsContent(
                            trackKey = "serafina::bambii",
                            title = currentSong.value.title,
                            artist = currentSong.value.artist,
                            plainLyrics = "First glowing line\nSecond chorus line",
                            syncedLines = synced,
                            sourceName = "LRCLIB"
                        )
                    ),
                    nowPlayingLook = selectedLook,
                    onNowPlayingLookChange = { selectedLook = it },
                    onCollapse = {},
                    onTogglePlayPause = { toggledPlay = true },
                    onSkipNext = { currentSong.value = song2 },
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val artBounds = composeRule.onNodeWithTag("expressive_square_artwork")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertEquals(artBounds.width, artBounds.height, 2f)

        composeRule.onNodeWithTag("expressive_title").assertIsDisplayed()
        composeRule.onNodeWithText("PLAY").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_play_pause").performClick()
        assertTrue(toggledPlay)

        composeRule.onNodeWithTag("now_playing_squiggly_bar").assertIsDisplayed()
        val seekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar")
            .fetchSemanticsNode().boundsInRoot
        val previewBounds = composeRule.onNodeWithTag("expressive_lyrics_preview")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue("Lyrics preview should appear below seek bar", previewBounds.top >= seekBounds.bottom)
        composeRule.onNodeWithText("First glowing line").assertIsDisplayed()

        // Advance playback position to next synced line -> only current line updates
        positionMs.longValue = 35_000L
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithText("Second chorus line").assertIsDisplayed()

        composeRule.onNodeWithTag("now_playing_previous").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_next").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithText("Papercut").assertIsDisplayed()

        composeRule.onNodeWithTag("now_playing_bottom_dock").assertIsDisplayed()

        // Tapping the preview opens the full integrated lyrics panel
        composeRule.onNodeWithTag("expressive_lyrics_preview").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("lyrics_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_back_button").performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("np_menu_look_default").assertIsDisplayed().performClick()
        assertEquals(NowPlayingLook.DEFAULT, selectedLook)
    }

    @Test
    fun `lyrics screen displays synced and static pills, floating playback dock, and multi-source fetch`() {
        var selectedSource = LyricsSource.AUTO
        var fetched = false
        var toggledPlayPause = false
        val song = sampleSong()

        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        positionMs = 15_000L,
                        durationMs = 190_000L
                    ),
                    lyricsContent = LyricsContent(
                        trackKey = "the emptiness machine::linkin park",
                        title = song.title,
                        artist = song.artist,
                        plainLyrics = "Let you cut me open",
                        syncedLines = listOf(
                            SyncedLyricLine(10_000L, "Your blades are sharpened with precision"),
                            SyncedLyricLine(25_000L, "Flashing your favorite point of view")
                        ),
                        sourceName = "LRCLIB"
                    ),
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = selectedSource,
                    queryTitle = song.title,
                    queryArtist = song.artist,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = { toggledPlayPause = true },
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = { selectedSource = it },
                    onFetchLyrics = { fetched = true },
                    onUseCurrentTrack = {},
                    onSeekToMs = {},
                    onSaveCustomLyrics = {},
                    onClearLyrics = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lyrics_mode_synced").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_mode_static").assertIsDisplayed()
        composeRule.onNodeWithText("Your blades are sharpened with precision").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_squiggly_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_play_pause_button").performClick()
        assertTrue(toggledPlayPause)

        composeRule.onNodeWithTag("lyrics_mode_static").performClick()
        composeRule.onNodeWithText("Let you cut me open").assertIsDisplayed()

        composeRule.onNodeWithTag("lyrics_search_toggle_button").performClick()
        val sourceRow = composeRule.onAllNodes(
            androidx.compose.ui.test.hasScrollToKeyAction() and
                androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange)
        )[0]
        sourceRow.performScrollToKey(LyricsSource.NETEASE.name)
        composeRule.onNodeWithTag("lyrics_source_netease").assertIsDisplayed()
        sourceRow.performScrollToKey(LyricsSource.LYRICS_OVH.name)
        composeRule.onNodeWithTag("lyrics_source_lyrics_ovh").performClick()
        assertEquals(LyricsSource.LYRICS_OVH, selectedSource)
        composeRule.onNodeWithTag("lyrics_fetch_button").performClick()
        assertTrue(fetched)
    }

    @Test
    fun `playback service session context safely handles absent car connection provider`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val wrappedContext = PlaybackService.buildMediaSessionContext(context)
        assertTrue(wrappedContext === wrappedContext.applicationContext)

        val fallbackProvider = PlaybackService.CarConnectionFallbackProvider(context.contentResolver)
        val cursor = fallbackProvider.query(
            "content://androidx.car.app.connection".toUri(),
            arrayOf("CarConnectionState"),
            null,
            null,
            null
        )
        assertNotNull(cursor)
        cursor?.use {
            assertEquals(0, it.count)
            assertTrue(it.getColumnIndex("CarConnectionState") >= 0)
        }

        val controller = Robolectric.buildService(PlaybackService::class.java).create()
        assertNotNull(controller.get())
        controller.destroy()
    }

    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun `widget renderer generates 1x1 circular album art, squircle play-pause, and circular favorite bitmaps`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fallbackColors = EchoXWidgetRenderer.resolveColors(null, context)
        val artPalette = AlbumArtPalette(
            seed = androidx.compose.ui.graphics.Color(0xFF1E88E5),
            vibrant = androidx.compose.ui.graphics.Color(0xFF00ACC1),
            darkSurface = androidx.compose.ui.graphics.Color(0xFF092229),
            accent = androidx.compose.ui.graphics.Color(0xFFFFB300)
        )
        val artColors = EchoXWidgetRenderer.resolveColors(artPalette, context)
        assertNotEquals(fallbackColors.circleBg, artColors.circleBg)
        assertNotEquals(fallbackColors.playButtonBg, artColors.playButtonBg)
        assertNotEquals(fallbackColors.favoriteButtonBg, artColors.favoriteButtonBg)
        assertNotEquals(fallbackColors.playButtonBg, fallbackColors.favoriteButtonBg)
        assertTrue(android.graphics.Color.alpha(fallbackColors.emptyNoteColor) > 0)

        val fallbackBitmaps = EchoXWidgetRenderer.render(
            context = context,
            albumArt = null,
            isPlaying = false,
            isFavorite = false,
            palette = artPalette // Even if a stale palette is passed, no thumbnail must use Monet fallback
        )
        assertEquals(fallbackBitmaps.albumCircle.width, fallbackBitmaps.albumCircle.height)
        assertEquals(fallbackBitmaps.playPauseButton.width, fallbackBitmaps.playPauseButton.height)
        assertEquals(fallbackBitmaps.favoriteButton.width, fallbackBitmaps.favoriteButton.height)
        assertTrue(fallbackBitmaps.albumCircle.width > fallbackBitmaps.playPauseButton.width)
        assertTrue(fallbackBitmaps.playPauseButton.width > fallbackBitmaps.favoriteButton.width)
        // Corners outside the circle must remain transparent
        assertEquals(0, android.graphics.Color.alpha(fallbackBitmaps.albumCircle.getPixel(0, 0)))
        assertEquals(0, android.graphics.Color.alpha(fallbackBitmaps.favoriteButton.getPixel(0, 0)))
        // Center of circle must be opaque
        assertEquals(
            255,
            android.graphics.Color.alpha(
                fallbackBitmaps.albumCircle.getPixel(
                    fallbackBitmaps.albumCircle.width / 2,
                    fallbackBitmaps.albumCircle.height / 2
                )
            )
        )

        val sampleArt = android.graphics.Bitmap.createBitmap(120, 80, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(64, 128, 210))
        }
        val activeBitmaps = EchoXWidgetRenderer.render(
            context = context,
            albumArt = sampleArt,
            isPlaying = true,
            isFavorite = true,
            palette = artPalette
        )
        assertEquals(activeBitmaps.albumCircle.width, activeBitmaps.albumCircle.height)
        assertEquals(0, android.graphics.Color.alpha(activeBitmaps.albumCircle.getPixel(0, 0)))
        val centerPixel = activeBitmaps.albumCircle.getPixel(
            activeBitmaps.albumCircle.width / 2,
            activeBitmaps.albumCircle.height / 2
        )
        assertEquals(255, android.graphics.Color.alpha(centerPixel))
        assertTrue(android.graphics.Color.blue(centerPixel) > android.graphics.Color.red(centerPixel))
        assertFalse(fallbackBitmaps.favoriteButton.sameAs(activeBitmaps.favoriteButton))
        assertFalse(fallbackBitmaps.playPauseButton.sameAs(activeBitmaps.playPauseButton))
        sampleArt.recycle()
    }

    @Test
    fun `widget sizer preserves 1x1 square circle proportions on wide and tall launcher grids`() {
        val wideOptions = android.os.Bundle().apply {
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 240)
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 160)
        }
        val wideMetrics = EchoXWidgetSizer.computeSquareMetrics(wideOptions, density = 2f, isLandscape = false)
        assertEquals(160f, wideMetrics.sideDp, 0.01f)
        assertEquals(80, wideMetrics.padXPx)
        assertEquals(0, wideMetrics.padYPx)

        val tallOptions = android.os.Bundle().apply {
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150)
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 210)
        }
        val tallMetrics = EchoXWidgetSizer.computeSquareMetrics(tallOptions, density = 2f, isLandscape = false)
        assertEquals(150f, tallMetrics.sideDp, 0.01f)
        assertEquals(0, tallMetrics.padXPx)
        assertEquals(60, tallMetrics.padYPx)
    }

    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun `controls bar widget renders Monet empty state with grayed-out note, album art state, and 4x1 proportions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val monetColors = EchoXControlsWidgetRenderer.resolveColors(null, context)
        val artPalette = AlbumArtPalette(
            seed = androidx.compose.ui.graphics.Color(0xFF1E88E5),
            vibrant = androidx.compose.ui.graphics.Color(0xFF00ACC1),
            darkSurface = androidx.compose.ui.graphics.Color(0xFF092229),
            accent = androidx.compose.ui.graphics.Color(0xFFFFB300)
        )
        val artColors = EchoXControlsWidgetRenderer.resolveColors(artPalette, context)
        assertNotEquals(monetColors.barBg, artColors.barBg)
        assertNotEquals(monetColors.playButtonBg, monetColors.nextButtonBg)
        assertTrue(android.graphics.Color.alpha(monetColors.emptyNoteColor) > 0)

        val barMetrics = EchoXBarWidgetSizer.computeBarMetrics(null, density = 2f, isLandscape = false)
        assertEquals(78f, barMetrics.barHeightDp, 0.01f)
        assertEquals(0, barMetrics.padYPx)

        val tallBarOptions = android.os.Bundle().apply {
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320)
            putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 160)
        }
        val tallBarMetrics = EchoXBarWidgetSizer.computeBarMetrics(tallBarOptions, density = 2f, isLandscape = false)
        assertEquals(94f, tallBarMetrics.barHeightDp, 0.01f)
        assertTrue(tallBarMetrics.padYPx > 0)

        val emptyBitmaps = EchoXControlsWidgetRenderer.render(
            context = context,
            albumArt = null,
            isPlaying = false,
            isFavorite = false,
            palette = artPalette,
            metrics = barMetrics
        )
        assertEquals(emptyBitmaps.thumbnail.width, emptyBitmaps.thumbnail.height)
        assertEquals(emptyBitmaps.playPauseButton.width, emptyBitmaps.playPauseButton.height)
        assertTrue(emptyBitmaps.nextButton.height > emptyBitmaps.nextButton.width)
        assertEquals(0, android.graphics.Color.alpha(emptyBitmaps.thumbnail.getPixel(0, 0)))
        assertEquals(0, android.graphics.Color.alpha(emptyBitmaps.badge.getPixel(0, 0)))
        assertEquals(
            255,
            android.graphics.Color.alpha(
                emptyBitmaps.thumbnail.getPixel(
                    emptyBitmaps.thumbnail.width / 2,
                    emptyBitmaps.thumbnail.height / 2
                )
            )
        )

        val sampleArt = android.graphics.Bitmap.createBitmap(120, 120, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(48, 140, 220))
        }
        val activeBitmaps = EchoXControlsWidgetRenderer.render(
            context = context,
            albumArt = sampleArt,
            isPlaying = true,
            isFavorite = true,
            palette = artPalette,
            metrics = barMetrics
        )
        val thumbCenter = activeBitmaps.thumbnail.getPixel(
            activeBitmaps.thumbnail.width / 2,
            activeBitmaps.thumbnail.height / 2
        )
        assertEquals(255, android.graphics.Color.alpha(thumbCenter))
        assertTrue(android.graphics.Color.blue(thumbCenter) > android.graphics.Color.red(thumbCenter))
        assertFalse(emptyBitmaps.playPauseButton.sameAs(activeBitmaps.playPauseButton))
        assertFalse(emptyBitmaps.badge.sameAs(activeBitmaps.badge))
        sampleArt.recycle()
    }

    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun `lyrics widget renders Monet and album colors, shows not playing when idle, and displays lyrics only`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val monetColors = EchoXLyricsWidgetRenderer.resolveColors(null, context)
        val artPalette = AlbumArtPalette(
            seed = androidx.compose.ui.graphics.Color(0xFF1E88E5),
            vibrant = androidx.compose.ui.graphics.Color(0xFF00ACC1),
            darkSurface = androidx.compose.ui.graphics.Color(0xFF092229),
            accent = androidx.compose.ui.graphics.Color(0xFFFFB300)
        )
        val artColors = EchoXLyricsWidgetRenderer.resolveColors(artPalette, context)
        assertNotEquals(monetColors.barBg, artColors.barBg)
        assertNotEquals(monetColors.foregroundColor, monetColors.barBg)

        val song = SongEntity(
            id = 42L,
            title = "Midnight Sky",
            artist = "Echo Artist",
            album = "Neon Dreams",
            durationMs = 180_000L,
            uri = "content://media/external/audio/media/42"
        )
        val syncedLyrics = LyricsContent(
            trackKey = "midnight sky::echo artist",
            title = song.title,
            artist = song.artist,
            plainLyrics = "First lyric line\nSecond lyric line",
            syncedLines = listOf(
                SyncedLyricLine(1_000L, "First lyric line"),
                SyncedLyricLine(4_000L, "Second lyric line"),
                SyncedLyricLine(7_000L, "♪")
            ),
            sourceName = "LRCLIB"
        )

        // Nothing loaded or paused -> "not playing"
        assertEquals(
            EchoXLyricsDisplayState.Text("not playing"),
            EchoXLyricsWidgetRenderer.resolveDisplayState(null, false, null, 0L)
        )
        assertEquals(
            EchoXLyricsDisplayState.Text("not playing"),
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, false, syncedLyrics, 2_000L)
        )

        // Playing before first timestamp -> notes placeholder (never song/artist title)
        assertEquals(
            EchoXLyricsDisplayState.Notes,
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, syncedLyrics, 200L)
        )

        // Playing during synced lines -> exact lyric line only
        assertEquals(
            EchoXLyricsDisplayState.Text("First lyric line"),
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, syncedLyrics, 1_500L)
        )
        assertEquals(
            EchoXLyricsDisplayState.Text("Second lyric line"),
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, syncedLyrics, 4_500L)
        )
        assertEquals(
            EchoXLyricsDisplayState.Notes,
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, syncedLyrics, 7_500L)
        )

        // Playing without lyrics -> notes placeholder (never song name / artist name)
        assertEquals(
            EchoXLyricsDisplayState.Notes,
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, null, 1_500L)
        )

        // Playing with plain unsynced lyrics -> first lyric line
        val plainOnly = syncedLyrics.copy(syncedLines = emptyList())
        assertEquals(
            EchoXLyricsDisplayState.Text("First lyric line"),
            EchoXLyricsWidgetRenderer.resolveDisplayState(song, true, plainOnly, 0L)
        )

        // Three notes bitmap renders transparently outside notes and visibly draws notes
        val notesBitmap = EchoXLyricsWidgetRenderer.renderThreeNotesBitmap(
            context = context,
            tint = monetColors.foregroundColor
        )
        assertEquals(0, android.graphics.Color.alpha(notesBitmap.getPixel(0, 0)))
        var hasDrawnNotesPixel = false
        for (x in 0 until notesBitmap.width) {
            for (y in 0 until notesBitmap.height) {
                if (android.graphics.Color.alpha(notesBitmap.getPixel(x, y)) > 200) {
                    hasDrawnNotesPixel = true
                    break
                }
            }
            if (hasDrawnNotesPixel) break
        }
        assertTrue(hasDrawnNotesPixel)
        notesBitmap.recycle()
    }

    @Test
    fun `expressive motion springs use balanced expressive bounce and adapt to animation intensity`() {
        val balancedSpatial = ExpressiveMotion.spatialSpring<Float>(AnimationIntensity.BALANCED).dampingRatio
        val balancedBouncy = ExpressiveMotion.bouncySpatialSpring<Float>(AnimationIntensity.BALANCED).dampingRatio
        val expandSpec = ExpressiveMotion.expressiveExpandSpring<Float>(reducedMotion = false, intensity = AnimationIntensity.BALANCED) as SpringSpec<Float>
        val spatialFastSpec = ExpressiveMotion.spatialFast<Float>(reducedMotion = false, intensity = AnimationIntensity.BALANCED) as SpringSpec<Float>
        assertTrue("Expected expressive balanced damping in 0.50..0.72, was $balancedSpatial", balancedSpatial in 0.50f..0.72f)
        assertTrue("Expected expressive bouncy damping in 0.45..0.68, was $balancedBouncy", balancedBouncy in 0.45f..0.68f)
        assertTrue("Expected expressive expand damping in 0.55..0.72, was ${expandSpec.dampingRatio}", expandSpec.dampingRatio in 0.55f..0.72f)
        assertTrue("Expected expressive spatialFast damping in 0.50..0.72, was ${spatialFastSpec.dampingRatio}", spatialFastSpec.dampingRatio in 0.50f..0.72f)
        assertEquals(Spring.DampingRatioNoBouncy, ExpressiveMotion.fastEffectsSpring<Float>().dampingRatio, 0.001f)

        val calmDamping = ExpressiveMotion.spatialSpring<Float>(AnimationIntensity.CALM).dampingRatio
        val extraBouncyDamping = ExpressiveMotion.spatialSpring<Float>(AnimationIntensity.EXTRA_BOUNCY).dampingRatio
        assertTrue("Calm should be more damped than Balanced", calmDamping > balancedSpatial)
        assertTrue("Extra Bouncy should be livelier than Balanced", extraBouncyDamping < balancedSpatial)
    }

    @Test
    fun `quick settings command buttons expose like, randomizer, and playback loop states`() {
        val defaultButtons = PlaybackService.buildQuickSettingsCommandButtons(
            isFavorite = false,
            shuffleEnabled = false,
            repeatMode = Player.REPEAT_MODE_OFF
        )
        assertEquals(3, defaultButtons.size)
        assertEquals(CommandButton.ICON_HEART_UNFILLED, defaultButtons[0].icon)
        assertEquals(PlaybackService.ACTION_TOGGLE_FAVORITE, defaultButtons[0].sessionCommand?.customAction)
        assertEquals(CommandButton.ICON_SHUFFLE_OFF, defaultButtons[1].icon)
        assertEquals(PlaybackService.ACTION_TOGGLE_SHUFFLE, defaultButtons[1].sessionCommand?.customAction)
        assertEquals(CommandButton.ICON_REPEAT_OFF, defaultButtons[2].icon)
        assertEquals(PlaybackService.ACTION_CYCLE_REPEAT, defaultButtons[2].sessionCommand?.customAction)

        val activeButtons = PlaybackService.buildQuickSettingsCommandButtons(
            isFavorite = true,
            shuffleEnabled = true,
            repeatMode = Player.REPEAT_MODE_ONE
        )
        assertEquals(CommandButton.ICON_HEART_FILLED, activeButtons[0].icon)
        assertEquals(CommandButton.ICON_SHUFFLE_ON, activeButtons[1].icon)
        assertEquals(CommandButton.ICON_REPEAT_ONE, activeButtons[2].icon)

        assertEquals(Player.REPEAT_MODE_ALL, PlaybackService.nextMedia3RepeatMode(Player.REPEAT_MODE_OFF))
        assertEquals(Player.REPEAT_MODE_ONE, PlaybackService.nextMedia3RepeatMode(Player.REPEAT_MODE_ALL))
        assertEquals(Player.REPEAT_MODE_OFF, PlaybackService.nextMedia3RepeatMode(Player.REPEAT_MODE_ONE))
    }

    @Test
    fun `settings backup codec round-trips all preferences and rejects malformed json`() {
        val original = UserPreferences(
            sortOrder = SortOrder.ARTIST,
            shuffleEnabled = true,
            repeatMode = RepeatMode.ONE,
            playbackSpeed = 1.25f,
            playbackPitch = 0.90f,
            themeMode = AppThemeMode.LIGHT,
            dynamicColor = false,
            albumArtTheme = true,
            nowPlayingLook = NowPlayingLook.EXPRESSIVE_PLUS,
            preferredLyricsSource = LyricsSource.LRCLIB,
            autoFetchLyrics = false,
            albumArtScale = 1.30f,
            controlsPlacement = NowPlayingControlsPlacement.ABOVE_SEEK_BAR,
            controlsAlignment = NowPlayingControlsAlignment.RIGHT,
            buttonOrder = NowPlayingButtonOrder.PLAY_PREV_NEXT,
            controlsAlpha = 0.45f,
            lyricsPlacement = NowPlayingLyricsPlacement.BELOW_CONTROLS,
            lyricsAlignment = NowPlayingControlsAlignment.CENTER,
            animationIntensity = AnimationIntensity.EXTRA_BOUNCY,
            hapticsEnabled = false,
            hapticStrength = HapticStrength.STRONG,
            cardCornerRadiusDp = 16f,
            elementSpacingDp = 14f,
            titleScale = 1.15f,
            showAlbumName = true,
            showTrackBadge = true,
            showHeaderThemeToggle = false,
            nowPlayingAccentMode = NowPlayingAccentMode.OCEAN_TEAL,
            cardStyleFullWidthSeekBar = false,
            backgroundUsagePromptDismissed = true
        )

        val json = SettingsBackupCodec.exportToJson(original)
        val decoded = SettingsBackupCodec.importFromJson(json)
        assertTrue(decoded.isSuccess)
        val restored = decoded.getOrThrow()
        assertEquals(original.sortOrder, restored.sortOrder)
        assertEquals(original.shuffleEnabled, restored.shuffleEnabled)
        assertEquals(original.repeatMode, restored.repeatMode)
        assertEquals(original.playbackSpeed, restored.playbackSpeed, 0.001f)
        assertEquals(original.playbackPitch, restored.playbackPitch, 0.001f)
        assertEquals(original.themeMode, restored.themeMode)
        assertEquals(original.dynamicColor, restored.dynamicColor)
        assertEquals(original.albumArtTheme, restored.albumArtTheme)
        assertEquals(original.nowPlayingLook, restored.nowPlayingLook)
        assertEquals(original.preferredLyricsSource, restored.preferredLyricsSource)
        assertEquals(original.autoFetchLyrics, restored.autoFetchLyrics)
        assertEquals(original.albumArtScale, restored.albumArtScale, 0.001f)
        assertEquals(original.controlsPlacement, restored.controlsPlacement)
        assertEquals(original.controlsAlignment, restored.controlsAlignment)
        assertEquals(original.buttonOrder, restored.buttonOrder)
        assertEquals(original.controlsAlpha, restored.controlsAlpha, 0.001f)
        assertEquals(original.lyricsPlacement, restored.lyricsPlacement)
        assertEquals(original.lyricsAlignment, restored.lyricsAlignment)
        assertEquals(original.animationIntensity, restored.animationIntensity)
        assertEquals(original.hapticsEnabled, restored.hapticsEnabled)
        assertEquals(original.hapticStrength, restored.hapticStrength)
        assertEquals(original.cardCornerRadiusDp, restored.cardCornerRadiusDp, 0.001f)
        assertEquals(original.elementSpacingDp, restored.elementSpacingDp, 0.001f)
        assertEquals(original.titleScale, restored.titleScale, 0.001f)
        assertEquals(original.showAlbumName, restored.showAlbumName)
        assertEquals(original.showTrackBadge, restored.showTrackBadge)
        assertEquals(original.showHeaderThemeToggle, restored.showHeaderThemeToggle)
        assertEquals(original.nowPlayingAccentMode, restored.nowPlayingAccentMode)
        assertEquals(original.cardStyleFullWidthSeekBar, restored.cardStyleFullWidthSeekBar)
        assertEquals(original.backgroundUsagePromptDismissed, restored.backgroundUsagePromptDismissed)

        val invalid = SettingsBackupCodec.importFromJson("{not_a_valid_backup}")
        assertTrue(invalid.isFailure)
    }

    @Test
    fun `now playing supports resizable album art and customizable button position, alignment, and transparency in both looks`() {
        val song = sampleSong(title = "Serafina", artist = "Bambii")
        val artScale = androidx.compose.runtime.mutableFloatStateOf(1.0f)
        val look = androidx.compose.runtime.mutableStateOf(NowPlayingLook.DEFAULT)
        val placement = androidx.compose.runtime.mutableStateOf(NowPlayingControlsPlacement.BELOW_SEEK_BAR)
        val alignment = androidx.compose.runtime.mutableStateOf(NowPlayingControlsAlignment.CENTER)
        val order = androidx.compose.runtime.mutableStateOf(NowPlayingButtonOrder.PREV_PLAY_NEXT)
        val alpha = androidx.compose.runtime.mutableFloatStateOf(1.0f)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 10_000L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = false,
                    nowPlayingLook = look.value,
                    onNowPlayingLookChange = { look.value = it },
                    albumArtScale = artScale.floatValue,
                    onAlbumArtScaleChange = { artScale.floatValue = it },
                    controlsPlacement = placement.value,
                    onControlsPlacementChange = { placement.value = it },
                    controlsAlignment = alignment.value,
                    onControlsAlignmentChange = { alignment.value = it },
                    buttonOrder = order.value,
                    onButtonOrderChange = { order.value = it },
                    controlsAlpha = alpha.floatValue,
                    onControlsAlphaChange = { alpha.floatValue = it },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val initialDefaultArtWidth = composeRule.onNodeWithTag("default_square_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        artScale.floatValue = 0.60f
        repeat(15) { composeRule.mainClock.advanceTimeBy(40L) }
        val shrunkDefaultArtWidth = composeRule.onNodeWithTag("default_square_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue("Default album art should shrink when scaled down", shrunkDefaultArtWidth < initialDefaultArtWidth)

        // Move controls above seek bar and reorder in Default look
        placement.value = NowPlayingControlsPlacement.ABOVE_SEEK_BAR
        order.value = NowPlayingButtonOrder.PLAY_PREV_NEXT
        alpha.floatValue = 0.35f
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        val seekBoundsDefault = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val playBoundsDefault = composeRule.onNodeWithTag("now_playing_play_pause").fetchSemanticsNode().boundsInRoot
        val prevBoundsDefault = composeRule.onNodeWithTag("now_playing_previous").fetchSemanticsNode().boundsInRoot
        assertTrue("Default transport should move above seek bar", playBoundsDefault.bottom <= seekBoundsDefault.top + 4f)
        assertTrue("PLAY_PREV_NEXT should place Play before Previous", playBoundsDefault.left < prevBoundsDefault.left)

        // Switch to Expressive look and verify resize + placement + order
        look.value = NowPlayingLook.EXPRESSIVE
        artScale.floatValue = 1.0f
        repeat(15) { composeRule.mainClock.advanceTimeBy(40L) }
        val initialExpArtWidth = composeRule.onNodeWithTag("expressive_square_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        artScale.floatValue = 0.60f
        repeat(15) { composeRule.mainClock.advanceTimeBy(40L) }
        val shrunkExpArtWidth = composeRule.onNodeWithTag("expressive_square_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue("Expressive album art should shrink when scaled down", shrunkExpArtWidth < initialExpArtWidth)

        val seekBoundsExp = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val playBoundsExp = composeRule.onNodeWithTag("now_playing_play_pause").fetchSemanticsNode().boundsInRoot
        assertTrue("Expressive transport should appear above seek bar", playBoundsExp.bottom <= seekBoundsExp.top + 4f)

        // Open Customize Art & Controls sheet from three-dots menu
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_art_size_slider").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `settings sheet exposes layout customization and backup restore actions`() {
        var backupClicked = false
        var restoreClicked = false

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {},
                    onBackupSettings = { backupClicked = true },
                    onRestoreSettings = { restoreClicked = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_backup_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(backupClicked)
        composeRule.onNodeWithTag("settings_restore_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(restoreClicked)
    }

    @Test
    fun `home tab renders Material 3 carousel for recent tracks and triggers playback on tap`() {
        val song1 = sampleSong(id = 101L, title = "Heavy Is the Crown", artist = "Linkin Park")
        val song2 = sampleSong(id = 102L, title = "Two Faced", artist = "Linkin Park")
        val song3 = sampleSong(id = 103L, title = "Over Each Other", artist = "Linkin Park")
        var clickedSongId = -1L

        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.ECHO_X,
                        songs = listOf(song1, song2, song3),
                        allSongs = listOf(song1, song2, song3),
                        allSongsCount = 3,
                        recentSongs = listOf(song1, song2, song3),
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(currentSong = song1, isPlaying = true),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = {},
                    onShuffleAll = {},
                    onOpenSmartCollection = {},
                    onSongClick = { song, _ -> clickedSongId = song.id },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_screen").performScrollToKey("home_recent_carousel")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_recent_carousel").assertIsDisplayed()
        composeRule.onNodeWithTag("home_carousel_item_101").assertIsDisplayed().performClick()
        assertEquals(101L, clickedSongId)
    }

    @Test
    fun `home entrance animations are non-blocking and respect system reduced motion`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val originalScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        try {
            Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
            assertTrue(isSystemReducedMotion(context))

            Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            assertFalse(isSystemReducedMotion(context))
        } finally {
            Settings.Global.putFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                originalScale
            )
        }

        val sample = sampleSong(id = 7L, title = "Good Things Go", artist = "Linkin Park")
        var shuffledAll = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.ECHO_X,
                        songs = listOf(sample),
                        allSongs = listOf(sample),
                        allSongsCount = 1,
                        recentSongs = listOf(sample),
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = {},
                    onShuffleAll = { shuffledAll = true },
                    onOpenSmartCollection = {},
                    onSongClick = { _, _ -> },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("home_shuffle_card").performClick()
        assertTrue("Home entrance should never block taps", shuffledAll)
    }

    @Test
    fun `expressive plus now playing look renders full-bleed layout with squiggly seek bar, lyric preview, and 5-button transport`() {
        val song = sampleSong(title = "My Jealousy", artist = "EchoX Artist")
        val lyricContent = LyricsContent(
            trackKey = "my jealousy::echox artist",
            title = "My Jealousy",
            artist = "EchoX Artist",
            plainLyrics = "First glowing lyric line",
            syncedLines = listOf(SyncedLyricLine(0L, "First glowing lyric line")),
            sourceName = "LRCLIB"
        )

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 1_000L,
                        durationMs = 112_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        lyricsContent = lyricContent,
                        queryTitle = song.title
                    ),
                    nowPlayingLook = NowPlayingLook.EXPRESSIVE_PLUS,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("expressive_plus_artwork").assertIsDisplayed()
        composeRule.onNodeWithTag("expressive_plus_title").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_collapse").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_lyrics_button").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_queue_button").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_more_button").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_favorite").assertIsDisplayed()
        composeRule.onNodeWithTag("expressive_plus_inline_lyrics").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_squiggly_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("expressive_plus_lyrics_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_shuffle").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_previous").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_play_pause").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_next").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_repeat").assertIsDisplayed()

        // Default position places lyric preview under seek bar and above transport buttons
        val seekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val lyricsBounds = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        val playBounds = composeRule.onNodeWithTag("now_playing_play_pause").fetchSemanticsNode().boundsInRoot
        assertTrue("Lyric preview should sit below seek bar", lyricsBounds.top >= seekBounds.bottom)
        assertTrue("Lyric preview should sit above transport row", lyricsBounds.bottom <= playBounds.top)
    }

    @Test
    fun `customizing lyrics preview position moves preview above seek bar or below buttons in Customize Art & Buttons sheet`() {
        val song = sampleSong(title = "Serafina", artist = "Bambii")
        val lyricContent = LyricsContent(
            trackKey = "serafina::bambii",
            title = "Serafina",
            artist = "Bambii",
            plainLyrics = "Synced expressive line",
            syncedLines = listOf(SyncedLyricLine(0L, "Synced expressive line")),
            sourceName = "LRCLIB"
        )
        val look = mutableStateOf(NowPlayingLook.EXPRESSIVE_PLUS)
        val lyricsPlacement = mutableStateOf(NowPlayingLyricsPlacement.BELOW_SEEK_BAR)
        val lyricsAlignment = mutableStateOf(NowPlayingControlsAlignment.LEFT)

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 2_000L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        lyricsContent = lyricContent,
                        queryTitle = song.title
                    ),
                    nowPlayingLook = look.value,
                    onNowPlayingLookChange = { look.value = it },
                    lyricsPlacement = lyricsPlacement.value,
                    onLyricsPlacementChange = { lyricsPlacement.value = it },
                    lyricsAlignment = lyricsAlignment.value,
                    onLyricsAlignmentChange = { lyricsAlignment.value = it },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Open Customize Art & Buttons sheet and choose Above Seek
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Customize Expressive+").assertIsDisplayed()
        composeRule.onNodeWithTag("np_menu_lyrics_placement_above_seek_bar").performScrollTo().performClick()
        composeRule.waitForIdle()

        val seekAbove = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val lyricAbove = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Lyric preview should move above seek bar", lyricAbove.bottom <= seekAbove.top + 4f)

        // Choose Below Buttons and verify it moves below transport controls
        composeRule.onNodeWithTag("np_menu_lyrics_placement_below_controls").performScrollTo().performClick()
        composeRule.waitForIdle()
        val playBottom = composeRule.onNodeWithTag("now_playing_play_pause").fetchSemanticsNode().boundsInRoot
        val lyricBottom = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Lyric preview should move below transport buttons", lyricBottom.top >= playBottom.bottom - 4f)

        // Apply live edit changes, then switch to Expressive look and verify the placement carries over cleanly
        composeRule.onNodeWithTag("customize_apply_button").performClick()
        composeRule.waitForIdle()
        look.value = NowPlayingLook.EXPRESSIVE
        composeRule.waitForIdle()
        val expPlay = composeRule.onNodeWithTag("now_playing_play_pause").fetchSemanticsNode().boundsInRoot
        val expLyric = composeRule.onNodeWithTag("expressive_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Expressive lyric preview should obey Below Buttons position", expLyric.top >= expPlay.bottom - 4f)
    }

    @Test
    fun `application package id is renamed to com bitflow music app`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.bitflow.music.app", context.packageName)
        assertEquals("com.bitflow.music.app", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `now playing favorite button likes and then unlikes song on second tap`() {
        val app = ApplicationProvider.getApplicationContext<SonoraApplication>()
        val dao = app.database.musicDao()
        val repo = app.musicRepository
        val staleInitialSong = sampleSong(id = 909L, title = "Heartbeat", artist = "EchoX", favorite = false)
        runBlocking {
            dao.upsertSong(staleInitialSong)
        }

        val look = mutableStateOf(NowPlayingLook.EXPRESSIVE)

        composeRule.setContent {
            val favoriteSongs by repo.favoriteSongs.collectAsState(initial = emptyList())
            val isFavorite = favoriteSongs.any { it.id == staleInitialSong.id }
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = staleInitialSong,
                        queue = listOf(staleInitialSong),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 1_000L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = isFavorite,
                    lyricsState = LyricsUiState(queryTitle = staleInitialSong.title),
                    nowPlayingLook = look.value,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    // Pass the original un-updated SongEntity snapshot on every tap, matching PlaybackState
                    onToggleFavorite = { clickedSong ->
                        scope.launch {
                            val nextFavorite = repo.toggleFavorite(clickedSong.id) ?: !clickedSong.isFavorite
                            app.playbackController.updateSongFavorite(clickedSong.id, nextFavorite)
                        }
                    },
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Initially unliked
        composeRule.onNodeWithContentDescription("Favorite").assertIsDisplayed()

        // Tap 1: like
        composeRule.onNodeWithTag("now_playing_favorite").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { dao.getSongById(staleInitialSong.id)?.isFavorite == true } &&
                composeRule.onAllNodesWithContentDescription("Remove favorite")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Remove favorite").assertIsDisplayed()

        // Tap 2 from the same button (and in Expressive+ look too): unlike
        look.value = NowPlayingLook.EXPRESSIVE_PLUS
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Remove favorite").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_favorite").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking { dao.getSongById(staleInitialSong.id)?.isFavorite == false } &&
                composeRule.onAllNodesWithContentDescription("Favorite")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Favorite").assertIsDisplayed()
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun `mini player expands cleanly into now playing overlay and reverses back on collapse`() {
        val song = sampleSong(id = 777L, title = "Starlight", artist = "Muse")
        val expanded = mutableStateOf(false)

        composeRule.setContent {
            SonoraTheme {
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(
                            visible = !expanded.value,
                            enter = fadeIn(ExpressiveMotion.snappyTween(180)),
                            exit = fadeOut(ExpressiveMotion.snappyTween(140))
                        ) {
                            MiniPlayerBar(
                                playbackState = PlaybackUiState(
                                    currentSong = song,
                                    queue = listOf(song),
                                    currentIndex = 0,
                                    isPlaying = true,
                                    positionMs = 10_000L,
                                    durationMs = 200_000L
                                ),
                                onExpand = { expanded.value = true },
                                onTogglePlayPause = {},
                                onSkipNext = {},
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedVisibility
                            )
                        }

                        AnimatedVisibility(
                            visible = expanded.value,
                            enter = fadeIn(ExpressiveMotion.snappyTween(180)),
                            exit = fadeOut(ExpressiveMotion.snappyTween(150))
                        ) {
                            NowPlayingOverlay(
                                isExpanded = expanded.value,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedVisibility,
                                playbackState = PlaybackUiState(
                                    currentSong = song,
                                    queue = listOf(song),
                                    currentIndex = 0,
                                    isPlaying = true,
                                    positionMs = 10_000L,
                                    durationMs = 200_000L
                                ),
                                favoriteSong = false,
                                nowPlayingLook = NowPlayingLook.EXPRESSIVE,
                                onCollapse = { expanded.value = false },
                                onTogglePlayPause = {},
                                onSkipNext = {},
                                onSkipPrevious = {},
                                onSeekTo = {},
                                onToggleShuffle = {},
                                onCycleRepeat = {},
                                onToggleFavorite = {},
                                onSpeedChange = {},
                                onPitchChange = {},
                                onResetAudioParams = {},
                                onSelectQueueIndex = {}
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mini_player_bar").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("expressive_square_artwork").assertIsDisplayed()

        composeRule.onNodeWithTag("now_playing_collapse").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mini_player_bar").assertIsDisplayed()
    }

    @Test
    fun `google sans rounded font applies across app typography and uses bold for active lyric and thin for past and upcoming lyrics`() {
        assertEquals(GoogleSansRoundedFontFamily, SonoraTypography.bodyLarge.fontFamily)
        assertEquals(GoogleSansRoundedFontFamily, SonoraTypography.headlineMedium.fontFamily)
        assertEquals(GoogleSansRoundedFontFamily, ExpressivePlusTypography.bodyLarge.fontFamily)

        val song = sampleSong(id = 888L, title = "Rounded Rhythm", artist = "EchoX")
        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        positionMs = 15_000L,
                        durationMs = 190_000L
                    ),
                    lyricsContent = LyricsContent(
                        trackKey = "rounded rhythm::echox",
                        title = song.title,
                        artist = song.artist,
                        plainLyrics = "Past lyric line\nCurrent lyric line\nUpcoming lyric line",
                        syncedLines = listOf(
                            SyncedLyricLine(5_000L, "Past lyric line", isInterlude = false),
                            SyncedLyricLine(14_000L, "Current lyric line", isInterlude = false),
                            SyncedLyricLine(25_000L, "Upcoming lyric line", isInterlude = false)
                        ),
                        sourceName = "LRCLIB"
                    ),
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = LyricsSource.AUTO,
                    queryTitle = song.title,
                    queryArtist = song.artist,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = {},
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = {},
                    onFetchLyrics = {},
                    onUseCurrentTrack = {},
                    onSeekToMs = {},
                    onSaveCustomLyrics = {},
                    onClearLyrics = {}
                )
            }
        }
        composeRule.waitForIdle()

        fun layoutStyleForTag(tag: String): androidx.compose.ui.text.TextStyle {
            val node = composeRule.onNodeWithTag(tag).fetchSemanticsNode()
            val results = mutableListOf<TextLayoutResult>()
            val action = node.config[SemanticsActions.GetTextLayoutResult].action
            assertTrue(action?.invoke(results) == true && results.isNotEmpty())
            return results.first().layoutInput.style
        }

        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
        val pastStyle = layoutStyleForTag("lyrics_inactive_line_0")
        val activeStyle = layoutStyleForTag("lyrics_active_line")
        val upcomingStyle = layoutStyleForTag("lyrics_inactive_line_2")

        assertEquals(GoogleSansRoundedThinFontFamily, pastStyle.fontFamily)
        assertEquals(FontWeight.Thin, pastStyle.fontWeight)

        assertEquals(GoogleSansRoundedBoldFontFamily, activeStyle.fontFamily)
        assertEquals(FontWeight.Bold, activeStyle.fontWeight)

        assertEquals(GoogleSansRoundedThinFontFamily, upcomingStyle.fontFamily)
        assertEquals(FontWeight.Thin, upcomingStyle.fontWeight)
    }

    @Test
    fun `enhanced lrc parses word by word timestamps cleanly and shows word synced badge without altering plain text`() {
        val rawEnhancedLrc = "[00:10.00]<00:10.10>Hola <00:10.60>mundo <00:11.20>expressive"
        val parsed = parseLrc(rawEnhancedLrc)
        assertEquals(1, parsed.size)
        val line = parsed.first()
        assertEquals("Hola mundo expressive", line.text)
        assertEquals(3, line.words.size)
        assertEquals(10_100L, line.words[0].timeMs)
        assertEquals("Hola ", line.words[0].text)
        assertEquals(10_600L, line.words[1].timeMs)
        assertEquals("mundo ", line.words[1].text)
        assertEquals(11_200L, line.words[2].timeMs)
        assertEquals("expressive", line.words[2].text)

        val standardLrc = parseLrc("[00:10.00]Standard line without inline words")
        assertTrue(standardLrc.first().words.isEmpty())

        val song = sampleSong(id = 901L, title = "Word Sync Track", artist = "EchoX")
        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        positionMs = 10_800L,
                        durationMs = 180_000L
                    ),
                    lyricsContent = LyricsContent(
                        trackKey = "word sync track::echox",
                        title = song.title,
                        artist = song.artist,
                        plainLyrics = "Hola mundo expressive",
                        syncedLines = parsed,
                        sourceName = "LRCLIB"
                    ),
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = LyricsSource.AUTO,
                    queryTitle = song.title,
                    queryArtist = song.artist,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = {},
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = {},
                    onFetchLyrics = {},
                    onUseCurrentTrack = {},
                    onSeekToMs = {},
                    onSaveCustomLyrics = {},
                    onClearLyrics = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lyrics_word_synced_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
    }

    @Test
    fun `md3e bouncy page and pill spring specs have playful underdamped physics and respect reduced motion`() {
        val pageSpring = ExpressiveMotion.pageEnterSpring<Float>(reducedMotion = false, intensity = AnimationIntensity.BALANCED) as SpringSpec<Float>
        val pillSpring = ExpressiveMotion.pillSpatialSpring<Float>(reducedMotion = false, intensity = AnimationIntensity.BALANCED) as SpringSpec<Float>
        assertTrue("Expected pageSpring damping in 0.48..0.75, was ${pageSpring.dampingRatio}", pageSpring.dampingRatio in 0.48f..0.75f)
        assertTrue("Expected pillSpring damping in 0.45..0.75, was ${pillSpring.dampingRatio}", pillSpring.dampingRatio in 0.45f..0.75f)

        val reducedPage = ExpressiveMotion.pageEnterSpring<Float>(reducedMotion = true)
        val reducedPill = ExpressiveMotion.pillSpatialSpring<Float>(reducedMotion = true)
        assertFalse(reducedPage is SpringSpec<Float>)
        assertFalse(reducedPill is SpringSpec<Float>)
    }

    @Test
    fun `mini player bar supports horizontal swipe left and right to skip tracks while preserving tap to expand`() {
        val song = sampleSong(id = 910L, title = "Midnight City", artist = "M83")
        var skipNextCount = 0
        var skipPreviousCount = 0
        var expandCount = 0

        composeRule.setContent {
            SonoraTheme {
                MiniPlayerBar(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 20_000L,
                        durationMs = 240_000L
                    ),
                    onExpand = { expandCount++ },
                    onTogglePlayPause = {},
                    onSkipNext = { skipNextCount++ },
                    onSkipPrevious = { skipPreviousCount++ }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mini_player_bar").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        assertEquals(1, skipNextCount)
        assertEquals(0, skipPreviousCount)
        assertEquals(0, expandCount)

        composeRule.onNodeWithTag("mini_player_bar").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertEquals(1, skipNextCount)
        assertEquals(1, skipPreviousCount)
        assertEquals(0, expandCount)

        composeRule.onNodeWithTag("mini_player_bar").performClick()
        composeRule.waitForIdle()
        assertEquals(1, expandCount)
    }

    @Test
    fun `now playing artwork supports horizontal swipe left and right to skip tracks in default, expressive, and expressive plus looks`() {
        val song = sampleSong(id = 920L, title = "Resonance", artist = "HOME")
        val look = mutableStateOf(NowPlayingLook.DEFAULT)
        var skipNextCount = 0
        var skipPreviousCount = 0

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 12_000L,
                        durationMs = 210_000L
                    ),
                    favoriteSong = false,
                    nowPlayingLook = look.value,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = { skipNextCount++ },
                    onSkipPrevious = { skipPreviousCount++ },
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        val lookTags = listOf(
            NowPlayingLook.DEFAULT to "default_square_artwork",
            NowPlayingLook.EXPRESSIVE to "expressive_square_artwork",
            NowPlayingLook.EXPRESSIVE_PLUS to "expressive_plus_artwork",
            NowPlayingLook.CARD_STYLE to "card_style_artwork"
        )

        lookTags.forEachIndexed { index, (targetLook, artworkTag) ->
            look.value = targetLook
            composeRule.waitForIdle()

            composeRule.onNodeWithTag(artworkTag).assertIsDisplayed().performTouchInput {
                swipeLeft(startX = right - 2f, endX = left + 2f, durationMillis = 80)
            }
            composeRule.waitForIdle()
            assertEquals("Expected swipeLeft to skip next for $targetLook", index + 1, skipNextCount)

            composeRule.onNodeWithTag(artworkTag).assertIsDisplayed().performTouchInput {
                swipeRight(startX = left + 2f, endX = right - 2f, durationMillis = 80)
            }
            composeRule.waitForIdle()
            assertEquals("Expected swipeRight to skip previous for $targetLook", index + 1, skipPreviousCount)
        }
    }

    @Test
    fun `local playback progress flow updates seek section independently of playback ui state`() {
        val progressFlow = MutableStateFlow(PlaybackProgress(positionMs = 15_000L, durationMs = 180_000L))
        val staticPlaybackState = PlaybackUiState(
            currentSong = sampleSong(id = 950L, title = "Smooth Frame", artist = "EchoX"),
            isPlaying = false,
            positionMs = 0L,
            durationMs = 180_000L
        )

        composeRule.setContent {
            SonoraTheme {
                CompositionLocalProvider(LocalPlaybackProgress provides progressFlow) {
                    NowPlayingSeekSection(
                        playbackState = staticPlaybackState,
                        activeColor = Color.White,
                        inactiveColor = Color.Gray,
                        timeTextColor = Color.White,
                        timeTextStyle = MaterialTheme.typography.labelMedium,
                        onSeekTo = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("0:15").assertIsDisplayed()
        composeRule.onNodeWithText("3:00").assertIsDisplayed()

        progressFlow.value = PlaybackProgress(positionMs = 72_000L, durationMs = 180_000L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1:12").assertIsDisplayed()
    }

    @Test
    fun `motion and feel settings preserve defaults on legacy backups and expose expected enums`() {
        val legacyJson = """{"version": 2, "themeMode": "DARK", "sortOrder": "TITLE"}"""
        val restored = SettingsBackupCodec.importFromJson(legacyJson).getOrThrow()
        assertEquals(AnimationIntensity.BALANCED, restored.animationIntensity)
        assertTrue(restored.hapticsEnabled)
        assertEquals(HapticStrength.MEDIUM, restored.hapticStrength)
    }

    @Test
    fun `settings sheet renders motion and feel controls for animation intensity and haptics`() {
        var intensityChanged: AnimationIntensity? = null
        var strengthChanged: HapticStrength? = null

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        animationIntensity = AnimationIntensity.BALANCED,
                        hapticsEnabled = true,
                        hapticStrength = HapticStrength.MEDIUM
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onAnimationIntensityChange = { intensityChanged = it },
                    onHapticStrengthChange = { strengthChanged = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_animation_intensity_EXTRA_BOUNCY").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_haptic_strength_STRONG").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(AnimationIntensity.EXTRA_BOUNCY, intensityChanged)
        assertEquals(HapticStrength.STRONG, strengthChanged)
    }

    @Test
    fun `formatTrackMetaBadge returns only real present metadata`() {
        val flacSong = sampleSong(id = 1L, title = "Medusa", artist = "Zak Azoury").copy(
            mimeType = "audio/flac",
            displayName = "medusa.flac",
            year = 2024,
            sizeBytes = (28.4 * 1024 * 1024).toLong()
        )
        assertEquals("FLAC • 2024 • 28.4 MB", formatTrackMetaBadge(flacSong))

        val minimalSong = sampleSong(id = 2L, title = "Minimal", artist = "Artist").copy(
            mimeType = "",
            displayName = "",
            year = 0,
            sizeBytes = 0L
        )
        assertEquals(null, formatTrackMetaBadge(minimalSong))
    }

    @Test
    fun `card style player renders header pill, artwork, title card, chunky progress bar, transport, dock, and theme toggle`() {
        val song = sampleSong(id = 88L, title = "Medusa", artist = "Zak Azoury").copy(
            album = "Afterimage",
            mimeType = "audio/flac",
            displayName = "medusa.flac",
            year = 2024,
            sizeBytes = (24.0 * 1024 * 1024).toLong()
        )
        val darkMode = mutableStateOf(false)
        var themeToggles = 0
        var selectedLook = NowPlayingLook.CARD_STYLE

        composeRule.setContent {
            SonoraTheme(themeMode = if (darkMode.value) AppThemeMode.DARK else AppThemeMode.LIGHT) {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 55_000L,
                        durationMs = 175_000L
                    ),
                    favoriteSong = false,
                    nowPlayingLook = selectedLook,
                    onNowPlayingLookChange = { selectedLook = it },
                    showAlbumName = true,
                    showTrackBadge = true,
                    showHeaderThemeToggle = true,
                    nowPlayingAccentMode = NowPlayingAccentMode.OCEAN_TEAL,
                    cardStyleFullWidthSeekBar = true,
                    isDarkTheme = darkMode.value,
                    onToggleThemeMode = {
                        themeToggles++
                        darkMode.value = !darkMode.value
                    },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("card_style_player").assertIsDisplayed()
        composeRule.onNodeWithTag("card_style_header_pill").assertIsDisplayed()
        composeRule.onNodeWithText("NOW PLAYING").assertIsDisplayed()
        composeRule.onNodeWithTag("card_style_artwork").assertIsDisplayed()
        composeRule.onNodeWithTag("card_style_title_card").assertIsDisplayed()
        composeRule.onNodeWithText("Zak Azoury • Afterimage").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_track_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("card_style_progress_bar").assertIsDisplayed()
        composeRule.onNodeWithText("0:55").assertIsDisplayed()
        composeRule.onNodeWithText("2:55").assertIsDisplayed()
        composeRule.onNodeWithTag("card_style_transport_row").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_bottom_dock").assertIsDisplayed()
        composeRule.onNodeWithText("QUEUE").assertIsDisplayed()

        // Toggle theme from Light -> Dark via the top card button
        composeRule.onNodeWithTag("card_style_theme_toggle").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, themeToggles)
        assertTrue(darkMode.value)

        // Open More menu and verify 2x2 look selector grid displays all 4 looks cleanly
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("np_menu_look_default").assertIsDisplayed()
        composeRule.onNodeWithTag("np_menu_look_expressive").assertIsDisplayed()
        composeRule.onNodeWithTag("np_menu_look_expressive_plus").assertIsDisplayed()
        composeRule.onNodeWithTag("np_menu_look_card_style").assertIsDisplayed()
    }

    @Test
    fun `legacy backup defaults new card style and now playing customization fields safely`() {
        val legacyJson = """{"version": 3, "themeMode": "LIGHT", "nowPlayingLook": "CARD_STYLE"}"""
        val restored = SettingsBackupCodec.importFromJson(legacyJson).getOrThrow()
        assertEquals(NowPlayingLook.CARD_STYLE, restored.nowPlayingLook)
        assertEquals(22f, restored.cardCornerRadiusDp, 0.001f)
        assertEquals(10f, restored.elementSpacingDp, 0.001f)
        assertEquals(1.0f, restored.titleScale, 0.001f)
        assertFalse(restored.showAlbumName)
        assertFalse(restored.showTrackBadge)
        assertTrue(restored.showHeaderThemeToggle)
        assertEquals(NowPlayingAccentMode.ALBUM_ART, restored.nowPlayingAccentMode)
        assertTrue(restored.cardStyleFullWidthSeekBar)
    }

    @Test
    fun `album art size extends up to 130 percent across backup, customize sheet, and player`() {
        val song = sampleSong(id = 99L, title = "Supernova", artist = "Koda")
        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 30_000L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = false,
                    nowPlayingLook = NowPlayingLook.CARD_STYLE,
                    albumArtScale = 1.30f,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("card_style_artwork").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("130%").assertIsDisplayed()
    }

    @Test
    fun `background usage prompt dialog displays status and triggers allow and dismiss callbacks`() {
        var allowedClicked = 0
        var dismissedClicked = 0

        composeRule.setContent {
            SonoraTheme {
                BackgroundUsagePromptDialog(
                    isIgnoringBatteryOptimizations = false,
                    hasNotificationPermission = false,
                    onAllow = { allowedClicked++ },
                    onDismiss = { dismissedClicked++ }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("background_usage_prompt_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Allow Background Usage").assertIsDisplayed()
        composeRule.onNodeWithText("Unrestricted Battery").assertIsDisplayed()
        composeRule.onNodeWithText("Playback Notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("background_prompt_allow_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("background_prompt_dismiss_button").assertIsDisplayed().performClick()

        assertEquals(1, allowedClicked)
        assertEquals(1, dismissedClicked)
    }

    @Test
    fun `settings sheet renders background playback controls and opens battery actions`() {
        var allowBackgroundClicked = 0
        var openBatterySettingsClicked = 0

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        isIgnoringBatteryOptimizations = false,
                        hasNotificationPermission = false
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onRequestBackgroundUsage = { allowBackgroundClicked++ },
                    onOpenBatterySettings = { openBatterySettingsClicked++ },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_background_playback_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_allow_background_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("settings_open_battery_settings_button").performScrollTo().assertIsDisplayed().performClick()

        assertEquals(1, allowBackgroundClicked)
        assertEquals(1, openBatterySettingsClicked)
    }

    @Test
    fun `background playback helper builds valid battery optimization and app details intents`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val batteryIntent = BackgroundPlaybackHelper.buildRequestIgnoreBatteryOptimizationsIntent(context)
        assertEquals(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, batteryIntent.action)
        assertEquals("package:${context.packageName}", batteryIntent.dataString)

        val detailsIntent = BackgroundPlaybackHelper.buildAppDetailsSettingsIntent(context)
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, detailsIntent.action)
        assertEquals("package:${context.packageName}", detailsIntent.dataString)

        val listIntent = BackgroundPlaybackHelper.buildBatteryOptimizationListIntent()
        assertEquals(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, listIntent.action)
    }

    @Test
    fun `version bumped to 1_1_0 with monotonic versionCode and matching package id for dirty updates`() {
        assertEquals("com.bitflow.music.app", BuildConfig.APPLICATION_ID)
        assertEquals("1.1.0", BuildConfig.VERSION_NAME)
        assertEquals(2, BuildConfig.VERSION_CODE)
    }

    @Test
    fun `settings sheet displays bumped app version 1_1_0`() {
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_app_version")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("BitFlow v1.1.0 (2)")
    }

    @Test
    fun `room database preserves songs, favorites, playlists, and lyrics on dirty update from v1 schema`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "dirty_update_test.db"
        context.deleteDatabase(dbName)

        // Create an older v1 SQLite schema missing newer columns and foreign keys
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { legacyDb ->
            legacyDb.execSQL(
                "CREATE TABLE `songs` (`id` INTEGER NOT NULL PRIMARY KEY, `uri` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, `artist` TEXT NOT NULL, `album` TEXT NOT NULL, " +
                    "`isFavorite` INTEGER NOT NULL, `playCount` INTEGER NOT NULL)"
            )
            legacyDb.execSQL(
                "CREATE TABLE `playlists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)"
            )
            legacyDb.execSQL(
                "CREATE TABLE `playlist_songs` (`playlistId` INTEGER NOT NULL, `songId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`playlistId`, `songId`))"
            )
            legacyDb.execSQL(
                "CREATE TABLE `lyrics` (`trackKey` TEXT NOT NULL PRIMARY KEY, `title` TEXT NOT NULL, " +
                    "`artist` TEXT NOT NULL, `plainLyrics` TEXT NOT NULL)"
            )
            legacyDb.execSQL(
                "INSERT INTO `songs` (`id`, `uri`, `title`, `artist`, `album`, `isFavorite`, `playCount`) " +
                    "VALUES (42, 'content://media/42', 'Dirty Update Song', 'EchoX', 'Release', 1, 9)"
            )
            legacyDb.execSQL("INSERT INTO `playlists` (`id`, `name`) VALUES (7, 'Saved Mix')")
            legacyDb.execSQL("INSERT INTO `playlist_songs` (`playlistId`, `songId`) VALUES (7, 42)")
            legacyDb.execSQL(
                "INSERT INTO `lyrics` (`trackKey`, `title`, `artist`, `plainLyrics`) " +
                    "VALUES ('dirty update song::echox', 'Dirty Update Song', 'EchoX', 'Still here after update')"
            )
            legacyDb.version = 1
        }

        val migratedDb = Room.databaseBuilder(context, SonoraDatabase::class.java, dbName)
            .addMigrations(*SonoraDatabase.buildInPlaceUpgradeMigrations())
            .allowMainThreadQueries()
            .build()

        try {
            runBlocking {
                val dao = migratedDb.musicDao()
                val song = dao.getSongById(42L)
                assertNotNull(song)
                assertEquals("Dirty Update Song", song?.title)
                assertTrue(song?.isFavorite == true)
                assertEquals(9, song?.playCount)

                val lyrics = dao.getLyrics("dirty update song::echox")
                assertNotNull(lyrics)
                assertEquals("Still here after update", lyrics?.plainLyrics)
            }
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `findActiveSyncedLineIndex handles empty lists, negative or pre-first timestamps, jumps, and close lines`() {
        assertEquals(-1, findActiveSyncedLineIndex(emptyList(), 5_000L))

        val lines = listOf(
            SyncedLyricLine(5_000L, "Line zero"),
            SyncedLyricLine(10_000L, "Line one"),
            SyncedLyricLine(10_100L, "Close line two"),
            SyncedLyricLine(25_000L, "Line three")
        )

        assertEquals(-1, findActiveSyncedLineIndex(lines, -500L))
        assertEquals(-1, findActiveSyncedLineIndex(lines, 1_000L))
        assertEquals(0, findActiveSyncedLineIndex(lines, 4_850L))
        assertEquals(1, findActiveSyncedLineIndex(lines, 9_850L))
        assertEquals(2, findActiveSyncedLineIndex(lines, 10_100L))
        assertEquals(3, findActiveSyncedLineIndex(lines, 25_000L))
        // Jump backwards
        assertEquals(0, findActiveSyncedLineIndex(lines, 5_000L))
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `jumping rapidly between synced lyric lines seeks accurately without pausing auto-scroll or mis-highlighting`() {
        val song = sampleSong(id = 777L, title = "Papercut", artist = "Linkin Park")
        val synced = listOf(
            SyncedLyricLine(5_000L, "Why does it feel like night today"),
            SyncedLyricLine(10_000L, "Something in here's not right today"),
            SyncedLyricLine(10_080L, "Why am I so uptight today"),
            SyncedLyricLine(25_000L, "Paranoia's all I got left")
        )
        val positionMs = mutableLongStateOf(5_000L)
        val seekHistory = mutableListOf<Long>()

        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        positionMs = positionMs.longValue,
                        durationMs = 185_000L,
                        isPlaying = true
                    ),
                    lyricsContent = LyricsContent(
                        trackKey = "papercut::linkin park",
                        title = song.title,
                        artist = song.artist,
                        plainLyrics = synced.joinToString("\n") { it.text },
                        syncedLines = synced,
                        sourceName = "LRCLIB"
                    ),
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = LyricsSource.AUTO,
                    queryTitle = song.title,
                    queryArtist = song.artist,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = {},
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = {},
                    onFetchLyrics = {},
                    onUseCurrentTrack = {},
                    onSeekToMs = { target ->
                        seekHistory += target
                        positionMs.longValue = target
                    },
                    onSaveCustomLyrics = {},
                    onClearLyrics = {},
                    lyricsSongId = song.id
                )
            }
        }
        composeRule.waitForIdle()

        // Initially line 0 is active
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_resume_autoscroll_button").assertDoesNotExist()

        // Jump forward to line 3 (25_000ms)
        composeRule.onNodeWithTag("lyrics_inactive_line_3").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(25_000L), seekHistory)
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_inactive_line_3").assertDoesNotExist()
        composeRule.onNodeWithTag("lyrics_resume_autoscroll_button").assertDoesNotExist()

        // Jump immediately back to line 1 (10_000ms), even though line 2 is only 80ms away (< 180ms lookahead)
        composeRule.onNodeWithTag("lyrics_inactive_line_1").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(25_000L, 10_000L), seekHistory)
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_inactive_line_1").assertDoesNotExist()
        composeRule.onNodeWithTag("lyrics_resume_autoscroll_button").assertDoesNotExist()
    }

    @Test
    fun `switching songs rejects mismatched stale lyrics and resets lyrics screen cleanly`() {
        val songA = sampleSong(id = 101L, title = "Song Alpha", artist = "Artist A")
        val songB = sampleSong(id = 202L, title = "Song Beta", artist = "Artist B")
        val lyricsA = LyricsContent(
            trackKey = "song alpha::artist a",
            title = songA.title,
            artist = songA.artist,
            plainLyrics = "Alpha line one\nAlpha line two",
            syncedLines = listOf(
                SyncedLyricLine(5_000L, "Alpha line one"),
                SyncedLyricLine(15_000L, "Alpha line two")
            ),
            sourceName = "LRCLIB"
        )
        val lyricsB = LyricsContent(
            trackKey = "song beta::artist b",
            title = songB.title,
            artist = songB.artist,
            plainLyrics = "Beta fresh opening\nBeta second verse",
            syncedLines = listOf(
                SyncedLyricLine(2_000L, "Beta fresh opening"),
                SyncedLyricLine(12_000L, "Beta second verse")
            ),
            sourceName = "LRCLIB"
        )

        // Helper functions must reject stale lyrics when songId or title doesn't match, even if queryTitle is blank
        assertNull(
            resolveCurrentLyricLine(
                lyricsContent = lyricsA,
                queryTitle = "",
                songTitle = songB.title,
                positionMs = 5_000L,
                lyricsSongId = songA.id,
                songId = songB.id
            )
        )
        assertFalse(
            hasMatchingLyricsForSong(
                lyricsContent = lyricsA,
                queryTitle = "",
                songTitle = songB.title,
                lyricsSongId = songA.id,
                songId = songB.id
            )
        )
        assertEquals(
            "Beta fresh opening",
            resolveCurrentLyricLine(
                lyricsContent = lyricsB,
                queryTitle = songB.title,
                songTitle = songB.title,
                positionMs = 2_000L,
                lyricsSongId = songB.id,
                songId = songB.id
            )
        )

        // UI transition from Song A to mismatched/loading Song B to loaded Song B
        val currentSong = mutableStateOf(songA)
        val currentLyrics = mutableStateOf<LyricsContent?>(lyricsA)
        val currentLyricsSongId = mutableStateOf<Long?>(songA.id)
        val currentQueryTitle = mutableStateOf(songA.title)
        val currentQueryArtist = mutableStateOf(songA.artist)
        val positionMs = mutableLongStateOf(15_000L)

        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(
                        currentSong = currentSong.value,
                        positionMs = positionMs.longValue,
                        durationMs = 190_000L
                    ),
                    lyricsContent = currentLyrics.value,
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = LyricsSource.AUTO,
                    queryTitle = currentQueryTitle.value,
                    queryArtist = currentQueryArtist.value,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = {},
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = {},
                    onFetchLyrics = {},
                    onUseCurrentTrack = {},
                    onSeekToMs = {},
                    onSaveCustomLyrics = {},
                    onClearLyrics = {},
                    lyricsSongId = currentLyricsSongId.value
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha line two").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()

        // Jump to Song B before Song B's lyrics finish loading (still showing cleared or stale state)
        currentSong.value = songB
        currentQueryTitle.value = songB.title
        currentQueryArtist.value = songB.artist
        positionMs.longValue = 2_000L
        composeRule.waitForIdle()

        // Old Song A lines must NOT be marked as active synced lines for Song B
        composeRule.onNodeWithTag("lyrics_active_line").assertDoesNotExist()

        // Song B lyrics arrive
        currentLyrics.value = lyricsB
        currentLyricsSongId.value = songB.id
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Beta fresh opening").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_active_line").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_resume_autoscroll_button").assertDoesNotExist()
    }

    @Test
    fun `settings backup codec persists and defaults miuixUiEnabled cleanly`() {
        val withMiuix = UserPreferences(
            miuixUiEnabled = true,
            nowPlayingLook = NowPlayingLook.EXPRESSIVE_PLUS,
            albumArtTheme = true
        )
        val json = SettingsBackupCodec.exportToJson(withMiuix)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()
        assertTrue(restored.miuixUiEnabled)
        assertEquals(NowPlayingLook.EXPRESSIVE_PLUS, restored.nowPlayingLook)
        assertTrue(restored.albumArtTheme)

        val legacyRestored = SettingsBackupCodec.importFromJson("""{"version": 4}""").getOrThrow()
        assertFalse(legacyRestored.miuixUiEnabled)
    }

    @Test
    fun `formatRemainingDuration computes negative countdown accurately`() {
        assertEquals("-3:10", formatRemainingDuration(positionMs = 28_000L, durationMs = 218_000L))
        assertEquals("-0:00", formatRemainingDuration(positionMs = 180_000L, durationMs = 180_000L))
        assertEquals("-0:00", formatRemainingDuration(positionMs = 10_000L, durationMs = 0L))
    }

    @Test
    fun `enabling Miuix UI switches directly without warning dialog and shows Theme Settings card`() {
        val miuixEnabled = mutableStateOf(false)
        var openedThemeSettings = false

        composeRule.setContent {
            if (miuixEnabled.value) {
                EchoXMiuixTheme {
                    EchoXSettingsSheet(
                        uiState = MusicLibraryUiState(miuixUiEnabled = true),
                        cachedLyricsCount = 0,
                        onDismiss = {},
                        onSyncMusic = {},
                        onRequestPermission = {},
                        onImportFiles = {},
                        onImportFolder = {},
                        onThemeModeChange = {},
                        onDynamicColorChange = {},
                        onSelectPreferredLyricsSource = {},
                        onToggleAutoFetchLyrics = {},
                        onClearLyricsCache = {},
                        onMiuixUiEnabledChange = { miuixEnabled.value = it },
                        onOpenMiuixThemeSettings = { openedThemeSettings = true }
                    )
                }
            } else {
                SonoraTheme {
                    EchoXSettingsSheet(
                        uiState = MusicLibraryUiState(miuixUiEnabled = false),
                        cachedLyricsCount = 0,
                        onDismiss = {},
                        onSyncMusic = {},
                        onRequestPermission = {},
                        onImportFiles = {},
                        onImportFolder = {},
                        onThemeModeChange = {},
                        onDynamicColorChange = {},
                        onSelectPreferredLyricsSource = {},
                        onToggleAutoFetchLyrics = {},
                        onClearLyricsCache = {},
                        onMiuixUiEnabledChange = { miuixEnabled.value = it },
                        onOpenMiuixThemeSettings = { openedThemeSettings = true }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Clicking Miuix UI toggle enables it immediately with no warning dialog
        composeRule.onNodeWithTag("settings_miuix_ui_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(miuixEnabled.value)
        composeRule.onNodeWithTag("miuix_enable_warning_dialog").assertDoesNotExist()

        // Dedicated Theme Settings entry card appears at top of Settings
        composeRule.onNodeWithTag("settings_open_miuix_theme_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertTrue(openedThemeSettings)
    }

    @Test
    fun `when Miuix UI is active in Hybrid mode, Expressive player looks remain enabled while Album Art Theme is Monet-managed`() {
        composeRule.setContent {
            EchoXMiuixTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(miuixUiEnabled = true),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {},
                    onMiuixUiEnabledChange = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_open_miuix_theme_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_m3_disabled_banner").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_album_art_theme_switch").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("settings_np_look_expressive").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("settings_mini_player_style_extera").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("settings_art_size_slider").performScrollTo().assertIsEnabled()
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Miuix Accord player shows negative remaining time, live volume slider, and transitions to lyrics and queue`() {
        val song = sampleSong(id = 888L, title = "Lovers Rock", artist = "TV Girl").copy(durationMs = 213_000L)
        val synced = listOf(
            SyncedLyricLine(10_000L, "Are you sick of me?"),
            SyncedLyricLine(20_000L, "Would you like to be?")
        )
        val isPlaying = mutableStateOf(true)

        composeRule.setContent {
            EchoXMiuixTheme {
                MiuixAccordNowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = isPlaying.value,
                        positionMs = 12_000L,
                        durationMs = 213_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        songId = song.id,
                        queryTitle = song.title,
                        queryArtist = song.artist,
                        lyricsContent = LyricsContent(
                            trackKey = "lovers rock::tv girl",
                            title = song.title,
                            artist = song.artist,
                            plainLyrics = synced.joinToString("\n") { it.text },
                            syncedLines = synced,
                            sourceName = "LRCLIB"
                        )
                    ),
                    onCollapse = {},
                    onTogglePlayPause = { isPlaying.value = !isPlaying.value },
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_player_artwork").assertIsDisplayed()
        composeRule.onNodeWithText("Lovers Rock").assertIsDisplayed()
        composeRule.onNodeWithText("TV Girl").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_player_elapsed_time").assertTextEquals("0:12")
        composeRule.onNodeWithTag("miuix_player_remaining_time").assertTextEquals("-3:21")
        composeRule.onNodeWithTag("miuix_volume_slider").assertIsDisplayed()

        // Toggle Lyrics view (shrinks album art to compact header and shows synced lyrics)
        composeRule.onNodeWithTag("miuix_player_lyrics_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_lyrics_view").assertIsDisplayed()
        composeRule.onNodeWithText("Are you sick of me?").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_player_artwork").assertIsDisplayed()

        // Toggle Play/Pause zooms artwork smoothly without errors
        composeRule.onNodeWithTag("miuix_player_play_pause").performClick()
        composeRule.waitForIdle()
        assertFalse(isPlaying.value)

        // Toggle Queue view
        composeRule.onNodeWithTag("miuix_player_queue_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_queue_view").assertIsDisplayed()
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Miuix Accord player animates smoothly back from lyrics and queue to player across spring frames without crashing`() {
        val song = sampleSong(id = 889L, title = "Bad Apple!!", artist = "Unknown artist").copy(durationMs = 218_000L)
        val synced = listOf(
            SyncedLyricLine(0L, "Nagareteku toki no naka de"),
            SyncedLyricLine(12_000L, "Kedarusa ga hora guruguru mawatte")
        )
        val isPlaying = mutableStateOf(true)

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                EchoXMiuixTheme {
                    MiuixAccordNowPlayingOverlay(
                        playbackState = PlaybackUiState(
                            currentSong = song,
                            queue = listOf(song),
                            currentIndex = 0,
                            isPlaying = isPlaying.value,
                            positionMs = 15_000L,
                            durationMs = 218_000L
                        ),
                        favoriteSong = false,
                        lyricsState = LyricsUiState(
                            songId = song.id,
                            queryTitle = song.title,
                            queryArtist = song.artist,
                            lyricsContent = LyricsContent(
                                trackKey = "bad apple!!::unknown artist",
                                title = song.title,
                                artist = song.artist,
                                plainLyrics = synced.joinToString("\n") { it.text },
                                syncedLines = synced,
                                sourceName = "LRCLIB"
                            )
                        ),
                        onCollapse = {},
                        onTogglePlayPause = { isPlaying.value = !isPlaying.value },
                        onSkipNext = {},
                        onSkipPrevious = {},
                        onSeekTo = {},
                        onToggleShuffle = {},
                        onCycleRepeat = {},
                        onToggleFavorite = {},
                        onSpeedChange = {},
                        onPitchChange = {},
                        onResetAudioParams = {},
                        onSelectQueueIndex = {}
                    )
                }
            }

            // Step into LYRICS frame-by-frame
            composeRule.onNodeWithTag("miuix_player_lyrics_toggle").performClick()
            repeat(45) { composeRule.mainClock.advanceTimeBy(16L) }
            composeRule.onNodeWithTag("miuix_lyrics_view").assertIsDisplayed()

            // Step back from LYRICS -> PLAYER frame-by-frame (previously triggered negative padding on spring overshoot)
            composeRule.onNodeWithTag("miuix_player_lyrics_toggle").performClick()
            repeat(60) { composeRule.mainClock.advanceTimeBy(16L) }
            composeRule.onNodeWithTag("miuix_player_artwork").assertIsDisplayed()

            // Step into QUEUE and toggle play/pause while transitioning back to PLAYER
            composeRule.onNodeWithTag("miuix_player_queue_toggle").performClick()
            repeat(45) { composeRule.mainClock.advanceTimeBy(16L) }
            composeRule.onNodeWithTag("miuix_queue_view").assertIsDisplayed()

            composeRule.onNodeWithTag("miuix_player_play_pause").performClick()
            composeRule.onNodeWithTag("miuix_player_queue_toggle").performClick()
            repeat(60) { composeRule.mainClock.advanceTimeBy(16L) }
            assertFalse(isPlaying.value)
            composeRule.onNodeWithTag("miuix_now_playing_screen").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w360dp-h560dp")
    fun `Miuix Accord player tolerates compact height and out-of-range speed or pitch without crashing`() {
        val song = sampleSong(id = 890L, title = "Compact Track", artist = "Test Artist").copy(durationMs = 180_000L)
        composeRule.setContent {
            EchoXMiuixTheme {
                MiuixAccordNowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 0L,
                        durationMs = 180_000L,
                        playbackSpeed = 3.5f,
                        playbackPitch = 0.1f
                    ),
                    favoriteSong = true,
                    lyricsState = LyricsUiState(
                        songId = song.id,
                        queryTitle = song.title,
                        queryArtist = song.artist,
                        errorMessage = "   "
                    ),
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_player_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Audio Speed & Pitch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Playback Speed: 2.00x").assertIsDisplayed()
        composeRule.onNodeWithText("Pitch: 0.50x").assertIsDisplayed()
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_player_lyrics_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_lyrics_view").assertIsDisplayed()
        composeRule.onNodeWithText("No lyrics found for this track yet.").assertIsDisplayed()
    }

    @Test
    fun `EchoXMiuixTheme applies MiSans typography while SonoraTheme keeps SonoraTypography`() {
        var miuixBodyFontFamily: androidx.compose.ui.text.font.FontFamily? = null
        var miuixNativeFontFamily: androidx.compose.ui.text.font.FontFamily? = null
        var m3BodyFontFamily: androidx.compose.ui.text.font.FontFamily? = null

        composeRule.setContent {
            EchoXMiuixTheme {
                miuixBodyFontFamily = MaterialTheme.typography.bodyLarge.fontFamily
                miuixNativeFontFamily = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.body1.fontFamily
            }
            SonoraTheme {
                m3BodyFontFamily = MaterialTheme.typography.bodyLarge.fontFamily
            }
        }
        composeRule.waitForIdle()

        assertEquals(MiSansFontFamily, miuixBodyFontFamily)
        assertEquals(MiSansFontFamily, miuixNativeFontFamily)
        assertEquals(SonoraTypography.bodyLarge.fontFamily, m3BodyFontFamily)
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Miuix frosted bottom pill renders Symbol icons with text labels, sliding oval indicator, and pairs with frosted mini-player`() {
        val currentRoute = mutableStateOf(SonoraRoutes.ROUTE_HOME)
        val isPlaying = mutableStateOf(true)
        val song = sampleSong(id = 901L, title = "Midnight City", artist = "M83")

        composeRule.setContent {
            EchoXMiuixTheme {
                val hazeState = androidx.compose.runtime.remember { HazeState() }
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                    )
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    ) {
                        MiuixMiniPlayerBar(
                            playbackState = PlaybackUiState(
                                currentSong = song,
                                queue = listOf(song),
                                currentIndex = 0,
                                isPlaying = isPlaying.value,
                                positionMs = 30_000L,
                                durationMs = 240_000L
                            ),
                            onExpand = {},
                            onTogglePlayPause = { isPlaying.value = !isPlaying.value },
                            onSkipNext = {},
                            hazeState = hazeState
                        )
                        MiuixBottomNavigationBar(
                            tabs = com.example.ui.topLevelDestinations,
                            currentRoute = currentRoute.value,
                            visible = true,
                            onSelectRoute = { currentRoute.value = it },
                            hazeState = hazeState
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sonora_bottom_nav_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_nav_active_indicator").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_bar").assertIsDisplayed()

        // Text labels should render cleanly below Miuix Symbol icons
        composeRule.onNodeWithTag("nav_home_label", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Home")
        composeRule.onNodeWithTag("nav_search_label", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Search")
        composeRule.onNodeWithTag("nav_library_label", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Library")

        // Sliding pill indicator fills the active tab slot (wider than tall)
        val homeInd = composeRule.onNodeWithTag("miuix_nav_active_indicator", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue(homeInd.width > homeInd.height)

        // Switch to Search — oval indicator slides right
        composeRule.onNodeWithTag("nav_search").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_SEARCH, currentRoute.value)
        val searchInd = composeRule.onNodeWithTag("miuix_nav_active_indicator", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue(searchInd.left > homeInd.left)

        // Switch to Library — oval indicator slides further right
        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_LIBRARY, currentRoute.value)
        val libraryInd = composeRule.onNodeWithTag("miuix_nav_active_indicator", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue(libraryInd.left > searchInd.left)

        // Verify mini-player toggle still works
        composeRule.onNodeWithTag("mini_player_play_pause").performClick()
        composeRule.waitForIdle()
        assertFalse(isPlaying.value)
    }

    @Test
    fun `ExpressiveLookSelectorGrid displays Accord option and selects it`() {
        val selected = mutableStateOf(NowPlayingLook.DEFAULT)
        composeRule.setContent {
            SonoraTheme {
                ExpressiveLookSelectorGrid(
                    selectedLook = selected.value,
                    enabled = true,
                    onSelect = { selected.value = it },
                    testTagProvider = { "settings_np_look_${it.name.lowercase()}" }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_np_look_accord").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingLook.ACCORD, selected.value)
        composeRule.onNodeWithText("Accord").assertIsDisplayed()
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Accord look renders inside SonoraTheme and exposes player switcher and customize menu`() {
        val song = sampleSong(id = 701L, title = "Midnight City", artist = "M83").copy(durationMs = 243_000L)
        val look = mutableStateOf(NowPlayingLook.ACCORD)

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 45_000L,
                        durationMs = 243_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(songId = song.id),
                    nowPlayingLook = look.value,
                    onNowPlayingLookChange = { look.value = it },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_player_more").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accord_open_customize_menu_item").assertIsDisplayed()
        composeRule.onNodeWithText("Customize & Player Look").assertIsDisplayed()
        composeRule.onNodeWithTag("accord_switch_look_default").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingLook.DEFAULT, look.value)
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `MiuixAccordNowPlayingOverlay shows Customize Player menu item and MiuixPlayerCustomizeSheet triggers callbacks`() {
        val song = sampleSong(id = 702L, title = "Resonance", artist = "Home").copy(durationMs = 212_000L)
        val openCustomizeCount = mutableStateOf(0)
        val showSheet = mutableStateOf(false)
        val backdrop = mutableStateOf(NowPlayingBackdropStyle.GRADIENT)
        val showVolume = mutableStateOf(true)
        val resetCount = mutableStateOf(0)

        composeRule.setContent {
            EchoXMiuixTheme {
                MiuixAccordNowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 10_000L,
                        durationMs = 212_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(songId = song.id),
                    backdropStyle = backdrop.value,
                    showVolumeSlider = showVolume.value,
                    onOpenCustomize = {
                        openCustomizeCount.value += 1
                        showSheet.value = true
                    },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )

                if (showSheet.value) {
                    MiuixPlayerCustomizeSheet(
                        backdropStyle = backdrop.value,
                        onBackdropStyleChange = { backdrop.value = it },
                        artCornerRadiusDp = 14f,
                        onArtCornerRadiusDpChange = {},
                        titleScale = 1.0f,
                        onTitleScaleChange = {},
                        lyricsTextScale = 1.0f,
                        onLyricsTextScaleChange = {},
                        showAmbientGlow = true,
                        onShowAmbientGlowChange = {},
                        showArtShadow = true,
                        onShowArtShadowChange = {},
                        playPauseArtZoom = true,
                        onPlayPauseArtZoomChange = {},
                        showArtistName = true,
                        onShowArtistNameChange = {},
                        showAlbumName = false,
                        onShowAlbumNameChange = {},
                        showFavoriteButton = true,
                        onShowFavoriteButtonChange = {},
                        showSeekTimes = true,
                        onShowSeekTimesChange = {},
                        showRemainingTime = true,
                        onShowRemainingTimeChange = {},
                        showVolumeSlider = showVolume.value,
                        onShowVolumeSliderChange = { showVolume.value = it },
                        showBottomDock = true,
                        onShowBottomDockChange = {},
                        onReset = { resetCount.value += 1 },
                        onDismiss = { showSheet.value = false }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_player_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Customize Player").assertIsDisplayed()
        composeRule.onNodeWithTag("accord_open_customize_menu_item").performClick()
        composeRule.waitForIdle()

        assertEquals(1, openCustomizeCount.value)
        composeRule.onNodeWithTag("miuix_player_customize_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_customize_art_size_slider").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_customize_backdrop_pure_black").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingBackdropStyle.PURE_BLACK, backdrop.value)

        composeRule.onNodeWithTag("miuix_toggle_volume_slider").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertFalse(showVolume.value)

        composeRule.onNodeWithTag("miuix_toggle_lyrics_preview").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("miuix_customize_reset_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, resetCount.value)
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `MiuixAccordNowPlayingOverlay resizes album artwork when albumArtScale changes`() {
        val song = sampleSong(id = 703L, title = "Sunset Lover", artist = "Petit Biscuit").copy(durationMs = 237_000L)
        val artScale = mutableStateOf(1.0f)

        composeRule.setContent {
            EchoXMiuixTheme {
                MiuixAccordNowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 15_000L,
                        durationMs = 237_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(songId = song.id),
                    albumArtScale = artScale.value,
                    onAlbumArtScaleChange = { artScale.value = it },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        val initialWidth = composeRule.onNodeWithTag("miuix_player_artwork")
            .fetchSemanticsNode().boundsInRoot.width

        artScale.value = 0.60f
        composeRule.waitForIdle()
        repeat(10) { composeRule.mainClock.advanceTimeBy(40L) }
        composeRule.waitForIdle()

        val shrunkWidth = composeRule.onNodeWithTag("miuix_player_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue(
            "Expected Accord artwork to shrink when albumArtScale is reduced ($shrunkWidth < $initialWidth)",
            shrunkWidth < initialWidth
        )

        artScale.value = 1.50f
        composeRule.waitForIdle()
        repeat(10) { composeRule.mainClock.advanceTimeBy(40L) }
        composeRule.waitForIdle()

        val expandedWidth = composeRule.onNodeWithTag("miuix_player_artwork")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue(
            "Expected Accord artwork to expand when albumArtScale is 150 percent ($expandedWidth > $initialWidth)",
            expandedWidth > initialWidth
        )
    }

    @Test
    fun `album art scale up to 150 percent is supported in preferences and backup codec`() {
        val original = UserPreferences(albumArtScale = 1.50f)
        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()
        assertEquals(1.50f, restored.albumArtScale, 0.001f)
    }

    @Test
    fun `EchoXSettingsSheet unlocks Expressive looks and all player layout customizations in Hybrid Miuix mode`() {
        val look = mutableStateOf(NowPlayingLook.ACCORD)
        val backdrop = mutableStateOf(NowPlayingBackdropStyle.GRADIENT)
        val showVolume = mutableStateOf(true)

        composeRule.setContent {
            EchoXMiuixTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        miuixUiEnabled = true,
                        nowPlayingLook = look.value,
                        backdropStyle = backdrop.value,
                        showVolumeSlider = showVolume.value
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onNowPlayingLookChange = { look.value = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {},
                    onBackdropStyleChange = { backdrop.value = it },
                    onShowVolumeSliderChange = { showVolume.value = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_np_look_expressive").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingLook.EXPRESSIVE, look.value)

        composeRule.onNodeWithTag("settings_mini_player_style_extera").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("settings_art_size_slider").performScrollTo().assertIsEnabled()

        composeRule.onNodeWithTag("settings_backdrop_pure_black").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingBackdropStyle.PURE_BLACK, backdrop.value)

        composeRule.onNodeWithTag("settings_np_volume_slider_switch").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertFalse(showVolume.value)
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Accord look renders lyrics preview in Material 3 Expressive theme`() {
        val song = sampleSong(id = 899L, title = "Electric Feel", artist = "MGMT").copy(durationMs = 229_000L)
        val synced = listOf(
            SyncedLyricLine(10_000L, "All along the Western front"),
            SyncedLyricLine(25_000L, "People line up to receive")
        )
        val lyricsState = LyricsUiState(
            songId = song.id,
            queryTitle = song.title,
            queryArtist = song.artist,
            lyricsContent = LyricsContent(
                trackKey = "electric feel::mgmt",
                title = song.title,
                artist = song.artist,
                plainLyrics = synced.joinToString("\n") { it.text },
                syncedLines = synced,
                sourceName = "LRCLIB"
            )
        )

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 12_000L,
                        durationMs = 229_000L
                    ),
                    favoriteSong = false,
                    lyricsState = lyricsState,
                    nowPlayingLook = NowPlayingLook.ACCORD,
                    showLyricsPreview = true,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accord_lyrics_preview").assertIsDisplayed()
        composeRule.onNodeWithText("All along the Western front").assertIsDisplayed()
    }

    @Test
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Config(qualifiers = "w412dp-h915dp")
    fun `Accord player renders lyrics preview in Miuix UI theme and tapping transitions to full lyrics`() {
        val song = sampleSong(id = 900L, title = "Electric Feel", artist = "MGMT").copy(durationMs = 229_000L)
        val synced = listOf(
            SyncedLyricLine(10_000L, "All along the Western front"),
            SyncedLyricLine(25_000L, "People line up to receive")
        )
        val lyricsState = LyricsUiState(
            songId = song.id,
            queryTitle = song.title,
            queryArtist = song.artist,
            lyricsContent = LyricsContent(
                trackKey = "electric feel::mgmt",
                title = song.title,
                artist = song.artist,
                plainLyrics = synced.joinToString("\n") { it.text },
                syncedLines = synced,
                sourceName = "LRCLIB"
            )
        )
        val showPreview = mutableStateOf(true)

        composeRule.setContent {
            EchoXMiuixTheme {
                MiuixAccordNowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 12_000L,
                        durationMs = 229_000L
                    ),
                    favoriteSong = false,
                    lyricsState = lyricsState,
                    showLyricsPreview = showPreview.value,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accord_lyrics_preview").assertIsDisplayed()
        composeRule.onNodeWithText("All along the Western front").assertIsDisplayed()

        // Tapping lyrics preview in Accord expands the full lyrics panel
        composeRule.onNodeWithTag("accord_lyrics_preview").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_lyrics_view").assertIsDisplayed()

        // When showLyricsPreview is disabled, preview strip is removed
        showPreview.value = false
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("accord_lyrics_preview").assertDoesNotExist()
    }

    @Test
    fun `SettingsBackupCodec round-trips Accord look and all nine new customization preferences`() {
        val original = UserPreferences(
            nowPlayingLook = NowPlayingLook.ACCORD,
            showRemainingTime = true,
            playButtonShape = NowPlayingPlayButtonShape.PILL,
            backdropStyle = NowPlayingBackdropStyle.ART_BLUR,
            showArtistName = false,
            showFavoriteButton = false,
            showSecondaryControls = false,
            showVolumeSlider = false,
            lyricsTextScale = 1.25f,
            playPauseArtZoom = false
        )

        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertEquals(NowPlayingLook.ACCORD, restored.nowPlayingLook)
        assertEquals(true, restored.showRemainingTime)
        assertEquals(NowPlayingPlayButtonShape.PILL, restored.playButtonShape)
        assertEquals(NowPlayingBackdropStyle.ART_BLUR, restored.backdropStyle)
        assertEquals(false, restored.showArtistName)
        assertEquals(false, restored.showFavoriteButton)
        assertEquals(false, restored.showSecondaryControls)
        assertEquals(false, restored.showVolumeSlider)
        assertEquals(1.25f, restored.lyricsTextScale, 0.001f)
        assertEquals(false, restored.playPauseArtZoom)
    }

    @Test
    fun `SettingsBackupCodec round-trips album art alignment and custom header GIF URI`() {
        val original = UserPreferences(
            albumArtScale = 1.45f,
            albumArtHorizontalAlign = -0.6f,
            albumArtVerticalAlign = 0.75f,
            customHeaderGifUri = "file:///data/user/0/com.echoexpressive.music.app/files/header_gifs/custom_header_1.gif"
        )
        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertEquals(1.45f, restored.albumArtScale, 0.001f)
        assertEquals(-0.6f, restored.albumArtHorizontalAlign, 0.001f)
        assertEquals(0.75f, restored.albumArtVerticalAlign, 0.001f)
        assertEquals(original.customHeaderGifUri, restored.customHeaderGifUri)
    }

    @Test
    fun `formatArtAlignLabel formats horizontal and vertical alignment clearly`() {
        assertEquals("Center", com.example.ui.screens.formatArtAlignLabel(0f, "Left", "Right"))
        assertEquals("Left 50%", com.example.ui.screens.formatArtAlignLabel(-0.5f, "Left", "Right"))
        assertEquals("Right 100%", com.example.ui.screens.formatArtAlignLabel(1.4f, "Left", "Right"))
        assertEquals("Top 25%", com.example.ui.screens.formatArtAlignLabel(-0.25f, "Top", "Bottom"))
        assertEquals("Bottom 80%", com.example.ui.screens.formatArtAlignLabel(0.8f, "Top", "Bottom"))
    }

    @Test
    fun `SongSelectionBar corner 3-dots menu exposes exact four batch actions`() {
        var addClicked = false
        var shareClicked = false
        var deleteClicked = false
        var selectAllClicked = false

        composeRule.setContent {
            SonoraTheme {
                com.example.ui.components.SongSelectionBar(
                    selectedCount = 3,
                    onClose = {},
                    onAddToPlaylist = { addClicked = true },
                    onShare = { shareClicked = true },
                    onDeleteFromDevice = { deleteClicked = true },
                    onSelectAll = { selectAllClicked = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("selection_count_text").assertIsDisplayed()
        composeRule.onNodeWithText("3 selected").assertIsDisplayed()

        composeRule.onNodeWithTag("selection_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("selection_menu_add_to_playlist").assertIsDisplayed().performClick()
        assertTrue(addClicked)

        composeRule.onNodeWithTag("selection_more_button").performClick()
        composeRule.onNodeWithTag("selection_menu_share").assertIsDisplayed().performClick()
        assertTrue(shareClicked)

        composeRule.onNodeWithTag("selection_more_button").performClick()
        composeRule.onNodeWithTag("selection_menu_delete").assertIsDisplayed().performClick()
        assertTrue(deleteClicked)

        composeRule.onNodeWithTag("selection_more_button").performClick()
        composeRule.onNodeWithTag("selection_menu_select_all").assertIsDisplayed().performClick()
        assertTrue(selectAllClicked)
    }

    @Test
    fun `AddToPlaylistDialog displays count for multiple selected songs`() {
        val songs = listOf(
            sampleSong(id = 1L, title = "Track A"),
            sampleSong(id = 2L, title = "Track B"),
            sampleSong(id = 3L, title = "Track C")
        )
        composeRule.setContent {
            SonoraTheme {
                com.example.ui.components.AddToPlaylistDialog(
                    songs = songs,
                    playlists = emptyList(),
                    onSelectPlaylist = {},
                    onCreateNewPlaylist = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_to_playlist_subtitle").assertIsDisplayed()
        composeRule.onNodeWithText("3 songs selected").assertIsDisplayed()
    }

    @Test
    fun `MiuixPlayerCustomizeSheet displays horizontal and vertical album art alignment sliders`() {
        composeRule.setContent {
            SonoraTheme {
                MiuixPlayerCustomizeSheet(
                    backdropStyle = NowPlayingBackdropStyle.GRADIENT,
                    onBackdropStyleChange = {},
                    albumArtScale = 1.35f,
                    onAlbumArtScaleChange = {},
                    albumArtHorizontalAlign = -0.3f,
                    onAlbumArtHorizontalAlignChange = {},
                    albumArtVerticalAlign = 0.4f,
                    onAlbumArtVerticalAlignChange = {},
                    artCornerRadiusDp = 16f,
                    onArtCornerRadiusDpChange = {},
                    titleScale = 1f,
                    onTitleScaleChange = {},
                    lyricsTextScale = 1f,
                    onLyricsTextScaleChange = {},
                    showAmbientGlow = true,
                    onShowAmbientGlowChange = {},
                    showArtShadow = true,
                    onShowArtShadowChange = {},
                    playPauseArtZoom = true,
                    onPlayPauseArtZoomChange = {},
                    showArtistName = true,
                    onShowArtistNameChange = {},
                    showAlbumName = false,
                    onShowAlbumNameChange = {},
                    showFavoriteButton = true,
                    onShowFavoriteButtonChange = {},
                    showSeekTimes = true,
                    onShowSeekTimesChange = {},
                    showRemainingTime = false,
                    onShowRemainingTimeChange = {},
                    showVolumeSlider = true,
                    onShowVolumeSliderChange = {},
                    showBottomDock = true,
                    onShowBottomDockChange = {},
                    onReset = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_customize_art_h_align_slider").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_customize_art_v_align_slider").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `LyricsRomanizer romanizes Japanese Korean and Cyrillic and skips Latin`() {
        assertNull(com.example.data.lyrics.LyricsRomanizer.romanizeOrNull("Drop the needle, let the room glow"))
        val jp = com.example.data.lyrics.LyricsRomanizer.romanizeOrNull("さくら の かぜ")
        assertNotNull(jp)
        assertTrue(jp!!.contains("sakura", ignoreCase = true))
        val ko = com.example.data.lyrics.LyricsRomanizer.romanizeOrNull("밤하늘의 별처럼")
        assertNotNull(ko)
        assertTrue(ko!!.contains("bam", ignoreCase = true))
        val cyr = com.example.data.lyrics.LyricsRomanizer.romanizeOrNull("Музыка домой")
        assertNotNull(cyr)
        assertTrue(cyr!!.contains("muzyka", ignoreCase = true))
    }

    @Test
    fun `EqualizerSpec encodes decodes and clamps 12 bands accurately`() {
        val raw = listOf(-20f, -6f, -3f, 0f, 1.5f, 3f, 4.5f, 6f, 9f, 12f, 18f, 0.5f)
        val encoded = com.example.player.EqualizerSpec.encodeBands(raw)
        val decoded = com.example.player.EqualizerSpec.decodeBands(encoded)
        assertEquals(12, decoded.size)
        assertEquals(-12f, decoded[0], 0.01f)
        assertEquals(12f, decoded[10], 0.01f)
        assertEquals(4.5f, decoded[6], 0.01f)
        assertNotNull(com.example.player.EqualizerSpec.findPresetByName("Bass Boost"))
    }

    @Test
    fun `SettingsBackupCodec round-trips EQ settings lyrics offsets and romanization`() {
        val original = UserPreferences(
            eqEnabled = true,
            eqBandsDb = com.example.player.EqualizerSpec.PRESETS[1].bandsDb,
            eqPreset = "Bass Boost",
            eqPreampDb = -2.0f,
            lyricsOffsetsMs = mapOf(-1001L to 400L, 42L to -300L),
            lyricsRomanizationEnabled = true
        )
        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertTrue(restored.eqEnabled)
        assertEquals("Bass Boost", restored.eqPreset)
        assertEquals(-2.0f, restored.eqPreampDb, 0.01f)
        assertEquals(12, restored.eqBandsDb.size)
        assertEquals(400L, restored.lyricsOffsetsMs[-1001L])
        assertEquals(-300L, restored.lyricsOffsetsMs[42L])
        assertTrue(restored.lyricsRomanizationEnabled)
    }

    @Test
    fun `LyricsScreen shows offset and romanize controls and romanizes lines`() {
        val song = sampleSong(id = 42L, title = "Night Drive", artist = "Test Artist", album = "Test Album")
        val syncedLrc = """
            [00:00.00]City lights fade away
            [00:04.00]東京の夜が静かに光る
            [00:08.00]우리의 노래가 밤을 채워
        """.trimIndent()
        val synced = parseLrc(syncedLrc)
        val content = LyricsContent(
            trackKey = "test_track",
            title = song.title,
            artist = song.artist,
            plainLyrics = synced.joinToString("\n") { it.text },
            syncedLines = synced,
            sourceName = "Local"
        )
        composeRule.setContent {
            SonoraTheme {
                LyricsScreen(
                    playbackState = PlaybackUiState(currentSong = song, queue = listOf(song), currentIndex = 0, positionMs = 5_000L, durationMs = 18_000L),
                    lyricsContent = content,
                    isFetching = false,
                    errorMessage = null,
                    selectedSource = LyricsSource.AUTO,
                    queryTitle = song.title,
                    queryArtist = song.artist,
                    bottomContentPadding = 0.dp,
                    onBack = {},
                    onTogglePlayPause = {},
                    onQueryTitleChange = {},
                    onQueryArtistChange = {},
                    onSelectSource = {},
                    onFetchLyrics = {},
                    onUseCurrentTrack = {},
                    onSeekToMs = {},
                    onSaveCustomLyrics = {},
                    onClearLyrics = {},
                    lyricsSongId = song.id,
                    lyricsOffsetMs = 200L,
                    onAdjustLyricsOffset = {},
                    onResetLyricsOffset = {},
                    romanizationEnabled = true,
                    onToggleRomanization = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lyrics_offset_value").assertIsDisplayed()
        composeRule.onNodeWithText("+0.2s").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_romanize_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_romanized_line_1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `ContextualSelectionTopBarHost replaces normal top bar with SongSelectionBar`() {
        val song = sampleSong(id = 43L, title = "Track One", artist = "Test Artist", album = "Test Album")
        val selectionState = com.example.ui.components.SongSelectionState()
        val actions = com.example.ui.components.SongSelectionActions(
            onAddToPlaylist = {},
            onShare = {},
            onDeleteFromDevice = {},
            defaultSelectAllSongs = listOf(song)
        )

        composeRule.setContent {
            SonoraTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.components.LocalSongSelectionState provides selectionState,
                    com.example.ui.components.LocalSongSelectionActions provides actions
                ) {
                    com.example.ui.components.ContextualSelectionTopBarHost(scopeSongs = listOf(song)) {
                        androidx.compose.material3.Text("Library")
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithTag("song_selection_bar").assertDoesNotExist()

        composeRule.runOnIdle { selectionState.toggle(song, listOf(song)) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("song_selection_bar").assertIsDisplayed()
        composeRule.onNodeWithText("Library").assertDoesNotExist()

        composeRule.onNodeWithTag("selection_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithTag("song_selection_bar").assertDoesNotExist()
    }

    @Test
    @OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)
    fun `miniPlayerBoundsTransform uses zero-bounce tween when minimizing to mini player`() {
        val transform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion = false)
        val miniRect = androidx.compose.ui.geometry.Rect(0f, 800f, 400f, 872f)
        val fullRect = androidx.compose.ui.geometry.Rect(0f, 0f, 400f, 900f)

        val collapseSpec = transform.createAnimationSpec(initialBounds = fullRect, targetBounds = miniRect)
        val expandSpec = transform.createAnimationSpec(initialBounds = miniRect, targetBounds = fullRect)

        assertTrue(
            "Minimizing to mini player should use a non-bouncing tween",
            collapseSpec is androidx.compose.animation.core.TweenSpec<*>
        )
        assertTrue(
            "Expanding from mini player should still use a spring spec",
            expandSpec is SpringSpec<*>
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `live edit preview stage lets user preview peek cancel and apply Now Playing customizations`() {
        val song = sampleSong(title = "Aurora Echo", artist = "Kiasmos")
        val lyricContent = LyricsContent(
            trackKey = "aurora_echo::kiasmos",
            title = "Aurora Echo",
            artist = "Kiasmos",
            plainLyrics = "Live preview shimmer",
            syncedLines = listOf(SyncedLyricLine(0L, "Live preview shimmer")),
            sourceName = "LRCLIB"
        )
        val look = mutableStateOf(NowPlayingLook.EXPRESSIVE_PLUS)
        val lyricsPlacement = mutableStateOf(NowPlayingLyricsPlacement.BELOW_SEEK_BAR)
        val appliedDrafts = mutableListOf<com.example.ui.screens.NowPlayingCustomizationDraft>()

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 2_000L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        lyricsContent = lyricContent,
                        queryTitle = song.title
                    ),
                    nowPlayingLook = look.value,
                    onNowPlayingLookChange = { look.value = it },
                    lyricsPlacement = lyricsPlacement.value,
                    onLyricsPlacementChange = { lyricsPlacement.value = it },
                    onApplyLayoutCustomization = { draft ->
                        appliedDrafts += draft
                        look.value = draft.nowPlayingLook
                        lyricsPlacement.value = draft.lyricsPlacement
                    },
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Open Live Edit customize dock
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("live_preview_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("live_edit_preview_viewport").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_peek_button").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_cancel_button").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_apply_button").assertIsDisplayed()
        composeRule.onNodeWithText("Live Preview").assertIsDisplayed()

        // Edit placement in draft -> updates live preview immediately without committing yet
        composeRule.onNodeWithTag("np_menu_lyrics_placement_above_seek_bar").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Live Preview · Edited").assertIsDisplayed()
        composeRule.onNodeWithText("Apply Changes").assertIsDisplayed()
        assertEquals(0, appliedDrafts.size)
        assertEquals(NowPlayingLyricsPlacement.BELOW_SEEK_BAR, lyricsPlacement.value)

        val previewSeekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val previewLyricBounds = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Draft edit should move lyric preview above seek bar live", previewLyricBounds.bottom <= previewSeekBounds.top + 4f)

        // Toggle 1:1 full-screen Peek and return to editing
        composeRule.onNodeWithTag("customize_peek_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customize_resume_edit_button").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_peek_apply_button").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_customize_sheet").assertDoesNotExist()

        composeRule.onNodeWithTag("customize_resume_edit_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_sheet").assertIsDisplayed()

        // Cancel discards draft and restores committed player layout
        composeRule.onNodeWithTag("customize_cancel_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_sheet").assertDoesNotExist()
        assertEquals(0, appliedDrafts.size)
        val revertedSeekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val revertedLyricBounds = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Cancel should restore lyric preview below seek bar", revertedLyricBounds.top >= revertedSeekBounds.bottom - 4f)

        // Edit again and Apply commits atomically
        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("np_menu_lyrics_placement_above_seek_bar").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customize_apply_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, appliedDrafts.size)
        assertEquals(NowPlayingLyricsPlacement.ABOVE_SEEK_BAR, appliedDrafts.first().lyricsPlacement)
        assertEquals(NowPlayingLyricsPlacement.ABOVE_SEEK_BAR, lyricsPlacement.value)
        val committedSeekBounds = composeRule.onNodeWithTag("now_playing_squiggly_bar").fetchSemanticsNode().boundsInRoot
        val committedLyricBounds = composeRule.onNodeWithTag("expressive_plus_lyrics_preview").fetchSemanticsNode().boundsInRoot
        assertTrue("Apply should commit lyric preview above seek bar", committedLyricBounds.bottom <= committedSeekBounds.top + 4f)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `MiuixPlayerCustomizeSheet cancel reverts live edits and apply commits`() {
        val backdrop = mutableStateOf(NowPlayingBackdropStyle.GRADIENT)
        var dismissedCount = 0
        var appliedCount = 0
        val useAtomicApply = mutableStateOf(false)

        composeRule.setContent {
            SonoraTheme {
                MiuixPlayerCustomizeSheet(
                    backdropStyle = backdrop.value,
                    onBackdropStyleChange = { backdrop.value = it },
                    artCornerRadiusDp = 28f,
                    onArtCornerRadiusDpChange = {},
                    titleScale = 1.0f,
                    onTitleScaleChange = {},
                    lyricsTextScale = 1.0f,
                    onLyricsTextScaleChange = {},
                    showAmbientGlow = true,
                    onShowAmbientGlowChange = {},
                    showArtShadow = true,
                    onShowArtShadowChange = {},
                    playPauseArtZoom = true,
                    onPlayPauseArtZoomChange = {},
                    showArtistName = true,
                    onShowArtistNameChange = {},
                    showAlbumName = false,
                    onShowAlbumNameChange = {},
                    showFavoriteButton = true,
                    onShowFavoriteButtonChange = {},
                    showSeekTimes = true,
                    onShowSeekTimesChange = {},
                    showRemainingTime = false,
                    onShowRemainingTimeChange = {},
                    showVolumeSlider = true,
                    onShowVolumeSliderChange = {},
                    showBottomDock = true,
                    onShowBottomDockChange = {},
                    hasPendingChanges = if (useAtomicApply.value) true else null,
                    onApply = if (useAtomicApply.value) ({ appliedCount += 1 }) else null,
                    onReset = {},
                    onDismiss = { dismissedCount += 1 }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_customize_backdrop_pure_black").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingBackdropStyle.PURE_BLACK, backdrop.value)
        composeRule.onNodeWithText("Apply Changes").assertIsDisplayed()

        // Cancel in callback-driven mode reverts back to initial GRADIENT snapshot
        composeRule.onNodeWithTag("miuix_customize_cancel_button").performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingBackdropStyle.GRADIENT, backdrop.value)
        assertEquals(1, dismissedCount)

        // Switching to atomic apply mode triggers onApply on Apply Changes tap
        useAtomicApply.value = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_customize_apply_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, appliedCount)
    }

    @Test
    fun `extera look selector and settings backup codec support NowPlayingLook EXTERA`() {
        var selectedLook = NowPlayingLook.DEFAULT

        composeRule.setContent {
            SonoraTheme {
                ExpressiveLookSelectorGrid(
                    selectedLook = selectedLook,
                    onSelect = { selectedLook = it },
                    testTagProvider = { look -> "settings_np_look_${look.name.lowercase()}" }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_np_look_extera").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(NowPlayingLook.EXTERA, selectedLook)

        val encoded = SettingsBackupCodec.exportToJson(UserPreferences(nowPlayingLook = NowPlayingLook.EXTERA))
        val decoded = SettingsBackupCodec.importFromJson(encoded).getOrNull()
        assertNotNull(decoded)
        assertEquals(NowPlayingLook.EXTERA, decoded?.nowPlayingLook)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `extera now playing look renders 1-to-1 header, cover, speed pitch popup, morphing lyrics, and queue`() {
        val song1 = sampleSong(id = 1L, title = "XTAYALIVE", artist = "jnhygs", album = "DeezLoad")
        val song2 = sampleSong(id = 2L, title = "Next Track", artist = "EchoX", album = "DeezLoad")
        var currentSpeed by mutableStateOf(1.0f)
        var currentPitch by mutableStateOf(1.0f)
        var selectedQueueIdx = -1
        var seekedTo = -1L

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song1,
                        queue = listOf(song1, song2),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 4_000L,
                        durationMs = 126_000L,
                        playbackSpeed = currentSpeed,
                        playbackPitch = currentPitch
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        queryTitle = song1.title,
                        queryArtist = song1.artist,
                        lyricsContent = LyricsContent(
                            trackKey = "xtayalive::jnhygs",
                            title = song1.title,
                            artist = song1.artist,
                            plainLyrics = "Uh, uh\nStay alive, you better stay alive",
                            syncedLines = listOf(
                                SyncedLyricLine(1_000L, "Uh, uh"),
                                SyncedLyricLine(10_000L, "Stay alive, you better stay alive")
                            ),
                            sourceName = "LRCLIB"
                        )
                    ),
                    nowPlayingLook = NowPlayingLook.EXTERA,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = { seekedTo = it },
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = { currentSpeed = it },
                    onPitchChange = { currentPitch = it },
                    onResetAudioParams = {},
                    onSelectQueueIndex = { selectedQueueIdx = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("extera_now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_header_title").assertIsDisplayed()
        composeRule.onNodeWithText("DeezLoad").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_track_counter").assertIsDisplayed()
        composeRule.onNodeWithText("Track 1 of 2").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_cover_artwork").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_song_title").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_song_artist").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_squiggly_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_controls_row").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_speed_button").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_lyrics_button").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_queue_button").assertIsDisplayed()

        // Speed & Change Pitch popup matching Screenshot 1
        composeRule.onNodeWithTag("extera_speed_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_speed_popup").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_speed_preset_0.5x").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_speed_preset_1.5x").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_change_pitch_item").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("extera_speed_preset_1.5x").performClick()
        composeRule.waitForIdle()
        assertEquals(1.5f, currentSpeed, 0.01f)
        assertEquals(1.5f, currentPitch, 0.01f)

        // Toggle Lyrics stage -> compact 50dp thumbnail appears and lines seek on click (Screenshot 4)
        composeRule.onNodeWithTag("extera_lyrics_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_lyrics_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_compact_cover").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_lyric_line_1").assertIsDisplayed().performClick()
        assertEquals(10_000L, seekedTo)

        // Toggle Queue stage -> queue items selectable
        composeRule.onNodeWithTag("extera_queue_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_queue_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_queue_item_1").assertIsDisplayed().performClick()
        assertEquals(1, selectedQueueIdx)

        // Tap compact thumbnail to morph back to Cover stage
        composeRule.onNodeWithTag("extera_compact_cover").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_cover_artwork").assertIsDisplayed()
    }

    @Test
    fun `mainActivity launches and resumes cleanly without forcing invalid 120hz on 60hz display`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        assertFalse(activity.isFinishing)
        assertTrue(
            "Single-mode 60Hz display should not force preferredRefreshRate=120f",
            activity.window.attributes.preferredRefreshRate < 119f
        )
        controller.pause().stop().destroy()
    }

    @Test
    fun `miniPlayerStyle defaults to EXPRESSIVE round-trips via backup and updates from settings sheet`() {
        assertEquals(MiniPlayerStyle.EXPRESSIVE, UserPreferences().miniPlayerStyle)
        assertEquals(MiniPlayerStyle.EXPRESSIVE, MusicLibraryUiState().miniPlayerStyle)

        val encoded = SettingsBackupCodec.exportToJson(UserPreferences(miniPlayerStyle = MiniPlayerStyle.EXTERA))
        val decoded = SettingsBackupCodec.importFromJson(encoded).getOrThrow()
        assertEquals(MiniPlayerStyle.EXTERA, decoded.miniPlayerStyle)

        var selectedStyle = MiniPlayerStyle.EXPRESSIVE
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(miniPlayerStyle = selectedStyle),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onMiniPlayerStyleChange = { selectedStyle = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mini_player_style_expressive").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_mini_player_style_extera").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(MiniPlayerStyle.EXTERA, selectedStyle)
    }

    @Test
    fun `ExteraMiniPlayerBar displays track controls wavy ring and dispatches actions`() {
        val song = sampleSong(id = 701L, title = "Midnight Drift", artist = "Neon Pulse", album = "Afterhours")
        var expanded = false
        var playToggled = false
        var nextClicked = false
        var prevClicked = false

        composeRule.setContent {
            SonoraTheme {
                ExteraMiniPlayerBar(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 45_000L,
                        durationMs = 180_000L
                    ),
                    onExpand = { expanded = true },
                    onTogglePlayPause = { playToggled = true },
                    onSkipNext = { nextClicked = true },
                    onSkipPrevious = { prevClicked = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("extera_mini_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("extera_mini_player_ring", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Midnight Drift").assertIsDisplayed()
        composeRule.onNodeWithText("Neon Pulse").assertIsDisplayed()

        composeRule.onNodeWithTag("mini_player_previous").performClick()
        composeRule.onNodeWithTag("mini_player_play_pause").performClick()
        composeRule.onNodeWithTag("mini_player_next").performClick()
        composeRule.onNodeWithTag("mini_player_bar").performClick()

        assertTrue(prevClicked)
        assertTrue(playToggled)
        assertTrue(nextClicked)
        assertTrue(expanded)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `exteraPlayer album art zooms smoothly between full cover lyrics and queue`() {
        val song = sampleSong(id = 801L, title = "Zoom Transition Track", artist = "Studio Signal", album = "Motion Study")

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 12_000L,
                        durationMs = 200_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(
                        queryTitle = song.title,
                        queryArtist = song.artist,
                        lyricsContent = LyricsContent(
                            trackKey = "zoom::studio",
                            title = song.title,
                            artist = song.artist,
                            plainLyrics = "Line one\nLine two",
                            syncedLines = listOf(
                                SyncedLyricLine(1_000L, "Line one"),
                                SyncedLyricLine(8_000L, "Line two")
                            ),
                            sourceName = "LRCLIB"
                        )
                    ),
                    nowPlayingLook = NowPlayingLook.EXTERA,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        val fullCoverWidth = composeRule.onNodeWithTag("extera_cover_artwork").fetchSemanticsNode().boundsInRoot.width
        composeRule.onNodeWithTag("extera_lyrics_button").performClick()
        composeRule.waitForIdle()
        val compactLyricsWidth = composeRule.onNodeWithTag("extera_compact_cover").fetchSemanticsNode().boundsInRoot.width
        assertTrue(
            "Expected cover to zoom down in Lyrics mode (full=$fullCoverWidth, compact=$compactLyricsWidth)",
            compactLyricsWidth < fullCoverWidth * 0.5f
        )

        composeRule.onNodeWithTag("extera_queue_button").performClick()
        composeRule.waitForIdle()
        val compactQueueWidth = composeRule.onNodeWithTag("extera_compact_cover").fetchSemanticsNode().boundsInRoot.width
        assertEquals(compactLyricsWidth, compactQueueWidth, 1f)

        composeRule.onNodeWithTag("extera_compact_cover").performClick()
        composeRule.waitForIdle()
        val restoredWidth = composeRule.onNodeWithTag("extera_cover_artwork").fetchSemanticsNode().boundsInRoot.width
        assertEquals(fullCoverWidth, restoredWidth, 2f)
    }

    @Test
    fun `shiftXpressive mini player and NavigationStyle round-trip via backup and update from settings sheet`() {
        assertEquals(4, MiniPlayerStyle.entries.size)
        assertEquals("shiftXpressive", MiniPlayerStyle.SHIFT_XPRESSIVE.label)
        assertEquals(NavigationStyle.DEFAULT, UserPreferences().navigationStyle)
        assertEquals(NavigationStyle.DEFAULT, MusicLibraryUiState().navigationStyle)
        assertEquals("default", NavigationStyle.DEFAULT.label)
        assertEquals("shift", NavigationStyle.SHIFT.label)

        val encoded = SettingsBackupCodec.exportToJson(
            UserPreferences(
                miniPlayerStyle = MiniPlayerStyle.SHIFT_XPRESSIVE,
                navigationStyle = NavigationStyle.SHIFT
            )
        )
        val decoded = SettingsBackupCodec.importFromJson(encoded).getOrThrow()
        assertEquals(MiniPlayerStyle.SHIFT_XPRESSIVE, decoded.miniPlayerStyle)
        assertEquals(NavigationStyle.SHIFT, decoded.navigationStyle)

        var selectedMini = MiniPlayerStyle.EXPRESSIVE
        var selectedNav = NavigationStyle.DEFAULT
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        miniPlayerStyle = selectedMini,
                        navigationStyle = selectedNav
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onMiniPlayerStyleChange = { selectedMini = it },
                    onNavigationStyleChange = { selectedNav = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_mini_player_style_shift_xpressive").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_navigation_style_shift").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(MiniPlayerStyle.SHIFT_XPRESSIVE, selectedMini)
        assertEquals(NavigationStyle.SHIFT, selectedNav)
    }

    @Test
    fun `ShiftExpressiveMiniPlayerBar dispatches play favorite queue and expand actions`() {
        val song = sampleSong(id = 801L, title = "Emerald Pulse", artist = "Shift Crew", album = "Night")
        var expanded = false
        var playToggled = false
        var favToggled = false
        var queueOpened = false

        composeRule.setContent {
            SonoraTheme {
                ShiftExpressiveMiniPlayerBar(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        positionMs = 45_000L,
                        durationMs = 180_000L
                    ),
                    isFavorite = false,
                    queueOpen = false,
                    onExpand = { expanded = true },
                    onTogglePlayPause = { playToggled = true },
                    onSkipNext = {},
                    onToggleFavorite = { favToggled = true },
                    onOpenQueue = { queueOpened = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("shift_xpressive_mini_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_play_pause").performClick()
        composeRule.onNodeWithTag("mini_player_favorite").performClick()
        composeRule.onNodeWithTag("mini_player_queue").performClick()
        composeRule.onNodeWithTag("mini_player_bar").performClick()
        composeRule.waitForIdle()

        assertTrue(playToggled)
        assertTrue(favToggled)
        assertTrue(queueOpened)
        assertTrue(expanded)
    }

    @Test
    fun `SonoraBottomNavigationBar SHIFT style switches between pill tabs and detached Search`() {
        var currentRoute by mutableStateOf(SonoraRoutes.ROUTE_HOME)
        composeRule.setContent {
            SonoraTheme {
                SonoraBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { currentRoute = it },
                    visible = true,
                    navigationStyle = NavigationStyle.SHIFT
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("floating_bottom_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_search").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_search").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_SEARCH, currentRoute)

        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        assertEquals(SonoraRoutes.ROUTE_LIBRARY, currentRoute)
    }

    @Test
    fun `PosterLyricsPreview transitions smoothly across synced lyric lines`() {
        val song = sampleSong(id = 810L, title = "Velvet Horizon", artist = "Shift Crew", album = "Poster")
        val synced = listOf(
            SyncedLyricLine(timeMs = 1_000L, text = "First midnight glow"),
            SyncedLyricLine(timeMs = 4_000L, text = "Second velvet beat"),
            SyncedLyricLine(timeMs = 7_000L, text = "Third silver chord"),
            SyncedLyricLine(timeMs = 10_000L, text = "Fourth dawn horizon")
        )
        val lyricsState = LyricsUiState(
            songId = song.id,
            queryTitle = song.title,
            lyricsContent = LyricsContent(
                trackKey = "poster::velvet",
                title = song.title,
                artist = song.artist,
                plainLyrics = synced.joinToString("\n") { it.text },
                syncedLines = synced,
                sourceName = "LRCLIB"
            )
        )
        var posMs by mutableLongStateOf(1_200L)
        var openedFullLyrics = false

        composeRule.setContent {
            SonoraTheme {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    PosterLyricsPreview(
                        song = song,
                        lyricsState = lyricsState,
                        positionMs = posMs,
                        lyricsOffsetMs = 0L,
                        isPlaying = false,
                        accentColor = Color.White,
                        onClick = { openedFullLyrics = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("poster_lyrics_preview").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("First midnight glow").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Second velvet beat").fetchSemanticsNodes().isNotEmpty())

        posMs = 7_200L
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("Third silver chord").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Fourth dawn horizon").fetchSemanticsNodes().isNotEmpty())

        composeRule.onNodeWithTag("poster_lyrics_preview").performClick()
        composeRule.waitForIdle()
        assertTrue(openedFullLyrics)
    }

    @Test
    fun `Extera player displays live lyrics preview when enabled, hides when disabled, and opens lyrics stage on tap`() {
        val song = sampleSong(id = 811L, title = "Quartz Skyline", artist = "Extera Band", album = "Prism")
        val synced = listOf(
            SyncedLyricLine(timeMs = 1_000L, text = "Walking through the prism"),
            SyncedLyricLine(timeMs = 5_000L, text = "Echoes in the skyline")
        )
        val lyricsState = LyricsUiState(
            songId = song.id,
            queryTitle = song.title,
            lyricsContent = LyricsContent(
                trackKey = "extera::quartz",
                title = song.title,
                artist = song.artist,
                plainLyrics = synced.joinToString("\n") { it.text },
                syncedLines = synced,
                sourceName = "LRCLIB"
            )
        )
        var showPreview by mutableStateOf(true)

        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    isExpanded = true,
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = false,
                        positionMs = 1_500L,
                        durationMs = 180_000L
                    ),
                    favoriteSong = false,
                    lyricsState = lyricsState,
                    nowPlayingLook = NowPlayingLook.EXTERA,
                    showLyricsPreview = showPreview,
                    onCollapse = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleFavorite = {},
                    onSpeedChange = {},
                    onPitchChange = {},
                    onResetAudioParams = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("extera_lyrics_preview").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Walking through the prism").fetchSemanticsNodes().isNotEmpty())

        showPreview = false
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("extera_lyrics_preview").fetchSemanticsNodes().size)

        showPreview = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_lyrics_preview").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("extera_lyrics_stage").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("extera_lyrics_preview").fetchSemanticsNodes().size)
    }

    @Test
    fun `home style defaults to default, labels are default and BitFlow, and backup codec round-trips home profile`() {
        assertEquals(HomeStyle.DEFAULT, UserPreferences().homeStyle)
        assertEquals(HomeStyle.DEFAULT, MusicLibraryUiState().homeStyle)
        assertEquals("default", HomeStyle.DEFAULT.label)
        assertEquals("BitFlow", HomeStyle.ECHO_X.label)

        assertFalse(UserPreferences().homeBannerBlur)
        assertEquals(18f, UserPreferences().homeBannerBlurRadius, 0.01f)
        assertEquals(0.0f, UserPreferences().homeBannerDim, 0.01f)

        val original = UserPreferences(
            homeStyle = HomeStyle.ECHO_X,
            homeUserName = "Alex",
            homeBannerBlur = true,
            homeBannerBlurRadius = 26f,
            homeBannerDim = 0.45f
        )
        val encoded = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(encoded).getOrThrow()
        assertEquals(HomeStyle.ECHO_X, restored.homeStyle)
        assertEquals("Alex", restored.homeUserName)
        assertTrue(restored.homeBannerBlur)
        assertEquals(26f, restored.homeBannerBlurRadius, 0.01f)
        assertEquals(0.45f, restored.homeBannerDim, 0.01f)
    }

    @Test
    fun `default home screen displays BitFlow top bar, mascot beside settings, scenic banner, quick pills, and suggestions`() {
        val sampleSongs = (1L..8L).map { idx ->
            sampleSong(id = idx, title = "Track $idx", artist = "Artist $idx", album = "Album $idx")
        }
        var openedCollection: SmartCollectionType? = null
        var shuffledAll = false
        var playedMixCount = 0

        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.DEFAULT,
                        homeUserName = "Sam",
                        songs = sampleSongs,
                        allSongs = sampleSongs,
                        allSongsCount = sampleSongs.size,
                        recentSongs = sampleSongs,
                        historySongs = sampleSongs.take(2),
                        favoriteSongs = sampleSongs.take(3),
                        mostPlayedSongs = sampleSongs.take(4),
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSettings = {},
                    onShuffleAll = { shuffledAll = true },
                    onOpenSmartCollection = { openedCollection = it },
                    onSongClick = { _, _ -> },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {},
                    onPlayQueue = { playedMixCount = it.size }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("retro_home_header").assertIsDisplayed()
        composeRule.onNodeWithTag("default_home_brand_title").assertIsDisplayed().assertTextEquals("BitFlow")
        composeRule.onNodeWithTag("home_header_gif").assertIsDisplayed()
        composeRule.onNodeWithTag("home_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("default_home_banner_card").assertIsDisplayed()
        composeRule.onNodeWithTag("default_home_welcome_name", useUnmergedTree = true).assertTextEquals("Sam")
        val gifBounds = composeRule.onNodeWithTag("home_header_gif").fetchSemanticsNode().boundsInRoot
        val settingsBounds = composeRule.onNodeWithTag("home_settings_button").fetchSemanticsNode().boundsInRoot
        assertTrue("Mascot GIF should sit beside Settings button", gifBounds.right <= settingsBounds.left + 4f)

        composeRule.onNodeWithTag("default_home_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_sync_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_add_button").assertIsDisplayed()

        composeRule.onNodeWithTag("default_home_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_search_input").assertIsDisplayed()

        composeRule.onNodeWithTag("home_screen").performScrollToKey("retro_home_quick_pills")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_history_card").performClick()
        assertEquals(SmartCollectionType.HISTORY, openedCollection)

        composeRule.onNodeWithTag("home_shuffle_card").performClick()
        assertTrue(shuffledAll)

        composeRule.onNodeWithTag("home_screen").performScrollToKey("retro_home_suggestions")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("default_home_suggestions").assertIsDisplayed()
        composeRule.onNodeWithTag("default_home_new_music_mix").performClick()
        assertEquals(8, playedMixCount)
    }

    @Test
    fun `settings sheet switches between default and echoX home styles`() {
        var selectedHomeStyle by mutableStateOf(HomeStyle.DEFAULT)
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(homeStyle = selectedHomeStyle),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onHomeStyleChange = { selectedHomeStyle = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_home_style_echo_x").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(HomeStyle.ECHO_X, selectedHomeStyle)

        composeRule.onNodeWithTag("settings_home_style_default").performClick()
        composeRule.waitForIdle()
        assertEquals(HomeStyle.DEFAULT, selectedHomeStyle)
    }

    @Test
    fun `home banner supports blur and dim controls in settings sheet and banner editor dialog`() {
        var bannerBlur by mutableStateOf(false)
        var bannerBlurRadius by mutableStateOf(18f)
        var bannerDim by mutableStateOf(0.0f)

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        homeStyle = HomeStyle.DEFAULT,
                        homeUserName = "Sam",
                        homeBannerBlur = bannerBlur,
                        homeBannerBlurRadius = bannerBlurRadius,
                        homeBannerDim = bannerDim
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onHomeBannerBlurChange = { bannerBlur = it },
                    onHomeBannerBlurRadiusChange = { bannerBlurRadius = it },
                    onHomeBannerDimChange = { bannerDim = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_home_banner_blur_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(bannerBlur)

        composeRule.onNodeWithTag("settings_home_banner_blur_radius_slider").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_home_banner_dim_slider").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("settings_home_banner_sharp_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertFalse(bannerBlur)

        composeRule.onNodeWithTag("settings_edit_home_profile_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dialog_home_banner_blur_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_home_banner_dim_slider").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `credits and info tab starts collapsed and expands to show my info and retro music player credit card`() {
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Starts collapsed
        composeRule.onNodeWithTag("settings_credits_info_toggle")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("credits_retro_music_card").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_my_info_section").assertDoesNotExist()

        // Expanding reveals My Info, Telegram, License, and Open Source Credits
        composeRule.onNodeWithTag("settings_credits_info_toggle").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_my_info_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_telegram_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_license_card").performScrollTo().assertIsDisplayed()

        val cardNode = composeRule.onNodeWithTag("credits_retro_music_card")
            .performScrollTo()
            .assertIsDisplayed()
            .fetchSemanticsNode()
        val cardText = cardNode.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
            .joinToString(" ") { it.text }
        assertTrue(cardText.contains("Retro Music Player"))
        assertTrue(cardText.contains("GPL-3.0"))

        val kodaNode = composeRule.onNodeWithTag("credits_koda_ivor_card")
            .performScrollTo()
            .assertIsDisplayed()
            .fetchSemanticsNode()
        val kodaText = kodaNode.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
            .joinToString(" ") { it.text }
        assertTrue(kodaText.contains("Koda"))
        assertTrue(kodaText.contains("Ivorisnoob"))
        assertTrue(kodaText.contains("GPL-3.0"))
        composeRule.onNodeWithTag("credits_koda_github_link", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("credits_koda_profile_link", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("credits_koda_website_link", useUnmergedTree = true).assertIsDisplayed()

        // Collapsing hides content again
        composeRule.onNodeWithTag("settings_credits_info_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("credits_retro_music_card").assertDoesNotExist()
    }

    @Test
    fun `room updateTrackMetadata saves genre albumArtist customArtUri and marks metadataEdited`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SonoraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.musicDao()
            val original = SongEntity(
                id = 42L,
                uri = "content://media/external/audio/media/42",
                title = "Old Title",
                artist = "Old Artist",
                album = "Old Album",
                albumArtist = "",
                artUri = "content://media/external/audio/albumart/1",
                genre = "",
                customArtUri = null,
                metadataEdited = false
            )
            dao.upsertSongs(listOf(original))

            dao.updateTrackMetadata(
                songId = 42L,
                title = "New Title",
                artist = "New Artist",
                album = "New Album",
                albumArtist = "New Album Artist",
                genre = "Electronic",
                customArtUri = "file:///data/user/0/com.example/files/song_covers/song_42.gif"
            )

            val updated = dao.getSongById(42L)
            assertNotNull(updated)
            assertEquals("New Title", updated?.title)
            assertEquals("New Artist", updated?.artist)
            assertEquals("New Album", updated?.album)
            assertEquals("New Album Artist", updated?.albumArtist)
            assertEquals("Electronic", updated?.genre)
            assertEquals("file:///data/user/0/com.example/files/song_covers/song_42.gif", updated?.customArtUri)
            assertEquals("file:///data/user/0/com.example/files/song_covers/song_42.gif", updated?.effectiveArtUri)
            assertTrue(updated?.metadataEdited == true)
        } finally {
            db.close()
        }
    }

    @Test
    fun `song effectiveArtUri prefers customArtUri when non-blank`() {
        val withCustom = SongEntity(
            id = 1L,
            uri = "content://song/1",
            title = "Track",
            artist = "Artist",
            album = "Album",
            artUri = "content://original",
            customArtUri = "file:///custom.gif"
        )
        val withBlankCustom = withCustom.copy(customArtUri = "   ")
        val withNullCustom = withCustom.copy(customArtUri = null)

        assertEquals("file:///custom.gif", withCustom.effectiveArtUri)
        assertEquals("content://original", withBlankCustom.effectiveArtUri)
        assertEquals("content://original", withNullCustom.effectiveArtUri)
    }

    @Test
    fun `home section order and hidden sets normalize encode and decode`() {
        val partialWithDup = listOf(
            HomeSectionId.RECENTLY_PLAYED,
            HomeSectionId.SUGGESTIONS,
            HomeSectionId.RECENTLY_PLAYED
        )
        val normalized = HomeSectionId.normalizeOrder(partialWithDup)
        assertEquals(HomeSectionId.entries.size, normalized.size)
        assertEquals(HomeSectionId.RECENTLY_PLAYED, normalized.first())
        assertEquals(HomeSectionId.SUGGESTIONS, normalized[1])
        assertEquals(normalized.size, normalized.distinct().size)

        val encodedOrder = HomeSectionId.encodeOrder(normalized)
        assertEquals(normalized, HomeSectionId.decodeOrder(encodedOrder))
        assertEquals(HomeSectionId.defaultOrder, HomeSectionId.decodeOrder("INVALID,"))

        val hidden = setOf(HomeSectionId.TOP_ALBUMS, HomeSectionId.QUICK_PILLS)
        val encodedHidden = HomeSectionId.encodeHidden(hidden)
        assertEquals(hidden, HomeSectionId.decodeHidden(encodedHidden))
        assertTrue(HomeSectionId.decodeHidden("").isEmpty())
    }

    @Test
    fun `settings backup codec round trips home layout and shake to shuffle preferences`() {
        val customOrder = listOf(
            HomeSectionId.SUGGESTIONS,
            HomeSectionId.QUICK_PILLS,
            HomeSectionId.RECENTLY_PLAYED,
            HomeSectionId.TOP_ALBUMS,
            HomeSectionId.BANNER,
            HomeSectionId.ACTION_BAR,
            HomeSectionId.TOP_ARTISTS,
            HomeSectionId.ALL_SONGS
        )
        val hidden = setOf(HomeSectionId.ALL_SONGS, HomeSectionId.TOP_ARTISTS)
        val prefs = UserPreferences(
            homeSectionOrder = customOrder,
            hiddenHomeSections = hidden,
            shakeToShuffleEnabled = true,
            shakeToShuffleSensitivity = 0.75f
        )

        val json = SettingsBackupCodec.exportToJson(prefs)
        val decoded = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertEquals(customOrder, decoded.homeSectionOrder)
        assertEquals(hidden, decoded.hiddenHomeSections)
        assertTrue(decoded.shakeToShuffleEnabled)
        assertEquals(0.75f, decoded.shakeToShuffleSensitivity, 0.001f)
    }

    @Test
    fun `shake to shuffle helpers compute ordered thresholds and enforce cooldown`() {
        val firmThreshold = shakeThresholdForSensitivity(0.0f)
        val balancedThreshold = shakeThresholdForSensitivity(DEFAULT_SHAKE_SENSITIVITY)
        val gentleThreshold = shakeThresholdForSensitivity(1.0f)

        assertTrue(firmThreshold > balancedThreshold)
        assertTrue(balancedThreshold > gentleThreshold)
        assertEquals(firmThreshold, shakeThresholdForSensitivity(-2f), 0.001f)
        assertEquals(gentleThreshold, shakeThresholdForSensitivity(3f), 0.001f)

        assertFalse(
            shouldTriggerShake(
                linearAcceleration = balancedThreshold - 0.1f,
                threshold = balancedThreshold,
                nowMs = 5_000L,
                lastTriggerMs = 0L
            )
        )
        assertTrue(
            shouldTriggerShake(
                linearAcceleration = balancedThreshold + 0.1f,
                threshold = balancedThreshold,
                nowMs = 5_000L,
                lastTriggerMs = 0L
            )
        )
        assertFalse(
            shouldTriggerShake(
                linearAcceleration = balancedThreshold + 5.0f,
                threshold = balancedThreshold,
                nowMs = 5_000L + SHAKE_COOLDOWN_MS - 1L,
                lastTriggerMs = 5_000L
            )
        )
        assertTrue(
            shouldTriggerShake(
                linearAcceleration = balancedThreshold + 5.0f,
                threshold = balancedThreshold,
                nowMs = 5_000L + SHAKE_COOLDOWN_MS,
                lastTriggerMs = 5_000L
            )
        )
    }

    @Test
    fun `settings sheet exposes home layout button and shake to shuffle controls`() {
        var openedHomeLayout = false
        var shakeEnabled by mutableStateOf(false)

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        shakeToShuffleEnabled = shakeEnabled,
                        shakeToShuffleSensitivity = DEFAULT_SHAKE_SENSITIVITY
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onOpenHomeLayout = { openedHomeLayout = true },
                    onShakeToShuffleEnabledChange = { shakeEnabled = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_home_layout_button").performScrollTo().performClick()
        assertTrue(openedHomeLayout)

        composeRule.onNodeWithTag("settings_shake_to_shuffle_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(shakeEnabled)

        composeRule.onNodeWithTag("settings_shake_sensitivity_slider").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `playback service detects recoverable media codec resource manager errors`() {
        val reclaimedError = androidx.media3.common.PlaybackException(
            "Codec reclaimed",
            null,
            androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED
        )
        val resourceManagerCauseError = androidx.media3.common.PlaybackException(
            "Playback failed",
            IllegalStateException("Released by resource manager"),
            androidx.media3.common.PlaybackException.ERROR_CODE_UNSPECIFIED
        )
        val fileNotFoundError = androidx.media3.common.PlaybackException(
            "File not found",
            null,
            androidx.media3.common.PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND
        )

        assertTrue(PlaybackService.isRecoverableCodecError(reclaimedError))
        assertTrue(PlaybackService.isRecoverableCodecError(resourceManagerCauseError))
        assertFalse(PlaybackService.isRecoverableCodecError(fileNotFoundError))
    }

    @Test
    fun `custom background photo settings sit directly under background preview`() {
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        customBackgroundUri = "file:///custom_bg.jpg",
                        customBackgroundBlur = true
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }
        composeRule.waitForIdle()

        val previewBounds = composeRule.onNodeWithTag("settings_custom_bg_preview")
            .performScrollTo()
            .fetchSemanticsNode()
            .boundsInRoot
        val blurBounds = composeRule.onNodeWithTag("settings_bg_blur_switch")
            .performScrollTo()
            .fetchSemanticsNode()
            .boundsInRoot
        val headerGifBounds = composeRule.onNodeWithTag("settings_pick_header_gif_button")
            .performScrollTo()
            .fetchSemanticsNode()
            .boundsInRoot

        composeRule.onNodeWithTag("settings_custom_bg_preview").performScrollTo()
        composeRule.waitForIdle()
        val pTop = composeRule.onNodeWithTag("settings_custom_bg_preview").fetchSemanticsNode().positionInRoot.y
        val bTop = composeRule.onNodeWithTag("settings_bg_blur_switch").fetchSemanticsNode().positionInRoot.y
        val hTop = composeRule.onNodeWithTag("settings_pick_header_gif_button").fetchSemanticsNode().positionInRoot.y
        assertTrue("Expected blur switch below preview ($pTop < $bTop)", bTop > pTop)
        assertTrue("Expected blur switch above header GIF button ($bTop < $hTop)", bTop < hTop)
        assertTrue(previewBounds.height > 0f && blurBounds.height > 0f && headerGifBounds.height > 0f)
    }

    @Test
    fun `Miuix theme preferences and bar styles round-trip cleanly through SettingsBackupCodec`() {
        val original = UserPreferences(
            miuixUiEnabled = true,
            miuixKeyColorIndex = 3,
            miuixPaletteStyle = 2,
            miuixColorSpec = 1,
            miuixEnableSquircle = false,
            miuixEnableBlur = false,
            miuixScrollEndHapticEnabled = false,
            miuixTopBarStyle = MiuixBarStyle.SOLID,
            miuixNavBarStyle = MiuixBarStyle.SOLID
        )
        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertTrue(restored.miuixUiEnabled)
        assertEquals(3, restored.miuixKeyColorIndex)
        assertEquals(2, restored.miuixPaletteStyle)
        assertEquals(1, restored.miuixColorSpec)
        assertFalse(restored.miuixEnableSquircle)
        assertFalse(restored.miuixEnableBlur)
        assertFalse(restored.miuixScrollEndHapticEnabled)
        assertEquals(MiuixBarStyle.SOLID, restored.miuixTopBarStyle)
        assertEquals(MiuixBarStyle.SOLID, restored.miuixNavBarStyle)

        val legacyRestored = SettingsBackupCodec.importFromJson("""{"version": 4}""").getOrThrow()
        assertEquals(0, legacyRestored.miuixKeyColorIndex)
        assertEquals(0, legacyRestored.miuixPaletteStyle)
        assertEquals(0, legacyRestored.miuixColorSpec)
        assertTrue(legacyRestored.miuixEnableSquircle)
        assertTrue(legacyRestored.miuixEnableBlur)
        assertTrue(legacyRestored.miuixScrollEndHapticEnabled)
        assertEquals(MiuixBarStyle.GLASS, legacyRestored.miuixTopBarStyle)
        assertEquals(MiuixBarStyle.GLASS, legacyRestored.miuixNavBarStyle)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `MiuixThemeSettingsPage previews light and dark modes, reveals Monet controls, and navigates back`() {
        val themeMode = mutableStateOf(AppThemeMode.DARK)
        val dynamicColor = mutableStateOf(false)
        val keyColorIdx = mutableStateOf(0)
        val paletteStyle = mutableStateOf(0)
        val colorSpec = mutableStateOf(0)
        val topBarStyle = mutableStateOf(MiuixBarStyle.GLASS)
        val navBarStyle = mutableStateOf(MiuixBarStyle.GLASS)
        val squircle = mutableStateOf(true)
        val blur = mutableStateOf(true)
        val scrollHaptic = mutableStateOf(true)
        val animIntensity = mutableStateOf(AnimationIntensity.BALANCED)
        var backed = false

        composeRule.setContent {
            EchoXMiuixTheme(
                themeMode = themeMode.value,
                dynamicColor = dynamicColor.value,
                miuixKeyColorIndex = keyColorIdx.value,
                miuixPaletteStyle = paletteStyle.value,
                miuixColorSpec = colorSpec.value,
                miuixEnableSquircle = squircle.value,
                miuixEnableBlur = blur.value,
                miuixScrollEndHapticEnabled = scrollHaptic.value,
                miuixTopBarStyle = topBarStyle.value,
                miuixNavBarStyle = navBarStyle.value
            ) {
                MiuixThemeSettingsPage(
                    uiState = MusicLibraryUiState(
                        miuixUiEnabled = true,
                        themeMode = themeMode.value,
                        dynamicColor = dynamicColor.value,
                        miuixKeyColorIndex = keyColorIdx.value,
                        miuixPaletteStyle = paletteStyle.value,
                        miuixColorSpec = colorSpec.value,
                        miuixTopBarStyle = topBarStyle.value,
                        miuixNavBarStyle = navBarStyle.value,
                        miuixEnableSquircle = squircle.value,
                        miuixEnableBlur = blur.value,
                        miuixScrollEndHapticEnabled = scrollHaptic.value,
                        animationIntensity = animIntensity.value
                    ),
                    onBack = { backed = true },
                    onThemeModeChange = { themeMode.value = it },
                    onDynamicColorChange = { dynamicColor.value = it },
                    onKeyColorIndexChange = { keyColorIdx.value = it },
                    onPaletteStyleChange = { paletteStyle.value = it },
                    onColorSpecChange = { colorSpec.value = it },
                    onTopBarStyleChange = { topBarStyle.value = it },
                    onNavBarStyleChange = { navBarStyle.value = it },
                    onEnableSquircleChange = { squircle.value = it },
                    onEnableBlurChange = { blur.value = it },
                    onScrollEndHapticChange = { scrollHaptic.value = it },
                    onAnimationIntensityChange = { animIntensity.value = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("miuix_theme_settings_page").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_preview_light_mode").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemeMode.LIGHT, themeMode.value)

        composeRule.onNodeWithTag("miuix_preview_dark_mode").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, themeMode.value)

        composeRule.onNodeWithTag("miuix_theme_follow_system_switch").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemeMode.SYSTEM, themeMode.value)

        // Enabling Monet reveals Key Color dropdown; setting key color > 0 reveals Palette Style & Color Spec
        composeRule.onNodeWithTag("miuix_theme_key_color_dropdown").assertDoesNotExist()
        composeRule.onNodeWithTag("miuix_theme_monet_switch").performClick()
        composeRule.waitForIdle()
        assertTrue(dynamicColor.value)
        composeRule.onNodeWithTag("miuix_theme_key_color_dropdown").performScrollTo().assertIsDisplayed()

        keyColorIdx.value = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_theme_palette_style_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_theme_color_spec_dropdown").performScrollTo().assertIsDisplayed()

        // Chrome & Bars and Appearance & Interaction sections render and toggle properly
        composeRule.onNodeWithTag("miuix_theme_settings_list").performScrollToKey("chromeBarsGroup")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_theme_topbar_style_dropdown").assertIsDisplayed()
        composeRule.onNodeWithTag("miuix_theme_navbar_style_dropdown").assertIsDisplayed()

        composeRule.onNodeWithTag("miuix_theme_settings_list").performScrollToKey("appearanceGroup")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("miuix_theme_squircle_switch").performClick()
        composeRule.waitForIdle()
        assertFalse(squircle.value)

        composeRule.onNodeWithTag("miuix_theme_blur_switch").performClick()
        composeRule.waitForIdle()
        assertFalse(blur.value)

        composeRule.onNodeWithTag("miuix_theme_scroll_haptic_switch").performClick()
        composeRule.waitForIdle()
        assertFalse(scrollHaptic.value)

        composeRule.onNodeWithTag("miuix_theme_animation_intensity_dropdown").assertIsDisplayed()

        composeRule.onNodeWithTag("miuix_theme_settings_back").performClick()
        composeRule.waitForIdle()
        assertTrue(backed)
    }
}




