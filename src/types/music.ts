export enum SortOrder {
  DEFAULT = 'DEFAULT',
  ASCENDING = 'ASCENDING',
  DESCENDING = 'DESCENDING',
  ARTIST = 'ARTIST',
  ALBUM = 'ALBUM',
  YEAR = 'YEAR',
  DATE_ADDED = 'DATE_ADDED',
  DATE_MODIFIED = 'DATE_MODIFIED',
  COMPOSER = 'COMPOSER',
  ALBUM_ARTIST = 'ALBUM_ARTIST',
}

export const SORT_ORDER_LABELS: Record<SortOrder, string> = {
  [SortOrder.DEFAULT]: 'Default',
  [SortOrder.ASCENDING]: 'Ascending',
  [SortOrder.DESCENDING]: 'Descending',
  [SortOrder.ARTIST]: 'Artist',
  [SortOrder.ALBUM]: 'Album',
  [SortOrder.YEAR]: 'Year',
  [SortOrder.DATE_ADDED]: 'Date added',
  [SortOrder.DATE_MODIFIED]: 'Date modified',
  [SortOrder.COMPOSER]: 'Composer',
  [SortOrder.ALBUM_ARTIST]: 'Album artist',
};

export function parseSortOrder(name?: string | null): SortOrder {
  if (!name) return SortOrder.DATE_MODIFIED;
  return (Object.values(SortOrder) as string[]).includes(name)
    ? (name as SortOrder)
    : SortOrder.DATE_MODIFIED;
}

export enum RepeatMode {
  OFF = 'OFF',
  ALL = 'ALL',
  ONE = 'ONE',
}

export enum AppThemeMode {
  DARK = 'DARK',
  LIGHT = 'LIGHT',
  SYSTEM = 'SYSTEM',
}

export const THEME_MODE_LABELS: Record<AppThemeMode, string> = {
  [AppThemeMode.DARK]: 'Dark',
  [AppThemeMode.LIGHT]: 'Light',
  [AppThemeMode.SYSTEM]: 'System',
};

export enum NowPlayingLook {
  DEFAULT = 'DEFAULT',
  EXPRESSIVE = 'EXPRESSIVE',
  EXPRESSIVE_PLUS = 'EXPRESSIVE_PLUS',
}

export const NOW_PLAYING_LOOK_LABELS: Record<NowPlayingLook, string> = {
  [NowPlayingLook.DEFAULT]: 'Default',
  [NowPlayingLook.EXPRESSIVE]: 'Expressive',
  [NowPlayingLook.EXPRESSIVE_PLUS]: 'Expressive+',
};

export enum NowPlayingControlsPlacement {
  BELOW_SEEK_BAR = 'BELOW_SEEK_BAR',
  ABOVE_SEEK_BAR = 'ABOVE_SEEK_BAR',
}

export const CONTROLS_PLACEMENT_LABELS: Record<NowPlayingControlsPlacement, string> = {
  [NowPlayingControlsPlacement.BELOW_SEEK_BAR]: 'Below Seek',
  [NowPlayingControlsPlacement.ABOVE_SEEK_BAR]: 'Above Seek',
};

export enum NowPlayingLyricsPlacement {
  ABOVE_SEEK_BAR = 'ABOVE_SEEK_BAR',
  BELOW_SEEK_BAR = 'BELOW_SEEK_BAR',
  BELOW_CONTROLS = 'BELOW_CONTROLS',
}

export const LYRICS_PLACEMENT_LABELS: Record<NowPlayingLyricsPlacement, string> = {
  [NowPlayingLyricsPlacement.ABOVE_SEEK_BAR]: 'Above Seek',
  [NowPlayingLyricsPlacement.BELOW_SEEK_BAR]: 'Below Seek',
  [NowPlayingLyricsPlacement.BELOW_CONTROLS]: 'Below Buttons',
};

export enum NowPlayingControlsAlignment {
  LEFT = 'LEFT',
  CENTER = 'CENTER',
  RIGHT = 'RIGHT',
}

export const CONTROLS_ALIGNMENT_LABELS: Record<NowPlayingControlsAlignment, string> = {
  [NowPlayingControlsAlignment.LEFT]: 'Left',
  [NowPlayingControlsAlignment.CENTER]: 'Center',
  [NowPlayingControlsAlignment.RIGHT]: 'Right',
};

export enum NowPlayingButtonOrder {
  PREV_PLAY_NEXT = 'PREV_PLAY_NEXT',
  PLAY_PREV_NEXT = 'PLAY_PREV_NEXT',
  NEXT_PLAY_PREV = 'NEXT_PLAY_PREV',
}

export const BUTTON_ORDER_LABELS: Record<NowPlayingButtonOrder, string> = {
  [NowPlayingButtonOrder.PREV_PLAY_NEXT]: 'Prev | Play | Next',
  [NowPlayingButtonOrder.PLAY_PREV_NEXT]: 'Play | Prev | Next',
  [NowPlayingButtonOrder.NEXT_PLAY_PREV]: 'Next | Play | Prev',
};

export enum LyricsSource {
  AUTO = 'AUTO',
  LRCLIB = 'LRCLIB',
  GENIUS = 'GENIUS',
  AZLYRICS = 'AZLYRICS',
  LYRICS_OVH = 'LYRICS_OVH',
  LYRIST = 'LYRIST',
}

export const LYRICS_SOURCE_LABELS: Record<LyricsSource, string> = {
  [LyricsSource.AUTO]: 'Auto (LRCLIB + Web)',
  [LyricsSource.LRCLIB]: 'LRCLIB (Synced)',
  [LyricsSource.GENIUS]: 'Genius',
  [LyricsSource.AZLYRICS]: 'AZLyrics',
  [LyricsSource.LYRICS_OVH]: 'Lyrics.ovh',
  [LyricsSource.LYRIST]: 'Lyrist',
};

export enum SmartCollectionType {
  FAVORITES = 'FAVORITES',
  RECENTLY_ADDED = 'RECENTLY_ADDED',
  MOST_PLAYED = 'MOST_PLAYED',
}

export const SMART_COLLECTION_TITLES: Record<SmartCollectionType, string> = {
  [SmartCollectionType.FAVORITES]: 'Favorites',
  [SmartCollectionType.RECENTLY_ADDED]: 'Recently Added',
  [SmartCollectionType.MOST_PLAYED]: 'Most Played',
};

export interface SongEntity {
  id: number;
  title: string;
  artist: string;
  album: string;
  albumArtist: string;
  composer: string;
  albumId: number;
  durationMs: number;
  year: number;
  trackNumber: number;
  dateAddedSec: number;
  dateModifiedSec: number;
  folderName: string;
  mimeType: string;
  sizeBytes: number;
  artUri: string | null;
  isFavorite: boolean;
  playCount: number;
  lastPlayedMs: number;
  filePath?: string | null;
  contentUri?: string | null;
  source?: 'mediastore' | 'import';
  mediaStoreId?: number | null;
}

export interface PlaylistSummary {
  id: number;
  name: string;
  createdAtMs: number;
  songCount: number;
  artUri: string | null;
}

export interface AlbumGroup {
  albumKey: string;
  albumId: number;
  title: string;
  artist: string;
  year: number;
  artUri: string | null;
  songCount: number;
  totalDurationMs: number;
}

export interface ArtistGroup {
  artistName: string;
  songCount: number;
  albumCount: number;
  artUri: string | null;
}

export interface SyncResult {
  addedCount: number;
  updatedCount: number;
  removedCount: number;
  totalCount: number;
  syncedAtMs: number;
}

export function formatSyncSummary(result: SyncResult): string {
  if (result.addedCount === 0 && result.updatedCount === 0 && result.removedCount === 0) {
    return `Library up to date (${result.totalCount} tracks)`;
  }
  const parts: string[] = [];
  if (result.addedCount > 0) parts.push(`${result.addedCount} added`);
  if (result.updatedCount > 0) parts.push(`${result.updatedCount} updated`);
  if (result.removedCount > 0) parts.push(`${result.removedCount} removed`);
  return `Synced ${result.totalCount} tracks (${parts.join(', ')})`;
}

export interface UserPreferences {
  sortOrder: SortOrder;
  shuffleEnabled: boolean;
  repeatMode: RepeatMode;
  themeMode: AppThemeMode;
  dynamicColor: boolean;
  albumArtTheme: boolean;
  nowPlayingLook: NowPlayingLook;
  lastSyncMs: number;
  playbackSpeed: number;
  playbackPitch: number;
  preferredLyricsSource: LyricsSource;
  autoFetchLyrics: boolean;
  albumArtScale: number;
  controlsPlacement: NowPlayingControlsPlacement;
  controlsAlignment: NowPlayingControlsAlignment;
  buttonOrder: NowPlayingButtonOrder;
  controlsAlpha: number;
  lyricsPlacement: NowPlayingLyricsPlacement;
  lyricsAlignment: NowPlayingControlsAlignment;
}

export const DEFAULT_USER_PREFERENCES: UserPreferences = {
  sortOrder: SortOrder.DATE_MODIFIED,
  shuffleEnabled: false,
  repeatMode: RepeatMode.OFF,
  themeMode: AppThemeMode.DARK,
  dynamicColor: false,
  albumArtTheme: false,
  nowPlayingLook: NowPlayingLook.DEFAULT,
  lastSyncMs: 0,
  playbackSpeed: 1.0,
  playbackPitch: 1.0,
  preferredLyricsSource: LyricsSource.AUTO,
  autoFetchLyrics: true,
  albumArtScale: 1.0,
  controlsPlacement: NowPlayingControlsPlacement.BELOW_SEEK_BAR,
  controlsAlignment: NowPlayingControlsAlignment.CENTER,
  buttonOrder: NowPlayingButtonOrder.PREV_PLAY_NEXT,
  controlsAlpha: 1.0,
  lyricsPlacement: NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
  lyricsAlignment: NowPlayingControlsAlignment.LEFT,
};

export interface SyncedLyricWord {
  timeMs: number;
  endTimeMs?: number;
  text: string;
}

export interface SyncedLyricLine {
  timeMs: number;
  text: string;
  words: SyncedLyricWord[];
}

export interface LyricsContent {
  trackKey: string;
  title: string;
  artist: string;
  plainLyrics: string;
  syncedLines: SyncedLyricLine[];
  sourceName: string;
  fromCache?: boolean;
}

export interface PlaybackUiState {
  currentSong: SongEntity | null;
  isPlaying: boolean;
  positionMs: number;
  durationMs: number;
  queue: SongEntity[];
  currentIndex: number;
  shuffleEnabled: boolean;
  repeatMode: RepeatMode;
  playbackSpeed: number;
  playbackPitch: number;
}

export interface LyricsUiState {
  queryTitle: string;
  queryArtist: string;
  selectedSource: LyricsSource;
  lyricsContent: LyricsContent | null;
  isFetching: boolean;
  errorMessage: string | null;
}

export function albumGroupKey(song: SongEntity): string {
  if (song.albumId > 0) {
    return `id_${song.albumId}`;
  }
  return `name_${song.album.trim().toLowerCase()}_${song.artist.trim().toLowerCase()}`;
}

export function sortSongs(songs: SongEntity[], sortOrder: SortOrder): SongEntity[] {
  const copy = [...songs];
  const cmpStr = (a: string, b: string) => a.toLowerCase().localeCompare(b.toLowerCase());
  const trackNum = (s: SongEntity) => (s.trackNumber > 0 ? s.trackNumber : Number.MAX_SAFE_INTEGER);

  switch (sortOrder) {
    case SortOrder.DEFAULT:
    case SortOrder.ALBUM:
      return copy.sort(
        (a, b) =>
          cmpStr(a.album, b.album) || trackNum(a) - trackNum(b) || cmpStr(a.title, b.title)
      );
    case SortOrder.ASCENDING:
      return copy.sort((a, b) => cmpStr(a.title, b.title) || cmpStr(a.artist, b.artist));
    case SortOrder.DESCENDING:
      return copy.sort((a, b) => cmpStr(b.title, a.title) || cmpStr(a.artist, b.artist));
    case SortOrder.ARTIST:
      return copy.sort(
        (a, b) =>
          cmpStr(a.artist, b.artist) ||
          cmpStr(a.album, b.album) ||
          trackNum(a) - trackNum(b) ||
          cmpStr(a.title, b.title)
      );
    case SortOrder.YEAR:
      return copy.sort(
        (a, b) => (b.year > 0 ? b.year : -1) - (a.year > 0 ? a.year : -1) || cmpStr(a.title, b.title)
      );
    case SortOrder.DATE_ADDED:
      return copy.sort((a, b) => b.dateAddedSec - a.dateAddedSec || cmpStr(a.title, b.title));
    case SortOrder.DATE_MODIFIED:
      return copy.sort((a, b) => b.dateModifiedSec - a.dateModifiedSec || cmpStr(a.title, b.title));
    case SortOrder.COMPOSER:
      return copy.sort(
        (a, b) =>
          cmpStr(a.composer || '\uFFFF', b.composer || '\uFFFF') || cmpStr(a.title, b.title)
      );
    case SortOrder.ALBUM_ARTIST:
      return copy.sort(
        (a, b) =>
          cmpStr(a.albumArtist || a.artist, b.albumArtist || b.artist) ||
          cmpStr(a.album, b.album) ||
          trackNum(a) - trackNum(b) ||
          cmpStr(a.title, b.title)
      );
  }
}

export function formatDuration(durationMs: number): string {
  const totalSeconds = Math.max(0, Math.floor(durationMs / 1000));
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;
  const secStr = String(seconds).padStart(2, '0');
  if (hours > 0) {
    return `${hours}:${String(minutes).padStart(2, '0')}:${secStr}`;
  }
  return `${minutes}:${secStr}`;
}
