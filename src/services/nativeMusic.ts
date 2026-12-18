import { Capacitor, registerPlugin } from '@capacitor/core';
import type { SongEntity } from '../types/music';
import type { MediaStoreTrackRow } from '../utils/nativeMusic';

interface PermissionResult {
  granted: boolean;
  sdkInt: number;
  permission?: string;
}

interface ScanSongsResult {
  songs: MediaStoreTrackRow[];
  count: number;
}

interface AlbumArtResult {
  dataUrl: string | null;
}

interface DeviceMusicPluginInterface {
  checkPermission(): Promise<PermissionResult>;
  requestPermission(): Promise<PermissionResult>;
  scanSongs(): Promise<ScanSongsResult>;
  getAlbumArt(options: { albumId?: number; songId?: number; size?: number }): Promise<AlbumArtResult>;
}

const DeviceMusic = registerPlugin<DeviceMusicPluginInterface>('DeviceMusic');

export function isNativePlatform(): boolean {
  return Capacitor.isNativePlatform();
}

export function isNativeAndroid(): boolean {
  return Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android';
}

export async function checkDeviceAudioPermission(): Promise<boolean> {
  if (!isNativeAndroid()) return false;
  try {
    const res = await DeviceMusic.checkPermission();
    return Boolean(res.granted);
  } catch {
    return false;
  }
}

export async function requestDeviceAudioPermission(): Promise<boolean> {
  if (!isNativeAndroid()) return false;
  try {
    const res = await DeviceMusic.requestPermission();
    return Boolean(res.granted);
  } catch {
    return false;
  }
}

export async function scanDeviceMediaStore(): Promise<MediaStoreTrackRow[]> {
  if (!isNativeAndroid()) return [];
  const res = await DeviceMusic.scanSongs();
  return Array.isArray(res.songs) ? res.songs : [];
}

export function resolveNativeSongPlaybackUrl(song: SongEntity): string | null {
  if (!isNativeAndroid()) return null;
  if (song.filePath && song.filePath.trim().length > 0) {
    return Capacitor.convertFileSrc(song.filePath);
  }
  if (song.contentUri && song.contentUri.trim().length > 0) {
    return song.contentUri;
  }
  return null;
}

const albumArtCache = new Map<string, string | null>();
const albumArtInFlight = new Map<string, Promise<string | null>>();

export async function loadNativeAlbumArt(
  albumId?: number | null,
  songId?: number | null,
  size = 320
): Promise<string | null> {
  if (!isNativeAndroid()) return null;
  const safeAlbumId = albumId && albumId > 0 ? Math.trunc(albumId) : 0;
  const safeSongId = songId && songId > 0 ? Math.trunc(songId) : 0;
  if (safeAlbumId === 0 && safeSongId === 0) return null;

  const key = `${safeAlbumId}_${safeSongId}`;
  if (albumArtCache.has(key)) {
    return albumArtCache.get(key) ?? null;
  }

  const pending = albumArtInFlight.get(key);
  if (pending) return pending;

  const task = DeviceMusic.getAlbumArt({
    albumId: safeAlbumId,
    songId: safeSongId,
    size,
  })
    .then((res) => {
      const dataUrl = typeof res?.dataUrl === 'string' && res.dataUrl.length > 0 ? res.dataUrl : null;
      albumArtCache.set(key, dataUrl);
      albumArtInFlight.delete(key);
      return dataUrl;
    })
    .catch(() => {
      albumArtCache.set(key, null);
      albumArtInFlight.delete(key);
      return null;
    });

  albumArtInFlight.set(key, task);
  return task;
}

export function clearNativeAlbumArtCache(): void {
  albumArtCache.clear();
  albumArtInFlight.clear();
}
