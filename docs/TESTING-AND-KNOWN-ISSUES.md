# Bug fixes, validation and outstanding issues

[Back to changelog](../CHANGELOG.md) · [Gameplay history](GAMEPLAY-HISTORY.md) · [Client and launcher history](CLIENT-AND-LAUNCHER-HISTORY.md)

Snapshot reviewed December 28, 2026. The [live Testing repository issue tracker](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues?q=is%3Aissue) is the source of current issue status. This is a public summary of historical QA, not an assertion that every issue is fixed or a new test run.

## V12.9 release checks

- Launcher 0.2.9 passed 47 signed first-run and registration checks, 45 world update and recovery checks, 26 automatic game update checks and 42 launcher update checks. A separate upgrade exercise used the shipping 0.2.8 revision 2 updater with the final signed launcher, a simulated release feed and a substitute shortcut. It retained the previous application, save, registry and HD choice.
- [The release build](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/52147711163) checked all 344 installer files, both decompression paths and ten simulated setup scenarios. The Windows setup backend installed and reinstalled the staged files with a private profile. A hidden SD startup reached the local server, loaded all six plugins and shut down cleanly. This did not exercise a full interactive installer on another PC, audio, player login or HD rendering. Some Windows link tests could not run.
- The [public Stable download and upgrade](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/52148473946) passed on Windows. The check downloaded the published EXE, verified all 344 entries and used its bundled Java 11 runtime to install a new world from the public release. The launcher recognized Stable sequence 1, found no pre-existing players and preserved a synthetic save on relaunch. The shipping 0.2.8 updater installed the game update and preserved all 86 protected files in the test world. A repeat check found no pending update. Rollback and separate recovery of newer progress both passed.
- The [public Testing upgrade](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/actions/runs/52147135151) passed on Windows using the original 0.2.8 updater. The checks cover automatic discovery, the V12.8 path through Testing 1, file preservation, repeat checks, rollback and restoration of newer progress.
- In the paired client and server evaluation, 63 of 67 cases passed and four were partial. Windows 125% scaling was exercised. The 100% and 150% checks, physical 720p exclusive fullscreen, broader dungeon access checks and full sign-off remain open.
- A two-hour monitored run with 500 residents and two clients completed. Two checks needed intervention. The 95th-percentile server tick interval increased from 640 ms in the quieter run to 1,127 ms with 500 residents. Start small and monitor response time.
- The Taverley entrance worked for the player. Long-distance bot travel remains unreliable. Only five arrivals were recorded across 101 observed Taverley-bound starts, with 85 death interruptions. Local maps can be incomplete.

[Installation](INSTALLATION.md) · [Commands](COMMANDS.md) · [Report a problem](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new/choose)

## 1. GitHub issue inventory

At review, the Testing repository contained **21 issues: 1 closed, 20 open**. The V10.10 maintenance patch addressed many of the original tester reports, but it was not carried into the public V12.8 or V12.9 builds. Ten closed reports were reopened for that reason. Resolved reports sometimes have remaining validation outside the reported symptom. Partial fixes intentionally remain open.

The following table summarizes the issue and recorded disposition in the tracker. It does not change the issue status.

| Issue | Report or request | Recorded status and outcome |
| --- | --- | --- |
| [#1](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/1) | Port Sarim jail guard missing dialogue | Reopened, V10.10 patch only — native dialogue first, location-specific fallback if missing; isolated handler check passed. |
| [#2](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/2) | Dungeon mapping | Closed in tracker; no confirming fix comment. Do not interpret closure as full dungeon map coverage (see Taverley limitation). |
| [#3](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/3) | Expand Jatix's Herblore shop | Open, partial — 40 shop lines and purchase checks; three nontradeable/special ingredients excluded. Broader potion coverage remains. |
| [#4](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/4) | Champions' Guild challenge hall | Reopened, V10.10 patch only — selected scroll authorization and single-scroll consumption, repeat/unauthorized entry denied. Every champion fight/reward not exercised. |
| [#5](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/5) | Clay rock Prospect | Reopened, V10.10 patch only — depleted clay prospect cases corrected; 26 unique IDs checked. |
| [#6](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/6) | Item despawn time | Open — no recorded resolution. |
| [#7](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/7) | Stairs cannot be climbed with door open | Open — no recorded resolution. |
| [#8](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/8) | Zamorak mage missing from Varrock altar room | Open — no recorded resolution. |
| [#9](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/9) | Expand Aubury's rune shop | Reopened, V10.10 patch only — 20 standard rune types including six combination runes, limited stock, all purchase cases passed. |
| [#10](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/10) | Varrock gate guard behavior | Open — no recorded resolution. |
| [#11](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/11) | Exam Centre lost trowel | Reopened, V10.10 patch only — fixed repeat inventory grants across five Examiner callbacks; bank/ground possession not checked. |
| [#12](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/12) | Exam Centre rock pick cupboard | Reopened, V10.10 patch only — repeated search no longer grants another rock pick when already held; native inventory handling retained. |
| [#13](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/13) | Dig Site gnome glider NPC dialogue | Reopened, V10.10 patch only — native route/dialogue registered; prerequisite checks, menu and native flight tested. |
| [#14](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/14) | Launa missing dialogue | Open, partial — location-specific original fallback added; quest progression not implemented. |
| [#15](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/15) | Expand Lumber Yard inventory | Reopened, V10.10 patch only — 18 additional entries (23 total), all purchase cases passed. |
| [#16](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/16) | Construction guide | Reopened, V10.10 patch only — replaced developer-test message with practical text in native book interface; visual pagination needs graphical check. |
| [#17](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/17) | Grimesquit and Phingspet missing dialogue | Open, partial — both location-specific original fallbacks; missing Ratcatchers progression not implemented. |
| [#18](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/18) | Food healing values in Examine | Open, partial — actual fixed native healing amount per serving; variable/special effects described rather than guessed numbers. |
| [#19](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/19) | GE price in Examine | Reopened, V10.10 patch only — guide price per unit for tradeable items, noted items mapped, repeated examine does not duplicate suffix; prices are not guaranteed execution prices. |
| [#20](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/20) | Quest items on GE for problem quests | Open — feature request, no recorded resolution. |
| [#21](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/21) | Few items traded after fast-forward | Open — after a one-year fast-forward, only 14 items were being bought or sold on the Grand Exchange. |

The V10.10 maintenance fixes were not carried into V12.8 or V12.9. The outcomes above describe the V10.10 patch, not the current download. Most issue-specific checks ran in isolation on the server. Follow the [installation guide](INSTALLATION.md) and record the game version you actually tested.

## 2. Significant reports outside the tracker

| Reported symptom / concern | Development response and status |
| --- | --- |
| Castle Wars wrong spawn/route, pass barrier, flag capture, catapult, leave portal | Castle Wars V3–V7 reworked team and objective interaction; owner confirmed selected behavior improved; not all combinations end-to-end. |
| Castle Wars inventory leakage, rope/wall change, barricades, missing score/timer, finite ammunition | V5 follow-up; V6+ match state, supply, object interaction and scoreboard changes. Continued regression worthwhile. |
| Deep Wilderness attacks do not occur; high Bounty Hunter crater | Wild Frontier native combat investigation and later independent high-crater QA. Check native eligibility/zone and Mage Arena spell rules; high-crater isolated targeting/damage/return checks passed, not all live contexts. |
| Red skull in deep Wilderness | Traced to the existing enhanced Wilderness rules; not an arbitrary visual replacement. |
| Bot right-click challenge and Clan Wars portal entry/multi-combat | Wild Frontier V4–V7 local player interaction and entry work; recheck actual safe/dangerous death, reward and return handling. |
| Bot walkability, shopkeepers outside stores, smithing outside workshop | V10.2–V10.3 station/perimeter, clipping-aware movement and shopkeeper corrections. Dynamic doors, quest-state and instanced traversal remain boundaries. |
| Poultry keeper repeats bone-burying gesture outside Lumbridge pen | V10.4 changed the economy worker route/animation and checks near live chickens. Feather production remains simulated in this legacy worker. |
| Home tablets, House Options and recovery unexpectedly send player to Clan Wars | V10.5–V10.6 fixed stale activity recovery/travel handling and house arrival/leave routing. |
| POH dungeon, furniture, servants and stair/trapdoor behaviors | Wild Frontier V8 and V10.6 expanded repairs and tests; unsupported Dungeon Pit cache room is refused without fee, not invented. Existing layouts and broader servant/dungeon sequences need regression. |
| Bot sales pitches outside banks/GE | V10.6 restricted advertising to designated customer areas while retaining normal chat/trade. |
| Direct trading without commands; stale purchase or rounding | V10/V10.1 native listener and confirmation/settlement corrections; experimental V13–V18 extend actual inventory/coin handoffs but have open persistence gates. |
| Duplicate bot names / inconsistent active counts | V12 detection and V12.1 identity/profile guard fix; later isolated tests check names and IDs separately from observations. |
| Taverley Dungeon minimap changes but world map does not | Client V3 actual cache diagnosis; underground coverage absent at tested target. Guarded map initialization and coverage query, no asset repair. |
| Client stalls, plugin problems, XP/timer display, hard-coded resize | Client cumulative V1–V3 changes; see [client history](CLIENT-AND-LAUNCHER-HISTORY.md). |
| Launcher remains open beside game; old title/icon | 0.2 game-window handoff and runtime branding; title/icon confirmed by owner. |
| Exit after logout reports server error 3 | 0.2.1 exact benign stderr classifier repair; owner confirmed clean termination, restart, inventory and location persistence. |
| Clean machine asks for Java 11 path | 0.2.2 embedded x64 runtime; 0.2.3 onward separates bare launcher from generated full/download installer. |
| Forced rules/PIN after tutorial and old local branding | 0.2.4 runtime branding and tutorial rule prompt removal, selected real-handler and owner checks. |
| Welcome cards point to old services; absurd last-login date | 0.2.5 News/Report Bug/GitHub, neutral greeting and no local network-address display. |
| No world deletion option | 0.2.5 confirmation, recoverable managed trash, external unlink and restore; Linux desktop and automated checks, latest Windows retest pending. |

## 3. Map and native Bounty Hunter findings

The independent V10.10 map-loading investigation rechecked 71 flagged regions. Correctly identified readable scenery or matching verified region keys were confirmed for 53 in a second native runtime. Of the remaining 18, 17 had unreadable scenery with no matching verified key in the checked material, and one also had malformed terrain. No unverified replacement geometry was substituted. Empty static regions and ordinary spawns alone cannot establish coverage of dynamic quest or minigame maps.

The separate high Bounty Hunter review compared 36,465 native placements across nine regions and exercised 72 within-region and 24 inter-region traversal cases, plus target, damage and exit checks. The dynamic region review found seven clipping/sample problem regions. The review did not repair those dynamic regions. Map-loader, dynamic clipping and Taverley client-world-map coverage are related areas of investigation but are distinct defects. A full graphical walk-through was not completed by those server checks.

## 4. Prior test coverage

| Type | What earlier testing established |
| --- | --- |
| Compatibility and installer | Recognized build/hash checks, archive validation, refusal of unexpected versions, exact previous-code rollback on isolated copies and preservation of unrelated save/economy files. Code rollback is not gameplay rollback. |
| Native server | Actual action handlers, controlled player/bot fixtures, resource and XP changes, inventory constraints, combat, teleports, rewards, permissions and negative cases. Coverage varied with release. |
| Population | Accelerated and short measured runs at different targets, including 500 and 1,800 during historical releases and staged experimental 500–1,500 runs. These are not universal PC capacity or long-duration soak guarantees. |
| Economy | Finite input, budget, actual native settlement and cancellation cases, separate stock and simulated market scenarios. Long-term native economy balance is unverified. |
| Client | Exact archive comparison, class verification, ABI retention, localhost sockets, config/plugin/renderer guards, real cache provider and map checks, cumulative rollback. |
| Launcher | Offscreen menu tests, signed-update fixtures, device/runtime detection, process supervision, user-reported Windows gameplay/save, isolated Linux desktop gameplay, privacy and world-trash regressions. |
| QA records | Versioned readmes/reports, historical 216-case Wild Frontier record, 253 client V3 checks, 603 launcher 0.2.4 checks, 786 launcher 0.2.5 checks. Counts refer to separate suites/releases and should not be added as a unique project total. |

## 5. Launcher 0.2.7 and remaining acceptance tests

All six public downloads passed SHA-256 verification without a GitHub account. On a clean Windows Server 2025 runner, the EXE installed Java 11, created the desktop shortcut and downloaded one fresh world with client V3, server V12.8, the cache and six plugins. The launcher closed with exit code 0, reopened the same world from the shortcut and exited cleanly again. [View the installation and download checks](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51926315900).

The [Windows session test](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51926541027) passed 33 graphics preference checks and started the game through **Start game**. The first launch took about 3 minutes 51 seconds to reach the SD login screen on that runner. The Living World game window replaced the launcher window. Closing the game at login triggered native server shutdown. The game, server and launcher supervisor all exited with code 0. No character was logged in during this test.

The V3 login screen was exercised with software OpenGL on Linux and a test-only compatibility adapter. Selecting **Yes** saved HD for the next process. Choosing **No** or waiting out the preview preserved the previous setting. A switch to SD also survived restart. A Windows PC with an HD-capable GPU is still needed for hardware graphics testing.

The first automated Windows shutdown check could not verify the exit code. The rerun kept a handle to each process through exit and confirmed lock release. Some V12.8 bots retry unavailable woodcutting actions, and occasional long server ticks were observed.

The remaining acceptance checklist follows.

- Test an upgrade on an existing Windows profile with backed-up saves. Confirm the current world and settings remain intact.
- Test a real network interruption and retry on a Windows desktop. Test signed incremental upgrades and rollback separately.
- Startup, login/logout/Quit, close window, duplicate launcher, failure and crash recovery; confirm saved character/world data and no orphaned managed Java processes.
- Graphics on native Windows in supported fixed, resizable and fullscreen modes, HD/SD, DPI and multi-monitor changes, mouse/menu alignment, minimap and world-map behavior. Dense-world frame pacing and server tick latency should be measured separately.
- All current local-world controls, backup/restore, deletion confirmation, external unlink and restart recovery on Windows.
- Compatible private-server profile connection and version/endpoint behavior; don't assume arbitrary servers share the installed client/cache protocol or local features.
- Final issue tracker retest with compatible builds, especially all open issues and any partially verified fixes. Review dialogue, route, NPC, minigame, dungeon and quest gates as distinct areas.
- Extended gameplay and save/restart testing for V12.8, including end-to-end native activity/reward loops where only fixtures or partial routes exist.
- Keep experimental V13–V18 out of the normal release until legal native all-skill progression, equivalent unified minigame coverage, completed native games with earned and correctly bounded spotlight rewards, full trade and persistence checks, native economy history/migration, and final long-duration load testing pass.
- Verify distribution rights, upstream notices, correct source/runtime materials, signed manifests and absence of credentials, player saves and raw logs before publishing install assets.

The current manual, user-consented bug-report workflow is retained. A hosted anonymous report relay is not necessary for this documentation update and is not implemented. If reporting a new problem, use [Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new/choose) with the installed versions, reproduction, expected and observed result and a reviewed optional screenshot/diagnostic summary.

## 6. Launcher 0.2.8 update validation

[Windows upgrade and automatic update checks](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51967511256) used two separate 0.2.7 worlds with synthetic inventory, bank, coordinates, experience, quest, economy, bot and server state. The test compared registry entries, paths, HD settings, backups and file hashes across installation and desktop shortcut restart.

Signed fixture releases exercised two-step catch-up, single-world and batch installation, channel separation, rollback and preservation of subsequent progress. Tests also covered changed saves during copying, insufficient space, a live local port, broken signatures, incomplete update chains, corrupt downloads and unsupported save conversion. The base game remains V12.8 with client V3. No live player account or private world data was used.

The launcher checks published releases while online. A failed check leaves the installed game available. Older local copies and backups require disk space. A rollback opens an earlier save. Restore later progress from Backups as a separate world. Keep a separate backup on another drive before testing experimental game releases.

### Revision 2

A [Windows diagnostic](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51968955959) reproduced a false launcher update error after the desktop shortcut had already switched successfully. Revision 2 checks for a remaining temporary file before cleanup. The [revision 2 acceptance run](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969343501) covers the real Windows shortcut change, runtime probe and return to the installed app, along with the upgrade and signed update tests on Java 11.

The upgrade test compared **329 protected entries** after setup and again after shortcut relaunch. Both checks preserved the two existing worlds, their synthetic player state, a backup, registry records and HD graphics preference. The automatic update, transaction, launcher and installation suites passed 155 checks on the supplied Java 11 runtime.

The [public revision 2 verification](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969734455) downloaded and checked all nine assets anonymously. A clean Windows runner installed the EXE, downloaded V12.8 and client V3 with six plugins, then verified 104 protected entries across shortcut relaunch and activation. All 33 graphics preference checks passed. Start game reached the SD login screen and closed the launcher UI. Closing the game there completed native server shutdown. The client, server and supervisor exited with code 0, with no remaining installation-owned Java processes.

Save comparisons used synthetic player records in actual V12.8 folders. This session did not sign into a character or test live in-world HD rendering. Signed test releases simulated future game changes. Recheck compatibility and gameplay for each new game build before distributing it.
