# EchoX — Material 3 Expressive Android Music Player

**EchoX** (`com.echoexpressive.music.app`) is a native Android music player built with **Kotlin**, **Jetpack Compose**, **Material 3 Expressive**, and **Media3 ExoPlayer**. It pairs local device audio playback with dynamic album art theming, four customizable Now Playing layouts, synced/word-by-word lyrics, custom photo backgrounds, and a home screen widget.

## Features

### 4 Now Playing Player Looks
Switch anytime from the 2×2 look selector grid in the player menu or Settings:
- **Default**: Album-tinted vertical gradient, resizable square artwork, squiggly/wavy seek bar, integrated lyric preview, and speed/pitch controls.
- **Expressive**: Rich album-art palette gradients paired with *Playfair Display* & *Google Sans Rounded* typography.
- **Expressive+**: Full-bleed edge-to-edge album artwork fading into a deep black canvas with a compact 5-button transport row.
- **Card Style**: Modular rounded cards with a Light/Dark theme toggle in the header, `NOW PLAYING` pill, optional album subtitle and audio codec/year/size badge, chunky full-width progress bar card, and a 5-button quick dock with Queue access.

### Deep Now Playing Customization
Customize every player look from **Customize Art & Buttons** or **Settings**:
- **Album Art Size (`55% – 130%`)**: Adjust via slider or **pinch-to-resize** directly on the album artwork.
- **Gestures**: Swipe left/right on album art or the mini-player bar to skip tracks; swipe down on the Now Playing sheet to collapse.
- **Layout & Shape**: Card corner radius (`8dp – 32dp`), art corner radius (`0dp – 48dp`), element spacing (`4dp – 22dp`), title scale (`85% – 125%`), and button scale (`85% – 115%`).
- **Styling & Toggles**: Accent color mode (**Album Art**, **App Theme**, **Ocean Teal**), seek bar style (**Wavy**, **Flat**, **Bold**), Card Style full-width progress card toggle, button order/placement/alignment/transparency, lyric preview placement/alignment, album subtitle, track metadata badge, header theme toggle, ambient glow, and bottom dock visibility.

### Library, Search & Playback
- **Adaptive Navigation**: Morphing floating pill bottom bar across **Home**, **Search**, and **Library** (`Songs`, `Albums`, `Artists`, `Playlists`, `Favorites`).
- **Local Music Sync & Import**: MediaStore indexing plus manual file/folder importing (`MP3`, `FLAC`, `M4A`, `WAV`, `OGG`, `OPUS`, `AAC`, etc.) via Android SAF (`DocumentFile`).
- **7 Sort Modes**: `Title`, `Artist`, `Album`, `Year`, `Duration`, `Date added`, and `Date modified`.
- **Queue & Audio Controls**: Background foreground service (`Media3 MediaSessionService`), `Up Next` queue reordering/selection, shuffle, repeat (`Off`, `All`, `One`), and real-time **Playback Speed (`0.50x – 2.00x`)** & **Pitch (`0.50x – 2.00x`)** controls.
- **Home Screen Widget**: `EchoXWidgetProvider` album-tinted player widget with play/pause and skip-next actions.

### Multi-Source Synced & Word-by-Word Lyrics
- Automatic fetching and offline Room caching across **Auto**, **LRCLIB**, **NetEase**, **Genius**, **AZLyrics**, **Lyrics.ovh**, and **Lyrist**.
- Supports standard `.lrc` line sync, Enhanced LRC `<mm:ss.xx>` word-by-word highlighting, tap-to-seek lines, animated lyrics transitions, manual LRC/plain lyrics editing, and track metadata editing.

### Theming, Custom Backgrounds, Motion & Haptics
- **Themes**: Light, Dark, and System modes, optional **Material You Dynamic Color**, **Album Art Theme**, and animated GIF artwork/mascot support (`coil-gif`).
- **Custom Photo Background**: Pick a background image with toggles for blur (`4dp – 32dp`), scrim dimness, card translucency, and optional Now Playing application.
- **Expressive Motion & Haptics**: Gentle floating artwork animation, spring intensity presets (**Calm**, **Balanced**, **Extra Bouncy**), system reduced-motion support, and configurable haptic feedback (**Light**, **Medium**, **Strong**).
- **Backup & Restore**: Export and restore preferences via JSON (`SettingsBackupCodec`).

## Tech Stack
- **UI**: Kotlin, Jetpack Compose, Material 3 (`1.5.0-alpha04`), Navigation Compose
- **Audio & Media**: AndroidX Media3 (`ExoPlayer`, `MediaSessionService`)
- **Storage & Networking**: Room + KSP, Jetpack DataStore Preferences, OkHttp, Coil (`coil-compose`, `coil-gif`)
- **Testing**: JUnit 4, Robolectric, Compose UI Test (`ui-test-junit4`)
- **SDK**: `minSdk 24`, `compileSdk 36`, `targetSdk 36`, JDK 21

## Building & Testing

Run local unit and Robolectric UI tests:

```bash
./gradlew :app:testDebugUnitTest
```

Build Debug and Release APKs:

```bash
./gradlew :app:assembleDebug :app:assembleRelease
```

## CI / GitHub Actions
The workflow at `.github/workflows/build.yml` automatically runs on pushes, pull requests (`main` / `master`), and manual dispatch to:
1. Restore/generate the debug keystore.
2. Execute `./gradlew :app:testDebugUnitTest` and upload test reports.
3. Build Debug and Release APKs and upload both APK artifacts.
