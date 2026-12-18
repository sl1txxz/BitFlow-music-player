import type { SongEntity } from '../types/music';

export interface MediaStoreTrackRow {
  mediaStoreId: number;
  title: string;
  artist: string;
  album: string;
  albumId: number;
  composer?: string;
  durationMs: number;
  year?: number | null;
  trackNumber?: number | null;
  dateAddedMs: number;
  dateModifiedMs?: number;
  mimeType?: string;
  sizeBytes: number;
  fileName?: string;
  filePath?: string | null;
  folderPath?: string;
  contentUri?: string | null;
  artUri?: string | null;
}

export interface MediaStoreMergeResult {
  songsToUpsert: SongEntity[];
  removedIds: number[];
  addedCount: number;
  updatedCount: number;
  removedCount: number;
}

const UNKNOWN_VALUES = new Set(['', '<unknown>', 'unknown']);

function stripExtension(fileName: string): string {
  return fileName.replace(/\.[^./\\]+$/, '').trim();
}

function cleanMediaStoreText(value: string | undefined | null, fallback: string): string {
  const trimmed = (value ?? '').trim();
  if (!trimmed || UNKNOWN_VALUES.has(trimmed.toLowerCase())) {
    return fallback;
  }
  return trimmed;
}

function folderBaseName(folderPath: string | undefined): string {
  if (!folderPath) return 'Device Music';
  const normalized = folderPath.replace(/\\/g, '/').replace(/\/+$/, '');
  const parts = normalized.split('/');
  return parts[parts.length - 1] || 'Device Music';
}

export function buildMediaStoreSongId(mediaStoreId: number): number {
  // Stable positive integer namespace separated from web hash IDs
  const safeId = Math.abs(Math.trunc(mediaStoreId));
  return 1_000_000_000 + safeId;
}

export function parseAlbumIdFromContentUri(artUri: string | null | undefined): number | null {
  if (!artUri || !artUri.startsWith('content://media/external/audio/albumart/')) return null;
  const raw = artUri.slice('content://media/external/audio/albumart/'.length).split(/[/?#]/)[0];
  const parsed = Number(raw);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : null;
}

export function mapMediaStoreRowToSong(
  row: MediaStoreTrackRow,
  existing?: SongEntity
): SongEntity {
  const id = buildMediaStoreSongId(row.mediaStoreId);
  const fileFallback = stripExtension(row.fileName ?? '') || `Track ${row.mediaStoreId}`;
  const rawTitle = cleanMediaStoreText(row.title, fileFallback);
  const rawArtist = cleanMediaStoreText(row.artist, 'Unknown Artist');
  const rawAlbum = cleanMediaStoreText(row.album, 'Unknown Album');
  const dateAddedSec = Math.max(0, Math.floor((row.dateAddedMs || Date.now()) / 1000));
  const dateModifiedSec = Math.max(
    dateAddedSec,
    Math.floor((row.dateModifiedMs || row.dateAddedMs || Date.now()) / 1000)
  );

  // Preserve user-edited tags when the underlying MediaStore file hasn't been modified
  const keepEditedTags =
    existing &&
    existing.source === 'mediastore' &&
    existing.dateModifiedSec === dateModifiedSec &&
    existing.sizeBytes === row.sizeBytes;

  return {
    id,
    title: keepEditedTags ? existing.title : rawTitle,
    artist: keepEditedTags ? existing.artist : rawArtist,
    album: keepEditedTags ? existing.album : rawAlbum,
    albumArtist: existing?.albumArtist || rawArtist,
    composer: (row.composer ?? '').trim(),
    albumId: row.albumId > 0 ? row.albumId : 0,
    durationMs: Math.max(0, Math.round(row.durationMs || 0)),
    year: row.year && row.year > 0 ? Math.round(row.year) : 0,
    trackNumber: row.trackNumber && row.trackNumber > 0 ? Math.round(row.trackNumber) : 0,
    dateAddedSec,
    dateModifiedSec,
    folderName: folderBaseName(row.folderPath),
    mimeType: row.mimeType || 'audio/mpeg',
    sizeBytes: Math.max(0, Math.round(row.sizeBytes || 0)),
    artUri:
      existing?.artUri?.startsWith('data:image/')
        ? existing.artUri
        : (row.artUri ?? null),
    isFavorite: existing?.isFavorite ?? false,
    playCount: existing?.playCount ?? 0,
    lastPlayedMs: existing?.lastPlayedMs ?? 0,
    filePath: row.filePath ?? null,
    contentUri: row.contentUri ?? null,
    source: 'mediastore',
    mediaStoreId: row.mediaStoreId,
  };
}

export function mergeMediaStoreSongs(
  existingSongs: SongEntity[],
  rows: MediaStoreTrackRow[]
): MediaStoreMergeResult {
  const existingMap = new Map<number, SongEntity>(existingSongs.map((s) => [s.id, s]));
  const seenIds = new Set<number>();
  const songsToUpsert: SongEntity[] = [];

  let addedCount = 0;
  let updatedCount = 0;

  for (const row of rows) {
    if (!Number.isFinite(row.mediaStoreId) || row.mediaStoreId <= 0) continue;
    const id = buildMediaStoreSongId(row.mediaStoreId);
    if (seenIds.has(id)) continue;
    seenIds.add(id);

    const existing = existingMap.get(id);
    const mapped = mapMediaStoreRowToSong(row, existing);
    songsToUpsert.push(mapped);

    if (!existing) {
      addedCount += 1;
    } else if (
      existing.title !== mapped.title ||
      existing.artist !== mapped.artist ||
      existing.album !== mapped.album ||
      existing.durationMs !== mapped.durationMs ||
      existing.filePath !== mapped.filePath ||
      existing.contentUri !== mapped.contentUri ||
      existing.sizeBytes !== mapped.sizeBytes
    ) {
      updatedCount += 1;
    }
  }

  // Only prune stale MediaStore tracks; preserve manually imported web tracks
  const removedIds: number[] = [];
  for (const existing of existingSongs) {
    if (existing.source === 'mediastore' && !seenIds.has(existing.id)) {
      removedIds.push(existing.id);
    }
  }

  return {
    songsToUpsert,
    removedIds,
    addedCount,
    updatedCount,
    removedCount: removedIds.length,
  };
}
