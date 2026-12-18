import React, { useMemo, useState } from 'react';
import { ArrowLeft, Pencil, Play, Shuffle, Trash2, User } from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import {
  SMART_COLLECTION_TITLES,
  SmartCollectionType,
  albumGroupKey,
  formatDuration,
} from '../types/music';
import { AlbumArtwork } from '../components/AlbumArtwork';
import { PlaylistNameDialog } from '../components/Dialogs';
import { SongListItem } from '../components/SongListItem';
import { OriginRect, captureOriginRect } from '../utils/expandTransition';

export const AlbumDetailScreen: React.FC<{
  albumKey: string;
  onBack: () => void;
}> = ({ albumKey, onBack }) => {
  const { allSongs, albums, playbackState, playSong, playAll, shuffleAll } = useEchoX();

  const album = useMemo(
    () => albums.find((a) => a.albumKey === albumKey),
    [albums, albumKey]
  );

  const albumSongs = useMemo(
    () =>
      allSongs
        .filter((s) => albumGroupKey(s) === albumKey)
        .sort((a, b) => (a.trackNumber || 9999) - (b.trackNumber || 9999)),
    [allSongs, albumKey]
  );

  const totalDurationMs = albumSongs.reduce((sum, s) => sum + s.durationMs, 0);

  return (
    <div className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-5">
      <button
        type="button"
        onClick={onBack}
        className="w-10 h-10 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
        style={{ backgroundColor: 'var(--ex-surface-high)', color: 'var(--ex-on-surface)' }}
        aria-label="Back"
      >
        <ArrowLeft size={19} />
      </button>

      <div className="flex flex-col sm:flex-row items-center sm:items-end gap-5">
        <AlbumArtwork
          artUri={album?.artUri ?? albumSongs[0]?.artUri}
          title={album?.title ?? 'Album'}
          sizeClassName="w-[170px] h-[170px]"
          roundedClassName="rounded-[28px]"
          iconSize={48}
          className="shadow-xl"
        />
        <div className="text-center sm:text-left space-y-1.5 min-w-0">
          <h1 className="text-[24px] sm:text-[28px] font-extrabold tracking-tight leading-tight" style={{ color: 'var(--ex-on-surface)' }}>
            {album?.title ?? albumSongs[0]?.album ?? 'Album'}
          </h1>
          <p className="text-[14px] font-semibold" style={{ color: 'var(--ex-primary)' }}>
            {album?.artist ?? albumSongs[0]?.artist ?? 'Unknown Artist'}
          </p>
          <p className="text-[12px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
            {albumSongs.length} {albumSongs.length === 1 ? 'track' : 'tracks'} •{' '}
            {formatDuration(totalDurationMs)}
            {album?.year ? ` • ${album.year}` : ''}
          </p>
        </div>
      </div>

      {albumSongs.length > 0 && (
        <div className="flex items-center gap-1.5 max-w-md">
          <button
            type="button"
            onClick={(e) => shuffleAll(albumSongs, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-primary-container)',
              color: 'var(--ex-on-primary-container)',
            }}
            className="flex-1 h-11 rounded-l-[22px] rounded-r-[8px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Shuffle size={16} />
            <span>Shuffle</span>
          </button>
          <button
            type="button"
            onClick={(e) => playAll(albumSongs, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-secondary-container)',
              color: 'var(--ex-on-secondary-container)',
            }}
            className="flex-1 h-11 rounded-l-[8px] rounded-r-[22px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Play size={16} fill="currentColor" />
            <span>Play all</span>
          </button>
        </div>
      )}

      <div className="space-y-2">
        {albumSongs.map((song) => (
          <SongListItem
            key={song.id}
            song={song}
            isCurrent={playbackState.currentSong?.id === song.id}
            isPlaying={playbackState.isPlaying}
            onPlay={() => playSong(song, albumSongs)}
          />
        ))}
      </div>
    </div>
  );
};

export const ArtistDetailScreen: React.FC<{
  artistName: string;
  onBack: () => void;
}> = ({ artistName, onBack }) => {
  const { allSongs, playbackState, playSong, playAll, shuffleAll } = useEchoX();

  const artistSongs = useMemo(
    () =>
      allSongs.filter(
        (s) => (s.artist.trim() || 'Unknown Artist').toLowerCase() === artistName.toLowerCase()
      ),
    [allSongs, artistName]
  );

  const albumCount = useMemo(
    () => new Set(artistSongs.map(albumGroupKey)).size,
    [artistSongs]
  );

  const coverArt = artistSongs.find((s) => Boolean(s.artUri))?.artUri ?? null;

  return (
    <div className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-5">
      <button
        type="button"
        onClick={onBack}
        className="w-10 h-10 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
        style={{ backgroundColor: 'var(--ex-surface-high)', color: 'var(--ex-on-surface)' }}
        aria-label="Back"
      >
        <ArrowLeft size={19} />
      </button>

      <div className="flex items-center gap-4">
        {coverArt ? (
          <AlbumArtwork
            artUri={coverArt}
            title={artistName}
            sizeClassName="w-20 h-20"
            roundedClassName="rounded-full"
            iconSize={30}
          />
        ) : (
          <div
            className="w-20 h-20 rounded-full flex items-center justify-center shrink-0"
            style={{
              backgroundColor: 'var(--ex-primary-container)',
              color: 'var(--ex-on-primary-container)',
            }}
          >
            <User size={32} />
          </div>
        )}
        <div className="min-w-0">
          <h1 className="text-[24px] font-extrabold tracking-tight truncate" style={{ color: 'var(--ex-on-surface)' }}>
            {artistName}
          </h1>
          <p className="text-[13px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
            {artistSongs.length} {artistSongs.length === 1 ? 'song' : 'songs'} • {albumCount}{' '}
            {albumCount === 1 ? 'album' : 'albums'}
          </p>
        </div>
      </div>

      {artistSongs.length > 0 && (
        <div className="flex items-center gap-1.5 max-w-md">
          <button
            type="button"
            onClick={(e) => shuffleAll(artistSongs, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-primary-container)',
              color: 'var(--ex-on-primary-container)',
            }}
            className="flex-1 h-11 rounded-l-[22px] rounded-r-[8px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Shuffle size={16} />
            <span>Shuffle</span>
          </button>
          <button
            type="button"
            onClick={(e) => playAll(artistSongs, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-secondary-container)',
              color: 'var(--ex-on-secondary-container)',
            }}
            className="flex-1 h-11 rounded-l-[8px] rounded-r-[22px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Play size={16} fill="currentColor" />
            <span>Play all</span>
          </button>
        </div>
      )}

      <div className="space-y-2">
        {artistSongs.map((song) => (
          <SongListItem
            key={song.id}
            song={song}
            isCurrent={playbackState.currentSong?.id === song.id}
            isPlaying={playbackState.isPlaying}
            onPlay={() => playSong(song, artistSongs)}
          />
        ))}
      </div>
    </div>
  );
};

export const CollectionSongsDetailScreen: React.FC<{
  smartType?: SmartCollectionType;
  playlistId?: number;
  onBack: () => void;
}> = ({ smartType, playlistId, onBack }) => {
  const {
    favoriteSongs,
    recentSongs,
    mostPlayedSongs,
    playlists,
    getSongsInPlaylist,
    playbackState,
    playSong,
    playAll,
    shuffleAll,
    renamePlaylist,
    deletePlaylist,
    removeSongFromPlaylist,
  } = useEchoX();

  const [showRename, setShowRename] = useState(false);
  const [renameOriginRect, setRenameOriginRect] = useState<OriginRect | null>(null);

  const playlist = useMemo(
    () => (playlistId !== undefined ? playlists.find((p) => p.id === playlistId) : undefined),
    [playlistId, playlists]
  );

  const list = useMemo(() => {
    if (playlistId !== undefined) return getSongsInPlaylist(playlistId);
    if (smartType === SmartCollectionType.FAVORITES) return favoriteSongs;
    if (smartType === SmartCollectionType.RECENTLY_ADDED) return recentSongs;
    if (smartType === SmartCollectionType.MOST_PLAYED) return mostPlayedSongs;
    return [];
  }, [
    favoriteSongs,
    getSongsInPlaylist,
    mostPlayedSongs,
    playlistId,
    recentSongs,
    smartType,
  ]);

  const title = playlist
    ? playlist.name
    : smartType
    ? SMART_COLLECTION_TITLES[smartType]
    : 'Collection';

  return (
    <div className="w-full max-w-5xl mx-auto px-4 sm:px-6 pt-5 pb-8 space-y-5">
      <div className="flex items-center justify-between gap-3">
        <button
          type="button"
          onClick={onBack}
          className="w-10 h-10 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          style={{ backgroundColor: 'var(--ex-surface-high)', color: 'var(--ex-on-surface)' }}
          aria-label="Back"
        >
          <ArrowLeft size={19} />
        </button>

        {playlist && (
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={(e) => {
                setRenameOriginRect(captureOriginRect(e.currentTarget));
                setShowRename(true);
              }}
              style={{
                backgroundColor: 'var(--ex-surface-high)',
                color: 'var(--ex-on-surface)',
              }}
              className="h-9 px-3.5 rounded-full text-[13px] font-semibold flex items-center gap-1.5 cursor-pointer"
            >
              <Pencil size={14} />
              <span>Rename</span>
            </button>
            <button
              type="button"
              onClick={async () => {
                await deletePlaylist(playlist.id);
                onBack();
              }}
              style={{
                backgroundColor: 'var(--ex-primary-container)',
                color: 'var(--ex-on-primary-container)',
              }}
              className="h-9 px-3.5 rounded-full text-[13px] font-semibold flex items-center gap-1.5 cursor-pointer"
            >
              <Trash2 size={14} />
              <span>Delete</span>
            </button>
          </div>
        )}
      </div>

      <div>
        <h1 className="text-[26px] font-extrabold tracking-tight" style={{ color: 'var(--ex-on-surface)' }}>
          {title}
        </h1>
        <p className="text-[13px] tabular-nums" style={{ color: 'var(--ex-on-surface-variant)' }}>
          {list.length} {list.length === 1 ? 'track' : 'tracks'}
        </p>
      </div>

      {list.length > 0 && (
        <div className="flex items-center gap-1.5 max-w-md">
          <button
            type="button"
            onClick={(e) => shuffleAll(list, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-primary-container)',
              color: 'var(--ex-on-primary-container)',
            }}
            className="flex-1 h-11 rounded-l-[22px] rounded-r-[8px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Shuffle size={16} />
            <span>Shuffle</span>
          </button>
          <button
            type="button"
            onClick={(e) => playAll(list, e.currentTarget)}
            style={{
              backgroundColor: 'var(--ex-secondary-container)',
              color: 'var(--ex-on-secondary-container)',
            }}
            className="flex-1 h-11 rounded-l-[8px] rounded-r-[22px] font-bold text-[13px] flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Play size={16} fill="currentColor" />
            <span>Play all</span>
          </button>
        </div>
      )}

      {list.length === 0 ? (
        <div
          className="rounded-[22px] p-6 text-center text-[13px]"
          style={{
            backgroundColor: 'var(--ex-surface-low)',
            color: 'var(--ex-on-surface-variant)',
          }}
        >
          No tracks in {title} yet.
        </div>
      ) : (
        <div className="space-y-2">
          {list.map((song) => (
            <SongListItem
              key={song.id}
              song={song}
              isCurrent={playbackState.currentSong?.id === song.id}
              isPlaying={playbackState.isPlaying}
              onPlay={() => playSong(song, list)}
              extraMenuActionLabel={playlist ? 'Remove from playlist' : undefined}
              onExtraMenuAction={
                playlist
                  ? () => {
                      void removeSongFromPlaylist(playlist.id, song.id);
                    }
                  : undefined
              }
            />
          ))}
        </div>
      )}

      {playlist && (
        <PlaylistNameDialog
          isOpen={showRename}
          originRect={renameOriginRect}
          title="Rename Playlist"
          initialName={playlist.name}
          confirmLabel="Rename"
          onDismiss={() => setShowRename(false)}
          onConfirm={(newName) => {
            void renamePlaylist(playlist.id, newName);
            setShowRename(false);
          }}
        />
      )}
    </div>
  );
};
