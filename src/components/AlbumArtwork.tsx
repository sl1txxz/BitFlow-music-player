import React, { useEffect, useState } from 'react';
import { Music } from 'lucide-react';
import { useResolvedArtUri } from '../services/nativeMusic';

interface AlbumArtworkProps {
  artUri: string | null | undefined;
  title: string;
  sizeClassName?: string;
  roundedClassName?: string;
  iconSize?: number;
  size?: number;
  albumId?: number | null;
  songId?: number | null;
  filePath?: string | null;
  className?: string;
  style?: React.CSSProperties;
}

export const AlbumArtwork: React.FC<AlbumArtworkProps> = ({
  artUri,
  title,
  sizeClassName = 'w-12 h-12',
  roundedClassName = 'rounded-xl',
  iconSize = 20,
  size = 320,
  albumId,
  songId,
  filePath,
  className = '',
  style,
}) => {
  const [failedUri, setFailedUri] = useState<string | null>(null);
  const effectiveUri = useResolvedArtUri(artUri, size, { albumId, songId, filePath });

  useEffect(() => {
    setFailedUri(null);
  }, [effectiveUri]);

  const showImage = Boolean(effectiveUri) && failedUri !== effectiveUri;

  return (
    <div
      className={`relative overflow-hidden shrink-0 flex items-center justify-center bg-[var(--ex-missing-art-bg)] ${sizeClassName} ${roundedClassName} ${className}`}
      style={style}
    >
      {showImage ? (
        <img
          src={effectiveUri ?? undefined}
          alt={title}
          referrerPolicy="no-referrer"
          loading="lazy"
          onError={() => setFailedUri(effectiveUri ?? null)}
          className="w-full h-full object-cover select-none"
          draggable={false}
        />
      ) : (
        <Music
          size={iconSize}
          className="text-[#8C8D96] shrink-0"
          strokeWidth={1.9}
          aria-hidden="true"
        />
      )}
    </div>
  );
};
