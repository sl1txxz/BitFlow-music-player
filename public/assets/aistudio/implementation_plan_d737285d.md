# Retro Music Credit & EchoX Personalization Expansion (Pack 2)

This plan covers adding proper open-source attribution for Retro Music Player and delivering the Pack 2 personalization upgrades: per-song custom photo and animated GIF album covers, expanded track metadata editing (`Album Artist` and `Genre`), a reorderable and toggleable Home layout accessible from both Home and Settings, and a foreground Shake-to-Shuffle gesture with adjustable sensitivity.

## User Review & Critical Decisions

> [!IMPORTANT]
> All choices below reflect your Phase 1 answers and are ready for implementation upon approval.

- **Retro Music Credit**: Added as a dedicated card inside **Open Source Credits** with its GPL-3.0 badge, description of adapted Default Home UI elements, and clickable GitHub repository link.
- **Custom Photo & Animated GIF Covers**: Saved **per song** via the Android Photo Picker (`PickVisualMedia`, supporting static images and GIFs), stored safely in app-private storage so permissions never expire, with one-tap reset back to original artwork.
- **Animated GIF Playback Scope**: Animated GIF covers play motion in **Now Playing screens, Mini Players, and Home cards**, while staying crisp and static in scrollable song, album, artist, queue, and search lists.
- **Track Info Editor Fields**: Expanded to include **Album Artist** and **Genre** alongside Title, Artist, Album, custom cover picker/reset, and lyrics re-fetch toggle.
- **Customizable Home Layout**: Full **reorder and show/hide** support for **Banner, Action Bar & Search, Quick Pills, Suggestions, Recently Played, Top Albums, Top Artists, and All Songs**, reachable from both a **Home top-bar Customize button** and the **Settings sheet**.
- **Shake to Shuffle**: Foreground accelerometer listener that shuffles and starts playback with haptic + snackbar confirmation, controlled by an enable toggle and an adjustable **sensitivity slider** in Settings.

---

## 1. Overview & Core Concept

- **What It Does**:
  1. Credits Retro Music Player cleanly alongside EchoX's other upstream inspirations.
  2. Lets you customize any song's artwork with a photo or animated GIF and edit its full metadata (`Title`, `Artist`, `Album`, `Album Artist`, `Genre`) while keeping custom edits intact across library rescans.
  3. Turns both the Default and EchoX Home screens into modular, user-ordered layouts where every major section can be shown, hidden, or moved up and down.
  4. Adds a responsive, battery-safe **Shake to Shuffle** motion shortcut tuned with a sensitivity slider.
- **Target Experience**: Designed for private, power-user personalization without sacrificing scrolling smoothness, Material 3 ergonomics, or library sync durability.

---

## 2. User Experience & Visual Design

### Key User Flows
1. **Retro Music Attribution**:
   - Open **Settings → Open Source Credits** to find the **Retro Music Player** card (`GPL-3.0`) crediting the Default Home screen layout and linking directly to the GitHub repository.
2. **Per-Song Custom Cover / GIF & Track Metadata Editing**:
   - Open **Edit Track Info** from any song menu, album detail, or Now Playing options.
   - At the top of the dialog, preview the current artwork with **Choose Photo / GIF** (launches the system Photo Picker) and **Reset Cover** controls, plus an **Animated GIF** indicator badge when active.
   - Edit **Title**, **Artist**, **Album**, **Album Artist**, and **Genre**, toggle lyrics re-fetch if desired, and tap **Save**.
   - Animated GIF covers immediately animate across Now Playing players, Mini Players, and Home cards (Banner/Suggestions/Recent/Albums), while song and album rows display frame 0 cleanly for fluid 60–120fps scrolling.
3. **Customizable Home Layout**:
   - Tap the **Customize Layout** button on the Home header (beside Settings) or open **Home Layout & Sections** inside **Settings**.
   - Each Home section appears as a tactile Material 3 card with up/down reorder controls, a visibility switch, and a **Reset Layout** button.
   - Changes update the live Home feed immediately and persist across restarts and settings backups.
4. **Shake to Shuffle**:
   - Enable **Shake to Shuffle** in Settings and tune the **Sensitivity** slider (*Gentle* to *Firm*).
   - While using the app, a deliberate shake triggers haptic feedback, shuffles playback, and posts a brief confirmation banner.

### Visual Identity & Interaction Rules
- Follows **Material Design 3** surface containers, `48.dp` minimum touch targets on every reorder arrow, toggle, and chip, and **Google Sans Flex / Rounded** typography on Home controls.
- Reordering and visibility transitions animate smoothly using EchoX's spring and snappy tween motion presets (respecting Reduced Motion).

---

## 3. Key Product Decisions & Trade-Offs

- **App-Private Copy for Custom Song Covers**:
  - *Chosen Approach*: When picking a photo or GIF for a song, copy the picked stream into app-private cover storage and store that local URI in Room's `customArtUri` column, preserving it across device library rescans.
  - *Why*: Photo Picker content URIs can lose read grants across restarts or reinstalls; internal copies guarantee animated GIFs and custom photos load reliably forever without extra storage permissions.
- **Scoped GIF Animation in `AlbumArtwork`**:
  - *Chosen Approach*: Add an explicit `allowAnimation` flag on shared artwork rendering—enabled for Now Playing, Mini Players, and Home showcase cards, and forced to a single-frame bitmap decoder on dense scrolling lists.
  - *Why*: Running multiple hardware/software GIF decoders inside long `LazyColumn` track lists degrades frame pacing and battery life; scoping animation to hero surfaces keeps scrolling effortless.
- **Unified Section Ordering Model Across Home Styles**:
  - *Chosen Approach*: Model all 8 Home blocks via a typed section ID list (`homeSectionOrder`) and hidden set (`hiddenHomeSections`) in DataStore, adapting gracefully when a section has no data (e.g., empty library) or while actively searching.
  - *Why*: Clean, predictable persistence that works identically for both Default and EchoX Home styles and integrates cleanly with settings JSON export/import.
- **Lifecycle-Bound Foreground Accelerometer for Shake to Shuffle**:
  - *Chosen Approach*: Register the accelerometer listener only while the activity is resumed (`ON_RESUME` to `ON_PAUSE`), using gravity-removed linear magnitude peak detection plus a 1.5-second cooldown.
  - *Why*: Zero background battery drain, zero extra dangerous permissions, and prevents accidental double-shuffles from a single shake.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

```
┌─────────────────────────────────────────────────────────────────────────┐
│                             Presentation UI                             │
│                                                                         │
│  ┌─────────────────────┐  ┌──────────────────────┐  ┌────────────────┐  │
│  │ Home Feeds (Default │  │ Home Layout Sheet    │  │ Track Info     │  │
│  │ & EchoX) + Settings │  │ (Reorder & Toggle)   │  │ Dialog (+ GIF  │  │
│  │ (+ Retro Credit &   │  │                      │  │ Cover Picker & │  │
│  │ Shake Sensitivity)  │  │                      │  │ Genre/Alb.Art) │  │
│  └──────────┬──────────┘  └──────────┬───────────┘  └───────┬────────┘  │
└─────────────┼────────────────────────┼──────────────────────┼───────────┘
              │                        │                      │
              ▼                        ▼                      ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                       MusicViewModel & Shake Monitor                    │
│  - Home section order / visibility & Shake-to-Shuffle actions           │
│  - Copies picked photo/GIF stream into internal cover cache             │
│  - Updates metadata + customArtUri & preserves edits across rescans     │
└───────────────────┬─────────────────────────────┬───────────────────────┘
                    │                             │
                    ▼                             ▼
┌───────────────────────────────────┐   ┌─────────────────────────────────┐
│     UserPreferencesRepository     │   │    MusicRepository + Room v7    │
│           (DataStore)             │   │                                 │
│  - homeSectionOrder               │   │  - SongEntity (+ customArtUri,  │
│  - hiddenHomeSections             │   │    genre, metadataEdited)       │
│  - shakeToShuffleEnabled          │   │  - effectiveArtUri resolution   │
│  - shakeToShuffleSensitivity      │   │  - In-place migration 1..6 -> 7 │
│  - JSON backup/restore codec      │   │  - Scanner extracts Genre tag   │
└───────────────────────────────────┘   └─────────────────────────────────┘
```

### Data Model & Interactive State Mapping
- **Database Migration (`v6 -> v7`)**: Adds `genre`, `customArtUri`, and `metadataEdited` columns to `songs` in place across all prior versions without losing user data, playlists, or lyrics.
- **Effective Artwork Resolution**: Every UI surface reads `customArtUri ?: artUri` so per-song custom photos/GIFs override embedded/MediaStore covers automatically everywhere, while resetting simply clears `customArtUri` and removes the internal copy.
- **Sync Protection**: Library rescans check `metadataEdited` and `customArtUri` before merging MediaStore rows so user-edited titles, artists, albums, album artists, genres, and custom covers are never overwritten.
- **Home Section Rendering**: Both Home feeds map `homeSectionOrder.filterNot { it in hiddenHomeSections }` directly into `LazyColumn` items with stable keys; active search queries temporarily prioritize the search bar and live results without mutating saved section preferences.
- **Shake Handler**: Maps `shakeToShuffleSensitivity` (`0f..1f`) smoothly to an acceleration delta threshold (`18.0 m/s²` down to `11.5 m/s²`), checks `playbackState` / library non-emptiness, triggers `shuffleAll()`, haptic feedback, and a snackbar confirmation.
