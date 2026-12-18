import React, { useRef } from 'react';
import {
  Download,
  FileAudio,
  FolderPlus,
  RefreshCw,
  RotateCcw,
  Trash2,
  Upload,
  X,
} from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import {
  AppThemeMode,
  BUTTON_ORDER_LABELS,
  CONTROLS_ALIGNMENT_LABELS,
  CONTROLS_PLACEMENT_LABELS,
  LYRICS_PLACEMENT_LABELS,
  LYRICS_SOURCE_LABELS,
  LyricsSource,
  NOW_PLAYING_LOOK_LABELS,
  NowPlayingButtonOrder,
  NowPlayingControlsAlignment,
  NowPlayingControlsPlacement,
  NowPlayingLook,
  NowPlayingLyricsPlacement,
  THEME_MODE_LABELS,
} from '../types/music';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';

import { ExpandSurface } from '../components/ExpandReveal';
import { OriginRect } from '../utils/expandTransition';

interface EchoXSettingsSheetProps {
  isOpen: boolean;
  originRect?: OriginRect | null;
  onClose: () => void;
}

export const EchoXSettingsSheet: React.FC<EchoXSettingsSheetProps> = ({
  isOpen,
  originRect = null,
  onClose,
}) => {
  const {
    prefs,
    cachedLyricsCount,
    isSyncing,
    setThemeMode,
    setAlbumArtTheme,
    setNowPlayingLook,
    setAlbumArtScale,
    setControlsPlacement,
    setControlsAlignment,
    setButtonOrder,
    setControlsAlpha,
    setLyricsPlacement,
    setLyricsAlignment,
    resetNowPlayingCustomization,
    setPreferredLyricsSource,
    setAutoFetchLyrics,
    clearAllOfflineLyrics,
    syncDeviceMusic,
    requestFolderPicker,
    requestFilePicker,
    exportSettingsBackup,
    importSettingsBackup,
  } = useEchoX();

  const restoreInputRef = useRef<HTMLInputElement | null>(null);

  return (
    <ExpandSurface
      isOpen={isOpen}
      originRect={originRect}
      kind="sheet"
      onDismiss={onClose}
      backdropClassName="bg-black/65 backdrop-blur-sm"
      containerClassName="fixed inset-0 flex items-end sm:items-center justify-center p-0 sm:p-4"
      panelClassName="w-full max-w-xl max-h-[90dvh] rounded-t-[30px] sm:rounded-[30px] border shadow-2xl flex flex-col overflow-hidden"
      panelStyle={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
        color: 'var(--ex-on-surface)',
      }}
      ariaLabel="EchoX Settings"
      testId="settings-sheet"
    >
        {/* Material 3 Drag Handle (mobile) */}
        <div className="sm:hidden flex justify-center pt-2.5 pb-1 shrink-0" aria-hidden="true">
          <div className="w-10 h-1 rounded-full bg-white/25" />
        </div>

        {/* Header */}
        <div
          className="px-5 py-3.5 sm:py-4 border-b flex items-center justify-between shrink-0"
          style={{ borderColor: 'var(--ex-outline-variant)' }}
        >
          <div>
            <h2 className="text-[20px] font-extrabold tracking-tight">EchoX Settings</h2>
            <p className="text-[12px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
              Theme, Now Playing layout, library & lyrics backup
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close Settings"
            className="w-9 h-9 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={19} />
          </button>
        </div>

        {/* Scrollable Content */}
        <div className="overflow-y-auto p-5 pb-[max(env(safe-area-inset-bottom),24px)] space-y-6 text-[13px]">
          {/* Appearance */}
          <section className="space-y-3">
            <h3 className="text-[14px] font-extrabold uppercase tracking-wider" style={{ color: 'var(--ex-primary)' }}>
              Appearance
            </h3>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Theme
              </span>
              <ExpressiveConnectedButtonGroup<AppThemeMode>
                compact
                selectedValue={prefs.themeMode}
                onSelect={setThemeMode}
                options={[
                  { label: THEME_MODE_LABELS[AppThemeMode.DARK], value: AppThemeMode.DARK },
                  { label: THEME_MODE_LABELS[AppThemeMode.LIGHT], value: AppThemeMode.LIGHT },
                  { label: THEME_MODE_LABELS[AppThemeMode.SYSTEM], value: AppThemeMode.SYSTEM },
                ]}
              />
            </div>

            <label
              className="flex items-center justify-between gap-3 p-3.5 rounded-2xl cursor-pointer"
              style={{ backgroundColor: 'var(--ex-surface-low)' }}
            >
              <div>
                <div className="font-bold">Album Art Theme</div>
                <div className="text-[12px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
                  Tint the entire app palette from the active song cover art
                </div>
              </div>
              <input
                type="checkbox"
                checked={prefs.albumArtTheme}
                onChange={(e) => setAlbumArtTheme(e.target.checked)}
                className="w-5 h-5 accent-[var(--ex-primary)] shrink-0"
              />
            </label>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Now Playing Look
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingLook>
                compact
                selectedValue={prefs.nowPlayingLook}
                onSelect={setNowPlayingLook}
                options={[
                  { label: NOW_PLAYING_LOOK_LABELS[NowPlayingLook.DEFAULT], value: NowPlayingLook.DEFAULT },
                  { label: NOW_PLAYING_LOOK_LABELS[NowPlayingLook.EXPRESSIVE], value: NowPlayingLook.EXPRESSIVE },
                  {
                    label: NOW_PLAYING_LOOK_LABELS[NowPlayingLook.EXPRESSIVE_PLUS],
                    value: NowPlayingLook.EXPRESSIVE_PLUS,
                  },
                ]}
              />
            </div>
          </section>

          {/* Now Playing Layout */}
          <section className="space-y-3 pt-2 border-t" style={{ borderColor: 'var(--ex-outline-variant)' }}>
            <div className="flex items-center justify-between">
              <h3 className="text-[14px] font-extrabold uppercase tracking-wider" style={{ color: 'var(--ex-primary)' }}>
                Now Playing Layout
              </h3>
              <button
                type="button"
                onClick={resetNowPlayingCustomization}
                className="text-[12px] font-semibold flex items-center gap-1 hover:underline cursor-pointer"
                style={{ color: 'var(--ex-primary)' }}
              >
                <RotateCcw size={13} /> Reset
              </button>
            </div>

            <div className="space-y-1">
              <div className="flex justify-between">
                <span className="font-semibold">Album Art Size</span>
                <span className="font-bold tabular-nums">{Math.round(prefs.albumArtScale * 100)}%</span>
              </div>
              <input
                type="range"
                min={0.55}
                max={1.15}
                step={0.05}
                value={prefs.albumArtScale}
                onChange={(e) => setAlbumArtScale(parseFloat(e.target.value))}
                className="w-full accent-[var(--ex-primary)]"
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Controls Position
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsPlacement>
                compact
                selectedValue={prefs.controlsPlacement}
                onSelect={setControlsPlacement}
                options={[
                  {
                    label: CONTROLS_PLACEMENT_LABELS[NowPlayingControlsPlacement.BELOW_SEEK_BAR],
                    value: NowPlayingControlsPlacement.BELOW_SEEK_BAR,
                  },
                  {
                    label: CONTROLS_PLACEMENT_LABELS[NowPlayingControlsPlacement.ABOVE_SEEK_BAR],
                    value: NowPlayingControlsPlacement.ABOVE_SEEK_BAR,
                  },
                ]}
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Controls Alignment
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsAlignment>
                compact
                selectedValue={prefs.controlsAlignment}
                onSelect={setControlsAlignment}
                options={[
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.LEFT],
                    value: NowPlayingControlsAlignment.LEFT,
                  },
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.CENTER],
                    value: NowPlayingControlsAlignment.CENTER,
                  },
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.RIGHT],
                    value: NowPlayingControlsAlignment.RIGHT,
                  },
                ]}
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Button Order
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingButtonOrder>
                compact
                selectedValue={prefs.buttonOrder}
                onSelect={setButtonOrder}
                options={[
                  {
                    label: BUTTON_ORDER_LABELS[NowPlayingButtonOrder.PREV_PLAY_NEXT],
                    value: NowPlayingButtonOrder.PREV_PLAY_NEXT,
                  },
                  {
                    label: BUTTON_ORDER_LABELS[NowPlayingButtonOrder.PLAY_PREV_NEXT],
                    value: NowPlayingButtonOrder.PLAY_PREV_NEXT,
                  },
                  {
                    label: BUTTON_ORDER_LABELS[NowPlayingButtonOrder.NEXT_PLAY_PREV],
                    value: NowPlayingButtonOrder.NEXT_PLAY_PREV,
                  },
                ]}
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Lyrics Preview Position
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingLyricsPlacement>
                compact
                selectedValue={prefs.lyricsPlacement}
                onSelect={setLyricsPlacement}
                options={[
                  {
                    label: LYRICS_PLACEMENT_LABELS[NowPlayingLyricsPlacement.ABOVE_SEEK_BAR],
                    value: NowPlayingLyricsPlacement.ABOVE_SEEK_BAR,
                  },
                  {
                    label: LYRICS_PLACEMENT_LABELS[NowPlayingLyricsPlacement.BELOW_SEEK_BAR],
                    value: NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
                  },
                  {
                    label: LYRICS_PLACEMENT_LABELS[NowPlayingLyricsPlacement.BELOW_CONTROLS],
                    value: NowPlayingLyricsPlacement.BELOW_CONTROLS,
                  },
                ]}
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-[12px] font-semibold" style={{ color: 'var(--ex-on-surface-variant)' }}>
                Lyrics Preview Alignment
              </span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsAlignment>
                compact
                selectedValue={prefs.lyricsAlignment}
                onSelect={setLyricsAlignment}
                options={[
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.LEFT],
                    value: NowPlayingControlsAlignment.LEFT,
                  },
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.CENTER],
                    value: NowPlayingControlsAlignment.CENTER,
                  },
                  {
                    label: CONTROLS_ALIGNMENT_LABELS[NowPlayingControlsAlignment.RIGHT],
                    value: NowPlayingControlsAlignment.RIGHT,
                  },
                ]}
              />
            </div>

            <div className="space-y-1">
              <div className="flex justify-between">
                <span className="font-semibold">Button Transparency</span>
                <span className="font-bold tabular-nums">
                  {Math.round((1 - prefs.controlsAlpha) * 100)}%
                </span>
              </div>
              <input
                type="range"
                min={0.15}
                max={1.0}
                step={0.05}
                value={prefs.controlsAlpha}
                onChange={(e) => setControlsAlpha(parseFloat(e.target.value))}
                className="w-full accent-[var(--ex-primary)]"
              />
            </div>
          </section>

          {/* Music Library */}
          <section className="space-y-3 pt-2 border-t" style={{ borderColor: 'var(--ex-outline-variant)' }}>
            <h3 className="text-[14px] font-extrabold uppercase tracking-wider" style={{ color: 'var(--ex-primary)' }}>
              Music Library
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
              <button
                type="button"
                onClick={() => void syncDeviceMusic()}
                disabled={isSyncing}
                style={{
                  backgroundColor: 'var(--ex-primary-container)',
                  color: 'var(--ex-on-primary-container)',
                }}
                className="h-10 px-3 rounded-2xl font-bold flex items-center justify-center gap-1.5 whitespace-nowrap cursor-pointer"
              >
                <RefreshCw size={15} className={isSyncing ? 'animate-spin' : ''} />
                <span>Sync Library</span>
              </button>
              <button
                type="button"
                onClick={() => void requestFolderPicker()}
                style={{ backgroundColor: 'var(--ex-surface-high)' }}
                className="h-10 px-3 rounded-2xl font-semibold flex items-center justify-center gap-1.5 whitespace-nowrap cursor-pointer"
              >
                <FolderPlus size={15} />
                <span>Import folder</span>
              </button>
              <button
                type="button"
                onClick={requestFilePicker}
                style={{ backgroundColor: 'var(--ex-surface-high)' }}
                className="h-10 px-3 rounded-2xl font-semibold flex items-center justify-center gap-1.5 whitespace-nowrap cursor-pointer"
              >
                <FileAudio size={15} />
                <span>Import files</span>
              </button>
            </div>
          </section>

          {/* Lyrics */}
          <section className="space-y-3 pt-2 border-t" style={{ borderColor: 'var(--ex-outline-variant)' }}>
            <h3 className="text-[14px] font-extrabold uppercase tracking-wider" style={{ color: 'var(--ex-primary)' }}>
              Lyrics
            </h3>

            <label
              className="flex items-center justify-between gap-3 p-3.5 rounded-2xl cursor-pointer"
              style={{ backgroundColor: 'var(--ex-surface-low)' }}
            >
              <div>
                <div className="font-bold">Auto-fetch lyrics on playback</div>
                <div className="text-[12px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
                  Automatically pull & cache lyrics when playing a new track
                </div>
              </div>
              <input
                type="checkbox"
                checked={prefs.autoFetchLyrics}
                onChange={(e) => setAutoFetchLyrics(e.target.checked)}
                className="w-5 h-5 accent-[var(--ex-primary)] shrink-0"
              />
            </label>

            <div className="flex flex-wrap gap-1.5">
              {(Object.values(LyricsSource) as LyricsSource[]).map((src) => {
                const selected = prefs.preferredLyricsSource === src;
                return (
                  <button
                    key={src}
                    type="button"
                    onClick={() => setPreferredLyricsSource(src)}
                    style={{
                      backgroundColor: selected ? 'var(--ex-primary)' : 'var(--ex-surface-low)',
                      color: selected ? 'var(--ex-on-primary)' : 'var(--ex-on-surface)',
                    }}
                    className="px-3 py-1.5 rounded-full text-[12px] font-semibold whitespace-nowrap cursor-pointer"
                  >
                    {LYRICS_SOURCE_LABELS[src]}
                  </button>
                );
              })}
            </div>

            <div
              className="p-3.5 rounded-2xl flex items-center justify-between gap-3"
              style={{ backgroundColor: 'var(--ex-surface-low)' }}
            >
              <span className="font-medium tabular-nums">
                {cachedLyricsCount} cached {cachedLyricsCount === 1 ? 'lyric' : 'lyrics'}
              </span>
              <button
                type="button"
                onClick={clearAllOfflineLyrics}
                className="h-9 px-3.5 rounded-xl text-[12px] font-bold flex items-center gap-1.5 hover:brightness-110 cursor-pointer"
                style={{
                  backgroundColor: 'var(--ex-primary-container)',
                  color: 'var(--ex-on-primary-container)',
                }}
              >
                <Trash2 size={14} />
                <span>Clear cache</span>
              </button>
            </div>
          </section>

          {/* Backup & Restore */}
          <section className="space-y-3 pt-2 border-t" style={{ borderColor: 'var(--ex-outline-variant)' }}>
            <h3 className="text-[14px] font-extrabold uppercase tracking-wider" style={{ color: 'var(--ex-primary)' }}>
              Backup & Restore
            </h3>
            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={exportSettingsBackup}
                style={{
                  backgroundColor: 'var(--ex-primary-container)',
                  color: 'var(--ex-on-primary-container)',
                }}
                className="h-11 rounded-2xl font-bold flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
              >
                <Download size={16} />
                <span>Backup</span>
              </button>
              <button
                type="button"
                onClick={() => restoreInputRef.current?.click()}
                style={{ backgroundColor: 'var(--ex-surface-high)' }}
                className="h-11 rounded-2xl font-bold flex items-center justify-center gap-2 whitespace-nowrap cursor-pointer"
              >
                <Upload size={16} />
                <span>Restore</span>
              </button>
            </div>
            <input
              ref={restoreInputRef}
              type="file"
              accept="application/json,.json"
              className="hidden"
              onChange={(e) => {
                const f = e.target.files?.[0];
                if (f) void importSettingsBackup(f);
                e.currentTarget.value = '';
              }}
            />
          </section>
        </div>
    </ExpandSurface>
  );
};
