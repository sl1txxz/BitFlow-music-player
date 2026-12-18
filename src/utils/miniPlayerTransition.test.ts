import test from 'node:test';
import assert from 'node:assert/strict';
import {
  EXPRESSIVE_NOW_PLAYING_TIMINGS,
  computeFlyingArtworkTransform,
  computeMiniPlayerClipPath,
  computeSheetDragMetrics,
  getClosingHandoffDelayMs,
  isMiniPlayerOrigin,
  normalizeRestingRect,
} from './miniPlayerTransition.ts';

test('computeMiniPlayerClipPath builds symmetric rounded inset path from origin rect', () => {
  const path = computeMiniPlayerClipPath(
    { left: 16, top: 720, width: 380, height: 68 },
    412,
    915,
    24
  );
  assert.equal(path, 'inset(720px 16px 127px 16px round 24px)');
});

test('computeMiniPlayerClipPath returns undefined for missing or empty rect', () => {
  assert.equal(computeMiniPlayerClipPath(null, 412, 915), undefined);
  assert.equal(
    computeMiniPlayerClipPath({ left: 0, top: 0, width: 0, height: 60 }, 412, 915),
    undefined
  );
});

test('computeFlyingArtworkTransform computes accurate top-left FLIP delta and scale', () => {
  const flip = computeFlyingArtworkTransform(
    { left: 24, top: 760, width: 44, height: 44 },
    { left: 78, top: 180, width: 256, height: 256 }
  );
  assert.ok(flip);
  assert.equal(flip.dx, -54);
  assert.equal(flip.dy, 580);
  assert.ok(Math.abs(flip.scaleX - 44 / 256) < 0.002);
  assert.ok(Math.abs(flip.scaleY - 44 / 256) < 0.002);
  assert.equal(computeFlyingArtworkTransform(null, { left: 0, top: 0, width: 10, height: 10 }), null);
});

test('computeSheetDragMetrics smoothly shrinks, rounds, and fades backdrop during dismiss drag', () => {
  const rest = computeSheetDragMetrics(0, 900);
  assert.equal(rest.scale, 1);
  assert.equal(rest.radiusPx, 0);
  assert.equal(rest.backdropOpacity, 1);

  const mid = computeSheetDragMetrics(180, 900);
  assert.ok(mid.scale < 1 && mid.scale >= 0.9);
  assert.ok(mid.radiusPx > 0 && mid.radiusPx <= 36);
  assert.ok(mid.backdropOpacity < 1 && mid.backdropOpacity >= 0);
});

test('timing curves and touchdown handoff delay keep close animation visible and synchronized', () => {
  assert.ok(EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs >= 420 && EXPRESSIVE_NOW_PLAYING_TIMINGS.openMs <= 540);
  assert.ok(EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs >= 360 && EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs <= 460);
  const handoff = getClosingHandoffDelayMs();
  assert.ok(handoff > 250 && handoff < EXPRESSIVE_NOW_PLAYING_TIMINGS.closeMs);
  assert.equal(isMiniPlayerOrigin({ left: 14, top: 758, width: 384, height: 68 }, { left: 12, top: 760, width: 388, height: 68 }), true);
  assert.equal(isMiniPlayerOrigin({ left: 20, top: 120, width: 160, height: 200 }, { left: 12, top: 760, width: 388, height: 68 }), false);
  const resting = normalizeRestingRect({ left: 12, top: 740, width: 388, height: 68 }, 0, -20);
  assert.equal(resting.top, 760);
});
