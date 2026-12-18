import { AppThemeMode } from '../types/music';

export interface AlbumArtPalette {
  seed: string;
  vibrant: string;
  darkSurface: string;
  accent: string;
}

export interface ExpressiveNowPlayingPalette {
  bgTop: string;
  bgBottom: string;
  pillAccent: string;
  onPillAccent: string;
  titleColor: string;
  subtitleColor: string;
  seekActive: string;
  seekInactive: string;
  dockBg: string;
  dockInactiveBtn: string;
  menuBg: string;
}

export const NOW_PLAYING_COLORS = {
  berryBase: '#4C1C1A',
  berryDeep: '#341211',
  controlSurface: '#662926',
  playSurface: '#F5DF9E',
  playIcon: '#3A1512',
  dockBackground: '#2D100F',
  dockButton: '#4A1D1B',
  miniPlayerDefaultBerry: '#6E2421',
  lyricsBackCircleBg: '#1F0E0D',
  lyricsPlaySquircleSurface: '#ECDBA2',
  lyricsPlaySquircleIcon: '#3A2F0C',
  lyricsFloatingDockBg: '#190C0B',
};

const DARK_THEME_VARS: Record<string, string> = {
  '--ex-bg': '#160D0C',
  '--ex-bg-deep': '#100807',
  '--ex-surface': '#1C100F',
  '--ex-surface-lowest': '#110908',
  '--ex-surface-low': '#231413',
  '--ex-surface-container': '#2C1A18',
  '--ex-surface-high': '#38211E',
  '--ex-surface-highest': '#462A26',

  '--ex-primary': '#FF897D',
  '--ex-on-primary': '#5D110E',
  '--ex-primary-container': '#B93F3A',
  '--ex-on-primary-container': '#FFEFEA',

  '--ex-secondary': '#ECDBA2',
  '--ex-on-secondary': '#3A2F0C',
  '--ex-secondary-container': '#583A27',
  '--ex-on-secondary-container': '#F6E7B9',

  '--ex-tertiary': '#D4ABAA',
  '--ex-on-tertiary': '#471C19',
  '--ex-tertiary-container': '#6B2A26',
  '--ex-on-tertiary-container': '#FFDAD6',

  '--ex-on-surface': '#FAF0E6',
  '--ex-on-surface-variant': '#D7C2B9',
  '--ex-outline': '#9C847C',
  '--ex-outline-variant': '#4D3531',

  '--ex-shuffle-card': '#B93F3A',
  '--ex-shuffle-content': '#FFFFFF',
  '--ex-recent-card': '#6B3A26',
  '--ex-recent-content': '#FFFFFF',
  '--ex-favorites-card': '#422624',
  '--ex-favorites-content': '#FFFFFF',
  '--ex-most-played-card': '#8C2F2B',
  '--ex-most-played-content': '#FFFFFF',
  '--ex-sync-bg': '#4E2D29',
  '--ex-sync-content': '#FFFFFF',
  '--ex-add-bg': '#B93F3A',
  '--ex-add-content': '#FFFFFF',
  '--ex-settings-bg': '#B93F3A',
  '--ex-settings-icon': '#FFEFEA',
  '--ex-song-card-bg': '#38211E',
  '--ex-song-card-more-bg': '#462A26',
  '--ex-pill-inactive-bg': '#2C1A18',
  '--ex-library-bg-top': '#160D0C',
  '--ex-library-bg-bottom': '#100807',
  '--ex-missing-art-bg': '#34363E',
};

const LIGHT_THEME_VARS: Record<string, string> = {
  '--ex-bg': '#FFF8EB',
  '--ex-bg-deep': '#FAF0DA',
  '--ex-surface': '#FFF8EB',
  '--ex-surface-lowest': '#FFFFFF',
  '--ex-surface-low': '#FAF0DA',
  '--ex-surface-container': '#F3E5C8',
  '--ex-surface-high': '#EBD9B6',
  '--ex-surface-highest': '#E2CCA4',

  '--ex-primary': '#C54640',
  '--ex-on-primary': '#FFFFFF',
  '--ex-primary-container': '#FFDAD4',
  '--ex-on-primary-container': '#4E100D',

  '--ex-secondary': '#77562B',
  '--ex-on-secondary': '#FFFFFF',
  '--ex-secondary-container': '#F3DFB3',
  '--ex-on-secondary-container': '#33210B',

  '--ex-tertiary': '#8C4A43',
  '--ex-on-tertiary': '#FFFFFF',
  '--ex-tertiary-container': '#FFDAD6',
  '--ex-on-tertiary-container': '#3B120E',

  '--ex-on-surface': '#2B1715',
  '--ex-on-surface-variant': '#644743',
  '--ex-outline': '#91716C',
  '--ex-outline-variant': '#DDC5B1',

  '--ex-shuffle-card': '#FFDAD4',
  '--ex-shuffle-content': '#2B1715',
  '--ex-recent-card': '#F6E3AE',
  '--ex-recent-content': '#2B1715',
  '--ex-favorites-card': '#F3E5CE',
  '--ex-favorites-content': '#2B1715',
  '--ex-most-played-card': '#F5CFC9',
  '--ex-most-played-content': '#2B1715',
  '--ex-sync-bg': '#F3E0B8',
  '--ex-sync-content': '#2B1715',
  '--ex-add-bg': '#FFDAD4',
  '--ex-add-content': '#2B1715',
  '--ex-settings-bg': '#FFDAD4',
  '--ex-settings-icon': '#9E2B26',
  '--ex-song-card-bg': '#FFFFFF',
  '--ex-song-card-more-bg': '#F3E5C8',
  '--ex-pill-inactive-bg': '#F3E5C8',
  '--ex-library-bg-top': '#FFF8EB',
  '--ex-library-bg-bottom': '#FAF0DA',
  '--ex-missing-art-bg': '#E1E2E8',
};

function hexToRgb(hex: string): [number, number, number] {
  const clean = hex.replace('#', '');
  const n = parseInt(clean.length === 3 ? clean.replace(/(.)/g, '$1$1') : clean, 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}

function rgbToHex(r: number, g: number, b: number): string {
  const clamp = (v: number) => Math.max(0, Math.min(255, Math.round(v)));
  return (
    '#' +
    [clamp(r), clamp(g), clamp(b)]
      .map((x) => x.toString(16).padStart(2, '0'))
      .join('')
  );
}

export function lerpHex(hexA: string, hexB: string, t: number): string {
  const [r1, g1, b1] = hexToRgb(hexA);
  const [r2, g2, b2] = hexToRgb(hexB);
  const f = Math.max(0, Math.min(1, t));
  return rgbToHex(r1 + (r2 - r1) * f, g1 + (g2 - g1) * f, b1 + (b2 - b1) * f);
}

function rgbToHsv(r: number, g: number, b: number): [number, number, number] {
  const rn = r / 255;
  const gn = g / 255;
  const bn = b / 255;
  const max = Math.max(rn, gn, bn);
  const min = Math.min(rn, gn, bn);
  const d = max - min;
  let h = 0;
  if (d !== 0) {
    if (max === rn) h = ((gn - bn) / d) % 6;
    else if (max === gn) h = (bn - rn) / d + 2;
    else h = (rn - gn) / d + 4;
    h *= 60;
    if (h < 0) h += 360;
  }
  const s = max === 0 ? 0 : d / max;
  return [h, s, max];
}

function hsvToHex(h: number, s: number, v: number): string {
  const c = v * s;
  const x = c * (1 - Math.abs(((h / 60) % 2) - 1));
  const m = v - c;
  let rn = 0;
  let gn = 0;
  let bn = 0;
  if (h < 60) [rn, gn, bn] = [c, x, 0];
  else if (h < 120) [rn, gn, bn] = [x, c, 0];
  else if (h < 180) [rn, gn, bn] = [0, c, x];
  else if (h < 240) [rn, gn, bn] = [0, x, c];
  else if (h < 300) [rn, gn, bn] = [x, 0, c];
  else [rn, gn, bn] = [c, 0, x];
  return rgbToHex((rn + m) * 255, (gn + m) * 255, (bn + m) * 255);
}

function relativeLuminance(hex: string): number {
  const [r, g, b] = hexToRgb(hex).map((c) => {
    const s = c / 255;
    return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

const paletteCache = new Map<string, AlbumArtPalette>();
const darkTintCache = new Map<string, string>();

function loadImagePixels(artUri: string): Promise<Uint8ClampedArray | null> {
  return new Promise((resolve) => {
    const img = new Image();
    if (artUri.startsWith('http')) {
      img.crossOrigin = 'anonymous';
    }
    img.onload = () => {
      try {
        const size = 24;
        const canvas = document.createElement('canvas');
        canvas.width = size;
        canvas.height = size;
        const ctx = canvas.getContext('2d');
        if (!ctx) {
          resolve(null);
          return;
        }
        ctx.drawImage(img, 0, 0, size, size);
        const data = ctx.getImageData(0, 0, size, size).data;
        resolve(data);
      } catch {
        resolve(null);
      }
    };
    img.onerror = () => resolve(null);
    img.src = artUri;
  });
}

export async function extractAlbumArtPalette(artUri: string | null | undefined): Promise<AlbumArtPalette | null> {
  if (!artUri) return null;
  const cached = paletteCache.get(artUri);
  if (cached) return cached;

  const pixels = await loadImagePixels(artUri);
  if (!pixels || pixels.length === 0) return null;

  let rSum = 0;
  let gSum = 0;
  let bSum = 0;
  let count = 0;
  let bestVibrant = [0, 0, 0];
  let bestSatScore = -1;

  for (let i = 0; i < pixels.length; i += 4) {
    const a = pixels[i + 3];
    if (a < 32) continue;
    const r = pixels[i];
    const g = pixels[i + 1];
    const b = pixels[i + 2];
    rSum += r;
    gSum += g;
    bSum += b;
    count++;

    const [, sat, valB] = rgbToHsv(r, g, b);
    const score = sat * (1 - Math.abs(valB - 0.58));
    if (score > bestSatScore && valB > 0.18) {
      bestSatScore = score;
      bestVibrant = [r, g, b];
    }
  }

  if (count === 0) return null;

  const avgR = rSum / count;
  const avgG = gSum / count;
  const avgB = bSum / count;
  const seed = rgbToHex(avgR, avgG, avgB);
  const vibrant = bestSatScore > 0.12 ? rgbToHex(bestVibrant[0], bestVibrant[1], bestVibrant[2]) : seed;

  const darkSurface = rgbToHex(
    Math.max(20, Math.min(97, (avgR / 255 * 0.42 + 0.12) * 255)),
    Math.max(13, Math.min(77, (avgG / 255 * 0.34 + 0.08) * 255)),
    Math.max(20, Math.min(107, (avgB / 255 * 0.44 + 0.14) * 255))
  );

  const [vR, vG, vB] = hexToRgb(vibrant);
  const [ah, as, av] = rgbToHsv(vR, vG, vB);
  const accent = hsvToHex((ah + 48) % 360, Math.max(0.45, as), Math.min(0.92, Math.max(0.55, av)));

  const palette: AlbumArtPalette = { seed, vibrant, darkSurface, accent };
  if (paletteCache.size >= 48) {
    const firstKey = paletteCache.keys().next().value;
    if (firstKey) paletteCache.delete(firstKey);
  }
  paletteCache.set(artUri, palette);
  return palette;
}

export async function extractDarkTintFromArt(artUri: string | null | undefined): Promise<string | null> {
  if (!artUri) return null;
  const cached = darkTintCache.get(artUri);
  if (cached) return cached;

  const pixels = await loadImagePixels(artUri);
  if (!pixels || pixels.length === 0) return null;

  let rSum = 0;
  let gSum = 0;
  let bSum = 0;
  let count = 0;

  for (let i = 0; i < pixels.length; i += 16) {
    const a = pixels[i + 3];
    if (a < 32) continue;
    rSum += pixels[i];
    gSum += pixels[i + 1];
    bSum += pixels[i + 2];
    count++;
  }
  if (count === 0) return null;

  const avgR = rSum / count / 255;
  const avgG = gSum / count / 255;
  const avgB = bSum / count / 255;

  const tint = rgbToHex(
    Math.max(0.08, Math.min(0.4, avgR * 0.42 + 0.14)) * 255,
    Math.max(0.04, Math.min(0.28, avgG * 0.32 + 0.06)) * 255,
    Math.max(0.08, Math.min(0.4, avgB * 0.42 + 0.14)) * 255
  );
  if (darkTintCache.size >= 48) {
    const firstKey = darkTintCache.keys().next().value;
    if (firstKey) darkTintCache.delete(firstKey);
  }
  darkTintCache.set(artUri, tint);
  return tint;
}

export function buildExpressiveNowPlayingPalette(
  albumArtPalette: AlbumArtPalette | null,
  fallbackPrimaryHex = '#FF897D'
): ExpressiveNowPlayingPalette {
  const baseColor = albumArtPalette?.vibrant ?? fallbackPrimaryHex;
  const [r, g, b] = hexToRgb(baseColor);
  const [hue, srcSat] = rgbToHsv(r, g, b);
  const isNeutral = srcSat < 0.08;
  const richSat = isNeutral ? 0.06 : Math.max(0.42, Math.min(0.82, srcSat));

  const bgTop = hsvToHex(hue, richSat, isNeutral ? 0.28 : 0.44);
  const bgBottom = hsvToHex(hue, Math.min(0.88, richSat * 1.05), isNeutral ? 0.16 : 0.26);
  const luminousHighlight = hsvToHex(
    hue,
    isNeutral ? 0.04 : Math.max(0.24, Math.min(0.48, richSat * 0.48)),
    0.96
  );
  const pillAccent = lerpHex(luminousHighlight, '#FFFFFF', 0.16);
  const onPillAccent = lerpHex(bgBottom, '#000000', 0.58);

  return {
    bgTop,
    bgBottom,
    pillAccent,
    onPillAccent,
    titleColor: pillAccent,
    subtitleColor: 'rgba(255, 255, 255, 0.86)',
    seekActive: pillAccent,
    seekInactive: 'rgba(255, 255, 255, 0.26)',
    dockBg: 'rgba(0, 0, 0, 0.24)',
    dockInactiveBtn: 'rgba(255, 255, 255, 0.15)',
    menuBg: lerpHex(bgBottom, '#000000', 0.25),
  };
}

export function resolveIsDark(themeMode: AppThemeMode): boolean {
  if (themeMode === AppThemeMode.DARK) return true;
  if (themeMode === AppThemeMode.LIGHT) return false;
  return typeof window !== 'undefined' && window.matchMedia?.('(prefers-color-scheme: dark)').matches;
}

export function applyThemeToDocument(
  themeMode: AppThemeMode,
  albumArtTheme: boolean,
  palette: AlbumArtPalette | null
): { isDark: boolean; primaryHex: string } {
  const isDark = resolveIsDark(themeMode);
  const base = isDark ? { ...DARK_THEME_VARS } : { ...LIGHT_THEME_VARS };

  if (albumArtTheme && palette) {
    const seed = palette.vibrant;
    if (isDark) {
      const bg = lerpHex('#0A0B10', seed, 0.16);
      const surface = lerpHex('#101219', seed, 0.18);
      const sc = lerpHex('#161923', seed, 0.22);
      const sch = lerpHex('#1E2230', seed, 0.26);
      const schh = lerpHex('#282D3E', seed, 0.3);
      const primary = lerpHex(seed, '#FFFFFF', 0.45);
      const primaryContainer = lerpHex(seed, '#1C1E26', 0.38);
      const secondaryContainer = lerpHex(palette.accent, '#1B1E28', 0.48);
      const tertiaryContainer = lerpHex(palette.seed, '#1E1A26', 0.44);

      base['--ex-bg'] = bg;
      base['--ex-bg-deep'] = lerpHex('#07080C', seed, 0.12);
      base['--ex-surface'] = surface;
      base['--ex-surface-lowest'] = lerpHex('#07080C', seed, 0.12);
      base['--ex-surface-low'] = lerpHex('#12141C', seed, 0.16);
      base['--ex-surface-container'] = sc;
      base['--ex-surface-high'] = sch;
      base['--ex-surface-highest'] = schh;
      base['--ex-primary'] = primary;
      base['--ex-on-primary'] = relativeLuminance(primary) > 0.5 ? '#14161D' : '#FFFFFF';
      base['--ex-primary-container'] = primaryContainer;
      base['--ex-on-primary-container'] = '#FFFFFF';
      base['--ex-secondary-container'] = secondaryContainer;
      base['--ex-on-secondary-container'] = '#FFFFFF';
      base['--ex-tertiary-container'] = tertiaryContainer;
      base['--ex-on-tertiary-container'] = '#FFFFFF';

      base['--ex-shuffle-card'] = primaryContainer;
      base['--ex-shuffle-content'] = '#FFFFFF';
      base['--ex-recent-card'] = tertiaryContainer;
      base['--ex-recent-content'] = '#FFFFFF';
      base['--ex-favorites-card'] = sch;
      base['--ex-favorites-content'] = '#FAF0E6';
      base['--ex-most-played-card'] = secondaryContainer;
      base['--ex-most-played-content'] = '#FFFFFF';
      base['--ex-sync-bg'] = secondaryContainer;
      base['--ex-sync-content'] = '#FFFFFF';
      base['--ex-add-bg'] = primaryContainer;
      base['--ex-add-content'] = '#FFFFFF';
      base['--ex-settings-bg'] = primaryContainer;
      base['--ex-settings-icon'] = '#FFFFFF';
      base['--ex-song-card-bg'] = sch;
      base['--ex-song-card-more-bg'] = schh;
      base['--ex-pill-inactive-bg'] = sc;
      base['--ex-library-bg-top'] = surface;
      base['--ex-library-bg-bottom'] = base['--ex-surface-lowest'];
    } else {
      const bg = lerpHex('#FDFDFF', seed, 0.08);
      const surface = lerpHex('#FAFAFD', seed, 0.08);
      const primary = lerpHex(seed, '#000000', 0.35);
      const primaryContainer = lerpHex(seed, '#FFFFFF', 0.72);
      const secondaryContainer = lerpHex(palette.accent, '#FFFFFF', 0.76);
      const tertiaryContainer = lerpHex(palette.seed, '#FFFFFF', 0.74);

      base['--ex-bg'] = bg;
      base['--ex-bg-deep'] = lerpHex('#F5F6FA', seed, 0.08);
      base['--ex-surface'] = surface;
      base['--ex-surface-lowest'] = '#FFFFFF';
      base['--ex-surface-low'] = lerpHex('#F5F6FA', seed, 0.08);
      base['--ex-surface-container'] = lerpHex('#EDEFF7', seed, 0.12);
      base['--ex-surface-high'] = lerpHex('#E5E8F2', seed, 0.16);
      base['--ex-surface-highest'] = lerpHex('#DCE0EC', seed, 0.2);
      base['--ex-primary'] = primary;
      base['--ex-on-primary'] = '#FFFFFF';
      base['--ex-primary-container'] = primaryContainer;
      base['--ex-on-primary-container'] = '#151722';
      base['--ex-secondary-container'] = secondaryContainer;
      base['--ex-on-secondary-container'] = '#151722';
      base['--ex-tertiary-container'] = tertiaryContainer;
      base['--ex-on-tertiary-container'] = '#151722';

      base['--ex-shuffle-card'] = primaryContainer;
      base['--ex-shuffle-content'] = '#151722';
      base['--ex-recent-card'] = tertiaryContainer;
      base['--ex-recent-content'] = '#151722';
      base['--ex-favorites-card'] = base['--ex-surface-high'];
      base['--ex-favorites-content'] = '#2B1715';
      base['--ex-most-played-card'] = secondaryContainer;
      base['--ex-most-played-content'] = '#151722';
      base['--ex-sync-bg'] = secondaryContainer;
      base['--ex-sync-content'] = '#151722';
      base['--ex-add-bg'] = primaryContainer;
      base['--ex-add-content'] = '#151722';
      base['--ex-settings-bg'] = primaryContainer;
      base['--ex-settings-icon'] = '#151722';
      base['--ex-song-card-bg'] = base['--ex-surface-high'];
      base['--ex-song-card-more-bg'] = base['--ex-surface-highest'];
      base['--ex-pill-inactive-bg'] = base['--ex-surface-container'];
      base['--ex-library-bg-top'] = surface;
      base['--ex-library-bg-bottom'] = '#FFFFFF';
    }
  }

  if (typeof document !== 'undefined') {
    const root = document.documentElement;
    if (isDark) root.classList.add('dark');
    else root.classList.remove('dark');
    Object.entries(base).forEach(([k, v]) => root.style.setProperty(k, v));
  }

  return { isDark, primaryHex: base['--ex-primary'] };
}
