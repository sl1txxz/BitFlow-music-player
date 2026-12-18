import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  LyricsContent,
  NowPlayingControlsAlignment,
  formatDuration,
} from '../types/music';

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
  const [scrubFraction, setScrubFraction] = useState(0);
  const phaseRef = useRef(0);
  const lastFrameRef = useRef<number | null>(null);

  const safeDuration = Math.max(durationMs, 1);
  const liveFraction = Math.max(0, Math.min(1, positionMs / safeDuration));
  const displayFraction = isScrubbing ? scrubFraction : liveFraction;
  const displayPosMs = isScrubbing ? Math.round(scrubFraction * safeDuration) : positionMs;

  const fractionFromPointer = (clientX: number) => {
    const el = containerRef.current;
    if (!el) return 0;
    const rect = el.getBoundingClientRect();
    const padding = 10;
    const usable = Math.max(1, rect.width - padding * 2);
    return Math.max(0, Math.min(1, (clientX - rect.left - padding) / usable));
  };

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

    let rafId = 0;
    let cancelled = false;

    const drawFrame = (timestamp: number) => {
      if (cancelled) return;
      const dpr = window.devicePixelRatio || 1;
      const rect = canvas.getBoundingClientRect();
      const width = Math.max(100, Math.round(rect.width));
      const height = Math.max(24, Math.round(rect.height));

      if (canvas.width !== width * dpr || canvas.height !== height * dpr) {
        canvas.width = width * dpr;
        canvas.height = height * dpr;
      }

      if (lastFrameRef.current !== null && isPlaying && !isScrubbing) {
        const dt = (timestamp - lastFrameRef.current) / 1000;
        phaseRef.current = (phaseRef.current + dt * Math.PI * 1.45) % (Math.PI * 200);
      }
      lastFrameRef.current = timestamp;

      ctx.save();
      ctx.scale(dpr, dpr);
      ctx.clearRect(0, 0, width, height);

      const pad = 10;
      const trackStart = pad;
      const trackEnd = width - pad;
      const centerY = height / 2;
      const thumbX = trackStart + (trackEnd - trackStart) * displayFraction;

      // Inactive segment on right
      const inactiveStart = Math.min(trackEnd, thumbX + 7);
      if (inactiveStart < trackEnd) {
        ctx.beginPath();
        ctx.strokeStyle = inactiveColor;
        ctx.lineWidth = compact ? 3.2 : 3.8;
        ctx.lineCap = 'round';
        ctx.moveTo(inactiveStart, centerY);
        ctx.lineTo(trackEnd, centerY);
        ctx.stroke();

        // Stop dot at right end
        ctx.beginPath();
        ctx.fillStyle = activeColor;
        ctx.arc(trackEnd, centerY, compact ? 2.2 : 2.6, 0, Math.PI * 2);
        ctx.fill();
      }

      // Active squiggly segment on left
      const activeEnd = Math.max(trackStart, thumbX - 7);
      if (activeEnd > trackStart) {
        const amplitude = isPlaying && !isScrubbing ? (compact ? 2.6 : 3.3) : 0;
        const wavelength = compact ? 22 : 26;
        const step = 2.5;

        ctx.beginPath();
        ctx.strokeStyle = activeColor;
        ctx.lineWidth = compact ? 3.2 : 3.8;
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';

        for (let x = trackStart; x <= activeEnd; x += step) {
          const y =
            centerY +
            amplitude * Math.sin(((x - trackStart) / wavelength) * Math.PI * 2 - phaseRef.current);
          if (x === trackStart) ctx.moveTo(x, y);
          else ctx.lineTo(x, y);
        }
        const endY =
          centerY +
          amplitude *
            Math.sin(((activeEnd - trackStart) / wavelength) * Math.PI * 2 - phaseRef.current);
        ctx.lineTo(activeEnd, endY);
        ctx.stroke();
      }

      // Vertical rounded pill thumb
      const thumbW = isScrubbing ? 5.5 : 4.2;
      const thumbH = isScrubbing ? (compact ? 18 : 22) : compact ? 15 : 18;
      ctx.fillStyle = thumbColor;
      ctx.beginPath();
      const rx = thumbX - thumbW / 2;
      const ry = centerY - thumbH / 2;
      const r = thumbW / 2;
      ctx.roundRect(rx, ry, thumbW, thumbH, r);
      ctx.fill();

      ctx.restore();

      if (isPlaying && !isScrubbing) {
        rafId = window.requestAnimationFrame(drawFrame);
      }
    };

    rafId = window.requestAnimationFrame(drawFrame);
    return () => {
      cancelled = true;
      if (rafId) window.cancelAnimationFrame(rafId);
    };
  }, [activeColor, compact, displayFraction, inactiveColor, isPlaying, isScrubbing, thumbColor]);

  return (
    <div className={`w-full select-none ${className}`}>
      <div
        ref={containerRef}
        role="slider"
        aria-label="Seek audio position"
        aria-valuemin={0}
        aria-valuemax={safeDuration}
        aria-valuenow={displayPosMs}
        tabIndex={0}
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
          compact ? 'h-7' : 'h-9'
        }`}
      >
        <canvas ref={canvasRef} className="w-full h-full block" />
      </div>
      {showTimestamps && (
        <div
          className="flex items-center justify-between px-2.5 -mt-0.5 text-[11px] font-medium tabular-nums"
          style={{ color: timestampColor }}
        >
          <span>{formatDuration(displayPosMs)}</span>
          <span>{formatDuration(durationMs)}</span>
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
        className="text-[13px] font-semibold leading-snug line-clamp-1"
        style={{ color: accentColor }}
      >
        “{activeLine}”
      </span>
    </button>
  );
};
