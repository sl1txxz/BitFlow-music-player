package com.example.data.local

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        LyricsEntity::class,
        SmartPlaylistEntity::class,
        WaveformEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class SonoraDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao

    companion object {
        @Volatile
        private var INSTANCE: SonoraDatabase? = null

        fun getInstance(context: Context): SonoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SonoraDatabase::class.java,
                    "echox_music.db"
                )
                    .addMigrations(*buildInPlaceUpgradeMigrations())
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        @VisibleForTesting
        internal fun buildInPlaceUpgradeMigrations(): Array<Migration> {
            return (1 until 8).map { startVersion ->
                object : Migration(startVersion, 8) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        migrateInPlaceToV8(db)
                    }
                }
            }.toTypedArray()
        }

        private fun migrateInPlaceToV8(db: SupportSQLiteDatabase) {
            // 1. Preserve songs table and add any columns introduced across builds (through v7)
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `songs` (" +
                    "`id` INTEGER NOT NULL, `uri` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                    "`artist` TEXT NOT NULL, `album` TEXT NOT NULL, `albumId` INTEGER NOT NULL DEFAULT 0, " +
                    "`albumArtist` TEXT NOT NULL DEFAULT '', `composer` TEXT NOT NULL DEFAULT '', " +
                    "`year` INTEGER NOT NULL DEFAULT 0, `trackNumber` INTEGER NOT NULL DEFAULT 0, " +
                    "`durationMs` INTEGER NOT NULL DEFAULT 0, `dateAddedSec` INTEGER NOT NULL DEFAULT 0, " +
                    "`dateModifiedSec` INTEGER NOT NULL DEFAULT 0, `sizeBytes` INTEGER NOT NULL DEFAULT 0, " +
                    "`mimeType` TEXT NOT NULL DEFAULT 'audio/*', `displayName` TEXT NOT NULL DEFAULT '', " +
                    "`folderName` TEXT NOT NULL DEFAULT 'Device Music', `sourceType` TEXT NOT NULL DEFAULT 'MEDIA_STORE', " +
                    "`artUri` TEXT, `genre` TEXT NOT NULL DEFAULT '', `customArtUri` TEXT, " +
                    "`metadataEdited` INTEGER NOT NULL DEFAULT 0, `isFavorite` INTEGER NOT NULL DEFAULT 0, " +
                    "`playCount` INTEGER NOT NULL DEFAULT 0, `lastPlayedAt` INTEGER NOT NULL DEFAULT 0, " +
                    "PRIMARY KEY(`id`))"
            )
            ensureColumns(
                db = db,
                table = "songs",
                columns = listOf(
                    "album" to "TEXT NOT NULL DEFAULT ''",
                    "albumId" to "INTEGER NOT NULL DEFAULT 0",
                    "albumArtist" to "TEXT NOT NULL DEFAULT ''",
                    "composer" to "TEXT NOT NULL DEFAULT ''",
                    "year" to "INTEGER NOT NULL DEFAULT 0",
                    "trackNumber" to "INTEGER NOT NULL DEFAULT 0",
                    "durationMs" to "INTEGER NOT NULL DEFAULT 0",
                    "dateAddedSec" to "INTEGER NOT NULL DEFAULT 0",
                    "dateModifiedSec" to "INTEGER NOT NULL DEFAULT 0",
                    "sizeBytes" to "INTEGER NOT NULL DEFAULT 0",
                    "mimeType" to "TEXT NOT NULL DEFAULT 'audio/*'",
                    "displayName" to "TEXT NOT NULL DEFAULT ''",
                    "folderName" to "TEXT NOT NULL DEFAULT 'Device Music'",
                    "sourceType" to "TEXT NOT NULL DEFAULT 'MEDIA_STORE'",
                    "artUri" to "TEXT",
                    "genre" to "TEXT NOT NULL DEFAULT ''",
                    "customArtUri" to "TEXT",
                    "metadataEdited" to "INTEGER NOT NULL DEFAULT 0",
                    "isFavorite" to "INTEGER NOT NULL DEFAULT 0",
                    "playCount" to "INTEGER NOT NULL DEFAULT 0",
                    "lastPlayedAt" to "INTEGER NOT NULL DEFAULT 0"
                )
            )

            // 2. Preserve playlists table
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `playlists` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`createdAtMs` INTEGER NOT NULL DEFAULT 0)"
            )
            ensureColumns(
                db = db,
                table = "playlists",
                columns = listOf("createdAtMs" to "INTEGER NOT NULL DEFAULT 0")
            )

            // 3. Preserve playlist_songs cross-references while matching exact Room v6 foreign keys & index
            if (!tableExists(db, "playlist_songs")) {
                createPlaylistSongsV6Table(db, "playlist_songs")
            } else {
                val existingCols = readColumnNames(db, "playlist_songs")
                val hasAddedAt = "addedAtMs" in existingCols
                val hasExpectedForeignKeys = hasExpectedPlaylistForeignKeys(db)
                if (!hasAddedAt || !hasExpectedForeignKeys) {
                    db.execSQL("DROP TABLE IF EXISTS `playlist_songs_v6_tmp`")
                    createPlaylistSongsV6Table(db, "playlist_songs_v6_tmp")
                    val addedAtExpr = if (hasAddedAt) "COALESCE(ps.`addedAtMs`, 0)" else "0"
                    db.execSQL(
                        "INSERT OR IGNORE INTO `playlist_songs_v6_tmp` (`playlistId`, `songId`, `addedAtMs`) " +
                            "SELECT ps.`playlistId`, ps.`songId`, $addedAtExpr " +
                            "FROM `playlist_songs` ps " +
                            "INNER JOIN `playlists` p ON p.`id` = ps.`playlistId` " +
                            "INNER JOIN `songs` s ON s.`id` = ps.`songId`"
                    )
                    db.execSQL("DROP TABLE `playlist_songs`")
                    db.execSQL("ALTER TABLE `playlist_songs_v6_tmp` RENAME TO `playlist_songs`")
                }
            }
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_playlist_songs_songId` ON `playlist_songs` (`songId`)"
            )

            // 4. Preserve cached lyrics table
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `lyrics` (" +
                    "`trackKey` TEXT NOT NULL, `title` TEXT NOT NULL DEFAULT '', " +
                    "`artist` TEXT NOT NULL DEFAULT '', `plainLyrics` TEXT NOT NULL DEFAULT '', " +
                    "`syncedLrc` TEXT, `sourceName` TEXT NOT NULL DEFAULT '', " +
                    "`updatedAtMs` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`trackKey`))"
            )
            ensureColumns(
                db = db,
                table = "lyrics",
                columns = listOf(
                    "title" to "TEXT NOT NULL DEFAULT ''",
                    "artist" to "TEXT NOT NULL DEFAULT ''",
                    "plainLyrics" to "TEXT NOT NULL DEFAULT ''",
                    "syncedLrc" to "TEXT",
                    "sourceName" to "TEXT NOT NULL DEFAULT ''",
                    "updatedAtMs" to "INTEGER NOT NULL DEFAULT 0"
                )
            )

            // 5. Smart dynamic playlists table (v8)
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `smart_playlists` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`matchAll` INTEGER NOT NULL DEFAULT 1, " +
                    "`rulesJson` TEXT NOT NULL DEFAULT '[]', " +
                    "`sortField` TEXT NOT NULL DEFAULT 'DATE_ADDED', " +
                    "`sortDescending` INTEGER NOT NULL DEFAULT 1, " +
                    "`limitCount` INTEGER NOT NULL DEFAULT 0, " +
                    "`createdAtMs` INTEGER NOT NULL DEFAULT 0)"
            )
            ensureColumns(
                db = db,
                table = "smart_playlists",
                columns = listOf(
                    "matchAll" to "INTEGER NOT NULL DEFAULT 1",
                    "rulesJson" to "TEXT NOT NULL DEFAULT '[]'",
                    "sortField" to "TEXT NOT NULL DEFAULT 'DATE_ADDED'",
                    "sortDescending" to "INTEGER NOT NULL DEFAULT 1",
                    "limitCount" to "INTEGER NOT NULL DEFAULT 0",
                    "createdAtMs" to "INTEGER NOT NULL DEFAULT 0"
                )
            )

            // 6. Cached audio waveforms table (v8)
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `waveforms` (" +
                    "`songId` INTEGER NOT NULL, " +
                    "`dateModifiedSec` INTEGER NOT NULL DEFAULT 0, " +
                    "`sizeBytes` INTEGER NOT NULL DEFAULT 0, " +
                    "`peaksBase64` TEXT NOT NULL, " +
                    "`updatedAtMs` INTEGER NOT NULL DEFAULT 0, " +
                    "PRIMARY KEY(`songId`))"
            )
            ensureColumns(
                db = db,
                table = "waveforms",
                columns = listOf(
                    "dateModifiedSec" to "INTEGER NOT NULL DEFAULT 0",
                    "sizeBytes" to "INTEGER NOT NULL DEFAULT 0",
                    "updatedAtMs" to "INTEGER NOT NULL DEFAULT 0"
                )
            )
        }

        private fun createPlaylistSongsV6Table(db: SupportSQLiteDatabase, tableName: String) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `$tableName` (" +
                    "`playlistId` INTEGER NOT NULL, `songId` INTEGER NOT NULL, `addedAtMs` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`playlistId`, `songId`), " +
                    "FOREIGN KEY(`playlistId`) REFERENCES `playlists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`songId`) REFERENCES `songs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
            )
        }

        private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean {
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(table))
                .use { cursor -> return cursor.moveToFirst() }
        }

        private fun readColumnNames(db: SupportSQLiteDatabase, table: String): Set<String> {
            val cols = mutableSetOf<String>()
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        cols += cursor.getString(nameIndex)
                    }
                }
            }
            return cols
        }

        private fun ensureColumns(
            db: SupportSQLiteDatabase,
            table: String,
            columns: List<Pair<String, String>>
        ) {
            val existing = readColumnNames(db, table)
            for ((columnName, columnDef) in columns) {
                if (columnName !in existing) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `$columnName` $columnDef")
                }
            }
        }

        private fun hasExpectedPlaylistForeignKeys(db: SupportSQLiteDatabase): Boolean {
            val referencedTables = mutableSetOf<String>()
            db.query("PRAGMA foreign_key_list(`playlist_songs`)").use { cursor ->
                val tableIndex = cursor.getColumnIndex("table")
                val onDeleteIndex = cursor.getColumnIndex("on_delete")
                while (cursor.moveToNext()) {
                    if (tableIndex >= 0 && onDeleteIndex >= 0) {
                        val refTable = cursor.getString(tableIndex)
                        val onDelete = cursor.getString(onDeleteIndex)
                        if (onDelete.equals("CASCADE", ignoreCase = true)) {
                            referencedTables += refTable
                        }
                    }
                }
            }
            return "playlists" in referencedTables && "songs" in referencedTables
        }
    }
}
