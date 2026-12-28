# Living World

Living World is a single-player project built from the 2009Scape community project, with a dedicated Windows launcher and additional local gameplay features. It is an independent community project.

[**Downloads & releases**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Installation guide](docs/INSTALLATION.md) · [Development history](CHANGELOG.md) · [Report a bug](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml) · [Suggest a feature](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=02-feature.yml)

## Windows x64 download

[**Living-World-Setup-0.2.11-x64.exe**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Setup-0.2.11-x64.exe) · [12.13 release notes, checksum and scan results](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) · [Optional fast-forward tool](#optional-world-fast-forward) · [In-game commands](docs/COMMANDS.md)

**Living World 12.13** includes Launcher 0.2.11 with a new design, Client V4 R3 with whole-dungeon maps, and Cognitive Bots 1.8. Large worlds open much faster, and saving no longer holds up the game. If you still play 12.11, please update. It can lose character progress after a quick logout on Windows.

- **New players** can run the setup EXE, which includes Java 11. Stay online for the initial game download and the 12.13 update. After setup you can play offline.
- **Existing players** should log out, close the game and let the server save. The launcher updates your world and itself. If it doesn’t, open **Updates**, choose **Stable** and then **Update selected**. After the launcher updates, close it and reopen it from the desktop shortcut. Play the updated world once and exit normally before using fast-forward.

The installer is unsigned. Windows may show an unknown publisher warning. Check the [12.13 release notes](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) for the installer hash and antivirus findings. Keep your antivirus enabled. See [all virus scan results](docs/VIRUS-SCANS.md).

## Change the world bot count

1. With the game stopped, select your private world on **Worlds**, then open **Settings → This world**. Turn on **Residents**. For an ordinary local character, also turn on **Admin commands**. This grants access to other administrator commands, so use it only in a private offline world.
2. Set **Adventure bot limit** at least as high as the count you want. New worlds default to 100. The change saves by itself. Start the game.
3. Type `::worldbots 50` in chat and press **Enter**. Replace 50 with your target. After the world finishes loading, use `::worldbots` to see the saved target and the current count.

The command accepts 0–1800. The launcher cap accepts 0–500. The lower limit applies. Minigame participants count toward the same population. Schedules affect arrivals, and lowering the target lets current sessions finish. Use `::worldbots 0` to stop new arrivals. You can turn **Admin commands** back off after the change saves.

[Browse all 358 command names and aliases](docs/COMMANDS.md) for syntax, permissions, examples and retired commands. Start with a modest population. Large populations can slow down the world. See [how much memory your world needs](docs/MEMORY-AND-POPULATION.md).

## Optional world fast-forward

[**Download Living-World-Fast-Forward-12.13.cmd**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Fast-Forward-12.13.cmd) · [12.13 release notes](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13)

**This version works with Game 12.13 only** and refuses other versions. Update older worlds to 12.13 in the launcher first. The earlier Windows EXE works with 12.12 only and refuses 12.13 worlds. Its [source and details](tools/fast-forward/README.md) stay available.

The tool is optional and advances **one local world**. It runs separately from the launcher and automatic updates. No installation or administrator access is needed.

1. Play the updated world once. Close the game and launcher and wait for the server to finish saving. After a crash, start the world in 12.13 and exit normally first.
2. Double-click the file, select your world and enter the time to add. Use positive whole units. A number alone means days.

   | Example | Time added |
   | --- | --- |
   | `6h` | 6 hours |
   | `7` | 7 days |
   | `2 weeks 6 hours` | 14 days and 6 hours |
   | `3mo` | 90 days |
   | `1 year` | 365 days |

3. Check the world and duration, then confirm. Keep the launcher closed until the tool says it has finished.

The tool verifies a complete backup and simulates play sessions on a copy. It uses the installed server’s resident, income and market rules. Player characters and open player orders stay unchanged. Short intervals may have little activity. Longer jumps can increase the save size and [memory needed to play](docs/MEMORY-AND-POPULATION.md). Leave space for a full world copy plus at least 2 GB.

**Undo before playing again.** Double-click `Undo-Fast-Forward.cmd` in the dated folder under `%USERPROFILE%\Living World Backups`. It refuses to overwrite later progress. A full restore of the backup rolls back any later play.

## Release highlights

[12.13](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) opens large worlds much faster, stops saves from holding up the game and brings a redesigned launcher with four sections: Play, Worlds, Settings and Help.

[12.12](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.12) shows whole dungeons on the world map, starts new worlds with 900 beginner residents and fixes character saves that could fail on Windows in 12.11.

[12.11](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.11) adds 7 more playable quests and much shorter save pauses in large worlds.

[12.10](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.10) adds resident goals and shopping, expanded exchange production, 18 playable quests and shorter save pauses in large worlds.

### Earlier additions in V12.9

- **F6** toggles the money pouch. **F7** opens XP tracking and skill goals. **F8** opens interface preferences.
- The client adds interface scaling, adjustable camera controls, scrollable context menus, improved banking, skill guides and chat wrapping.
- Taverley Dungeon has a floor map. Other areas can show local terrain and supported exit previews. Coverage varies by location.
- Shared residents participate in the economy, conversations, trading and activities. [Known limitations](docs/TESTING-AND-KNOWN-ISSUES.md#v129-release-checks) include long bot journeys and high-population delays.

## Features

- Single-player local worlds, with independent saves and world settings.
- Compatible private-server connection profiles.
- Living World launcher, client branding and in-game welcome screen.
- Automatic recall of the last confirmed SD or HD mode across launches.
- Bundled Java 11 for Windows x64 installations.
- Managed server startup and safe shutdown, backups and recoverable world removal.
- Gameplay and quality-of-life changes developed for the local game.
- Signed game and launcher updates, independent world copies, automatic checks and rollback.
- In-game bug reporting with optional screenshot and diagnostic previews. Submission is completed in GitHub.

## Development history

Read the [project changelog](CHANGELOG.md) for milestones from the original local gameplay patches through the server, client and launcher work. The [gameplay and server history](docs/GAMEPLAY-HISTORY.md), [client and launcher history](docs/CLIENT-AND-LAUNCHER-HISTORY.md) and [bug fixes and known issues](docs/TESTING-AND-KNOWN-ISSUES.md) distinguish tested features, player-confirmed fixes and unfinished experiments.

## Getting started

For upgrades, installation help and graphics recovery, use the [installation guide](docs/INSTALLATION.md). Select **Stable** for signed game updates. No separate patch downloads are needed. 12.10 restores V10.10 maintenance fixes that were missing in V12.9. See [known issues](docs/TESTING-AND-KNOWN-ISSUES.md#1-github-issue-inventory).

## Project repositories

| Repository | Purpose |
| --- | --- |
| [Living World](https://github.com/hocusyourpocus/2009Scape-Living-World) | Main project, release downloads, installation instructions and release documentation |
| [Living World Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing) | Bug reports, feature requests, retesting and eligible signed prerelease updates |
| [Living World Cognitive Bots](https://github.com/hocusyourpocus/Living-World-Cognitive-Bots) | Bot source, test results and a portable kit |

All public bug and feature reports should go through Testing so feedback stays together. Read the [contribution guide](CONTRIBUTING.md) before filing a report or preparing a change.

## Attribution and distribution

The [12.13 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) includes the source for the game changes and for Launcher 0.2.11. The V12.9 client and server source is in [source](source/README.md) under [AGPL-3.0](LICENSE). That folder explains which 2009Scape versions it starts from and what is not included.

The project builds on the open-source [2009Scape server](https://gitlab.com/2009scape/2009scape), which is licensed under [AGPL-3.0](https://gitlab.com/2009scape/2009scape/-/blob/master/LICENSE), and retains applicable upstream attribution and notices. Individual components may have separate licensing terms. Release only materials that can be redistributed under their applicable terms. The launcher distribution is accompanied by runtime notices and corresponding source materials.

The repositories are public. Do not commit player accounts, saves, private configuration, credentials, signing keys, raw logs or unreviewed game/cache archives.
