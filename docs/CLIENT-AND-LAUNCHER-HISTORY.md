# Client and launcher development history

[Back to changelog](../CHANGELOG.md) · [Gameplay history](GAMEPLAY-HISTORY.md) · [Testing and known issues](TESTING-AND-KNOWN-ISSUES.md)

Reviewed through December 26, 2026. The client fixes and launcher are separate from the server gameplay patch stream. The launcher manages the existing compatible game client and local server; it is not a newly written game rendering engine.

## 1. Client research and comparison

The read-only RT4 audit compared upstream 2009Scape source, the specific archived single-player binary and the installed plugins. It examined startup/configuration, JS5 asset and world-list networking, login/account creation, rendering and frame pacing, display modes, map loading, plugin initialization/callbacks, persisted settings and compatibility. The server remains authoritative for gameplay, skills, economy, bots and quest state.

The audit found older bundled client APIs and plugin versions that differed from upstream. Upstream changes could not simply be applied as a complete JAR replacement. Selected historical issues from the [upstream GitLab tracker](https://gitlab.com/2009scape/rt4-client/-/work_items) included GroundItems crashes, KondoKit tooltip and XP behavior, SmartRoofs, an intermittent world-map crash and HD memory use. GroundItems, KondoKit and SmartRoofs were not bundled in the archived installation. Their reported defects were triaged but not claimed fixed, and tracker access did not establish a complete current issue count.

The development order prioritized local startup and configuration, network stalls, credential/settings safety and plugin faults; then rendering/display, diagnostics and map handling; then real-data integration and graphics QA.

## 2. Client cumulative patches

| Release | Changes |
| --- | --- |
| Stability V1 | Validated configuration and local-only default with explicit remote opt-in; independent asset service port; honored validated FPS settings; nonblocking JS5/world-list greeting reads; plugin fault isolation, lifecycle and atomic settings persistence; monotonic callback timing; fixes to RememberMyLogin, XPDropPlugin, LoginTimer and MiniMenuQOL. |
| Cumulative V2 | Retained V1; added plugin startup safe mode, selective loading and per-hook quarantine, local redacted crash reporting instead of legacy remote telemetry, rolling frame statistics and nanosecond pacing, bounded dimensions/window preferences and DPI checks. Added optional diagnostic overlay, observed XP rate and optional local price-file lookup; guarded world-map rendering and raster restoration. |
| Cumulative V3 | Retained V1/V2; removed hard-coded startup resize override, applied requested JVM scaling before AWT initialization, added useful graphics preflight; fixed combined config and positional argument processing; split explicit game and world-list endpoints and nonblocking login/account creation/auto-selection greetings. Added actual cache map-coverage checks, cached statistics and optional validated server-status reader. Version-pinned cumulative install and rollback support for original, V1 and V2 baselines. |

### Specific defects addressed

- **Configuration and network hangs**: invalid config values could cause bad startup behavior; the client attempted synchronous greeting reads on startup before data arrived. Delayed local socket probes reproduced the wait. Updates validate values, keep legacy defaults where appropriate and separate waiting states without changing packet formats.
- **Plugin reliability**: malformed metadata, stale listeners/callbacks or a failing hook could interfere with other plugins; plugin reload and callback lifecycles were tightened. Failed writes retain the dirty flag and corrupt settings are preserved rather than overwritten. Unknown arbitrary third-party listener code is not fully isolated.
- **Remembered credentials**: the bundled login plugin now remembers a username per configured profile, not the password. Known password-related legacy settings keys are removed on successful settings migration. This does not erase secrets in existing external backups.
- **XP display**: corrected initial zero XP handling, lower/invalid samples, reset of stale animations, combined totals/formatting and time-based drop movement. The client observes actual values rather than inventing server XP.
- **Login timer and contextual menus**: elapsed hours no longer wrap at 24, login/logout resets are consistent, and invalid menu entries or stale NPC references are guarded.
- **Frame pacing/window dimensions**: corrected rolling statistics and sleep calculation, optional unfocused cap, prevented non-positive dimensions, avoided a startup resize overriding preferences, and sampled display scale. Hardware-specific native GPU performance requires real measurements.
- **World map**: software map failures restore render state, with invalid bounds/init guards. HD native errors remain visible rather than hidden.
- **Taverley Dungeon**: an actual cache query showed no matching world-map coverage for the destination while surface locations were covered. The scene-based minimap is separate from world-map data. This is a cache coverage limitation, not proof of a repaired dungeon map. No replacement map asset was generated; V3 includes a read-only coverage query.
- **Bot/market display**: local rendered-player/NPC counts and diagnostics are available; the optional authoritative status/price inputs need compatible server exports. No client guess is presented as a global bot count or real market price.

### Recorded test results

| Release | Named automated checks | Additional validation |
| --- | ---: | --- |
| V1 | 157 | 406 classes passed strict JVM loading; 313 existing non-private ABI members retained; overlay rebuild and real localhost handshake checks. |
| V2 | 207 | 507 existing non-private ABI members retained; exact payload rebuild, cumulative installation and rollback checks. |
| V3 | 253 | 417 classes passed strict JVM loading; 624 existing non-private ABI members retained; exact payload rebuild and 28 actual cache checksum providers initialized. |

These are distinct historical suite totals for each release, not numbers to add together. V3's initial isolated graphics environment lacked native desktop AWT support even after establishing a virtual display. The preflight correctly diagnosed this rather than pretending gameplay ran. A later launcher integration tested the client graphically on a disposable Linux world, and the project owner tested game and fullscreen access on Windows. Neither observation certifies all SD/HD mode, multi-monitor, DPI, hardware OpenGL or dense-world performance combinations.

## 3. Living World launcher

The launcher design uses an original medieval-themed interface, independent local world records, optional private-server profiles, settings and diagnostics. Compatible local game files remain separate from the application. Later launchers include the runtime instead of assuming it is installed.

| Version | Development history |
| --- | --- |
| 0.1 preview | 11 working launcher pages; detect/import and clone a local world, profile settings, independent remote configuration, native managed server start, backup/restore, early signed-update/diagnostic workflow. The project owner successfully cloned a world, launched it, used fullscreen and navigated game and launcher menus. |
| 0.2 branding/lifecycle | Hide/dispose the launcher window after the actual game window opens; supervise the session until client exit; safe native server shutdown/recovery; Living World title and multi-size icon across supported game windows including fullscreen. Prevent competing console readers from consuming the shutdown request. |
| 0.2.1 shutdown hotfix | Correct false error-code-3 shutdown reports caused by the exact benign Java 11 Nashorn notice being treated as a save failure; retain all stderr and reject unknown failures. Owner subsequently confirmed the managed processes closed, the game reopened and inventory/location saved. |
| 0.2.2 embedded Java | Clean Windows machine could not find Java 11 and requested a path. Bundled a private Windows x64 Java 11 runtime, including the required scripting engine; removed routine Java-path prompts/admin installation. Launcher kit still needs compatible game files. |
| 0.2.3 installer builder | Offline full setup and signed GitHub-download setup generation from an authorized compatible game. First-run detection, import or isolated fresh install, safe staging and validation; intentionally exclude accounts, private configuration, saves and existing market progress from a fresh install. |
| 0.2.4 in-game branding | Change targeted local display text to Living World in the world list, related NPC/item/object text and Reward Shop; stop automatic rules scroll and PIN reopening after tutorial or login while retaining optional rules command; preserve tutorial arrival and rewards. Original game JARs/cache unchanged by these runtime overlays. Owner reported that the update worked perfectly. |
| 0.2.5 welcome/reporting/world management | News, Report Bug and GitHub welcome cards; default-browser project link; neutral greeting when last-played date is missing, remove displayed network address; Report Bug in local client; confirmation and recoverable managed-world removal, unlink external worlds, restore/recovery. Stable default for new profiles and public download requests without a token, while signatures and hash checks remain required. |

### Important shutdown and branding lessons

The draft launcher started a second Java process but left its own window open. The fix waits for actual game window readiness rather than merely a successful launch command. It disposes the launcher window, keeps session supervision alive and invokes the native save/shutdown when the client exits. Errors reopen the launcher for recovery. It does not force-kill a server as a substitute for saving.

A second problem was running the native server using Java 21 without its required script engine. The server could bind a port but later fail during save. Managed startup was restricted to validated Java 11. The clean-machine install then exposed the need to include this runtime. The runtime is now bundled in the Windows x64 kit.

The owner saw Living World branding correctly, but logging out to the login screen and choosing Quit initially produced a server exit-code-3 warning. The shutdown hotfix narrowed the warning classifier to the exact known harmless runtime notice; this did not declare arbitrary output safe. Subsequent Windows testing confirmed the expected process exit and persistence of changed inventory and position.

Legacy technical paths, compatibility identifiers, upstream copyright notices and historical repository names are intentionally retained where required. Player-facing branding and local welcome text were the targets. A compatible private server still owns its own rules and behavior.

### Bug reporting as it exists today

The 0.2.5 local welcome screen can open News, Report Bug or the project on GitHub. The in-game Report Abuse action is redirected to the bug-report flow for managed single-player games; remote servers retain their own reporting controls.

Evidence is optional and off by default. A player may preview one cropped game frame and a diagnostic summary containing version information and bounded event counts. Raw log lines, configuration files and saves are not attached. Captures can still contain visible character names or chat; inspect the preview. Cancelling creates no report files. If chosen, the launcher writes the approved evidence locally and opens the public Testing issue form. The user attaches the files and submits the issue on GitHub.

Automatic anonymous submission without GitHub sign-in would require a separate hosted, authenticated/rate-limited relay. That idea is deferred. No token is embedded in the launcher and no report is sent silently.

### Installation, world deletion and updates

- A launcher-only kit contains the app and bundled Java, not the game itself. The installer builder can prepare offline or signed download setup using an authorized, reviewed source.
- World creation/cloning keeps records and progress separately. Confirmation precedes removal. Managed folders are moved into recoverable local trash; external installs are unlinked rather than deleted. Active-session checks and pending-move recovery protect world records. Trashed worlds still occupy disk and backups stay separate.
- Signed manifests constrain channel, version, hashes and eligible files. The update flow stages and verifies before activation; unsafe archives, invalid signatures and protected-save changes are rejected. The 0.2.7 EXE pins the public verification key and the exact tag of the initial download. Self-updating launcher binaries, general server compatibility, live signed public update/rollback and broader settings integration are not certified merely by fixture tests.

## 4. Launcher test evidence and release limits

| Version | Recorded passing checks / evidence |
| --- | --- |
| 0.1 | Menu construction/offscreen rendering; fixture import, clone, configuration, signed update, rollback and backup operations; owner Windows gameplay. |
| 0.2 | 71 prior regression and 29 lifecycle/branding checks, 23 native-adapter subprocess assertions and four agent/icon checks. |
| 0.2.1 | 183 named checks, including exact stderr classification; follow-up owner-confirmed shutdown/save. |
| 0.2.2 | Bundled runtime/install tests and prior regression suites. |
| 0.2.3 | Clean game export/validation, installer generation, first run and recovery regression suites. |
| 0.2.4 | 603 named automated checks, including tutorial and returning accounts. Disposable native test reached Lumbridge without the forced rules/PIN prompt, preserved rewards and re-login/save. |
| 0.2.5 | 786 named automated checks, including 40 world removal/restoration cases and 49 evidence/privacy/link/public-request cases. Separate desktop world checks and graphical disposable V12.8 session exercised welcome/report preview and logout/save. |

## Launcher 0.2.6 and 0.2.7

The Windows EXE installs per user with its own Java 11. A clean installation downloads and verifies the game archive before registering the first world. The local server listens only on the local computer. Existing worlds are preserved.

In 0.2.7 the launcher tracks the confirmed graphics mode separately from the saved window dimensions. A preview does not change the choice until the game accepts it. Fixed and resizable HD are remembered. The normal SD recovery path remains available.

Versions 0.2.4 and 0.2.5 were tested using actual native handlers and controlled fixtures; 0.2.5 also used a Linux desktop game session. The published 0.2.7 EXE passed an anonymous download, clean install, automatic game setup and shortcut relaunch on Windows Server 2025. Desktop GPU checks and live incremental upgrades remain open. The EXE is unsigned. See [testing status](TESTING-AND-KNOWN-ISSUES.md) and [releasing](RELEASING.md).

## Launcher 0.2.8

- Enabled automatic signed updates for the selected managed world on startup and before play. Players can include all managed worlds, check without installing, skip downloads, pause an individual world and review release notes.
- Added verified, independent copies for multi-release upgrades. The launcher checks space, signature, package contents and installed versions before activating a copy. If a required step fails, the original stays active.
- Added rollback with automatic pause. Newer progress stays available in Backups. Testing uses a separate world, and imported folders stay out of unattended updates.
- Added signed Stable launcher updates that take effect on the next desktop shortcut launch. The 0.2.8 installer keeps game V12.8, client V3 and the existing base download.

The installer preserves the previous application. This version adds a separate embedded update verification key and keeps the original first-run package and signature. Compatibility checks protect modified installations, existing worlds and unsupported save formats. The [installation guide](INSTALLATION.md) covers the one-time upgrade, offline play and recovery.

Revision 2 corrects the Windows exit status after moving a temporary shortcut into place. Setup keeps the old launcher folder and reuses the registered worlds.

## Client V4 R3 and Launcher 0.2.9

The [V12.9 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.9-game-12.9) matches the client with its companion server. F6 toggles the money pouch, F7 opens the XP tracker and F8 opens display and interface preferences. The interface changes include skill goals, zoom and camera controls, scrollable menus, bank search and withdrawal history, skill guide navigation, chat wrapping and activity gestures. The Taverley chart is included. Other supported areas may show only locally observed terrain.

The launcher recognizes the new pair by both file hashes. A fresh V12.9 world uses Stable sequence 1. A Testing copy of the same build uses sequence 2. The display adapter supports the V3 and V4 R3 builds. Existing 0.2.8 installations can verify the new launcher with their packaged public key. Reopen the desktop shortcut to use 0.2.9 after installation.

[Installation and recovery](INSTALLATION.md) · [Command reference](COMMANDS.md) · [Test scope](TESTING-AND-KNOWN-ISSUES.md#v129-release-checks)
