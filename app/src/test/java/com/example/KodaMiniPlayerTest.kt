package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.KodaMiniPlayerBar
import com.example.ui.screens.MiniPlayerProgress
import com.example.ui.screens.resolveKodaAdjacentSong
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.SonoraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KodaMiniPlayerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val queueSongs = listOf(
        SongEntity(
            id = 1L,
            uri = "content://media/external/audio/media/1",
            title = "Velvet Orbit",
            artist = "Koda Trio",
            album = "Afterglow",
            durationMs = 210_000L,
            albumId = 10L
        ),
        SongEntity(
            id = 2L,
            uri = "content://media/external/audio/media/2",
            title = "Amber Glass",
            artist = "Harbor Lights",
            album = "Late Signals",
            durationMs = 195_000L,
            albumId = 11L
        ),
        SongEntity(
            id = 3L,
            uri = "content://media/external/audio/media/3",
            title = "Paper Moon",
            artist = "Ivor Ensemble",
            album = "Print Run",
            durationMs = 180_000L,
            albumId = 12L
        )
    )

    @Test
    fun `koda style enum progress flags and backup round-trip work properly`() {
        assertEquals("Koda", MiniPlayerStyle.KODA.label)
        assertEquals(5, MiniPlayerStyle.entries.size)

        assertTrue(MiniPlayerProgress.BOTH.showsFill)
        assertTrue(MiniPlayerProgress.BOTH.showsOutline)
        assertTrue(MiniPlayerProgress.FILL.showsFill)
        assertFalse(MiniPlayerProgress.FILL.showsOutline)
        assertFalse(MiniPlayerProgress.OUTLINE.showsFill)
        assertTrue(MiniPlayerProgress.OUTLINE.showsOutline)
        assertEquals(MiniPlayerProgress.BOTH, MiniPlayerProgress.fromId(null))
        assertEquals(MiniPlayerProgress.FILL, MiniPlayerProgress.fromId("fill"))
        assertEquals(MiniPlayerProgress.OUTLINE, MiniPlayerProgress.fromId("outline"))

        val encoded = SettingsBackupCodec.exportToJson(
            UserPreferences(miniPlayerStyle = MiniPlayerStyle.KODA)
        )
        val decoded = SettingsBackupCodec.importFromJson(encoded).getOrThrow()
        assertEquals(MiniPlayerStyle.KODA, decoded.miniPlayerStyle)
    }

    @Test
    fun `resolveKodaAdjacentSong handles bounds and repeat all wrap around`() {
        assertNull(resolveKodaAdjacentSong(queueSongs, currentIndex = 0, forward = false, repeatMode = RepeatMode.OFF))
        assertEquals(
            queueSongs.last(),
            resolveKodaAdjacentSong(queueSongs, currentIndex = 0, forward = false, repeatMode = RepeatMode.ALL)
        )
        assertEquals(
            queueSongs[2],
            resolveKodaAdjacentSong(queueSongs, currentIndex = 1, forward = true, repeatMode = RepeatMode.OFF)
        )
        assertNull(resolveKodaAdjacentSong(queueSongs, currentIndex = 2, forward = true, repeatMode = RepeatMode.OFF))
        assertEquals(
            queueSongs.first(),
            resolveKodaAdjacentSong(queueSongs, currentIndex = 2, forward = true, repeatMode = RepeatMode.ALL)
        )
    }

    @Test
    fun `koda mini player displays title artist cover toggle and playback controls`() {
        var expandedCount = 0
        var toggleCount = 0
        var nextCount = 0
        var prevCount = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SonoraTheme {
                KodaMiniPlayerBar(
                    playbackState = PlaybackUiState(
                        currentSong = queueSongs[1],
                        queue = queueSongs,
                        currentIndex = 1,
                        isPlaying = true,
                        positionMs = 64_000L,
                        durationMs = 195_000L
                    ),
                    onExpand = { expandedCount++ },
                    onTogglePlayPause = { toggleCount++ },
                    onSkipNext = { nextCount++ },
                    onSkipPrevious = { prevCount++ }
                )
            }
        }
        repeat(6) { composeRule.mainClock.advanceTimeBy(16L) }

        composeRule.onNodeWithTag("koda_mini_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_title", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Amber Glass")
        composeRule.onNodeWithTag("mini_player_subtitle", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Harbor Lights")

        composeRule.onNodeWithTag("koda_mini_artwork_toggle", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, toggleCount)

        composeRule.onNodeWithTag("mini_player_play_pause", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(2, toggleCount)

        composeRule.onNodeWithTag("mini_player_next", useUnmergedTree = true).performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, nextCount)

        composeRule.onNodeWithTag("mini_player_bar").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, expandedCount)

        composeRule.onNodeWithTag("mini_player_bar").performTouchInput { swipeLeft() }
        repeat(4) { composeRule.mainClock.advanceTimeBy(50L) }
        assertEquals(2, nextCount)

        composeRule.onNodeWithTag("mini_player_bar").performTouchInput { swipeRight() }
        repeat(4) { composeRule.mainClock.advanceTimeBy(50L) }
        assertEquals(1, prevCount)
    }

    @Test
    fun `settings sheet allows selecting Koda mini player style`() {
        var selected = MiniPlayerStyle.EXPRESSIVE
        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(miniPlayerStyle = selected),
                    cachedLyricsCount = 0,
                    onDismiss = {},
                    onSyncMusic = {},
                    onRequestPermission = {},
                    onImportFiles = {},
                    onImportFolder = {},
                    onThemeModeChange = {},
                    onDynamicColorChange = {},
                    onMiniPlayerStyleChange = { selected = it },
                    onSelectPreferredLyricsSource = {},
                    onToggleAutoFetchLyrics = {},
                    onClearLyricsCache = {}
                )
            }
        }

        composeRule.onNodeWithTag("settings_mini_player_style_koda")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(MiniPlayerStyle.KODA, selected)
    }

    @Test
    fun `koda mini player shrinks into corner bubble when compact and tapping expands pill`() {
        var compactState by mutableStateOf(false)
        var expandPlayerCount = 0
        var toggleCount = 0
        var nextCount = 0
        var pillLeftPx = 0f
        var pillRightPx = 0f
        var pillWidthPx = 0f
        var containerRightPx = 0f
        var densityScale = 1f

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            densityScale = LocalDensity.current.density
            SonoraTheme {
                Box(
                    modifier = Modifier
                        .width(360.dp)
                        .onGloballyPositioned { containerRightPx = it.boundsInRoot().right }
                ) {
                    KodaMiniPlayerBar(
                        playbackState = PlaybackUiState(
                            currentSong = queueSongs[0],
                            queue = queueSongs,
                            currentIndex = 0,
                            isPlaying = true,
                            positionMs = 30_000L,
                            durationMs = 210_000L
                        ),
                        compact = compactState,
                        onExpandFromCompact = { compactState = false },
                        onExpand = { expandPlayerCount++ },
                        onTogglePlayPause = { toggleCount++ },
                        onSkipNext = { nextCount++ },
                        modifier = Modifier
                    )
                    // Observe pill bounds in a thin wrapper test check via root bounds below
                }
            }
        }
        repeat(6) { composeRule.mainClock.advanceTimeBy(16L) }

        val expandedBounds = composeRule.onNodeWithTag("mini_player_bar").fetchSemanticsNode().boundsInRoot
        pillWidthPx = expandedBounds.width
        assertTrue(pillWidthPx > 300f * densityScale)

        // Trigger scroll shrink -> compact corner bubble
        compactState = true
        repeat(45) { composeRule.mainClock.advanceTimeBy(16L) }

        val compactBounds = composeRule.onNodeWithTag("mini_player_bar").fetchSemanticsNode().boundsInRoot
        pillLeftPx = compactBounds.left
        pillRightPx = compactBounds.right
        val bubbleWidthDp = compactBounds.width / densityScale
        assertEquals(68f, bubbleWidthDp, 2f)
        // Docked at the bottom-end corner
        assertEquals(containerRightPx, pillRightPx, 4f)
        assertTrue(pillLeftPx > expandedBounds.left + 200f * densityScale)

        // Action buttons are removed while compact, artwork bubble remains visible
        composeRule.onNodeWithTag("mini_player_play_pause").assertDoesNotExist()
        composeRule.onNodeWithTag("mini_player_next").assertDoesNotExist()
        composeRule.onNodeWithTag("koda_mini_artwork_toggle", useUnmergedTree = true).assertIsDisplayed()

        // Horizontal swipe past the bubble does not skip tracks or accidentally expand
        composeRule.onNodeWithTag("mini_player_bar").performTouchInput {
            swipeLeft(startX = centerX, endX = -width.toFloat())
        }
        repeat(4) { composeRule.mainClock.advanceTimeBy(50L) }
        assertEquals(0, nextCount)
        assertTrue(compactState)

        // Tapping shrunk bubble expands back to full pill without toggling play/pause or opening Now Playing
        composeRule.onNodeWithTag("mini_player_bar").performClick()
        repeat(45) { composeRule.mainClock.advanceTimeBy(16L) }

        assertFalse(compactState)
        assertEquals(0, toggleCount)
        assertEquals(0, expandPlayerCount)

        val restoredBounds = composeRule.onNodeWithTag("mini_player_bar").fetchSemanticsNode().boundsInRoot
        assertTrue(restoredBounds.width > 300f * densityScale)
        composeRule.onNodeWithTag("mini_player_play_pause", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_title", useUnmergedTree = true).assertIsDisplayed()

        // Tapping again once expanded opens Now Playing
        composeRule.onNodeWithTag("mini_player_bar").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, expandPlayerCount)
    }
}
