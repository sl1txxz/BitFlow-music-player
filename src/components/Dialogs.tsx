import React, { useEffect, useState } from 'react';
import { Check, Info, ListPlus, Plus, Tags, X } from 'lucide-react';
import {
  PlaylistSummary,
  SORT_ORDER_LABELS,
  SongEntity,
  SortOrder,
  formatDuration,
} from '../types/music';
import { AlbumArtwork } from './AlbumArtwork';
import { ExpandPopover, ExpandSurface } from './ExpandReveal';
import { OriginRect } from '../utils/expandTransition';

interface EditTrackMetadataDialogProps {
  isOpen?: boolean;
  originRect?: OriginRect | null;
  song: SongEntity;
  onDismiss: () => void;
  onSave: (title: string, artist: string, album: string, refetchLyrics: boolean) => void;
}

export const EditTrackMetadataDialog: React.FC<EditTrackMetadataDialogProps> = ({
  isOpen = true,
  originRect = null,
  song,
  onDismiss,
  onSave,
}) => {
  const [title, setTitle] = useState(song.title);
  const [artist, setArtist] = useState(song.artist);
  const [album, setAlbum] = useState(song.album);
  const [refetchLyrics, setRefetchLyrics] = useState(true);

  useEffect(() => {
    if (!isOpen) return;
    setTitle(song.title);
    setArtist(song.artist);
    setAlbum(song.album);
    setRefetchLyrics(true);
  }, [isOpen, song.album, song.artist, song.title]);

  return (
    <ExpandSurface
      isOpen={isOpen}
      originRect={originRect}
      kind="dialog"
      onDismiss={onDismiss}
      backdropClassName="bg-black/60 backdrop-blur-sm"
      containerClassName="fixed inset-0 flex items-center justify-center p-4"
      panelClassName="w-full max-w-md rounded-[28px] p-5 border shadow-2xl space-y-4"
      panelStyle={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      ariaLabel="Search or Edit Track Info"
    >
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <Tags size={20} style={{ color: 'var(--ex-primary)' }} />
            <h2 className="text-[18px] font-bold tracking-tight">Search / Edit Track Info</h2>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close"
            className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={18} />
          </button>
        </div>

        <p className="text-[12px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
          Update song title, artist, or album tags to fix lyrics matching and library organization.
        </p>

        <div className="space-y-3">
          <label className="block space-y-1">
            <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
              Song Title
            </span>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full h-11 px-3.5 rounded-2xl border bg-transparent text-[14px] outline-none focus:ring-2"
              style={{
                borderColor: 'var(--ex-outline-variant)',
                backgroundColor: 'var(--ex-surface-low)',
              }}
            />
          </label>

          <label className="block space-y-1">
            <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
              Artist
            </span>
            <input
              type="text"
              value={artist}
              onChange={(e) => setArtist(e.target.value)}
              className="w-full h-11 px-3.5 rounded-2xl border bg-transparent text-[14px] outline-none focus:ring-2"
              style={{
                borderColor: 'var(--ex-outline-variant)',
                backgroundColor: 'var(--ex-surface-low)',
              }}
            />
          </label>

          <label className="block space-y-1">
            <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
              Album
            </span>
            <input
              type="text"
              value={album}
              onChange={(e) => setAlbum(e.target.value)}
              className="w-full h-11 px-3.5 rounded-2xl border bg-transparent text-[14px] outline-none focus:ring-2"
              style={{
                borderColor: 'var(--ex-outline-variant)',
                backgroundColor: 'var(--ex-surface-low)',
              }}
            />
          </label>

          <label className="flex items-center gap-2.5 pt-1 cursor-pointer select-none">
            <input
              type="checkbox"
              checked={refetchLyrics}
              onChange={(e) => setRefetchLyrics(e.target.checked)}
              className="w-4 h-4 accent-[var(--ex-primary)]"
            />
            <span className="text-[13px]">Re-fetch lyrics with updated tags</span>
          </label>
        </div>

        <div className="flex items-center justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onDismiss}
            className="h-10 px-4 rounded-2xl text-[13px] font-semibold hover:bg-white/10 cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="button"
            disabled={!title.trim()}
            onClick={() => onSave(title, artist, album, refetchLyrics)}
            style={{
              backgroundColor: 'var(--ex-primary)',
              color: 'var(--ex-on-primary)',
            }}
            className="h-10 px-5 rounded-2xl text-[13px] font-bold disabled:opacity-40 whitespace-nowrap cursor-pointer"
          >
            Save & Search
          </button>
        </div>
    </ExpandSurface>
  );
};

interface AddToPlaylistDialogProps {
  isOpen?: boolean;
  originRect?: OriginRect | null;
  song: SongEntity;
  playlists: PlaylistSummary[];
  onDismiss: () => void;
  onSelectPlaylist: (playlist: PlaylistSummary) => void;
  onCreateAndAdd: (name: string) => void;
}

export const AddToPlaylistDialog: React.FC<AddToPlaylistDialogProps> = ({
  isOpen = true,
  originRect = null,
  song,
  playlists,
  onDismiss,
  onSelectPlaylist,
  onCreateAndAdd,
}) => {
  const [newName, setNewName] = useState('');

  useEffect(() => {
    if (isOpen) setNewName('');
  }, [isOpen]);

  return (
    <ExpandSurface
      isOpen={isOpen}
      originRect={originRect}
      kind="dialog"
      onDismiss={onDismiss}
      backdropClassName="bg-black/60 backdrop-blur-sm"
      containerClassName="fixed inset-0 flex items-center justify-center p-4"
      panelClassName="w-full max-w-md rounded-[28px] p-5 border shadow-2xl space-y-4"
      panelStyle={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      ariaLabel="Add to Playlist"
    >
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <ListPlus size={20} style={{ color: 'var(--ex-primary)' }} />
            <div className="min-w-0">
              <h2 className="text-[17px] font-bold tracking-tight">Add to Playlist</h2>
              <p className="text-[12px] truncate" style={{ color: 'var(--ex-on-surface-variant)' }}>
                {song.title}
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close"
            className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={18} />
          </button>
        </div>

        <div className="max-h-52 overflow-y-auto space-y-1.5 pr-1">
          {playlists.length === 0 ? (
            <p className="text-[13px] py-3 text-center" style={{ color: 'var(--ex-on-surface-variant)' }}>
              No playlists yet. Create one below.
            </p>
          ) : (
            playlists.map((pl) => (
              <button
                key={pl.id}
                type="button"
                onClick={() => onSelectPlaylist(pl)}
                className="w-full p-2.5 rounded-2xl flex items-center gap-3 hover:brightness-110 transition-all text-left cursor-pointer"
                style={{ backgroundColor: 'var(--ex-surface-high)' }}
              >
                <AlbumArtwork artUri={pl.artUri} title={pl.name} sizeClassName="w-10 h-10" iconSize={16} />
                <div className="flex-1 min-w-0">
                  <div className="text-[14px] font-semibold truncate">{pl.name}</div>
                  <div className="text-[12px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
                    {pl.songCount} {pl.songCount === 1 ? 'track' : 'tracks'}
                  </div>
                </div>
              </button>
            ))
          )}
        </div>

        <div className="pt-2 border-t space-y-2.5" style={{ borderColor: 'var(--ex-outline-variant)' }}>
          <input
            type="text"
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="Or new playlist name"
            className="w-full h-11 px-3.5 rounded-2xl border text-[14px] outline-none"
            style={{
              borderColor: 'var(--ex-outline-variant)',
              backgroundColor: 'var(--ex-surface-low)',
            }}
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={onDismiss}
              className="h-10 px-4 rounded-2xl text-[13px] font-semibold hover:bg-white/10 cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="button"
              disabled={!newName.trim()}
              onClick={() => onCreateAndAdd(newName.trim())}
              style={{
                backgroundColor: 'var(--ex-primary)',
                color: 'var(--ex-on-primary)',
              }}
              className="h-10 px-4 rounded-2xl text-[13px] font-bold flex items-center gap-1.5 disabled:opacity-40 whitespace-nowrap cursor-pointer"
            >
              <Plus size={15} />
              <span>Create & Add</span>
            </button>
          </div>
        </div>
    </ExpandSurface>
  );
};

interface PlaylistNameDialogProps {
  isOpen?: boolean;
  originRect?: OriginRect | null;
  title: string;
  initialName?: string;
  confirmLabel?: string;
  onDismiss: () => void;
  onConfirm: (name: string) => void;
}

export const PlaylistNameDialog: React.FC<PlaylistNameDialogProps> = ({
  isOpen = true,
  originRect = null,
  title,
  initialName = '',
  confirmLabel = 'Save',
  onDismiss,
  onConfirm,
}) => {
  const [name, setName] = useState(initialName);

  useEffect(() => {
    if (isOpen) setName(initialName);
  }, [initialName, isOpen]);

  return (
    <ExpandSurface
      isOpen={isOpen}
      originRect={originRect}
      kind="dialog"
      onDismiss={onDismiss}
      backdropClassName="bg-black/60 backdrop-blur-sm"
      containerClassName="fixed inset-0 flex items-center justify-center p-4"
      panelClassName="w-full max-w-sm rounded-[28px] p-5 border shadow-2xl space-y-4"
      panelStyle={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      ariaLabel={title}
      testId="playlist-name-dialog"
    >
        <h2 className="text-[18px] font-bold tracking-tight">{title}</h2>
        <input
          type="text"
          autoFocus
          value={name}
          onChange={(e) => setName(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter' && name.trim()) onConfirm(name.trim());
          }}
          placeholder="Playlist name"
          className="w-full h-11 px-3.5 rounded-2xl border text-[14px] outline-none"
          style={{
            borderColor: 'var(--ex-outline-variant)',
            backgroundColor: 'var(--ex-surface-low)',
          }}
        />
        <div className="flex justify-end gap-2">
          <button
            type="button"
            onClick={onDismiss}
            className="h-10 px-4 rounded-2xl text-[13px] font-semibold hover:bg-white/10 cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="button"
            disabled={!name.trim()}
            onClick={() => onConfirm(name.trim())}
            style={{
              backgroundColor: 'var(--ex-primary)',
              color: 'var(--ex-on-primary)',
            }}
            className="h-10 px-5 rounded-2xl text-[13px] font-bold disabled:opacity-40 whitespace-nowrap cursor-pointer"
          >
            {confirmLabel}
          </button>
        </div>
    </ExpandSurface>
  );
};

interface SongDetailsDialogProps {
  isOpen?: boolean;
  originRect?: OriginRect | null;
  song: SongEntity;
  onDismiss: () => void;
}

export const SongDetailsDialog: React.FC<SongDetailsDialogProps> = ({
  isOpen = true,
  originRect = null,
  song,
  onDismiss,
}) => {
  const sizeMb = (song.sizeBytes / (1024 * 1024)).toFixed(2);
  const rows: Array<[string, string]> = [
    ['Title', song.title],
    ['Artist', song.artist],
    ['Album', song.album],
    ['Album artist', song.albumArtist || song.artist],
    ['Composer', song.composer || '—'],
    ['Year', song.year > 0 ? String(song.year) : '—'],
    ['Duration', formatDuration(song.durationMs)],
    ['Folder', song.folderName || 'Music'],
    ['Format', song.mimeType || 'audio/*'],
    ['File size', `${sizeMb} MB`],
  ];

  return (
    <ExpandSurface
      isOpen={isOpen}
      originRect={originRect}
      kind="dialog"
      onDismiss={onDismiss}
      backdropClassName="bg-black/60 backdrop-blur-sm"
      containerClassName="fixed inset-0 flex items-center justify-center p-4"
      panelClassName="w-full max-w-md rounded-[28px] p-5 border shadow-2xl space-y-4"
      panelStyle={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      ariaLabel="Track Info"
    >
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Info size={19} style={{ color: 'var(--ex-primary)' }} />
            <h2 className="text-[18px] font-bold">Track Info</h2>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close"
            className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={18} />
          </button>
        </div>

        <div className="space-y-2 text-[13px]">
          {rows.map(([label, value]) => (
            <div
              key={label}
              className="flex items-start justify-between gap-4 py-1.5 border-b last:border-b-0"
              style={{ borderColor: 'var(--ex-outline-variant)' }}
            >
              <span className="shrink-0 font-medium" style={{ color: 'var(--ex-on-surface-variant)' }}>
                {label}
              </span>
              <span className="text-right font-semibold break-words min-w-0 tabular-nums">
                {value}
              </span>
            </div>
          ))}
        </div>
    </ExpandSurface>
  );
};

interface SortOrderDropdownMenuProps {
  isOpen?: boolean;
  currentSort: SortOrder;
  onSelect: (order: SortOrder) => void;
  onClose: () => void;
}

export const SortOrderDropdownMenu: React.FC<SortOrderDropdownMenuProps> = ({
  isOpen = true,
  currentSort,
  onSelect,
  onClose,
}) => {
  return (
    <ExpandPopover
      isOpen={isOpen}
      originClassName="origin-top-right"
      className="absolute right-0 top-12 z-40 w-56 rounded-[22px] p-1.5 border shadow-2xl"
      style={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      testId="sort-order-menu"
    >
      <div
        className="px-3 py-1.5 text-[11px] font-bold uppercase tracking-wider"
        style={{ color: 'var(--ex-on-surface-variant)' }}
      >
        Sort order
      </div>
      {(Object.values(SortOrder) as SortOrder[]).map((order) => {
        const selected = order === currentSort;
        return (
          <button
            key={order}
            type="button"
            onClick={() => {
              onSelect(order);
              onClose();
            }}
            className="w-full px-3 py-2 rounded-xl flex items-center justify-between text-[13px] font-medium hover:bg-white/10 transition-colors cursor-pointer"
            style={{
              backgroundColor: selected ? 'var(--ex-primary-container)' : 'transparent',
              color: selected ? 'var(--ex-on-primary-container)' : 'var(--ex-on-surface)',
            }}
          >
            <span>{SORT_ORDER_LABELS[order]}</span>
            {selected && <Check size={15} />}
          </button>
        );
      })}
    </ExpandPopover>
  );
};
