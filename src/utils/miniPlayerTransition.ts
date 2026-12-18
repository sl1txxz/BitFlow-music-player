import type { OriginRect } from './expandTransition';

export const EXPRESSIVE_NOW_PLAYING_TIMINGS = {
  openMs: 480,
  closeMs: 400,
  artOpenMs: 520,
  artCloseMs: 390,
  // Balanced deceleration curve — smooth and expressive without snapping 80% in the first 90ms
  openCurve: 'cubic-bezier(0.22, 1, 0.36, 1)',
  // M3 emphasized-standard close curve — visibly glides all the way back down to the MiniPlayer pill
  closeCurve: 'cubic-bezier(0.4, 0, 0.2, 1)',
  // Expressive slight overshoot for the flying shared-element artwork landing
  artSpringCurve: 'cubic-bezier(0.34, 1.28, 0.64, 1)',
  originRadiusPx: 24,
  miniArtRadiusPx: 14,
  // When collapsing, MiniPlayer stays hidden until the sheet nearly touches down to avoid double vision
  handoffLeadMs: 70,
} as const;

export interface FlyingArtworkFlip {
  dx: number;
  dy: number;
  scaleX: number;
  scaleY: number;
}

export function computeMiniPlayerClipPath(
  originRect: OriginRect | null | undefined,
  viewportW: number,
  viewportH: number,
  radiusPx: number = EXPRESSIVE_NOW_PLAYING_TIMINGS.originRadiusPx
): string | undefined {
  if (!originRect || originRect.width <= 0 || originRect.height <= 0) {
    return undefined;
  }
  const safeW = Math.max(1, viewportW);
  const safeH = Math.max(1, viewportH);
  const top = Math.max(0, Math.round(originRect.top));
  const right = Math.max(0, Math.round(safeW - (originRect.left + originRect.width)));
  const bottom = Math.max(0, Math.round(safeH - (originRect.top + originRect.height)));
  const left = Math.max(0, Math.round(originRect.left));
  const r = Math.max(0, Math.round(radiusPx));
  return `inset(${top}px ${right}px ${bottom}px ${left}px round ${r}px)`;
}

/**
 * Computes GPU-friendly FLIP transform (transform-origin: top left) to morph
 * an artwork element from `sourceRect` to `targetRect`.
 */
export function computeFlyingArtworkTransform(
  sourceRect: OriginRect | null | undefined,
  targetRect: OriginRect | null | undefined
): FlyingArtworkFlip | null {
  if (
    !sourceRect ||
    !targetRect ||
    sourceRect.width <= 0 ||
    sourceRect.height <= 0 ||
    targetRect.width <= 0 ||
    targetRect.height <= 0
  ) {
    return null;
  }
  return {
    dx: Math.round((sourceRect.left - targetRect.left) * 100) / 100,
    dy: Math.round((sourceRect.top - targetRect.top) * 100) / 100,
    scaleX: Math.round((sourceRect.width / targetRect.width) * 1000) / 1000,
    scaleY: Math.round((sourceRect.height / targetRect.height) * 1000) / 1000,
  };
}

export function computeSheetDragMetrics(dragY: number, viewportH: number): {
  scale: number;
  radiusPx: number;
  backdropOpacity: number;
} {
  const safeDrag = Math.max(0, dragY);
  const progress = Math.min(1, safeDrag / Math.max(260, viewportH * 0.45));
  return {
    scale: Math.max(0.9, 1 - progress * 0.095),
    radiusPx: Math.round(Math.min(36, safeDrag * 0.28)),
    backdropOpacity: Math.max(0, 1 - progress * 1.1),
  };
}

export function getClosingHandoffDelayMs(
  closeMs: number = EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs,
  leadMs: number = EXPRESSIVE_NOW_PLAYING_TIMINGS.handoffLeadMs
): number {
  return Math.max(0, closeMs - leadMs);
}

/**
 * Checks whether a captured origin rect roughly overlaps the bottom MiniPlayer bar zone.
 */
export function isMiniPlayerOrigin(
  originRect: OriginRect | null | undefined,
  miniBarRect: OriginRect | null | undefined
): boolean {
  if (!originRect || !miniBarRect) return false;
  const cx = originRect.left + originRect.width / 2;
  const cy = originRect.top + originRect.height / 2;
  const pad = 48;
  return (
    cx >= miniBarRect.left - pad &&
    cx <= miniBarRect.left + miniBarRect.width + pad &&
    cy >= miniBarRect.top - pad &&
    cy <= miniBarRect.top + miniBarRect.height + pad
  );
}

/**
 * Computes approximate resting bounds of a MiniPlayer element, ignoring temporary upward pull shift.
 */
export function normalizeRestingRect(
  rect: OriginRect,
  offsetX = 0,
  offsetY = 0
): OriginRect {
  return {
    left: rect.left - offsetX,
    top: rect.top - offsetY,
    width: rect.width,
    height: rect.height,
  };
}
