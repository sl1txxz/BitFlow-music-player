import React, { useEffect, useRef, useState } from 'react';
import { ChevronUp, Pause, Play, SkipBack, SkipForward } from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { NOW_PLAYING_COLORS, extractDarkTintFromArt } from '../services/themePalette';
import { AlbumArtwork } from '../components/AlbumArtwork';

interface MiniPlayerBarProps {
  isExpanded?: boolean;
  onExpand: (originEl?: HTMLElement | null) => void;
}

const SWIPE_THRESHOLD_PX = 56;
const FLICK_MIN_PX = 32;
const FLICK_MAX_MS = 260;

export const MiniPlayerBar: React.FC<MiniPlayerBarProps> = ({
  isExpanded = false,
  onExpand,
}) => {
  const { playbackState, togglePlayPause, skipNext, skipPrevious } = useEchoX();
  const { currentSong, isPlaying, positionMs, durationMs, queue, currentIndex, shuffleEnabled } =
    playbackState;

  const [bgColor, setBgColor] = useState(NOW_PLAYING_COLORS.miniPlayerDefaultBerry);
  const barRef = useRef<HTMLDivElement | null>(null);
  const pointerStartRef = useRef<{
    x: number;
    y: number;
    time: number;
    pointerId: number;
    axis: 'x' | 'y' | null;
  } | null>(null);
  const [dragOffsetX, setDragOffsetX] = useState(0);
  const [dragOffsetY, setDragOffsetY] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  const [trackSlideDir, setTrackSlideDir] = useState<'next' | 'prev' | null>(null);

  useEffect(() => {
    let cancelled = false;
    if (currentSong?.artUri) {
      extractDarkTintFromArt(currentSong.artUri).then((tint) => {
        if (!cancelled) {
          setBgColor(tint ?? NOW_PLAYING_COLORS.miniPlayerDefaultBerry);
        }
      });
    } else {
      setBgColor(NOW_PLAYING_COLORS.miniPlayerDefaultBerry);
    }
    return () => {
      cancelled = true;
    };
  }, [currentSong?.artUri]);

  useEffect(() => {
    if (!trackSlideDir) return;
    const t = window.setTimeout(() => setTrackSlideDir(null), 400);
    return () => window.clearTimeout(t);
  }, [currentSong?.id, trackSlideDir]);

  if (!currentSong) return null;

  const progressPct =
    durationMs > 0 ? Math.max(0, Math.min(100, (positionMs / durationMs) * 100)) : 0;

  const liftScale = isExpanded ? 1.04 : 1;
  const expandTranslateY = isExpanded ? -18 : dragOffsetY;

  const prevSong =
    queue.length > 0
      ? queue[currentIndex > 0 ? currentIndex - 1 : queue.length - 1]
      : null;
  const nextSong =
    queue.length > 0 && !shuffleEnabled
      ? queue[(currentIndex + 1) % queue.length]
      : null;

  const swipeProgress = Math.min(1, Math.abs(dragOffsetX) / SWIPE_THRESHOLD_PX);
  const showPrevHint = dragOffsetX > 14;
  const showNextHint = dragOffsetX < -14;
  const swipeCommittedReady = Math.abs(dragOffsetX) >= SWIPE_THRESHOLD_PX;

  const prevLabel = positionMs > 3000 ? 'Restart' : prevSong ? prevSong.title : 'Previous';
  const nextLabel = shuffleEnabled ? 'Shuffle Next' : nextSong ? nextSong.title : 'Next';

  const resetDragState = (el?: HTMLElement | null, pointerId?: number) => {
    if (el && typeof pointerId === 'number') {
      try {
        if (el.hasPointerCapture(pointerId)) {
          el.releasePointerCapture(pointerId);
        }
      } catch {
        // ignore if already released
      }
    }
    pointerStartRef.current = null;
    setIsDragging(false);
    setDragOffsetX(0);
    setDragOffsetY(0);
  };

  const previewSong = showPrevHint
    ? positionMs > 3000
      ? currentSong
      : prevSong
    : showNextHint && !shuffleEnabled
    ? nextSong
    : null;

  return (
    <div
      className={`relative w-full max-w-xl mx-auto ${
        isExpanded ? 'pointer-events-none' : ''
      }`}
    >
      {/* Floating Previous / Next song preview ABOVE the mini player */}
      {!isExpanded && (showPrevHint || showNextHint) && (
        <div
          aria-hidden="true"
          className={`pointer-events-none absolute bottom-full mb-2.5 inset-x-0 z-20 flex ${
            showPrevHint ? 'justify-start' : 'justify-end'
          }`}
          style={{
            opacity: Math.min(1, swipeProgress * 1.15),
            transform: `translate3d(${dragOffsetX * 0.16}px, ${Math.max(
              -4,
              -swipeProgress * 4
            )}px, 0) scale(${0.94 + Math.min(0.06, swipeProgress * 0.06)})`,
          }}
        >
          <div
            className={`flex items-center gap-2.5 max-w-[260px] rounded-2xl px-3 py-2 shadow-2xl backdrop-blur-md border transition-colors duration-150 ${
              swipeCommittedReady
                ? 'bg-white text-black border-white'
                : 'bg-black/80 text-white border-white/15'
            }`}
          >
            {showPrevHint && (
              <SkipBack size={14} fill="currentColor" className="shrink-0" />
            )}

            {previewSong && (
              <AlbumArtwork
                artUri={previewSong.artUri}
                title={previewSong.title}
                sizeClassName="w-7 h-7"
                roundedClassName="rounded-lg"
                iconSize={13}
                className="shrink-0"
              />
            )}

            <div className="min-w-0 flex-1">
              <div
                className={`text-[10px] font-extrabold uppercase tracking-wider leading-none ${
                  swipeCommittedReady ? 'text-black/60' : 'text-white/60'
                }`}
              >
                {showPrevHint
                  ? positionMs > 3000
                    ? 'Restart'
                    : 'Previous'
                  : shuffleEnabled
                  ? 'Shuffle'
                  : 'Next'}
              </div>
              <div className="text-[12px] font-bold truncate leading-tight mt-0.5">
                {showPrevHint ? prevLabel : nextLabel}
              </div>
            </div>

            {showNextHint && (
              <SkipForward size={14} fill="currentColor" className="shrink-0" />
            )}
          </div>
        </div>
      )}

      <div
        ref={barRef}
        className={`relative animate-mini-player-enter w-full rounded-[24px] overflow-hidden shadow-2xl border border-white/12 select-none touch-pan-y ${
          isExpanded
            ? 'pointer-events-none opacity-0'
            : 'opacity-100 hover:scale-[1.01] active:scale-[0.985]'
        }`}
        style={{
          backgroundColor: bgColor,
          transform: `translate3d(${dragOffsetX * 0.35}px, ${expandTranslateY}px, 0) scale(${liftScale})`,
          transition: isDragging
            ? 'opacity 220ms ease'
            : 'transform 380ms cubic-bezier(0.22, 1, 0.36, 1), opacity 260ms ease, background-color 350ms ease',
        }}
        onPointerDown={(e) => {
          if (e.button !== 0 && e.pointerType === 'mouse') return;
          if ((e.target as HTMLElement).closest('button[data-control="true"]')) return;
          pointerStartRef.current = {
            x: e.clientX,
            y: e.clientY,
            time: performance.now(),
            pointerId: e.pointerId,
            axis: null,
          };
          setIsDragging(true);
        }}
        onPointerMove={(e) => {
          const start = pointerStartRef.current;
          if (!start) return;
          const dx = e.clientX - start.x;
          const dy = e.clientY - start.y;

          if (!start.axis) {
            if (Math.abs(dx) > 8 && Math.abs(dx) >= Math.abs(dy)) {
              start.axis = 'x';
              try {
                e.currentTarget.setPointerCapture(e.pointerId);
              } catch {
                // ignore unsupported pointer capture
              }
            } else if (dy < -8 && Math.abs(dy) > Math.abs(dx)) {
              start.axis = 'y';
              try {
                e.currentTarget.setPointerCapture(e.pointerId);
              } catch {
                // ignore unsupported pointer capture
              }
            }
          }

          if (start.axis === 'x') {
            const clamped = Math.max(-110, Math.min(110, dx));
            setDragOffsetX(clamped);
            setDragOffsetY(0);
          } else if (start.axis === 'y' && dy < 0) {
            setDragOffsetY(Math.max(-40, dy * 0.55));
            setDragOffsetX(0);
          }
        }}
        onPointerUp={(e) => {
          const start = pointerStartRef.current;
          if (!start) return;
          const dx = e.clientX - start.x;
          const dy = e.clientY - start.y;
          const elapsed = performance.now() - start.time;
          const axis = start.axis;
          resetDragState(e.currentTarget, start.pointerId);

          if (axis === 'y' || (dy < -28 && Math.abs(dy) > Math.abs(dx))) {
            if (dy < -28) {
              onExpand(barRef.current);
            }
            return;
          }

          const isNextSwipe =
            dx <= -SWIPE_THRESHOLD_PX ||
            (dx <= -FLICK_MIN_PX && elapsed <= FLICK_MAX_MS && Math.abs(dx) > Math.abs(dy));
          const isPrevSwipe =
            dx >= SWIPE_THRESHOLD_PX ||
            (dx >= FLICK_MIN_PX && elapsed <= FLICK_MAX_MS && Math.abs(dx) > Math.abs(dy));

          if (isNextSwipe) {
            setTrackSlideDir('next');
            skipNext();
          } else if (isPrevSwipe) {
            setTrackSlideDir('prev');
            skipPrevious();
          } else if (Math.abs(dx) < 10 && Math.abs(dy) < 10) {
            onExpand(barRef.current);
          }
        }}
        onPointerCancel={(e) => {
          const start = pointerStartRef.current;
          resetDragState(e.currentTarget, start?.pointerId);
        }}
      >
        <div className="px-3 py-2.5 flex items-center gap-3 cursor-pointer group">
          <div
            key={currentSong.id}
            className={`flex-1 min-w-0 flex items-center gap-3 ${
              trackSlideDir === 'next'
                ? 'animate-track-swap-next'
                : trackSlideDir === 'prev'
                ? 'animate-track-swap-prev'
                : ''
            }`}
            style={{
              transform: `translate3d(${dragOffsetX * 0.55}px, 0, 0)`,
              opacity: Math.max(0.45, 1 - swipeProgress * 0.4),
              transition: isDragging
                ? 'none'
                : 'transform 340ms cubic-bezier(0.22, 1, 0.36, 1), opacity 240ms ease',
            }}
          >
            <div className="relative shrink-0">
              <AlbumArtwork
                artUri={currentSong.artUri}
                title={currentSong.title}
                sizeClassName="w-11 h-11"
                roundedClassName="rounded-[14px]"
                iconSize={19}
                className="transition-transform duration-300 group-hover:scale-105"
              />
              <span
                aria-hidden="true"
                className="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-black/55 text-white/90 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-200"
              >
                <ChevronUp size={11} />
              </span>
            </div>

            <div className="flex-1 min-w-0">
              <div className="text-[14px] font-bold text-white truncate leading-tight">
                {currentSong.title}
              </div>
              <div className="text-[12px] text-white/75 truncate mt-0.5">
                {currentSong.artist}
              </div>
            </div>
          </div>

        <div className="flex items-center gap-1.5 shrink-0 relative z-20">
          <button
            type="button"
            data-control="true"
            aria-label={isPlaying ? 'Pause' : 'Play'}
            onClick={(e) => {
              e.stopPropagation();
              togglePlayPause();
            }}
            style={{
              backgroundColor: NOW_PLAYING_COLORS.playSurface,
              color: NOW_PLAYING_COLORS.playIcon,
            }}
            className={`w-10 h-10 flex items-center justify-center transition-all duration-200 active:scale-90 cursor-pointer ${
              isPlaying ? 'rounded-[13px]' : 'rounded-full'
            }`}
          >
            {isPlaying ? (
              <Pause size={18} fill="currentColor" />
            ) : (
              <Play size={18} fill="currentColor" className="ml-0.5" />
            )}
          </button>

          <button
            type="button"
            data-control="true"
            aria-label="Next track"
            onClick={(e) => {
              e.stopPropagation();
              setTrackSlideDir('next');
              skipNext();
            }}
            className="w-10 h-10 rounded-full bg-white/15 text-white flex items-center justify-center hover:bg-white/25 active:scale-90 transition-all cursor-pointer"
          >
            <SkipForward size={17} fill="currentColor" />
          </button>
        </div>
      </div>

        {/* Bottom Progress Bar */}
        <div className="w-full h-[2.5px] bg-white/15">
          <div
            className="h-full transition-all duration-150"
            style={{
              width: `${progressPct}%`,
              backgroundColor: NOW_PLAYING_COLORS.playSurface,
            }}
          />
        </div>
      </div>
    </div>
  );
};

