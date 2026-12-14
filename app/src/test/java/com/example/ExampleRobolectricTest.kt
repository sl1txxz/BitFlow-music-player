package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SongEntity
import com.example.data.model.SortOrder
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SmartCollectionType
import com.example.ui.screens.SongsScreen
import com.example.ui.theme.SonoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSong(
        id: Long = 1L,
        title: String = "Midnight Echoes",
        favorite: Boolean = false,
        playCount: Int = 0
    ) = SongEntity(
        id = id,
        uri = "content://media/external/audio/media/$id",
        title = title,
        artist = "Nova",
        album = "Afterglow",
        albumId = 10L,
        albumArtist = "Nova",
        composer = "Alex",
        year = 2024,
        trackNumber = 1,
        durationMs = 210_000L,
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
    fun `songs tab three-dots menu opens sort order options and selects option`() {
        var selectedSort = SortOrder.DATE_MODIFIED
        val sample = sampleSong()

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
}
