# BitFlow — Material 3 Expressive Android Music Player

**BitFlow** (`com.bitflow.music.app`) is a native Android music player built with **Kotlin**, **Jetpack Compose**, **Material 3 Expressive**, and **Media3 ExoPlayer**. It pairs local device audio playback with dynamic album-art theming, nine customizable Now Playing layouts, five Mini Player styles, synced/word-by-word swept lyrics, an embedded `jaudiotagger` audio Tag Editor, a customizable Font Studio, a 12-band equalizer, custom photo backgrounds, and home screen widgets.

[![Telegram](https://img.shields.io/badge/Telegram-%40undyingterminal-26A5E4?logo=telegram&logoColor=white)](https://t.me/undyingterminal)
[![License: GPL v3+](https://img.shields.io/badge/License-GPLv3%2B-blue.svg)](https://www.gnu.org/licenses/gpl-3.0.html)

## Features

### 9 Now Playing Player Looks
Switch anytime from the Now Playing three-dots menu (`Player & Audio`), the swipeable visual **Now Playing Layout Picker** (with live miniature previews), or Settings:
- **Default**: Album-tinted vertical gradient, resizable square artwork, squiggly/wavy seek bar, integrated lyric preview, and speed/pitch controls.
- **Expressive**: Rich album-art palette gradients paired with *Playfair Display* & *Google Sans Rounded* typography.
- **Expressive+**: Full-bleed edge-to-edge album artwork fading into a deep black canvas with a compact 5-button transport row.
- **Card Style**: Modular rounded cards with a Light/Dark theme toggle in the header, `NOW PLAYING` pill, optional album subtitle and audio codec/year/size badge, chunky full-width progress bar card, and a 5-button quick dock with Queue access.
- **Accord**: Miuix-inspired adaptive card layout with sliding expandable Lyrics and Up Next queue tabs.
- **Extera**: 1-to-1 recreation of the **exteraGram** player look featuring CIELAB album cover palette extraction, animated radial rhythm glow & dust particles, morphing compact cover-to-lyrics/queue header, wavy scrub bar with floating time tooltip, expressive squircle transport controls with hold-to-accelerate seek (`3x/6x/12x` & `4x/7x/13x`), and a floating speed/pitch popup (`0.5x – 2x` + **Change Pitch**).
- **Editorial**: Pure-flat two-tone magazine layout inspired by **Koda (Ivor)** featuring dynamic album-art palette extraction (with Accent Mode support), morphing die-cut `MaterialShapes` polygon artwork, italic *Playfair Display* headline, asymmetric bento controls with a `PLAY`/`PAUSE` word pill, wavy-to-flat scrubber with an animated pill thumb, Favorite/Shuffle/Repeat/Lyrics chips, inline synced lyrics, and a matching two-tone Up Next queue.
- **Poster**: Curved bottom rim artwork mask paired with a curved seek arc and tangent-rotated timestamps, inline swept synced lyrics spotlight, vertical right-hand translucent pill rail, footer toggles, and secondary Lyrics/Queue panes.
- **Shift**: Minimal Apple Music-style player with paused artwork shrink (`0.86x` paused / `0.94x` scrubbing), translucent Star & More pills, single-line swept lyric strip, hairline capsule scrubber, oversized transport glyphs, real system volume slider, and a bottom Lyrics/Shuffle/Repeat/Queue dock.

### 5 Mini Player Styles
Switch anytime from **Settings** or **First-Time Setup**:
- **Expressive**: Album-tinted capsule with M3 expressive morphing Play/Pause squircle and floating swipe preview pills.
- **Extera**: Palette-matched compact bar with circular ring progress and horizontal swipe-to-skip gestures.
- **Shift**: `SquirclePillShape` capsule with upward pull-to-expand gesture, sideways skip gesture, and bottom hairline progress bar.
- **shiftXpressive**: Extended Shift-inspired expressive bar with quick Favorite toggle and Up Next Queue sheet access.
- **Koda**: `primaryContainer`-tinted full pill adapted from **Koda (Ivor)** with a travelling wavy accent fill across the bar, continuous spinning and morphing `MaterialShapes` cover artwork ringed by a clockwise shape progress outline, tap-to-play/pause artwork toggle, Play/Pause + Next controls, artist subtitle, and inline queue-peeking swipe carousel.

### Live Edit & Deep Now Playing Customization
Customize every player look independently with live preview (`Apply` / `Cancel` / `Peek` 1:1) and profile copy/reset tools from the **Style** editor in the Now Playing menu or **Settings**:
- **Album Art Size (`55% – 130%`)**: Adjust via slider or **pinch-to-resize** directly on the album artwork.
- **Gestures**: Swipe left/right on album art or the mini-player bar to skip tracks; swipe down on the Now Playing sheet to collapse.
- **Layout & Shape**: Card corner radius (`8dp – 32dp`), art corner radius (`0dp – 48dp`), element spacing (`4dp – 22dp`), title scale (`85% – 125%`), and button scale (`85% – 115%`).
- **Styling & Toggles**: Accent color mode (**Album Art**, **App Theme**, **Ocean Teal**), seek bar style (**Wavy**, **Flat**, **Bold**), backdrop style, play button shape, Card Style full-width progress card toggle, button order/placement/alignment/transparency, lyric preview placement/alignment, album subtitle, track metadata badge, header theme toggle, ambient glow, and bottom dock visibility.

### Embedded Tag Editor & 12-Band Equalizer
- **Audio Tag Editor**: Opened directly from the Now Playing three-dots menu (**Tag Editor**), adapted from **Retro Music Player** and powered by **jaudiotagger**. Edits embedded audio tags and front-cover artwork directly in local audio files (via `TagWriter` / Android MediaStore write requests) and Room cache—covering Title, Artist, Album, Album Artist, Composer, Genre, Year, Track & Disc numbers, Comment, and Embedded Lyrics.
- **12-Band Parametric Equalizer**: Full `32 Hz – 20 kHz` band tuning with built-in presets (`Flat`, `Bass Boost`, `Vocal`, `Acoustic`, `Electronic`, `Rock`, `Classical`, `Late Night`) and preamp gain control.

### Library, Search & Playback
- **Adaptive Navigation**: Morphing floating pill or Shift-style bottom bar (and `NavigationRail` on wide/tablet layouts) across **Home**, **Search**, and **Library** (`Songs`, `Albums`, `Artists`, `Playlists`, `Favorites`).
- **Customizable Home Screen**: Choose between **BitFlow** and **Default** (Retro-inspired) Home styles, customize welcome user name, avatar, banner photo, and reorder/show/hide Home sections.
- **Local Music Sync & Import**: MediaStore indexing, folder exclusion browser, M3U playlist import, smart playlists, and manual file/folder importing (`MP3`, `FLAC`, `M4A`, `WAV`, `OGG`, `OPUS`, `AAC`, etc.) via Android SAF (`DocumentFile`).
- **7 Sort Modes**: `Title`, `Artist`, `Album`, `Year`, `Duration`, `Date added`, and `Date modified`.
- **Queue & Audio Controls**: Background foreground service (`Media3 MediaSessionService`), `Up Next` queue reordering/selection, shuffle, repeat (`Off`, `All`, `One`), shake-to-shuffle, and real-time **Playback Speed (`0.50x – 2.00x`)** & **Pitch (`0.50x – 2.00x`)** controls.
- **Home Screen Widgets**: Album-tinted square, controls bar, and synced lyrics widgets (`EchoXWidgetProvider`, `EchoXControlsWidgetProvider`, `EchoXLyricsWidgetProvider`).

### Multi-Source Synced & Word-by-Word Lyrics
- Automatic fetching and offline Room caching across **Auto**, **LRCLIB**, **NetEase**, **Genius**, **AZLyrics**, **Lyrics.ovh**, and **Lyrist**.
- Supports standard `.lrc` line sync, Enhanced LRC `<mm:ss.xx>` feathered word-by-word swept highlighting, interlude dot pulses, loading shimmer skeleton, tap-to-seek lines, offline romanization toggle, offset calibration, and quick track query/metadata editing from the Lyrics screen.

### Typography, Theming, Custom Backgrounds & Motion
- **Typography & Font Studio**: Choose between **Google Sans Rounded**, **Wide Google Sans Flex Rounded**, **Google Sans Flex**, **Outfit**, **Plus Jakarta Sans**, **Playfair Display**, or import custom `.ttf` / `.otf` fonts via SAF; adjust variable **Flex Width (`wdth`)** & **Roundness** axes; and separately style the **Home Header Font** (brand title, greeting, and welcome banner).
- **Themes**: Light, Dark, and System modes, optional **Material You Dynamic Color**, **Album Art Theme**, and animated GIF artwork/mascot support (`coil-gif`).
- **Custom Photo Background**: Pick a background image with toggles for blur (`4dp – 32dp`), scrim dimness, card opacity, and optional Now Playing application.
- **Expressive Motion & Haptics**: Gentle floating artwork animation, spring intensity presets (**Calm**, **Balanced**, **Extra Bouncy**), system reduced-motion support, and configurable haptic feedback (**Light**, **Medium**, **Strong**).
- **Backup & Restore**: Export and restore preferences via JSON (`SettingsBackupCodec`).

## Tech Stack
- **UI**: Kotlin, Jetpack Compose, Material 3 (`1.5.0-alpha04`), Navigation Compose
- **Audio & Media**: AndroidX Media3 (`ExoPlayer`, `MediaSessionService`), `jaudiotagger` (`2.2.3`)
- **Storage & Networking**: Room + KSP, Jetpack DataStore Preferences, OkHttp, Coil (`coil-compose`, `coil-gif`)
- **Testing**: JUnit 4, Robolectric, Compose UI Test (`ui-test-junit4`)
- **SDK**: `minSdk 24`, `compileSdk 37`, `targetSdk 36`, JDK 21

## Building & Testing

Run local unit and Robolectric UI tests:

```bash
./gradlew :app:testDebugUnitTest
```

Build Debug APK, Release APK, and Release AAB:

```bash
./gradlew :app:assembleDebug :app:assembleRelease :app:bundleRelease
```

## CI / GitHub Actions
The workflow at `.github/workflows/build.yml` runs on every push to `main`/`master`, pull request, version tag (`v*`), and manual dispatch to:
1. Set up JDK 21 and Android SDK with API 37/36 compatibility and symlinking.
2. Restore the signing keystore from `debug.keystore.base64` (falling back to the `DEBUG_KEYSTORE_BASE64` secret or generating a temporary debug keystore for external PRs/forks).
3. Run local unit and Robolectric tests (`./gradlew :app:testDebugUnitTest --no-daemon`).
4. Build Debug APK, Release APK, and Release Bundle (`./gradlew :app:assembleDebug :app:assembleRelease :app:bundleRelease --no-daemon`).
5. Upload the outputs as `BitFlow-debug-apk`, `BitFlow-release-apk`, and `BitFlow-release-bundle` artifacts.
6. Automatically draft and publish a GitHub Release with assets when a release tag is pushed.

## Community
- **Telegram**: [t.me/undyingterminal](https://t.me/undyingterminal) — updates, feedback, and discussion.

## Open Source Attribution & Credits
- **Retro Music Player (`RetroMusicPlayer/RetroMusicPlayer`)** — Licensed under **GNU GPL v3.0**. The Default Home screen layout (`RetroDefaultHomeSection.kt`), including the welcome banner, quick action pills, Suggestions collage, and Recent Albums/Top Artists rows, as well as the embedded audio **Tag Editor** writer engine (`data/tags/TagWriter.kt`, adapted from `activities/tageditor/TagWriter.kt`), are inspired by and adapted idiomatically in Kotlin + Jetpack Compose from Retro Music Player.
- **jaudiotagger (`AdrienPoupa/jaudiotagger`)** — Licensed under **LGPL-2.1**. Audio metadata tag reading and writing engine powering the embedded Tag Editor.
- **exteraGram (`exteraSquad/exteraGram`)** — Copyright © 2022–2026 `@exteraGram`, licensed under **GNU GPL v3 or later**. The **Extera** Now Playing look (`ExteraPlayer.kt`, `ExteraPlayerComponents.kt`, `ExteraMiniPlayer.kt`) is adapted and rewritten idiomatically in Kotlin + Jetpack Compose with attribution from exteraGram's player architecture (`MusicPlayerSheet`, `WavySeekBar`, `PlayerControlsView`, `RhythmBackground`, `LyricsView`, `SpeedPitchMenuItem`, `CoverColorExtractor`).
- **Koda ([`Ivorisnoob/Koda`](https://github.com/Ivorisnoob/Koda)) by Ivor ([`@Ivorisnoob`](https://github.com/Ivorisnoob) · [ivorisnoob.lol](https://ivorisnoob.lol))** — Licensed under **GNU GPL v3.0**. The **Editorial** two-tone magazine Now Playing look (`EditorialPlayer.kt`) and **Koda** mini player style (`KodaMiniPlayer.kt`), including wavy pill fill, spinning morphing polygon artwork, shape progress outline, and swipe carousel, are inspired by and adapted idiomatically in Kotlin + Jetpack Compose from Koda (`com.ivor.ivormusic`).
- **Shift (`isaiahscape/shift`)** — Licensed under **GNU GPL v3.0**. The **Shift** Apple Music-style player (`ShiftApplePlayer.kt`), **Poster** player screen (`PosterPlayer.kt`), **Shift** & **shiftXpressive** mini/navigation bars (`ShiftMiniPlayer.kt`, `ShiftExpressiveBars.kt`), swept word-by-word lyrics (`ShiftLyrics.kt`), and swipeable visual layout picker (`NowPlayingLayoutPicker.kt`) are adapted idiomatically in Kotlin + Jetpack Compose from Shift. Upstream inspirations credited by Shift include **ReChord** (`@dabestakoh`) and **BitChord** (Kushagra Singh & contributors).
- **Mochy Music (`realidkroo/Mochy-Music`)** — Licensed under **GNU GPL v3.0**. The **Poster** skin concept (curved bottom rim artwork mask & curved seek arc with tangent-rotated timestamps) is credited to Mochy Music by `@realidkroo`.
- **Auris (`OreoMuncher45`)** — Lyrics loading shimmer skeleton placeholder concept used while fetching synced lyrics.
- **Miuix (`top.yukonga.miuix`)** — Adaptive card player layout inspiration for the **Accord** Now Playing look (`AccordPlayer.kt`).
- **AndroidX / Jetpack Compose / Material 3 / Media3 / Room / Coil / OkHttp** (Apache-2.0)

## License
BitFlow is licensed under the **GNU General Public License v3.0 or later (GPL-3.0-or-later)** — see the [LICENSE](LICENSE) file for details. Third-party libraries remain licensed under their respective terms (primarily Apache-2.0).

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. It is distributed in the hope that it will be useful, but **without any warranty**.
