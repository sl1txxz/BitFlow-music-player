import test from 'node:test';
import assert from 'node:assert/strict';
import {
  EXPAND_MOTION_SPECS,
  computeOriginTransform,
  formatOriginTransformCss,
} from './expandTransition.ts';

test('computeOriginTransform falls back gracefully when origin or target is missing', () => {
  const delta = computeOriginTransform(null, { top: 0, left: 0, width: 400, height: 600 }, { fallbackScale: 0.86 });
  assert.equal(delta.dx, 0);
  assert.equal(delta.dy, 18);
  assert.equal(delta.sx, 0.86);
  assert.equal(delta.sy, 0.86);
});

test('computeOriginTransform computes center delta and clamps scale', () => {
  const delta = computeOriginTransform(
    { top: 20, left: 10, width: 40, height: 40 },
    { top: 100, left: 200, width: 800, height: 600 },
    { minScale: 0.18, maxScale: 1 }
  );
  // origin center = (30, 40); target center = (600, 400)
  assert.equal(delta.dx, -570);
  assert.equal(delta.dy, -360);
  assert.ok(delta.sx >= 0.18 && delta.sx <= 1);
  assert.ok(delta.sy >= 0.18 && delta.sy <= 1);
});

test('computeOriginTransform returns identity scale clamped at 1 when trigger is larger than target', () => {
  const delta = computeOriginTransform(
    { top: 0, left: 0, width: 500, height: 400 },
    { top: 50, left: 50, width: 250, height: 200 },
    { minScale: 0.2, maxScale: 1 }
  );
  assert.equal(delta.sx, 1);
  assert.equal(delta.sy, 1);
});

test('formatOriginTransformCss handles open, entering, closing, and reduced motion', () => {
  const sample = { dx: 120, dy: -80, sx: 0.4, sy: 0.35 };
  assert.equal(formatOriginTransformCss(sample, 'open'), 'translate3d(0px, 0px, 0px) scale3d(1, 1, 1)');
  assert.equal(
    formatOriginTransformCss(sample, 'entering'),
    'translate3d(120px, -80px, 0px) scale3d(0.4, 0.35, 1)'
  );
  assert.equal(
    formatOriginTransformCss(sample, 'entering', true),
    'translate3d(0px, 0px, 0px) scale3d(0.985, 0.985, 1)'
  );
  assert.match(formatOriginTransformCss(sample, 'closing'), /^translate3d\(120px, -80px, 0px\) scale3d\(/);
});

test('motion specs stay in smooth expressive 350-450ms range for open transitions', () => {
  for (const kind of Object.keys(EXPAND_MOTION_SPECS) as Array<keyof typeof EXPAND_MOTION_SPECS>) {
    const spec = EXPAND_MOTION_SPECS[kind];
    assert.ok(spec.openMs >= 350 && spec.openMs <= 450, `${kind} openMs=${spec.openMs}`);
    assert.ok(spec.closeMs >= 240 && spec.closeMs <= 400, `${kind} closeMs=${spec.closeMs}`);
  }
});
