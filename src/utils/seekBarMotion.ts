export interface SeekBarMotionState {
  amplitude: number;
  thumbActive: number; // 0 = rest, 1 = scrubbing/active
  waveSpeed: number; // 0 = stopped, 1 = playing
  fraction: number; // 0..1 smoothed visual thumb position
}

export interface SeekBarMotionTarget {
  amplitude: number;
  thumbActive: number;
  waveSpeed: number;
  fraction: number;
}

export function computeTargetAmplitude(
  isPlaying: boolean,
  isScrubbing: boolean,
  compact: boolean
): number {
  if (!isPlaying || isScrubbing) return 0;
  return compact ? 2.8 : 3.6;
}

export function dampValue(current: number, target: number, lambda: number, dtSec: number): number {
  const clampedDt = Math.max(0, Math.min(0.1, dtSec));
  const factor = 1 - Math.exp(-lambda * clampedDt);
  return current + (target - current) * factor;
}

export function stepSeekBarMotion(
  current: SeekBarMotionState,
  target: SeekBarMotionTarget,
  dtSec: number,
  options?: { immediateFraction?: boolean }
): SeekBarMotionState {
  const nextAmplitude = dampValue(current.amplitude, target.amplitude, 11.5, dtSec);
  const nextThumbActive = dampValue(current.thumbActive, target.thumbActive, 16, dtSec);
  const nextWaveSpeed = dampValue(current.waveSpeed, target.waveSpeed, 8.5, dtSec);

  // Snap instantly while actively dragging for crisp 1:1 finger tracking;
  // glide smoothly during normal playback and tap-to-seek jumps.
  const fractionDelta = Math.abs(target.fraction - current.fraction);
  const nextFraction =
    options?.immediateFraction || fractionDelta > 0.35
      ? target.fraction
      : dampValue(current.fraction, target.fraction, 14, dtSec);

  return {
    amplitude: nextAmplitude,
    thumbActive: nextThumbActive,
    waveSpeed: nextWaveSpeed,
    fraction: Math.max(0, Math.min(1, nextFraction)),
  };
}

export function isSeekBarMotionSettled(
  current: SeekBarMotionState,
  target: SeekBarMotionTarget
): boolean {
  return (
    Math.abs(current.amplitude - target.amplitude) < 0.02 &&
    Math.abs(current.thumbActive - target.thumbActive) < 0.01 &&
    Math.abs(current.waveSpeed - target.waveSpeed) < 0.01 &&
    Math.abs(current.fraction - target.fraction) < 0.0005
  );
}
