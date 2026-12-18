# EchoX — Expressive Web Music Player

A React + TypeScript rewrite of the **EchoX** Android Jetpack Compose music player, preserving its Material 3 Expressive aesthetic, dynamic album art theming, local audio library management, queue & playback controls, and multi-source synced/word-by-word lyrics engine.

## Features

- **Home, Search & Library Navigation**: Adaptive floating pill bottom bar on mobile (`< 640px`, auto-hiding on scroll) and persistent navigation rail on desktop.
- **Local Audio Importing & IndexedDB Persistence**: Import audio folders (via File System Access API or directory upload), individual files, or drag-and-drop audio tracks (`MP3`, `FLAC`, `M4A`, `WAV`, `OGG`, `OPUS`, `AAC`). Track metadata (`title`, `artist`, `album`, embedded artwork, duration) is parsed client-side with `music-metadata` and stored offline in IndexedDB.
- **Library Organization & Collections**:
  - **Songs** tab with 10 sort modes (`Default`, `Ascending`, `Descending`, `Artist`, `Album`, `Year`, `Date added`, `Date modified`, `Composer`, `Album artist`)
  - **Albums** grid & album detail screens
  - **Artists** directory & artist detail screens
  - **Playlists & Smart Collections**: `Favorites`, `Recently Added`, `Most Played`, and custom user playlists (create, rename, delete, add/remove tracks)
- **Now Playing Experience**:
  - Three player looks: **Default**, **Expressive** (adaptive art gradient + italic *Playfair Display* typography), and **Expressive+** (full-bleed edge artwork over black canvas)
  - Animated canvas **Squiggly Seek Bar**
  - Customizable album art scale, transport button order, alignment, placement, lyrics strip placement, and transparency
  - Queue management (`Up Next`, `Play next`, `Add to queue`), shuffle, repeat (`Off`, `All`, `One`), and speed/pitch controls (`0.50x` – `2.00x`)
- **Multi-Source Lyrics Engine**:
  - Automatic lookup & offline IndexedDB caching across `LRCLIB`, `Lyrics.ovh`, `Lyrist`, `Genius`, and `AZLyrics` via a server-side `/api/lyrics/proxy` endpoint
  - Standard LRC line syncing, Enhanced LRC `<mm:ss.xx>` word-by-word highlighting, click-to-seek lines, manual re-sync pill, custom LRC/plain lyrics pasting, and track tag editing
- **Theming & Backup**:
  - Dark, Light, and System theme modes
  - **Album Art Theme** that dynamically tints the entire app palette from the active song's cover art
  - JSON Settings Backup & Restore

## Development

```bash
npm install
npm run dev
```

Build for production:

```bash
npm run build
npm run lint
```
