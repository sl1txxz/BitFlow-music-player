import React, { useEffect, useRef, useState } from 'react';
import { Pause, Play, SkipForward } from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { NOW_PLAYING_COLORS, extractDarkTintFromArt } from '../services/themePalette';
import { AlbumArtwork } from '../components/AlbumArtwork';

interface MiniPlayerBarProps {
  onExpand: () => void;
}

export const MiniPlayerBar: React.FC<MiniPlayerBarProps> = ({ onExpand }) => {
  const { playbackState, togglePlayPause, skipNext, skipPrevious } = useEchoX();
  const { currentSong, isPlaying, positionMs, durationMs } = playbackState;

  const [bgColor, setBgColor] = useState(NOW_PLAYING_COLORS.miniPlayerDefaultBerry);
  const pointerStartX = useRef<number | null>(null);
  const [dragOffsetX, setDragOffsetX] = useState(0);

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

  if (!currentSong) return null;

  const progressPct =
    durationMs > 0 ? Math.max(0, Math.min(100, (positionMs / durationMs) * 100)) : 0;

  return (
    <div
      className="w-full max-w-xl mx-auto rounded-[24px] overflow-hidden shadow-2xl border border-white/10 select-none transition-transform duration-150"
      style={{
        backgroundColor: bgColor,
        transform: `translateX(${dragOffsetX}px)`,
      }}
      onPointerDown={(e) => {
        if ((e.target as HTMLElement).closest('button[data-control="true"]')) return;
        pointerStartX.current = e.clientX;
      }}
      onPointerMove={(e) => {
        if (pointerStartX.current === null) return;
        const delta = e.clientX - pointerStartX.current;
        if (Math.abs(delta) > 8) {
          setDragOffsetX(Math.max(-90, Math.min(90, delta)));
        }
      }}
      onPointerUp={(e) => {
        if (pointerStartX.current === null) return;
        const delta = e.clientX - pointerStartX.current;
        pointerStartX.current = null;
        setDragOffsetX(0);
        if (delta < -60) {
          skipNext();
        } else if (delta > 60) {
          skipPrevious();
        } else if (Math.abs(delta) < 10) {
          onExpand();
        }
      }}
      onPointerCancel={() => {
        pointerStartX.current = null;
        setDragOffsetX(0);
      }}
    >
      <div className="px-3 py-2.5 flex items-center gap-3 cursor-pointer">
        <AlbumArtwork
          artUri={currentSong.artUri}
          title={currentSong.title}
          sizeClassName="w-11 h-11"
          roundedClassName="rounded-[14px]"
          iconSize={19}
        />

        <div className="flex-1 min-w-0">
          <div className="text-[14px] font-bold text-white truncate leading-tight">
            {currentSong.title}
          </div>
          <div className="text-[12px] text-white/75 truncate mt-0.5">
            {currentSong.artist}
          </div>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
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
            className={`w-10 h-10 flex items-center justify-center transition-all active:scale-95 cursor-pointer ${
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
              skipNext();
            }}
            className="w-10 h-10 rounded-full bg-white/15 text-white flex items-center justify-center hover:bg-white/25 active:scale-95 transition-all cursor-pointer"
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
  );
};
