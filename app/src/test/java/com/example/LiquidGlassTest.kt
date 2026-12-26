package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.SongEntity
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.SonoraRoutes
import com.example.ui.glass.GlassMorphStackAction
import com.example.ui.glass.LiquidGlassMorphingStackMenu
import com.example.ui.glass.LiquidGlassRadialController
import com.example.ui.glass.LiquidGlassRadialMenuHost
import com.example.ui.glass.LiquidGlassSegmentedStrip
import com.example.ui.glass.LocalLiquidGlassAppearance
import com.example.ui.glass.RadialMenuAction
import com.example.ui.glass.buildLiquidGlassAppearance
import com.example.ui.glass.GlassFloatingNavigationBar
import com.example.ui.screens.LiquidGlassNowPlayingContent
import com.example.ui.screens.LiquidGlassSettingsSection
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import com.example.ui.topLevelDestinations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiquidGlassTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong() = SongEntity(
        id = 42L,
        uri = "content://media/audio/42",
        title = "Glass Echoes",
        artist = "BitFlow Collective",
        album = "Optical Waves",
        trackNumber = 1,
        year = 2025,
        durationMs = 215_000L,
        dateAddedSec = 1_700_000_000L,
        dateModifiedSec = 1_700_000_000L,
        folderName = "Music",
        playCount = 7,
        lastPlayedAt = 1_700_000_100L
    )

    @Test
    fun `settings backup round trips liquid glass preferences and player look`() {
        val original = UserPreferences(
            nowPlayingLook = NowPlayingLook.LIQUID_GLASS,
            liquidGlassEnabled = true,
            glassBlurRadiusDp = 28f,
            glassRefractionStrength = 0.85f,
            glassOpacity = 0.44f,
            glassRimIntensity = 0.90f
        )

        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertEquals(NowPlayingLook.LIQUID_GLASS, restored.nowPlayingLook)
        assertTrue(restored.liquidGlassEnabled)
        assertEquals(28f, restored.glassBlurRadiusDp, 0.01f)
        assertEquals(0.85f, restored.glassRefractionStrength, 0.01f)
        assertEquals(0.44f, restored.glassOpacity, 0.01f)
        assertEquals(0.90f, restored.glassRimIntensity, 0.01f)
    }

    @Test
    fun `buildLiquidGlassAppearance generates dark smoked and bright pastel tokens`() {
        val palette = AlbumArtPalette(
            seed = Color(0xFF7B57E8),
            vibrant = Color(0xFF9C7AFF),
            darkSurface = Color(0xFF14111D),
            accent = Color(0xFFFFA58C)
        )
        val appearance = buildLiquidGlassAppearance(
            enabled = true,
            isDark = true,
            blurRadiusDp = 22f,
            refractionStrength = 0.7f,
            glassOpacity = 0.52f,
            rimIntensity = 0.8f,
            springPhysicsEnabled = true,
            colorScheme = darkColorScheme(),
            albumArtPalette = palette
        )

        assertTrue(appearance.enabled)
        assertTrue(appearance.smokedSurface.luminance() < 0.15f)
        assertTrue(appearance.pastelPillSurface.luminance() > 0.65f)
        assertTrue(appearance.pastelPeachSurface.luminance() > 0.65f)
        assertTrue(appearance.onPastelInk.luminance() < 0.10f)
    }

    @Test
    fun `floating glass nav bar and segmented strip switch selections cleanly`() {
        var currentRoute by mutableStateOf(SonoraRoutes.ROUTE_HOME)
        var detachedClicks = 0
        var selectedSpeed by mutableStateOf("1×")

        composeRule.setContent {
            val appearance = buildLiquidGlassAppearance(
                enabled = true,
                isDark = true,
                blurRadiusDp = 20f,
                refractionStrength = 0.65f,
                glassOpacity = 0.52f,
                rimIntensity = 0.72f,
                springPhysicsEnabled = true,
                colorScheme = darkColorScheme(),
                albumArtPalette = null
            )
            SonoraTheme(liquidGlassEnabled = true) {
                CompositionLocalProvider(LocalLiquidGlassAppearance provides appearance) {
                    androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
                        LiquidGlassSegmentedStrip(
                            items = listOf("0.5×", "1×", "2×", "5×"),
                            selectedItem = selectedSpeed,
                            labelProvider = { it },
                            onSelect = { selectedSpeed = it },
                            testTagProvider = { "speed_$it" }
                        )
                        GlassFloatingNavigationBar(
                            tabs = topLevelDestinations,
                            currentRoute = currentRoute,
                            onSelectRoute = { currentRoute = it },
                            visible = true,
                            onDetachedActionClick = { detachedClicks++ },
                            applyNavigationBarsPadding = false
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("floating_bottom_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").performClick()
        assertEquals(SonoraRoutes.ROUTE_LIBRARY, currentRoute)

        composeRule.onNodeWithTag("glass_detached_action_button").performClick()
        assertEquals(1, detachedClicks)

        composeRule.onNodeWithTag("speed_2×").performClick()
        assertEquals("2×", selectedSpeed)
    }

    @Test
    fun `morphing stack menu expands actions and triggers click`() {
        var expanded by mutableStateOf(false)
        var triggered by mutableStateOf(false)

        composeRule.setContent {
            SonoraTheme(liquidGlassEnabled = true) {
                LiquidGlassMorphingStackMenu(
                    actions = listOf(
                        GlassMorphStackAction(
                            id = "shuffle",
                            label = "Shuffle All",
                            icon = Icons.Rounded.Shuffle,
                            onClick = { triggered = true }
                        ),
                        GlassMorphStackAction(
                            id = "playlist",
                            label = "New Playlist",
                            icon = Icons.Rounded.Add,
                            onClick = {}
                        )
                    ),
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    collapsedTestTag = "test_morph_fab",
                    sampleBackdrop = false
                )
            }
        }

        composeRule.onNodeWithTag("test_morph_fab").performClick()
        composeRule.waitForIdle()
        assertTrue(expanded)

        composeRule.onNodeWithTag("glass_stack_action_shuffle").performClick()
        composeRule.waitForIdle()
        assertTrue(triggered)
        assertFalse(expanded)
    }

    @Test
    fun `radial arc menu opens at anchor and invokes action orb`() {
        val controller = LiquidGlassRadialController()
        var favoriteClicked = false

        composeRule.setContent {
            SonoraTheme(liquidGlassEnabled = true) {
                LiquidGlassRadialMenuHost(controller = controller) {
                    Box(modifier = Modifier.fillMaxSize())
                }
            }
        }

        composeRule.runOnUiThread {
            controller.show(
                anchorInWindow = Offset(300f, 500f),
                title = "Glass Echoes",
                actions = listOf(
                    RadialMenuAction("play", "Play", Icons.Rounded.PlayArrow) {},
                    RadialMenuAction("queue", "Queue", Icons.AutoMirrored.Rounded.QueueMusic) {},
                    RadialMenuAction("fav", "Favorite", Icons.Rounded.Favorite) { favoriteClicked = true }
                )
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("glass_radial_menu_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("glass_radial_orb_fav").performClick()
        composeRule.waitForIdle()

        assertTrue(favoriteClicked)
        assertFalse(controller.isVisible)
    }

    @Test
    fun `liquid glass now playing controls toggle play pause and speed drawer`() {
        var isPlaying by mutableStateOf(true)
        var speedChangedTo: Float? = null
        val song = sampleSong()

        composeRule.setContent {
            SonoraTheme(liquidGlassEnabled = true) {
                LiquidGlassNowPlayingContent(
                    song = song,
                    playbackState = PlaybackUiState(currentSong = song, isPlaying = isPlaying),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(),
                    albumArtPalette = null,
                    showArtistName = true,
                    showFavoriteButton = true,
                    showSeekTimes = true,
                    showRemainingTime = false,
                    showLyricsPreview = false,
                    showSecondaryControls = true,
                    playPauseArtZoom = true,
                    lyricsTextScale = 1f,
                    lyricsOffsetMs = 0L,
                    lyricsRomanizationEnabled = false,
                    onCollapse = {},
                    onPrepareLyrics = {},
                    onOpenFullLyricsEditor = {},
                    onOpenQueue = {},
                    onOpenMoreMenu = {},
                    moreDropdownContent = {},
                    onScrubStateChange = {},
                    onSeekTo = {},
                    onToggleFavorite = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onSkipPrevious = {},
                    onTogglePlayPause = { isPlaying = !isPlaying },
                    onSkipNext = {},
                    onSpeedChange = { speedChangedTo = it }
                )
            }
        }

        composeRule.onNodeWithTag("liquid_glass_now_playing_root").assertIsDisplayed()
        composeRule.onNodeWithTag("now_playing_play_pause_button").performClick()
        assertFalse(isPlaying)

        composeRule.onNodeWithTag("liquid_glass_speed_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1.5×").performClick()
        assertEquals(1.5f, speedChangedTo ?: 0f, 0.01f)
    }

    @Test
    fun `liquid glass settings section toggles glass mode and opens font picker`() {
        var glassEnabled by mutableStateOf(false)
        var fontPickCalls = 0
        var resetTuningCalls = 0

        composeRule.setContent {
            SonoraTheme {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    LiquidGlassSettingsSection(
                        uiState = MusicLibraryUiState(
                            liquidGlassEnabled = glassEnabled,
                            customFontPath = null
                        ),
                        onLiquidGlassEnabledChange = { glassEnabled = it },
                        onBlurRadiusChange = {},
                        onRefractionStrengthChange = {},
                        onOpacityChange = {},
                        onRimIntensityChange = {},
                        onSpringPhysicsChange = {},
                        onResetGlassTuning = { resetTuningCalls++ },
                        onUseLiquidGlassPlayer = {},
                        onPickCustomFont = { fontPickCalls++ },
                        onResetCustomFont = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("liquid_glass_settings_section").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_liquid_glass_switch").performScrollTo().performClick()
        assertTrue(glassEnabled)

        composeRule.onNodeWithTag("settings_pick_custom_font_button").performScrollTo().performClick()
        assertEquals(1, fontPickCalls)

        composeRule.onNodeWithTag("settings_glass_reset_button").performScrollTo().performClick()
        assertEquals(1, resetTuningCalls)
    }
}
