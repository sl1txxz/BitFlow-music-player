import React, { useEffect, useRef, useState } from 'react';
import {
  Heart,
  Info,
  ListEnd,
  ListPlus,
  MoreVertical,
  Play,
  Tags,
  Trash2,
} from 'lucide-react';
import { SongEntity, formatDuration } from '../types/music';
import { useEchoX } from '../context/EchoXContext';
import { AlbumArtwork } from './AlbumArtwork';
import {
  AddToPlaylistDialog,
  EditTrackMetadataDialog,
  SongDetailsDialog,
} from './Dialogs';
import { ExpandPopover } from './ExpandReveal';
import { OriginRect, captureOriginRect } from '../utils/expandTransition';

interface SongListItemProps {
  song: SongEntity;
  isCurrent: boolean;
  isPlaying: boolean;
  onPlay: () => void;
  extraMenuActionLabel?: string;
  onExtraMenuAction?: () => void;
}

export const SongListItem: React.FC<SongListItemProps> = ({
  song,
  isCurrent,
  isPlaying,
  onPlay,
  extraMenuActionLabel,
  onExtraMenuAction,
}) => {
  const {
    playlists,
    playNext,
    addToQueue,
    toggleFavorite,
    addSongToPlaylist,
    createPlaylist,
    editTrackMetadata,
    captureLaunchOrigin,
  } = useEchoX();

  const [menuOpen, setMenuOpen] = useState(false);
  const [showPlaylistDialog, setShowPlaylistDialog] = useState(false);
  const [showEditDialog, setShowEditDialog] = useState(false);
  const [showInfoDialog, setShowInfoDialog] = useState(false);
  const [dialogOriginRect, setDialogOriginRect] = useState<OriginRect | null>(null);
  const menuWrapRef = useRef<HTMLDivElement | null>(null);
  const rowRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!menuOpen) return;
    const onDocClick = (e: MouseEvent) => {
      if (menuWrapRef.current && !menuWrapRef.current.contains(e.target as Node)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onDocClick);
    return () => document.removeEventListener('mousedown', onDocClick);
  }, [menuOpen]);

  return (
    <>
      <div
        ref={rowRef}
        data-song-row="true"
        style={{
          backgroundColor: isCurrent ? 'var(--ex-secondary-container)' : 'var(--ex-song-card-bg)',
          transition:
            'transform 260ms cubic-bezier(0.34, 1.45, 0.64, 1), background-color 200ms ease, filter 180ms ease',
        }}
        className="group relative w-full rounded-[20px] px-3 py-2.5 flex items-center gap-3 select-none hover:brightness-105 hover:scale-[1.007] active:scale-[0.975]"
      >
        <button
          type="button"
          onClick={() => {
            captureLaunchOrigin(rowRef.current);
            onPlay();
          }}
          className="flex-1 min-w-0 flex items-center gap-3 text-left cursor-pointer"
        >
          <div data-song-art="true" className="relative shrink-0 overflow-hidden rounded-[14px]">
            <AlbumArtwork
              artUri={song.artUri}
              title={song.title}
              size={180}
              albumId={song.albumId}
              songId={song.mediaStoreId}
              filePath={song.filePath}
              sizeClassName="w-12 h-12"
              roundedClassName="rounded-[14px]"
              iconSize={20}
              className="transition-transform duration-300 group-hover:scale-105"
            />
            {isCurrent && (
              <div className="absolute inset-0 rounded-[14px] bg-black/45 flex items-center justify-center">
                {isPlaying ? (
                  <div className="flex items-end gap-[2.5px] h-4">
                    <span className="w-[3px] rounded-full bg-[var(--ex-primary)] animate-[pulse_0.8s_ease-in-out_infinite] h-3" />
                    <span className="w-[3px] rounded-full bg-[var(--ex-primary)] animate-[pulse_0.6s_ease-in-out_infinite] h-4" />
                    <span className="w-[3px] rounded-full bg-[var(--ex-primary)] animate-[pulse_0.9s_ease-in-out_infinite] h-2.5" />
                  </div>
                ) : (
                  <Play size={16} fill="currentColor" className="text-[var(--ex-primary)] ml-0.5" />
                )}
              </div>
            )}
          </div>

          <div className="flex-1 min-w-0">
            <div
              className="text-[14px] font-bold truncate leading-snug"
              style={{
                color: isCurrent
                  ? 'var(--ex-primary)'
                  : 'var(--ex-on-surface)',
              }}
            >
              {song.title}
            </div>
            <div
              className="text-[12px] truncate mt-0.5"
              style={{ color: 'var(--ex-on-surface-variant)' }}
            >
              {song.artist} • {song.album}
            </div>
          </div>

          <span
            className="text-[12px] font-medium tabular-nums shrink-0 pr-1"
            style={{ color: 'var(--ex-on-surface-variant)' }}
          >
            {formatDuration(song.durationMs)}
          </span>
        </button>

        <div ref={menuWrapRef} className="relative shrink-0">
          <button
            type="button"
            aria-label={`More actions for ${song.title}`}
            onClick={(e) => {
              e.stopPropagation();
              setMenuOpen((v) => !v);
            }}
            style={{
              backgroundColor: 'var(--ex-song-card-more-bg)',
              color: 'var(--ex-on-surface-variant)',
            }}
            className="w-8 h-8 rounded-full flex items-center justify-center hover:brightness-110 transition-all cursor-pointer"
          >
            <MoreVertical size={16} />
          </button>

          <ExpandPopover
            isOpen={menuOpen}
            originClassName="origin-top-right"
            className="absolute right-0 top-9 z-40 w-56 rounded-[20px] p-1.5 border shadow-2xl text-[13px]"
            style={{
              backgroundColor: 'var(--ex-surface-container)',
              borderColor: 'var(--ex-outline-variant)',
              color: 'var(--ex-on-surface)',
            }}
            testId="song-more-menu"
          >
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                playNext(song);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <Play size={15} />
              <span>Play next</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                addToQueue(song);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <ListEnd size={15} />
              <span>Add to queue</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                toggleFavorite(song);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <Heart
                size={15}
                className={song.isFavorite ? 'text-[var(--ex-primary)]' : ''}
                fill={song.isFavorite ? 'currentColor' : 'none'}
              />
              <span>{song.isFavorite ? 'Remove favorite' : 'Add to favorites'}</span>
            </button>
            <button
              type="button"
              onClick={(e) => {
                setDialogOriginRect(captureOriginRect(e.currentTarget));
                setMenuOpen(false);
                setShowPlaylistDialog(true);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <ListPlus size={15} />
              <span>Add to playlist</span>
            </button>
            <button
              type="button"
              onClick={(e) => {
                setDialogOriginRect(captureOriginRect(e.currentTarget));
                setMenuOpen(false);
                setShowEditDialog(true);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <Tags size={15} />
              <span>Search / Edit Track Info</span>
            </button>
            {extraMenuActionLabel && onExtraMenuAction && (
              <button
                type="button"
                onClick={() => {
                  setMenuOpen(false);
                  onExtraMenuAction();
                }}
                className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left text-[var(--ex-primary)] cursor-pointer"
              >
                <Trash2 size={15} />
                <span>{extraMenuActionLabel}</span>
              </button>
            )}
            <button
              type="button"
              onClick={(e) => {
                setDialogOriginRect(captureOriginRect(e.currentTarget));
                setMenuOpen(false);
                setShowInfoDialog(true);
              }}
              className="w-full px-3 py-2 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
            >
              <Info size={15} />
              <span>Track info</span>
            </button>
          </ExpandPopover>
        </div>
      </div>

      <AddToPlaylistDialog
        isOpen={showPlaylistDialog}
        originRect={dialogOriginRect}
        song={song}
        playlists={playlists}
        onDismiss={() => setShowPlaylistDialog(false)}
        onSelectPlaylist={(pl) => {
          void addSongToPlaylist(pl.id, pl.name, song);
          setShowPlaylistDialog(false);
        }}
        onCreateAndAdd={(name) => {
          void createPlaylist(name, song.id);
          setShowPlaylistDialog(false);
        }}
      />

      <EditTrackMetadataDialog
        isOpen={showEditDialog}
        originRect={dialogOriginRect}
        song={song}
        onDismiss={() => setShowEditDialog(false)}
        onSave={(title, artist, album, refetch) => {
          editTrackMetadata(song.id, title, artist, album, refetch);
          setShowEditDialog(false);
        }}
      />

      <SongDetailsDialog
        isOpen={showInfoDialog}
        originRect={dialogOriginRect}
        song={song}
        onDismiss={() => setShowInfoDialog(false)}
      />
    </>
  );
};
