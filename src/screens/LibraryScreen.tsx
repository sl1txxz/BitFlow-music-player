import React, { useEffect, useRef, useState } from 'react';
import {
  ArrowUpDown,
  Clock,
  Heart,
  ListMusic,
  Play,
  Plus,
  RefreshCw,
  RotateCw,
  Search,
  Settings,
  Shuffle,
  TrendingUp,
  User,
  X,
} from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { SmartCollectionType } from '../types/music';
import { AlbumArtwork } from '../components/AlbumArtwork';
import { EmptyLibraryState } from '../components/EmptyLibraryState';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';
import { ExpressiveLoadingIndicator } from '../components/ExpressiveLoadingIndicator';
import { PlaylistNameDialog, SortOrderDropdownMenu } from '../components/Dialogs';
import { SongListItem } from '../components/SongListItem';

type LibraryTab = 'SONGS' | 'ALBUMS' | 'ARTIST' | 'PLAYLISTS';

interface LibraryScreenProps {
  onOpenSettings: () => void;
  onOpenAlbum: (albumKey: string) => void;
  onOpenArtist: (artistName: string) => void;
  onOpenSmartCollection: (type: SmartCollectionType) => void;
  onOpenPlaylist: (playlistId: number) => void;
  onReload?: () => void;
  isReloading?: boolean;
  reloadNonce?: number;
}

export const LibraryScreen: React.FC<LibraryScreenProps> = ({
  onOpenSettings,
  onOpenAlbum,
  onOpenArtist,
  onOpenSmartCollection,
  onOpenPlaylist,
  onReload,
  isReloading = false,
  reloadNonce = 0,
}) => {
  const {
    songs,
    allSongsCount,
    albums,
    artists,
    favoriteSongs,
    recentSongs,
    mostPlayedSongs,
    playlists,
    searchQuery,
    setSearchQuery,
    isSyncing,
    prefs,
    setSortOrder,
    playbackState,
    playSong,
    playAll,
    shuffleAll,
    requestOrOpenFolderSync,
    createPlaylist,
  } = useEchoX();

  const [tab, setTab] = useState<LibraryTab>('SONGS');
  const [sortMenuOpen, setSortMenuOpen] = useState(false);
  const [showNewPlaylistDialog, setShowNewPlaylistDialog] = useState(false);
  const sortRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!sortMenuOpen) return;
    const onDocClick = (e: MouseEvent) => {
      if (sortRef.current && !sortRef.current.contains(e.target as Node)) {
        setSortMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onDocClick);
    return () => document.removeEventListener('mousedown', onDocClick);
  }, [sortMenuOpen]);

  useEffect(() => {
    if (reloadNonce === 0) return;
    setSortMenuOpen(false);
  }, [reloadNonce]);

  return (
    <div
      className="w-full min-h-full"
      style={{
        background: 'linear-gradient(180deg, var(--ex-library-bg-top) 0%, var(--ex-library-bg-bottom) 100%)',
      }}
    >
      <div className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-4">
        {/* Header */}
        <header className="flex items-center justify-between gap-3">
          <div>
            <h1 className="text-[28px] font-extrabold tracking-tight" style={{ color: 'var(--ex-on-surface)' }}>
              Library
            </h1>
            <p className="text-[13px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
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
                aria-label="Reload Library"
                title="Reload page"
                style={{
                  backgroundColor: 'var(--ex-surface-high)',
                  color: 'var(--ex-on-surface)',
                }}
                className="w-11 h-11 rounded-full flex items-center justify-center hover:brightness-110 active:scale-95 transition-all cursor-pointer disabled:opacity-90"
              >
                {isReloading ? (
                  <ExpressiveLoadingIndicator
                    variant="uncontained"
                    size={22}
                    color="var(--ex-primary)"
                    label="Reloading Library"
                  />
                ) : (
                  <RotateCw size={18} />
                )}
              </button>
            )}
            <button
              type="button"
              onClick={() => void requestOrOpenFolderSync()}
              disabled={isSyncing}
              aria-label="Sync music library"
              title="Sync music folder"
              style={{
                backgroundColor: 'var(--ex-surface-high)',
                color: 'var(--ex-on-surface)',
              }}
              className="w-11 h-11 rounded-full flex items-center justify-center hover:brightness-110 active:scale-95 transition-all cursor-pointer"
            >
              <RefreshCw size={18} className={isSyncing ? 'animate-spin' : ''} />
            </button>
            <button
              type="button"
              onClick={onOpenSettings}
              aria-label="Open Settings"
              style={{
                backgroundColor: 'var(--ex-settings-bg)',
                color: 'var(--ex-settings-icon)',
              }}
              className="w-11 h-11 rounded-full flex items-center justify-center hover:brightness-110 active:scale-95 transition-all cursor-pointer"
            >
              <Settings size={18} />
            </button>
          </div>
        </header>

        {/* Search Input */}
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
            placeholder="Search songs, artists, albums..."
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

        {/* Expressive Connected Tabs */}
        <ExpressiveConnectedButtonGroup<LibraryTab>
          selectedValue={tab}
          onSelect={setTab}
          options={[
            { label: 'SONGS', value: 'SONGS' },
            { label: 'ALBUMS', value: 'ALBUMS' },
            { label: 'ARTIST', value: 'ARTIST' },
            { label: 'PLAYLISTS', value: 'PLAYLISTS' },
          ]}
        />

        {/* SONGS TAB */}
        {tab === 'SONGS' && (
          <div className="space-y-3 pt-1">
            {allSongsCount === 0 ? (
              <EmptyLibraryState />
            ) : (
              <>
                <div className="flex items-center gap-2">
                  <div className="flex-1 flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={(e) => shuffleAll(songs, e.currentTarget)}
                      style={{
                        backgroundColor: 'var(--ex-primary-container)',
                        color: 'var(--ex-on-primary-container)',
                      }}
                      className="flex-1 h-11 rounded-l-[22px] rounded-r-[8px] font-bold text-[13px] flex items-center justify-center gap-2 hover:brightness-110 active:scale-[0.98] transition-all whitespace-nowrap cursor-pointer"
                    >
                      <Shuffle size={16} />
                      <span>Shuffle</span>
                    </button>
                    <button
                      type="button"
                      onClick={(e) => playAll(songs, e.currentTarget)}
                      style={{
                        backgroundColor: 'var(--ex-secondary-container)',
                        color: 'var(--ex-on-secondary-container)',
                      }}
                      className="flex-1 h-11 rounded-l-[8px] rounded-r-[22px] font-bold text-[13px] flex items-center justify-center gap-2 hover:brightness-110 active:scale-[0.98] transition-all whitespace-nowrap cursor-pointer"
                    >
                      <Play size={16} fill="currentColor" />
                      <span>Play all</span>
                    </button>
                  </div>

                  <div ref={sortRef} className="relative shrink-0">
                    <button
                      type="button"
                      onClick={() => setSortMenuOpen((v) => !v)}
                      aria-label="Sort songs"
                      style={{
                        backgroundColor: 'var(--ex-surface-high)',
                        color: 'var(--ex-on-surface)',
                      }}
                      className="w-11 h-11 rounded-full flex items-center justify-center hover:brightness-110 cursor-pointer"
                    >
                      <ArrowUpDown size={17} />
                    </button>
                    {sortMenuOpen && (
                      <SortOrderDropdownMenu
                        currentSort={prefs.sortOrder}
                        onSelect={setSortOrder}
                        onClose={() => setSortMenuOpen(false)}
                      />
                    )}
                  </div>
                </div>

                {songs.length === 0 ? (
                  <div
                    className="rounded-2xl p-6 text-center text-[13px]"
                    style={{
                      backgroundColor: 'var(--ex-surface-low)',
                      color: 'var(--ex-on-surface-variant)',
                    }}
                  >
                    No songs match your search filter.
                  </div>
                ) : (
                  <div className="space-y-2">
                    {songs.map((song) => (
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
              </>
            )}
          </div>
        )}

        {/* ALBUMS TAB */}
        {tab === 'ALBUMS' && (
          <div className="pt-1">
            {albums.length === 0 ? (
              <EmptyLibraryState />
            ) : (
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
                {albums.map((album) => (
                  <button
                    key={album.albumKey}
                    type="button"
                    onClick={() => onOpenAlbum(album.albumKey)}
                    className="rounded-[24px] p-2.5 text-left hover:brightness-110 active:scale-[0.98] transition-all cursor-pointer space-y-2"
                    style={{ backgroundColor: 'var(--ex-surface-low)' }}
                  >
                    <AlbumArtwork
                      artUri={album.artUri}
                      title={album.title}
                      sizeClassName="w-full aspect-square"
                      roundedClassName="rounded-[18px]"
                      iconSize={34}
                    />
                    <div className="px-0.5">
                      <div className="text-[14px] font-bold truncate" style={{ color: 'var(--ex-on-surface)' }}>
                        {album.title}
                      </div>
                      <div className="text-[12px] truncate" style={{ color: 'var(--ex-on-surface-variant)' }}>
                        {album.artist}
                      </div>
                      <div className="text-[11px] tabular-nums mt-0.5 opacity-75" style={{ color: 'var(--ex-on-surface-variant)' }}>
                        {album.songCount} {album.songCount === 1 ? 'track' : 'tracks'}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        {/* ARTIST TAB */}
        {tab === 'ARTIST' && (
          <div className="pt-1">
            {artists.length === 0 ? (
              <EmptyLibraryState />
            ) : (
              <div className="space-y-2">
                {artists.map((artist) => (
                  <button
                    key={artist.artistName}
                    type="button"
                    onClick={() => onOpenArtist(artist.artistName)}
                    className="w-full rounded-[20px] p-3 flex items-center gap-3.5 text-left hover:brightness-110 transition-all cursor-pointer"
                    style={{ backgroundColor: 'var(--ex-song-card-bg)' }}
                  >
                    {artist.artUri ? (
                      <AlbumArtwork
                        artUri={artist.artUri}
                        title={artist.artistName}
                        sizeClassName="w-12 h-12"
                        roundedClassName="rounded-full"
                        iconSize={20}
                      />
                    ) : (
                      <div
                        className="w-12 h-12 rounded-full flex items-center justify-center shrink-0"
                        style={{
                          backgroundColor: 'var(--ex-primary-container)',
                          color: 'var(--ex-on-primary-container)',
                        }}
                      >
                        <User size={20} />
                      </div>
                    )}
                    <div className="flex-1 min-w-0">
                      <div className="text-[15px] font-bold truncate" style={{ color: 'var(--ex-on-surface)' }}>
                        {artist.artistName}
                      </div>
                      <div className="text-[12px] tabular-nums mt-0.5" style={{ color: 'var(--ex-on-surface-variant)' }}>
                        {artist.songCount} {artist.songCount === 1 ? 'song' : 'songs'} •{' '}
                        {artist.albumCount} {artist.albumCount === 1 ? 'album' : 'albums'}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        {/* PLAYLISTS TAB */}
        {tab === 'PLAYLISTS' && (
          <div className="space-y-5 pt-1">
            {/* Collections */}
            <section className="space-y-2.5">
              <h2 className="text-[16px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
                Collections
              </h2>
              <div className="grid grid-cols-3 gap-2.5">
                <button
                  type="button"
                  onClick={() => onOpenSmartCollection(SmartCollectionType.FAVORITES)}
                  style={{
                    backgroundColor: 'var(--ex-favorites-card)',
                    color: 'var(--ex-favorites-content)',
                  }}
                  className="rounded-[22px] p-3.5 text-left flex flex-col justify-between h-24 hover:brightness-110 transition-all cursor-pointer"
                >
                  <Heart size={18} />
                  <div>
                    <div className="text-[13px] font-bold truncate">Favorites</div>
                    <div className="text-[11px] opacity-80 tabular-nums">{favoriteSongs.length}</div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED)}
                  style={{
                    backgroundColor: 'var(--ex-recent-card)',
                    color: 'var(--ex-recent-content)',
                  }}
                  className="rounded-[22px] p-3.5 text-left flex flex-col justify-between h-24 hover:brightness-110 transition-all cursor-pointer"
                >
                  <Clock size={18} />
                  <div>
                    <div className="text-[13px] font-bold truncate">Recent</div>
                    <div className="text-[11px] opacity-80 tabular-nums">{recentSongs.length} Added</div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => onOpenSmartCollection(SmartCollectionType.MOST_PLAYED)}
                  style={{
                    backgroundColor: 'var(--ex-most-played-card)',
                    color: 'var(--ex-most-played-content)',
                  }}
                  className="rounded-[22px] p-3.5 text-left flex flex-col justify-between h-24 hover:brightness-110 transition-all cursor-pointer"
                >
                  <TrendingUp size={18} />
                  <div>
                    <div className="text-[13px] font-bold truncate">Top Plays</div>
                    <div className="text-[11px] opacity-80 tabular-nums">{mostPlayedSongs.length} History</div>
                  </div>
                </button>
              </div>
            </section>

            {/* User Playlists */}
            <section className="space-y-2.5">
              <div className="flex items-center justify-between">
                <h2 className="text-[16px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
                  Playlists
                </h2>
                <button
                  type="button"
                  onClick={() => setShowNewPlaylistDialog(true)}
                  style={{
                    backgroundColor: 'var(--ex-primary-container)',
                    color: 'var(--ex-on-primary-container)',
                  }}
                  className="h-9 px-3.5 rounded-full text-[13px] font-bold flex items-center gap-1.5 hover:brightness-110 whitespace-nowrap cursor-pointer"
                >
                  <Plus size={15} />
                  <span>New</span>
                </button>
              </div>

              {playlists.length === 0 ? (
                <div
                  className="rounded-[22px] p-6 text-center text-[13px] space-y-2"
                  style={{
                    backgroundColor: 'var(--ex-surface-low)',
                    color: 'var(--ex-on-surface-variant)',
                  }}
                >
                  <ListMusic size={24} className="mx-auto opacity-70" />
                  <p>No custom playlists yet. Tap “New” to create one.</p>
                </div>
              ) : (
                <div className="space-y-2">
                  {playlists.map((pl) => (
                    <button
                      key={pl.id}
                      type="button"
                      onClick={() => onOpenPlaylist(pl.id)}
                      className="w-full rounded-[20px] p-3 flex items-center gap-3 text-left hover:brightness-110 transition-all cursor-pointer"
                      style={{ backgroundColor: 'var(--ex-song-card-bg)' }}
                    >
                      <AlbumArtwork
                        artUri={pl.artUri}
                        title={pl.name}
                        sizeClassName="w-12 h-12"
                        roundedClassName="rounded-[14px]"
                        iconSize={19}
                      />
                      <div className="flex-1 min-w-0">
                        <div className="text-[15px] font-bold truncate" style={{ color: 'var(--ex-on-surface)' }}>
                          {pl.name}
                        </div>
                        <div className="text-[12px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
                          {pl.songCount} {pl.songCount === 1 ? 'track' : 'tracks'}
                        </div>
                      </div>
                    </button>
                  ))}
                </div>
              )}
            </section>
          </div>
        )}
      </div>

      {showNewPlaylistDialog && (
        <PlaylistNameDialog
          title="New Playlist"
          confirmLabel="Create"
          onDismiss={() => setShowNewPlaylistDialog(false)}
          onConfirm={(name) => {
            void createPlaylist(name);
            setShowNewPlaylistDialog(false);
          }}
        />
      )}
    </div>
  );
};
