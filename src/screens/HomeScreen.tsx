import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ChevronDown,
  Clock,
  FileAudio,
  FolderPlus,
  Heart,
  Play,
  Plus,
  RefreshCw,
  RotateCw,
  Search,
  Settings,
  Shuffle,
  Sparkles,
  TrendingUp,
  X,
} from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { SmartCollectionType, SongEntity, formatDuration } from '../types/music';
import { AlbumArtwork } from '../components/AlbumArtwork';
import { EmptyLibraryState } from '../components/EmptyLibraryState';
import { ExpressiveLoadingIndicator } from '../components/ExpressiveLoadingIndicator';
import { SongListItem } from '../components/SongListItem';

const HOME_QUOTES = [
  'Where words fail, music speaks.',
  'One good song can change the whole mood.',
  'Turn the volume up and let the world fade out.',
  'Every beat tells a story worth replaying.',
  'Lost in the melody, found in the rhythm.',
  'Music is the soundtrack to every unforgettable day.',
  'Press play and let your mind travel.',
  'Life feels better with your favorite chorus on loop.',
  'Good vibes only, curated straight from your tracks.',
  'Pure sound, zero noise — enjoy the moment.',
];

function getGreeting(): string {
  const hour = new Date().getHours();
  if (hour >= 5 && hour < 12) return 'Hello! Good Morning';
  if (hour >= 12 && hour < 17) return 'Hello! Good Afternoon';
  if (hour >= 17 && hour < 22) return 'Hello! Good Evening';
  return 'Hello! Good Morning';
}

interface HomeScreenProps {
  onOpenSettings: () => void;
  onOpenSmartCollection: (type: SmartCollectionType) => void;
  onReload?: () => void;
  isReloading?: boolean;
  reloadNonce?: number;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  onOpenSettings,
  onOpenSmartCollection,
  onReload,
  isReloading = false,
  reloadNonce = 0,
}) => {
  const {
    songs,
    allSongs,
    allSongsCount,
    albums,
    recentSongs,
    favoriteSongs,
    mostPlayedSongs,
    searchQuery,
    setSearchQuery,
    isSyncing,
    hasAudioPermission,
    playbackState,
    playSong,
    shuffleAll,
    requestOrOpenFolderSync,
    requestFolderPicker,
    requestFilePicker,
  } = useEchoX();

  const [quoteIdx, setQuoteIdx] = useState(0);
  const [importMenuOpen, setImportMenuOpen] = useState(false);
  const importRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    const id = window.setInterval(() => {
      setQuoteIdx((i) => (i + 1) % HOME_QUOTES.length);
    }, 4500);
    return () => window.clearInterval(id);
  }, []);

  useEffect(() => {
    if (!importMenuOpen) return;
    const onDocClick = (e: MouseEvent) => {
      if (importRef.current && !importRef.current.contains(e.target as Node)) {
        setImportMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onDocClick);
    return () => document.removeEventListener('mousedown', onDocClick);
  }, [importMenuOpen]);

  useEffect(() => {
    if (reloadNonce === 0) return;
    setQuoteIdx((i) => (i + 1) % HOME_QUOTES.length);
    setImportMenuOpen(false);
  }, [reloadNonce]);

  const greeting = useMemo(() => getGreeting(), []);
  const latestCarousel = useMemo(() => recentSongs.slice(0, 10), [recentSongs]);
  const displayedSongs = useMemo(
    () => (searchQuery.trim() ? songs : songs.slice(0, 25)),
    [searchQuery, songs]
  );

  return (
    <div className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-5">
      {/* Header */}
      <header className="flex items-center justify-between gap-3">
        <div className="min-w-0">
          <div className="flex items-center gap-1.5 text-[13px] font-medium" style={{ color: 'var(--ex-primary)' }}>
            <Sparkles size={14} className="shrink-0" />
            <span className="truncate">{greeting}</span>
          </div>
          <h1
            className="text-[30px] sm:text-[34px] font-extrabold tracking-tight leading-none mt-1"
            style={{ color: 'var(--ex-on-surface)' }}
          >
            ECHOX
          </h1>
          <p className="text-[13px] mt-1 tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
            {allSongsCount} {allSongsCount === 1 ? 'track' : 'tracks'} • {albums.length}{' '}
            {albums.length === 1 ? 'album' : 'albums'}
          </p>
        </div>

        <div className="flex items-center gap-2 shrink-0">
          {onReload && (
            <button
              type="button"
              onClick={onReload}
              disabled={isReloading}
              aria-label="Reload Home"
              title="Reload page"
              style={{
                backgroundColor: 'var(--ex-surface-high)',
                color: 'var(--ex-on-surface)',
              }}
              className="w-11 h-11 rounded-full flex items-center justify-center shadow-sm hover:brightness-110 active:scale-95 transition-all cursor-pointer disabled:opacity-90"
            >
              {isReloading ? (
                <ExpressiveLoadingIndicator
                  variant="uncontained"
                  size={22}
                  color="var(--ex-primary)"
                  label="Reloading Home"
                />
              ) : (
                <RotateCw size={18} />
              )}
            </button>
          )}
          <div
            className="w-[74px] h-[56px] rounded-[18px] overflow-hidden border shadow-sm shrink-0 hidden xs:block sm:block"
            style={{
              backgroundColor: 'var(--ex-surface-high)',
              borderColor: 'var(--ex-outline-variant)',
            }}
          >
            <img
              src="/assets/home_mascot.gif"
              alt="EchoX Mascot"
              className="w-full h-full object-cover select-none"
              draggable={false}
            />
          </div>
          <button
            type="button"
            onClick={onOpenSettings}
            aria-label="Open Settings"
            style={{
              backgroundColor: 'var(--ex-settings-bg)',
              color: 'var(--ex-settings-icon)',
            }}
            className="w-11 h-11 sm:w-12 sm:h-12 rounded-full flex items-center justify-center shadow-md hover:brightness-110 active:scale-95 transition-all cursor-pointer"
          >
            <Settings size={20} />
          </button>
        </div>
      </header>

      {/* Rotating Quote Card */}
      <div
        className="w-full rounded-[22px] px-4 py-3 border transition-colors"
        style={{
          backgroundColor: 'var(--ex-surface-high)',
          borderColor: 'var(--ex-outline-variant)',
        }}
      >
        <p
          key={quoteIdx}
          className="text-[13px] sm:text-[14px] font-medium italic tracking-wide text-center animate-[fadeIn_0.35s_ease-out]"
          style={{ color: 'var(--ex-on-surface-variant)' }}
        >
          “{HOME_QUOTES[quoteIdx]}”
        </p>
      </div>

      {/* Search Bar */}
      <div
        className="w-full h-12 rounded-[24px] px-4 flex items-center gap-2.5 border"
        style={{
          backgroundColor: 'var(--ex-surface-container)',
          borderColor: 'var(--ex-outline-variant)',
        }}
      >
        <Search size={18} style={{ color: 'var(--ex-on-surface-variant)' }} className="shrink-0" />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder="Filter songs, artists, albums..."
          className="flex-1 min-w-0 bg-transparent text-[14px] outline-none placeholder:opacity-70"
          style={{ color: 'var(--ex-on-surface)' }}
        />
        {searchQuery && (
          <button
            type="button"
            onClick={() => setSearchQuery('')}
            aria-label="Clear filter"
            className="w-7 h-7 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={15} />
          </button>
        )}
      </div>

      {/* Split Action Row: Sync Music | Import */}
      <div className="flex items-stretch gap-1.5">
        <button
          type="button"
          onClick={() => void requestOrOpenFolderSync()}
          disabled={isSyncing}
          style={{
            backgroundColor: 'var(--ex-sync-bg)',
            color: 'var(--ex-sync-content)',
          }}
          className="flex-1 h-12 px-4 rounded-l-[24px] rounded-r-[10px] font-bold text-[14px] flex items-center justify-center gap-2 hover:brightness-110 active:scale-[0.99] transition-all whitespace-nowrap cursor-pointer disabled:opacity-60"
        >
          <RefreshCw size={17} className={isSyncing ? 'animate-spin' : ''} />
          <span>
            {isSyncing
              ? 'Syncing...'
              : hasAudioPermission
              ? 'Sync Music'
              : 'Import Folder'}
          </span>
        </button>

        <div ref={importRef} className="relative">
          <button
            type="button"
            onClick={() => setImportMenuOpen((v) => !v)}
            style={{
              backgroundColor: 'var(--ex-add-bg)',
              color: 'var(--ex-add-content)',
            }}
            className="h-12 px-5 rounded-l-[10px] rounded-r-[24px] font-bold text-[14px] flex items-center justify-center gap-1.5 hover:brightness-110 active:scale-[0.99] transition-all whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Plus size={17} />
            <span>Import</span>
            <ChevronDown size={15} />
          </button>

          {importMenuOpen && (
            <div
              className="absolute right-0 top-14 z-40 w-52 rounded-[20px] p-1.5 border shadow-2xl text-[13px]"
              style={{
                backgroundColor: 'var(--ex-surface-container)',
                borderColor: 'var(--ex-outline-variant)',
                color: 'var(--ex-on-surface)',
              }}
            >
              <button
                type="button"
                onClick={() => {
                  setImportMenuOpen(false);
                  void requestFolderPicker();
                }}
                className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left font-medium cursor-pointer"
              >
                <FolderPlus size={16} />
                <span>Import folder</span>
              </button>
              <button
                type="button"
                onClick={() => {
                  setImportMenuOpen(false);
                  requestFilePicker();
                }}
                className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left font-medium cursor-pointer"
              >
                <FileAudio size={16} />
                <span>Import audio files</span>
              </button>
            </div>
          )}
        </div>
      </div>

      {/* 2x2 Expressive Stat Cards */}
      <div className="grid grid-cols-2 gap-2.5">
        <button
          type="button"
          onClick={(e) => shuffleAll(allSongs, e.currentTarget)}
          style={{
            backgroundColor: 'var(--ex-shuffle-card)',
            color: 'var(--ex-shuffle-content)',
          }}
          className="h-[92px] rounded-[24px] p-4 flex flex-col justify-between text-left hover:brightness-110 active:scale-[0.97] active:rounded-[14px] transition-all cursor-pointer"
        >
          <div className="flex items-center justify-between w-full">
            <span className="text-[14px] font-bold">Shuffle All</span>
            <Shuffle size={18} />
          </div>
          <span className="text-[12px] opacity-85 font-semibold tabular-nums">
            {allSongsCount} {allSongsCount === 1 ? 'track' : 'tracks'}
          </span>
        </button>

        <button
          type="button"
          onClick={() => onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED)}
          style={{
            backgroundColor: 'var(--ex-recent-card)',
            color: 'var(--ex-recent-content)',
          }}
          className="h-[92px] rounded-[24px] p-4 flex flex-col justify-between text-left hover:brightness-110 active:scale-[0.97] active:rounded-[14px] transition-all cursor-pointer"
        >
          <div className="flex items-center justify-between w-full">
            <span className="text-[14px] font-bold">Recently Added</span>
            <Clock size={18} />
          </div>
          <span className="text-[12px] opacity-85 font-semibold tabular-nums">
            {recentSongs.length} {recentSongs.length === 1 ? 'track' : 'tracks'}
          </span>
        </button>

        <button
          type="button"
          onClick={() => onOpenSmartCollection(SmartCollectionType.FAVORITES)}
          style={{
            backgroundColor: 'var(--ex-favorites-card)',
            color: 'var(--ex-favorites-content)',
          }}
          className="h-[92px] rounded-[24px] p-4 flex flex-col justify-between text-left hover:brightness-110 active:scale-[0.97] active:rounded-[14px] transition-all cursor-pointer"
        >
          <div className="flex items-center justify-between w-full">
            <span className="text-[14px] font-bold">Favorites</span>
            <Heart size={18} />
          </div>
          <span className="text-[12px] opacity-85 font-semibold tabular-nums">
            {favoriteSongs.length} loved
          </span>
        </button>

        <button
          type="button"
          onClick={() => onOpenSmartCollection(SmartCollectionType.MOST_PLAYED)}
          style={{
            backgroundColor: 'var(--ex-most-played-card)',
            color: 'var(--ex-most-played-content)',
          }}
          className="h-[92px] rounded-[24px] p-4 flex flex-col justify-between text-left hover:brightness-110 active:scale-[0.97] active:rounded-[14px] transition-all cursor-pointer"
        >
          <div className="flex items-center justify-between w-full">
            <span className="text-[14px] font-bold">Most Played</span>
            <TrendingUp size={18} />
          </div>
          <span className="text-[12px] opacity-85 font-semibold tabular-nums">
            {mostPlayedSongs.length} {mostPlayedSongs.length === 1 ? 'track' : 'tracks'}
          </span>
        </button>
      </div>

      {/* Body */}
      {allSongsCount === 0 ? (
        <EmptyLibraryState />
      ) : (
        <div className="space-y-6">
          {/* Most Recent Carousel */}
          {!searchQuery.trim() && latestCarousel.length > 0 && (
            <section className="space-y-3">
              <div className="flex items-center justify-between">
                <h2 className="text-[18px] font-bold tracking-tight" style={{ color: 'var(--ex-on-surface)' }}>
                  Most Recent Music
                </h2>
                <button
                  type="button"
                  onClick={() => onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED)}
                  className="text-[12px] font-semibold hover:underline cursor-pointer"
                  style={{ color: 'var(--ex-primary)' }}
                >
                  See all
                </button>
              </div>

              <div className="flex gap-3 overflow-x-auto pb-2 snap-x snap-mandatory scrollbar-thin">
                {latestCarousel.map((song: SongEntity) => {
                  const isCurrent = playbackState.currentSong?.id === song.id;
                  return (
                    <button
                      key={song.id}
                      type="button"
                      onClick={(e) => playSong(song, latestCarousel, e.currentTarget)}
                      className="relative w-[170px] h-[186px] shrink-0 snap-start rounded-[24px] overflow-hidden text-left group cursor-pointer shadow-md hover:-translate-y-1 hover:shadow-xl active:scale-[0.96] transition-all duration-300"
                    >
                      <AlbumArtwork
                        artUri={song.artUri}
                        title={song.title}
                        sizeClassName="w-full h-full"
                        roundedClassName="rounded-[24px]"
                        iconSize={36}
                        className="transition-transform duration-500 group-hover:scale-105"
                      />
                      <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/25 to-transparent" />
                      {isCurrent && (
                        <span
                          className="absolute top-2.5 left-2.5 px-2.5 py-0.5 rounded-full text-[11px] font-bold flex items-center gap-1"
                          style={{
                            backgroundColor: 'var(--ex-primary)',
                            color: 'var(--ex-on-primary)',
                          }}
                        >
                          <Play size={10} fill="currentColor" />
                          {playbackState.isPlaying ? 'Playing' : 'Paused'}
                        </span>
                      )}
                      <div className="absolute bottom-3 left-3 right-3 text-white">
                        <div className="text-[14px] font-bold truncate">{song.title}</div>
                        <div className="text-[11px] text-white/80 truncate mt-0.5">
                          {song.artist} • {formatDuration(song.durationMs)}
                        </div>
                      </div>
                    </button>
                  );
                })}
              </div>
            </section>
          )}

          {/* Latest Tracks or Filtered Results */}
          <section className="space-y-2.5">
            <h2 className="text-[18px] font-bold tracking-tight" style={{ color: 'var(--ex-on-surface)' }}>
              {searchQuery.trim() ? `Search Results (${songs.length})` : 'Latest Tracks'}
            </h2>

            {displayedSongs.length === 0 ? (
              <div
                className="rounded-2xl p-6 text-center text-[13px]"
                style={{
                  backgroundColor: 'var(--ex-surface-low)',
                  color: 'var(--ex-on-surface-variant)',
                }}
              >
                No tracks match “{searchQuery}”.
              </div>
            ) : (
              <div className="space-y-2">
                {displayedSongs.map((song) => (
                  <SongListItem
                    key={song.id}
                    song={song}
                    isCurrent={playbackState.currentSong?.id === song.id}
                    isPlaying={playbackState.isPlaying}
                    onPlay={() => playSong(song, songs)}
                  />
                ))}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
};
