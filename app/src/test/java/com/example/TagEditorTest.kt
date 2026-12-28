package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.tags.AudioTagInfo
import com.example.data.tags.EditableAudioTags
import com.example.data.tags.TagWriteOutcome
import com.example.data.tags.TagWriter
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.TagEditorSheet
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import kotlinx.coroutines.runBlocking
import org.jaudiotagger.tag.FieldKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TagEditorTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong() = SongEntity(
        id = 101L,
        title = "Midnight Signal",
        artist = "Retro Pulse",
        album = "Analog Dreams",
        albumId = 12L,
        albumArtist = "Retro Pulse Collective",
        composer = "A. Synth",
        genre = "Synthwave",
        year = 2025,
        trackNumber = 3,
        durationMs = 205_000L,
        uri = "content://media/external/audio/media/101",
        displayName = "midnight_signal.mp3",
        mimeType = "audio/mpeg",
        folderName = "Music",
        dateAddedSec = 500L
    )

    @Test
    fun `EditableAudioTags maps all fields to jaudiotagger FieldKeys`() {
        val tags = EditableAudioTags(
            title = "  Starlight  ",
            artist = "Orbit",
            album = "Cosmos",
            albumArtist = "Orbit Crew",
            composer = "J. Doe",
            genre = "Ambient",
            year = "2026",
            trackNumber = "4/10",
            discNumber = "1",
            comment = "Remastered",
            lyrics = "[00:01.00]Hello"
        )
        val map = tags.toFieldKeyMap()
        assertEquals("Starlight", map[FieldKey.TITLE])
        assertEquals("Orbit", map[FieldKey.ARTIST])
        assertEquals("Cosmos", map[FieldKey.ALBUM])
        assertEquals("Orbit Crew", map[FieldKey.ALBUM_ARTIST])
        assertEquals("J. Doe", map[FieldKey.COMPOSER])
        assertEquals("Ambient", map[FieldKey.GENRE])
        assertEquals("2026", map[FieldKey.YEAR])
        assertEquals("4/10", map[FieldKey.TRACK])
        assertEquals("1", map[FieldKey.DISC_NO])
        assertEquals("Remastered", map[FieldKey.COMMENT])
        assertEquals("[00:01.00]Hello", map[FieldKey.LYRICS])
    }

    @Test
    fun `TagWriter writeTagsToFiles returns structured Failure for missing paths`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val outcome = TagWriter.writeTagsToFiles(
            context = context,
            info = AudioTagInfo(
                filePaths = listOf("/nonexistent/path/track.mp3"),
                fieldKeyValueMap = mapOf(FieldKey.TITLE to "Updated")
            )
        )
        assertTrue(outcome is TagWriteOutcome.Failure)
    }

    @Test
    fun `now playing three-dot menu shows Tag Editor button and opens TagEditorSheet`() {
        val song = sampleSong()
        composeRule.setContent {
            SonoraTheme {
                NowPlayingOverlay(
                    playbackState = PlaybackUiState(
                        currentSong = song,
                        queue = listOf(song),
                        currentIndex = 0,
                        isPlaying = true,
                        durationMs = song.durationMs,
                        positionMs = 15_000L
                    ),
                    favoriteSong = false,
                    lyricsState = LyricsUiState(songId = song.id, queryTitle = song.title),
                    nowPlayingLook = NowPlayingLook.DEFAULT,
                    onCollapse = {},
                    onPrepareLyrics = {},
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

        composeRule.onNodeWithTag("now_playing_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("now_playing_tag_editor_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_editor_sheet").assertIsDisplayed()
    }

    @Test
    fun `TagEditorSheet edits fields and passes updated tags on Save`() {
        val song = sampleSong()
        var savedTags: EditableAudioTags? = null
        var savedWriteToFile: Boolean? = null

        composeRule.setContent {
            SonoraTheme {
                TagEditorSheet(
                    song = song,
                    onSaveTags = { _, tags, _, _, writeToFile, _, onResult ->
                        savedTags = tags
                        savedWriteToFile = writeToFile
                        onResult(TagWriteOutcome.Success(wroteEmbeddedFile = false, message = "ok"))
                    },
                    onCommitPendingWrite = { _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tag_editor_title_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("tag_editor_title_input").performTextInput("Neon Horizon")

        composeRule.onNodeWithTag("tag_editor_year_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("tag_editor_year_input").performTextInput("2026")

        composeRule.onNodeWithTag("tag_editor_advanced_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_editor_comment_input").performScrollTo().performTextInput("Vinyl rip")

        composeRule.onNodeWithTag("tag_editor_save_button").performClick()
        composeRule.waitForIdle()

        assertEquals("Neon Horizon", savedTags?.title)
        assertEquals("2026", savedTags?.year)
        assertEquals("Vinyl rip", savedTags?.comment)
        assertEquals(true, savedWriteToFile)
    }
}
