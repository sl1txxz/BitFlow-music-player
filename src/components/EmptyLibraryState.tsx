import React from 'react';
import { FolderPlus, FileAudio, Music2, RefreshCw } from 'lucide-react';
import { useEchoX } from '../context/EchoXContext';
import { isNativeAndroid } from '../services/nativeMusic';

export const EmptyLibraryState: React.FC = () => {
  const {
    isSyncing,
    hasAudioPermission,
    requestOrOpenFolderSync,
    requestFolderPicker,
    requestFilePicker,
  } = useEchoX();
  const nativeAndroid = isNativeAndroid();

  return (
    <div
      className="w-full rounded-[26px] p-6 border flex flex-col items-center text-center gap-3.5"
      style={{
        backgroundColor: 'var(--ex-surface-low)',
        borderColor: 'var(--ex-outline-variant)',
      }}
    >
      <div
        className="w-16 h-16 rounded-[22px] flex items-center justify-center"
        style={{
          backgroundColor: 'var(--ex-primary-container)',
          color: 'var(--ex-on-primary-container)',
        }}
      >
        <Music2 size={30} />
      </div>

      <div className="space-y-1 max-w-sm">
        <h3
          className="text-[19px] font-bold tracking-tight"
          style={{ color: 'var(--ex-on-surface)' }}
        >
          No music found yet
        </h3>
        <p
          className="text-[13px] leading-relaxed"
          style={{ color: 'var(--ex-on-surface-variant)' }}
        >
          {nativeAndroid
            ? 'Grant audio permission to scan all songs stored on your Android device directly via MediaStore, or import individual folders and files.'
            : 'Sync your device audio library or import music folders and files directly. You can also drag and drop audio tracks anywhere here.'}
        </p>
      </div>

      <div className="w-full max-w-xs flex flex-col gap-2.5 pt-1">
        <button
          type="button"
          onClick={() => void requestOrOpenFolderSync()}
          disabled={isSyncing}
          style={{
            backgroundColor: 'var(--ex-primary)',
            color: 'var(--ex-on-primary)',
          }}
          className="w-full h-11 rounded-[22px] font-semibold text-[14px] flex items-center justify-center gap-2 transition-transform active:scale-[0.98] disabled:opacity-60 whitespace-nowrap cursor-pointer"
        >
          <RefreshCw size={17} className={isSyncing ? 'animate-spin' : ''} />
          <span>
            {isSyncing
              ? 'Scanning...'
              : nativeAndroid && !hasAudioPermission
                ? 'Grant Audio Access'
                : 'Scan Device Music'}
          </span>
        </button>

        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => void requestFolderPicker()}
            style={{
              backgroundColor: 'var(--ex-surface-high)',
              color: 'var(--ex-on-surface)',
            }}
            className="h-10 px-3 rounded-[18px] font-semibold text-[13px] flex items-center justify-center gap-1.5 hover:opacity-90 transition-opacity whitespace-nowrap cursor-pointer"
          >
            <FolderPlus size={15} />
            <span>Folder</span>
          </button>
          <button
            type="button"
            onClick={requestFilePicker}
            style={{
              backgroundColor: 'var(--ex-surface-high)',
              color: 'var(--ex-on-surface)',
            }}
            className="h-10 px-3 rounded-[18px] font-semibold text-[13px] flex items-center justify-center gap-1.5 hover:opacity-90 transition-opacity whitespace-nowrap cursor-pointer"
          >
            <FileAudio size={15} />
            <span>Files</span>
          </button>
        </div>
      </div>
    </div>
  );
};
