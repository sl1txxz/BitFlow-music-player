package com.example

import android.content.Context
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.preferences.UserPreferences
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.data.lyrics.SyncedLyricLine
import com.example.data.model.SortOrder
import com.example.player.PlaybackService
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.SonoraBottomNavigationBar
import com.example.ui.SonoraRoutes
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryAndPlaylistsScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.SmartCollectionType
import com.example.ui.screens.SongsScreen
import com.example.ui.theme.SonoraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong(
        id: Long = 1L,
        title: String = "The Emptiness Machine",
        artist: String = "Linkin Park",
        favorite: Boolean = false,
        playCount: Int = 0
    ) = SongEntity(
        id = id,
        uri = "content://media/external/audio/media/$id",
        title = title,
        artist = artist,
        album = "From Zero",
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
        sourceType = "MEDIA_STORE",
        artUri = null,
        isFavorite = favorite,
        playCount = playCount
    )

    @Test
    fun `app name matches EchoX`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("EchoX", appName)
    }

    @Test
    fun `home tab displays EchoX header, four stats cards, and most recent music`() {
        val songs = listOf(
            sampleSong(1L, "Midnight Echoes", favorite = true, playCount = 5),
            sampleSong(2L, "Neon Horizon", favorite = false, playCount = 2),
            sampleSong(3L, "Velvet Pulse", favorite = false, playCount = 0)
        )
        var openedCollection: SmartCollectionType? = null

        composeRule.setContent {
            SonoraTheme {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        songs = songs,
                        allSongsCount = 3,
                        recentSongs = songs,
                        mostPlayedSongs = songs.filter { it.playCount > 0 },
                        favoriteSongs = songs.filter { it.isFavorite },
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSearchQueryChange = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onCreatePlaylist = {},
                    onOpenSettingsClick = {},
                    onShuffleAllClick = {},
                    onOpenSmartCollection = { openedCollection = it },
                    onSongClick = { _, _ -> },
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {}
                )
            }
        }

        composeRule.onNodeWithText("ECHOX").assertIsDisplayed()
        composeRule.onNodeWithText("Shuffle All").assertIsDisplayed()
        composeRule.onNodeWithText("Recently Added").assertIsDisplayed()
        composeRule.onNodeWithText("Favorites").assertIsDisplayed()
        composeRule.onNodeWithText("Most Played").assertIsDisplayed()
        composeRule.onNodeWithText("Most Recent Music").assertIsDisplayed()

        composeRule.onNodeWithTag("stat_card_most_played").performClick()
        assertEquals(SmartCollectionType.MOST_PLAYED, openedCollection)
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

        assertTrue("Play/pause should be below title", playBounds.top > titleBounds.bottom)
        assertTrue("Transport buttons should be above seek bar", seekBounds.top >= playBounds.bottom)
        assertTrue("Bottom dock should be pinned below seek bar", dockBounds.top >= seekBounds.bottom)

        // Speed & Pitch must be hidden behind corner three-dots button initially
        composeRule.onNodeWithTag("now_playing_speed_slider").assertDoesNotExist()
        composeRule.onNodeWithTag("now_playing_pitch_slider").assertDoesNotExist()

        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.onNodeWithTag("now_playing_speed_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_pitch_slider").assertIsDisplayed()

        // Dismiss menu before switching to integrated Lyrics tab inside Now Playing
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
    fun `dynamic wallpaper color defaults to enabled`() {
        assertTrue(UserPreferences().dynamicColor)
        assertTrue(MusicLibraryUiState().dynamicColor)
    }

    @Test
    fun `bottom navigation shows home search and library without lyrics tab`() {
        var selectedRoute = SonoraRoutes.ROUTE_HOME

        composeRule.setContent {
            SonoraTheme {
                SonoraBottomNavigationBar(
                    currentRoute = selectedRoute,
                    onNavigate = { selectedRoute = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_lyrics").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_library").performClick()
        assertEquals(SonoraRoutes.ROUTE_LIBRARY, selectedRoute)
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

        composeRule.onNodeWithTag("lyrics_mode_synced").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_mode_static").assertIsDisplayed()
        composeRule.onNodeWithText("Your blades are sharpened with precision").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_squiggly_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("lyrics_play_pause_button").performClick()
        assertTrue(toggledPlayPause)

        composeRule.onNodeWithTag("lyrics_mode_static").performClick()
        composeRule.onNodeWithText("Let you cut me open").assertIsDisplayed()

        composeRule.onNodeWithTag("lyrics_search_toggle_button").performClick()
        composeRule.onNodeWithTag("lyrics_source_lyrics_ovh").performClick()
        assertEquals(LyricsSource.LYRICS_OVH, selectedSource)
        composeRule.onNodeWithTag("lyrics_fetch_button").performClick()
        assertTrue(fetched)
    }

    @Test
    fun `library screen displays pill tabs, shuffle pill, and sort options`() {
        var selectedSort = SortOrder.DATE_MODIFIED
        val sample = sampleSong(title = "Breaking the Habit", artist = "Linkin Park")

        composeRule.setContent {
            SonoraTheme {
                LibraryAndPlaylistsScreen(
                    uiState = MusicLibraryUiState(
                        songs = listOf(sample),
                        allSongsCount = 1,
                        sortOrder = selectedSort,
                        hasAudioPermission = true
                    ),
                    playbackState = PlaybackUiState(),
                    bottomContentPadding = 0.dp,
                    onSelectSortOrder = { selectedSort = it },
                    onSongClick = { _, _ -> },
                    onShuffleAll = {},
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onAlbumClick = {},
                    onArtistClick = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onOpenSmartCollection = {},
                    onOpenPlaylist = {},
                    onCreatePlaylist = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {}
                )
            }
        }

        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithTag("library_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_songs").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_albums").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_artist").assertIsDisplayed()
        composeRule.onNodeWithTag("library_tab_playlists").assertIsDisplayed()
        composeRule.onNodeWithTag("songs_shuffle_button").assertIsDisplayed()
        composeRule.onNodeWithText("Breaking the Habit").assertIsDisplayed()

        composeRule.onNodeWithTag("library_tab_albums").performClick()
        composeRule.onNodeWithText("No albums found").assertIsDisplayed()
    }

    @Test
    fun `songs tab three-dots menu opens sort order options and selects option`() {
        var selectedSort = SortOrder.DATE_MODIFIED
        val sample = sampleSong(title = "Midnight Echoes", artist = "Nova")

        composeRule.setContent {
            SonoraTheme {
                SongsScreen(
                    uiState = MusicLibraryUiState(
                        songs = listOf(sample),
                        allSongsCount = 1,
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
                    onSongClick = {},
                    onShuffleAll = {},
                    onPlayAll = {},
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Cover art for Midnight Echoes").assertIsDisplayed()
        composeRule.onNodeWithTag("songs_sort_menu_button").performClick()
        composeRule.onNodeWithText("Sort order").assertIsDisplayed()
        composeRule.onNodeWithText("Album artist").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sort_option_artist").performScrollTo().performClick()
        assertEquals(SortOrder.ARTIST, selectedSort)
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
}
