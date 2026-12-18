import { parseBlob } from 'music-metadata';
import { SongEntity, SyncResult } from '../types/music';
import { StoredAudioRecord } from './db';

const AUDIO_EXTENSIONS = /\.(mp3|flac|m4a|wav|ogg|opus|aac|wma|alac|webm)$/i;

function hashStringToPositiveId(input: string): number {
  let h1 = 0xdeadbeef;
  let h2 = 0x41c6ce57;
  for (let i = 0; i < input.length; i++) {
    const ch = input.charCodeAt(i);
    h1 = Math.imul(h1 ^ ch, 2654435761);
    h2 = Math.imul(h2 ^ ch, 1597334677);
  }
  h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507);
  h1 ^= Math.imul(h2 ^ (h2 >>> 13), 3266489909);
  h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507);
  h2 ^= Math.imul(h1 ^ (h1 >>> 13), 3266489909);
  return 4294967296 * (2097151 & h2) + (h1 >>> 0) || 1;
}

function uint8ArrayToBase64(bytes: Uint8Array): string {
  let binary = '';
  const chunkSize = 0x8000;
  for (let i = 0; i < bytes.length; i += chunkSize) {
    const chunk = bytes.subarray(i, i + chunkSize);
    binary += String.fromCharCode(...chunk);
  }
  return btoa(binary);
}

function probeDurationMs(blob: Blob): Promise<number> {
  return new Promise((resolve) => {
    const url = URL.createObjectURL(blob);
    const audio = new Audio();
    const cleanup = () => {
      audio.src = '';
      URL.revokeObjectURL(url);
    };
    const timer = setTimeout(() => {
      cleanup();
      resolve(0);
    }, 3000);
    audio.onloadedmetadata = () => {
      clearTimeout(timer);
      const ms = Number.isFinite(audio.duration) ? Math.round(audio.duration * 1000) : 0;
      cleanup();
      resolve(ms);
    };
    audio.onerror = () => {
      clearTimeout(timer);
      cleanup();
      resolve(0);
    };
    audio.src = url;
  });
}

export function isAudioFile(file: File): boolean {
  if (file.type && file.type.startsWith('audio/')) return true;
  return AUDIO_EXTENSIONS.test(file.name);
}

export interface ImportedTrackBundle {
  song: SongEntity;
  audioRecord: StoredAudioRecord;
}

export async function parseAudioFileToTrack(
  file: File,
  existingSong?: SongEntity,
  relativePathHint?: string
): Promise<ImportedTrackBundle> {
  const relPath =
    relativePathHint ||
    (file as File & { webkitRelativePath?: string }).webkitRelativePath ||
    file.name;
  const folderParts = relPath.split('/').filter(Boolean);
  const folderName = folderParts.length > 1 ? folderParts[folderParts.length - 2] : 'Local Import';

  const baseName = file.name.replace(AUDIO_EXTENSIONS, '').trim() || file.name;
  const id = hashStringToPositiveId(`${relPath}::${file.size}`);
  const nowSec = Math.floor(Date.now() / 1000);
  const modSec = Math.floor((file.lastModified || Date.now()) / 1000);

  let title = baseName;
  let artist = 'Unknown Artist';
  let album = folderName === 'Local Import' ? 'Single' : folderName;
  let albumArtist = '';
  let composer = '';
  let year = 0;
  let trackNumber = 0;
  let durationMs = 0;
  let artDataUrl: string | null = null;

  try {
    const metadata = await parseBlob(file);
    const common = metadata.common;
    if (common.title?.trim()) title = common.title.trim();
    if (common.artist?.trim()) artist = common.artist.trim();
    if (common.album?.trim()) album = common.album.trim();
    if (common.albumartist?.trim()) albumArtist = common.albumartist.trim();
    if (common.composer && common.composer.length > 0) {
      composer = common.composer.join(', ').trim();
    }
    if (common.year && common.year > 0) year = common.year;
    if (common.track?.no && common.track.no > 0) trackNumber = common.track.no;
    if (metadata.format.duration && Number.isFinite(metadata.format.duration)) {
      durationMs = Math.round(metadata.format.duration * 1000);
    }
    const picture = common.picture?.[0];
    if (picture && picture.data?.length) {
      const mime = picture.format || 'image/jpeg';
      artDataUrl = `data:${mime};base64,${uint8ArrayToBase64(picture.data)}`;
    }
  } catch {
    // Fallback gracefully to filename inference
  }

  // Fallback parse "Artist - Title" from filename if metadata lacked artist
  if (artist === 'Unknown Artist' && baseName.includes(' - ')) {
    const idx = baseName.indexOf(' - ');
    const candArtist = baseName.slice(0, idx).trim();
    const candTitle = baseName.slice(idx + 3).trim();
    if (candArtist && candTitle) {
      artist = candArtist;
      title = candTitle;
    }
  }

  if (durationMs <= 0) {
    durationMs = await probeDurationMs(file);
  }

  const albumId = hashStringToPositiveId(`${album.toLowerCase()}::${(albumArtist || artist).toLowerCase()}`);

  const song: SongEntity = {
    id,
    title: existingSong ? existingSong.title : title,
    artist: existingSong ? existingSong.artist : artist,
    album: existingSong ? existingSong.album : album,
    albumArtist,
    composer,
    albumId,
    durationMs,
    year,
    trackNumber,
    dateAddedSec: existingSong ? existingSong.dateAddedSec : nowSec,
    dateModifiedSec: modSec,
    folderName,
    mimeType: file.type || `audio/${file.name.split('.').pop()?.toLowerCase() || 'mpeg'}`,
    sizeBytes: file.size,
    artUri: artDataUrl ?? existingSong?.artUri ?? null,
    isFavorite: existingSong ? existingSong.isFavorite : false,
    playCount: existingSong ? existingSong.playCount : 0,
    lastPlayedMs: existingSong ? existingSong.lastPlayedMs : 0,
  };

  return {
    song,
    audioRecord: {
      songId: id,
      blob: file,
      artDataUrl,
    },
  };
}

export async function collectFilesFromDirectoryHandle(
  dirHandle: FileSystemDirectoryHandle,
  prefix = ''
): Promise<Array<{ file: File; relPath: string }>> {
  const results: Array<{ file: File; relPath: string }> = [];
  const entriesFn = (dirHandle as FileSystemDirectoryHandle & {
    values: () => AsyncIterable<FileSystemHandle>;
  }).values;
  if (!entriesFn) return results;

  for await (const handle of entriesFn.call(dirHandle)) {
    const relPath = prefix ? `${prefix}/${handle.name}` : handle.name;
    if (handle.kind === 'file') {
      const file = await (handle as FileSystemFileHandle).getFile();
      if (isAudioFile(file)) {
        results.push({ file, relPath });
      }
    } else if (handle.kind === 'directory') {
      const nested = await collectFilesFromDirectoryHandle(
        handle as FileSystemDirectoryHandle,
        relPath
      );
      results.push(...nested);
    }
  }
  return results;
}

export function computeSyncStats(
  incomingSongs: SongEntity[],
  existingMap: Map<number, SongEntity>,
  removeMissing = false
): {
  songsToSave: SongEntity[];
  removedIds: number[];
  syncResult: SyncResult;
} {
  let addedCount = 0;
  let updatedCount = 0;
  const incomingIds = new Set<number>();

  for (const s of incomingSongs) {
    incomingIds.add(s.id);
    const prev = existingMap.get(s.id);
    if (!prev) {
      addedCount++;
    } else if (
      prev.sizeBytes !== s.sizeBytes ||
      prev.dateModifiedSec !== s.dateModifiedSec ||
      prev.durationMs !== s.durationMs
    ) {
      updatedCount++;
    }
  }

  const removedIds: number[] = [];
  if (removeMissing) {
    for (const id of existingMap.keys()) {
      if (!incomingIds.has(id)) removedIds.push(id);
    }
  }

  const totalCount = removeMissing
    ? incomingSongs.length
    : existingMap.size + addedCount;

  return {
    songsToSave: incomingSongs,
    removedIds,
    syncResult: {
      addedCount,
      updatedCount,
      removedCount: removedIds.length,
      totalCount,
      syncedAtMs: Date.now(),
    },
  };
}
