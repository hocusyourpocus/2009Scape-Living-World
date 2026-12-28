# Bug fixes, validation and outstanding issues

[Back to changelog](../CHANGELOG.md) · [Gameplay history](GAMEPLAY-HISTORY.md) · [Client and launcher history](CLIENT-AND-LAUNCHER-HISTORY.md)

Snapshot reviewed December 28, 2026. The [live Testing repository issue tracker](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues?q=is%3Aissue) is the source of current issue status. This is a public summary of historical QA, not an assertion that every issue is fixed or a new test run.

## 12.13 checks and known limits

- Launchers 0.2.9, 0.2.10 and 0.2.11 updated 12.9, 12.10, 12.11 and 12.12 worlds to [12.13](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) with a test key, on Linux. Rollback worked, and damaged packages and signatures were refused.
- On one Windows PC at 125% display scale, a small world and a copy of a world with about 14,500 residents started from the launcher, saved the character’s position and reopened. This was in SD. HD mode was not retested, and the client file has not changed since 12.12.
- The 0.2.11 setup EXE passed its file checks and simulated setups. It was not run on a clean Windows PC before release.
- After a crash, start the world in 12.13 and quit normally once. Until then, older versions and the fast-forward tool refuse to open it and leave it unchanged.

## 12.12 checks and known limits

- The restored V10.10 fixes were rechecked on the published [12.12](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.12) `server.jar`, on Linux with a test character. All 54 checks passed. They did not use the game client or Windows.
- The 25 quests added in [12.10](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.10) and [12.11](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.11) passed automatic play-throughs, but have had little or no testing by people.
- Large worlds can still pause briefly at some saves.
- Dungeons reached by rope, boat or talking to someone may have no Surface button on the world map. Dungeons without a known name are titled "Dungeon map".
- After a crash, start the world in 12.12 and quit normally once. Until then, older versions and the fast-forward tool refuse to open it and leave it unchanged.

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

On December 28, 2026, the Testing repository contained **22 issues: 13 closed, 9 open**. The V10.10 maintenance fixes were missing from V12.8 and V12.9 and returned in 12.10. Partial fixes stay open.

The table shows each issue's status on that date. The tracker is the current source.

| Issue | Report or request | Recorded status and outcome |
| --- | --- | --- |
| [#1](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/1) | Port Sarim jail guard missing dialogue | Closed, fixed. He answers that he is on duty. |
| [#2](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/2) | Dungeon mapping | Closed, added in 12.12. The world map shows the whole connected dungeon. Some dungeons have no Surface button. |
| [#3](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/3) | Expand Jatix's Herblore shop | Open, partial. He sells 40 items. Three untradeable ingredients are left out: blamish snail slime, clean rogue's purse and cave nightshade. |
| [#4](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/4) | Champions' Guild challenge hall | Closed, fixed. One scroll starts one fight and other scrolls are kept. Three champions tried, one beaten. |
| [#5](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/5) | Clay rock Prospect | Closed, fixed. All 62 kinds of empty rock give the right message, even if the rock runs out during the click. |
| [#6](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/6) | Item despawn time | Open. Dropped items last 200 game ticks, about two minutes, whatever their value. |
| [#7](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/7) | Stairs cannot be climbed with door open | Open, still happens in 12.12. With the front door open, clicking the stairs from outside or the east side of the room walks you around the house. It works with the door closed. |
| [#8](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/8) | Zamorak mage missing from Varrock altar room | Closed, not a bug. The mage appears in Varrock after you finish Rune Mysteries and talk to him in the Wilderness. |
| [#9](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/9) | Expand Aubury's rune shop | Closed, fixed. Limited stock of 20 rune types, without essence. |
| [#10](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/10) | Varrock gate guard behavior | Open, still happens in 12.12. The gate opens and the guard doesn't stop you. |
| [#11](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/11) | Exam Centre lost trowel | Closed, fixed. No second trowel while one is in the inventory. One in the bank does not count. |
| [#12](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/12) | Exam Centre rock pick cupboard | Closed, fixed. No second rock pick while one is in the inventory. |
| [#13](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/13) | Dig Site gnome glider NPC dialogue | Closed, fixed. The pilot talks, and flies you after The Grand Tree. |
| [#14](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/14) | Launa missing dialogue | Open, partial. She answers with one line. Her quest dialogue is missing. |
| [#15](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/15) | Expand Lumber Yard inventory | Closed, fixed. 23 construction supplies, all buyable. |
| [#16](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/16) | Construction guide | Closed, fixed. The guide opens as a book. How its pages look in the client is unchecked. |
| [#17](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/17) | Grimesquit and Phingspet missing dialogue | Open, partial. Both answer with one line. Ratcatchers is missing. |
| [#18](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/18) | Food healing values in Examine | Open, mostly done. 137 foods show the amount healed. 32 others say "variable or special". |
| [#19](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/19) | GE price in Examine | Closed, fixed. Tradeable items show the exchange guide price. A sale at that price is not guaranteed. |
| [#20](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/20) | Quest items on GE for problem quests | Open. Feature request, not in 12.10, 12.11 or 12.12. |
| [#21](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/21) | Few items traded after fast-forward | Closed, fixed. A simulated year bought and sold 68 different items, up from the 14 reported. This ran the 12.12 script's simulation on a new world, not the Windows app. |
| [#23](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/23) | `::botai` shows V12.8 | Open. The command's status line names an old version. |

Most fixes were checked on the server, not in the game client. Reopen an issue if the problem returns. Follow the [installation guide](INSTALLATION.md) and record the game version you tested.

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
| Taverley Dungeon minimap changes but world map does not | Client V3 actual cache diagnosis; underground coverage absent at tested target. Guarded map initialization and coverage query, no asset repair. 12.12 later added whole-dungeon world maps. |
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

The launcher checks published releases while online. A failed check leaves the installed game available. Older local copies and backups require disk space. A rollback opens an earlier save. Restore later progress from **Worlds → Restore a backup** as a separate world. Keep a separate backup on another drive before testing experimental game releases.

### Revision 2

A [Windows diagnostic](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51968955959) reproduced a false launcher update error after the desktop shortcut had already switched successfully. Revision 2 checks for a remaining temporary file before cleanup. The [revision 2 acceptance run](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969343501) covers the real Windows shortcut change, runtime probe and return to the installed app, along with the upgrade and signed update tests on Java 11.

The upgrade test compared **329 protected entries** after setup and again after shortcut relaunch. Both checks preserved the two existing worlds, their synthetic player state, a backup, registry records and HD graphics preference. The automatic update, transaction, launcher and installation suites passed 155 checks on the supplied Java 11 runtime.

The [public revision 2 verification](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969734455) downloaded and checked all nine assets anonymously. A clean Windows runner installed the EXE, downloaded V12.8 and client V3 with six plugins, then verified 104 protected entries across shortcut relaunch and activation. All 33 graphics preference checks passed. Start game reached the SD login screen and closed the launcher UI. Closing the game there completed native server shutdown. The client, server and supervisor exited with code 0, with no remaining installation-owned Java processes.

Save comparisons used synthetic player records in actual V12.8 folders. This session did not sign into a character or test live in-world HD rendering. Signed test releases simulated future game changes. Recheck compatibility and gameplay for each new game build before distributing it.
