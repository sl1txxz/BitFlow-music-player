import React from 'react';

export interface ConnectedButtonOption<T> {
  label: string;
  value: T;
  icon?: React.ReactNode;
}

interface ExpressiveConnectedButtonGroupProps<T extends string | number> {
  options: ConnectedButtonOption<T>[];
  selectedValue: T;
  onSelect: (value: T) => void;
  containerBg?: string;
  selectedBg?: string;
  selectedFg?: string;
  unselectedBg?: string;
  unselectedFg?: string;
  compact?: boolean;
  className?: string;
}

export function ExpressiveConnectedButtonGroup<T extends string | number>({
  options,
  selectedValue,
  onSelect,
  containerBg = 'transparent',
  selectedBg = 'var(--ex-primary)',
  selectedFg = 'var(--ex-on-primary)',
  unselectedBg = 'var(--ex-pill-inactive-bg)',
  unselectedFg = 'var(--ex-on-surface)',
  compact = false,
  className = '',
}: ExpressiveConnectedButtonGroupProps<T>) {
  return (
    <div
      className={`flex items-center gap-[3px] w-full ${className}`}
      style={{ backgroundColor: containerBg }}
      role="tablist"
    >
      {options.map((opt, idx) => {
        const selected = opt.value === selectedValue;
        const isFirst = idx === 0;
        const isLast = idx === options.length - 1;

        let borderRadius = '10px';
        if (selected) {
          borderRadius = '24px';
        } else if (isFirst && isLast) {
          borderRadius = '24px';
        } else if (isFirst) {
          borderRadius = '24px 8px 8px 24px';
        } else if (isLast) {
          borderRadius = '8px 24px 24px 8px';
        }

        return (
          <button
            key={String(opt.value)}
            type="button"
            role="tab"
            aria-selected={selected}
            onClick={() => onSelect(opt.value)}
            style={{
              backgroundColor: selected ? selectedBg : unselectedBg,
              color: selected ? selectedFg : unselectedFg,
              borderRadius,
            }}
            className={`flex-1 min-w-0 flex items-center justify-center gap-1.5 font-semibold tracking-tight transition-all duration-200 active:scale-[0.97] whitespace-nowrap cursor-pointer ${
              compact ? 'h-9 px-2.5 text-[12px]' : 'h-11 px-3 text-[13px]'
            }`}
          >
            {opt.icon && <span className="shrink-0 flex items-center">{opt.icon}</span>}
            <span className="truncate">{opt.label}</span>
          </button>
        );
      })}
    </div>
  );
}
