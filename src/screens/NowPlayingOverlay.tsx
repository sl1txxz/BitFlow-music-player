import React, { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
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
import { useResolvedArtUri } from '../services/nativeMusic';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';
import {
  CurrentLyricPreviewStrip,
  SquigglySeekBar,
} from '../components/SquigglySeekBar';
import { ExpandPopover, ExpandSurface } from '../components/ExpandReveal';
import { OriginRect, captureOriginRect, prefersReducedMotion } from '../utils/expandTransition';
import {
  EXPRESSIVE_NOW_PLAYING_TIMINGS,
  FlyingArtworkFlip,
  computeFlyingArtworkTransform,
  computeMiniPlayerClipPath,
  computeSheetDragMetrics,
  normalizeRestingRect,
} from '../utils/miniPlayerTransition';
import { EditTrackMetadataDialog } from '../components/Dialogs';
import { LyricsOriginRect, LyricsScreen } from './LyricsScreen';

const useIsoLayoutEffect = typeof window !== 'undefined' ? useLayoutEffect : useEffect;

function readLiveMiniPlayerRects(): { bar: OriginRect | null; art: OriginRect | null } {
  if (typeof document === 'undefined') return { bar: null, art: null };
  const barEl = document.querySelector<HTMLElement>('[data-mini-player-bar="true"]');
  const artEl = document.querySelector<HTMLElement>('[data-mini-art="true"]');
  const dragY = barEl ? parseFloat(barEl.getAttribute('data-mini-drag-y') || '0') || 0 : 0;
  const barRaw = barEl ? barEl.getBoundingClientRect() : null;
  const artRaw = artEl ? artEl.getBoundingClientRect() : null;
  const bar =
    barRaw && barRaw.width > 0 && barRaw.height > 0
      ? normalizeRestingRect(
          { left: barRaw.left, top: barRaw.top, width: barRaw.width, height: barRaw.height },
          0,
          dragY
        )
      : null;
  const art =
    artRaw && artRaw.width > 0 && artRaw.height > 0
      ? normalizeRestingRect(
          { left: artRaw.left, top: artRaw.top, width: artRaw.width, height: artRaw.height },
          0,
          dragY
        )
      : null;
  return { bar, art };
}

interface NowPlayingOverlayProps {
  isOpen: boolean;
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

export const NowPlayingOverlay: React.FC<NowPlayingOverlayProps> = ({
  isOpen,
  onCollapse,
}) => {
  const {
    prefs,
    primaryHex,
    playbackState,
    lyricsState,
    nowPlayingOriginRect,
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

  const [rendered, setRendered] = useState(isOpen);
  const [animPhase, setAnimPhase] = useState<'entering' | 'open' | 'closing'>(
    isOpen ? 'open' : 'entering'
  );
  const [showLyrics, setShowLyrics] = useState(false);
  const [lyricsOriginRect, setLyricsOriginRect] = useState<LyricsOriginRect | null>(null);
  const [showQueueModal, setShowQueueModal] = useState(false);
  const [queueOriginRect, setQueueOriginRect] = useState<OriginRect | null>(null);
  const [showCustomizeModal, setShowCustomizeModal] = useState(false);
  const [customizeOriginRect, setCustomizeOriginRect] = useState<OriginRect | null>(null);
  const [showMoreMenu, setShowMoreMenu] = useState(false);
  const [showEditDialog, setShowEditDialog] = useState(false);
  const [editOriginRect, setEditOriginRect] = useState<OriginRect | null>(null);
  const [artPalette, setArtPalette] = useState<AlbumArtPalette | null>(null);

  const moreMenuRef = useRef<HTMLDivElement | null>(null);
  const sheetRef = useRef<HTMLDivElement | null>(null);
  const artSlotRef = useRef<HTMLDivElement | null>(null);
  const flyingArtRef = useRef<HTMLDivElement | null>(null);
  const trackSwipeStartRef = useRef<{
    x: number;
    y: number;
    time: number;
    pointerId: number;
    axis: 'x' | 'y' | null;
  } | null>(null);
  const sheetSwipeStartY = useRef<number | null>(null);
  const wasOpenRef = useRef(false);
  const lastOriginRectRef = useRef<OriginRect | null>(null);
  const lastMiniArtRectRef = useRef<OriginRect | null>(null);
  const openSourceArtRef = useRef<{ rect: OriginRect; radiusPx: number } | null>(null);
  const flyTimerRef = useRef<number | null>(null);
  const closeTimerRef = useRef<number | null>(null);
  const [sheetDragY, setSheetDragY] = useState(0);
  const [isDraggingSheet, setIsDraggingSheet] = useState(false);
  const [swipeTrackX, setSwipeTrackX] = useState(0);
  const [isSwipingTrack, setIsSwipingTrack] = useState(false);
  const [trackSlideDir, setTrackSlideDir] = useState<'next' | 'prev' | null>(null);
  const [songChangedWhileOpen, setSongChangedWhileOpen] = useState(false);
  const [openMode, setOpenMode] = useState<'miniPlayer' | 'sheetRise'>('miniPlayer');
  const [morphBarRect, setMorphBarRect] = useState<OriginRect | null>(null);
  const [flyingArtState, setFlyingArtState] = useState<{
    targetRect: OriginRect;
    flip: FlyingArtworkFlip;
    sourceRadiusScaled: number;
    targetRadius: number;
  } | null>(null);
  const [isArtInFlight, setIsArtInFlight] = useState(false);
  const currentSongIdRef = useRef<number | null>(currentSong?.id ?? null);
  currentSongIdRef.current = currentSong?.id ?? null;
  const lastSongIdOnOpenRef = useRef<number | null>(null);
  const isExpressivePlusRef = useRef(prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE_PLUS);
  isExpressivePlusRef.current = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE_PLUS;
  const isExpressiveRef = useRef(prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE);
  isExpressiveRef.current = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE;
  const isPlayingRef = useRef(isPlaying);
  isPlayingRef.current = isPlaying;

  const shouldOpen = isOpen && Boolean(currentSong);
  const reducedMotion = prefersReducedMotion();

  useEffect(() => {
    return () => {
      if (flyTimerRef.current) window.clearTimeout(flyTimerRef.current);
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
    };
  }, []);

  // Capture live MiniPlayer rect before opening or closing
  useIsoLayoutEffect(() => {
    if (shouldOpen && !wasOpenRef.current) {
      wasOpenRef.current = true;
      if (closeTimerRef.current) {
        window.clearTimeout(closeTimerRef.current);
        closeTimerRef.current = null;
      }
      if (flyTimerRef.current) {
        window.clearTimeout(flyTimerRef.current);
        flyTimerRef.current = null;
      }

      const live = readLiveMiniPlayerRects();
      const originKind = nowPlayingOriginRect?.kind;
      const isFromMini =
        originKind === 'miniPlayer' || (!originKind && Boolean(live.bar));

      if (isFromMini) {
        const chosenBar = live.bar ?? nowPlayingOriginRect ?? lastOriginRectRef.current;
        lastOriginRectRef.current = chosenBar;
        lastMiniArtRectRef.current = live.art ?? nowPlayingOriginRect?.artRect ?? null;
        openSourceArtRef.current = lastMiniArtRectRef.current
          ? {
              rect: lastMiniArtRectRef.current,
              radiusPx: EXPRESSIVE_NOW_PLAYING_TIMINGS.miniArtRadiusPx,
            }
          : null;
        setMorphBarRect(chosenBar);
        setOpenMode('miniPlayer');
      } else {
        // Song card / song row / Shuffle All: rise cleanly full-width while flying the tapped artwork!
        if (live.bar) {
          lastOriginRectRef.current = live.bar;
          setMorphBarRect(live.bar);
        }
        lastMiniArtRectRef.current = live.art;
        const tappedArt = nowPlayingOriginRect?.artRect;
        openSourceArtRef.current =
          tappedArt && tappedArt.width > 0 && tappedArt.height > 0
            ? {
                rect: tappedArt,
                radiusPx: nowPlayingOriginRect?.artRadiusPx ?? 16,
              }
            : null;
        setOpenMode('sheetRise');
      }

      lastSongIdOnOpenRef.current = currentSongIdRef.current;
      setSongChangedWhileOpen(false);
      setSheetDragY(0);
      setFlyingArtState(null);
      setIsArtInFlight(false);
      setAnimPhase('entering');
      setRendered(true);
    } else if (!shouldOpen && wasOpenRef.current) {
      wasOpenRef.current = false;
      if (flyTimerRef.current) {
        window.clearTimeout(flyTimerRef.current);
        flyTimerRef.current = null;
      }

      const live = readLiveMiniPlayerRects();
      const targetBar = live.bar ?? lastOriginRectRef.current;
      const targetArt = live.art ?? lastMiniArtRectRef.current;
      if (targetBar) {
        lastOriginRectRef.current = targetBar;
        setMorphBarRect(targetBar);
      }

      const artSlotEl = artSlotRef.current;
      const slotRaw =
        artSlotEl && !isExpressivePlusRef.current ? artSlotEl.getBoundingClientRect() : null;
      const startSlotRect =
        slotRaw && slotRaw.width > 0 && slotRaw.height > 0
          ? { left: slotRaw.left, top: slotRaw.top, width: slotRaw.width, height: slotRaw.height }
          : null;

      const flip =
        !reducedMotion && startSlotRect && targetArt
          ? computeFlyingArtworkTransform(targetArt, startSlotRect)
          : null;
      const targetRadius = isExpressiveRef.current ? 18 : isPlayingRef.current ? 34 : 24;

      if (flip && startSlotRect) {
        const sourceRadiusScaled = Math.round(
          EXPRESSIVE_NOW_PLAYING_TIMINGS.miniArtRadiusPx / Math.max(0.1, flip.scaleX)
        );
        setFlyingArtState({
          targetRect: startSlotRect,
          flip,
          sourceRadiusScaled,
          targetRadius,
        });
        setIsArtInFlight(true);
      } else {
        setFlyingArtState(null);
        setIsArtInFlight(false);
      }

      // Mount flying artwork at full slot rect, force reflow, then animate to MiniPlayer
      let raf2 = 0;
      const raf1 = window.requestAnimationFrame(() => {
        if (sheetRef.current) void sheetRef.current.getBoundingClientRect();
        if (flyingArtRef.current) void flyingArtRef.current.getBoundingClientRect();
        raf2 = window.requestAnimationFrame(() => {
          setAnimPhase('closing');
        });
      });

      const waitMs = reducedMotion ? 100 : EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs + 35;
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
      closeTimerRef.current = window.setTimeout(() => {
        setRendered(false);
        setIsArtInFlight(false);
        setFlyingArtState(null);
        setShowLyrics(false);
        setShowQueueModal(false);
        setShowCustomizeModal(false);
        setShowMoreMenu(false);
        setSheetDragY(0);
        setSongChangedWhileOpen(false);
        closeTimerRef.current = null;
      }, waitMs);

      return () => {
        window.cancelAnimationFrame(raf1);
        window.cancelAnimationFrame(raf2);
      };
    }
  }, [nowPlayingOriginRect, reducedMotion, shouldOpen]);

  // Measure target artwork slot once overlay mounts in 'entering' phase, force reflow, then trigger 'open'
  useIsoLayoutEffect(() => {
    if (!rendered || !shouldOpen || animPhase !== 'entering') return;

    const artSlotEl = artSlotRef.current;
    const slotRaw =
      artSlotEl && !isExpressivePlusRef.current ? artSlotEl.getBoundingClientRect() : null;
    const targetSlotRect =
      slotRaw && slotRaw.width > 0 && slotRaw.height > 0
        ? { left: slotRaw.left, top: slotRaw.top, width: slotRaw.width, height: slotRaw.height }
        : null;
    const sourceArtInfo = openSourceArtRef.current;
    const flip =
      !reducedMotion && sourceArtInfo && targetSlotRect
        ? computeFlyingArtworkTransform(sourceArtInfo.rect, targetSlotRect)
        : null;
    const targetRadius = isExpressiveRef.current ? 18 : isPlayingRef.current ? 34 : 24;

    if (flip && targetSlotRect && sourceArtInfo) {
      const sourceRadiusScaled = Math.round(
        sourceArtInfo.radiusPx / Math.max(0.1, Math.min(flip.scaleX, flip.scaleY))
      );
      setFlyingArtState({
        targetRect: targetSlotRect,
        flip,
        sourceRadiusScaled,
        targetRadius,
      });
      setIsArtInFlight(true);
    }

    let raf2 = 0;
    const raf1 = window.requestAnimationFrame(() => {
      if (sheetRef.current) void sheetRef.current.getBoundingClientRect();
      if (flyingArtRef.current) void flyingArtRef.current.getBoundingClientRect();
      raf2 = window.requestAnimationFrame(() => {
        setAnimPhase('open');
        if (flip) {
          flyTimerRef.current = window.setTimeout(() => {
            setIsArtInFlight(false);
            setFlyingArtState(null);
            flyTimerRef.current = null;
          }, EXPRESSIVE_NOW_PLAYING_TIMINGS.artOpenMs + 30);
        }
      });
    });

    return () => {
      window.cancelAnimationFrame(raf1);
      window.cancelAnimationFrame(raf2);
    };
  }, [animPhase, reducedMotion, rendered, shouldOpen]);

  useEffect(() => {
    if (!shouldOpen || currentSong?.id == null) return;
    if (lastSongIdOnOpenRef.current != null && lastSongIdOnOpenRef.current !== currentSong.id) {
      setSongChangedWhileOpen(true);
    }
    lastSongIdOnOpenRef.current = currentSong.id;
  }, [currentSong?.id, shouldOpen]);

  const resolvedCurrentArt = useResolvedArtUri(currentSong?.artUri, 720, {
    albumId: currentSong?.albumId,
    songId: currentSong?.mediaStoreId,
    filePath: currentSong?.filePath,
  });

  useEffect(() => {
    let cancelled = false;
    if (resolvedCurrentArt) {
      extractAlbumArtPalette(resolvedCurrentArt).then((p) => {
        if (!cancelled) setArtPalette(p);
      });
    } else {
      setArtPalette(null);
    }
    return () => {
      cancelled = true;
    };
  }, [resolvedCurrentArt]);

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
    if (!rendered) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (showEditDialog) setShowEditDialog(false);
        else if (showLyrics) setShowLyrics(false);
        else if (showQueueModal) setShowQueueModal(false);
        else if (showCustomizeModal) setShowCustomizeModal(false);
        else if (showMoreMenu) setShowMoreMenu(false);
        else onCollapse();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onCollapse, rendered, showCustomizeModal, showEditDialog, showLyrics, showMoreMenu, showQueueModal]);

  useEffect(() => {
    if (!trackSlideDir) return;
    const t = window.setTimeout(() => setTrackSlideDir(null), 400);
    return () => window.clearTimeout(t);
  }, [currentSong?.id, trackSlideDir]);

  const expressivePalette = useMemo(
    () => buildExpressiveNowPlayingPalette(artPalette, primaryHex),
    [artPalette, primaryHex]
  );

  if (!currentSong || !rendered) return null;

  const openLyricsSheet = (originEl?: HTMLElement | null) => {
    if (originEl && typeof originEl.getBoundingClientRect === 'function') {
      const r = originEl.getBoundingClientRect();
      if (r.width > 0 && r.height > 0) {
        setLyricsOriginRect({
          top: r.top,
          left: r.left,
          width: r.width,
          height: r.height,
        });
      } else {
        setLyricsOriginRect(null);
      }
    } else {
      setLyricsOriginRect(null);
    }
    setShowLyrics(true);
  };

  const isExpressivePlus = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE_PLUS;
  const isExpressive = prefs.nowPlayingLook === NowPlayingLook.EXPRESSIVE;

  const SWIPE_COMMIT_PX = 64;
  const FLICK_MIN_PX = 36;
  const FLICK_MAX_MS = 250;

  const prevSong =
    queue.length > 0
      ? queue[currentIndex > 0 ? currentIndex - 1 : queue.length - 1]
      : null;
  const nextSong =
    queue.length > 0 && !shuffleEnabled
      ? queue[(currentIndex + 1) % queue.length]
      : null;

  const swipeProgress = Math.min(1, Math.abs(swipeTrackX) / SWIPE_COMMIT_PX);
  const swipeReady = Math.abs(swipeTrackX) >= SWIPE_COMMIT_PX;
  const showPrevSwipeHint = swipeTrackX > 18;
  const showNextSwipeHint = swipeTrackX < -18;
  const prevSwipeLabel = positionMs > 3000 ? 'Restart track' : prevSong ? prevSong.title : 'Previous';
  const nextSwipeLabel = shuffleEnabled ? 'Shuffle next' : nextSong ? nextSong.title : 'Next';

  const triggerSkipNext = () => {
    setTrackSlideDir('next');
    skipNext();
  };

  const triggerSkipPrevious = () => {
    setTrackSlideDir('prev');
    skipPrevious();
  };

  const resetTrackSwipe = (el?: HTMLElement | null, pointerId?: number) => {
    if (el && typeof pointerId === 'number') {
      try {
        if (el.hasPointerCapture(pointerId)) {
          el.releasePointerCapture(pointerId);
        }
      } catch {
        // ignore if already released
      }
    }
    trackSwipeStartRef.current = null;
    setIsSwipingTrack(false);
    setSwipeTrackX(0);
  };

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
        onClick={triggerSkipPrevious}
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
        onClick={triggerSkipNext}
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
        className="h-14 px-8 rounded-full font-playfair italic font-extrabold text-[15px] tracking-wider flex items-center gap-2 hover:brightness-105 active:scale-95 transition-all shadow-lg cursor-pointer"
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

  const isSheetOpen = animPhase === 'open';
  const vw = typeof window !== 'undefined' ? window.innerWidth : 390;
  const vh = typeof window !== 'undefined' ? window.innerHeight : 844;
  const dragMetrics = computeSheetDragMetrics(sheetDragY, vh);

  const activeMorphRect = morphBarRect ?? lastOriginRectRef.current;
  const useContainerClip =
    !reducedMotion && (animPhase === 'closing' ? Boolean(activeMorphRect) : openMode === 'miniPlayer' && Boolean(activeMorphRect));
  const originClipPath = useContainerClip
    ? computeMiniPlayerClipPath(
        activeMorphRect,
        vw,
        vh,
        EXPRESSIVE_NOW_PLAYING_TIMINGS.originRadiusPx
      )
    : undefined;

  // On MiniPlayer open or ANY close: morph symmetrically into/out of the MiniPlayer pill rect.
  // On Song card / Song row / button open: rise smoothly full-width with rounded top corners!
  const sheetClipPath =
    !isSheetOpen && originClipPath
      ? originClipPath
      : isSheetOpen && useContainerClip
      ? 'inset(0px 0px 0px 0px round 0px)'
      : undefined;

  const sheetTransform =
    !isSheetOpen && !originClipPath
      ? animPhase === 'closing'
        ? 'translate3d(0, 100%, 0) scale(0.95)'
        : 'translate3d(0, 72px, 0) scale(0.92)'
      : `translate3d(0, ${sheetDragY}px, 0) scale(${isDraggingSheet ? dragMetrics.scale : 1})`;

  const sheetRadiusPx = !isSheetOpen
    ? originClipPath
      ? EXPRESSIVE_NOW_PLAYING_TIMINGS.originRadiusPx
      : 34
    : dragMetrics.radiusPx;
  const backdropOpacity = !isSheetOpen ? 0 : dragMetrics.backdropOpacity;

  const flyingArtActive = Boolean(flyingArtState && isArtInFlight && resolvedCurrentArt && !isExpressivePlus);
  const flyingArtIsAtOrigin =
    flyingArtActive && (animPhase === 'entering' || animPhase === 'closing');
  const ambientGlowColor = expressivePalette.pillAccent || NOW_PLAYING_COLORS.playSurface;

  return (
    <div className="fixed inset-0 z-50 overflow-hidden select-none">
      {/* Dimmed Backdrop behind expanding/collapsing sheet */}
      <div
        aria-hidden="true"
        className="absolute inset-0 bg-black/68 backdrop-blur-md pointer-events-none"
        style={{
          opacity: backdropOpacity,
          transition:
            isDraggingSheet || reducedMotion || animPhase === 'entering'
              ? 'none'
              : animPhase === 'closing'
              ? `opacity ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}`
              : `opacity ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs}ms ease`,
        }}
      />

      <div
        ref={sheetRef}
        data-state={animPhase}
        data-open-mode={openMode}
        className="relative w-full h-full flex flex-col text-white overflow-y-auto origin-bottom"
        style={{
          ...bgStyle,
          clipPath: sheetClipPath,
          transform:
            showLyrics && isSheetOpen
              ? 'translate3d(0, 0, 0) scale(0.955)'
              : sheetTransform,
          borderTopLeftRadius: `${sheetRadiusPx}px`,
          borderTopRightRadius: `${sheetRadiusPx}px`,
          opacity:
            animPhase === 'entering'
              ? originClipPath
                ? 1
                : 0
              : animPhase === 'closing'
              ? originClipPath
                ? 0
                : 0.4
              : showLyrics
              ? 0.5
              : 1,
          transition:
            isDraggingSheet || reducedMotion || animPhase === 'entering'
              ? 'none'
              : animPhase === 'closing'
              ? `clip-path ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, transform ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, border-radius ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, opacity 95ms ease ${Math.max(0, EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs - 95)}ms`
              : `clip-path ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve}, transform ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve}, border-radius ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve}, opacity 210ms ease`,
          willChange: 'clip-path, transform, opacity',
        }}
      >
        {/* Background bleed artwork for Expressive+ */}
        {isExpressivePlus && (
          <div className="absolute inset-x-0 top-0 h-[58vh] pointer-events-none overflow-hidden">
            <div
              key={currentSong.id}
              className={`w-full h-full ${
                trackSlideDir === 'next'
                  ? 'animate-track-swap-next'
                  : trackSlideDir === 'prev'
                  ? 'animate-track-swap-prev'
                  : ''
              }`}
              style={{
                transform: `translate3d(${swipeTrackX * 0.45}px, 0, 0) scale(${
                  1 + Math.min(0.05, Math.abs(swipeTrackX) * 0.0003)
                })`,
                opacity: Math.max(0.5, 1 - swipeProgress * 0.35),
                transition: isSwipingTrack
                  ? 'none'
                  : 'transform 380ms cubic-bezier(0.22, 1, 0.36, 1), opacity 240ms ease',
              }}
            >
              {resolvedCurrentArt ? (
                <img
                  src={resolvedCurrentArt}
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
            </div>
            <div
              className="absolute inset-0"
              style={{
                background:
                  'linear-gradient(180deg, rgba(0,0,0,0.45) 0%, rgba(0,0,0,0.12) 32%, rgba(0,0,0,0.72) 76%, #000000 100%)',
              }}
            />
          </div>
        )}

        {/* Top Bar (with drag-to-collapse handle) */}
        <header
          className="relative z-20 w-full max-w-2xl mx-auto px-4 pt-[max(env(safe-area-inset-top),16px)] pb-2 flex items-center justify-between shrink-0 touch-none"
          style={{
            opacity: isSheetOpen ? 1 : 0,
            transform: isSheetOpen ? 'translate3d(0, 0, 0)' : 'translate3d(0, -14px, 0)',
            transition:
              reducedMotion || animPhase === 'entering'
                ? 'none'
                : animPhase === 'closing'
                ? `opacity 160ms ease, transform 220ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}`
                : `opacity 300ms ease 140ms, transform 380ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve} 110ms`,
          }}
          onPointerDown={(e) => {
            if ((e.target as HTMLElement).closest('button')) return;
            sheetSwipeStartY.current = e.clientY;
            setIsDraggingSheet(true);
          }}
          onPointerMove={(e) => {
            if (sheetSwipeStartY.current === null) return;
            const dy = e.clientY - sheetSwipeStartY.current;
            if (dy > 0) setSheetDragY(Math.min(260, dy));
          }}
          onPointerUp={(e) => {
            if (sheetSwipeStartY.current === null) return;
            const dy = e.clientY - sheetSwipeStartY.current;
            sheetSwipeStartY.current = null;
            setIsDraggingSheet(false);
            if (dy > 110) {
              onCollapse();
            } else {
              setSheetDragY(0);
            }
          }}
          onPointerCancel={() => {
            sheetSwipeStartY.current = null;
            setIsDraggingSheet(false);
            setSheetDragY(0);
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
          <span
            className={`text-[14px] font-bold tracking-wide text-white/90 ${
              isExpressive ? 'font-playfair italic text-[16px]' : ''
            }`}
          >
            Now Playing
          </span>
        ) : (
          <span />
        )}

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={(e) => openLyricsSheet(e.currentTarget)}
            aria-label="Open Lyrics"
            className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 active:scale-90 transition-all flex items-center justify-center cursor-pointer"
          >
            <FileText size={18} />
          </button>
          <button
            type="button"
            onClick={(e) => {
              setQueueOriginRect(captureOriginRect(e.currentTarget));
              setShowQueueModal(true);
            }}
            aria-label="Open Queue"
            className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 active:scale-90 transition-all flex items-center justify-center cursor-pointer"
          >
            <ListMusic size={18} />
          </button>

          <div ref={moreMenuRef} className="relative">
            <button
              type="button"
              onClick={() => setShowMoreMenu((v) => !v)}
              aria-label="Player and Audio settings"
              className="w-10 h-10 rounded-full bg-black/30 hover:bg-black/45 active:scale-90 transition-all flex items-center justify-center cursor-pointer"
            >
              <MoreVertical size={18} />
            </button>

            <ExpandPopover
              isOpen={showMoreMenu}
              originClassName="origin-top-right"
              className="absolute right-0 top-12 z-50 w-72 rounded-[24px] p-3.5 border border-white/15 shadow-2xl space-y-3 text-[13px]"
              style={{
                backgroundColor: isExpressivePlus
                  ? '#18181A'
                  : isExpressive
                  ? expressivePalette.menuBg
                  : '#2D100F',
              }}
              testId="now-playing-more-menu"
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
                  onClick={(e) => {
                    setCustomizeOriginRect(captureOriginRect(e.currentTarget));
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
                  onClick={(e) => {
                    setEditOriginRect(captureOriginRect(e.currentTarget));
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
            </ExpandPopover>
          </div>
        </div>
      </header>

      {/* Main Content (supports horizontal slide gesture to change track across all looks) */}
      <main
        className="relative z-10 flex-1 w-full max-w-xl mx-auto px-5 pb-6 flex flex-col justify-between gap-4 touch-pan-y"
        onPointerDown={(e) => {
          if (e.button !== 0 && e.pointerType === 'mouse') return;
          if (showLyrics || showQueueModal || showCustomizeModal || showMoreMenu || showEditDialog) {
            return;
          }
          const target = e.target as HTMLElement;
          if (target.closest('button, input, a, [role="slider"], [data-no-swipe="true"]')) {
            return;
          }
          trackSwipeStartRef.current = {
            x: e.clientX,
            y: e.clientY,
            time: performance.now(),
            pointerId: e.pointerId,
            axis: null,
          };
        }}
        onPointerMove={(e) => {
          const start = trackSwipeStartRef.current;
          if (!start) return;
          const dx = e.clientX - start.x;
          const dy = e.clientY - start.y;

          if (!start.axis) {
            if (Math.abs(dx) > 10 && Math.abs(dx) > Math.abs(dy) * 1.15) {
              start.axis = 'x';
              setIsSwipingTrack(true);
              try {
                e.currentTarget.setPointerCapture(e.pointerId);
              } catch {
                // ignore unsupported pointer capture
              }
            } else if (Math.abs(dy) > 12 && Math.abs(dy) > Math.abs(dx)) {
              start.axis = 'y';
              return;
            }
          }

          if (start.axis === 'x') {
            setSwipeTrackX(Math.max(-145, Math.min(145, dx)));
          }
        }}
        onPointerUp={(e) => {
          const start = trackSwipeStartRef.current;
          if (!start) return;
          const dx = e.clientX - start.x;
          const elapsed = performance.now() - start.time;
          const axis = start.axis;
          resetTrackSwipe(e.currentTarget, start.pointerId);

          if (axis !== 'x') return;

          const isNextSwipe =
            dx <= -SWIPE_COMMIT_PX || (dx <= -FLICK_MIN_PX && elapsed <= FLICK_MAX_MS);
          const isPrevSwipe =
            dx >= SWIPE_COMMIT_PX || (dx >= FLICK_MIN_PX && elapsed <= FLICK_MAX_MS);

          if (isNextSwipe) {
            triggerSkipNext();
          } else if (isPrevSwipe) {
            triggerSkipPrevious();
          }
        }}
        onPointerCancel={(e) => {
          const start = trackSwipeStartRef.current;
          resetTrackSwipe(e.currentTarget, start?.pointerId);
        }}
      >
        {/* Artwork Area */}
        <div className="relative flex-1 flex items-center justify-center py-2">
          {/* Directional swipe preview pill (Previous) */}
          {showPrevSwipeHint && (
            <div
              aria-hidden="true"
              className="pointer-events-none absolute left-0 top-1/2 -translate-y-1/2 z-30"
              style={{
                opacity: Math.min(1, swipeProgress * 1.15),
                transform: `translate3d(${Math.min(18, swipeTrackX * 0.2)}px, -50%, 0)`,
              }}
            >
              <div
                className={`flex items-center gap-2 rounded-full px-3.5 py-2 text-[12px] font-bold shadow-xl backdrop-blur-md border transition-transform duration-150 ${
                  swipeReady
                    ? 'bg-white text-black border-white scale-105'
                    : 'bg-black/60 text-white border-white/20'
                }`}
              >
                <SkipBack size={14} fill="currentColor" />
                <span className="max-w-[140px] truncate">{prevSwipeLabel}</span>
              </div>
            </div>
          )}

          {/* Directional swipe preview pill (Next) */}
          {showNextSwipeHint && (
            <div
              aria-hidden="true"
              className="pointer-events-none absolute right-0 top-1/2 -translate-y-1/2 z-30"
              style={{
                opacity: Math.min(1, swipeProgress * 1.15),
                transform: `translate3d(${Math.max(-18, swipeTrackX * 0.2)}px, -50%, 0)`,
              }}
            >
              <div
                className={`flex items-center gap-2 rounded-full px-3.5 py-2 text-[12px] font-bold shadow-xl backdrop-blur-md border transition-transform duration-150 ${
                  swipeReady
                    ? 'bg-white text-black border-white scale-105'
                    : 'bg-black/60 text-white border-white/20'
                }`}
              >
                <span className="max-w-[140px] truncate">{nextSwipeLabel}</span>
                <SkipForward size={14} fill="currentColor" />
              </div>
            </div>
          )}

          {isExpressivePlus ? (
            <div className="min-h-[34vh] w-full" />
          ) : (
            <div className="relative flex items-center justify-center">
              {/* Soft Ambient Artwork Glow Bloom */}
              <div
                aria-hidden="true"
                className="pointer-events-none absolute -inset-10 rounded-full blur-3xl"
                style={{
                  background: `radial-gradient(circle, ${ambientGlowColor} 0%, transparent 68%)`,
                  opacity: isSheetOpen ? 0.36 : 0,
                  transform: isSheetOpen ? 'scale(1)' : 'scale(0.62)',
                  transition:
                    reducedMotion || animPhase === 'entering'
                      ? 'none'
                      : animPhase === 'closing'
                      ? `opacity 200ms ease, transform 240ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}`
                      : 'opacity 560ms ease 140ms, transform 640ms cubic-bezier(0.22, 1, 0.36, 1) 120ms',
                }}
              />
              <div
                ref={artSlotRef}
                data-np-art="true"
                key={currentSong.id}
                style={{
                  width: `${artSizePx}px`,
                  height: `${artSizePx}px`,
                  maxWidth: '82vw',
                  maxHeight: '82vw',
                  opacity: flyingArtActive
                    ? 0
                    : isSheetOpen
                    ? Math.max(0.45, 1 - swipeProgress * 0.4)
                    : 0,
                  transform: isSheetOpen
                    ? `translate3d(${swipeTrackX}px, 0, 0) rotate(${swipeTrackX * 0.03}deg) scale(${
                        1 - swipeProgress * 0.04
                      })`
                    : flyingArtState
                    ? 'translate3d(0, 0, 0) scale(1)'
                    : animPhase === 'closing'
                    ? 'translate3d(0, 48px, 0) scale(0.72)'
                    : 'translate3d(0, 42px, 0) scale(0.72)',
                  transition:
                    isSwipingTrack || reducedMotion || flyingArtActive || animPhase === 'entering'
                      ? 'none'
                      : animPhase === 'closing'
                      ? `transform 300ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, opacity 180ms ease`
                      : openSourceArtRef.current
                      ? 'transform 380ms cubic-bezier(0.22, 1, 0.36, 1), width 300ms ease, height 300ms ease'
                      : `transform ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artOpenMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artSpringCurve} 40ms, opacity 240ms ease 40ms, width 300ms ease, height 300ms ease`,
                }}
                className={`relative ${
                  isSheetOpen
                    ? trackSlideDir === 'next'
                      ? 'animate-track-swap-next'
                      : trackSlideDir === 'prev'
                      ? 'animate-track-swap-prev'
                      : songChangedWhileOpen
                      ? 'animate-track-swap'
                      : ''
                    : ''
                }`}
              >
                <AlbumArtwork
                  artUri={currentSong.artUri}
                  title={currentSong.title}
                  size={640}
                  albumId={currentSong.albumId}
                  songId={currentSong.mediaStoreId}
                  filePath={currentSong.filePath}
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
        </div>

        {/* Title & Artist */}
        <div
          className="space-y-4"
          style={{
            opacity: isSheetOpen ? 1 : 0,
            transform: isSheetOpen
              ? 'translate3d(0, 0, 0) scale(1)'
              : 'translate3d(0, 30px, 0) scale(0.96)',
            transition:
              reducedMotion || animPhase === 'entering'
                ? 'none'
                : animPhase === 'closing'
                ? `transform 210ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, opacity 150ms ease`
                : `transform 460ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve} 110ms, opacity 300ms ease 100ms`,
          }}
        >
          <div
            key={currentSong.id}
            className={`flex items-start justify-between gap-3 ${
              trackSlideDir === 'next'
                ? 'animate-track-swap-next'
                : trackSlideDir === 'prev'
                ? 'animate-track-swap-prev'
                : songChangedWhileOpen
                ? 'animate-track-swap'
                : ''
            }`}
            style={{
              transform: `translate3d(${swipeTrackX * 0.42}px, 0, 0)`,
              opacity: Math.max(0.45, 1 - swipeProgress * 0.4),
              transition: isSwipingTrack
                ? 'none'
                : 'transform 380ms cubic-bezier(0.22, 1, 0.36, 1), opacity 240ms ease',
            }}
          >
            <div className="min-w-0 flex-1">
              <h1
                className={`truncate leading-tight ${
                  isExpressive
                    ? 'font-playfair italic font-semibold text-[29px] sm:text-[33px]'
                    : 'text-[23px] sm:text-[26px] font-extrabold tracking-tight'
                }`}
                style={{
                  color: isExpressive ? expressivePalette.titleColor : '#FFFFFF',
                }}
              >
                {currentSong.title}
              </h1>
              <p
                className={`text-[14px] truncate mt-1 ${
                  isExpressive ? 'font-playfair italic text-[15px]' : ''
                }`}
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
                  onClick={(e) => openLyricsSheet(e.currentTarget)}
                  aria-label="Open Lyrics"
                  className="w-10 h-10 rounded-full bg-white/15 hover:bg-white/25 active:scale-90 transition-all flex items-center justify-center cursor-pointer"
                >
                  <FileText size={18} />
                </button>
              </div>
            )}
          </div>

          {/* Ordered Blocks: Seek / Controls / Lyrics Strip */}
          <div
            className="space-y-3.5"
            style={{
              opacity: isSheetOpen ? 1 : 0,
              transform: isSheetOpen ? 'translate3d(0, 0, 0)' : 'translate3d(0, 24px, 0)',
              transition:
                reducedMotion || animPhase === 'entering'
                  ? 'none'
                  : animPhase === 'closing'
                  ? `transform 180ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, opacity 130ms ease`
                  : `transform 460ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve} 150ms, opacity 300ms ease 130ms`,
            }}
          >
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
                  onOpenLyrics={(el) => openLyricsSheet(el)}
                />
              );
            })}
          </div>

          {!isExpressivePlus && renderBottomDock(isExpressive ? 'EXPRESSIVE' : 'DEFAULT')}
        </div>
      </main>

      {/* Shared-Element Flying Album Artwork Clone (Container Transform) */}
      {flyingArtActive && flyingArtState && (
        <div
          ref={flyingArtRef}
          aria-hidden="true"
          data-testid="flying-artwork"
          className="pointer-events-none fixed overflow-hidden z-[52] shadow-2xl"
          style={{
            left: `${flyingArtState.targetRect.left}px`,
            top: `${flyingArtState.targetRect.top}px`,
            width: `${flyingArtState.targetRect.width}px`,
            height: `${flyingArtState.targetRect.height}px`,
            transformOrigin: '0 0',
            borderRadius: `${
              flyingArtIsAtOrigin
                ? flyingArtState.sourceRadiusScaled
                : flyingArtState.targetRadius
            }px`,
            transform: flyingArtIsAtOrigin
              ? `translate3d(${flyingArtState.flip.dx}px, ${flyingArtState.flip.dy}px, 0) scale(${flyingArtState.flip.scaleX}, ${flyingArtState.flip.scaleY})`
              : 'translate3d(0, 0, 0) scale(1, 1)',
            transition:
              reducedMotion || animPhase === 'entering'
                ? 'none'
                : animPhase === 'closing'
                ? `transform ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artCloseMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}, border-radius ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artCloseMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.closeCurve}`
                : `transform ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artOpenMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artSpringCurve}, border-radius ${EXPRESSIVE_NOW_PLAYING_TIMINGS.artOpenMs}ms ${EXPRESSIVE_NOW_PLAYING_TIMINGS.openCurve}`,
            willChange: 'transform, border-radius',
          }}
        >
          <img
            src={resolvedCurrentArt!}
            alt=""
            className="w-full h-full object-cover"
            referrerPolicy="no-referrer"
          />
        </div>
      )}

      {/* Up Next Queue Modal */}
      <ExpandSurface
        isOpen={showQueueModal}
        originRect={queueOriginRect}
        kind="sheet"
        onDismiss={() => setShowQueueModal(false)}
        backdropClassName="bg-black/70 backdrop-blur-sm"
        containerClassName="fixed inset-0 flex items-end sm:items-center justify-center p-0 sm:p-4"
        panelClassName="w-full max-w-lg max-h-[76vh] rounded-t-[28px] sm:rounded-[28px] p-5 border border-white/15 flex flex-col gap-3"
        panelStyle={{ backgroundColor: '#24100F' }}
        ariaLabel="Up Next Queue"
        testId="queue-sheet"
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
                  size={160}
                  albumId={song.albumId}
                  songId={song.mediaStoreId}
                  filePath={song.filePath}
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
      </ExpandSurface>

      {/* Customize Art & Buttons Modal */}
      <ExpandSurface
        isOpen={showCustomizeModal}
        originRect={customizeOriginRect}
        kind="sheet"
        onDismiss={() => setShowCustomizeModal(false)}
        backdropClassName="bg-black/70 backdrop-blur-sm"
        containerClassName="fixed inset-0 flex items-end sm:items-center justify-center p-0 sm:p-4"
        panelClassName="w-full max-w-lg max-h-[82vh] overflow-y-auto rounded-t-[28px] sm:rounded-[28px] p-5 border border-white/15 space-y-4 text-[13px]"
        panelStyle={{ backgroundColor: '#24100F' }}
        ariaLabel="Customize Art and Buttons"
        testId="customize-sheet"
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
      </ExpandSurface>

      <EditTrackMetadataDialog
        isOpen={showEditDialog}
        originRect={editOriginRect}
        song={currentSong}
        onDismiss={() => setShowEditDialog(false)}
        onSave={(title, artist, album, refetch) => {
          editTrackMetadata(currentSong.id, title, artist, album, refetch);
          setShowEditDialog(false);
        }}
      />
      </div>

      {/* Animated Lyrics Sheet layered cleanly over Now Playing */}
      <LyricsScreen
        isOpen={showLyrics && shouldOpen}
        originRect={lyricsOriginRect}
        onBack={() => setShowLyrics(false)}
      />
    </div>
  );
};
