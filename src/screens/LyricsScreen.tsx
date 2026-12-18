import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  ClipboardPaste,
  ExternalLink,
  Loader2,
  MoreVertical,
  Music2,
  Pause,
  Play,
  RefreshCw,
  Search,
  Tags,
  Trash2,
  X,
} from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { LYRICS_SOURCE_LABELS, LyricsSource } from '../types/music';
import { NOW_PLAYING_COLORS } from '../services/themePalette';
import { ExpressiveConnectedButtonGroup } from '../components/ExpressiveConnectedButtonGroup';
import { SquigglySeekBar } from '../components/SquigglySeekBar';
import { EditTrackMetadataDialog } from '../components/Dialogs';
import { ExpandPopover, ExpandSurface } from '../components/ExpandReveal';
import { captureOriginRect } from '../utils/expandTransition';

export interface LyricsOriginRect {
  top: number;
  left: number;
  width: number;
  height: number;
}

interface LyricsScreenProps {
  isOpen?: boolean;
  originRect?: LyricsOriginRect | null;
  onBack: () => void;
}

type LyricsViewTab = 'SYNCED' | 'STATIC';

export const LyricsScreen: React.FC<LyricsScreenProps> = ({
  isOpen = true,
  originRect = null,
  onBack,
}) => {
  const {
    playbackState,
    togglePlayPause,
    seekTo,
    lyricsState,
    setLyricsQueryTitle,
    setLyricsQueryArtist,
    setLyricsSource,
    fetchLyrics,
    ensureLyricsLoadedForCurrentSong,
    useCurrentTrackForLyrics,
    saveCustomLyricsText,
    clearCurrentCachedLyrics,
    editTrackMetadata,
  } = useEchoX();

  const { currentSong, isPlaying, positionMs, durationMs } = playbackState;
  const { queryTitle, queryArtist, selectedSource, lyricsContent, isFetching, errorMessage } =
    lyricsState;

  const [viewTab, setViewTab] = useState<LyricsViewTab>('SYNCED');
  const [showPullPanel, setShowPullPanel] = useState(false);
  const [moreMenuOpen, setMoreMenuOpen] = useState(false);
  const [showPasteDialog, setShowPasteDialog] = useState(false);
  const [pasteDraft, setPasteDraft] = useState('');
  const [showEditDialog, setShowEditDialog] = useState(false);
  const [lyricsDialogOriginRect, setLyricsDialogOriginRect] = useState<LyricsOriginRect | null>(
    null
  );

  const [userScrolling, setUserScrolling] = useState(false);
  const [rendered, setRendered] = useState(isOpen);
  const [animPhase, setAnimPhase] = useState<'entering' | 'open' | 'closing'>('entering');
  const [dragCloseY, setDragCloseY] = useState(0);
  const [isDraggingClose, setIsDraggingClose] = useState(false);
  const wasOpenRef = useRef(false);
  const closeTimerRef = useRef<number | null>(null);
  const sheetRef = useRef<HTMLDivElement | null>(null);
  const headerDragStartYRef = useRef<number | null>(null);
  const scrollTimerRef = useRef<number | null>(null);
  const programmaticScrollUntilRef = useRef<number>(0);
  const scrollContainerRef = useRef<HTMLDivElement | null>(null);
  const lineRefs = useRef<Record<number, HTMLButtonElement | null>>({});
  const moreRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (isOpen && !wasOpenRef.current) {
      wasOpenRef.current = true;
      if (closeTimerRef.current) {
        window.clearTimeout(closeTimerRef.current);
        closeTimerRef.current = null;
      }
      setDragCloseY(0);
      setIsDraggingClose(false);
      setAnimPhase('entering');
      setRendered(true);
    } else if (!isOpen && wasOpenRef.current) {
      wasOpenRef.current = false;
      setIsDraggingClose(false);
      setAnimPhase('closing');
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
      closeTimerRef.current = window.setTimeout(() => {
        setRendered(false);
        setMoreMenuOpen(false);
        setDragCloseY(0);
        closeTimerRef.current = null;
      }, 420);
    }
  }, [isOpen]);

  // Trigger opening transition strictly after the entering frame is committed to the DOM
  useEffect(() => {
    if (!rendered || !isOpen || animPhase !== 'entering') return;
    const node = sheetRef.current;
    if (node) {
      // Force layout reflow so the browser paints the initial offscreen/scaled state first
      void node.getBoundingClientRect();
    }
    const raf = window.requestAnimationFrame(() => {
      setAnimPhase('open');
    });
    return () => window.cancelAnimationFrame(raf);
  }, [animPhase, isOpen, rendered]);

  useEffect(() => {
    return () => {
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
    };
  }, []);

  useEffect(() => {
    if (!isOpen) return;
    ensureLyricsLoadedForCurrentSong();
  }, [ensureLyricsLoadedForCurrentSong, isOpen]);

  useEffect(() => {
    return () => {
      if (scrollTimerRef.current) window.clearTimeout(scrollTimerRef.current);
    };
  }, []);

  useEffect(() => {
    if (!moreMenuOpen) return;
    const onDoc = (e: MouseEvent) => {
      if (moreRef.current && !moreRef.current.contains(e.target as Node)) {
        setMoreMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onDoc);
    return () => document.removeEventListener('mousedown', onDoc);
  }, [moreMenuOpen]);

  const syncedLines = lyricsContent?.syncedLines ?? [];
  const hasWordSync = useMemo(
    () => syncedLines.some((l) => l.words && l.words.length > 0),
    [syncedLines]
  );

  const activeLineIndex = useMemo(() => {
    if (syncedLines.length === 0) return -1;
    let active = -1;
    for (let i = 0; i < syncedLines.length; i++) {
      if (syncedLines[i].timeMs <= positionMs + 250) {
        active = i;
      } else {
        break;
      }
    }
    return active;
  }, [positionMs, syncedLines]);

  const scrollLineToCenter = (index: number, behavior: ScrollBehavior = 'smooth') => {
    const container = scrollContainerRef.current;
    if (!container) return;
    const targetIndex = index >= 0 ? index : 0;
    const el = lineRefs.current[targetIndex];
    programmaticScrollUntilRef.current =
      performance.now() + (behavior === 'smooth' ? 850 : 120);

    if (!el) {
      container.scrollTo({ top: 0, behavior });
      return;
    }

    const containerRect = container.getBoundingClientRect();
    const elRect = el.getBoundingClientRect();
    const elTopInContainer = elRect.top - containerRect.top + container.scrollTop;
    const targetTop = Math.max(
      0,
      elTopInContainer - container.clientHeight / 2 + el.offsetHeight / 2
    );
    container.scrollTo({ top: targetTop, behavior });
  };

  useEffect(() => {
    setUserScrolling(false);
    if (scrollTimerRef.current) {
      window.clearTimeout(scrollTimerRef.current);
      scrollTimerRef.current = null;
    }
  }, [currentSong?.id, viewTab]);

  useEffect(() => {
    if (viewTab !== 'SYNCED' || userScrolling || syncedLines.length === 0) return;
    if (activeLineIndex < 0) return;
    scrollLineToCenter(activeLineIndex, 'smooth');
  }, [activeLineIndex, userScrolling, viewTab, syncedLines.length]);

  const markUserScrolling = () => {
    if (viewTab !== 'SYNCED' || syncedLines.length === 0) return;
    setUserScrolling(true);
    if (scrollTimerRef.current) window.clearTimeout(scrollTimerRef.current);
    scrollTimerRef.current = window.setTimeout(() => {
      setUserScrolling(false);
      scrollTimerRef.current = null;
    }, 6000);
  };

  const handleContainerScroll = () => {
    if (performance.now() < programmaticScrollUntilRef.current) return;
    markUserScrolling();
  };

  const handleUserScrollInput = () => {
    programmaticScrollUntilRef.current = 0;
    markUserScrolling();
  };

  const resyncNow = () => {
    if (scrollTimerRef.current) {
      window.clearTimeout(scrollTimerRef.current);
      scrollTimerRef.current = null;
    }
    setUserScrolling(false);
    window.requestAnimationFrame(() => {
      scrollLineToCenter(activeLineIndex, 'smooth');
    });
  };

  const searchQueryStr = encodeURIComponent(`${queryTitle} ${queryArtist}`.trim());
  const geniusUrl = `https://genius.com/search?q=${searchQueryStr}`;
  const azLyricsUrl = `https://search.azlyrics.com/search.php?q=${searchQueryStr}`;
  const musixmatchUrl = `https://www.musixmatch.com/search/${searchQueryStr}`;

  const panelExpanded = showPullPanel || (!lyricsContent && !isFetching);
  const trackDiffers =
    currentSong != null &&
    queryTitle.trim().toLowerCase() !== currentSong.title.trim().toLowerCase();

  if (!rendered) return null;

  const isVisible = animPhase === 'open';
  const dragScale = isDraggingClose ? Math.max(0.92, 1 - dragCloseY * 0.00035) : 1;
  const backdropOpacity = isVisible ? Math.max(0, 1 - dragCloseY / 420) : 0;
  const sheetRadiusPx = isVisible
    ? Math.min(34, Math.round(dragCloseY * 0.22))
    : 32;

  const sheetTransform =
    animPhase === 'entering'
      ? originRect
        ? 'translate3d(0, 26%, 0) scale(0.9)'
        : 'translate3d(0, 100%, 0) scale(0.96)'
      : animPhase === 'closing'
      ? 'translate3d(0, 100%, 0) scale(0.95)'
      : `translate3d(0, ${dragCloseY}px, 0) scale(${dragScale})`;

  const sheetTransition = isDraggingClose
    ? 'none'
    : animPhase === 'closing'
    ? 'transform 380ms cubic-bezier(0.32, 0.72, 0, 1), border-radius 360ms ease, opacity 320ms ease'
    : 'transform 480ms cubic-bezier(0.22, 1, 0.36, 1), border-radius 440ms cubic-bezier(0.22, 1, 0.36, 1), opacity 300ms ease';

  return (
    <div className="fixed inset-0 z-50 overflow-hidden select-none">
      {/* Animated Backdrop Scrim */}
      <div
        aria-hidden="true"
        className="absolute inset-0 bg-black/65 backdrop-blur-md"
        style={{
          opacity: backdropOpacity,
          transition: isDraggingClose
            ? 'none'
            : animPhase === 'closing'
            ? 'opacity 320ms ease'
            : 'opacity 360ms ease',
        }}
        onClick={onBack}
      />

      {/* Animated Lyrics Sheet */}
      <div
        ref={sheetRef}
        data-state={animPhase}
        role="dialog"
        aria-modal="true"
        aria-label="Lyrics"
        className="relative w-full h-full flex flex-col text-white overflow-hidden origin-bottom"
        style={{
          background: `linear-gradient(180deg, ${NOW_PLAYING_COLORS.berryBase} 0%, ${NOW_PLAYING_COLORS.berryDeep} 100%)`,
          borderTopLeftRadius: `${sheetRadiusPx}px`,
          borderTopRightRadius: `${sheetRadiusPx}px`,
          transform: sheetTransform,
          opacity: animPhase === 'entering' ? 0.15 : animPhase === 'closing' ? 0 : 1,
          transition: sheetTransition,
          willChange: 'transform, opacity',
        }}
      >
        {/* Top Bar (with drag-down-to-close handle) */}
        <header
          className="w-full max-w-3xl mx-auto px-4 pt-[max(env(safe-area-inset-top),16px)] pb-2 flex items-center justify-between gap-2 shrink-0 touch-none"
          style={{
            opacity: isVisible ? 1 : 0,
            transform: isVisible ? 'translate3d(0, 0, 0)' : 'translate3d(0, -10px, 0)',
            transition:
              animPhase === 'closing'
                ? 'opacity 180ms ease, transform 220ms ease'
                : 'opacity 300ms ease 90ms, transform 380ms cubic-bezier(0.22, 1, 0.36, 1) 70ms',
          }}
          onPointerDown={(e) => {
            if ((e.target as HTMLElement).closest('button')) return;
            headerDragStartYRef.current = e.clientY;
            setIsDraggingClose(true);
            try {
              e.currentTarget.setPointerCapture(e.pointerId);
            } catch {
              // ignore
            }
          }}
          onPointerMove={(e) => {
            if (headerDragStartYRef.current === null) return;
            const dy = e.clientY - headerDragStartYRef.current;
            setDragCloseY(dy > 0 ? Math.min(280, dy) : 0);
          }}
          onPointerUp={(e) => {
            if (headerDragStartYRef.current === null) return;
            const dy = e.clientY - headerDragStartYRef.current;
            headerDragStartYRef.current = null;
            setIsDraggingClose(false);
            try {
              if (e.currentTarget.hasPointerCapture(e.pointerId)) {
                e.currentTarget.releasePointerCapture(e.pointerId);
              }
            } catch {
              // ignore
            }
            if (dy > 96) {
              onBack();
            } else {
              setDragCloseY(0);
            }
          }}
          onPointerCancel={() => {
            headerDragStartYRef.current = null;
            setIsDraggingClose(false);
            setDragCloseY(0);
          }}
        >
          <button
            type="button"
            onClick={onBack}
            aria-label="Back to Now Playing"
            style={{ backgroundColor: NOW_PLAYING_COLORS.lyricsBackCircleBg }}
            className="w-10 h-10 rounded-full flex items-center justify-center hover:brightness-125 active:scale-90 transition-all cursor-pointer"
          >
            <ArrowLeft size={19} />
          </button>

        <div className="min-w-0 text-center">
          <h2 className="text-[16px] font-bold tracking-tight">Lyrics</h2>
          {currentSong && (
            <p className="text-[11px] text-white/70 truncate max-w-[200px] sm:max-w-xs">
              {lyricsContent?.title || currentSong.title} • {lyricsContent?.artist || currentSong.artist}
            </p>
          )}
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={() => setShowPullPanel((v) => !v)}
            aria-label="Search or pull lyrics"
            className={`w-10 h-10 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
              panelExpanded ? 'bg-white/25' : 'bg-white/10 hover:bg-white/20'
            }`}
          >
            <Search size={18} />
          </button>

          <div ref={moreRef} className="relative">
            <button
              type="button"
              onClick={() => setMoreMenuOpen((v) => !v)}
              aria-label="Lyrics options"
              className="w-10 h-10 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center cursor-pointer"
            >
              <MoreVertical size={18} />
            </button>

            <ExpandPopover
              isOpen={moreMenuOpen}
              originClassName="origin-top-right"
              className="absolute right-0 top-12 z-50 w-56 rounded-[20px] p-1.5 border border-white/15 shadow-2xl text-[13px]"
              style={{ backgroundColor: '#2B1110' }}
              testId="lyrics-more-menu"
            >
              {currentSong && (
                <button
                  type="button"
                  onClick={(e) => {
                    setLyricsDialogOriginRect(captureOriginRect(e.currentTarget));
                    setMoreMenuOpen(false);
                    setShowEditDialog(true);
                  }}
                  className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
                >
                  <Tags size={15} />
                  <span>Search / Edit Track Info</span>
                </button>
              )}
              <button
                type="button"
                onClick={(e) => {
                  setLyricsDialogOriginRect(captureOriginRect(e.currentTarget));
                  setMoreMenuOpen(false);
                  setPasteDraft(lyricsContent?.plainLyrics ?? '');
                  setShowPasteDialog(true);
                }}
                className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
              >
                <ClipboardPaste size={15} />
                <span>Paste / Edit lyrics</span>
              </button>
              {trackDiffers && (
                <button
                  type="button"
                  onClick={() => {
                    setMoreMenuOpen(false);
                    useCurrentTrackForLyrics();
                  }}
                  className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left cursor-pointer"
                >
                  <Music2 size={15} />
                  <span>Load playing track</span>
                </button>
              )}
              <button
                type="button"
                onClick={() => {
                  setMoreMenuOpen(false);
                  clearCurrentCachedLyrics();
                }}
                className="w-full px-3 py-2.5 rounded-xl flex items-center gap-2.5 hover:bg-white/10 text-left text-[#FF897D] cursor-pointer"
              >
                <Trash2 size={15} />
                <span>Clear cached lyrics</span>
              </button>
            </ExpandPopover>
          </div>
        </div>
      </header>

      {/* Mode Selector + Badges */}
      <div
        className="w-full max-w-3xl mx-auto px-4 pb-2 space-y-2 shrink-0"
        style={{
          opacity: isVisible ? 1 : 0,
          transform: isVisible ? 'translate3d(0, 0, 0)' : 'translate3d(0, 10px, 0)',
          transition: 'opacity 320ms ease 90ms, transform 420ms cubic-bezier(0.22, 1, 0.36, 1) 70ms',
        }}
      >
        <div className="flex items-center gap-2">
          <div className="flex-1 max-w-[260px]">
            <ExpressiveConnectedButtonGroup<LyricsViewTab>
              compact
              selectedValue={viewTab}
              onSelect={setViewTab}
              selectedBg={NOW_PLAYING_COLORS.playSurface}
              selectedFg={NOW_PLAYING_COLORS.playIcon}
              unselectedBg="rgba(255,255,255,0.12)"
              unselectedFg="#FFFFFF"
              options={[
                { label: 'Synced', value: 'SYNCED' },
                { label: 'Static', value: 'STATIC' },
              ]}
            />
          </div>

          {hasWordSync && (
            <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-white/15 text-[#F5DF9E] whitespace-nowrap shrink-0">
              Word-synced
            </span>
          )}
          {lyricsContent && (
            <span className="ml-auto text-[11px] text-white/65 truncate">
              {lyricsContent.sourceName}
            </span>
          )}
        </div>

        {/* Collapsible Pull Lyrics Panel */}
        <ExpandPopover
          isOpen={panelExpanded}
          kind="panel"
          originClassName="origin-top"
          className="rounded-[22px] p-3.5 border border-white/15 space-y-3"
          style={{ backgroundColor: 'rgba(0,0,0,0.28)' }}
          testId="lyrics-pull-panel"
        >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
              <input
                type="text"
                value={queryTitle}
                onChange={(e) => setLyricsQueryTitle(e.target.value)}
                placeholder="Song title"
                className="h-10 px-3.5 rounded-xl bg-white/10 border border-white/15 text-[13px] outline-none placeholder:text-white/50"
              />
              <input
                type="text"
                value={queryArtist}
                onChange={(e) => setLyricsQueryArtist(e.target.value)}
                placeholder="Artist"
                className="h-10 px-3.5 rounded-xl bg-white/10 border border-white/15 text-[13px] outline-none placeholder:text-white/50"
              />
            </div>

            <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
              {(Object.values(LyricsSource) as LyricsSource[]).map((src) => {
                const active = selectedSource === src;
                return (
                  <button
                    key={src}
                    type="button"
                    onClick={() => setLyricsSource(src)}
                    className={`px-3 py-1.5 rounded-full text-[11px] font-semibold whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#F5DF9E] text-[#3A1512]'
                        : 'bg-white/10 text-white/80 hover:bg-white/20'
                    }`}
                  >
                    {LYRICS_SOURCE_LABELS[src]}
                  </button>
                );
              })}
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                onClick={fetchLyrics}
                disabled={isFetching || !queryTitle.trim()}
                style={{
                  backgroundColor: NOW_PLAYING_COLORS.playSurface,
                  color: NOW_PLAYING_COLORS.playIcon,
                }}
                className="h-9 px-4 rounded-xl text-[12px] font-bold flex items-center gap-1.5 disabled:opacity-50 whitespace-nowrap cursor-pointer"
              >
                {isFetching ? (
                  <Loader2 size={14} className="animate-spin" />
                ) : (
                  <RefreshCw size={14} />
                )}
                <span>{isFetching ? 'Fetching...' : 'Pull Lyrics'}</span>
              </button>

              <button
                type="button"
                onClick={(e) => {
                  setLyricsDialogOriginRect(captureOriginRect(e.currentTarget));
                  setPasteDraft(lyricsContent?.plainLyrics ?? '');
                  setShowPasteDialog(true);
                }}
                className="h-9 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 text-[12px] font-semibold flex items-center gap-1.5 whitespace-nowrap cursor-pointer"
              >
                <ClipboardPaste size={14} />
                <span>Paste</span>
              </button>

              {currentSong && (
                <button
                  type="button"
                  onClick={(e) => {
                    setLyricsDialogOriginRect(captureOriginRect(e.currentTarget));
                    setShowEditDialog(true);
                  }}
                  className="h-9 px-3.5 rounded-xl bg-white/10 hover:bg-white/20 text-[12px] font-semibold flex items-center gap-1.5 whitespace-nowrap cursor-pointer"
                >
                  <Tags size={14} />
                  <span>Edit Tags</span>
                </button>
              )}
            </div>

            {queryTitle.trim() && (
              <div className="flex flex-wrap items-center gap-2 text-[11px] text-white/75 pt-0.5">
                <span>Web search:</span>
                <a
                  href={geniusUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-white/10 hover:bg-white/20"
                >
                  Genius <ExternalLink size={10} />
                </a>
                <a
                  href={azLyricsUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-white/10 hover:bg-white/20"
                >
                  AZLyrics <ExternalLink size={10} />
                </a>
                <a
                  href={musixmatchUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-white/10 hover:bg-white/20"
                >
                  Musixmatch <ExternalLink size={10} />
                </a>
              </div>
            )}
        </ExpandPopover>
      </div>

      {/* Main Lyrics Viewport */}
      <div
        ref={scrollContainerRef}
        onScroll={handleContainerScroll}
        onWheel={handleUserScrollInput}
        onTouchMove={handleUserScrollInput}
        className="relative flex-1 min-h-0 overflow-y-auto px-5 sm:px-8"
        style={{
          opacity: isVisible ? 1 : 0,
          transform: isVisible ? 'translate3d(0, 0, 0)' : 'translate3d(0, 18px, 0)',
          transition: 'opacity 360ms ease 110ms, transform 460ms cubic-bezier(0.22, 1, 0.36, 1) 90ms',
        }}
      >
        <div className="w-full max-w-2xl mx-auto py-8">
          {isFetching && !lyricsContent ? (
            <div className="py-16 flex flex-col items-center gap-3 text-white/80">
              <Loader2 size={28} className="animate-spin text-[#F5DF9E]" />
              <p className="text-[14px]">Fetching lyrics…</p>
            </div>
          ) : errorMessage && !lyricsContent ? (
            <div className="py-10 text-center space-y-2 text-white/80">
              <p className="text-[14px] font-medium">{errorMessage}</p>
              <p className="text-[12px] text-white/60">
                Try editing track tags, picking another source above, or pasting custom LRC/plain lyrics.
              </p>
            </div>
          ) : !lyricsContent ? (
            <div className="py-12 text-center text-white/70 text-[14px]">
              Tap “Pull Lyrics” to load synced or plain lyrics for this track.
            </div>
          ) : viewTab === 'SYNCED' && syncedLines.length > 0 ? (
            <div className="space-y-4 pb-20">
              {syncedLines.map((line, idx) => {
                const isActive = idx === activeLineIndex;
                const isPast = activeLineIndex >= 0 && idx < activeLineIndex;

                return (
                  <button
                    key={`${line.timeMs}-${idx}`}
                    ref={(el) => {
                      lineRefs.current[idx] = el;
                    }}
                    type="button"
                    onClick={() => {
                      if (scrollTimerRef.current) {
                        window.clearTimeout(scrollTimerRef.current);
                        scrollTimerRef.current = null;
                      }
                      setUserScrolling(false);
                      seekTo(line.timeMs);
                      scrollLineToCenter(idx, 'smooth');
                    }}
                    className={`w-full text-left transition-all duration-200 leading-snug rounded-xl px-2 py-1 hover:bg-white/5 cursor-pointer ${
                      isActive
                        ? 'text-[22px] sm:text-[25px] font-extrabold text-white'
                        : isPast
                        ? 'text-[18px] sm:text-[20px] font-semibold text-white/50'
                        : 'text-[18px] sm:text-[20px] font-semibold text-white/38'
                    }`}
                  >
                    {line.words && line.words.length > 0 ? (
                      <span>
                        {line.words.map((word, wIdx) => {
                          const sung =
                            isActive && word.timeMs <= positionMs + 120;
                          return (
                            <span
                              key={`${wIdx}-${word.timeMs}`}
                              style={{
                                color: isActive
                                  ? sung
                                    ? '#F5DF9E'
                                    : 'rgba(255,255,255,0.45)'
                                  : undefined,
                              }}
                              className="transition-colors duration-100"
                            >
                              {word.text}
                            </span>
                          );
                        })}
                      </span>
                    ) : (
                      <span>{line.text || '♪'}</span>
                    )}
                  </button>
                );
              })}
            </div>
          ) : (
            <div className="space-y-3 pb-20 whitespace-pre-wrap text-[17px] sm:text-[18px] leading-relaxed font-medium text-white/90">
              {lyricsContent.plainLyrics ||
                syncedLines.map((l) => l.text).join('\n') ||
                'No lyrics text available.'}
            </div>
          )}
        </div>
      </div>

      {/* Floating Re-sync pill when user manually scrolled */}
      {userScrolling && viewTab === 'SYNCED' && syncedLines.length > 0 && (
        <div className="flex justify-center pb-2 shrink-0">
          <button
            type="button"
            onClick={resyncNow}
            className="px-4 py-1.5 rounded-full text-[12px] font-bold bg-[#F5DF9E] text-[#3A1512] shadow-lg hover:brightness-105 active:scale-95 transition-all flex items-center gap-1.5 cursor-pointer"
          >
            <RefreshCw size={12} />
            <span>Re-sync lyrics</span>
          </button>
        </div>
      )}

      {/* Bottom Floating Dock */}
      <footer
        className="w-full max-w-2xl mx-auto px-4 pb-[max(env(safe-area-inset-bottom),20px)] pt-1 shrink-0"
        style={{
          opacity: isVisible ? 1 : 0,
          transform: isVisible ? 'translate3d(0, 0, 0)' : 'translate3d(0, 22px, 0)',
          transition: 'opacity 320ms ease 130ms, transform 460ms cubic-bezier(0.22, 1, 0.36, 1) 110ms',
        }}
      >
        <div
          className="rounded-[26px] p-3 flex items-center gap-3 shadow-2xl border border-white/10"
          style={{ backgroundColor: NOW_PLAYING_COLORS.lyricsFloatingDockBg }}
        >
          <button
            type="button"
            aria-label={isPlaying ? 'Pause' : 'Play'}
            onClick={togglePlayPause}
            style={{
              backgroundColor: NOW_PLAYING_COLORS.lyricsPlaySquircleSurface,
              color: NOW_PLAYING_COLORS.lyricsPlaySquircleIcon,
            }}
            className={`w-12 h-12 shrink-0 flex items-center justify-center transition-all active:scale-95 cursor-pointer ${
              isPlaying ? 'rounded-[16px]' : 'rounded-full'
            }`}
          >
            {isPlaying ? (
              <Pause size={20} fill="currentColor" />
            ) : (
              <Play size={20} fill="currentColor" className="ml-0.5" />
            )}
          </button>

          <div className="flex-1 min-w-0">
            <SquigglySeekBar
              compact
              positionMs={positionMs}
              durationMs={durationMs}
              isPlaying={isPlaying}
              onSeek={seekTo}
              activeColor={NOW_PLAYING_COLORS.lyricsPlaySquircleSurface}
              inactiveColor="rgba(255,255,255,0.22)"
              thumbColor={NOW_PLAYING_COLORS.lyricsPlaySquircleSurface}
              timestampColor="rgba(255,255,255,0.72)"
            />
          </div>
        </div>
      </footer>

      {/* Paste Custom Lyrics Dialog */}
      <ExpandSurface
        isOpen={showPasteDialog}
        originRect={lyricsDialogOriginRect}
        kind="dialog"
        onDismiss={() => setShowPasteDialog(false)}
        backdropClassName="bg-black/70 backdrop-blur-sm"
        containerClassName="fixed inset-0 flex items-center justify-center p-4"
        panelClassName="w-full max-w-lg rounded-[28px] p-5 border border-white/15 space-y-3"
        panelStyle={{ backgroundColor: '#2B1110' }}
        ariaLabel="Paste or Edit Lyrics"
      >
        <div className="flex items-center justify-between">
          <h3 className="text-[17px] font-bold">Paste / Edit Lyrics</h3>
          <button
            type="button"
            onClick={() => setShowPasteDialog(false)}
            className="w-8 h-8 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
          >
            <X size={17} />
          </button>
        </div>
        <p className="text-[12px] text-white/70">
          Supports plain lyrics or timestamped LRC ([00:12.40] Line text).
        </p>
        <textarea
          rows={9}
          value={pasteDraft}
          onChange={(e) => setPasteDraft(e.target.value)}
          placeholder="[00:12.40] Paste LRC or plain lyrics here..."
          className="w-full rounded-2xl p-3 bg-black/35 border border-white/15 text-[13px] outline-none resize-y"
        />
        <div className="flex justify-end gap-2">
          <button
            type="button"
            onClick={() => setShowPasteDialog(false)}
            className="h-10 px-4 rounded-xl text-[13px] font-semibold hover:bg-white/10 cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="button"
            disabled={!pasteDraft.trim()}
            onClick={() => {
              saveCustomLyricsText(pasteDraft);
              setShowPasteDialog(false);
            }}
            style={{
              backgroundColor: NOW_PLAYING_COLORS.playSurface,
              color: NOW_PLAYING_COLORS.playIcon,
            }}
            className="h-10 px-5 rounded-xl text-[13px] font-bold disabled:opacity-40 cursor-pointer"
          >
            Save Lyrics
          </button>
        </div>
      </ExpandSurface>

      {currentSong && (
        <EditTrackMetadataDialog
          isOpen={showEditDialog}
          originRect={lyricsDialogOriginRect}
          song={currentSong}
          onDismiss={() => setShowEditDialog(false)}
          onSave={(title, artist, album, refetch) => {
            editTrackMetadata(currentSong.id, title, artist, album, refetch);
            setShowEditDialog(false);
          }}
        />
      )}
      </div>
    </div>
  );
};
