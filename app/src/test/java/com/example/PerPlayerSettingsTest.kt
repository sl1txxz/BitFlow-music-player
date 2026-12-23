package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.NowPlayingLookSettings
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import kotlinx.coroutines.runBlocking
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
class PerPlayerSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `legacy backup without perPlayerSettings seeds all 9 looks from flat values`() {
        val legacyJson = """
            {
              "version": 4,
              "nowPlayingLook": "EXTERA",
              "albumArtScale": 1.25,
              "artCornerRadiusDp": 16.0,
              "seekBarStyle": "FLAT",
              "showAlbumName": true,
              "customBackgroundBlur": true,
              "customBackgroundDim": 0.65
            }
        """.trimIndent()

        val restored = SettingsBackupCodec.importFromJson(legacyJson).getOrThrow()
        assertEquals(NowPlayingLook.entries.size, restored.perPlayerSettings.size)
        NowPlayingLook.entries.forEach { look ->
            val profile = restored.settingsFor(look)
            assertEquals("scale for $look", 1.25f, profile.albumArtScale, 0.001f)
            assertEquals("corner for $look", 16f, profile.artCornerRadiusDp, 0.01f)
            assertEquals("seek style for $look", NowPlayingSeekBarStyle.FLAT, profile.seekBarStyle)
            assertTrue("showAlbumName for $look", profile.showAlbumName)
        }
        assertTrue(restored.customBackgroundBlur)
        assertEquals(0.65f, restored.customBackgroundDim, 0.001f)
    }

    @Test
    fun `backup v5 round-trips distinct per-player profiles and keeps active look mirrored`() {
        val extera = NowPlayingLookSettings(
            albumArtScale = 1.25f,
            seekBarStyle = NowPlayingSeekBarStyle.THICK,
            showAlbumName = true
        )
        val poster = NowPlayingLookSettings(
            albumArtScale = 0.75f,
            artCornerRadiusDp = 40f,
            showSeekTimes = false
        )
        val shift = NowPlayingLookSettings(
            showVolumeSlider = false,
            lyricsTextScale = 1.20f
        )
        val allProfiles = NowPlayingLook.entries.associateWith { NowPlayingLookSettings.defaults() } +
            mapOf(
                NowPlayingLook.EXTERA to extera,
                NowPlayingLook.POSTER to poster,
                NowPlayingLook.SHIFT to shift
            )
        val original = UserPreferences(
            nowPlayingLook = NowPlayingLook.POSTER,
            perPlayerSettings = allProfiles,
            customBackgroundBlur = true,
            customBackgroundApplyToNowPlaying = true
        ).withActiveLookSettingsMirrored(poster, allProfiles)

        val encoded = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(encoded).getOrThrow()

        assertEquals(NowPlayingLook.POSTER, restored.nowPlayingLook)
        assertEquals(0.75f, restored.albumArtScale, 0.001f)
        assertEquals(40f, restored.artCornerRadiusDp, 0.01f)
        assertFalse(restored.showSeekTimes)

        assertEquals(1.25f, restored.settingsFor(NowPlayingLook.EXTERA).albumArtScale, 0.001f)
        assertEquals(NowPlayingSeekBarStyle.THICK, restored.settingsFor(NowPlayingLook.EXTERA).seekBarStyle)
        assertTrue(restored.settingsFor(NowPlayingLook.EXTERA).showAlbumName)

        assertFalse(restored.settingsFor(NowPlayingLook.SHIFT).showVolumeSlider)
        assertEquals(1.20f, restored.settingsFor(NowPlayingLook.SHIFT).lyricsTextScale, 0.001f)

        assertTrue(restored.customBackgroundBlur)
        assertTrue(restored.customBackgroundApplyToNowPlaying)
    }

    @Test
    fun `repository keeps player profiles isolated, mirrors active switch, resets one, and copies one`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(context)
        repo.restorePreferences(UserPreferences(nowPlayingLook = NowPlayingLook.DEFAULT))

        repo.updatePlayerSettings(NowPlayingLook.EXTERA) {
            it.copy(albumArtScale = 1.30f, seekBarStyle = NowPlayingSeekBarStyle.THICK)
        }
        repo.updatePlayerSettings(NowPlayingLook.SHIFT) {
            it.copy(albumArtScale = 0.80f, showVolumeSlider = false)
        }

        val whileDefaultActive = repo.getSnapshot()
        assertEquals(NowPlayingLook.DEFAULT, whileDefaultActive.nowPlayingLook)
        assertEquals(1.0f, whileDefaultActive.albumArtScale, 0.001f)
        assertEquals(1.30f, whileDefaultActive.settingsFor(NowPlayingLook.EXTERA).albumArtScale, 0.001f)
        assertEquals(0.80f, whileDefaultActive.settingsFor(NowPlayingLook.SHIFT).albumArtScale, 0.001f)

        repo.setNowPlayingLook(NowPlayingLook.EXTERA)
        val afterSwitchExtera = repo.getSnapshot()
        assertEquals(NowPlayingLook.EXTERA, afterSwitchExtera.nowPlayingLook)
        assertEquals(1.30f, afterSwitchExtera.albumArtScale, 0.001f)
        assertEquals(NowPlayingSeekBarStyle.THICK, afterSwitchExtera.seekBarStyle)

        repo.copyPlayerSettings(NowPlayingLook.SHIFT, NowPlayingLook.POSTER)
        val afterCopy = repo.getSnapshot()
        assertEquals(0.80f, afterCopy.settingsFor(NowPlayingLook.POSTER).albumArtScale, 0.001f)
        assertFalse(afterCopy.settingsFor(NowPlayingLook.POSTER).showVolumeSlider)

        repo.resetPlayerSettings(NowPlayingLook.EXTERA)
        val afterReset = repo.getSnapshot()
        assertEquals(1.0f, afterReset.settingsFor(NowPlayingLook.EXTERA).albumArtScale, 0.001f)
        assertEquals(NowPlayingSeekBarStyle.WAVY, afterReset.settingsFor(NowPlayingLook.EXTERA).seekBarStyle)
        assertEquals(0.80f, afterReset.settingsFor(NowPlayingLook.SHIFT).albumArtScale, 0.001f)
        assertEquals(0.80f, afterReset.settingsFor(NowPlayingLook.POSTER).albumArtScale, 0.001f)
    }

    @Test
    fun `settings sheet lets user pick another player, copy settings, and reset only that player`() {
        var resetLook: NowPlayingLook? = null
        var copyPair: Pair<NowPlayingLook, NowPlayingLook>? = null

        val posterProfile = NowPlayingLookSettings(albumArtScale = 0.70f, showAlbumName = true)
        val profiles = NowPlayingLook.entries.associateWith { NowPlayingLookSettings.defaults() } +
            mapOf(NowPlayingLook.POSTER to posterProfile)

        composeRule.setContent {
            SonoraTheme {
                EchoXSettingsSheet(
                    uiState = MusicLibraryUiState(
                        nowPlayingLook = NowPlayingLook.DEFAULT,
                        perPlayerSettings = profiles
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
                    onClearLyricsCache = {},
                    onResetPlayerSettings = { resetLook = it },
                    onCopyPlayerSettings = { from, to -> copyPair = from to to }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_editing_player_status")
            .performScrollTo()
            .assertTextEquals("Editing Default (Active)")

        composeRule.onNodeWithTag("settings_player_selector_row")
            .performScrollTo()
            .performScrollToKey(NowPlayingLook.POSTER.name)
        composeRule.onNodeWithTag("settings_player_chip_poster")
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_editing_player_status")
            .assertTextEquals("Editing Poster")

        composeRule.onNodeWithTag("settings_reset_player_button")
            .performScrollTo()
            .performClick()
        assertEquals(NowPlayingLook.POSTER, resetLook)

        composeRule.onNodeWithTag("settings_copy_player_button")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("copy_player_settings_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("copy_target_shift")
            .performScrollTo()
            .performClick()
        assertEquals(NowPlayingLook.POSTER to NowPlayingLook.SHIFT, copyPair)
    }
}
