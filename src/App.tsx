import React, { useCallback, useEffect, useRef, useState } from 'react';
import { UploadCloud, X } from 'lucide-react';
import { EchoXProvider, useEchoX } from './context/EchoXContext';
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

type AppRoute =
  | { kind: 'tab'; tab: NavTab }
  | { kind: 'album'; albumKey: string }
  | { kind: 'artist'; artistName: string }
  | { kind: 'smartCollection'; type: SmartCollectionType }
  | { kind: 'playlist'; playlistId: number };

const EchoXShell: React.FC = () => {
  const {
    playbackState,
    importAudioFilesList,
    importFolderFilesList,
    setFileInputTrigger,
    toastMessage,
    dismissToast,
  } = useEchoX();

  const [routeStack, setRouteStack] = useState<AppRoute[]>([{ kind: 'tab', tab: 'home' }]);
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [nowPlayingExpanded, setNowPlayingExpanded] = useState(false);
  const [navVisible, setNavVisible] = useState(true);
  const [isDraggingFiles, setIsDraggingFiles] = useState(false);

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const folderInputRef = useRef<HTMLInputElement | null>(null);
  const scrollRef = useRef<HTMLDivElement | null>(null);
  const lastScrollTopRef = useRef(0);
  const dragDepthRef = useRef(0);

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

  const pushRoute = useCallback((next: AppRoute) => {
    setRouteStack((prev) => [...prev, next]);
    setNavVisible(true);
    if (scrollRef.current) scrollRef.current.scrollTop = 0;
  }, []);

  const popRoute = useCallback(() => {
    setRouteStack((prev) => (prev.length > 1 ? prev.slice(0, prev.length - 1) : prev));
    setNavVisible(true);
  }, []);

  const selectTab = useCallback((tab: NavTab) => {
    setActiveTab(tab);
    setRouteStack([{ kind: 'tab', tab }]);
    setNavVisible(true);
    if (scrollRef.current) scrollRef.current.scrollTop = 0;
  }, []);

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

  const hasMiniPlayer = playbackState.currentSong != null && !nowPlayingExpanded;

  return (
    <div
      className="relative h-screen w-full flex overflow-hidden theme-transition"
      style={{ backgroundColor: 'var(--ex-bg)', color: 'var(--ex-on-surface)' }}
      onDragEnter={handleDragEnter}
      onDragOver={handleDragOver}
      onDragLeave={handleDragLeave}
      onDrop={handleDrop}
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
        <main
          ref={scrollRef}
          onScroll={handleScroll}
          className={`flex-1 min-h-0 overflow-y-auto ${
            hasMiniPlayer ? 'pb-40 sm:pb-28' : 'pb-24 sm:pb-10'
          }`}
        >
          {currentRoute.kind === 'tab' && currentRoute.tab === 'home' && (
            <HomeScreen
              onOpenSettings={() => setSettingsOpen(true)}
              onOpenSmartCollection={(type) =>
                pushRoute({ kind: 'smartCollection', type })
              }
            />
          )}
          {currentRoute.kind === 'tab' && currentRoute.tab === 'search' && (
            <SearchScreen
              onOpenAlbum={(albumKey) => pushRoute({ kind: 'album', albumKey })}
              onOpenArtist={(artistName) => pushRoute({ kind: 'artist', artistName })}
            />
          )}
          {currentRoute.kind === 'tab' && currentRoute.tab === 'library' && (
            <LibraryScreen
              onOpenSettings={() => setSettingsOpen(true)}
              onOpenAlbum={(albumKey) => pushRoute({ kind: 'album', albumKey })}
              onOpenArtist={(artistName) => pushRoute({ kind: 'artist', artistName })}
              onOpenSmartCollection={(type) =>
                pushRoute({ kind: 'smartCollection', type })
              }
              onOpenPlaylist={(playlistId) => pushRoute({ kind: 'playlist', playlistId })}
            />
          )}
          {currentRoute.kind === 'album' && (
            <AlbumDetailScreen albumKey={currentRoute.albumKey} onBack={popRoute} />
          )}
          {currentRoute.kind === 'artist' && (
            <ArtistDetailScreen artistName={currentRoute.artistName} onBack={popRoute} />
          )}
          {currentRoute.kind === 'smartCollection' && (
            <CollectionSongsDetailScreen smartType={currentRoute.type} onBack={popRoute} />
          )}
          {currentRoute.kind === 'playlist' && (
            <CollectionSongsDetailScreen playlistId={currentRoute.playlistId} onBack={popRoute} />
          )}
        </main>

        {/* Bottom Floating Stack (MiniPlayer + Mobile Nav Pill) */}
        <div className="pointer-events-none fixed bottom-0 left-0 right-0 sm:left-[88px] z-30 px-3 pb-3 sm:pb-4 flex flex-col items-center gap-2.5">
          {hasMiniPlayer && (
            <div className="pointer-events-auto w-full flex justify-center">
              <MiniPlayerBar onExpand={() => setNowPlayingExpanded(true)} />
            </div>
          )}
          <FloatingPillNavBar
            currentTab={activeTab}
            onSelectTab={selectTab}
            visible={navVisible}
          />
        </div>
      </div>

      {/* Fullscreen Now Playing + Integrated Lyrics */}
      {nowPlayingExpanded && (
        <NowPlayingOverlay onCollapse={() => setNowPlayingExpanded(false)} />
      )}

      {/* Settings Sheet */}
      {settingsOpen && <EchoXSettingsSheet onClose={() => setSettingsOpen(false)} />}

      {/* Drag & Drop Audio Overlay */}
      {isDraggingFiles && (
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
        <div className="fixed top-4 left-1/2 -translate-x-1/2 z-[60] max-w-md w-[calc(100%-2rem)]">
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
