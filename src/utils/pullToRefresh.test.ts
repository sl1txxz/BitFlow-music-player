import test from 'node:test';
import assert from 'node:assert/strict';
import {
  PULL_MAX_PX,
  PULL_THRESHOLD_PX,
  computeDampedPull,
  computePullProgress,
  resolvePullAxis,
  shouldTriggerPullReload,
} from './pullToRefresh';

test('computeDampedPull returns 0 for non-positive drag', () => {
  assert.equal(computeDampedPull(0), 0);
  assert.equal(computeDampedPull(-24), 0);
});

test('computeDampedPull applies rubber-band damping and caps at PULL_MAX_PX', () => {
  const below = computeDampedPull(60);
  assert.ok(below > 0 && below < PULL_THRESHOLD_PX);

  const over = computeDampedPull(220);
  assert.ok(over > PULL_THRESHOLD_PX && over < PULL_MAX_PX);

  assert.equal(computeDampedPull(2000), PULL_MAX_PX);
});

test('computePullProgress and shouldTriggerPullReload align on threshold', () => {
  assert.equal(computePullProgress(0), 0);
  assert.equal(computePullProgress(PULL_THRESHOLD_PX / 2), 0.5);
  assert.equal(computePullProgress(PULL_THRESHOLD_PX + 20), 1);

  assert.equal(shouldTriggerPullReload(PULL_THRESHOLD_PX - 1), false);
  assert.equal(shouldTriggerPullReload(PULL_THRESHOLD_PX), true);
  assert.equal(shouldTriggerPullReload(PULL_THRESHOLD_PX + 10), true);
});

test('resolvePullAxis locks pull only downward at top of scroll container', () => {
  assert.equal(resolvePullAxis(0, 20, 10), 'ignore');
  assert.equal(resolvePullAxis(2, 18, 0), 'pull');
  assert.equal(resolvePullAxis(20, 10, 0), 'ignore');
  assert.equal(resolvePullAxis(0, -10, 0), 'ignore');
  assert.equal(resolvePullAxis(1, 4, 0), null);
});
