import test from 'node:test';
import assert from 'node:assert/strict';
import {
  computeTargetAmplitude,
  dampValue,
  isSeekBarMotionSettled,
  stepSeekBarMotion,
} from './seekBarMotion.ts';

test('computeTargetAmplitude flattens smoothly when paused or scrubbing', () => {
  assert.equal(computeTargetAmplitude(false, false, false), 0);
  assert.equal(computeTargetAmplitude(true, true, false), 0);
  assert.ok(computeTargetAmplitude(true, false, false) > computeTargetAmplitude(true, false, true));
});

test('dampValue approaches target monotonically without overshooting', () => {
  let v = 0;
  for (let i = 0; i < 60; i++) {
    const next = dampValue(v, 10, 12, 1 / 60);
    assert.ok(next >= v && next <= 10);
    v = next;
  }
  assert.ok(v > 9.9);
});

test('stepSeekBarMotion glides smoothly on normal updates and tracks immediately when scrubbing', () => {
  const start = { amplitude: 0, thumbActive: 0, waveSpeed: 0, fraction: 0.2 };
  const target = { amplitude: 3.6, thumbActive: 0, waveSpeed: 1, fraction: 0.28 };

  const afterOneFrame = stepSeekBarMotion(start, target, 1 / 60);
  assert.ok(afterOneFrame.amplitude > 0 && afterOneFrame.amplitude < 3.6);
  assert.ok(afterOneFrame.waveSpeed > 0 && afterOneFrame.waveSpeed < 1);
  assert.ok(afterOneFrame.fraction > 0.2 && afterOneFrame.fraction < 0.28);

  const scrubbing = stepSeekBarMotion(start, target, 1 / 60, { immediateFraction: true });
  assert.equal(scrubbing.fraction, 0.28);
});

test('isSeekBarMotionSettled detects convergence accurately', () => {
  const target = { amplitude: 0, thumbActive: 0, waveSpeed: 0, fraction: 0.5 };
  assert.equal(isSeekBarMotionSettled({ ...target, amplitude: 1.2 }, target), false);
  assert.equal(isSeekBarMotionSettled({ ...target, amplitude: 0.005 }, target), true);
});
