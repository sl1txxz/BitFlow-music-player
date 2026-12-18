import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';
import { StatusBar, Style } from '@capacitor/status-bar';
import {
  addSongToPlaylistInDb,
  createPlaylistInDb,
  deletePlaylistInDb,
  getAllSongsFromDb,
  getAudioBlobBySongId,
  getPlaylistsWithDetails,
  incrementSongPlayCountInDb,
  loadUserPreferences,
  removeSongFromPlaylistInDb,
  renamePlaylistInDb,
  saveUserPreferences,
  setSongFavoriteInDb,
  SettingsBackupCodec,
  updateSongMetadataInDb,
  upsertSongsAndAudio,
} from '../services/db';
import {
  collectFilesFromDirectoryHandle,
  computeSyncStats,
  isAudioFile,
  parseAudioFileToTrack,
} from '../services/audioImporter';
import {
  cleanArtistName,
  cleanTrackTitle,
  clearAllCachedLyrics,
  clearCachedLyrics,
  fetchLyricsOnline,
  getCachedLyrics,
  getCachedLyricsCount,
  saveCustomLyrics,
} from '../services/lyricsService';
import {
  AlbumArtPalette,
  applyThemeToDocument,
  extractAlbumArtPalette,
} from '../services/themePalette';
import {
  checkDeviceAudioPermission,
  isNativeAndroid,
  registerNativeArtHints,
  requestDeviceAudioPermission,
  resolveDisplayArtUri,
  resolveNativeSongPlaybackUrl,
  scanDeviceMediaStore,
} from '../services/nativeMusic';
import { mergeMediaStoreSongs } from '../utils/nativeMusic';
import {
  albumGroupKey,
  AlbumGroup,
  AppThemeMode,
  ArtistGroup,
  formatSyncSummary,
  LyricsSource,
  LyricsUiState,
  NowPlayingButtonOrder,
  NowPlayingControlsAlignment,
  NowPlayingControlsPlacement,
  NowPlayingLook,
  NowPlayingLyricsPlacement,
  PlaybackUiState,
  PlaylistSummary,
  RepeatMode,
  SongEntity,
  SortOrder,
  sortSongs,
  SyncResult,
  UserPreferences,
} from '../types/music';

export type LaunchOriginKind = 'miniPlayer' | 'songCard' | 'songRow' | 'button';

export interface LaunchOriginRect {
  left: number;
  top: number;
  width: number;
  height: number;
  kind?: LaunchOriginKind;
  artRect?: { left: number; top: number; width: number; height: number } | null;
  artRadiusPx?: number;
}

interface EchoXContextValue {
  // Library state
  songs: SongEntity[];
  allSongs: SongEntity[];
  allSongsCount: number;
  albums: AlbumGroup[];
  artists: ArtistGroup[];
  recentSongs: SongEntity[];
  mostPlayedSongs: SongEntity[];
  favoriteSongs: SongEntity[];
  playlists: PlaylistSummary[];
  getSongsInPlaylist: (playlistId: number) => SongEntity[];
  searchQuery: string;
  setSearchQuery: (q: string) => void;
  isSyncing: boolean;
  hasAudioPermission: boolean;
  lastSyncResult: SyncResult | null;

  // Preferences
  prefs: UserPreferences;
  isDark: boolean;
  primaryHex: string;
  setSortOrder: (sortOrder: SortOrder) => void;
  setThemeMode: (mode: AppThemeMode) => void;
  setAlbumArtTheme: (enabled: boolean) => void;
  setNowPlayingLook: (look: NowPlayingLook) => void;
  setAlbumArtScale: (scale: number) => void;
  setControlsPlacement: (placement: NowPlayingControlsPlacement) => void;
  setControlsAlignment: (alignment: NowPlayingControlsAlignment) => void;
  setButtonOrder: (order: NowPlayingButtonOrder) => void;
  setControlsAlpha: (alpha: number) => void;
  setLyricsPlacement: (placement: NowPlayingLyricsPlacement) => void;
  setLyricsAlignment: (alignment: NowPlayingControlsAlignment) => void;
  resetNowPlayingCustomization: () => void;
  setPreferredLyricsSource: (source: LyricsSource) => void;
  setAutoFetchLyrics: (enabled: boolean) => void;

  // Playback
  playbackState: PlaybackUiState;
  playSong: (song: SongEntity, queue?: SongEntity[], originEl?: HTMLElement | null) => void;
  playAll: (songs: SongEntity[], originEl?: HTMLElement | null) => void;
  shuffleAll: (songs: SongEntity[], originEl?: HTMLElement | null) => void;
  playNext: (song: SongEntity) => void;
  addToQueue: (song: SongEntity) => void;
  togglePlayPause: () => void;
  skipNext: () => void;
  skipPrevious: () => void;
  seekTo: (positionMs: number) => void;
  skipToQueueIndex: (index: number) => void;
  toggleShuffle: () => void;
  cycleRepeatMode: () => void;
  setPlaybackSpeed: (speed: number) => void;
  setPlaybackPitch: (pitch: number) => void;
  resetAudioParameters: () => void;

  // Track actions
  toggleFavorite: (song: SongEntity) => void;
  editTrackMetadata: (
    songId: number,
    title: string,
    artist: string,
    album: string,
    refetchLyrics?: boolean
  ) => void;

  // Playlists
  createPlaylist: (name: string, initialSongId?: number) => Promise<void>;
  renamePlaylist: (playlistId: number, newName: string) => Promise<void>;
  deletePlaylist: (playlistId: number) => Promise<void>;
  addSongToPlaylist: (playlistId: number, playlistName: string, song: SongEntity) => Promise<void>;
  removeSongFromPlaylist: (playlistId: number, songId: number) => Promise<void>;

  // Lyrics
  lyricsState: LyricsUiState;
  cachedLyricsCount: number;
  setLyricsQueryTitle: (title: string) => void;
  setLyricsQueryArtist: (artist: string) => void;
  setLyricsSource: (source: LyricsSource) => void;
  fetchLyrics: () => void;
  ensureLyricsLoadedForCurrentSong: () => void;
  useCurrentTrackForLyrics: () => void;
  saveCustomLyricsText: (rawText: string) => void;
  clearCurrentCachedLyrics: () => void;
  clearAllOfflineLyrics: () => void;

  // Importer & Backup
  importAudioFilesList: (files: FileList | File[]) => Promise<void>;
  importFolderFilesList: (files: FileList | File[]) => Promise<void>;
  syncDeviceMusic: () => Promise<void>;
  requestOrOpenFolderSync: () => Promise<void>;
  reloadPageData: () => Promise<void>;
  requestFilePicker: () => void;
  requestFolderPicker: () => void;
  exportSettingsBackup: () => void;
  importSettingsBackup: (file: File) => Promise<void>;
  setFileInputTrigger: (triggers: { openFiles: () => void; openFolder: () => void }) => void;

  // Now Playing presentation state
  nowPlayingExpanded: boolean;
  nowPlayingOriginRect: LaunchOriginRect | null;
  captureLaunchOrigin: (el: HTMLElement | null) => void;
  openNowPlaying: (originEl?: HTMLElement | null) => void;
  closeNowPlaying: () => void;

  // Toast/Snackbar notification
  toastMessage: string | null;
  showToast: (msg: string) => void;
  dismissToast: () => void;
}

const EchoXContext = createContext<EchoXContextValue | null>(null);

function toLaunchOriginRect(el: HTMLElement | null | undefined): LaunchOriginRect | null {
  if (!el) return null;
  const r = el.getBoundingClientRect();
  if (r.width <= 0 || r.height <= 0) return null;

  let kind: LaunchOriginKind = 'button';
  let artRadiusPx: number | undefined;
  let offsetY = 0;

  if (el.hasAttribute('data-mini-player-bar')) {
    kind = 'miniPlayer';
    artRadiusPx = 14;
    offsetY = parseFloat(el.getAttribute('data-mini-drag-y') || '0') || 0;
  } else if (el.hasAttribute('data-song-card')) {
    kind = 'songCard';
    artRadiusPx = 24;
  } else if (el.hasAttribute('data-song-row')) {
    kind = 'songRow';
    artRadiusPx = 14;
  }

  const artEl = el.hasAttribute('data-song-art') || el.hasAttribute('data-mini-art')
    ? el
    : el.querySelector<HTMLElement>('[data-mini-art="true"], [data-song-art="true"]');
  const ar = artEl ? artEl.getBoundingClientRect() : null;
  const artRect =
    ar && ar.width > 0 && ar.height > 0
      ? { left: ar.left, top: ar.top - offsetY, width: ar.width, height: ar.height }
      : kind === 'songCard'
      ? { left: r.left, top: r.top, width: r.width, height: r.height }
      : null;

  return {
    left: r.left,
    top: r.top - offsetY,
    width: r.width,
    height: r.height,
    kind,
    artRect,
    artRadiusPx,
  };
}

export const EchoXProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [allSongs, setAllSongs] = useState<SongEntity[]>([]);
  const [playlists, setPlaylists] = useState<PlaylistSummary[]>([]);
  const [songsByPlaylist, setSongsByPlaylist] = useState<Record<number, number[]>>({});
  const [prefs, setPrefs] = useState<UserPreferences>(() => loadUserPreferences());
  const [searchQuery, setSearchQuery] = useState('');
  const [isSyncing, setIsSyncing] = useState(false);
  const [nativeAudioGranted, setNativeAudioGranted] = useState(false);
  const [lastSyncResult, setLastSyncResult] = useState<SyncResult | null>(null);
  const [cachedLyricsCount, setCachedLyricsCount] = useState(0);
  const [nowPlayingExpanded, setNowPlayingExpanded] = useState(false);
  const [nowPlayingOriginRect, setNowPlayingOriginRect] = useState<LaunchOriginRect | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const pendingOriginRef = useRef<LaunchOriginRect | null>(null);

  const [activePalette, setActivePalette] = useState<AlbumArtPalette | null>(null);
  const [themeTokens, setThemeTokens] = useState<{ isDark: boolean; primaryHex: string }>({
    isDark: true,
    primaryHex: '#FF897D',
  });

  const [playbackState, setPlaybackState] = useState<PlaybackUiState>(() => ({
    currentSong: null,
    isPlaying: false,
    positionMs: 0,
    durationMs: 0,
    queue: [],
    currentIndex: -1,
    shuffleEnabled: prefs.shuffleEnabled,
    repeatMode: prefs.repeatMode,
    playbackSpeed: prefs.playbackSpeed,
    playbackPitch: prefs.playbackPitch,
  }));

  const [lyricsState, setLyricsState] = useState<LyricsUiState>(() => ({
    queryTitle: '',
    queryArtist: '',
    selectedSource: prefs.preferredLyricsSource,
    lyricsContent: null,
    isFetching: false,
    errorMessage: null,
  }));

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const activeObjectUrlRef = useRef<string | null>(null);
  const dirHandleRef = useRef<FileSystemDirectoryHandle | null>(null);
  const fileTriggersRef = useRef<{ openFiles: () => void; openFolder: () => void }>({
    openFiles: () => {},
    openFolder: () => {},
  });
  const toastTimerRef = useRef<number | null>(null);
  const playRecordedForSongRef = useRef<number | null>(null);
  const lyricsRequestIdRef = useRef(0);
  const playbackStateRef = useRef(playbackState);
  playbackStateRef.current = playbackState;
  const prefsRef = useRef(prefs);
  prefsRef.current = prefs;

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToastMessage(null), 3600);
  }, []);

  const dismissToast = useCallback(() => {
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    setToastMessage(null);
  }, []);

  const updatePrefs = useCallback((updater: (prev: UserPreferences) => UserPreferences) => {
    setPrefs((prev) => {
      const next = updater(prev);
      saveUserPreferences(next);
      return next;
    });
  }, []);

  // Load initial IndexedDB data
  const refreshFromDb = useCallback(async () => {
    const [songsFromDb, playlistData, lyricsCount] = await Promise.all([
      getAllSongsFromDb(),
      getPlaylistsWithDetails(),
      getCachedLyricsCount(),
    ]);
    registerNativeArtHints(songsFromDb);
    setAllSongs(songsFromDb);
    setPlaylists(playlistData.summaries);
    setSongsByPlaylist(playlistData.songsByPlaylist);
    setCachedLyricsCount(lyricsCount);
  }, []);

  useEffect(() => {
    void refreshFromDb();
  }, [refreshFromDb]);

  // Extract album art palette for active song when Album Art Theme is enabled
  useEffect(() => {
    let cancelled = false;
    const song = playbackState.currentSong;
    if (prefs.albumArtTheme && song) {
      void resolveDisplayArtUri(song.artUri, {
        albumId: song.albumId,
        songId: song.mediaStoreId,
        filePath: song.filePath,
        size: 280,
      }).then((usableUri) => {
        if (cancelled || !usableUri) {
          if (!cancelled) setActivePalette(null);
          return;
        }
        void extractAlbumArtPalette(usableUri).then((pal) => {
          if (!cancelled) setActivePalette(pal);
        });
      });
    } else {
      setActivePalette(null);
    }
    return () => {
      cancelled = true;
    };
  }, [
    prefs.albumArtTheme,
    playbackState.currentSong?.id,
    playbackState.currentSong?.artUri,
    playbackState.currentSong?.albumId,
    playbackState.currentSong?.mediaStoreId,
    playbackState.currentSong?.filePath,
  ]);

  // Apply theme CSS variables and dark/light class + Android StatusBar sync
  useEffect(() => {
    const applied = applyThemeToDocument(
      prefs.themeMode,
      prefs.albumArtTheme,
      activePalette
    );
    setThemeTokens(applied);

    if (prefs.themeMode === AppThemeMode.SYSTEM && typeof window !== 'undefined') {
      const mq = window.matchMedia('(prefers-color-scheme: dark)');
      const handler = () => {
        setThemeTokens(
          applyThemeToDocument(AppThemeMode.SYSTEM, prefs.albumArtTheme, activePalette)
        );
      };
      mq.addEventListener?.('change', handler);
      return () => mq.removeEventListener?.('change', handler);
    }
  }, [prefs.themeMode, prefs.albumArtTheme, activePalette]);

  useEffect(() => {
    if (!isNativeAndroid()) return;
    void StatusBar.setStyle({
      style: themeTokens.isDark ? Style.Dark : Style.Light,
    }).catch(() => {});
    void StatusBar.setBackgroundColor({
      color: themeTokens.isDark ? '#160D0C' : '#FFF8F6',
    }).catch(() => {});
  }, [themeTokens.isDark]);

  // Apply audio playback speed & pitch
  const applyRateToAudio = useCallback((audio: HTMLAudioElement, speed: number, pitch: number) => {
    const s = Math.max(0.5, Math.min(2.0, speed));
    const p = Math.max(0.5, Math.min(2.0, pitch));
    const audioAny = audio as HTMLAudioElement & {
      preservesPitch?: boolean;
      mozPreservesPitch?: boolean;
      webkitPreservesPitch?: boolean;
    };
    if (Math.abs(p - 1.0) < 0.01) {
      audioAny.preservesPitch = true;
      audioAny.mozPreservesPitch = true;
      audioAny.webkitPreservesPitch = true;
      audio.playbackRate = s;
    } else {
      audioAny.preservesPitch = false;
      audioAny.mozPreservesPitch = false;
      audioAny.webkitPreservesPitch = false;
      audio.playbackRate = Math.max(0.25, Math.min(4.0, s * p));
    }
  }, []);

  // Load & play a specific queue index
  const loadAndPlayQueueIndex = useCallback(
    async (queue: SongEntity[], index: number, autoplay = true) => {
      const song = queue[index];
      if (!song) return;

      const audio = audioRef.current;
      if (!audio) return;

      playRecordedForSongRef.current = null;

      if (activeObjectUrlRef.current) {
        URL.revokeObjectURL(activeObjectUrlRef.current);
        activeObjectUrlRef.current = null;
      }

      setPlaybackState((prev) => ({
        ...prev,
        currentSong: song,
        queue,
        currentIndex: index,
        positionMs: 0,
        durationMs: song.durationMs,
        isPlaying: false,
      }));

      const nativeUrl = resolveNativeSongPlaybackUrl(song);
      if (nativeUrl) {
        audio.src = nativeUrl;
      } else {
        const blob = await getAudioBlobBySongId(song.id);
        if (!blob) {
          showToast(`Audio file unavailable for "${song.title}". Re-sync or re-import to play.`);
          return;
        }
        const url = URL.createObjectURL(blob);
        activeObjectUrlRef.current = url;
        audio.src = url;
      }
      applyRateToAudio(audio, prefsRef.current.playbackSpeed, prefsRef.current.playbackPitch);

      if (autoplay) {
        try {
          await audio.play();
          setPlaybackState((prev) => ({ ...prev, isPlaying: true }));
        } catch {
          setPlaybackState((prev) => ({ ...prev, isPlaying: false }));
        }
      }
    },
    [applyRateToAudio, showToast]
  );

  const handleTrackEnded = useCallback(() => {
    const st = playbackStateRef.current;
    if (!st.currentSong || st.queue.length === 0) return;

    if (st.repeatMode === RepeatMode.ONE) {
      const audio = audioRef.current;
      if (audio) {
        audio.currentTime = 0;
        void audio.play();
      }
      return;
    }

    if (st.shuffleEnabled && st.queue.length > 1) {
      let nextIdx = Math.floor(Math.random() * st.queue.length);
      if (nextIdx === st.currentIndex) {
        nextIdx = (st.currentIndex + 1) % st.queue.length;
      }
      void loadAndPlayQueueIndex(st.queue, nextIdx, true);
      return;
    }

    if (st.currentIndex + 1 < st.queue.length) {
      void loadAndPlayQueueIndex(st.queue, st.currentIndex + 1, true);
    } else if (st.repeatMode === RepeatMode.ALL) {
      void loadAndPlayQueueIndex(st.queue, 0, true);
    } else {
      setPlaybackState((prev) => ({ ...prev, isPlaying: false, positionMs: prev.durationMs }));
    }
  }, [loadAndPlayQueueIndex]);

  // Setup persistent HTMLAudioElement once
  useEffect(() => {
    const audio = new Audio();
    audio.preload = 'metadata';
    audioRef.current = audio;

    const onTimeUpdate = () => {
      const posMs = Math.round(audio.currentTime * 1000);
      const durMs =
        Number.isFinite(audio.duration) && audio.duration > 0
          ? Math.round(audio.duration * 1000)
          : playbackStateRef.current.durationMs;

      setPlaybackState((prev) => ({
        ...prev,
        positionMs: posMs,
        durationMs: durMs,
      }));

      const current = playbackStateRef.current.currentSong;
      if (current && posMs >= 1500 && playRecordedForSongRef.current !== current.id) {
        playRecordedForSongRef.current = current.id;
        void incrementSongPlayCountInDb(current.id).then((updated) => {
          if (updated) {
            setAllSongs((prev) => prev.map((s) => (s.id === updated.id ? updated : s)));
          }
        });
      }
    };

    const onPlay = () => setPlaybackState((prev) => ({ ...prev, isPlaying: true }));
    const onPause = () => setPlaybackState((prev) => ({ ...prev, isPlaying: false }));
    const onEnded = () => handleTrackEnded();

    audio.addEventListener('timeupdate', onTimeUpdate);
    audio.addEventListener('play', onPlay);
    audio.addEventListener('pause', onPause);
    audio.addEventListener('ended', onEnded);

    return () => {
      audio.removeEventListener('timeupdate', onTimeUpdate);
      audio.removeEventListener('play', onPlay);
      audio.removeEventListener('pause', onPause);
      audio.removeEventListener('ended', onEnded);
      audio.pause();
      audio.src = '';
      if (activeObjectUrlRef.current) {
        URL.revokeObjectURL(activeObjectUrlRef.current);
      }
    };
  }, [handleTrackEnded]);

  // Derived library views
  const filteredSongs = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    const base = q
      ? allSongs.filter(
          (s) =>
            s.title.toLowerCase().includes(q) ||
            s.artist.toLowerCase().includes(q) ||
            s.album.toLowerCase().includes(q) ||
            s.composer.toLowerCase().includes(q) ||
            s.folderName.toLowerCase().includes(q)
        )
      : allSongs;
    return sortSongs(base, prefs.sortOrder);
  }, [allSongs, searchQuery, prefs.sortOrder]);

  const albums = useMemo<AlbumGroup[]>(() => {
    const grouped = new Map<string, SongEntity[]>();
    for (const song of allSongs) {
      const k = albumGroupKey(song);
      const arr = grouped.get(k);
      if (arr) arr.push(song);
      else grouped.set(k, [song]);
    }
    return Array.from(grouped.entries())
      .map(([albumKey, list]) => {
        const rep = list[0];
        return {
          albumKey,
          albumId: rep.albumId,
          title: rep.album || 'Unknown Album',
          artist: rep.albumArtist || rep.artist,
          year: list.reduce((max, s) => Math.max(max, s.year), 0),
          artUri: list.find((s) => Boolean(s.artUri))?.artUri ?? null,
          songCount: list.length,
          totalDurationMs: list.reduce((sum, s) => sum + s.durationMs, 0),
        };
      })
      .sort((a, b) => a.title.toLowerCase().localeCompare(b.title.toLowerCase()));
  }, [allSongs]);

  const artists = useMemo<ArtistGroup[]>(() => {
    const grouped = new Map<string, SongEntity[]>();
    for (const song of allSongs) {
      const name = song.artist?.trim() || 'Unknown Artist';
      const arr = grouped.get(name);
      if (arr) arr.push(song);
      else grouped.set(name, [song]);
    }
    return Array.from(grouped.entries())
      .map(([artistName, list]) => ({
        artistName,
        songCount: list.length,
        albumCount: new Set(list.map(albumGroupKey)).size,
        artUri: list.find((s) => Boolean(s.artUri))?.artUri ?? null,
      }))
      .sort((a, b) => a.artistName.toLowerCase().localeCompare(b.artistName.toLowerCase()));
  }, [allSongs]);

  const recentSongs = useMemo(() => {
    const thirtyDaysAgoSec = Math.floor(Date.now() / 1000) - 30 * 24 * 3600;
    const ordered = [...allSongs].sort((a, b) => b.dateAddedSec - a.dateAddedSec);
    const inWindow = ordered.filter((s) => s.dateAddedSec >= thirtyDaysAgoSec);
    return inWindow.length > 0 ? inWindow : ordered;
  }, [allSongs]);

  const mostPlayedSongs = useMemo(
    () => allSongs.filter((s) => s.playCount > 0).sort((a, b) => b.playCount - a.playCount),
    [allSongs]
  );

  const favoriteSongs = useMemo(() => allSongs.filter((s) => s.isFavorite), [allSongs]);

  const getSongsInPlaylist = useCallback(
    (playlistId: number) => {
      const ids = songsByPlaylist[playlistId] || [];
      const map = new Map(allSongs.map((s) => [s.id, s]));
      return ids.map((id) => map.get(id)).filter((s): s is SongEntity => Boolean(s));
    },
    [allSongs, songsByPlaylist]
  );

  // Playback actions
  const captureLaunchOrigin = useCallback((el: HTMLElement | null) => {
    pendingOriginRef.current = toLaunchOriginRect(el);
  }, []);

  const consumeOrigin = useCallback((originEl?: HTMLElement | null): LaunchOriginRect | null => {
    const direct = toLaunchOriginRect(originEl);
    if (direct) {
      pendingOriginRef.current = null;
      return direct;
    }
    const pending = pendingOriginRef.current;
    pendingOriginRef.current = null;
    return pending;
  }, []);

  const openNowPlaying = useCallback(
    (originEl?: HTMLElement | null) => {
      setNowPlayingOriginRect(consumeOrigin(originEl));
      setNowPlayingExpanded(true);
    },
    [consumeOrigin]
  );

  const closeNowPlaying = useCallback(() => {
    setNowPlayingExpanded(false);
  }, []);

  const playSong = useCallback(
    (song: SongEntity, queue?: SongEntity[], originEl?: HTMLElement | null) => {
      const list = queue && queue.length > 0 ? queue : filteredSongs.length > 0 ? filteredSongs : [song];
      const idx = Math.max(0, list.findIndex((s) => s.id === song.id));
      setNowPlayingOriginRect(consumeOrigin(originEl));
      setNowPlayingExpanded(true);
      void loadAndPlayQueueIndex(list, idx, true);
    },
    [consumeOrigin, filteredSongs, loadAndPlayQueueIndex]
  );

  const playAll = useCallback(
    (songsList: SongEntity[], originEl?: HTMLElement | null) => {
      if (songsList.length === 0) return;
      updatePrefs((p) => ({ ...p, shuffleEnabled: false }));
      setPlaybackState((prev) => ({ ...prev, shuffleEnabled: false }));
      setNowPlayingOriginRect(consumeOrigin(originEl));
      setNowPlayingExpanded(true);
      void loadAndPlayQueueIndex(songsList, 0, true);
    },
    [consumeOrigin, loadAndPlayQueueIndex, updatePrefs]
  );

  const shuffleAll = useCallback(
    (songsList: SongEntity[], originEl?: HTMLElement | null) => {
      if (songsList.length === 0) return;
      const shuffled = [...songsList];
      for (let i = shuffled.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
      }
      updatePrefs((p) => ({ ...p, shuffleEnabled: true }));
      setPlaybackState((prev) => ({ ...prev, shuffleEnabled: true }));
      setNowPlayingOriginRect(consumeOrigin(originEl));
      setNowPlayingExpanded(true);
      void loadAndPlayQueueIndex(shuffled, 0, true);
    },
    [consumeOrigin, loadAndPlayQueueIndex, updatePrefs]
  );

  const playNext = useCallback(
    (song: SongEntity) => {
      setPlaybackState((prev) => {
        if (!prev.currentSong || prev.queue.length === 0) {
          void loadAndPlayQueueIndex([song], 0, true);
          return prev;
        }
        const nextQueue = [...prev.queue];
        const insertAt = Math.min(prev.currentIndex + 1, nextQueue.length);
        nextQueue.splice(insertAt, 0, song);
        return { ...prev, queue: nextQueue };
      });
      showToast(`Playing "${song.title}" next`);
    },
    [loadAndPlayQueueIndex, showToast]
  );

  const addToQueue = useCallback(
    (song: SongEntity) => {
      setPlaybackState((prev) => {
        if (!prev.currentSong || prev.queue.length === 0) {
          void loadAndPlayQueueIndex([song], 0, true);
          return prev;
        }
        return { ...prev, queue: [...prev.queue, song] };
      });
      showToast(`Added "${song.title}" to queue`);
    },
    [loadAndPlayQueueIndex, showToast]
  );

  const togglePlayPause = useCallback(() => {
    const audio = audioRef.current;
    if (!audio || !playbackStateRef.current.currentSong) return;
    if (audio.paused) {
      void audio.play();
    } else {
      audio.pause();
    }
  }, []);

  const skipNext = useCallback(() => {
    const st = playbackStateRef.current;
    if (st.queue.length === 0) return;
    if (st.shuffleEnabled && st.queue.length > 1) {
      let nextIdx = Math.floor(Math.random() * st.queue.length);
      if (nextIdx === st.currentIndex) nextIdx = (st.currentIndex + 1) % st.queue.length;
      void loadAndPlayQueueIndex(st.queue, nextIdx, true);
      return;
    }
    const nextIdx = (st.currentIndex + 1) % st.queue.length;
    void loadAndPlayQueueIndex(st.queue, nextIdx, true);
  }, [loadAndPlayQueueIndex]);

  const skipPrevious = useCallback(() => {
    const audio = audioRef.current;
    const st = playbackStateRef.current;
    if (!st.currentSong || st.queue.length === 0) return;
    if (audio && audio.currentTime > 3) {
      audio.currentTime = 0;
      setPlaybackState((prev) => ({ ...prev, positionMs: 0 }));
      return;
    }
    const prevIdx = st.currentIndex > 0 ? st.currentIndex - 1 : st.queue.length - 1;
    void loadAndPlayQueueIndex(st.queue, prevIdx, true);
  }, [loadAndPlayQueueIndex]);

  const seekTo = useCallback((positionMs: number) => {
    const audio = audioRef.current;
    if (!audio) return;
    const clampedMs = Math.max(0, positionMs);
    audio.currentTime = clampedMs / 1000;
    setPlaybackState((prev) => ({ ...prev, positionMs: clampedMs }));
  }, []);

  // Sync MediaSession metadata and lock-screen / notification controls
  useEffect(() => {
    if (typeof navigator === 'undefined' || !('mediaSession' in navigator)) return;
    const ms = navigator.mediaSession;
    const song = playbackState.currentSong;

    if (!song) {
      ms.metadata = null;
      ms.playbackState = 'none';
      return;
    }

    let cancelled = false;
    const setMeta = (artworkSrc: string | null) => {
      if (cancelled || typeof MediaMetadata === 'undefined') return;
      ms.metadata = new MediaMetadata({
        title: song.title,
        artist: song.artist,
        album: song.album,
        artwork: artworkSrc ? [{ src: artworkSrc }] : [],
      });
    };

    if (isNativeAndroid()) {
      setMeta(null);
      void resolveDisplayArtUri(song.artUri, {
        albumId: song.albumId,
        songId: song.mediaStoreId,
        filePath: song.filePath,
        size: 480,
      }).then((dataUrl) => {
        if (dataUrl) setMeta(dataUrl);
      });
    } else {
      setMeta(song.artUri ?? null);
    }

    ms.playbackState = playbackState.isPlaying ? 'playing' : 'paused';

    try {
      ms.setActionHandler('play', () => {
        if (audioRef.current?.paused) void audioRef.current.play();
      });
      ms.setActionHandler('pause', () => {
        audioRef.current?.pause();
      });
      ms.setActionHandler('nexttrack', () => skipNext());
      ms.setActionHandler('previoustrack', () => skipPrevious());
      ms.setActionHandler('seekto', (details) => {
        if (typeof details.seekTime === 'number') {
          seekTo(details.seekTime * 1000);
        }
      });
    } catch {
      // Unsupported MediaSession action on older WebViews
    }

    return () => {
      cancelled = true;
    };
  }, [playbackState.currentSong, playbackState.isPlaying, seekTo, skipNext, skipPrevious]);

  const skipToQueueIndex = useCallback(
    (index: number) => {
      const st = playbackStateRef.current;
      if (index < 0 || index >= st.queue.length) return;
      void loadAndPlayQueueIndex(st.queue, index, true);
    },
    [loadAndPlayQueueIndex]
  );

  const toggleShuffle = useCallback(() => {
    const next = !playbackStateRef.current.shuffleEnabled;
    setPlaybackState((prev) => ({ ...prev, shuffleEnabled: next }));
    updatePrefs((p) => ({ ...p, shuffleEnabled: next }));
  }, [updatePrefs]);

  const cycleRepeatMode = useCallback(() => {
    const curr = playbackStateRef.current.repeatMode;
    const next =
      curr === RepeatMode.OFF
        ? RepeatMode.ALL
        : curr === RepeatMode.ALL
        ? RepeatMode.ONE
        : RepeatMode.OFF;
    setPlaybackState((prev) => ({ ...prev, repeatMode: next }));
    updatePrefs((p) => ({ ...p, repeatMode: next }));
  }, [updatePrefs]);

  const setPlaybackSpeed = useCallback(
    (speed: number) => {
      const clamped = Math.max(0.5, Math.min(2.0, speed));
      setPlaybackState((prev) => ({ ...prev, playbackSpeed: clamped }));
      updatePrefs((p) => ({ ...p, playbackSpeed: clamped }));
      if (audioRef.current) {
        applyRateToAudio(audioRef.current, clamped, playbackStateRef.current.playbackPitch);
      }
    },
    [applyRateToAudio, updatePrefs]
  );

  const setPlaybackPitch = useCallback(
    (pitch: number) => {
      const clamped = Math.max(0.5, Math.min(2.0, pitch));
      setPlaybackState((prev) => ({ ...prev, playbackPitch: clamped }));
      updatePrefs((p) => ({ ...p, playbackPitch: clamped }));
      if (audioRef.current) {
        applyRateToAudio(audioRef.current, playbackStateRef.current.playbackSpeed, clamped);
      }
    },
    [applyRateToAudio, updatePrefs]
  );

  const resetAudioParameters = useCallback(() => {
    setPlaybackState((prev) => ({ ...prev, playbackSpeed: 1.0, playbackPitch: 1.0 }));
    updatePrefs((p) => ({ ...p, playbackSpeed: 1.0, playbackPitch: 1.0 }));
    if (audioRef.current) {
      applyRateToAudio(audioRef.current, 1.0, 1.0);
    }
  }, [applyRateToAudio, updatePrefs]);

  // Lyrics actions
  const runLyricsFetch = useCallback(
    async (title: string, artist: string, source: LyricsSource) => {
      const trimmedTitle = title.trim();
      const trimmedArtist = artist.trim();
      if (!trimmedTitle) return;

      const reqId = ++lyricsRequestIdRef.current;
      const activeSong = playbackStateRef.current.currentSong;
      const matchesActive =
        activeSong != null &&
        (activeSong.title.toLowerCase() === trimmedTitle.toLowerCase() ||
          cleanTrackTitle(activeSong.title).toLowerCase() ===
            cleanTrackTitle(trimmedTitle).toLowerCase());
      const album = activeSong && matchesActive ? activeSong.album : '';
      const durationSec = activeSong && matchesActive ? Math.floor(activeSong.durationMs / 1000) : 0;

      setLyricsState((prev) => ({
        ...prev,
        isFetching: true,
        errorMessage: null,
      }));

      const res = await fetchLyricsOnline({
        title: trimmedTitle,
        artist: trimmedArtist,
        album,
        durationSec,
        source,
      });

      if (reqId !== lyricsRequestIdRef.current) return;

      if (res.ok) {
        setLyricsState((prev) => ({
          ...prev,
          lyricsContent: res.content,
          isFetching: false,
          errorMessage: null,
        }));
        setCachedLyricsCount(await getCachedLyricsCount());
      } else {
        setLyricsState((prev) => ({
          ...prev,
          isFetching: false,
          errorMessage: res.error,
        }));
      }
    },
    []
  );

  const loadCachedAndAutoFetchLyrics = useCallback(
    async (song: SongEntity) => {
      const reqId = ++lyricsRequestIdRef.current;
      const cleanArtist = cleanArtistName(song.artist);
      const cached = await getCachedLyrics(song.title, cleanArtist);
      if (reqId !== lyricsRequestIdRef.current) return;

      setLyricsState((prev) => ({
        ...prev,
        queryTitle: song.title,
        queryArtist: cleanArtist,
        lyricsContent: cached,
        isFetching: false,
        errorMessage: null,
      }));

      if (!cached && prefsRef.current.autoFetchLyrics && song.title.trim()) {
        void runLyricsFetch(song.title, cleanArtist, prefsRef.current.preferredLyricsSource);
      }
    },
    [runLyricsFetch]
  );

  // Auto-load lyrics when active track changes
  const activeTrackSig = playbackState.currentSong
    ? `${playbackState.currentSong.id}::${playbackState.currentSong.title}::${playbackState.currentSong.artist}`
    : '';
  useEffect(() => {
    const song = playbackStateRef.current.currentSong;
    if (song) {
      void loadCachedAndAutoFetchLyrics(song);
    }
  }, [activeTrackSig, loadCachedAndAutoFetchLyrics]);

  const fetchLyrics = useCallback(() => {
    void runLyricsFetch(
      lyricsState.queryTitle,
      lyricsState.queryArtist,
      lyricsState.selectedSource
    );
  }, [lyricsState.queryArtist, lyricsState.queryTitle, lyricsState.selectedSource, runLyricsFetch]);

  const ensureLyricsLoadedForCurrentSong = useCallback(() => {
    const song = playbackStateRef.current.currentSong;
    if (!song) return;
    const cleanedArtist = cleanArtistName(song.artist);
    const sameTrack =
      lyricsState.queryTitle.trim().toLowerCase() === song.title.trim().toLowerCase() &&
      lyricsState.queryArtist.trim().toLowerCase() === cleanedArtist.toLowerCase();
    if (!sameTrack) {
      void loadCachedAndAutoFetchLyrics(song);
    } else if (!lyricsState.lyricsContent && !lyricsState.isFetching && lyricsState.queryTitle.trim()) {
      void runLyricsFetch(
        lyricsState.queryTitle,
        lyricsState.queryArtist,
        lyricsState.selectedSource
      );
    }
  }, [
    loadCachedAndAutoFetchLyrics,
    lyricsState.isFetching,
    lyricsState.lyricsContent,
    lyricsState.queryArtist,
    lyricsState.queryTitle,
    lyricsState.selectedSource,
    runLyricsFetch,
  ]);

  const useCurrentTrackForLyrics = useCallback(() => {
    const song = playbackStateRef.current.currentSong;
    if (song) void loadCachedAndAutoFetchLyrics(song);
  }, [loadCachedAndAutoFetchLyrics]);

  const saveCustomLyricsText = useCallback(
    async (rawText: string) => {
      if (!lyricsState.queryTitle.trim()) return;
      const saved = await saveCustomLyrics(
        lyricsState.queryTitle,
        lyricsState.queryArtist,
        rawText
      );
      setLyricsState((prev) => ({
        ...prev,
        lyricsContent: saved,
        errorMessage: null,
      }));
      setCachedLyricsCount(await getCachedLyricsCount());
      showToast(`Saved lyrics for "${saved.title}"`);
    },
    [lyricsState.queryArtist, lyricsState.queryTitle, showToast]
  );

  const clearCurrentCachedLyrics = useCallback(async () => {
    if (!lyricsState.queryTitle.trim()) return;
    await clearCachedLyrics(lyricsState.queryTitle, lyricsState.queryArtist);
    setLyricsState((prev) => ({ ...prev, lyricsContent: null, errorMessage: null }));
    setCachedLyricsCount(await getCachedLyricsCount());
  }, [lyricsState.queryArtist, lyricsState.queryTitle]);

  const clearAllOfflineLyrics = useCallback(async () => {
    await clearAllCachedLyrics();
    setLyricsState((prev) => ({ ...prev, lyricsContent: null, errorMessage: null }));
    setCachedLyricsCount(0);
    showToast('Cleared cached offline lyrics');
  }, [showToast]);

  // Song mutations
  const toggleFavorite = useCallback(async (song: SongEntity) => {
    const nextFav = !song.isFavorite;
    await setSongFavoriteInDb(song.id, nextFav);
    setAllSongs((prev) => prev.map((s) => (s.id === song.id ? { ...s, isFavorite: nextFav } : s)));
    setPlaybackState((prev) => ({
      ...prev,
      currentSong:
        prev.currentSong?.id === song.id
          ? { ...prev.currentSong, isFavorite: nextFav }
          : prev.currentSong,
      queue: prev.queue.map((s) => (s.id === song.id ? { ...s, isFavorite: nextFav } : s)),
    }));
  }, []);

  const editTrackMetadata = useCallback(
    async (
      songId: number,
      title: string,
      artist: string,
      album: string,
      refetchLyrics = true
    ) => {
      const cleanTitle = title.trim();
      const cleanArtist = artist.trim() || 'Unknown Artist';
      const cleanAlbum = album.trim() || 'Unknown Album';
      if (!cleanTitle) return;

      const updated = await updateSongMetadataInDb(songId, cleanTitle, cleanArtist, cleanAlbum);
      if (updated) {
        setAllSongs((prev) => prev.map((s) => (s.id === songId ? updated : s)));
        setPlaybackState((prev) => ({
          ...prev,
          currentSong:
            prev.currentSong?.id === songId
              ? { ...prev.currentSong, title: cleanTitle, artist: cleanArtist, album: cleanAlbum }
              : prev.currentSong,
          queue: prev.queue.map((s) =>
            s.id === songId ? { ...s, title: cleanTitle, artist: cleanArtist, album: cleanAlbum } : s
          ),
        }));
      }

      const cleanedArtist = cleanArtistName(cleanArtist);
      setLyricsState((prev) => ({
        ...prev,
        queryTitle: cleanTitle,
        queryArtist: cleanedArtist,
        lyricsContent: null,
        errorMessage: null,
      }));
      if (refetchLyrics) {
        void runLyricsFetch(cleanTitle, cleanedArtist, lyricsState.selectedSource);
      }
      showToast(`Updated track info: "${cleanTitle}"`);
    },
    [lyricsState.selectedSource, runLyricsFetch, showToast]
  );

  // Playlists CRUD
  const refreshPlaylists = useCallback(async () => {
    const playlistData = await getPlaylistsWithDetails();
    setPlaylists(playlistData.summaries);
    setSongsByPlaylist(playlistData.songsByPlaylist);
  }, []);

  const createPlaylist = useCallback(
    async (name: string, initialSongId?: number) => {
      if (!name.trim()) return;
      const id = await createPlaylistInDb(name);
      if (initialSongId !== undefined) {
        await addSongToPlaylistInDb(id, initialSongId);
      }
      await refreshPlaylists();
      showToast(`Created playlist "${name.trim()}"`);
    },
    [refreshPlaylists, showToast]
  );

  const renamePlaylist = useCallback(
    async (playlistId: number, newName: string) => {
      if (!newName.trim()) return;
      await renamePlaylistInDb(playlistId, newName);
      await refreshPlaylists();
    },
    [refreshPlaylists]
  );

  const deletePlaylist = useCallback(
    async (playlistId: number) => {
      await deletePlaylistInDb(playlistId);
      await refreshPlaylists();
      showToast('Playlist deleted');
    },
    [refreshPlaylists, showToast]
  );

  const addSongToPlaylist = useCallback(
    async (playlistId: number, playlistName: string, song: SongEntity) => {
      await addSongToPlaylistInDb(playlistId, song.id);
      await refreshPlaylists();
      showToast(`Added "${song.title}" to ${playlistName}`);
    },
    [refreshPlaylists, showToast]
  );

  const removeSongFromPlaylist = useCallback(
    async (playlistId: number, songId: number) => {
      await removeSongFromPlaylistInDb(playlistId, songId);
      await refreshPlaylists();
    },
    [refreshPlaylists]
  );

  // Importer & Directory Sync
  const processImportedEntries = useCallback(
    async (
      entries: Array<{ file: File; relPath?: string }>,
      removeMissing = false
    ) => {
      if (entries.length === 0) {
        showToast('No supported audio files found.');
        return;
      }
      setIsSyncing(true);
      const startMs = Date.now();
      try {
        const existingMap = new Map(allSongs.map((s) => [s.id, s]));
        const parsedBundles = [];
        for (const entry of entries) {
          const idHint =
            entry.relPath ||
            (entry.file as File & { webkitRelativePath?: string }).webkitRelativePath ||
            entry.file.name;
          // Look up existing song by same deterministic rule or let parse compute it
          const bundle = await parseAudioFileToTrack(entry.file, undefined, idHint);
          const prev = existingMap.get(bundle.song.id);
          if (prev) {
            bundle.song.isFavorite = prev.isFavorite;
            bundle.song.playCount = prev.playCount;
            bundle.song.lastPlayedMs = prev.lastPlayedMs;
            bundle.song.dateAddedSec = prev.dateAddedSec;
            bundle.song.title = prev.title;
            bundle.song.artist = prev.artist;
            bundle.song.album = prev.album;
          }
          parsedBundles.push(bundle);
        }

        const incomingSongs = parsedBundles.map((b) => b.song);
        const audioRecords = parsedBundles.map((b) => b.audioRecord);
        const { removedIds, syncResult } = computeSyncStats(
          incomingSongs,
          existingMap,
          removeMissing
        );

        await upsertSongsAndAudio(incomingSongs, audioRecords, removedIds);
        await refreshFromDb();

        const elapsed = Date.now() - startMs;
        if (elapsed < 600) {
          await new Promise((r) => setTimeout(r, 600 - elapsed));
        }

        updatePrefs((p) => ({ ...p, lastSyncMs: syncResult.syncedAtMs }));
        setLastSyncResult(syncResult);
        showToast(formatSyncSummary(syncResult));
      } catch (err) {
        showToast(
          `Import failed: ${err instanceof Error ? err.message : 'Unknown error'}`
        );
      } finally {
        setIsSyncing(false);
      }
    },
    [allSongs, refreshFromDb, showToast, updatePrefs]
  );

  const importAudioFilesList = useCallback(
    async (files: FileList | File[]) => {
      const list = Array.from(files).filter(isAudioFile);
      await processImportedEntries(list.map((file) => ({ file })), false);
    },
    [processImportedEntries]
  );

  const importFolderFilesList = useCallback(
    async (files: FileList | File[]) => {
      const list = Array.from(files).filter(isAudioFile);
      await processImportedEntries(
        list.map((file) => ({
          file,
          relPath: (file as File & { webkitRelativePath?: string }).webkitRelativePath || file.name,
        })),
        false
      );
    },
    [processImportedEntries]
  );

  const runNativeMediaStoreScan = useCallback(
    async (requestIfNeeded: boolean, silent = false) => {
      if (!isNativeAndroid()) return false;

      let granted = await checkDeviceAudioPermission();
      if (!granted && requestIfNeeded) {
        granted = await requestDeviceAudioPermission();
      }
      setNativeAudioGranted(granted);

      if (!granted) {
        if (!silent) {
          showToast('Audio permission is required to scan music on this device.');
        }
        return false;
      }

      setIsSyncing(true);
      try {
        const rows = await scanDeviceMediaStore();
        const existingSongs = await getAllSongsFromDb();
        const merge = mergeMediaStoreSongs(existingSongs, rows);

        await upsertSongsAndAudio(merge.songsToUpsert, [], merge.removedIds);

        const syncedAtMs = Date.now();
        const totalSongs = existingSongs.filter((s) => s.source !== 'mediastore').length + merge.songsToUpsert.length;
        const result: SyncResult = {
          addedCount: merge.addedCount,
          updatedCount: merge.updatedCount,
          removedCount: merge.removedCount,
          totalCount: totalSongs,
          syncedAtMs,
        };
        setLastSyncResult(result);
        updatePrefs((p) => ({ ...p, lastSyncMs: syncedAtMs }));
        await refreshFromDb();
        if (!silent) {
          showToast(formatSyncSummary(result));
        }
        return true;
      } catch (err) {
        if (!silent) {
          showToast(`Device scan failed: ${err instanceof Error ? err.message : 'Unknown error'}`);
        }
        return false;
      } finally {
        setIsSyncing(false);
      }
    },
    [refreshFromDb, showToast, updatePrefs]
  );

  // Auto-check audio permission and scan MediaStore on Android startup
  useEffect(() => {
    if (!isNativeAndroid()) return;
    void (async () => {
      const granted = await checkDeviceAudioPermission();
      setNativeAudioGranted(granted);
      if (granted) {
        await runNativeMediaStoreScan(false, true);
      }
    })();
  }, [runNativeMediaStoreScan]);

  const syncDeviceMusic = useCallback(async () => {
    if (isSyncing) return;

    if (isNativeAndroid()) {
      await runNativeMediaStoreScan(true, false);
      return;
    }

    if (dirHandleRef.current) {
      setIsSyncing(true);
      try {
        const collected = await collectFilesFromDirectoryHandle(dirHandleRef.current);
        await processImportedEntries(collected, false);
      } finally {
        setIsSyncing(false);
      }
      return;
    }

    // Try modern directory picker if available, otherwise fall back to hidden folder input
    const showDirectoryPickerFn = (window as Window & {
      showDirectoryPicker?: () => Promise<FileSystemDirectoryHandle>;
    }).showDirectoryPicker;

    if (typeof showDirectoryPickerFn === 'function') {
      try {
        const handle = await showDirectoryPickerFn();
        dirHandleRef.current = handle;
        const collected = await collectFilesFromDirectoryHandle(handle);
        await processImportedEntries(collected, false);
        return;
      } catch (err) {
        if ((err as DOMException)?.name === 'AbortError') return;
        // Fall through to input folder picker inside iframe if restricted
      }
    }
    fileTriggersRef.current.openFolder();
  }, [isSyncing, processImportedEntries, runNativeMediaStoreScan]);

  const requestOrOpenFolderSync = useCallback(async () => {
    await syncDeviceMusic();
  }, [syncDeviceMusic]);

  const reloadPageData = useCallback(async () => {
    if (isNativeAndroid() && !isSyncing) {
      const scanned = await runNativeMediaStoreScan(false, true);
      if (scanned) return;
    }
    await refreshFromDb();
    if (dirHandleRef.current && !isSyncing) {
      try {
        const collected = await collectFilesFromDirectoryHandle(dirHandleRef.current);
        await processImportedEntries(collected, false);
      } catch {
        // Ignore directory permission revocation during background reload
      }
    }
  }, [isSyncing, processImportedEntries, refreshFromDb, runNativeMediaStoreScan]);

  const requestFilePicker = useCallback(() => {
    fileTriggersRef.current.openFiles();
  }, []);

  const requestFolderPicker = useCallback(async () => {
    const showDirectoryPickerFn = (window as Window & {
      showDirectoryPicker?: () => Promise<FileSystemDirectoryHandle>;
    }).showDirectoryPicker;
    if (typeof showDirectoryPickerFn === 'function') {
      try {
        const handle = await showDirectoryPickerFn();
        dirHandleRef.current = handle;
        const collected = await collectFilesFromDirectoryHandle(handle);
        await processImportedEntries(collected, false);
        return;
      } catch (err) {
        if ((err as DOMException)?.name === 'AbortError') return;
      }
    }
    fileTriggersRef.current.openFolder();
  }, [processImportedEntries]);

  const setFileInputTrigger = useCallback(
    (triggers: { openFiles: () => void; openFolder: () => void }) => {
      fileTriggersRef.current = triggers;
    },
    []
  );

  // Backup & Restore JSON
  const exportSettingsBackup = useCallback(() => {
    try {
      const json = SettingsBackupCodec.exportToJson(prefsRef.current);
      const blob = new Blob([json], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `echox-settings-backup-${new Date().toISOString().slice(0, 10)}.json`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
      showToast('Settings backup saved successfully');
    } catch (err) {
      showToast(`Backup failed: ${err instanceof Error ? err.message : 'Unable to write file'}`);
    }
  }, [showToast]);

  const importSettingsBackup = useCallback(
    async (file: File) => {
      try {
        const text = await file.text();
        const res = SettingsBackupCodec.importFromJson(text);
        if (!res.ok) {
          showToast(`Invalid backup file: ${res.error}`);
          return;
        }
        setPrefs(res.prefs);
        saveUserPreferences(res.prefs);
        setPlaybackState((prev) => ({
          ...prev,
          shuffleEnabled: res.prefs.shuffleEnabled,
          repeatMode: res.prefs.repeatMode,
          playbackSpeed: res.prefs.playbackSpeed,
          playbackPitch: res.prefs.playbackPitch,
        }));
        setLyricsState((prev) => ({ ...prev, selectedSource: res.prefs.preferredLyricsSource }));
        if (audioRef.current) {
          applyRateToAudio(audioRef.current, res.prefs.playbackSpeed, res.prefs.playbackPitch);
        }
        showToast('Settings restored from backup');
      } catch (err) {
        showToast(`Restore failed: ${err instanceof Error ? err.message : 'Unable to read file'}`);
      }
    },
    [applyRateToAudio, showToast]
  );

  const value: EchoXContextValue = {
    songs: filteredSongs,
    allSongs,
    allSongsCount: allSongs.length,
    albums,
    artists,
    recentSongs,
    mostPlayedSongs,
    favoriteSongs,
    playlists,
    getSongsInPlaylist,
    searchQuery,
    setSearchQuery,
    isSyncing,
    hasAudioPermission: isNativeAndroid()
      ? nativeAudioGranted
      : allSongs.length > 0 || dirHandleRef.current !== null,
    lastSyncResult,

    prefs,
    isDark: themeTokens.isDark,
    primaryHex: themeTokens.primaryHex,
    setSortOrder: (sortOrder) => updatePrefs((p) => ({ ...p, sortOrder })),
    setThemeMode: (themeMode) => updatePrefs((p) => ({ ...p, themeMode })),
    setAlbumArtTheme: (albumArtTheme) => updatePrefs((p) => ({ ...p, albumArtTheme })),
    setNowPlayingLook: (nowPlayingLook) => updatePrefs((p) => ({ ...p, nowPlayingLook })),
    setAlbumArtScale: (albumArtScale) =>
      updatePrefs((p) => ({ ...p, albumArtScale: Math.max(0.55, Math.min(1.15, albumArtScale)) })),
    setControlsPlacement: (controlsPlacement) => updatePrefs((p) => ({ ...p, controlsPlacement })),
    setControlsAlignment: (controlsAlignment) => updatePrefs((p) => ({ ...p, controlsAlignment })),
    setButtonOrder: (buttonOrder) => updatePrefs((p) => ({ ...p, buttonOrder })),
    setControlsAlpha: (controlsAlpha) =>
      updatePrefs((p) => ({ ...p, controlsAlpha: Math.max(0.15, Math.min(1.0, controlsAlpha)) })),
    setLyricsPlacement: (lyricsPlacement) => updatePrefs((p) => ({ ...p, lyricsPlacement })),
    setLyricsAlignment: (lyricsAlignment) => updatePrefs((p) => ({ ...p, lyricsAlignment })),
    resetNowPlayingCustomization: () =>
      updatePrefs((p) => ({
        ...p,
        albumArtScale: 1.0,
        controlsPlacement: NowPlayingControlsPlacement.BELOW_SEEK_BAR,
        controlsAlignment: NowPlayingControlsAlignment.CENTER,
        buttonOrder: NowPlayingButtonOrder.PREV_PLAY_NEXT,
        controlsAlpha: 1.0,
        lyricsPlacement: NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
        lyricsAlignment: NowPlayingControlsAlignment.LEFT,
      })),
    setPreferredLyricsSource: (preferredLyricsSource) => {
      updatePrefs((p) => ({ ...p, preferredLyricsSource }));
      setLyricsState((prev) => ({ ...prev, selectedSource: preferredLyricsSource }));
    },
    setAutoFetchLyrics: (autoFetchLyrics) => updatePrefs((p) => ({ ...p, autoFetchLyrics })),

    playbackState,
    playSong,
    playAll,
    shuffleAll,
    playNext,
    addToQueue,
    togglePlayPause,
    skipNext,
    skipPrevious,
    seekTo,
    skipToQueueIndex,
    toggleShuffle,
    cycleRepeatMode,
    setPlaybackSpeed,
    setPlaybackPitch,
    resetAudioParameters,

    toggleFavorite,
    editTrackMetadata,

    createPlaylist,
    renamePlaylist,
    deletePlaylist,
    addSongToPlaylist,
    removeSongFromPlaylist,

    lyricsState,
    cachedLyricsCount,
    setLyricsQueryTitle: (queryTitle) =>
      setLyricsState((prev) => ({ ...prev, queryTitle, errorMessage: null })),
    setLyricsQueryArtist: (queryArtist) =>
      setLyricsState((prev) => ({ ...prev, queryArtist, errorMessage: null })),
    setLyricsSource: (selectedSource) =>
      setLyricsState((prev) => ({ ...prev, selectedSource })),
    fetchLyrics,
    ensureLyricsLoadedForCurrentSong,
    useCurrentTrackForLyrics,
    saveCustomLyricsText,
    clearCurrentCachedLyrics,
    clearAllOfflineLyrics,

    importAudioFilesList,
    importFolderFilesList,
    syncDeviceMusic,
    requestOrOpenFolderSync,
    reloadPageData,
    requestFilePicker,
    requestFolderPicker,
    exportSettingsBackup,
    importSettingsBackup,
    setFileInputTrigger,

    nowPlayingExpanded,
    nowPlayingOriginRect,
    captureLaunchOrigin,
    openNowPlaying,
    closeNowPlaying,

    toastMessage,
    showToast,
    dismissToast,
  };

  return <EchoXContext.Provider value={value}>{children}</EchoXContext.Provider>;
};

export function useEchoX(): EchoXContextValue {
  const ctx = useContext(EchoXContext);
  if (!ctx) throw new Error('useEchoX must be used inside EchoXProvider');
  return ctx;
}
