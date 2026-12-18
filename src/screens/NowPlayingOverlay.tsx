import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ChevronDown,
  FileText,
  Heart,
  ListMusic,
  MoreVertical,
  Pause,
  Play,
  Repeat,
  Repeat1,
  RotateCcw,
  Shuffle,
  SkipBack,
  SkipForward,
  SlidersHorizontal,
  Tags,
  X,
} from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import {
  BUTTON_ORDER_LABELS,
  CONTROLS_ALIGNMENT_LABELS,
  CONTROLS_PLACEMENT_LABELS,
  LYRICS_PLACEMENT_LABELS,
  NOW_PLAYING_LOOK_LABELS,
  NowPlayingButtonOrder,
  NowPlayingControlsAlignment,
  NowPlayingControlsPlacement,
  NowPlayingLook,
  NowPlayingLyricsPlacement,
  RepeatMode,
} from '../types/music';
import {
  AlbumArtPalette,
  NOW_PLAYING_COLORS,
  buildExpressiveNowPlayingPalette,
  extractAlbumArtPalette,
} from '../services/themePalette';
import { AlbumArtwork } from '../components/AlbumArtwork';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';
import {
  CurrentLyricPreviewStrip,
  SquigglySeekBar,
} from '../components/SquigglySeekBar';
import { EditTrackMetadataDialog } from '../components/Dialogs';
import { LyricsScreen } from './LyricsScreen';

interface NowPlayingOverlayProps {
  onCollapse: () => void;
}

type BlockKind = 'SEEK' | 'CONTROLS' | 'LYRICS';

function orderedNowPlayingBlocks(
  controlsPlacement: NowPlayingControlsPlacement,
  lyricsPlacement: NowPlayingLyricsPlacement
): BlockKind[] {
  const list: BlockKind[] = ['SEEK'];
  if (controlsPlacement === NowPlayingControlsPlacement.ABOVE_SEEK_BAR) {
    list.unshift('CONTROLS');
  } else {
    list.push('CONTROLS');
  }

  if (lyricsPlacement === NowPlayingLyricsPlacement.ABOVE_SEEK_BAR) {
    const idx = list.indexOf('SEEK');
    list.splice(idx, 0, 'LYRICS');
  } else if (lyricsPlacement === NowPlayingLyricsPlacement.BELOW_SEEK_BAR) {
    const idx = list.indexOf('SEEK');
    list.splice(idx + 1, 0, 'LYRICS');
  } else {
    const idx = list.indexOf('CONTROLS');
    list.splice(idx + 1, 0, 'LYRICS');
  }
  return list;
}

export const NowPlayingOverlay: React.FC<NowPlayingOverlayProps> = ({ onCollapse }) => {
  const {
    prefs,
    primaryHex,
    playbackState,
    lyricsState,
    togglePlayPause,
    skipNext,
    skipPrevious,
    seekTo,
    skipToQueueIndex,
    toggleShuffle,
    cycleRepeatMode,
    toggleFavorite,
    setNowPlayingLook,
    setPlaybackSpeed,
    setPlaybackPitch,
    resetAudioParameters,
    setAlbumArtScale,
    setControlsPlacement,
    setControlsAlignment,
    setButtonOrder,
    setControlsAlpha,
    setLyricsPlacement,
    setLyricsAlignment,
    resetNowPlayingCustomization,
    editTrackMetadata,
  } = useEchoX();

  const {
    currentSong,
    isPlaying,
    positionMs,
    durationMs,
    queue,
    currentIndex,
    shuffleEnabled,
    repeatMode,
    playbackSpeed,
    playbackPitch,
  } = playbackState;

  const [showLyrics, setShowLyrics] = useState(false);
  const [showQueueModal, setShowQueueModal] = useState(false);
  const [showCustomizeModal, setShowCustomizeModal] = useState(false);
  const [showMoreMenu, setShowMoreMenu] = useState(false);
  const [showEditDialog, setShowEditDialog] = useState(false);
  const [artPalette, setArtPalette] = useState<AlbumArtPalette | null>(null);

  const moreMenuRef = useRef<HTMLDivElement | null>(null);
  const artSwipeStartX = useRef<number | null>(null);
  const sheetSwipeStartY = useRef<number | null>(null);
  const [sheetDragY, setSheetDragY] = useState(0);

  useEffect(() => {
    let cancelled = false;
    if (currentSong?.artUri) {
      extractAlbumArtPalette(currentSong.artUri).then((p) => {
        if (!cancelled) setArtPalette(p);
      });
    } else {
      setArtPalette(null);
    }
    return () => {
      cancelled = true;
    };
  }, [currentSong?.artUri]);

  useEffect(() => {
    if (!showMoreMenu) return;
    const onDoc = (e: MouseEvent) => {
      if (moreMenuRef.current && !moreMenuRef.current.contains(e.target as Node)) {
        setShowMoreMenu(false);
      }
    };
    document.addEventListener('mousedown', onDoc);
    return () => document.removeEventListener('mousedown', onDoc);
  }, [showMoreMenu]);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (showLyrics) setShowLyrics(false);
        else if (showQueueModal) setShowQueueModal(false);
        else if (showCustomizeModal) setShowCustomizeModal(false);
        else onCollapse();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onCollapse, showCustomizeModal, showLyrics, showQueueModal]);

  const expressivePalette = useMemo(
    () => buildExpressiveNowPlayingPalette(artPalette, primaryHex),
    [artPalette, primaryHex]
  );

  if (!currentSong) return null;

  if (showLyrics) {
    return <LyricsScreen onBack={() => setShowLyrics(false)} />;
  }

  const isExpressivePlus = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE_PLUS;
  const isExpressive = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE;

  const blocks = orderedNowPlayingBlocks(prefs.controlsPlacement, prefs.lyricsPlacement);
  const alignmentJustify =
    prefs.controlsAlignment === NowPlayingControlsAlignment.LEFT
      ? 'justify-start'
      : prefs.controlsAlignment === NowPlayingControlsAlignment.RIGHT
      ? 'justify-end'
      : 'justify-center';

  const artSizePx = Math.round(256 * prefs.albumArtScale);

  const renderTransportButtons = (variant: 'DEFAULT' | 'EXPRESSIVE' | 'EXPRESSIVE_PLUS') => {
    const isPlus = variant === 'EXPRESSIVE_PLUS';
    const isExp = variant === 'EXPRESSIVE';

    const playBg = isPlus
      ? '#FFFFFF'
      : isExp
      ? expressivePalette.pillAccent
      : NOW_PLAYING_COLORS.playSurface;
    const playFg = isPlus
      ? '#000000'
      : isExp
      ? expressivePalette.onPillAccent
      : NOW_PLAYING_COLORS.playIcon;
    const secBg = isPlus
      ? 'rgba(255,255,255,0.16)'
      : isExp
      ? 'rgba(255,255,255,0.18)'
      : NOW_PLAYING_COLORS.controlSurface;
    const secFg = '#FFFFFF';

    const prevBtn = (
      <button
        key="prev"
        type="button"
        aria-label="Previous track"
        onClick={skipPrevious}
        style={{ backgroundColor: secBg, color: secFg, opacity: prefs.controlsAlpha }}
        className="w-14 h-14 rounded-full flex items-center justify-center hover:brightness-115 active:scale-95 transition-all cursor-pointer"
      >
        <SkipBack size={22} fill="currentColor" />
      </button>
    );

    const nextBtn = (
      <button
        key="next"
        type="button"
        aria-label="Next track"
        onClick={skipNext}
        style={{ backgroundColor: secBg, color: secFg, opacity: prefs.controlsAlpha }}
        className="w-14 h-14 rounded-full flex items-center justify-center hover:brightness-115 active:scale-95 transition-all cursor-pointer"
      >
        <SkipForward size={22} fill="currentColor" />
      </button>
    );

    const playBtn = isExp ? (
      <button
        key="play"
        type="button"
        aria-label={isPlaying ? 'Pause' : 'Play'}
        onClick={togglePlayPause}
        style={{ backgroundColor: playBg, color: playFg, opacity: prefs.controlsAlpha }}
        className="h-14 px-8 rounded-full font-extrabold text-[14px] tracking-wider flex items-center gap-2 hover:brightness-105 active:scale-95 transition-all shadow-lg cursor-pointer"
      >
        {isPlaying ? <Pause size={19} fill="currentColor" /> : <Play size={19} fill="currentColor" />}
        <span>{isPlaying ? 'PAUSE' : 'PLAY'}</span>
      </button>
    ) : (
      <button
        key="play"
        type="button"
        aria-label={isPlaying ? 'Pause' : 'Play'}
        onClick={togglePlayPause}
        style={{ backgroundColor: playBg, color: playFg, opacity: prefs.controlsAlpha }}
        className={`w-[74px] h-[64px] flex items-center justify-center hover:brightness-105 active:scale-95 transition-all shadow-lg cursor-pointer ${
          isPlaying ? 'rounded-[22px]' : 'rounded-full'
        }`}
      >
        {isPlaying ? (
          <Pause size={26} fill="currentColor" />
        ) : (
          <Play size={26} fill="currentColor" className="ml-0.5" />
        )}
      </button>
    );

    let ordered: React.ReactNode[];
    if (prefs.buttonOrder === NowPlayingButtonOrder.PLAY_PREV_NEXT) {
      ordered = [playBtn, prevBtn, nextBtn];
    } else if (prefs.buttonOrder === NowPlayingButtonOrder.NEXT_PLAY_PREV) {
      ordered = [nextBtn, playBtn, prevBtn];
    } else {
      ordered = [prevBtn, playBtn, nextBtn];
    }

    if (isPlus) {
      return (
        <div className="w-full flex items-center justify-between gap-2">
          <button
            type="button"
            aria-label="Toggle shuffle"
            onClick={toggleShuffle}
            className={`w-11 h-11 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
              shuffleEnabled ? 'bg-white text-black' : 'bg-white/15 text-white hover:bg-white/25'
            }`}
          >
            <Shuffle size={18} />
          </button>

          <div className={`flex items-center gap-3 ${alignmentJustify}`}>{ordered}</div>

          <button
            type="button"
            aria-label="Cycle repeat mode"
            onClick={cycleRepeatMode}
            className={`w-11 h-11 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
              repeatMode !== RepeatMode.OFF
                ? 'bg-white text-black'
                : 'bg-white/15 text-white hover:bg-white/25'
            }`}
          >
            {repeatMode === RepeatMode.ONE ? <Repeat1 size={18} /> : <Repeat size={18} />}
          </button>
        </div>
      );
    }

    return <div className={`w-full flex items-center gap-3.5 ${alignmentJustify}`}>{ordered}</div>;
  };

  const renderBottomDock = (variant: 'DEFAULT' | 'EXPRESSIVE') => {
    const isExp = variant === 'EXPRESSIVE';
    const dockBg = isExp ? expressivePalette.dockBg : NOW_PLAYING_COLORS.dockBackground;
    const inactiveBtn = isExp ? expressivePalette.dockInactiveBtn : NOW_PLAYING_COLORS.dockButton;
    const activeBg = isExp ? expressivePalette.pillAccent : NOW_PLAYING_COLORS.playSurface;
    const activeFg = isExp ? expressivePalette.onPillAccent : NOW_PLAYING_COLORS.playIcon;

    return (
      <div
        className="w-full rounded-[28px] p-2 flex items-center gap-2 border border-white/10"
        style={{ backgroundColor: dockBg }}
      >
        <button
          type="button"
          onClick={toggleShuffle}
          style={{
            backgroundColor: shuffleEnabled ? activeBg : inactiveBtn,
            color: shuffleEnabled ? activeFg : '#FFFFFF',
          }}
          className="flex-1 h-11 rounded-l-[22px] rounded-r-[10px] flex items-center justify-center gap-1.5 text-[12px] font-bold transition-all cursor-pointer"
        >
          <Shuffle size={16} />
          <span className="hidden xs:inline">Shuffle</span>
        </button>

        <button
          type="button"
          onClick={cycleRepeatMode}
          style={{
            backgroundColor: repeatMode !== RepeatMode.OFF ? activeBg : inactiveBtn,
            color: repeatMode !== RepeatMode.OFF ? activeFg : '#FFFFFF',
          }}
          className="flex-1 h-11 rounded-[10px] flex items-center justify-center gap-1.5 text-[12px] font-bold transition-all cursor-pointer"
        >
          {repeatMode === RepeatMode.ONE ? <Repeat1 size={16} /> : <Repeat size={16} />}
          <span className="hidden xs:inline">
            {repeatMode === RepeatMode.ONE ? 'One' : repeatMode === RepeatMode.ALL ? 'All' : 'Repeat'}
          </span>
        </button>

        <button
          type="button"
          onClick={() => toggleFavorite(currentSong)}
          style={{
            backgroundColor: currentSong.isFavorite ? activeBg : inactiveBtn,
            color: currentSong.isFavorite ? activeFg : '#FFFFFF',
          }}
          className="flex-1 h-11 rounded-l-[10px] rounded-r-[22px] flex items-center justify-center gap-1.5 text-[12px] font-bold transition-all cursor-pointer"
        >
          <Heart size={16} fill={currentSong.isFavorite ? 'currentColor' : 'none'} />
          <span className="hidden xs:inline">Love</span>
        </button>
      </div>
    );
  };

  const bgStyle: React.CSSProperties = isExpressivePlus
    ? { backgroundColor: '#000000' }
    : isExpressive
    ? {
        background: `linear-gradient(180deg, ${expressivePalette.bgTop} 0%, ${expressivePalette.bgBottom} 100%)`,
      }
    : {
        background: `linear-gradient(180deg, ${NOW_PLAYING_COLORS.berryBase} 0%, ${NOW_PLAYING_COLORS.berryDeep} 100%)`,
      };

  const seekActiveColor = isExpressivePlus
    ? '#FFFFFF'
    : isExpressive
    ? expressivePalette.seekActive
    : NOW_PLAYING_COLORS.playSurface;
  const seekInactiveColor = isExpressive
    ? expressivePalette.seekInactive
    : 'rgba(255,255,255,0.24)';

  return (
    <div
      className="fixed inset-0 z-50 flex flex-col text-white overflow-y-auto select-none transition-transform duration-150"
      style={{ ...bgStyle, transform: `translateY(${sheetDragY}px)` }}
    >
      {/* Background bleed artwork for Expressive+ */}
      {isExpressivePlus && (
        <div className="absolute inset-x-0 top-0 h-[58vh] pointer-events-none overflow-hidden">
          {currentSong.artUri ? (
            <img
              src={currentSong.artUri}
              alt={currentSong.title}
              className="w-full h-full object-cover"
              referrerPolicy="no-referrer"
            />
          ) : (
            <div
              className="w-full h-full"
              style={{
                background: 'linear-gradient(180deg, #E0D1D2 0%, #D2C1C3 60%, #000000 100%)',
              }}
            />
          )}
          <div
            className="absolute inset-0"
            style={{
              background:
                'linear-gradient(180deg, rgba(0,0,0,0.45) 0%, rgba(0,0,0,0.12) 32%, rgba(0,0,0,0.72) 76%, #000000 100%)',
            }}
          />
        </div>
      )}

      {/* Top Bar */}
      <header
        className="relative z-20 w-full max-w-2xl mx-auto px-4 pt-4 pb-2 flex items-center justify-between shrink-0"
        onPointerDown={(e) => {
          sheetSwipeStartY.current = e.clientY;
        }}
        onPointerMove={(e) => {
          if (sheetSwipeStartY.current === null) return;
          const dy = e.clientY - sheetSwipeStartY.current;
          if (dy > 0) setSheetDragY(Math.min(180, dy));
        }}
        onPointerUp={(e) => {
          if (sheetSwipeStartY.current === null) return;
          const dy = e.clientY - sheetSwipeStartY.current;
          sheetSwipeStartY.current = null;
          setSheetDragY(0);
          if (dy > 110) onCollapse();
        }}
      >
        <button
          type="button"
          onClick={onCollapse}
          aria-label="Collapse Now Playing"
          className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 flex items-center justify-center cursor-pointer"
        >
          <ChevronDown size={22} />
        </button>

        {!isExpressivePlus ? (
          <span className="text-[14px] font-bold tracking-wide text-white/90">
            Now Playing
          </span>
        ) : (
          <span />
        )}

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={() => setShowLyrics(true)}
            aria-label="Open Lyrics"
            className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 flex items-center justify-center cursor-pointer"
          >
            <FileText size={18} />
          </button>
          <button
            type="button"
            onClick={() => setShowQueueModal(true)}
            aria-label="Open Queue"
            className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 flex items-center justify-center cursor-pointer"
          >
            <ListMusic size={18} />
          </button>

          <div ref={moreMenuRef} className="relative">
            <button
              type="button"
              onClick={() => setShowMoreMenu((v) => !v)}
              aria-label="Player and Audio settings"
              className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 flex items-center justify-center cursor-pointer"
            >
              <MoreVertical size={18} />
            </button>

            {showMoreMenu && (
              <div
                className="absolute right-0 top-12 z-50 w-72 rounded-[24px] p-3.5 border border-white/15 shadow-2xl space-y-3 text-[13px]"
                style={{
                  backgroundColor: isExpressivePlus
                    ? '#18181A'
                    : isExpressive
                    ? expressivePalette.menuBg
                    : '#2D100F',
                }}
              >
                <div className="flex items-center justify-between">
                  <span className="font-bold text-[14px]">Player & Audio</span>
                  <button
                    type="button"
                    onClick={resetAudioParameters}
                    className="text-[11px] font-semibold text-[#F5DF9E] flex items-center gap-1 hover:underline cursor-pointer"
                  >
                    <RotateCcw size={12} /> Reset
                  </button>
                </div>

                <div className="space-y-1.5">
                  <span className="text-[11px] text-white/70 font-semibold">Player Look</span>
                  <ExpressiveConnectedButtonGroup<NowPlayingLook>
                    compact
                    selectedValue={prefs.nowPlayingLook}
                    onSelect={setNowPlayingLook}
                    selectedBg="#F5DF9E"
                    selectedFg="#3A1512"
                    unselectedBg="rgba(255,255,255,0.12)"
                    unselectedFg="#FFFFFF"
                    options={[
                      { label: 'Default', value: NowPlayingLook.DEFAULT },
                      { label: 'Expressive', value: NowPlayingLook.EXPRESSIVE },
                      { label: 'Expressive+', value: NowPlayingLook.EXPRESSIVE_PLUS },
                    ]}
                  />
                </div>

                <button
                  type="button"
                  onClick={() => {
                    setShowMoreMenu(false);
                    setShowCustomizeModal(true);
                  }}
                  className="w-full h-9 px-3 rounded-xl bg-white/10 hover:bg-white/20 flex items-center gap-2 font-semibold text-[12px] cursor-pointer"
                >
                  <SlidersHorizontal size={14} />
                  <span>Customize Art & Buttons</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setShowMoreMenu(false);
                    setShowEditDialog(true);
                  }}
                  className="w-full h-9 px-3 rounded-xl bg-white/10 hover:bg-white/20 flex items-center gap-2 font-semibold text-[12px] cursor-pointer"
                >
                  <Tags size={14} />
                  <span>Search / Edit Track Info</span>
                </button>

                <div className="space-y-1 pt-1">
                  <div className="flex justify-between text-[12px]">
                    <span className="text-white/75">Speed</span>
                    <span className="font-bold tabular-nums">{playbackSpeed.toFixed(2)}x</span>
                  </div>
                  <input
                    type="range"
                    min={0.5}
                    max={2.0}
                    step={0.05}
                    value={playbackSpeed}
                    onChange={(e) => setPlaybackSpeed(parseFloat(e.target.value))}
                    className="w-full accent-[#F5DF9E]"
                  />
                </div>

                <div className="space-y-1">
                  <div className="flex justify-between text-[12px]">
                    <span className="text-white/75">Pitch</span>
                    <span className="font-bold tabular-nums">{playbackPitch.toFixed(2)}x</span>
                  </div>
                  <input
                    type="range"
                    min={0.5}
                    max={2.0}
                    step={0.05}
                    value={playbackPitch}
                    onChange={(e) => setPlaybackPitch(parseFloat(e.target.value))}
                    className="w-full accent-[#F5DF9E]"
                  />
                </div>
              </div>
            )}
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="relative z-10 flex-1 w-full max-w-xl mx-auto px-5 pb-6 flex flex-col justify-between gap-4">
        {/* Artwork Area */}
        {isExpressivePlus ? (
          <div className="min-h-[34vh]" />
        ) : (
          <div
            className="flex-1 flex items-center justify-center py-2"
            onPointerDown={(e) => {
              artSwipeStartX.current = e.clientX;
            }}
            onPointerUp={(e) => {
              if (artSwipeStartX.current === null) return;
              const dx = e.clientX - artSwipeStartX.current;
              artSwipeStartX.current = null;
              if (dx < -60) skipNext();
              else if (dx > 60) skipPrevious();
            }}
          >
            <div
              style={{
                width: `${artSizePx}px`,
                height: `${artSizePx}px`,
                maxWidth: '82vw',
                maxHeight: '82vw',
              }}
              className="transition-all duration-300"
            >
              <AlbumArtwork
                artUri={currentSong.artUri}
                title={currentSong.title}
                sizeClassName="w-full h-full"
                roundedClassName={
                  isExpressive
                    ? 'rounded-[18px]'
                    : isPlaying
                    ? 'rounded-[34px]'
                    : 'rounded-[24px]'
                }
                iconSize={64}
                className="shadow-2xl transition-all duration-300"
              />
            </div>
          </div>
        )}

        {/* Title & Artist */}
        <div className="space-y-4">
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0 flex-1">
              <h1
                className={`truncate leading-tight ${
                  isExpressive
                    ? 'font-playfair italic text-[28px] sm:text-[32px]'
                    : 'text-[23px] sm:text-[26px] font-extrabold tracking-tight'
                }`}
                style={{
                  color: isExpressive ? expressivePalette.titleColor : '#FFFFFF',
                }}
              >
                {currentSong.title}
              </h1>
              <p
                className="text-[14px] truncate mt-1"
                style={{
                  color: isExpressive ? expressivePalette.subtitleColor : 'rgba(255,255,255,0.78)',
                }}
              >
                {currentSong.artist}
              </p>
            </div>

            {isExpressivePlus && (
              <div className="flex items-center gap-1.5 shrink-0 pt-1">
                <button
                  type="button"
                  onClick={() => toggleFavorite(currentSong)}
                  aria-label="Toggle favorite"
                  className="w-10 h-10 rounded-full bg-white/15 hover:bg-white/25 flex items-center justify-center cursor-pointer"
                >
                  <Heart
                    size={18}
                    fill={currentSong.isFavorite ? '#FF897D' : 'none'}
                    className={currentSong.isFavorite ? 'text-[#FF897D]' : 'text-white'}
                  />
                </button>
                <button
                  type="button"
                  onClick={() => setShowLyrics(true)}
                  aria-label="Open Lyrics"
                  className="w-10 h-10 rounded-full bg-white/15 hover:bg-white/25 flex items-center justify-center cursor-pointer"
                >
                  <FileText size={18} />
                </button>
              </div>
            )}
          </div>

          {/* Ordered Blocks: Seek / Controls / Lyrics Strip */}
          <div className="space-y-3.5">
            {blocks.map((block) => {
              if (block === 'SEEK') {
                return (
                  <SquigglySeekBar
                    key="SEEK"
                    positionMs={positionMs}
                    durationMs={durationMs}
                    isPlaying={isPlaying}
                    onSeek={seekTo}
                    activeColor={seekActiveColor}
                    inactiveColor={seekInactiveColor}
                    thumbColor={seekActiveColor}
                  />
                );
              }
              if (block === 'CONTROLS') {
                return (
                  <div key="CONTROLS">
                    {renderTransportButtons(
                      isExpressivePlus
                        ? 'EXPRESSIVE_PLUS'
                        : isExpressive
                        ? 'EXPRESSIVE'
                        : 'DEFAULT'
                    )}
                  </div>
                );
              }
              return (
                <CurrentLyricPreviewStrip
                  key="LYRICS"
                  lyricsContent={lyricsState.lyricsContent}
                  positionMs={positionMs}
                  alignment={prefs.lyricsAlignment}
                  accentColor={seekActiveColor}
                  onOpenLyrics={() => setShowLyrics(true)}
                />
              );
            })}
          </div>

          {!isExpressivePlus && renderBottomDock(isExpressive ? 'EXPRESSIVE' : 'DEFAULT')}
        </div>
      </main>

      {/* Up Next Queue Modal */}
      {showQueueModal && (
        <div
          className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/70 backdrop-blur-sm p-0 sm:p-4"
          onClick={() => setShowQueueModal(false)}
        >
          <div
            className="w-full max-w-lg max-h-[76vh] rounded-t-[28px] sm:rounded-[28px] p-5 border border-white/15 flex flex-col gap-3"
            style={{ backgroundColor: '#24100F' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[18px] font-bold">Up Next ({queue.length})</h3>
              <button
                type="button"
                onClick={() => setShowQueueModal(false)}
                className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
              >
                <X size={18} />
              </button>
            </div>
            <div className="overflow-y-auto space-y-1.5 pr-1">
              {queue.map((song, idx) => {
                const active = idx === currentIndex;
                return (
                  <button
                    key={`${song.id}-${idx}`}
                    type="button"
                    onClick={() => {
                      skipToQueueIndex(idx);
                      setShowQueueModal(false);
                    }}
                    className={`w-full p-2.5 rounded-2xl flex items-center gap-3 text-left transition-colors cursor-pointer ${
                      active ? 'bg-[#B93F3A]' : 'bg-white/5 hover:bg-white/10'
                    }`}
                  >
                    <AlbumArtwork
                      artUri={song.artUri}
                      title={song.title}
                      sizeClassName="w-10 h-10"
                      roundedClassName="rounded-xl"
                      iconSize={16}
                    />
                    <div className="flex-1 min-w-0">
                      <div className="text-[13px] font-bold truncate">{song.title}</div>
                      <div className="text-[11px] text-white/75 truncate">{song.artist}</div>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* Customize Art & Buttons Modal */}
      {showCustomizeModal && (
        <div
          className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/70 backdrop-blur-sm p-0 sm:p-4"
          onClick={() => setShowCustomizeModal(false)}
        >
          <div
            className="w-full max-w-lg max-h-[82vh] overflow-y-auto rounded-t-[28px] sm:rounded-[28px] p-5 border border-white/15 space-y-4 text-[13px]"
            style={{ backgroundColor: '#24100F' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[18px] font-bold">Customize Art & Buttons</h3>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={resetNowPlayingCustomization}
                  className="text-[12px] font-semibold text-[#F5DF9E] hover:underline cursor-pointer"
                >
                  Reset
                </button>
                <button
                  type="button"
                  onClick={() => setShowCustomizeModal(false)}
                  className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
                >
                  <X size={18} />
                </button>
              </div>
            </div>

            <div className="space-y-1">
              <div className="flex justify-between">
                <span>Album Art Size</span>
                <span className="font-bold tabular-nums">{Math.round(prefs.albumArtScale * 100)}%</span>
              </div>
              <input
                type="range"
                min={0.55}
                max={1.15}
                step={0.05}
                value={prefs.albumArtScale}
                onChange={(e) => setAlbumArtScale(parseFloat(e.target.value))}
                className="w-full accent-[#F5DF9E]"
              />
            </div>

            <div className="space-y-1.5">
              <span className="text-white/75 text-[12px]">Controls Position</span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsPlacement>
                compact
                selectedValue={prefs.controlsPlacement}
                onSelect={setControlsPlacement}
                selectedBg="#F5DF9E"
                selectedFg="#3A1512"
                unselectedBg="rgba(255,255,255,0.12)"
                unselectedFg="#FFFFFF"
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
              <span className="text-white/75 text-[12px]">Horizontal Alignment</span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsAlignment>
                compact
                selectedValue={prefs.controlsAlignment}
                onSelect={setControlsAlignment}
                selectedBg="#F5DF9E"
                selectedFg="#3A1512"
                unselectedBg="rgba(255,255,255,0.12)"
                unselectedFg="#FFFFFF"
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
              <span className="text-white/75 text-[12px]">Button Order</span>
              <ExpressiveConnectedButtonGroup<NowPlayingButtonOrder>
                compact
                selectedValue={prefs.buttonOrder}
                onSelect={setButtonOrder}
                selectedBg="#F5DF9E"
                selectedFg="#3A1512"
                unselectedBg="rgba(255,255,255,0.12)"
                unselectedFg="#FFFFFF"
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
              <span className="text-white/75 text-[12px]">Lyrics Preview Position</span>
              <ExpressiveConnectedButtonGroup<NowPlayingLyricsPlacement>
                compact
                selectedValue={prefs.lyricsPlacement}
                onSelect={setLyricsPlacement}
                selectedBg="#F5DF9E"
                selectedFg="#3A1512"
                unselectedBg="rgba(255,255,255,0.12)"
                unselectedFg="#FFFFFF"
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
              <span className="text-white/75 text-[12px]">Lyrics Preview Alignment</span>
              <ExpressiveConnectedButtonGroup<NowPlayingControlsAlignment>
                compact
                selectedValue={prefs.lyricsAlignment}
                onSelect={setLyricsAlignment}
                selectedBg="#F5DF9E"
                selectedFg="#3A1512"
                unselectedBg="rgba(255,255,255,0.12)"
                unselectedFg="#FFFFFF"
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
                <span>Button Transparency</span>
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
                className="w-full accent-[#F5DF9E]"
              />
            </div>
          </div>
        </div>
      )}

      {showEditDialog && (
        <EditTrackMetadataDialog
          song={currentSong}
          onDismiss={() => setShowEditDialog(false)}
          onSave={(title, artist, album, refetch) => {
            editTrackMetadata(currentSong.id, title, artist, album, refetch);
            setShowEditDialog(false);
          }}
        />
      )}
    </div>
  );
};
