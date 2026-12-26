# NewTube 1.17.2 + hardware keyboard shortcuts

A locally built, self-signed NewTube (based on v1.17.2, upstream commit a262b71, plus the
two upstream main commits through b00acbc — no newer upstream release existed at rebase time)
with YouTube-style keyboard shortcuts for a tablet + keyboard. This is the
`mod/keyboard-shortcuts` branch of this fork (the feature commits rebased onto that base,
plus the fork-updater and macOS test-build fixes). Build outputs below are local files, not
committed to this repo.

The mod build keeps the **NewTube** name (no suffix) and has a **purple launcher icon**, so it can be
told apart from the official blue one at a glance and in Android's "Open with" chooser.

## Opening YouTube links

The app registers `youtube.com` / `youtu.be` VIEW intents. **Settings → General → Links → YouTube
links** opens Android's per-app link screen for NewTube, where link handling can be enabled (often
shown as *In the app* / *In your browser*).

**Search bar:** paste or type a `youtube.com` / `youtu.be` URL into the search field. An **Open
YouTube link** row appears above the suggestions; press Enter/Go or tap that row to play the video
here. While the field holds a URL the suggestion fetch is skipped, and after it opens the field is
cleared so Back returns to a clean search screen.

Android cannot auto-verify `youtube.com` for a third-party app, so if Chrome (or another app) is
the current default for web links, tapping a link may still open that app. In that case choose the
**purple NewTube** from the "Open with" chooser, or use the system link screen above ("Add link"
lets you add specific links). Shared links can also be sent to NewTube from the share sheet.

## APK

| File | Use |
| --- | --- |
| `NewTube_1.17.2_arm64-v8a.apk` | Almost every current tablet (recommended) |
| `NewTube_1.17.2_universal.apk` | If unsure of the ABI (bigger) |

Package id: `io.github.aleixrodriala.arc`, version `1.17.2` (code 11727).
Signed with the local key `newtube-mod.jks` (certificate SHA-256
`22:E3:BF:B3:DA:05:39:1C:41:9D:44:B7:61:2B:51:5B:31:9E:29:E9:D9:3B:4E:19:0D:F5:61:F4:FE:1B:1B:BB`). This is **not** the official NewTube signing key, so Android will refuse
to install it over an official NewTube install: uninstall the official app first (that also
deletes its sign-in token; sign in again with a code).

```bash
adb install -r NewTube_1.17.2_arm64-v8a.apk
```

SHA-256: `7eab2bc796d5e01d1939cd45c34cfea68d82a47aa3d4ac7b15eba836be1e1194` (arm64),
`f559d33224dee49f8593f3c88910a02bde51dec949d10fd195e53681454981a6` (universal).
The `.mod` arm64 build is `690d777cc2263e815511b73df8efe3ea5c8cb76b00a0be14d79228ff13082b88`.
These are the code-11727 builds: clean version name `1.17.2`, fork updater, chapter
capsule + update popup (see *In-app updates* below); earlier builds remain on their
GitHub releases.

## Side-by-side testing build

`-PmodSuffix=.mod` builds the same APK as `io.github.aleixrodriala.arc.mod`, which installs next
to the official NewTube without touching its data:

```bash
./gradlew :smarttubetv:assembleStmobileRelease -PmodSuffix=.mod
```

The installed test build on the tablet is this variant. Switch to the plain APK (above) only
after uninstalling the official app.

## Shortcuts

| Keys | Action |
| --- | --- |
| `k` / `Space` | Play / pause |
| `j` / `l` | Back / forward 10 s |
| `←` / `→` | Back / forward 5 s |
| `↑` / `↓` | Volume up / down (same pill as the side swipes) |
| `m` | Mute / unmute |
| `0`–`9` | Jump to 0 %–90 % of the video |
| `f` | Fullscreen |
| `c` | Captions on / off |
| `o` | Stats for nerds |
| `Shift` + `,` / `.` | Slower / faster (one preset step) |
| `Shift` + `n` / `p` | Next / previous video (queue or playlist) |
| `i` | Minimize to mini-player (leaves fullscreen first) |
| `Home` / `End` | Start / end of the video |
| `y` | Copy the link at the current time |
| `Backspace` / `Alt`+`←` | Leave fullscreen / go back |
| `/` | Search (any screen) |
| `?` (`Shift`+`/`) | Shortcut list in the player |
| `Esc` | Leave fullscreen / go back (if the keyboard has one) |

Shortcuts never capture keys while a text field has focus (search box, comments, sign-in code),
so typing is unaffected. Auto-repeat only applies to seek/volume keys. Media keys
(play/pause, next/previous) are left to the app's MediaSession, as before.

### Current chapter line

For videos with more than one chapter, the playing chapter's title sits in a capsule under
the video while the controls are hidden. Inside the capsule's dark track, a light-red gradient
fill (inset, rounded) sweeps left-to-right with the chapter's progress, animating smoothly
between progress ticks and snapping to zero on a chapter change. The white 13 sp text reads:

- **time left in the chapter** (default), e.g. `Working With Strings · 4:12 left`, or
- **% completed of the chapter**, e.g. `Working With Strings · 62%`.

The title comes first; it is ellipsized when long so the value after it stays visible.

Toggle it in the **player's gear menu** (*Show current chapter*, with a *Chapter progress* row
for the two modes) or in **Settings → Playback → Overlays**. It is hidden while the controls
are up (the controls' own chapter row takes over), and in PiP/casting.

### Fragmented bar, PiP audio, Share sheet, Loop

- **Fragmented progress bar:** both the shown seek bar and the hidden-controls line are cut
  into one segment per chapter (4dp gaps, 5dp while dragging — wider than YouTube's 2dp so
  the fragmentation reads at a glance).
- **PiP music button:** in picture-in-picture, the music-note action leaves the picture and
  keeps only the audio (video renderer dropped, playback continues in the notification),
  like YouTube's PiP button. Returning via the notification restores the picture full-screen; reopening the app
from the launcher docks it as the in-app mini-player instead. The gear sheet's
  *Only audio* row does the same thing without leaving the player: video off, only
  audio streams (data saving), restored on toggle-off.
- **Share sheet:** the watch-page **Share** button now offers *Share video* and *Share video
  at current time* (the timestamped row carries the current position, e.g. `1:23`, and is
  omitted for live streams) instead of always sharing the plain link.
- **Loop video:** the gear sheet's *Loop video* row toggles looping this video
  (repeat-one <-> repeat-all); the full Repeat-mode picker remains in Gear → More.
- **Hardware media keys (11729):** Bluetooth keyboard/headset play-pause, play, pause,
  next/previous, stop and 10-second seek keys work in the foreground player. Handled in
  `KeyboardShortcuts` dispatch (consumed there, so the MediaSession never also receives
  them - the old double-toggle trap).
- **Chapter keys (11729):** `Shift+←/→` jump to the previous/next chapter; previous
  restarts the current chapter when more than 3 seconds into it.
- **`r` loop / `d` download keys (11729):** `r` toggles loop for this video (same path
  as the gear row), `d` opens the download options (same path as the download pill).
- **`h` chapter capsule key (11731):** toggles only the quiet capsule under the video
  (`PlayerOverlayPrefs.isChapterLabelOn`, same pref as its gear/Settings rows).
- **Seek-bar chapter line toggle (11731):** the chapter title above the seek bar is
  always on by default and independent of `h`; toggled by a gear-sheet row and a
  Settings → Player row (`isSeekBarChapterOn`), applying immediately.

### Always-on progress line

A 2 dp light-red line (`#FF8A80`) runs along the bottom edge of the video with a barely-there
track. While the controls are hidden it is always visible, in portrait and in fullscreen (flush
to the edge); the normal seek bar replaces it when the controls are up. It is suppressed in
picture-in-picture, while casting, and for live streams.

### Copy link at current time

Three ways, all copying `https://youtu.be/<id>?t=<seconds>` at the position you are watching:

- **Two-finger click** on the trackpad over the video (or a mouse right-click) opens a small menu:
  *Copy link at 1:23*, *Copy link*, *Stats for nerds* — the desktop player's right-click menu.
- **Gear → More → Copy link at current time** (touch-only fallback).
- **`y`** on the keyboard.

While casting, the TV's position is used. Live streams copy without `?t=` (the window moves).

Toggle the player keys in **Settings → Player → Keyboard → Hardware keyboard shortcuts**.

`t` (theater mode) has no phone equivalent and is intentionally a no-op.

## Rebase to 1.17.2 (2026-12-13)

Rebased onto v1.17.2 (`a262b71`, 2026-12-12). Conflicts were confined to the version lines
in `smarttubetv/build.gradle` and two hunks in `MobilePlaybackActivity.java`, where the
upstream chapter-tap guard (#103) and the mod's current-chapter label now coexist.
`MobileSearchActivity` auto-merged: the mod's URL early-return in `submitSearch` runs
before upstream's new `dismissSuggestions()`.

Verified here: `:smarttubetv:assembleStmobileRelease` succeeds (APKs above, code 11714),
901 smarttubetv + 351 common unit tests pass (including upstream's new chapter-tap,
search-focus, session-texture and related-rows tests), and the APK is signed with the
mod key above. **Not yet re-verified on the tablet** — the on-device checklist below was
run against 1.17.1; re-run the keyboard/copy-link/chapter-line checks after installing.

Code 11715 (fork updater, 2026-12-24): `update_urls.xml`, About/source links and
`AppUpdates.getReleasePageUrl` now point at this fork; plain builds follow `newtube.json`,
`.mod` builds `newtube-mod.json`, both attached to the `v1.17.2-keys-11715` release.
`tools/update_manifest.py` reads the shipped versionName/versionCode (no upstream-formula
assert) and takes `--repo`/`--asset-suffix`. Builds ≤11714 still check upstream and need
one USB install of ≥11715; from then on updates arrive in-app. Verified on the tablet
2026-12-24: 11715 installed by USB, then About → Check for updates read the fork manifest
(“up to date”, code 11715).

Code 11716 (clean name): the `-keys` suffix is dropped — versionName is plain `1.17.2`
(the app label stays NewTube; the purple icon distinguishes the mod). The updater compares
versionCode only, so 11715 installs discover 11716 in-app with no USB. Fork release tags
keep the build code (`v1.17.2-11716`) because the fork inherited upstream's `v1.17.2` tag.

Code 11717 (chapter capsule + new base): `ChapterCapsuleView` draws the track/inset gradient
fill behind the label text; `chapterProgressFraction` is unit-tested. Also rebased onto
upstream main `b00acbc` (2026-12-24): its only changes past v1.17.2 are discarding a
preloaded autoplay source whose format answer changed (`SourceStash`, with tests) and a
netbench appbench update — no newer upstream release existed, so the base is v1.17.2 + those
two commits. 11716 installs discover 11717 in-app.

Code 11718 (PiP audio, fragmented bar, share sheet, loop): upstream had no new commits
past `b00acbc` when checked (2026-12-25), so the base is unchanged. PiP gains a music-note
*Only audio* action (drops the video renderer, keeps audio in the background service);
the seek bar gaps widen to 4dp/5dp and the hidden progress line is segmented per chapter;
watch-page Share offers plain vs. at-current-time links; the gear sheet gains a *Loop
video* repeat-one toggle (full Repeat picker still in More).

Code 11719 (update popup): when a check finds an unseen update while Browse is in front,
the existing update sheet opens unprompted — once per version (opening marks it seen).
Cold launches use a 5-minute check fuse so a release published since the last session
pops on that opening; resume checks keep the hour. No popup over the fullscreen player
or the docked mini-player, and none with Notify off.

Code 11720 (PiP audio fix): the PiP music button only closed the window and stopped the
video — its `moveTaskToBack` exit was indistinguishable from a PiP dismissal, so the
mode-changed/onStop pair finished the player. The switch now tags its own exit
(`mPipAudioSwitchPending`, checked first in both callbacks, either order) and lands in
background-audio instead; a genuine ✕/swipe dismiss still closes playback.

Code 11721 (mod version + notes in the updater): manifests now label the newest entry
`1.17.2-<code>` with this mod's own changelog lines (`docs/mod-releases/<code>.md`, via
`--display-version`/`--mod-notes`) instead of upstream's plain-named 1.17.2 notes, and
About/update subtitles show the build code (`1.17.2-11721`). The 11720 release's
manifests were retroactively corrected the same way (`--version-code 11720`).

Code 11722 (dock on reopen): after a PiP-audio switch (or "Only audio" Home), reopening
the app left audio playing invisibly behind Browse. Browse gaining focus now docks the
stopped background-audio player into the mini card (`dockBackgroundAudioToMini`:
session-texture handoff + video track back at card size), so the player is visible
minimized; the Splash launcher path is unchanged (pinned-only expand).

Code 11723 (popup reliability + in-app Only audio): cold launches now always re-check
(launch window 0, once per process) instead of inheriting the last manual check's
throttle, the popup guard accepts a persisted unseen update in IDLE state (the sheet
re-checks on open), and Browse retries the popup when its window gains focus - the
cases where a check answered before Browse registered or focused. Also adds the gear
sheet's *Only audio* toggle: drops the video track in the foreground (texture hidden),
survives resume, disarms auto-PiP while on, hidden while casting.

Code 11724: bump-only verification build for the popup fix (identical code to 11723
apart from versionCode).

Code 11725 (popup root-cause fix): the Application-level launch check never fires on
mobile (`SplashPresenter.checkForUpdates()` has no caller), so cold launches only got
the hourly resume check anchored to the last manual check. Browse's first resume in a
process now runs as the launch check (window 0); later resumes keep the hour.

Code 11726: bump-only verification build for the popup root-cause fix.

Code 11727 (search focus fix): with a hardware keyboard attached, submitting a search
cleared the field's focus to the Back button, so a second search typed on the physical
keyboard went nowhere (Enter even "clicked" Back) - it only worked from a fresh search
screen, which auto-focuses. The field now keeps/regains focus when a real keyboard is
present (detected via non-virtual InputDevices; ADB/virtual keyboards unaffected).

## Verified on the tablet (OnePlus OPD2514, Android 17)

Build 1.17.1-keys (code 11703) verified over adb:

- `Backspace` and `Alt`+`←` leave the player back to Home, and `Backspace` leaves the app at the root.
- While the search box is focused, `Backspace` deletes a character and `Alt`+`←` moves the cursor
  instead of navigating.
- `y` copied `https://youtu.be/HZ3jDpZs2bU?t=492` at 8:12 (50 % of the video), pasted back from the
  clipboard, with the "Link copied at 8:12" snackbar.
- Gear → More shows the "Copy link at current time" row.

The touchpad two-finger click can't be injected with `adb input` (no right-button support), so that
one was left for a manual check; it uses the same action as `y` and the More row.

Esc/back, `/` search (plus typing in the field), play/pause, ±10 s, ±5 s, volume steps, mute,
0–9 jumps, Home/End, speed steps, fullscreen toggle, captions sheet, stats overlay, minimize to
mini-player, `?` sheet, and the Settings toggle (off blocks the keys, on restores them).
Seek targets land on the nearest sync point, as the app's double-tap seek does (±8–11 s for a
10 s step). Shift+N/P was not exercised (no playlist queue loaded).

## Rebuilding

```bash
# from this repo's root
export JAVA_HOME=/usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew :smarttubetv:assembleStmobileRelease
# APKs: smarttubetv/build/outputs/renamed_apks/stmobileRelease/
```

`keystore.properties` (repo root, git-ignored) points at `../newtube-mod.jks`, kept outside
this repo.
The keystore password is in `newtube-mod-keystore.txt` — keep both safe, or future
builds will not be able to update this install.

Build fixes applied on this machine:
- `sabr-media3/build.gradle` and the SABR-proof dependency in `smarttubetv/build.gradle` now
  select the host `protoc` binary (upstream pins the Linux one, which cannot run on macOS;
  this broke unit-test compilation with exit 126).

## In-app updates (fork releases)

The mod's updater checks **this fork's** releases, not upstream's: the plain build reads
`releases/latest/download/newtube.json`, the `-PmodSuffix=.mod` side-by-side build reads
`newtube-mod.json` from the same latest release (`AppUpdates.manifestUrls`, selected by
package id — the checker rejects APKs whose package differs from the installed one, so the
two variants need separate manifests). About/release links also point at this fork.
When a check finds a version the user hasn't been shown yet, the update sheet opens on
its own once — on the next opening (cold launches check on a 5-minute fuse; resumes keep
the hour) while Browse is in front and no mini-player is up. Opening it marks the version
seen, so *Later* never re-pops for that version; the You-tab badge/row remain the quiet
fallback, and the master *Notify about updates* toggle gates the popup too.

Publishing a build that installed copies will find:

1. Bump `versionCode` above the last published one (11717 for the chapter-capsule build; the
   code must stay above upstream's formula — 11702 for 1.17.2 — and monotonic per variant).
2. Build plain and `.mod` (`./gradlew :smarttubetv:assembleStmobileRelease [-PmodSuffix=.mod]`),
   stage `arm64-v8a` + `universal` from each (`.mod` files renamed `…-mod_<abi>.apk`).
3. Generate both manifests and attach them to the GitHub release **in the same publish**:

   ```bash
   python3 tools/update_manifest.py --tag v1.17.2-<code> --display-version 1.17.2-<code> --mod-notes docs/mod-releases/<code>.md --mod-notes-es docs/mod-releases/<code>-es.md --dist dist --out dist/newtube.json
   python3 tools/update_manifest.py --tag v1.17.2-<code> --display-version 1.17.2-<code> --mod-notes docs/mod-releases/<code>.md --mod-notes-es docs/mod-releases/<code>-es.md --asset-suffix=-mod --dist dist-mod --out dist-mod/newtube-mod.json
   gh release create v1.17.2-<code> --target mod/keyboard-shortcuts dist/*.apk dist-mod/*.apk dist/newtube.json dist-mod/newtube-mod.json
   ```

   `releases/latest/download/…` resolves to the newest published (non-prerelease) release,
   so manifests must ride on that release — a release without them makes checks fail.
4. Verify: `curl …/releases/latest/download/newtube.json` shows the new code/URLs.

Transition note: builds before the fork-updater change (≤11714) still check upstream and
will not discover fork releases — those need one last USB/`adb install -r` of a ≥11715
build with the same signing key. From then on, updates install from within the app
(You tab / Settings → About → Check for updates), no USB or PC needed. The F-Droid
(`-Pfdroid`) build has no updater, as before.

## Code layout

- `ui/common/KeyboardShortcuts.java` — key table, dispatch, text-field guard, on/off pref.
- `ui/common/MobileActivity.java` — `dispatchKeyEvent` hook for every screen (`Esc`, `/`).
- `ui/playback/MobilePlaybackActivity.java` — player actions + the `?` sheet.
- `ui/settings/PlayerPages.java` — the Settings toggle.
- `res/layout/sheet_mobile_shortcuts.xml`, `item_mobile_shortcut.xml` — the `?` sheet.

## Android TV flavor (sttv — Option A, 2026-12-25)

- Package `io.github.aleixrodriala.arc.tv`, label NewTube, purple icon and new mod
  banner/logo artwork (`src/sttv/res/mipmap-nodpi/app_banner.png`/`app_logo.png`,
  composited from the mod icon). versionName `1.17.2`; versionCode shares the mobile
  lineage (Option B first build 11728, Option A 11730). Build:
  `./gradlew --no-daemon :smarttubetv:assembleSttvRelease -PmodSuffix=`. Tests:
  `:smarttubetv:testSttvDebugUnitTest`.
- **Option B** (mobile UI in a TV shell, prerelease `v1.17.2-11728-tv1`) was superseded
  the same day by **Option A**: the native Leanback TV UI.
- **Option A**: TV activities/fragments/layouts restored from upstream SmartTube
  (yuliskov master — local remote `smarttube`) into `src/sttv` (185 java files +
  missing res; missing values extracted to `styles_tv.xml`/`attrs_tv.xml`).
  `TvMainApplication` registers the TV view mappings; the manifest declares the TV
  activities + quick-action launchers. Playback is **ported ExoPlayer2 → media3**:
  `PlaybackFragment` drives `Media3PlayerController` (same public surface; SABR
  refresh is a no-op, protocol derived from the media item mime type),
  `Media3LeanbackPlayerAdapter` implements stock leanback 1.0.0's
  `androidx.leanback.media.PlayerAdapter`, and the surface fragment uses media3-ui
  views. Deps added for sttv: `androidx.leanback:leanback(-preference):1.0.0`,
  `net.gotev:speech:1.6.2` (voice search), and the vendored `:chatkit` module
  restored (build DSL modernized). Deleted-in-fork pieces restored:
  `LiveStateProvider` (common), `PlayerView` (sttv), MotherActivity back-state,
  PlayerEngine defaults (`refreshSabr`, `getProtocol`, `getBufferedPositionMs`,
  `getUnthrownError`, `isEmbedMuted`), `PlayerConstants.PROTOCOL_*`. The header
  adapter's notify offset goes through template methods (stock ObjectAdapter
  notifies are final; upstream's fork made them overridable).
- **Dropped in the port (follow-ups)**: hover preview player (`EmbedPlayerView`
  deleted; preview images still work), double-tap overlay (dtpv is ExoPlayer2-bound),
  the ExoPlayer2 media session (presenter/Lounge control unaffected), zoom (media3
  `AspectRatioFrameLayout` has no `setZoom`), debug-info/subtitle-manager toggles
  (stubbed), and the TV quality label (`PlayerView.setQualityInfo` not wired yet).
- **Cast receiver**: as in Option B — the receiver-roles-off migration is skipped for
  `sttv` and the Remote control row shows for `.tv` packages; Settings → Remote
  control → device link + `AddDeviceActivity` pairing code. The mobile sources are
  still compiled into the TV APK (the media3 controller lives there) — a future
  cleanup could move it to common.
- **Updater**: still disabled for `.tv` (no TV manifests yet); About shows
  `1.17.2-11730`. Prereleases: `v1.17.2-11728-tv1` (Option B), `v1.17.2-11730-tv1`
  (Option A) — prereleases never become `latest`, so phone updates are unaffected.
