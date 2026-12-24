package com.example

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.SortOrder
import com.example.data.model.sortSongs
import com.example.data.smart.SmartPlaylistDefinition
import com.example.data.smart.SmartPlaylistEvaluator
import com.example.data.smart.SmartPlaylistSortField
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.SongsListContent
import com.example.ui.screens.buildFolderGroups
import com.example.ui.theme.SonoraTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SongListStabilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun buildTiedSongs(count: Int): List<SongEntity> {
        return (1..count).map { index ->
            val id = index.toLong()
            SongEntity(
                id = id,
                uri = "content://media/audio/$id",
                title = "Track ${index.toString().padStart(2, '0')}",
                artist = "Shared Artist",
                album = "Shared Album",
                trackNumber = 0,
                year = 2024,
                durationMs = 200_000L,
                dateAddedSec = 1_700_000_000L,
                dateModifiedSec = 1_700_000_000L,
                folderName = "Music",
                playCount = 0,
                lastPlayedAt = 0L
            )
        }
    }

    @Test
    fun `sortSongs produces identical order across all sort modes even when playback timestamps mutate`() {
        val base = buildTiedSongs(25)
        val mutatedReversedInput = base.reversed().mapIndexed { idx, song ->
            song.copy(
                lastPlayedAt = if (idx % 3 == 0) 9_999_999L - idx else 0L,
                playCount = idx
            )
        }

        SortOrder.entries.forEach { order ->
            val expectedIds = sortSongs(base, order).map { it.id }
            val actualIds = sortSongs(mutatedReversedInput, order).map { it.id }
            assertEquals("Sort order $order drifted after input mutation", expectedIds, actualIds)
        }
    }

    @Test
    fun `smart playlist evaluation and folder groups preserve deterministic tiebreak ordering`() {
        val base = buildTiedSongs(12)
        val shuffledWithPlays = base.reversed().mapIndexed { idx, song ->
            song.copy(lastPlayedAt = 5_000_000L + idx)
        }

        val definition = SmartPlaylistDefinition(
            id = 99L,
            name = "Recent Ties",
            matchAll = true,
            rules = emptyList(),
            sortField = SmartPlaylistSortField.DATE_ADDED,
            sortDescending = true
        )

        val expectedIds = SmartPlaylistEvaluator.evaluate(definition, base).map { it.id }
        val actualIds = SmartPlaylistEvaluator.evaluate(definition, shuffledWithPlays).map { it.id }
        assertEquals(expectedIds, actualIds)

        val expectedFolderSongIds = buildFolderGroups(base).first().songs.map { it.id }
        val actualFolderSongIds = buildFolderGroups(shuffledWithPlays).first().songs.map { it.id }
        assertEquals(expectedFolderSongIds, actualFolderSongIds)
    }

    @Test
    fun `scrolling long songs list stays anchored when active playback and lastPlayedAt update`() {
        val initialSongs = sortSongs(buildTiedSongs(60), SortOrder.DATE_MODIFIED)
        val listState = LazyListState()
        var uiState by mutableStateOf(
            MusicLibraryUiState(
                songs = initialSongs,
                allSongs = initialSongs,
                allSongsCount = initialSongs.size,
                hasAudioPermission = true,
                sortOrder = SortOrder.DATE_MODIFIED
            )
        )
        var playbackState by mutableStateOf(PlaybackUiState())

        composeRule.setContent {
            SonoraTheme {
                SongsListContent(
                    uiState = uiState,
                    playbackState = playbackState,
                    bottomContentPadding = 0.dp,
                    onSelectSortOrder = {},
                    onSyncClick = {},
                    onRequestPermissionClick = {},
                    onImportFilesClick = {},
                    onImportFolderClick = {},
                    onSongClick = { _, _ -> },
                    onShuffleAll = {},
                    onPlayAll = {},
                    onPlayNext = {},
                    onAddToQueue = {},
                    onToggleFavorite = {},
                    onAddToPlaylist = {},
                    onEditTrackInfo = {},
                    listState = listState
                )
            }
        }

        composeRule.waitForIdle()
        runBlocking {
            composeRule.awaitIdle()
        }

        composeRule.runOnIdle {
            runBlocking {
                listState.scrollToItem(30)
            }
        }
        composeRule.waitForIdle()

        val indexBeforePlaybackUpdate = listState.firstVisibleItemIndex
        assertEquals(30, indexBeforePlaybackUpdate)
        composeRule.onNodeWithText("Track 30").assertIsDisplayed()

        // Simulate background playback advancing to Track 02 and updating lastPlayedAt/playCount in Room.
        val updatedSongs = sortSongs(
            initialSongs.map { song ->
                if (song.id == 2L) song.copy(playCount = song.playCount + 1, lastPlayedAt = 9_999_999_999L)
                else song
            },
            SortOrder.DATE_MODIFIED
        )
        val playingSong = updatedSongs.first { it.id == 2L }

        uiState = uiState.copy(songs = updatedSongs, allSongs = updatedSongs)
        playbackState = PlaybackUiState(currentSong = playingSong, isPlaying = true)
        composeRule.waitForIdle()

        assertEquals(indexBeforePlaybackUpdate, listState.firstVisibleItemIndex)
        composeRule.onNodeWithText("Track 30").assertIsDisplayed()
        composeRule.onNodeWithText("Track 31").assertIsDisplayed()
    }
}
