import React, { useMemo, useState } from 'react';
import { Disc3, RotateCw, Search, User, X } from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { AlbumGroup, ArtistGroup } from '../types/music';
import { AlbumArtwork } from '../components/AlbumArtwork';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';
import { ExpressiveLoadingIndicator } from '../components/ExpressiveLoadingIndicator';
import { SongListItem } from '../components/SongListItem';

type SearchScope = 'ALL' | 'SONGS' | 'ALBUMS' | 'ARTISTS';

interface SearchScreenProps {
  onOpenAlbum: (albumKey: string) => void;
  onOpenArtist: (artistName: string) => void;
  onReload?: () => void;
  isReloading?: boolean;
  reloadNonce?: number;
}

export const SearchScreen: React.FC<SearchScreenProps> = ({
  onOpenAlbum,
  onOpenArtist,
  onReload,
  isReloading = false,
  reloadNonce = 0,
}) => {
  const {
    allSongs,
    albums,
    artists,
    recentSongs,
    playbackState,
    playSong,
  } = useEchoX();

  const [query, setQuery] = useState('');
  const [scope, setScope] = useState<SearchScope>('ALL');

  const trimmed = query.trim().toLowerCase();

  const matchedSongs = useMemo(() => {
    if (!trimmed) return [];
    return allSongs.filter(
      (s) =>
        s.title.toLowerCase().includes(trimmed) ||
        s.artist.toLowerCase().includes(trimmed) ||
        s.album.toLowerCase().includes(trimmed) ||
        s.composer.toLowerCase().includes(trimmed) ||
        s.folderName.toLowerCase().includes(trimmed)
    );
  }, [allSongs, trimmed]);

  const matchedAlbums = useMemo<AlbumGroup[]>(() => {
    if (!trimmed) return [];
    return albums.filter(
      (a) =>
        a.title.toLowerCase().includes(trimmed) ||
        a.artist.toLowerCase().includes(trimmed)
    );
  }, [albums, trimmed]);

  const matchedArtists = useMemo<ArtistGroup[]>(() => {
    if (!trimmed) return [];
    return artists.filter((a) => a.artistName.toLowerCase().includes(trimmed));
  }, [artists, trimmed]);

  const quickPicks = useMemo(() => recentSongs.slice(0, 10), [recentSongs]);

  return (
    <div
      key={`search-${reloadNonce}`}
      className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-5 animate-[fadeIn_0.25s_ease-out]"
    >
      <header className="flex items-center justify-between gap-3">
        <h1 className="text-[28px] font-extrabold tracking-tight" style={{ color: 'var(--ex-on-surface)' }}>
          Search
        </h1>
        {onReload && (
          <button
            type="button"
            onClick={onReload}
            disabled={isReloading}
            aria-label="Reload Search"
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
                label="Reloading Search"
              />
            ) : (
              <RotateCw size={18} />
            )}
          </button>
        )}
      </header>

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
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Songs, artists, albums, composers..."
          className="flex-1 min-w-0 bg-transparent text-[14px] outline-none placeholder:opacity-70"
          style={{ color: 'var(--ex-on-surface)' }}
        />
        {query && (
          <button
            type="button"
            onClick={() => setQuery('')}
            aria-label="Clear search"
            className="w-7 h-7 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={15} />
          </button>
        )}
      </div>

      <ExpressiveConnectedButtonGroup<SearchScope>
        compact
        selectedValue={scope}
        onSelect={setScope}
        options={[
          { label: 'All', value: 'ALL' },
          { label: 'Songs', value: 'SONGS' },
          { label: 'Albums', value: 'ALBUMS' },
          { label: 'Artists', value: 'ARTISTS' },
        ]}
      />

      {!trimmed ? (
        <section className="space-y-3">
          <h2 className="text-[17px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
            Quick Picks
          </h2>
          {quickPicks.length === 0 ? (
            <div
              className="rounded-[22px] p-6 text-center text-[13px]"
              style={{
                backgroundColor: 'var(--ex-surface-low)',
                color: 'var(--ex-on-surface-variant)',
              }}
            >
              Sync or import your device audio library to start searching tracks.
            </div>
          ) : (
            <div className="space-y-2">
              {quickPicks.map((song) => (
                <SongListItem
                  key={song.id}
                  song={song}
                  isCurrent={playbackState.currentSong?.id === song.id}
                  isPlaying={playbackState.isPlaying}
                  onPlay={() => playSong(song, quickPicks)}
                />
              ))}
            </div>
          )}
        </section>
      ) : (
        <div className="space-y-6">
          {(scope === 'ALL' || scope === 'ARTISTS') && matchedArtists.length > 0 && (
            <section className="space-y-2.5">
              <h2 className="text-[16px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
                Artists ({matchedArtists.length})
              </h2>
              <div className="space-y-2">
                {matchedArtists.map((artist) => (
                  <button
                    key={artist.artistName}
                    type="button"
                    onClick={() => onOpenArtist(artist.artistName)}
                    className="w-full rounded-[20px] p-3 flex items-center gap-3 text-left hover:brightness-110 transition-all cursor-pointer"
                    style={{ backgroundColor: 'var(--ex-song-card-bg)' }}
                  >
                    {artist.artUri ? (
                      <AlbumArtwork
                        artUri={artist.artUri}
                        title={artist.artistName}
                        sizeClassName="w-11 h-11"
                        roundedClassName="rounded-full"
                        iconSize={18}
                      />
                    ) : (
                      <div
                        className="w-11 h-11 rounded-full flex items-center justify-center shrink-0"
                        style={{
                          backgroundColor: 'var(--ex-primary-container)',
                          color: 'var(--ex-on-primary-container)',
                        }}
                      >
                        <User size={18} />
                      </div>
                    )}
                    <div className="flex-1 min-w-0">
                      <div className="text-[14px] font-bold truncate" style={{ color: 'var(--ex-on-surface)' }}>
                        {artist.artistName}
                      </div>
                      <div className="text-[12px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
                        {artist.songCount} {artist.songCount === 1 ? 'song' : 'songs'} •{' '}
                        {artist.albumCount} {artist.albumCount === 1 ? 'album' : 'albums'}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </section>
          )}

          {(scope === 'ALL' || scope === 'ALBUMS') && matchedAlbums.length > 0 && (
            <section className="space-y-2.5">
              <h2 className="text-[16px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
                Albums ({matchedAlbums.length})
              </h2>
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
                {matchedAlbums.map((album) => (
                  <button
                    key={album.albumKey}
                    type="button"
                    onClick={() => onOpenAlbum(album.albumKey)}
                    className="rounded-[22px] p-2.5 text-left hover:brightness-110 transition-all cursor-pointer space-y-2"
                    style={{ backgroundColor: 'var(--ex-surface-low)' }}
                  >
                    <AlbumArtwork
                      artUri={album.artUri}
                      title={album.title}
                      sizeClassName="w-full aspect-square"
                      roundedClassName="rounded-[16px]"
                      iconSize={32}
                    />
                    <div>
                      <div className="text-[13px] font-bold truncate" style={{ color: 'var(--ex-on-surface)' }}>
                        {album.title}
                      </div>
                      <div className="text-[11px] truncate" style={{ color: 'var(--ex-on-surface-variant)' }}>
                        {album.artist}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </section>
          )}

          {(scope === 'ALL' || scope === 'SONGS') && matchedSongs.length > 0 && (
            <section className="space-y-2.5">
              <h2 className="text-[16px] font-bold" style={{ color: 'var(--ex-on-surface)' }}>
                Songs ({matchedSongs.length})
              </h2>
              <div className="space-y-2">
                {matchedSongs.map((song) => (
                  <SongListItem
                    key={song.id}
                    song={song}
                    isCurrent={playbackState.currentSong?.id === song.id}
                    isPlaying={playbackState.isPlaying}
                    onPlay={() => playSong(song, matchedSongs)}
                  />
                ))}
              </div>
            </section>
          )}

          {matchedArtists.length === 0 &&
            matchedAlbums.length === 0 &&
            matchedSongs.length === 0 && (
              <div
                className="rounded-[22px] p-6 text-center text-[13px] flex flex-col items-center gap-2"
                style={{
                  backgroundColor: 'var(--ex-surface-low)',
                  color: 'var(--ex-on-surface-variant)',
                }}
              >
                <Disc3 size={24} className="opacity-60" />
                <span>No results found for “{query}”.</span>
              </div>
            )}
        </div>
      )}
    </div>
  );
};
