package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import java.io.File
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.AccordNowPlayingContent
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NowPlayingLayoutPickerDialog
import com.example.ui.theme.AppFontPreset
import com.example.ui.theme.HomeHeaderFontOption
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import com.example.ui.theme.resolveAppFontFamily
import com.example.ui.theme.resolveHomeHeaderFontFamily
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FontStudioAndAccordTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong() = SongEntity(
        id = 77L,
        title = "Studio Resonance",
        artist = "BitFlow Ensemble",
        album = "Flex Sessions",
        albumId = 9L,
        durationMs = 212_000L,
        uri = "content://media/external/audio/media/77",
        artUri = null,
        folderName = "Music",
        dateAddedSec = 100L
    )

    @Test
    fun `backup codec migrates LIQUID_GLASS to DEFAULT and preserves ACCORD plus font settings`() {
        val legacyLiquidJson = """
            {
              "version": 5,
              "nowPlayingLook": "LIQUID_GLASS",
              "liquidGlassEnabled": true
            }
        """.trimIndent()

        val migrated = SettingsBackupCodec.importFromJson(legacyLiquidJson).getOrThrow()
        assertEquals(NowPlayingLook.DEFAULT, migrated.nowPlayingLook)

        val accordOriginal = UserPreferences(
            nowPlayingLook = NowPlayingLook.ACCORD,
            appFontPreset = AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED,
            fontFlexWidth = 142f,
            fontFlexRoundness = 88f,
            homeHeaderFont = HomeHeaderFontOption.PLAYFAIR_DISPLAY
        )
        val encoded = SettingsBackupCodec.exportToJson(accordOriginal)
        val restored = SettingsBackupCodec.importFromJson(encoded).getOrThrow()

        assertEquals(NowPlayingLook.ACCORD, restored.nowPlayingLook)
        assertEquals(AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED, restored.appFontPreset)
        assertEquals(142f, restored.fontFlexWidth, 0.01f)
        assertEquals(88f, restored.fontFlexRoundness, 0.01f)
        assertEquals(HomeHeaderFontOption.PLAYFAIR_DISPLAY, restored.homeHeaderFont)
    }

    @Test
    fun `preferences repository persists and clamps Flex width, roundness, preset, and Home header font`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempFile = File.createTempFile("font_studio_prefs", ".preferences_pb").apply {
            delete()
            deleteOnExit()
        }
        val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val isolatedStore = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { tempFile }
        )
        try {
            val repo = UserPreferencesRepository(context, isolatedStore)

            repo.setAppFontPreset(AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED)
            repo.setFontFlexWidth(220f) // clamps to 150f
            repo.setFontFlexRoundness(-15f) // clamps to 0f
            repo.setHomeHeaderFont(HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED)
            repo.setNowPlayingLook(NowPlayingLook.ACCORD)

            val saved = repo.getSnapshot()
            assertEquals(AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED, saved.appFontPreset)
            assertEquals(150f, saved.fontFlexWidth, 0.01f)
            assertEquals(0f, saved.fontFlexRoundness, 0.01f)
            assertEquals(HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED, saved.homeHeaderFont)
            assertEquals(NowPlayingLook.ACCORD, saved.nowPlayingLook)

            repo.resetFontStudio()
            val reset = repo.getSnapshot()
            assertEquals(AppFontPreset.GOOGLE_SANS_ROUNDED, reset.appFontPreset)
            assertEquals(100f, reset.fontFlexWidth, 0.01f)
            assertEquals(100f, reset.fontFlexRoundness, 0.01f)
            assertEquals(HomeHeaderFontOption.MATCH_APP, reset.homeHeaderFont)
        } finally {
            storeScope.cancel()
        }
    }

    @Test
    fun `typography resolvers return wide flex rounded and custom home header font families`() {
        val wideFamily = resolveAppFontFamily(
            preset = AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED,
            flexWidth = 138f,
            flexRoundness = 100f
        )
        val normalFamily = resolveAppFontFamily(
            preset = AppFontPreset.GOOGLE_SANS_FLEX,
            flexWidth = 100f,
            flexRoundness = 0f
        )
        assertNotEquals(wideFamily, normalFamily)

        val headerMatchWide = resolveHomeHeaderFontFamily(
            option = HomeHeaderFontOption.MATCH_APP,
            appPreset = AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED,
            flexWidth = 138f,
            flexRoundness = 100f
        )
        val headerExplicitWide = resolveHomeHeaderFontFamily(
            option = HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED
        )
        assertEquals(headerExplicitWide, headerMatchWide)
    }

    @Test
    fun `settings sheet exposes Font Studio controls and Accord player option`() {
        var selectedPreset: AppFontPreset? = null
        var selectedHeaderFont: HomeHeaderFontOption? = null
        var selectedLook: NowPlayingLook? = null
        var resetClicked = false

        composeRule.setContent {
            SonoraTheme(
                appFontPreset = AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED,
                fontFlexWidth = 138f,
                fontFlexRoundness = 100f,
                homeHeaderFont = HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED
            ) {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        nowPlayingLook = NowPlayingLook.ACCORD,
                        appFontPreset = AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED,
                        fontFlexWidth = 138f,
                        fontFlexRoundness = 100f,
                        homeHeaderFont = HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED
                    ),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onNowPlayingLookChange = { selectedLook = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {},
                    onAppFontPresetChange = { selectedPreset = it },
                    onHomeHeaderFontChange = { selectedHeaderFont = it },
                    onResetFontStudio = { resetClicked = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_np_look_accord").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(NowPlayingLook.ACCORD, selectedLook)

        composeRule.onNodeWithTag("font_studio_settings_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_preview_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_preset_google_sans_flex_wide_rounded")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertEquals(AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED, selectedPreset)

        composeRule.onNodeWithTag("settings_font_width_slider").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_roundness_slider").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("settings_home_header_font_playfair_display")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertEquals(HomeHeaderFontOption.PLAYFAIR_DISPLAY, selectedHeaderFont)

        composeRule.onNodeWithTag("settings_pick_custom_font_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reset_font_studio_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(resetClicked)
    }

    @Test
    fun `layout picker includes Accord and can apply it`() {
        var appliedLook: NowPlayingLook? = null
        composeRule.setContent {
            SonoraTheme {
                NowPlayingLayoutPickerDialog(
                    selectedLook = NowPlayingLook.ACCORD,
                    onApply = { appliedLook = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("layout_picker_tab_accord").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("layout_picker_apply").performClick()
        assertEquals(NowPlayingLook.ACCORD, appliedLook)
    }

    @Test
    fun `accord player renders main controls and switches between inline lyrics and queue panes`() {
        val song = sampleSong()
        var playPauseClicks = 0
        var collapseClicks = 0

        composeRule.setContent {
            SonoraTheme {
                AccordNowPlayingContent(
                    song = song,
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        durationMs = song.durationMs,
                        positionMs = 42_000L
                    ),
                    favoriteSong = true,
                    lyricsState = LyricsUiState(songId = song.id, queryTitle = song.title),
                    albumArtPalette = null,
                    artCornerRadiusDp = 20f,
                    showArtShadow = true,
                    showArtistName = true,
                    showAlbumName = true,
                    showTrackBadge = true,
                    showFavoriteButton = true,
                    showLyricsPreview = true,
                    showBottomDock = true,
                    showSeekTimes = true,
                    showRemainingTime = true,
                    showSecondaryControls = true,
                    showVolumeSlider = true,
                    playPauseArtZoom = true,
                    titleScale = 1f,
                    controlScale = 1f,
                    lyricsTextScale = 1f,
                    accentMode = NowPlayingAccentMode.ALBUM_ART,
                    lyricsOffsetMs = 0L,
                    lyricsRomanizationEnabled = false,
                    liveArtScale = 1f,
                    onLiveArtScaleChange = {},
                    onAlbumArtScaleCommit = {},
                    onCollapse = { collapseClicks++ },
                    onPrepareLyrics = {},
                    onOpenFullLyricsEditor = {},
                    onOpenMoreMenu = {},
                    moreDropdownContent = {},
                    onScrubStateChange = {},
                    onSeekTo = {},
                    onToggleFavorite = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onSkipPrevious = {},
                    onTogglePlayPause = { playPauseClicks++ },
                    onSkipNext = {},
                    onSelectQueueIndex = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accord_now_playing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_play_pause").performClick()
        assertEquals(1, playPauseClicks)

        composeRule.onNodeWithTag("accord_lyrics_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("accord_lyrics_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("accord_subpane_back").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accord_queue_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("accord_queue_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("accord_subpane_back").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("now_playing_collapse").performClick()
        composeRule.waitForIdle()
        assertEquals(1, collapseClicks)
    }

    @Test
    fun `home screen renders customized top header font on brand title and welcome banner`() {
        val song = sampleSong()
        composeRule.setContent {
            SonoraTheme(
                appFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
                homeHeaderFont = HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED
            ) {
                HomeScreen(
                    uiState = MusicLibraryUiState(
                        allSongs = listOf(song),
                        songs = listOf(song),
                        allSongsCount = 1,
                        recentSongs = listOf(song),
                        favoriteSongs = listOf(song),
                        mostPlayedSongs = listOf(song),
                        hasAudioPermission = true,
                        homeStyle = HomeStyle.DEFAULT,
                        homeUserName = "Alex",
                        homeHeaderFont = HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED
                    ),
                    playbackState = PlaybackUiState(currentSong = song),
                    bottomContentPadding = 80.dp,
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
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("default_home_brand_title").assertIsDisplayed()
        composeRule.onNodeWithTag("default_home_welcome_name", useUnmergedTree = true).assertIsDisplayed()
    }
}
