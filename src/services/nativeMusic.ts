import { useEffect, useState } from 'react';
import { Capacitor, registerPlugin } from '@capacitor/core';
import type { SongEntity } from '../types/music';
import { parseAlbumIdFromContentUri, type MediaStoreTrackRow } from '../utils/nativeMusic';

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
  getAlbumArt(options: {
    albumId?: number;
    songId?: number;
    filePath?: string | null;
    size?: number;
  }): Promise<AlbumArtResult>;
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

interface ArtHint {
  songId: number;
  filePath: string | null;
}

const albumArtHints = new Map<number, ArtHint>();
const albumArtCache = new Map<string, string | null>();
const albumArtInFlight = new Map<string, Promise<string | null>>();

export function registerNativeArtHints(songs: SongEntity[]): void {
  for (const song of songs) {
    if (song.albumId > 0 && song.mediaStoreId && song.mediaStoreId > 0) {
      if (!albumArtHints.has(song.albumId)) {
        albumArtHints.set(song.albumId, {
          songId: song.mediaStoreId,
          filePath: song.filePath ?? null,
        });
      }
    }
  }
}

export async function loadNativeAlbumArt(
  albumId?: number | null,
  songId?: number | null,
  size = 480,
  filePath?: string | null
): Promise<string | null> {
  if (!isNativeAndroid()) return null;
  const safeAlbumId = albumId && albumId > 0 ? Math.trunc(albumId) : 0;
  const hint = safeAlbumId > 0 ? albumArtHints.get(safeAlbumId) : undefined;
  const safeSongId =
    songId && songId > 0
      ? Math.trunc(songId)
      : hint?.songId ?? 0;
  const safeFilePath = filePath ?? hint?.filePath ?? null;

  if (safeAlbumId === 0 && safeSongId === 0 && !safeFilePath) return null;

  const bucketSize = size >= 560 ? 720 : size >= 360 ? 480 : 280;
  const key = `${safeAlbumId}_${safeSongId}_${bucketSize}`;
  if (albumArtCache.has(key)) {
    return albumArtCache.get(key) ?? null;
  }

  const pending = albumArtInFlight.get(key);
  if (pending) return pending;

  const task = DeviceMusic.getAlbumArt({
    albumId: safeAlbumId,
    songId: safeSongId,
    filePath: safeFilePath,
    size: bucketSize,
  })
    .then((res) => {
      const dataUrl =
        typeof res?.dataUrl === 'string' && res.dataUrl.length > 0 ? res.dataUrl : null;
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

export async function resolveDisplayArtUri(
  artUri: string | null | undefined,
  options?: {
    albumId?: number | null;
    songId?: number | null;
    filePath?: string | null;
    size?: number;
  }
): Promise<string | null> {
  if (!isNativeAndroid()) {
    return artUri ?? null;
  }
  if (artUri && !artUri.startsWith('content://')) {
    return artUri;
  }
  const albumId = options?.albumId ?? parseAlbumIdFromContentUri(artUri);
  const songId = options?.songId ?? null;
  const filePath = options?.filePath ?? null;
  if (!albumId && !songId && !filePath) {
    return null;
  }
  return loadNativeAlbumArt(albumId, songId, options?.size ?? 480, filePath);
}

export function useResolvedArtUri(
  artUri: string | null | undefined,
  size = 480,
  hint?: {
    albumId?: number | null;
    songId?: number | null;
    filePath?: string | null;
  }
): string | null {
  const needsNativeResolve =
    isNativeAndroid() &&
    ((Boolean(artUri) && artUri!.startsWith('content://')) ||
      (!artUri && Boolean(hint?.songId || hint?.albumId)));

  const [resolved, setResolved] = useState<string | null>(() =>
    needsNativeResolve ? null : (artUri ?? null)
  );

  useEffect(() => {
    if (!needsNativeResolve) {
      setResolved(artUri ?? null);
      return;
    }

    let cancelled = false;
    setResolved(null);
    void resolveDisplayArtUri(artUri, {
      albumId: hint?.albumId,
      songId: hint?.songId,
      filePath: hint?.filePath,
      size,
    }).then((uri) => {
      if (!cancelled) {
        setResolved(uri);
      }
    });

    return () => {
      cancelled = true;
    };
  }, [artUri, hint?.albumId, hint?.filePath, hint?.songId, needsNativeResolve, size]);

  return needsNativeResolve ? resolved : (artUri ?? null);
}

export function clearNativeAlbumArtCache(): void {
  albumArtCache.clear();
  albumArtInFlight.clear();
}
