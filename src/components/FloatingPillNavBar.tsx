import React from 'react';
import { Home, Library, Search } from 'lucide-react';

export type NavTab = 'home' | 'search' | 'library';

interface NavBarProps {
  currentTab: NavTab;
  onSelectTab: (tab: NavTab) => void;
  visible: boolean;
}

const ITEMS: Array<{
  id: NavTab;
  label: string;
  Icon: React.FC<{ size?: number; strokeWidth?: number; className?: string }>;
}> = [
  { id: 'home', label: 'Home', Icon: Home },
  { id: 'search', label: 'Search', Icon: Search },
  { id: 'library', label: 'Library', Icon: Library },
];

export const FloatingPillNavBar: React.FC<NavBarProps> = ({
  currentTab,
  onSelectTab,
  visible,
}) => {
  return (
    <nav
      aria-label="Primary navigation"
      className={`sm:hidden transition-all duration-300 ease-out flex justify-center w-full pointer-events-none ${
        visible ? 'translate-y-0 opacity-100' : 'translate-y-24 opacity-0'
      }`}
    >
      <div
        className="pointer-events-auto flex items-center gap-1.5 px-2.5 py-2 rounded-[32px] border shadow-[0_10px_32px_rgba(0,0,0,0.45)] backdrop-blur-xl"
        style={{
          backgroundColor: 'color-mix(in srgb, var(--ex-surface-high) 92%, transparent)',
          borderColor: 'color-mix(in srgb, var(--ex-outline-variant) 85%, transparent)',
        }}
      >
        {ITEMS.map(({ id, label, Icon }) => {
          const selected = currentTab === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onSelectTab(id)}
              aria-current={selected ? 'page' : undefined}
              style={{
                backgroundColor: selected ? 'var(--ex-primary-container)' : 'transparent',
                color: selected ? 'var(--ex-on-primary-container)' : 'var(--ex-on-surface-variant)',
              }}
              className={`min-h-[46px] rounded-[24px] flex items-center justify-center transition-all duration-250 ease-out whitespace-nowrap shrink-0 cursor-pointer active:scale-95 ${
                selected ? 'px-5 gap-2 shadow-sm' : 'px-4 gap-0'
              }`}
            >
              <Icon size={20} strokeWidth={selected ? 2.5 : 1.9} />
              <span
                className={`text-[13px] font-bold tracking-tight overflow-hidden transition-all duration-250 ${
                  selected ? 'max-w-[72px] opacity-100' : 'max-w-0 opacity-0'
                }`}
              >
                {label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
};

export const DesktopNavigationRail: React.FC<{
  currentTab: NavTab;
  onSelectTab: (tab: NavTab) => void;
}> = ({ currentTab, onSelectTab }) => {
  return (
    <aside
      aria-label="Primary navigation"
      className="hidden sm:flex flex-col items-center w-[88px] shrink-0 py-5 gap-3 border-r select-none"
      style={{
        backgroundColor: 'var(--ex-surface-container)',
        borderColor: 'var(--ex-outline-variant)',
      }}
    >
      <div className="mb-3 flex flex-col items-center gap-1.5">
        <img
          src="./assets/echox_icon.jpg"
          alt="EchoX"
          className="w-11 h-11 rounded-2xl object-cover shadow-md"
        />
        <span
          className="text-[11px] font-extrabold tracking-[0.14em]"
          style={{ color: 'var(--ex-on-surface)' }}
        >
          ECHOX
        </span>
      </div>

      <div className="flex flex-col items-center gap-2 w-full px-2.5">
        {ITEMS.map(({ id, label, Icon }) => {
          const selected = currentTab === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onSelectTab(id)}
              aria-current={selected ? 'page' : undefined}
              className="w-full py-2.5 rounded-2xl flex flex-col items-center justify-center gap-1 transition-all duration-150 cursor-pointer group active:scale-95"
              style={{
                backgroundColor: selected ? 'var(--ex-primary-container)' : 'transparent',
                color: selected ? 'var(--ex-on-primary-container)' : 'var(--ex-on-surface-variant)',
              }}
            >
              <Icon size={20} strokeWidth={selected ? 2.4 : 1.85} />
              <span className={`text-[11px] ${selected ? 'font-bold' : 'font-medium'}`}>
                {label}
              </span>
            </button>
          );
        })}
      </div>
    </aside>
  );
};
