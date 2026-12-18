import React, { useEffect, useLayoutEffect, useRef, useState } from 'react';
import {
  EXPAND_MOTION_SPECS,
  ExpandMotionKind,
  ExpandPhase,
  OriginRect,
  computeOriginTransform,
  formatOriginTransformCss,
  prefersReducedMotion,
} from '../utils/expandTransition';

const useIsoLayoutEffect = typeof window !== 'undefined' ? useLayoutEffect : useEffect;

// Track open dismissable surfaces so Escape only closes the topmost layer.
const activeDismissStack: symbol[] = [];

export function hasActiveDismissSurface(): boolean {
  return activeDismissStack.length > 0;
}

export function useExpandLifecycle(
  isOpen: boolean,
  openMs: number,
  closeMs: number
): { rendered: boolean; phase: ExpandPhase; reduced: boolean } {
  const [rendered, setRendered] = useState(isOpen);
  const [phase, setPhase] = useState<ExpandPhase>(isOpen ? 'entering' : 'closing');
  const [reduced, setReduced] = useState(() => prefersReducedMotion());
  const wasOpenRef = useRef(false);
  const closeTimerRef = useRef<number | null>(null);

  useEffect(() => {
    const mql =
      typeof window !== 'undefined' && typeof window.matchMedia === 'function'
        ? window.matchMedia('(prefers-reduced-motion: reduce)')
        : null;
    if (!mql) return;
    const onChange = () => setReduced(mql.matches);
    onChange();
    mql.addEventListener?.('change', onChange);
    return () => mql.removeEventListener?.('change', onChange);
  }, []);

  useEffect(() => {
    if (isOpen && !wasOpenRef.current) {
      wasOpenRef.current = true;
      if (closeTimerRef.current) {
        window.clearTimeout(closeTimerRef.current);
        closeTimerRef.current = null;
      }
      setPhase('entering');
      setRendered(true);
    } else if (!isOpen && wasOpenRef.current) {
      wasOpenRef.current = false;
      setPhase('closing');
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
      const wait = reduced ? 120 : closeMs + 30;
      closeTimerRef.current = window.setTimeout(() => {
        setRendered(false);
        closeTimerRef.current = null;
      }, wait);
    }
  }, [closeMs, isOpen, reduced]);

  useEffect(() => {
    return () => {
      if (closeTimerRef.current) window.clearTimeout(closeTimerRef.current);
    };
  }, []);

  // Keep reference fresh if caller passes changing duration
  void openMs;

  return { rendered, phase, reduced };
}

interface ExpandSurfaceProps {
  isOpen: boolean;
  originRect?: OriginRect | null;
  kind?: ExpandMotionKind;
  onDismiss?: () => void;
  backdropClassName?: string;
  containerClassName?: string;
  panelClassName?: string;
  panelStyle?: React.CSSProperties;
  zIndexClassName?: string;
  ariaLabel?: string;
  role?: 'dialog' | 'region';
  disableEscape?: boolean;
  testId?: string;
  children: React.ReactNode;
}

/**
 * Shared-origin expand/collapse modal/sheet/page container.
 * Animates strictly compositor properties (transform & opacity) from the tapped trigger rect.
 */
export const ExpandSurface: React.FC<ExpandSurfaceProps> = ({
  isOpen,
  originRect = null,
  kind = 'dialog',
  onDismiss,
  backdropClassName = 'bg-black/60 backdrop-blur-sm',
  containerClassName = 'fixed inset-0 flex items-center justify-center p-4',
  panelClassName = '',
  panelStyle,
  zIndexClassName = 'z-50',
  ariaLabel,
  role = 'dialog',
  disableEscape = false,
  testId,
  children,
}) => {
  const spec = EXPAND_MOTION_SPECS[kind];
  const { rendered, phase, reduced } = useExpandLifecycle(isOpen, spec.openMs, spec.closeMs);
  const panelRef = useRef<HTMLDivElement | null>(null);
  const [deltaCss, setDeltaCss] = useState<{ dx: number; dy: number; sx: number; sy: number }>({
    dx: 0,
    dy: 18,
    sx: spec.fallbackScale,
    sy: spec.fallbackScale,
  });
  const [animReady, setAnimReady] = useState(false);

  // Measure target rect and force initial frame before transitioning to 'open'
  useIsoLayoutEffect(() => {
    if (!rendered || !isOpen) {
      setAnimReady(false);
      return;
    }
    const node = panelRef.current;
    if (node) {
      const targetRect = node.getBoundingClientRect();
      const computed = computeOriginTransform(originRect, targetRect, {
        fallbackScale: spec.fallbackScale,
        minScale: spec.minScale,
        maxScale: spec.maxScale,
      });
      setDeltaCss(computed);
    } else {
      setDeltaCss({
        dx: 0,
        dy: 18,
        sx: spec.fallbackScale,
        sy: spec.fallbackScale,
      });
    }
    setAnimReady(false);
    let raf1 = 0;
    let raf2 = 0;
    raf1 = window.requestAnimationFrame(() => {
      if (panelRef.current) {
        void panelRef.current.getBoundingClientRect();
      }
      raf2 = window.requestAnimationFrame(() => {
        setAnimReady(true);
      });
    });
    return () => {
      window.cancelAnimationFrame(raf1);
      window.cancelAnimationFrame(raf2);
    };
  }, [isOpen, originRect, rendered, spec.fallbackScale, spec.maxScale, spec.minScale]);

  useEffect(() => {
    if (!isOpen || !onDismiss || disableEscape) return;
    const token = Symbol('expand-surface');
    activeDismissStack.push(token);
    const onKey = (e: KeyboardEvent) => {
      if (e.key !== 'Escape') return;
      if (activeDismissStack[activeDismissStack.length - 1] !== token) return;
      e.stopPropagation();
      onDismiss();
    };
    window.addEventListener('keydown', onKey);
    return () => {
      window.removeEventListener('keydown', onKey);
      const idx = activeDismissStack.lastIndexOf(token);
      if (idx >= 0) activeDismissStack.splice(idx, 1);
    };
  }, [disableEscape, isOpen, onDismiss]);

  if (!rendered) return null;

  const effectivePhase: ExpandPhase =
    phase === 'closing' ? 'closing' : animReady ? 'open' : 'entering';
  const durationMs =
    reduced ? 120 : effectivePhase === 'closing' ? spec.closeMs : spec.openMs;
  const easing = effectivePhase === 'closing' ? spec.closeEasing : spec.openEasing;

  return (
    <div
      className={`${containerClassName} ${zIndexClassName} ${
        effectivePhase === 'closing' ? 'pointer-events-none' : ''
      }`}
      data-testid={testId}
      data-state={effectivePhase}
      role={role}
      aria-modal={role === 'dialog' ? true : undefined}
      aria-label={ariaLabel}
    >
      {/* Backdrop Scrim */}
      {backdropClassName && (
        <div
          aria-hidden="true"
          className={`fixed inset-0 ${backdropClassName}`}
          style={{
            opacity: effectivePhase === 'open' ? 1 : 0,
            transition: `opacity ${durationMs}ms ${easing}`,
          }}
          onClick={effectivePhase === 'open' ? onDismiss : undefined}
        />
      )}

      {/* Origin-Expanding Surface */}
      <div
        ref={panelRef}
        className={`relative ${panelClassName}`}
        style={{
          ...panelStyle,
          transformOrigin: 'center center',
          transform: formatOriginTransformCss(deltaCss, effectivePhase, reduced),
          borderRadius:
            kind === 'page' && !reduced
              ? effectivePhase === 'open'
                ? '0px'
                : '28px'
              : undefined,
          opacity:
            effectivePhase === 'open'
              ? 1
              : effectivePhase === 'closing'
              ? 0
              : kind === 'page'
              ? 0.78
              : 0.45,
          transition:
            effectivePhase === 'entering'
              ? 'none'
              : `transform ${durationMs}ms ${easing}, opacity ${Math.round(
                  durationMs * (kind === 'page' ? 0.55 : 0.72)
                )}ms ${easing}${kind === 'page' ? `, border-radius ${durationMs}ms ${easing}` : ''}`,
          willChange: 'transform, opacity',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {children}
      </div>
    </div>
  );
};

interface ExpandPopoverProps {
  isOpen: boolean;
  className?: string;
  style?: React.CSSProperties;
  originClassName?: string;
  kind?: 'menu' | 'panel';
  testId?: string;
  children: React.ReactNode;
}

/**
 * Anchor-origin expanding menu / popover wrapper with smooth enter and exit animations.
 */
export const ExpandPopover: React.FC<ExpandPopoverProps> = ({
  isOpen,
  className = '',
  style,
  originClassName = 'origin-top-right',
  kind = 'menu',
  testId,
  children,
}) => {
  const spec = EXPAND_MOTION_SPECS[kind];
  const { rendered, phase, reduced } = useExpandLifecycle(isOpen, spec.openMs, spec.closeMs);
  const elRef = useRef<HTMLDivElement | null>(null);
  const [animReady, setAnimReady] = useState(false);

  useIsoLayoutEffect(() => {
    if (!rendered || !isOpen) {
      setAnimReady(false);
      return;
    }
    setAnimReady(false);
    let raf1 = 0;
    let raf2 = 0;
    raf1 = window.requestAnimationFrame(() => {
      if (elRef.current) {
        void elRef.current.getBoundingClientRect();
      }
      raf2 = window.requestAnimationFrame(() => {
        setAnimReady(true);
      });
    });
    return () => {
      window.cancelAnimationFrame(raf1);
      window.cancelAnimationFrame(raf2);
    };
  }, [isOpen, rendered]);

  if (!rendered) return null;

  const effectivePhase: ExpandPhase =
    phase === 'closing' ? 'closing' : animReady ? 'open' : 'entering';
  const durationMs =
    reduced ? 100 : effectivePhase === 'closing' ? spec.closeMs : spec.openMs;
  const easing = effectivePhase === 'closing' ? spec.closeEasing : spec.openEasing;

  const transformValue = reduced
    ? 'translate3d(0px, 0px, 0px) scale3d(1, 1, 1)'
    : effectivePhase === 'open'
    ? 'translate3d(0px, 0px, 0px) scale3d(1, 1, 1)'
    : effectivePhase === 'closing'
    ? kind === 'panel'
      ? 'translate3d(0px, -10px, 0px) scale3d(0.96, 0.94, 1)'
      : 'translate3d(0px, -8px, 0px) scale3d(0.84, 0.78, 1)'
    : kind === 'panel'
    ? 'translate3d(0px, -12px, 0px) scale3d(0.95, 0.92, 1)'
    : 'translate3d(0px, -10px, 0px) scale3d(0.76, 0.68, 1)';

  return (
    <div
      ref={elRef}
      data-testid={testId}
      data-state={effectivePhase}
      className={`${originClassName} ${className} ${
        effectivePhase === 'closing' ? 'pointer-events-none' : ''
      }`}
      style={{
        ...style,
        transform: transformValue,
        opacity: effectivePhase === 'open' ? 1 : 0,
        transition:
          effectivePhase === 'entering'
            ? 'none'
            : `transform ${durationMs}ms ${easing}, opacity ${Math.round(
                durationMs * 0.75
              )}ms ${easing}`,
        willChange: 'transform, opacity',
      }}
    >
      {children}
    </div>
  );
};
