package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsSource
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.player.EqualizerSpec
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.FirstTimeSetupScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.MiniPlayerStyle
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
class FirstTimeSetupTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `fresh repository has no persisted preferences and setup incomplete, while restore marks setup complete`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(context)
        val initial = repo.getSnapshot()
        assertFalse(initial.firstTimeSetupCompleted)
        assertFalse(initial.hasPersistedPreferences)

        repo.setFirstTimeSetupCompleted(true)
        val afterComplete = repo.getSnapshot()
        assertTrue(afterComplete.firstTimeSetupCompleted)
        assertTrue(afterComplete.hasPersistedPreferences)

        repo.setFirstTimeSetupCompleted(false)
        assertFalse(repo.getSnapshot().firstTimeSetupCompleted)

        repo.restorePreferences(UserPreferences(themeMode = AppThemeMode.LIGHT))
        val afterRestore = repo.getSnapshot()
        assertTrue(afterRestore.firstTimeSetupCompleted)
        assertTrue(afterRestore.hasPersistedPreferences)
        assertEquals(AppThemeMode.LIGHT, afterRestore.themeMode)
    }

    @Test
    fun `welcome step handles backup restore action and shows quick finish when restored`() {
        var restoreClicked = false
        var finished = false
        var restoredFlag by mutableStateOf(false)

        composeRule.setContent {
            SonoraTheme {
                FirstTimeSetupScreen(
                    uiState = MusicLibraryUiState(preferencesLoaded = true),
                    backupRestoredInSetup = restoredFlag,
                    onRestoreBackup = { restoreClicked = true },
                    onFinish = { finished = true }
                )
            }
        }

        composeRule.onNodeWithTag("setup_step_welcome").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_restore_backup_button").performScrollTo().performClick()
        assertTrue(restoreClicked)

        restoredFlag = true
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("setup_restore_finish_button").performScrollTo().performClick()
        assertTrue(finished)
    }

    @Test
    fun `wizard steps navigate cleanly and wire music, appearance, profile, lyrics, and audio controls`() {
        var state by mutableStateOf(
            MusicLibraryUiState(
                preferencesLoaded = true,
                hasAudioPermission = false,
                allSongsUnfiltered = listOf(
                    SongEntity(
                        id = 1L,
                        title = "Track One",
                        artist = "Artist",
                        album = "Album",
                        durationMs = 180_000L,
                        uri = "content://media/1",
                        folderName = "Downloads"
                    )
                )
            )
        )
        var requestedAudioPermission = false
        var importedM3u = false
        var pickedAvatar = false
        var pickedLrcFolder = false
        var requestedBackground = false
        var appliedEqPreset: EqualizerSpec.Preset? = null
        var finished = false

        composeRule.setContent {
            SonoraTheme {
                FirstTimeSetupScreen(
                    uiState = state,
                    onRequestAudioPermission = { requestedAudioPermission = true },
                    onImportM3u = { importedM3u = true },
                    onToggleFolderBlacklist = { folder, blocked ->
                        val next = state.blacklistedFolders.toMutableSet()
                        if (blocked) next.add(folder) else next.remove(folder)
                        state = state.copy(blacklistedFolders = next)
                    },
                    onThemeModeChange = { state = state.copy(themeMode = it) },
                    onSeekBarStyleChange = { state = state.copy(seekBarStyle = it) },
                    onMiniPlayerStyleChange = { state = state.copy(miniPlayerStyle = it) },
                    onHomeUserNameChange = { state = state.copy(homeUserName = it) },
                    onPickAvatar = { pickedAvatar = true },
                    onHomeStyleChange = { state = state.copy(homeStyle = it) },
                    onSelectLyricsSource = { state = state.copy(preferredLyricsSource = it) },
                    onPreferLocalLyricsChange = { state = state.copy(preferLocalLyrics = it) },
                    onPickLrcFolder = { pickedLrcFolder = true },
                    onLyricsRomanizationChange = { state = state.copy(lyricsRomanizationEnabled = it) },
                    onApplyEqPreset = { preset ->
                        appliedEqPreset = preset
                        state = state.copy(eqEnabled = true, eqPreset = preset.name)
                    },
                    onShakeToShuffleChange = { state = state.copy(shakeToShuffleEnabled = it) },
                    onHapticsEnabledChange = { state = state.copy(hapticsEnabled = it) },
                    onRequestBackgroundReadiness = { requestedBackground = true },
                    onFinish = { finished = true }
                )
            }
        }

        // Step 1 -> Step 2 (Music)
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_music").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_grant_scan_button").performScrollTo().performClick()
        assertTrue(requestedAudioPermission)
        composeRule.onNodeWithTag("setup_folder_chip_ringtones").performScrollTo().performClick()
        assertTrue(state.blacklistedFolders.contains("Ringtones"))
        composeRule.onNodeWithTag("setup_import_m3u_button").performScrollTo().performClick()
        assertTrue(importedM3u)

        // Step 2 -> Step 3 (Appearance)
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_appearance").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_theme_mode_light").performScrollTo().performClick()
        assertEquals(AppThemeMode.LIGHT, state.themeMode)
        composeRule.onNodeWithTag("setup_look_carousel").assertDoesNotExist()
        composeRule.onNodeWithTag("setup_seek_style_waveform").performScrollTo().performClick()
        assertEquals(NowPlayingSeekBarStyle.WAVEFORM, state.seekBarStyle)
        composeRule.onNodeWithTag("setup_mini_player_extera").performScrollTo().performClick()
        assertEquals(MiniPlayerStyle.EXTERA, state.miniPlayerStyle)

        // Step 3 -> Step 4 (Profile)
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_name_input").performScrollTo().performTextInput("Alex")
        assertEquals("Alex", state.homeUserName)
        composeRule.onNodeWithTag("setup_avatar_button").performScrollTo().performClick()
        assertTrue(pickedAvatar)
        composeRule.onNodeWithTag("setup_home_style_echo_x").performScrollTo().performClick()
        assertEquals(HomeStyle.ECHO_X, state.homeStyle)

        // Step 4 -> Step 5 (Lyrics)
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_lyrics").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_lyrics_source_lrclib").performScrollTo().performClick()
        assertEquals(LyricsSource.LRCLIB, state.preferredLyricsSource)
        composeRule.onNodeWithTag("setup_prefer_local_lyrics_switch").performScrollTo().performClick()
        assertTrue(state.preferLocalLyrics)
        composeRule.onNodeWithTag("setup_lrc_folder_button").performScrollTo().performClick()
        assertTrue(pickedLrcFolder)
        composeRule.onNodeWithTag("setup_romanization_switch").performScrollTo().performClick()
        assertTrue(state.lyricsRomanizationEnabled)

        // Step 5 -> Step 6 (Audio & Battery) -> Back -> Next -> Finish
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_audio").assertIsDisplayed()

        composeRule.onNodeWithTag("setup_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_step_lyrics").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_next_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("setup_eq_preset_bass_boost").performScrollTo().performClick()
        assertEquals("Bass Boost", appliedEqPreset?.name)
        composeRule.onNodeWithTag("setup_shake_shuffle_switch").performScrollTo().performClick()
        assertTrue(state.shakeToShuffleEnabled)
        composeRule.onNodeWithTag("setup_battery_button").performScrollTo().performClick()
        assertTrue(requestedBackground)
        composeRule.onNodeWithTag("setup_finish_button").performClick()
        assertTrue(finished)
    }

    @Test
    fun `skip button triggers onSkip immediately from any step`() {
        var skipped = false
        composeRule.setContent {
            SonoraTheme {
                FirstTimeSetupScreen(
                    uiState = MusicLibraryUiState(preferencesLoaded = true),
                    onSkip = { skipped = true }
                )
            }
        }

        composeRule.onNodeWithTag("setup_skip_button").performClick()
        assertTrue(skipped)
    }

    @Test
    fun `settings sheet exposes replay first time setup button`() {
        var replayed = false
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
                    onReplayFirstTimeSetup = { replayed = true }
                )
            }
        }

        composeRule.onNodeWithTag("settings_replay_setup_button")
            .performScrollTo()
            .performClick()
        assertTrue(replayed)
    }
}
