package com.example.data.sync

import com.example.data.local.SongEntity

data class SyncDiffPlan(
    val toUpsert: List<SongEntity>,
    val toDeleteIds: List<Long>,
    val addedCount: Int,
    val updatedCount: Int,
    val removedCount: Int
)

/**
 * Computes incremental database changes between existing persisted songs and freshly scanned songs.
 * Preserves local user state (favorites, play count, last played timestamp) when metadata updates.
 */
fun computeSyncDiff(
    existingSongs: List<SongEntity>,
    scannedSongs: List<SongEntity>
): SyncDiffPlan {
    val existingById = existingSongs.associateBy { it.id }
    val scannedIds = HashSet<Long>(scannedSongs.size)

    val toUpsert = mutableListOf<SongEntity>()
    var addedCount = 0
    var updatedCount = 0

    for (scanned in scannedSongs) {
        scannedIds.add(scanned.id)
        val existing = existingById[scanned.id]
        if (existing == null) {
            toUpsert.add(scanned)
            addedCount++
        } else if (existing.hasMetadataChanged(scanned)) {
            toUpsert.add(
                scanned.copy(
                    isFavorite = existing.isFavorite,
                    playCount = existing.playCount,
                    lastPlayedAt = existing.lastPlayedAt
                )
            )
            updatedCount++
        }
    }

    val toDeleteIds = existingSongs
        .filter { it.id !in scannedIds }
        .map { it.id }

    return SyncDiffPlan(
        toUpsert = toUpsert,
        toDeleteIds = toDeleteIds,
        addedCount = addedCount,
        updatedCount = updatedCount,
        removedCount = toDeleteIds.size
    )
}
