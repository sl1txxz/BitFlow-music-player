import { openDB, type DBSchema, type IDBPDatabase } from 'idb';
import {
  AppThemeMode,
  DEFAULT_USER_PREFERENCES,
  LyricsSource,
  NowPlayingButtonOrder,
  NowPlayingControlsAlignment,
  NowPlayingControlsPlacement,
  NowPlayingLook,
  NowPlayingLyricsPlacement,
  parseSortOrder,
  PlaylistSummary,
  RepeatMode,
  SongEntity,
  UserPreferences,
} from '../types/music';

export interface StoredAudioRecord {
  songId: number;
  blob: Blob;
  artDataUrl: string | null;
}

export interface StoredPlaylist {
  id: number;
  name: string;
  createdAtMs: number;
}

export interface StoredPlaylistSong {
  key: string;
  playlistId: number;
  songId: number;
  addedAtMs: number;
}

export interface StoredLyricsRecord {
  trackKey: string;
  title: string;
  artist: string;
  plainLyrics: string;
  syncedLrc: string | null;
  sourceName: string;
  updatedAtMs: number;
}

interface EchoXDbSchema extends DBSchema {
  songs: {
    key: number;
    value: SongEntity;
  };
  audioFiles: {
    key: number;
    value: StoredAudioRecord;
  };
  playlists: {
    key: number;
    value: StoredPlaylist;
  };
  playlistSongs: {
    key: string;
    value: StoredPlaylistSong;
    indexes: { 'by-playlist': number };
  };
  lyrics: {
    key: string;
    value: StoredLyricsRecord;
  };
}

let dbPromise: Promise<IDBPDatabase<EchoXDbSchema>> | null = null;

function getDb(): Promise<IDBPDatabase<EchoXDbSchema>> {
  if (!dbPromise) {
    dbPromise = openDB<EchoXDbSchema>('echox_music_db', 1, {
      upgrade(db) {
        if (!db.objectStoreNames.contains('songs')) {
          db.createObjectStore('songs', { keyPath: 'id' });
        }
        if (!db.objectStoreNames.contains('audioFiles')) {
          db.createObjectStore('audioFiles', { keyPath: 'songId' });
        }
        if (!db.objectStoreNames.contains('playlists')) {
          db.createObjectStore('playlists', { keyPath: 'id', autoIncrement: true });
        }
        if (!db.objectStoreNames.contains('playlistSongs')) {
          const ps = db.createObjectStore('playlistSongs', { keyPath: 'key' });
          ps.createIndex('by-playlist', 'playlistId');
        }
        if (!db.objectStoreNames.contains('lyrics')) {
          db.createObjectStore('lyrics', { keyPath: 'trackKey' });
        }
      },
    });
  }
  return dbPromise;
}

export async function getAllSongsFromDb(): Promise<SongEntity[]> {
  const db = await getDb();
  const songs = await db.getAll('songs');
  // Rehydrate transient object URLs for art if artUri was stored as dataUrl or needs restoration
  const audioRecords = await db.getAll('audioFiles');
  const artMap = new Map<number, string>();
  audioRecords.forEach((r) => {
    if (r.artDataUrl) artMap.set(r.songId, r.artDataUrl);
  });
  return songs.map((s) => ({
    ...s,
    artUri: artMap.get(s.id) ?? s.artUri,
  }));
}

export async function upsertSongsAndAudio(
  songs: SongEntity[],
  audioRecords: StoredAudioRecord[],
  removedIds: number[] = []
): Promise<void> {
  const db = await getDb();
  const tx = db.transaction(['songs', 'audioFiles'], 'readwrite');
  const songStore = tx.objectStore('songs');
  const audioStore = tx.objectStore('audioFiles');

  for (const id of removedIds) {
    await songStore.delete(id);
    await audioStore.delete(id);
  }
  for (const song of songs) {
    await songStore.put(song);
  }
  for (const rec of audioRecords) {
    await audioStore.put(rec);
  }
  await tx.done;
}

export async function getAudioBlobBySongId(songId: number): Promise<Blob | null> {
  const db = await getDb();
  const rec = await db.get('audioFiles', songId);
  return rec?.blob ?? null;
}

export async function updateSongMetadataInDb(
  songId: number,
  title: string,
  artist: string,
  album: string
): Promise<SongEntity | null> {
  const db = await getDb();
  const existing = await db.get('songs', songId);
  if (!existing) return null;
  const updated: SongEntity = {
    ...existing,
    title: title.trim(),
    artist: artist.trim() || 'Unknown Artist',
    album: album.trim() || 'Unknown Album',
  };
  await db.put('songs', updated);
  return updated;
}

export async function setSongFavoriteInDb(songId: number, isFavorite: boolean): Promise<boolean> {
  const db = await getDb();
  const existing = await db.get('songs', songId);
  if (!existing) return isFavorite;
  await db.put('songs', { ...existing, isFavorite });
  return isFavorite;
}

export async function incrementSongPlayCountInDb(songId: number): Promise<SongEntity | null> {
  const db = await getDb();
  const existing = await db.get('songs', songId);
  if (!existing) return null;
  const updated: SongEntity = {
    ...existing,
    playCount: (existing.playCount || 0) + 1,
    lastPlayedMs: Date.now(),
  };
  await db.put('songs', updated);
  return updated;
}

// Playlists
export async function getPlaylistsWithDetails(): Promise<{
  summaries: PlaylistSummary[];
  songsByPlaylist: Record<number, number[]>;
}> {
  const db = await getDb();
  const playlists = await db.getAll('playlists');
  const allEntries = await db.getAll('playlistSongs');
  const songs = await getAllSongsFromDb();
  const songMap = new Map<number, SongEntity>(songs.map((s) => [s.id, s]));

  const songsByPlaylist: Record<number, number[]> = {};
  const summaries: PlaylistSummary[] = playlists
    .sort((a, b) => b.createdAtMs - a.createdAtMs)
    .map((pl) => {
      const entries = allEntries
        .filter((e) => e.playlistId === pl.id && songMap.has(e.songId))
        .sort((a, b) => a.addedAtMs - b.addedAtMs);
      const songIds = entries.map((e) => e.songId);
      songsByPlaylist[pl.id] = songIds;
      const firstArt = songIds.map((id) => songMap.get(id)?.artUri).find(Boolean) ?? null;
      return {
        id: pl.id,
        name: pl.name,
        createdAtMs: pl.createdAtMs,
        songCount: songIds.length,
        artUri: firstArt,
      };
    });

  return { summaries, songsByPlaylist };
}

export async function createPlaylistInDb(name: string): Promise<number> {
  const db = await getDb();
  const trimmed = name.trim();
  const id = await db.add('playlists', {
    id: Date.now(),
    name: trimmed,
    createdAtMs: Date.now(),
  });
  return Number(id);
}

export async function renamePlaylistInDb(playlistId: number, newName: string): Promise<void> {
  const db = await getDb();
  const pl = await db.get('playlists', playlistId);
  if (!pl) return;
  await db.put('playlists', { ...pl, name: newName.trim() });
}

export async function deletePlaylistInDb(playlistId: number): Promise<void> {
  const db = await getDb();
  const tx = db.transaction(['playlists', 'playlistSongs'], 'readwrite');
  await tx.objectStore('playlists').delete(playlistId);
  const idx = tx.objectStore('playlistSongs').index('by-playlist');
  let cursor = await idx.openCursor(playlistId);
  while (cursor) {
    await cursor.delete();
    cursor = await cursor.continue();
  }
  await tx.done;
}

export async function addSongToPlaylistInDb(playlistId: number, songId: number): Promise<void> {
  const db = await getDb();
  const key = `${playlistId}_${songId}`;
  await db.put('playlistSongs', {
    key,
    playlistId,
    songId,
    addedAtMs: Date.now(),
  });
}

export async function removeSongFromPlaylistInDb(playlistId: number, songId: number): Promise<void> {
  const db = await getDb();
  await db.delete('playlistSongs', `${playlistId}_${songId}`);
}

// Lyrics Store
export async function getLyricsFromDb(trackKey: string): Promise<StoredLyricsRecord | null> {
  const db = await getDb();
  const rec = await db.get('lyrics', trackKey);
  return rec ?? null;
}

export async function upsertLyricsInDb(record: StoredLyricsRecord): Promise<void> {
  const db = await getDb();
  await db.put('lyrics', record);
}

export async function deleteLyricsFromDb(trackKey: string): Promise<void> {
  const db = await getDb();
  await db.delete('lyrics', trackKey);
}

export async function clearAllLyricsInDb(): Promise<void> {
  const db = await getDb();
  await db.clear('lyrics');
}

export async function countLyricsInDb(): Promise<number> {
  const db = await getDb();
  return db.count('lyrics');
}

// Preferences (localStorage) + JSON Backup Codec
const PREFS_STORAGE_KEY = 'echox_user_prefs_v1';

export function loadUserPreferences(): UserPreferences {
  try {
    const raw = localStorage.getItem(PREFS_STORAGE_KEY);
    if (!raw) return { ...DEFAULT_USER_PREFERENCES };
    const parsed = JSON.parse(raw) as Partial<UserPreferences>;
    return sanitizePreferences(parsed);
  } catch {
    return { ...DEFAULT_USER_PREFERENCES };
  }
}

export function saveUserPreferences(prefs: UserPreferences): void {
  try {
    localStorage.setItem(PREFS_STORAGE_KEY, JSON.stringify(prefs));
  } catch {
    // ignore quota errors
  }
}

function sanitizeEnum<T extends string>(val: unknown, enumObj: Record<string, T>, fallback: T): T {
  if (typeof val === 'string' && (Object.values(enumObj) as string[]).includes(val)) {
    return val as T;
  }
  return fallback;
}

function clamp(val: unknown, min: number, max: number, fallback: number): number {
  const n = typeof val === 'number' && Number.isFinite(val) ? val : fallback;
  return Math.max(min, Math.min(max, n));
}

export function sanitizePreferences(raw: Partial<UserPreferences>): UserPreferences {
  const d = DEFAULT_USER_PREFERENCES;
  return {
    sortOrder: parseSortOrder(typeof raw.sortOrder === 'string' ? raw.sortOrder : undefined),
    shuffleEnabled: typeof raw.shuffleEnabled === 'boolean' ? raw.shuffleEnabled : d.shuffleEnabled,
    repeatMode: sanitizeEnum(raw.repeatMode, RepeatMode, d.repeatMode),
    themeMode: sanitizeEnum(raw.themeMode, AppThemeMode, d.themeMode),
    dynamicColor: typeof raw.dynamicColor === 'boolean' ? raw.dynamicColor : d.dynamicColor,
    albumArtTheme: typeof raw.albumArtTheme === 'boolean' ? raw.albumArtTheme : d.albumArtTheme,
    nowPlayingLook: sanitizeEnum(raw.nowPlayingLook, NowPlayingLook, d.nowPlayingLook),
    lastSyncMs: typeof raw.lastSyncMs === 'number' ? raw.lastSyncMs : d.lastSyncMs,
    playbackSpeed: clamp(raw.playbackSpeed, 0.5, 2.0, d.playbackSpeed),
    playbackPitch: clamp(raw.playbackPitch, 0.5, 2.0, d.playbackPitch),
    preferredLyricsSource: sanitizeEnum(raw.preferredLyricsSource, LyricsSource, d.preferredLyricsSource),
    autoFetchLyrics: typeof raw.autoFetchLyrics === 'boolean' ? raw.autoFetchLyrics : d.autoFetchLyrics,
    albumArtScale: clamp(raw.albumArtScale, 0.55, 1.15, d.albumArtScale),
    controlsPlacement: sanitizeEnum(
      raw.controlsPlacement,
      NowPlayingControlsPlacement,
      d.controlsPlacement
    ),
    controlsAlignment: sanitizeEnum(
      raw.controlsAlignment,
      NowPlayingControlsAlignment,
      d.controlsAlignment
    ),
    buttonOrder: sanitizeEnum(raw.buttonOrder, NowPlayingButtonOrder, d.buttonOrder),
    controlsAlpha: clamp(raw.controlsAlpha, 0.15, 1.0, d.controlsAlpha),
    lyricsPlacement: sanitizeEnum(
      raw.lyricsPlacement,
      NowPlayingLyricsPlacement,
      d.lyricsPlacement
    ),
    lyricsAlignment: sanitizeEnum(
      raw.lyricsAlignment,
      NowPlayingControlsAlignment,
      d.lyricsAlignment
    ),
  };
}

export const SettingsBackupCodec = {
  exportToJson(prefs: UserPreferences, exportedAtMs = Date.now()): string {
    return JSON.stringify(
      {
        app: 'EchoX',
        schemaVersion: 1,
        exportedAtMs,
        settings: {
          sortOrder: prefs.sortOrder,
          shuffleEnabled: prefs.shuffleEnabled,
          repeatMode: prefs.repeatMode,
          themeMode: prefs.themeMode,
          dynamicColor: prefs.dynamicColor,
          albumArtTheme: prefs.albumArtTheme,
          nowPlayingLook: prefs.nowPlayingLook,
          playbackSpeed: prefs.playbackSpeed,
          playbackPitch: prefs.playbackPitch,
          preferredLyricsSource: prefs.preferredLyricsSource,
          autoFetchLyrics: prefs.autoFetchLyrics,
          albumArtScale: prefs.albumArtScale,
          controlsPlacement: prefs.controlsPlacement,
          controlsAlignment: prefs.controlsAlignment,
          buttonOrder: prefs.buttonOrder,
          controlsAlpha: prefs.controlsAlpha,
          lyricsPlacement: prefs.lyricsPlacement,
          lyricsAlignment: prefs.lyricsAlignment,
        },
      },
      null,
      2
    );
  },

  importFromJson(rawJson: string): { ok: true; prefs: UserPreferences } | { ok: false; error: string } {
    try {
      const trimmed = rawJson.trim();
      if (!trimmed) return { ok: false, error: 'Backup file is empty.' };
      const root = JSON.parse(trimmed);
      const settings = root?.settings ?? root;
      if (
        !settings ||
        typeof settings !== 'object' ||
        (!('themeMode' in settings) &&
          !('nowPlayingLook' in settings) &&
          !('albumArtScale' in settings) &&
          !('controlsAlpha' in settings) &&
          !('sortOrder' in settings))
      ) {
        return { ok: false, error: 'File does not contain valid EchoX settings.' };
      }
      return { ok: true, prefs: sanitizePreferences(settings as Partial<UserPreferences>) };
    } catch (e) {
      return { ok: false, error: e instanceof Error ? e.message : 'Parse error' };
    }
  },
};
