import React, { useEffect, useMemo, useRef, useState } from 'react';

const POINT_COUNT = 72;

type PolarShapeFn = (theta: number) => number;

// Material 3 Expressive shape sequence inspired by androidx.compose.material3.LoadingIndicator
// (SoftBurst -> Cookie9Sided -> Pentagon -> Pill -> Sunny -> Cookie4Sided -> Oval)
const SHAPE_FNS: PolarShapeFn[] = [
  // 1. SoftBurst (8-lobe soft burst)
  (theta) => 0.7 + 0.17 * Math.cos(8 * theta),
  // 2. Cookie9Sided (9-lobe scalloped cookie)
  (theta) => 0.75 + 0.115 * Math.cos(9 * theta),
  // 3. Rounded Pentagon
  (theta) => {
    const sector = (2 * Math.PI) / 5;
    const half = sector / 2;
    const local = ((((theta + Math.PI / 10) % sector) + sector) % sector) - half;
    const poly = Math.cos(half) / Math.cos(local * 0.84);
    return Math.min(0.88, 0.72 * poly);
  },
  // 4. Pill (rounded capsule)
  (theta) => {
    const rx = 0.88;
    const ry = 0.56;
    const c = Math.abs(Math.cos(theta)) / rx;
    const s = Math.abs(Math.sin(theta)) / ry;
    return Math.pow(Math.pow(c, 3.6) + Math.pow(s, 3.6), -1 / 3.6);
  },
  // 5. Sunny (12-lobe sunny burst)
  (theta) => 0.76 + 0.105 * Math.cos(12 * theta),
  // 6. Cookie4Sided (4-lobe soft clover/cookie)
  (theta) => 0.69 + 0.18 * Math.cos(4 * theta),
  // 7. Oval
  (theta) => {
    const rx = 0.86;
    const ry = 0.68;
    return 1 / Math.sqrt(Math.pow(Math.cos(theta) / rx, 2) + Math.pow(Math.sin(theta) / ry, 2));
  },
];

function samplePolarShape(fn: PolarShapeFn): Array<[number, number]> {
  const pts: Array<[number, number]> = [];
  for (let i = 0; i < POINT_COUNT; i++) {
    const theta = (i / POINT_COUNT) * Math.PI * 2;
    const r = fn(theta);
    pts.push([r * Math.cos(theta), r * Math.sin(theta)]);
  }
  return pts;
}

const PRECOMPUTED_SHAPES = SHAPE_FNS.map(samplePolarShape);
const CIRCLE_BASE = samplePolarShape(() => 0.74);

function springMorphEase(t: number): number {
  const clamped = Math.max(0, Math.min(1, t));
  if (clamped === 0 || clamped === 1) return clamped;
  // Slightly underdamped spring curve matching M3 Expressive motion
  const decay = Math.exp(-6.2 * clamped);
  return 1 - decay * Math.cos(8.4 * clamped);
}

function pointsToSmoothSvgPath(
  ptsA: Array<[number, number]>,
  ptsB: Array<[number, number]>,
  morphT: number,
  center = 50,
  scale = 38
): string {
  const n = ptsA.length;
  const blended: Array<[number, number]> = new Array(n);
  for (let i = 0; i < n; i++) {
    const x = ptsA[i][0] + (ptsB[i][0] - ptsA[i][0]) * morphT;
    const y = ptsA[i][1] + (ptsB[i][1] - ptsA[i][1]) * morphT;
    blended[i] = [center + x * scale, center + y * scale];
  }

  // Closed quadratic midpoint spline for silky rounded silhouettes
  const mid = (a: [number, number], b: [number, number]): [number, number] => [
    (a[0] + b[0]) * 0.5,
    (a[1] + b[1]) * 0.5,
  ];

  const start = mid(blended[n - 1], blended[0]);
  let d = `M ${start[0].toFixed(2)} ${start[1].toFixed(2)}`;
  for (let i = 0; i < n; i++) {
    const curr = blended[i];
    const next = blended[(i + 1) % n];
    const m = mid(curr, next);
    d += ` Q ${curr[0].toFixed(2)} ${curr[1].toFixed(2)} ${m[0].toFixed(2)} ${m[1].toFixed(2)}`;
  }
  return `${d} Z`;
}

export interface ExpressiveLoadingIndicatorProps {
  /** 'contained' matches Material 3 ContainedLoadingIndicator / PullToRefreshDefaults.LoadingIndicator */
  variant?: 'contained' | 'uncontained';
  /** Overall pixel size of the indicator (container size when contained, shape size when uncontained) */
  size?: number;
  /** Optional 0..1 pull progress for determinate pull-to-refresh before release; undefined = continuous animation */
  progress?: number;
  /** Optional override for morphing shape fill color */
  color?: string;
  /** Optional override for container background color (when variant="contained") */
  containerColor?: string;
  className?: string;
  label?: string;
}

export const ExpressiveLoadingIndicator: React.FC<ExpressiveLoadingIndicatorProps> = ({
  variant = 'contained',
  size = 48,
  progress,
  color,
  containerColor,
  className = '',
  label = 'Loading',
}) => {
  const isDeterminate = typeof progress === 'number';
  const [animState, setAnimState] = useState<{
    shapeIdx: number;
    morphT: number;
    rotationDeg: number;
  }>({
    shapeIdx: 0,
    morphT: 0,
    rotationDeg: 0,
  });

  const startTimeRef = useRef<number | null>(null);

  useEffect(() => {
    if (isDeterminate) {
      startTimeRef.current = null;
      return;
    }

    const reducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    if (reducedMotion) return;

    let rafId = 0;
    const STEP_MS = 640;
    const MORPH_MS = 460;

    const tick = (now: number) => {
      if (startTimeRef.current === null) startTimeRef.current = now;
      const elapsed = now - startTimeRef.current;
      const totalSteps = Math.floor(elapsed / STEP_MS);
      const shapeIdx = totalSteps % PRECOMPUTED_SHAPES.length;
      const inStepMs = elapsed % STEP_MS;
      const rawT = Math.min(1, inStepMs / MORPH_MS);
      const morphT = springMorphEase(rawT);

      // M3 Expressive rotates continuously + nudges ~55deg during each morph
      const baseRot = (elapsed / 1000) * 68;
      const stepNudge = (totalSteps + morphT) * 51.4;
      setAnimState({
        shapeIdx,
        morphT,
        rotationDeg: (baseRot + stepNudge) % 360,
      });

      rafId = window.requestAnimationFrame(tick);
    };

    rafId = window.requestAnimationFrame(tick);
    return () => window.cancelAnimationFrame(rafId);
  }, [isDeterminate]);

  const { pathD, rotationDeg, shapeScale } = useMemo(() => {
    if (isDeterminate) {
      const p = Math.max(0, Math.min(1, progress ?? 0));
      const eased = springMorphEase(p);
      return {
        pathD: pointsToSmoothSvgPath(CIRCLE_BASE, PRECOMPUTED_SHAPES[0], eased),
        rotationDeg: p * 180,
        shapeScale: 0.65 + p * 0.35,
      };
    }

    const fromShape = PRECOMPUTED_SHAPES[animState.shapeIdx];
    const toShape = PRECOMPUTED_SHAPES[(animState.shapeIdx + 1) % PRECOMPUTED_SHAPES.length];
    return {
      pathD: pointsToSmoothSvgPath(fromShape, toShape, animState.morphT),
      rotationDeg: animState.rotationDeg,
      shapeScale: 1,
    };
  }, [animState, isDeterminate, progress]);

  const indicatorFill =
    color ??
    (variant === 'contained' ? 'var(--ex-on-primary-container)' : 'var(--ex-primary)');

  const svgSize = variant === 'contained' ? Math.round(size * 0.66) : size;

  const shapeSvg = (
    <svg
      width={svgSize}
      height={svgSize}
      viewBox="0 0 100 100"
      aria-hidden="true"
      style={{
        transform: `rotate(${rotationDeg.toFixed(1)}deg) scale(${shapeScale.toFixed(3)})`,
        transformOrigin: 'center',
      }}
    >
      <path d={pathD} fill={indicatorFill} />
    </svg>
  );

  if (variant === 'uncontained') {
    return (
      <span
        role="progressbar"
        aria-label={label}
        className={`inline-flex items-center justify-center shrink-0 ${className}`}
        style={{ width: size, height: size }}
      >
        {shapeSvg}
      </span>
    );
  }

  return (
    <div
      role="progressbar"
      aria-label={label}
      className={`inline-flex items-center justify-center rounded-full shadow-xl border shrink-0 ${className}`}
      style={{
        width: size,
        height: size,
        backgroundColor: containerColor ?? 'var(--ex-primary-container)',
        borderColor: 'color-mix(in srgb, var(--ex-outline-variant) 70%, transparent)',
      }}
    >
      {shapeSvg}
    </div>
  );
};
