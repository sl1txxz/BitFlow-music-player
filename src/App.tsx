import React, { useCallback, useEffect, useRef, useState } from 'react';
import { App as CapacitorApp } from '@capacitor/app';
import { UploadCloud, X } from 'lucide-react';
import { EchoXProvider, useEchoX } from './context/EchoXContext';
import { isNativeAndroid } from './services/nativeMusic';
import { SmartCollectionType } from './types/music';
import {
  DesktopNavigationRail,
  FloatingPillNavBar,
  NavTab,
} from './components/FloatingPillNavBar';
import { HomeScreen } from './screens/HomeScreen';
import { SearchScreen } from './screens/SearchScreen';
import { LibraryScreen } from './screens/LibraryScreen';
import {
  AlbumDetailScreen,
  ArtistDetailScreen,
  CollectionSongsDetailScreen,
} from './screens/DetailScreens';
import { MiniPlayerBar } from './screens/MiniPlayerBar';
import { NowPlayingOverlay } from './screens/NowPlayingOverlay';
import { EchoXSettingsSheet } from './screens/EchoXSettingsSheet';
import { ExpressiveLoadingIndicator } from './components/ExpressiveLoadingIndicator';
import { ExpandSurface, hasActiveDismissSurface } from './components/ExpandReveal';
import {
  EXPAND_MOTION_SPECS,
  OriginRect,
  captureOriginRect,
} from './utils/expandTransition';
import {
  PULL_THRESHOLD_PX,
  computeDampedPull,
  computePullProgress,
  resolvePullAxis,
  shouldTriggerPullReload,
} from './utils/pullToRefresh';

type DetailRoute =
  | { kind: 'album'; albumKey: string; originRect?: OriginRect | null }
  | { kind: 'artist'; artistName: string; originRect?: OriginRect | null }
  | { kind: 'smartCollection'; type: SmartCollectionType; originRect?: OriginRect | null }
  | { kind: 'playlist'; playlistId: number; originRect?: OriginRect | null };

type AppRoute = { kind: 'tab'; tab: NavTab } | DetailRoute;

const EchoXShell: React.FC = () => {
  const {
    playbackState,
    nowPlayingExpanded,
    openNowPlaying,
    closeNowPlaying,
    importAudioFilesList,
    importFolderFilesList,
    reloadPageData,
    setFileInputTrigger,
    toastMessage,
    dismissToast,
  } = useEchoX();

  const [routeStack, setRouteStack] = useState<AppRoute[]>([{ kind: 'tab', tab: 'home' }]);
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [settingsOriginRect, setSettingsOriginRect] = useState<OriginRect | null>(null);
  const [detailVisible, setDetailVisible] = useState(false);
  const [closingDetail, setClosingDetail] = useState<DetailRoute | null>(null);
  const detailCloseTimerRef = useRef<number | null>(null);
  const [navVisible, setNavVisible] = useState(true);
  const [isDraggingFiles, setIsDraggingFiles] = useState(false);
  const [isReloading, setIsReloading] = useState(false);
  const [reloadNonces, setReloadNonces] = useState<Record<NavTab, number>>({
    home: 0,
    search: 0,
    library: 0,
  });
  const [pullDistance, setPullDistance] = useState(0);
  const [isPulling, setIsPulling] = useState(false);

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const folderInputRef = useRef<HTMLInputElement | null>(null);
  const scrollRef = useRef<HTMLDivElement | null>(null);
  const lastScrollTopRef = useRef(0);
  const dragDepthRef = useRef(0);
  const pullStartRef = useRef<{
    x: number;
    y: number;
    pointerId: number | null;
    source: 'touch' | 'mouse';
    locked: 'pull' | 'ignore' | null;
  } | null>(null);
  const pullDistanceRef = useRef(0);
  const suppressClickRef = useRef(false);
  const reloadingRef = useRef(false);

  // Set directory selection attributes safely without TS warnings
  useEffect(() => {
    const el = folderInputRef.current;
    if (el) {
      el.setAttribute('webkitdirectory', '');
      el.setAttribute('directory', '');
    }
  }, []);

  useEffect(() => {
    setFileInputTrigger({
      openFiles: () => fileInputRef.current?.click(),
      openFolder: () => folderInputRef.current?.click(),
    });
  }, [setFileInputTrigger]);

  const currentRoute = routeStack[routeStack.length - 1] ?? { kind: 'tab', tab: 'home' };
  const currentDetail: DetailRoute | null = currentRoute.kind !== 'tab' ? currentRoute : null;
  const renderedDetail: DetailRoute | null = currentDetail ?? closingDetail;

  useEffect(() => {
    return () => {
      if (detailCloseTimerRef.current) window.clearTimeout(detailCloseTimerRef.current);
    };
  }, []);

  const openSettings = useCallback((el?: HTMLElement | null) => {
    setSettingsOriginRect(captureOriginRect(el));
    setSettingsOpen(true);
  }, []);

  const pushRoute = useCallback((next: AppRoute) => {
    if (detailCloseTimerRef.current) {
      window.clearTimeout(detailCloseTimerRef.current);
      detailCloseTimerRef.current = null;
    }
    setClosingDetail(null);
    setRouteStack((prev) => [...prev, next]);
    setDetailVisible(next.kind !== 'tab');
    setNavVisible(true);
  }, []);

  const popRoute = useCallback(() => {
    const top = routeStack[routeStack.length - 1];
    if (!top || top.kind === 'tab') return;
    setClosingDetail(top);
    setDetailVisible(false);
    setNavVisible(true);
    if (detailCloseTimerRef.current) window.clearTimeout(detailCloseTimerRef.current);
    detailCloseTimerRef.current = window.setTimeout(() => {
      setRouteStack((prev) => (prev.length > 1 ? prev.slice(0, prev.length - 1) : prev));
      setClosingDetail(null);
      detailCloseTimerRef.current = null;
    }, EXPAND_MOTION_SPECS.page.closeMs + 20);
  }, [routeStack]);

  const selectTab = useCallback((tab: NavTab) => {
    if (detailCloseTimerRef.current) {
      window.clearTimeout(detailCloseTimerRef.current);
      detailCloseTimerRef.current = null;
    }
    setClosingDetail(null);
    setDetailVisible(false);
    setActiveTab(tab);
    setRouteStack([{ kind: 'tab', tab }]);
    setNavVisible(true);
    if (scrollRef.current) scrollRef.current.scrollTop = 0;
  }, []);

  // Android hardware back button closes topmost open surface before minimizing
  useEffect(() => {
    if (!isNativeAndroid()) return;
    let handle: { remove: () => Promise<void> } | null = null;
    void CapacitorApp.addListener('backButton', () => {
      if (hasActiveDismissSurface()) {
        window.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true, cancelable: true }));
        return;
      }
      if (settingsOpen) {
        setSettingsOpen(false);
        return;
      }
      if (nowPlayingExpanded) {
        closeNowPlaying();
        return;
      }
      if (currentRoute.kind !== 'tab') {
        popRoute();
        return;
      }
      void CapacitorApp.minimizeApp();
    }).then((listener) => {
      handle = listener;
    });
    return () => {
      if (handle) void handle.remove();
    };
  }, [closeNowPlaying, currentRoute.kind, nowPlayingExpanded, popRoute, settingsOpen]);

  const handleScroll = useCallback(() => {
    const el = scrollRef.current;
    if (!el) return;
    const st = el.scrollTop;
    const delta = st - lastScrollTopRef.current;
    if (st < 20) {
      setNavVisible(true);
    } else if (delta > 24) {
      setNavVisible(false);
    } else if (delta < -14) {
      setNavVisible(true);
    }
    lastScrollTopRef.current = st;
  }, []);

  const triggerPageReload = useCallback(async () => {
    if (reloadingRef.current) return;
    const targetTab: NavTab =
      currentRoute.kind === 'tab' ? currentRoute.tab : activeTab;
    reloadingRef.current = true;
    setIsReloading(true);
    setIsPulling(false);
    setNavVisible(true);
    const minWait = new Promise<void>((resolve) => window.setTimeout(resolve, 820));
    try {
      await Promise.all([reloadPageData(), minWait]);
      setReloadNonces((prev) => ({ ...prev, [targetTab]: prev[targetTab] + 1 }));
    } finally {
      reloadingRef.current = false;
      setIsReloading(false);
      pullDistanceRef.current = 0;
      setPullDistance(0);
      setIsPulling(false);
    }
  }, [activeTab, currentRoute, reloadPageData]);

  const canPullReload = currentRoute.kind === 'tab' && !nowPlayingExpanded && !settingsOpen;

  const isExcludedFromPull = (target: EventTarget | null): boolean => {
    if (!(target instanceof HTMLElement)) return false;
    return Boolean(
      target.closest('input, textarea, select, [role="slider"], [data-no-pull="true"], .overflow-x-auto')
    );
  };

  const resetPullState = useCallback((el?: HTMLElement | null, pointerId?: number | null) => {
    if (el && typeof pointerId === 'number') {
      try {
        if (el.hasPointerCapture(pointerId)) {
          el.releasePointerCapture(pointerId);
        }
      } catch {
        // ignore
      }
    }
    pullStartRef.current = null;
    pullDistanceRef.current = 0;
    setIsPulling(false);
    setPullDistance(0);
  }, []);

  // Non-passive touch listeners so pulling down at scrollTop=0 prevents native overscroll hijack
  useEffect(() => {
    const scroller = scrollRef.current;
    if (!scroller || !canPullReload) return;

    const onTouchStart = (e: TouchEvent) => {
      if (reloadingRef.current || e.touches.length !== 1) return;
      if (scroller.scrollTop > 2) return;
      if (isExcludedFromPull(e.target)) return;
      const touch = e.touches[0];
      pullStartRef.current = {
        x: touch.clientX,
        y: touch.clientY,
        pointerId: null,
        source: 'touch',
        locked: null,
      };
    };

    const onTouchMove = (e: TouchEvent) => {
      const start = pullStartRef.current;
      if (!start || start.source !== 'touch' || reloadingRef.current) return;
      if (e.touches.length !== 1) return;
      const touch = e.touches[0];
      const dx = touch.clientX - start.x;
      const dy = touch.clientY - start.y;

      if (!start.locked) {
        const nextAxis = resolvePullAxis(dx, dy, scroller.scrollTop);
        if (!nextAxis) return;
        start.locked = nextAxis;
        if (nextAxis === 'pull') {
          window.getSelection?.()?.removeAllRanges();
          setIsPulling(true);
        }
      }

      if (start.locked === 'pull') {
        if (e.cancelable) e.preventDefault();
        const damped = computeDampedPull(dy);
        pullDistanceRef.current = damped;
        setPullDistance(damped);
      }
    };

    const finishTouch = () => {
      const start = pullStartRef.current;
      if (!start || start.source !== 'touch') return;
      const lockedPull = start.locked === 'pull';
      const dist = pullDistanceRef.current;
      const shouldReload = lockedPull && shouldTriggerPullReload(dist);
      if (lockedPull && dist > 10) {
        suppressClickRef.current = true;
        window.setTimeout(() => {
          suppressClickRef.current = false;
        }, 120);
      }
      resetPullState(scroller, null);
      if (shouldReload) {
        void triggerPageReload();
      }
    };

    scroller.addEventListener('touchstart', onTouchStart, { passive: true });
    scroller.addEventListener('touchmove', onTouchMove, { passive: false });
    scroller.addEventListener('touchend', finishTouch, { passive: true });
    scroller.addEventListener('touchcancel', finishTouch, { passive: true });

    return () => {
      scroller.removeEventListener('touchstart', onTouchStart);
      scroller.removeEventListener('touchmove', onTouchMove);
      scroller.removeEventListener('touchend', finishTouch);
      scroller.removeEventListener('touchcancel', finishTouch);
    };
  }, [canPullReload, resetPullState, triggerPageReload]);

  // Drag & drop audio import
  const handleDragEnter = (e: React.DragEvent) => {
    if (e.dataTransfer.types.includes('Files')) {
      e.preventDefault();
      dragDepthRef.current += 1;
      setIsDraggingFiles(true);
    }
  };

  const handleDragOver = (e: React.DragEvent) => {
    if (e.dataTransfer.types.includes('Files')) {
      e.preventDefault();
    }
  };

  const handleDragLeave = (e: React.DragEvent) => {
    if (e.dataTransfer.types.includes('Files')) {
      e.preventDefault();
      dragDepthRef.current = Math.max(0, dragDepthRef.current - 1);
      if (dragDepthRef.current === 0) setIsDraggingFiles(false);
    }
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    dragDepthRef.current = 0;
    setIsDraggingFiles(false);
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      void importAudioFilesList(e.dataTransfer.files);
    }
  };

  const hasMiniPlayer = playbackState.currentSong != null;
  const nativeAndroid = isNativeAndroid();

  return (
    <div
      className="relative h-[100dvh] w-full flex overflow-hidden theme-transition"
      style={{ backgroundColor: 'var(--ex-bg)', color: 'var(--ex-on-surface)' }}
      onDragEnter={nativeAndroid ? undefined : handleDragEnter}
      onDragOver={nativeAndroid ? undefined : handleDragOver}
      onDragLeave={nativeAndroid ? undefined : handleDragLeave}
      onDrop={nativeAndroid ? undefined : handleDrop}
    >
      {/* Hidden native inputs for audio files & folders */}
      <input
        ref={fileInputRef}
        type="file"
        accept="audio/*,.mp3,.flac,.m4a,.wav,.ogg,.opus,.aac,.wma,.alac"
        multiple
        className="hidden"
        onChange={(e) => {
          if (e.target.files && e.target.files.length > 0) {
            void importAudioFilesList(e.target.files);
          }
          e.currentTarget.value = '';
        }}
      />
      <input
        ref={folderInputRef}
        type="file"
        multiple
        className="hidden"
        onChange={(e) => {
          if (e.target.files && e.target.files.length > 0) {
            void importFolderFilesList(e.target.files);
          }
          e.currentTarget.value = '';
        }}
      />

      {/* Desktop Rail */}
      <DesktopNavigationRail currentTab={activeTab} onSelectTab={selectTab} />

      {/* Main Content Area */}
      <div className="relative flex-1 min-w-0 h-full flex flex-col">
        {/* Material 3 Expressive PullToRefresh / Page Reload LoadingIndicator */}
        {(isReloading || pullDistance > 6) && currentRoute.kind === 'tab' && (
          <div
            aria-live="polite"
            data-testid="pull-to-refresh-indicator"
            className="pointer-events-none absolute top-0 inset-x-0 z-40 flex justify-center"
            style={{
              transform: `translate3d(0, ${
                isReloading
                  ? 18
                  : Math.min(58, Math.max(-44, pullDistance * 0.68 - 34))
              }px, 0) scale(${
                isReloading
                  ? 1
                  : Math.min(1, 0.55 + computePullProgress(pullDistance) * 0.45)
              })`,
              opacity: isReloading ? 1 : Math.min(1, pullDistance / 30),
              transition: isPulling
                ? 'none'
                : 'transform 340ms cubic-bezier(0.22, 1, 0.36, 1), opacity 240ms ease',
            }}
          >
            <ExpressiveLoadingIndicator
              variant="contained"
              size={50}
              progress={isReloading ? undefined : computePullProgress(pullDistance)}
              label={`Reloading ${currentRoute.tab}`}
            />
          </div>
        )}

        <main
          ref={scrollRef}
          onScroll={handleScroll}
          onClickCapture={(e) => {
            if (suppressClickRef.current) {
              e.preventDefault();
              e.stopPropagation();
              suppressClickRef.current = false;
            }
          }}
          onPointerDown={(e) => {
            if (e.pointerType === 'touch') return; // Handled by non-passive touch listeners
            if (!canPullReload || reloadingRef.current || e.button !== 0) return;
            const scroller = scrollRef.current;
            if (!scroller || scroller.scrollTop > 2) return;
            if (isExcludedFromPull(e.target)) return;
            pullStartRef.current = {
              x: e.clientX,
              y: e.clientY,
              pointerId: e.pointerId,
              source: 'mouse',
              locked: null,
            };
          }}
          onPointerMove={(e) => {
            const start = pullStartRef.current;
            if (!start || start.source !== 'mouse' || reloadingRef.current) return;
            const dx = e.clientX - start.x;
            const dy = e.clientY - start.y;

            if (!start.locked) {
              const nextAxis = resolvePullAxis(dx, dy, scrollRef.current?.scrollTop ?? 0);
              if (!nextAxis) return;
              start.locked = nextAxis;
              if (nextAxis === 'pull') {
                window.getSelection?.()?.removeAllRanges();
                setIsPulling(true);
                try {
                  e.currentTarget.setPointerCapture(e.pointerId);
                } catch {
                  // ignore
                }
              }
            }

            if (start.locked === 'pull') {
              const damped = computeDampedPull(dy);
              pullDistanceRef.current = damped;
              setPullDistance(damped);
            }
          }}
          onPointerUp={(e) => {
            const start = pullStartRef.current;
            if (!start || start.source !== 'mouse') return;
            const lockedPull = start.locked === 'pull';
            const dist = pullDistanceRef.current;
            const shouldReload = lockedPull && shouldTriggerPullReload(dist);
            if (lockedPull && dist > 10) {
              suppressClickRef.current = true;
              window.setTimeout(() => {
                suppressClickRef.current = false;
              }, 120);
            }
            resetPullState(e.currentTarget, start.pointerId);
            if (shouldReload) {
              void triggerPageReload();
            }
          }}
          onPointerCancel={(e) => {
            const start = pullStartRef.current;
            if (!start || start.source !== 'mouse') return;
            resetPullState(e.currentTarget, start.pointerId);
          }}
          className={`flex-1 min-h-0 overflow-y-auto overscroll-y-contain ${
            isPulling ? 'select-none' : ''
          } ${
            hasMiniPlayer
              ? 'pb-[calc(11.5rem+env(safe-area-inset-bottom))] sm:pb-32'
              : 'pb-[calc(6.75rem+env(safe-area-inset-bottom))] sm:pb-12'
          }`}
        >
          <div
            style={{
              transform:
                isReloading || pullDistance > 0
                  ? `translate3d(0, ${
                      isReloading ? 46 : Math.round(pullDistance * 0.45)
                    }px, 0)`
                  : undefined,
              transition: isPulling
                ? 'none'
                : 'transform 340ms cubic-bezier(0.22, 1, 0.36, 1)',
            }}
          >
            {activeTab === 'home' && (
              <HomeScreen
                onOpenSettings={(el) => openSettings(el)}
                onOpenSmartCollection={(type, el) =>
                  pushRoute({
                    kind: 'smartCollection',
                    type,
                    originRect: captureOriginRect(el),
                  })
                }
                reloadNonce={reloadNonces.home}
              />
            )}
            {activeTab === 'search' && (
              <SearchScreen
                onOpenAlbum={(albumKey, el) =>
                  pushRoute({
                    kind: 'album',
                    albumKey,
                    originRect: captureOriginRect(el),
                  })
                }
                onOpenArtist={(artistName, el) =>
                  pushRoute({
                    kind: 'artist',
                    artistName,
                    originRect: captureOriginRect(el),
                  })
                }
                reloadNonce={reloadNonces.search}
              />
            )}
            {activeTab === 'library' && (
              <LibraryScreen
                onOpenSettings={(el) => openSettings(el)}
                onOpenAlbum={(albumKey, el) =>
                  pushRoute({
                    kind: 'album',
                    albumKey,
                    originRect: captureOriginRect(el),
                  })
                }
                onOpenArtist={(artistName, el) =>
                  pushRoute({
                    kind: 'artist',
                    artistName,
                    originRect: captureOriginRect(el),
                  })
                }
                onOpenSmartCollection={(type, el) =>
                  pushRoute({
                    kind: 'smartCollection',
                    type,
                    originRect: captureOriginRect(el),
                  })
                }
                onOpenPlaylist={(playlistId, el) =>
                  pushRoute({
                    kind: 'playlist',
                    playlistId,
                    originRect: captureOriginRect(el),
                  })
                }
                reloadNonce={reloadNonces.library}
              />
            )}
          </div>
        </main>

        {/* Animated Detail Page Overlay (Album, Artist, Playlist, Smart Collections) */}
        <ExpandSurface
          isOpen={detailVisible && Boolean(currentDetail)}
          originRect={renderedDetail?.originRect ?? null}
          kind="page"
          onDismiss={popRoute}
          backdropClassName="bg-black/45"
          containerClassName="fixed inset-0 sm:left-[88px] overflow-hidden"
          panelClassName={`w-full h-full overflow-y-auto overscroll-y-contain pt-[env(safe-area-inset-top)] ${
            hasMiniPlayer
              ? 'pb-[calc(11.5rem+env(safe-area-inset-bottom))] sm:pb-32'
              : 'pb-[calc(6.75rem+env(safe-area-inset-bottom))] sm:pb-12'
          }`}
          panelStyle={{
            backgroundColor: 'var(--ex-bg)',
            color: 'var(--ex-on-surface)',
          }}
          zIndexClassName="z-20"
          role="region"
          ariaLabel={renderedDetail ? `${renderedDetail.kind} details` : 'Details'}
          testId="detail-page-overlay"
        >
          {renderedDetail?.kind === 'album' && (
            <AlbumDetailScreen albumKey={renderedDetail.albumKey} onBack={popRoute} />
          )}
          {renderedDetail?.kind === 'artist' && (
            <ArtistDetailScreen artistName={renderedDetail.artistName} onBack={popRoute} />
          )}
          {renderedDetail?.kind === 'smartCollection' && (
            <CollectionSongsDetailScreen smartType={renderedDetail.type} onBack={popRoute} />
          )}
          {renderedDetail?.kind === 'playlist' && (
            <CollectionSongsDetailScreen playlistId={renderedDetail.playlistId} onBack={popRoute} />
          )}
        </ExpandSurface>

        {/* Bottom Floating Stack (MiniPlayer + Mobile Nav Pill) */}
        <div className="pointer-events-none fixed bottom-0 left-0 right-0 sm:left-[88px] z-30 px-3 pb-[max(env(safe-area-inset-bottom),12px)] sm:pb-4 flex flex-col items-center gap-2.5">
          {hasMiniPlayer && (
            <div className="pointer-events-auto w-full flex justify-center">
              <MiniPlayerBar
                isExpanded={nowPlayingExpanded}
                onExpand={openNowPlaying}
              />
            </div>
          )}
          <FloatingPillNavBar
            currentTab={activeTab}
            onSelectTab={selectTab}
            visible={navVisible && !nowPlayingExpanded}
          />
        </div>
      </div>

      {/* Fullscreen Now Playing + Integrated Lyrics */}
      <NowPlayingOverlay
        isOpen={nowPlayingExpanded}
        onCollapse={closeNowPlaying}
      />

      {/* Settings Sheet */}
      <EchoXSettingsSheet
        isOpen={settingsOpen}
        originRect={settingsOriginRect}
        onClose={() => setSettingsOpen(false)}
      />

      {/* Drag & Drop Audio Overlay (web only) */}
      {!nativeAndroid && isDraggingFiles && (
        <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-6 pointer-events-none">
          <div
            className="rounded-[32px] border-2 border-dashed p-10 flex flex-col items-center text-center gap-3 max-w-sm"
            style={{
              borderColor: 'var(--ex-primary)',
              backgroundColor: 'var(--ex-surface-container)',
            }}
          >
            <UploadCloud size={44} style={{ color: 'var(--ex-primary)' }} />
            <div className="text-[18px] font-extrabold">Drop audio files to import</div>
            <p className="text-[13px]" style={{ color: 'var(--ex-on-surface-variant)' }}>
              MP3, FLAC, M4A, WAV, OGG, OPUS & AAC supported
            </p>
          </div>
        </div>
      )}

      {/* Snackbar Toast */}
      {toastMessage && (
        <div className="fixed top-[max(env(safe-area-inset-top),16px)] left-1/2 -translate-x-1/2 z-[60] max-w-md w-[calc(100%-2rem)]">
          <div
            className="rounded-2xl px-4 py-3 shadow-2xl border flex items-center justify-between gap-3 text-[13px] font-semibold"
            style={{
              backgroundColor: 'var(--ex-surface-highest)',
              borderColor: 'var(--ex-outline-variant)',
              color: 'var(--ex-on-surface)',
            }}
          >
            <span className="truncate">{toastMessage}</span>
            <button
              type="button"
              onClick={dismissToast}
              aria-label="Dismiss notification"
              className="w-6 h-6 rounded-full flex items-center justify-center hover:bg-white/10 shrink-0 cursor-pointer"
            >
              <X size={14} />
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export const App: React.FC = () => {
  return (
    <EchoXProvider>
      <EchoXShell />
    </EchoXProvider>
  );
};

export default App;
