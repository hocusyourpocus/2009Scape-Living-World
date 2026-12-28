# Living World — project changelog

**History reviewed through December 28, 2026.**

Living World began as a set of additions to a locally installed 2009Scape single-player game. It has grown into a local-world project with bot activity, economy and progression systems, bug fixes, client improvements and a separate Windows launcher. This is a retrospective of the development builds and testing records, not a list of published GitHub Releases or a claim that every requested feature is complete.

## [12.13 · Launcher 0.2.11](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13)

- Large worlds open much faster. A copy of a world with about 14,000 residents opened in 26 to 29 seconds on a Windows PC, down from 67 to 72 seconds in 12.12.
- Saving no longer holds up the game. In 15 minutes on that world with 500 bots, one game update took 0.9 seconds, just after opening. After that, none took longer than 0.3 seconds.
- Redesigned the launcher around four sections: Play, Worlds, Settings and Help. Settings save as you change them. See [where things moved](docs/INSTALLATION.md#where-things-moved).
- Game folders imported from 12.10 or later can update again. Folders left over from an interrupted update are cleaned up, and updates try again when another program briefly holds a file.
- The Windows fast-forward EXE stays on 12.12. For 12.13 worlds, use the [fast-forward tool attached to the release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Fast-Forward-12.13.cmd).

## [12.12](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.12)

- Fixed character saves that could fail on Windows after a quick logout in 12.11. The game left the character's file open after login, so Windows refused to replace it.
- The world map shows the whole connected dungeon, with names for 55 places and a Surface button at 191 ways out.
- New worlds, and worlds in their first 24 hours, start with 900 beginner residents at the default bot limit. Older worlds with residents don't change.

## 12.12 · Optional Windows fast-forward

- Rebuilt the standalone [fast-forward application](README.md#optional-world-fast-forward) for 12.12 worlds. The earlier EXE only accepts 12.10.
- It recognizes the save format that 12.11 introduced for interrupted saves, and asks you to start and close the world normally first.
- [Build instructions and verification](tools/fast-forward/README.md) list the Windows and server tests.

## [12.11](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.11)

- Added 7 playable quests: Icthlarin's Little Helper, A Tail of Two Cats, Meeting History, Eadgar's Ruse, Fairytale I, The Feud and Shadow of the Storm.
- Large worlds pause far less while saving. In five minutes on a test PC, a world with 14,300 residents had 2 pauses over 0.6 seconds instead of 19.
- Characters are written to a complete new file before the old one is replaced. On Windows this could fail after a quick logout. Update to 12.12.

## [12.10 · Optional Windows fast-forward](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.10)

- Replaced the batch download with a standalone Windows x64 [fast-forward application](README.md#optional-world-fast-forward) for 12.10 worlds. Choose a world, review the duration and follow progress in the window.
- The application uses the installed server’s market and resident logic, verifies a backup before saving, and includes a matching undo EXE. Unmerged saves, version mismatches and changes since the last run stop the operation.
- [Build instructions and verification](tools/fast-forward/README.md) include duration, data preservation, one-year and large-world tests.

## [V12.9 · Launcher 0.2.9 · Client V4 R3 · Cognitive Bots 1.6](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.9-game-12.9)

- New Windows installations receive the complete matched game. Existing Stable V12.8 worlds can update both JARs in one operation. Testing copies use the separate [Testing 2 release](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/releases/tag/lw-12.9-v4-r3-testing-2).
- Added XP tracking and skill goals, a visible money pouch, UI scaling, camera options, improved menus, banking, skill guides, activity animations, chat wrapping and Taverley mapping. The launcher recognizes V4 for remembered graphics and bug screenshots.
- Integrated the resident population, social and trading changes with the updated client. Adjust the target with `::worldbots 50` in a private world. Read [permissions and examples](docs/COMMANDS.md#set-the-world-bot-count).
- Fixed Taverley walking time limits, the Waterbirth route choice and shared bank and pouch interactions. Read [the remaining coverage and performance limits](docs/TESTING-AND-KNOWN-ISSUES.md#v129-release-checks).

## [Launcher 0.2.8 revision 2](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8)

The Windows shortcut could switch successfully and still report an error during temporary file cleanup. Revision 2 fixes that status and installs in its own folder. Existing players on the first 0.2.8 build can run the revision 2 EXE once. The V12.8 game files and client V3 are unchanged.

## [Launcher 0.2.8 and game V12.8](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-game-12.8)

- Enabled automatic signed updates for the selected managed world on startup and before play. Players can include all managed worlds, check without installing, skip downloads, pause an individual world and review release notes.
- Added verified, independent copies for multi-release upgrades. The launcher checks space, signature, package contents and installed versions before activating a copy. If a required step fails, the original stays active.
- Added rollback with automatic pause. Newer progress stays available in Backups. Testing uses a separate world, and imported folders stay out of unattended updates.
- Added signed Stable launcher updates that take effect on the next desktop shortcut launch. The 0.2.8 installer keeps game V12.8, client V3 and the existing base download.

Run the installer once if upgrading from 0.2.7. See [installation and recovery](docs/INSTALLATION.md) and the [signed release procedure](docs/RELEASING.md).

## [Launcher 0.2.7 and game V12.8](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.7-game-12.8)

- Combined the Windows x64 setup work from 0.2.6 with the V3 graphics preference fix. A single EXE includes Java 11 and downloads a verified game on a clean profile.
- HD and SD choices survive restarts. Declining a change or letting the preview time out keeps the prior setting. Fixed and resizable HD remain distinct.
- Restricted managed single-player connections to the local machine and preserved existing worlds during setup.

## Read the history

| Document | Contents |
| --- | --- |
| [Gameplay and server history](docs/GAMEPLAY-HISTORY.md) | Castle Wars, Living World, Wild Frontier, economy, quests, housing, skills, native activity work and experiments |
| [Client and launcher history](docs/CLIENT-AND-LAUNCHER-HISTORY.md) | Source audit, client V1–V4 R3, launcher 0.1–0.2.9, installation and branding fixes |
| [Bug fixes, testing and outstanding issues](docs/TESTING-AND-KNOWN-ISSUES.md) | Reported defects, issue-by-issue status, headless and live validation, remaining release gates |

Evidence comes from historical patch readmes, release validation reports, isolated native server/client tests, owner gameplay feedback and the [Testing repository](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues?q=is%3Aissue). The history records significant changes rather than every internal edit, individual test or intermediate prototype. Some early version details survive only in cumulative releases.

### Status vocabulary

- **Packaged** — a version-specific development patch or launcher kit was prepared. This does not mean it is published or suitable for every installation.
- **Tested** — behavior was observed in the stated test environment; fixtures, accelerated tests and actual client play are distinguished.
- **Player-confirmed** — direct gameplay feedback confirmed the stated behavior.
- **Partial / experimental** — an incomplete implementation, a limited test or development-only work. Do not assume it is in the current playable build.

## Development milestones (historical order)

| Milestone | Highlights | Status |
| --- | --- | --- |
| Early local tools and Castle Practice; Castle Wars V2–V7 | Practice opponents, combat and ticket handling, upper-floor spawn rooms, clickable barriers/flags/catapults, team selection, role composition, autonomous matches, scores and 25-vs-25 games | Packaged; selected gameplay confirmed; isolated tests |
| Initial Living World and Living World 500 | Hybrid offline economy, simulated residents, specialist jobs, route activity, chat, population control and Pest Control crews | Packaged and isolated tests |
| Living World V2–V5.1 | More minigames, skills-based activities, local leagues and persistent records; improved Fight Caves controllers | Packaged; some routines simplified |
| Frontier Preview and Wild Frontier V1–V8 | Native Wilderness interaction repairs, local minigame adaptations, navigation, quest journal and house improvements | Packaged; several unresolved native and cache limitations |
| All-in-One V8; Encounters V9 | Cumulative installation, local random events and reward/return safeguards | Packaged |
| V10–V10.3, Patch 01 | Direct player/bot trading, settlement safety, events and emotes, workshop and shopkeeper improvements, cosmetic stock | Packaged |
| V10.4–V10.10 | Farm and worker fixes, teleports, house/dungeon fixes, restricted sales advertising, everyday supplies, money pouch, farm vendors, Summoning and skill merchants | Packaged; selected isolated tests |
| V10.10 maintenance, region work and quest review | Specific reported issues, additional map-load checks, Bounty Hunter validation, missing quest inventory | Packaged or investigated; see [issue status](docs/TESTING-AND-KNOWN-ISSUES.md) |
| Quest Completion V1–V3 | Optional completion-state and unlock changes for 78 unavailable quest entries, without recreating missing gameplay | Included in V12.8 |
| V11.1–V11.6 | 1,800 population target, persistent profiles, native gathering, local planning, context-sensitive chat and scheduler scaling | Included in V12.8 |
| V12–V12.1 | Broader native skill curriculum and identity collision/diagnostic repairs | Packaged |
| V12.2–V12.5 | Native Farming progression, patch coverage, crop services and level-99 announcements | Packaged; accelerated native progression checks |
| V12.6–V12.8 | Additional native skill progression, constrained supply and combat, Construction and several more native minigame interactions | V12.8 is the game build paired with launcher 0.2.7 |
| V13–V18 development work | Bounded bot cognition, unified population, native trade, rotating activity spotlight, skill/progression and economy experiments | Experimental; checkpoints are not production releases |
| Client audit and cumulative V1–V3 | Networking, configuration, plugin reliability, frame pacing, display and actual cache diagnosis | Packaged; 253 named checks in V3; live visual coverage incomplete |
| Launcher 0.1–0.2.5 | Local worlds and private-server profiles, branding, shutdown/save, embedded Java, clean installation, welcome screen, manual bug reporting and recoverable world removal | Packaged for testing; specific Windows results confirmed, latest full acceptance pending |
| Repository preparation | Public main and Testing repositories, installation/release documentation, issue forms and central project history | [First coordinated Windows release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.7-game-12.8) |

Version numbers refer to their own release streams. For example, Castle Wars V7, Wild Frontier V7, Living World server V12.8, client V3 and launcher 0.2.5 are different components.

## Where to go next

Use the [installation guide](docs/INSTALLATION.md) and [Releases](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) for the Windows installer. The V10.10 maintenance fixes were missing from V12.8 and V12.9 and returned in 12.10. See [known issues](docs/TESTING-AND-KNOWN-ISSUES.md#1-github-issue-inventory). Refer to [Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing) for current reports and requests, and to the [contribution guide](CONTRIBUTING.md) for feedback.

Living World retains applicable upstream attribution and licensing notices. No original game/cache archive, player account, save data, private log or release credentials are included in this history.
