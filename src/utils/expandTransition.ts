export interface OriginRect {
  top: number;
  left: number;
  width: number;
  height: number;
}

export type ExpandPhase = 'entering' | 'open' | 'closing';

export interface ExpandMotionSpec {
  openMs: number;
  closeMs: number;
  openEasing: string;
  closeEasing: string;
  fallbackScale: number;
  minScale: number;
  maxScale: number;
}

export type ExpandMotionKind = 'sheet' | 'page' | 'dialog' | 'menu' | 'panel';

export const EXPAND_MOTION_SPECS: Record<ExpandMotionKind, ExpandMotionSpec> = {
  page: {
    openMs: 430,
    closeMs: 360,
    openEasing: 'cubic-bezier(0.22, 1, 0.36, 1)',
    closeEasing: 'cubic-bezier(0.32, 0.72, 0, 1)',
    fallbackScale: 0.9,
    minScale: 0.18,
    maxScale: 1,
  },
  sheet: {
    openMs: 420,
    closeMs: 350,
    openEasing: 'cubic-bezier(0.22, 1, 0.36, 1)',
    closeEasing: 'cubic-bezier(0.32, 0.72, 0, 1)',
    fallbackScale: 0.88,
    minScale: 0.16,
    maxScale: 1,
  },
  dialog: {
    openMs: 380,
    closeMs: 320,
    openEasing: 'cubic-bezier(0.22, 1, 0.36, 1)',
    closeEasing: 'cubic-bezier(0.32, 0.72, 0, 1)',
    fallbackScale: 0.86,
    minScale: 0.2,
    maxScale: 1,
  },
  menu: {
    openMs: 350,
    closeMs: 260,
    openEasing: 'cubic-bezier(0.22, 1, 0.36, 1)',
    closeEasing: 'cubic-bezier(0.32, 0.72, 0, 1)',
    fallbackScale: 0.82,
    minScale: 0.72,
    maxScale: 1,
  },
  panel: {
    openMs: 360,
    closeMs: 280,
    openEasing: 'cubic-bezier(0.22, 1, 0.36, 1)',
    closeEasing: 'cubic-bezier(0.32, 0.72, 0, 1)',
    fallbackScale: 0.94,
    minScale: 0.88,
    maxScale: 1,
  },
};

export interface ComputedTransformDelta {
  dx: number;
  dy: number;
  sx: number;
  sy: number;
}

export function captureOriginRect(el: Element | null | undefined): OriginRect | null {
  if (!el || typeof el.getBoundingClientRect !== 'function') return null;
  const rect = el.getBoundingClientRect();
  if (rect.width <= 0 || rect.height <= 0) return null;
  return {
    top: rect.top,
    left: rect.left,
    width: rect.width,
    height: rect.height,
  };
}

function clamp(value: number, min: number, max: number): number {
  if (!Number.isFinite(value)) return max;
  return Math.min(max, Math.max(min, value));
}

export function computeOriginTransform(
  origin: OriginRect | null | undefined,
  target: OriginRect | null | undefined,
  options: { fallbackScale?: number; minScale?: number; maxScale?: number } = {}
): ComputedTransformDelta {
  const fallbackScale = options.fallbackScale ?? 0.88;
  const minScale = options.minScale ?? 0.16;
  const maxScale = options.maxScale ?? 1;

  if (!origin || !target || target.width <= 0 || target.height <= 0) {
    return {
      dx: 0,
      dy: 18,
      sx: fallbackScale,
      sy: fallbackScale,
    };
  }

  const originCx = origin.left + origin.width * 0.5;
  const originCy = origin.top + origin.height * 0.5;
  const targetCx = target.left + target.width * 0.5;
  const targetCy = target.top + target.height * 0.5;

  const rawSx = origin.width / target.width;
  const rawSy = origin.height / target.height;

  // Use aspect-preserving uniform scale so headings, icons, and buttons never squash or stretch
  const uniformScale = clamp(Math.max(rawSx, rawSy), minScale, maxScale);

  return {
    dx: Math.round((originCx - targetCx) * 100) / 100,
    dy: Math.round((originCy - targetCy) * 100) / 100,
    sx: Math.round(uniformScale * 1000) / 1000,
    sy: Math.round(uniformScale * 1000) / 1000,
  };
}

export function formatOriginTransformCss(
  delta: ComputedTransformDelta,
  phase: ExpandPhase,
  reducedMotion = false
): string {
  if (phase === 'open') {
    return 'translate3d(0px, 0px, 0px) scale3d(1, 1, 1)';
  }
  if (reducedMotion) {
    return 'translate3d(0px, 0px, 0px) scale3d(0.985, 0.985, 1)';
  }
  if (phase === 'closing') {
    return `translate3d(${delta.dx}px, ${delta.dy}px, 0px) scale3d(${Math.max(
      delta.sx * 0.94,
      0.16
    ).toFixed(3)}, ${Math.max(delta.sy * 0.94, 0.16).toFixed(3)}, 1)`;
  }
  return `translate3d(${delta.dx}px, ${delta.dy}px, 0px) scale3d(${delta.sx}, ${delta.sy}, 1)`;
}

export function prefersReducedMotion(): boolean {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return false;
  }
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}
