import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  LyricsContent,
  NowPlayingControlsAlignment,
  formatDuration,
} from '../types/music';
import {
  computeTargetAmplitude,
  isSeekBarMotionSettled,
  stepSeekBarMotion,
  type SeekBarMotionState,
} from '../utils/seekBarMotion';
import { prefersReducedMotion } from '../utils/expandTransition';

interface SquigglySeekBarProps {
  positionMs: number;
  durationMs: number;
  isPlaying: boolean;
  onSeek: (positionMs: number) => void;
  activeColor?: string;
  inactiveColor?: string;
  thumbColor?: string;
  showTimestamps?: boolean;
  timestampColor?: string;
  compact?: boolean;
  className?: string;
}

export const SquigglySeekBar: React.FC<SquigglySeekBarProps> = ({
  positionMs,
  durationMs,
  isPlaying,
  onSeek,
  activeColor = '#F5DF9E',
  inactiveColor = 'rgba(255, 255, 255, 0.25)',
  thumbColor = '#F5DF9E',
  showTimestamps = true,
  timestampColor = 'rgba(255, 255, 255, 0.78)',
  compact = false,
  className = '',
}) => {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [isScrubbing, setIsScrubbing] = useState(false);
  const [isHovered, setIsHovered] = useState(false);
  const [scrubFraction, setScrubFraction] = useState(0);
  const [canvasWidth, setCanvasWidth] = useState(0);

  const safeDuration = Math.max(durationMs, 1);
  const liveFraction = Math.max(0, Math.min(1, positionMs / safeDuration));
  const targetFraction = isScrubbing ? scrubFraction : liveFraction;
  const displayPosMs = isScrubbing ? Math.round(scrubFraction * safeDuration) : positionMs;

  const phaseRef = useRef(0);
  const lastFrameRef = useRef<number | null>(null);
  const motionRef = useRef<SeekBarMotionState>({
    amplitude: computeTargetAmplitude(isPlaying, false, compact),
    thumbActive: 0,
    waveSpeed: isPlaying ? 1 : 0,
    fraction: liveFraction,
  });
  const propsRef = useRef({
    isPlaying,
    isScrubbing,
    isHovered,
    compact,
    targetFraction,
    activeColor,
    inactiveColor,
    thumbColor,
  });
  propsRef.current = {
    isPlaying,
    isScrubbing,
    isHovered,
    compact,
    targetFraction,
    activeColor,
    inactiveColor,
    thumbColor,
  };

  const fractionFromPointer = (clientX: number) => {
    const el = containerRef.current;
    if (!el) return 0;
    const rect = el.getBoundingClientRect();
    const padding = 10;
    const usable = Math.max(1, rect.width - padding * 2);
    return Math.max(0, Math.min(1, (clientX - rect.left - padding) / usable));
  };

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    const updateWidth = () => {
      setCanvasWidth(el.getBoundingClientRect().width);
    };
    updateWidth();
    if (typeof ResizeObserver === 'undefined') return;
    const ro = new ResizeObserver(updateWidth);
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  useEffect(() => {
    if (!isScrubbing) return;
    const handleMove = (e: PointerEvent) => {
      setScrubFraction(fractionFromPointer(e.clientX));
    };
    const handleUp = (e: PointerEvent) => {
      const f = fractionFromPointer(e.clientX);
      setIsScrubbing(false);
      onSeek(Math.round(f * safeDuration));
    };
    window.addEventListener('pointermove', handleMove);
    window.addEventListener('pointerup', handleUp);
    window.addEventListener('pointercancel', handleUp);
    return () => {
      window.removeEventListener('pointermove', handleMove);
      window.removeEventListener('pointerup', handleUp);
      window.removeEventListener('pointercancel', handleUp);
    };
  }, [isScrubbing, onSeek, safeDuration]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const reduced = prefersReducedMotion();
    let rafId = 0;
    let cancelled = false;
    lastFrameRef.current = null;

    const drawFrame = (timestamp: number) => {
      if (cancelled) return;
      const p = propsRef.current;
      const dtSec =
        lastFrameRef.current === null
          ? 1 / 60
          : Math.min(0.05, Math.max(0.001, (timestamp - lastFrameRef.current) / 1000));
      lastFrameRef.current = timestamp;

      const target = {
        amplitude: reduced ? 0 : computeTargetAmplitude(p.isPlaying, p.isScrubbing, p.compact),
        thumbActive: p.isScrubbing ? 1 : p.isHovered ? 0.42 : 0,
        waveSpeed: reduced ? 0 : p.isPlaying && !p.isScrubbing ? 1 : 0,
        fraction: p.targetFraction,
      };

      motionRef.current = reduced
        ? target
        : stepSeekBarMotion(motionRef.current, target, dtSec, {
            immediateFraction: p.isScrubbing,
          });

      const { amplitude, thumbActive, waveSpeed, fraction } = motionRef.current;
      if (waveSpeed > 0.01) {
        phaseRef.current =
          (phaseRef.current + dtSec * Math.PI * 1.55 * waveSpeed) % (Math.PI * 200);
      }

      const dpr = window.devicePixelRatio || 1;
      const rect = canvas.getBoundingClientRect();
      const width = Math.max(100, Math.round(rect.width));
      const height = Math.max(28, Math.round(rect.height));

      if (canvas.width !== width * dpr || canvas.height !== height * dpr) {
        canvas.width = width * dpr;
        canvas.height = height * dpr;
      }

      ctx.save();
      ctx.scale(dpr, dpr);
      ctx.clearRect(0, 0, width, height);

      const pad = 10;
      const trackStart = pad;
      const trackEnd = width - pad;
      const centerY = height / 2;
      const thumbX = trackStart + (trackEnd - trackStart) * fraction;
      const baseLineWidth = p.compact ? 3.2 : 3.9;
      const lineWidth = baseLineWidth + thumbActive * (p.compact ? 0.8 : 1.1);
      const thumbGap = 6.5 + thumbActive * 2.2;

      // Inactive segment on right
      const inactiveStart = Math.min(trackEnd, thumbX + thumbGap);
      if (inactiveStart < trackEnd) {
        ctx.beginPath();
        ctx.strokeStyle = p.inactiveColor;
        ctx.lineWidth = lineWidth;
        ctx.lineCap = 'round';
        ctx.moveTo(inactiveStart, centerY);
        ctx.lineTo(trackEnd, centerY);
        ctx.stroke();

        // Subtle stop dot at right end
        ctx.beginPath();
        ctx.fillStyle = p.activeColor;
        ctx.arc(trackEnd, centerY, (p.compact ? 2.1 : 2.6) + thumbActive * 0.4, 0, Math.PI * 2);
        ctx.fill();
      }

      // Active expressive squiggly segment on left
      const activeEnd = Math.max(trackStart, thumbX - thumbGap);
      if (activeEnd > trackStart) {
        const wavelength = p.compact ? 22 : 26;
        const step = 2.2;

        ctx.beginPath();
        ctx.strokeStyle = p.activeColor;
        ctx.lineWidth = lineWidth;
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';

        for (let x = trackStart; x <= activeEnd; x += step) {
          const y =
            amplitude > 0.02
              ? centerY +
                amplitude *
                  Math.sin(((x - trackStart) / wavelength) * Math.PI * 2 - phaseRef.current)
              : centerY;
          if (x === trackStart) ctx.moveTo(x, y);
          else ctx.lineTo(x, y);
        }
        const endY =
          amplitude > 0.02
            ? centerY +
              amplitude *
                Math.sin(((activeEnd - trackStart) / wavelength) * Math.PI * 2 - phaseRef.current)
            : centerY;
        ctx.lineTo(activeEnd, endY);
        ctx.stroke();
      }

      // Soft halo glow when scrubbing/hovering
      if (thumbActive > 0.04) {
        ctx.beginPath();
        ctx.fillStyle = p.thumbColor;
        ctx.globalAlpha = 0.16 * thumbActive;
        ctx.arc(thumbX, centerY, (p.compact ? 11 : 14) * (0.75 + thumbActive * 0.35), 0, Math.PI * 2);
        ctx.fill();
        ctx.globalAlpha = 1;
      }

      // Smoothly morphing vertical rounded pill thumb
      const thumbW = (p.compact ? 3.8 : 4.2) + thumbActive * 1.6;
      const thumbH = (p.compact ? 15 : 18) + thumbActive * (p.compact ? 4 : 6);
      ctx.fillStyle = p.thumbColor;
      ctx.beginPath();
      ctx.roundRect(thumbX - thumbW / 2, centerY - thumbH / 2, thumbW, thumbH, thumbW / 2);
      ctx.fill();

      ctx.restore();

      const needsMoreFrames =
        !reduced &&
        ((p.isPlaying && !p.isScrubbing) || !isSeekBarMotionSettled(motionRef.current, target));
      if (needsMoreFrames) {
        rafId = window.requestAnimationFrame(drawFrame);
      }
    };

    rafId = window.requestAnimationFrame(drawFrame);
    return () => {
      cancelled = true;
      if (rafId) window.cancelAnimationFrame(rafId);
    };
  }, [
    activeColor,
    canvasWidth,
    compact,
    inactiveColor,
    isHovered,
    isPlaying,
    isScrubbing,
    liveFraction,
    scrubFraction,
    thumbColor,
  ]);

  const pad = 10;
  const usableW = Math.max(0, canvasWidth - pad * 2);
  const bubbleLeftPx = pad + usableW * (isScrubbing ? scrubFraction : liveFraction);

  return (
    <div className={`relative w-full select-none ${className}`}>
      {/* Floating Expressive Scrub Timestamp Bubble */}
      {!compact && (
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -top-7 z-20 px-2.5 py-0.5 rounded-full text-[11px] font-extrabold tabular-nums shadow-lg border border-white/15 backdrop-blur-md"
          style={{
            left: `${Math.max(26, Math.min(Math.max(26, canvasWidth - 26), bubbleLeftPx))}px`,
            backgroundColor: thumbColor,
            color: '#2A1210',
            opacity: isScrubbing ? 1 : 0,
            transform: `translate3d(-50%, ${isScrubbing ? 0 : 8}px, 0) scale(${
              isScrubbing ? 1 : 0.8
            })`,
            transition: isScrubbing
              ? 'opacity 140ms ease, transform 200ms cubic-bezier(0.22, 1, 0.36, 1)'
              : 'opacity 180ms ease, transform 180ms cubic-bezier(0.4, 0, 1, 1)',
          }}
        >
          {formatDuration(displayPosMs)}
        </div>
      )}

      <div
        ref={containerRef}
        role="slider"
        aria-label="Seek audio position"
        aria-valuemin={0}
        aria-valuemax={safeDuration}
        aria-valuenow={displayPosMs}
        tabIndex={0}
        onPointerEnter={() => setIsHovered(true)}
        onPointerLeave={() => setIsHovered(false)}
        onPointerDown={(e) => {
          e.preventDefault();
          const f = fractionFromPointer(e.clientX);
          setScrubFraction(f);
          setIsScrubbing(true);
        }}
        onKeyDown={(e) => {
          if (e.key === 'ArrowRight') {
            onSeek(Math.min(safeDuration, positionMs + 5000));
          } else if (e.key === 'ArrowLeft') {
            onSeek(Math.max(0, positionMs - 5000));
          }
        }}
        className={`w-full cursor-pointer touch-none flex items-center ${
          compact ? 'h-8' : 'h-10'
        }`}
      >
        <canvas ref={canvasRef} className="w-full h-full block" />
      </div>

      {showTimestamps && (
        <div
          className="flex items-center justify-between px-2.5 -mt-0.5 text-[11px] tabular-nums transition-opacity duration-300"
          style={{
            color: timestampColor,
            opacity: isScrubbing ? 1 : isPlaying ? 0.92 : 0.68,
          }}
        >
          <span
            className="transition-all duration-200"
            style={{
              color: isScrubbing ? activeColor : undefined,
              fontWeight: isScrubbing ? 800 : 600,
              transform: isScrubbing ? 'scale(1.06)' : 'scale(1)',
              transformOrigin: 'left center',
            }}
          >
            {formatDuration(displayPosMs)}
          </span>
          <span className="font-semibold">{formatDuration(durationMs)}</span>
        </div>
      )}
    </div>
  );
};

interface CurrentLyricPreviewStripProps {
  lyricsContent: LyricsContent | null;
  positionMs: number;
  alignment: NowPlayingControlsAlignment;
  accentColor: string;
  onOpenLyrics: (originEl?: HTMLElement | null) => void;
}

export const CurrentLyricPreviewStrip: React.FC<CurrentLyricPreviewStripProps> = ({
  lyricsContent,
  positionMs,
  alignment,
  accentColor,
  onOpenLyrics,
}) => {
  const activeLine = useMemo(() => {
    if (!lyricsContent) return null;
    if (lyricsContent.syncedLines.length > 0) {
      let active = lyricsContent.syncedLines.find((l) => l.text.trim().length > 0) ?? null;
      for (const line of lyricsContent.syncedLines) {
        if (line.timeMs <= positionMs + 250 && line.text.trim().length > 0) {
          active = line;
        }
      }
      return active?.text.trim() ?? null;
    }
    const firstPlain = lyricsContent.plainLyrics
      .split(/\r?\n/)
      .map((l) => l.trim())
      .find(Boolean);
    return firstPlain ?? null;
  }, [lyricsContent, positionMs]);

  if (!activeLine) return null;

  const textAlignClass =
    alignment === NowPlayingControlsAlignment.CENTER
      ? 'text-center justify-center'
      : alignment === NowPlayingControlsAlignment.RIGHT
      ? 'text-right justify-end'
      : 'text-left justify-start';

  return (
    <button
      type="button"
      onClick={(e) => onOpenLyrics(e.currentTarget)}
      className={`w-full px-3.5 py-2 rounded-2xl bg-black/20 hover:bg-black/30 active:scale-[0.985] transition-all flex items-center gap-2 cursor-pointer ${textAlignClass}`}
    >
      <span
        key={activeLine}
        className="text-[13px] font-semibold leading-snug line-clamp-1 animate-[fadeIn_0.28s_ease-out]"
        style={{ color: accentColor }}
      >
        “{activeLine}”
      </span>
    </button>
  );
};
