export const PULL_THRESHOLD_PX = 76;
export const PULL_MAX_PX = 132;
export const PULL_DAMPING = 0.62;
export const PULL_LOCK_MIN_DY = 8;
export const PULL_LOCK_RATIO = 1.2;

export function computeDampedPull(rawDy: number): number {
  if (rawDy <= 0) return 0;
  const linear = rawDy * PULL_DAMPING;
  if (linear <= PULL_THRESHOLD_PX) return linear;
  // Soft rubber-band resistance beyond the release threshold
  const extra = linear - PULL_THRESHOLD_PX;
  return Math.min(PULL_MAX_PX, PULL_THRESHOLD_PX + extra * 0.42);
}

export function computePullProgress(dampedPullPx: number): number {
  if (dampedPullPx <= 0) return 0;
  return Math.min(1, dampedPullPx / PULL_THRESHOLD_PX);
}

export function shouldTriggerPullReload(dampedPullPx: number): boolean {
  return dampedPullPx >= PULL_THRESHOLD_PX;
}

export function resolvePullAxis(
  dx: number,
  dy: number,
  scrollTop: number
): 'pull' | 'ignore' | null {
  if (scrollTop > 2) return 'ignore';
  if (dy >= PULL_LOCK_MIN_DY && dy > Math.abs(dx) * PULL_LOCK_RATIO) {
    return 'pull';
  }
  if (Math.abs(dx) > 10 || dy < -6) {
    return 'ignore';
  }
  return null;
}
