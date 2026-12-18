import test from 'node:test';
import assert from 'node:assert/strict';
import {
  buildMediaStoreSongId,
  mapMediaStoreRowToSong,
  mergeMediaStoreSongs,
  parseAlbumIdFromContentUri,
  type MediaStoreTrackRow,
} from './nativeMusic.ts';
import type { SongEntity } from '../types/music.ts';

const baseRow: MediaStoreTrackRow = {
  mediaStoreId: 42,
  title: 'Midnight Echo',
  artist: 'Nova',
  album: 'Afterglow',
  albumId: 7,
  durationMs: 215000,
  year: 2025,
  trackNumber: 3,
  dateAddedMs: 1_700_000_000_000,
  dateModifiedMs: 1_700_000_100_000,
  mimeType: 'audio/flac',
  sizeBytes: 24_500_000,
  fileName: '03-midnight-echo.flac',
  filePath: '/storage/emulated/0/Music/Afterglow/03-midnight-echo.flac',
  folderPath: '/storage/emulated/0/Music/Afterglow',
  contentUri: 'content://media/external/audio/media/42',
  artUri: 'content://media/external/audio/albumart/7',
};

test('mapMediaStoreRowToSong normalizes unknown metadata and builds deterministic id', () => {
  const mapped = mapMediaStoreRowToSong({
    ...baseRow,
    title: '<unknown>',
    artist: '<unknown>',
    album: '',
  });
  assert.equal(mapped.id, buildMediaStoreSongId(42));
  assert.equal(mapped.title, '03-midnight-echo');
  assert.equal(mapped.artist, 'Unknown Artist');
  assert.equal(mapped.album, 'Unknown Album');
  assert.equal(mapped.folderName, 'Afterglow');
  assert.equal(mapped.source, 'mediastore');
  assert.equal(mapped.filePath, baseRow.filePath);
  assert.equal(mapped.contentUri, baseRow.contentUri);
});

test('mapMediaStoreRowToSong preserves favorites, play counts, and user-edited tags when unchanged', () => {
  const existing: SongEntity = {
    ...mapMediaStoreRowToSong(baseRow),
    title: 'Midnight Echo (Edited)',
    isFavorite: true,
    playCount: 11,
    lastPlayedMs: 1_700_123_000_000,
    artUri: 'data:image/jpeg;base64,abc',
  };

  const remapped = mapMediaStoreRowToSong(baseRow, existing);
  assert.equal(remapped.title, 'Midnight Echo (Edited)');
  assert.equal(remapped.isFavorite, true);
  assert.equal(remapped.playCount, 11);
  assert.equal(remapped.lastPlayedMs, 1_700_123_000_000);
  assert.equal(remapped.artUri, 'data:image/jpeg;base64,abc');
});

test('mergeMediaStoreSongs detects added, updated, and removed MediaStore songs without deleting imported songs', () => {
  const importedSong: SongEntity = {
    ...mapMediaStoreRowToSong(baseRow),
    id: 999,
    source: 'import',
    mediaStoreId: null,
    title: 'Imported Demo',
  };
  const existingMedia = mapMediaStoreRowToSong(baseRow);
  const removedMedia = mapMediaStoreRowToSong({ ...baseRow, mediaStoreId: 88, title: 'Old Track' });

  const result = mergeMediaStoreSongs(
    [importedSong, existingMedia, removedMedia],
    [
      { ...baseRow, title: 'Midnight Echo (Remaster)', dateModifiedMs: 1_700_000_900_000 },
      { ...baseRow, mediaStoreId: 55, title: 'New Horizon' },
    ]
  );

  assert.equal(result.addedCount, 1);
  assert.equal(result.updatedCount, 1);
  assert.equal(result.removedCount, 1);
  assert.deepEqual(result.removedIds, [buildMediaStoreSongId(88)]);
  assert.equal(result.songsToUpsert.length, 2);
});

test('parseAlbumIdFromContentUri extracts valid numeric album ids', () => {
  assert.equal(parseAlbumIdFromContentUri('content://media/external/audio/albumart/77'), 77);
  assert.equal(parseAlbumIdFromContentUri('content://media/external/audio/albumart/0'), null);
  assert.equal(parseAlbumIdFromContentUri('https://example.com/art.jpg'), null);
});
