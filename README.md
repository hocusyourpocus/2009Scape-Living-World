# Living World

Living World is a single-player project built from the 2009Scape community project, with a dedicated Windows launcher and additional local gameplay features. It is an independent community project.

[**Downloads & releases**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Installation guide](docs/INSTALLATION.md) · [Development history](CHANGELOG.md) · [Report a bug](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml) · [Suggest a feature](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=02-feature.yml)

## Windows x64 download

[**Living-World-Setup-0.2.9-x64.exe**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.9-game-12.9/Living-World-Setup-0.2.9-x64.exe) · [Release notes and checksums](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.9-game-12.9) · [Virus scan results](docs/VIRUS-SCANS.md) · [In-game commands](docs/COMMANDS.md)

**Living World V12.9** combines **Client V4 R3** and **Cognitive Bots 1.6**. One installer includes Launcher 0.2.9 and Java 11. New worlds download the signed game on first use. No GitHub account is required. You can play offline once the download finishes.

- **New players** can [verify the EXE](docs/INSTALLATION.md#check-the-installer), run it, then select **Single Player → Start game**. Windows may show an unknown publisher warning because the EXE is unsigned.
- **On Launcher 0.2.8**, log out, quit and back up your world. Open the launcher online with **Stable** selected. If needed, choose **Updates → Update selected**. Reopen the desktop shortcut for the new launcher. The game update replaces the client and server together.
- **On older launchers**, run the new EXE once. [Read the upgrade guide](docs/INSTALLATION.md#upgrade-an-existing-launcher) for paused, imported or modified worlds. Keep your existing installation and saves.

### If your antivirus flags the installer

Some antivirus products, including Microsoft Defender's engine on VirusTotal, flag the 0.2.9 setup EXE. **We believe this is a false positive.** The [VirusTotal report](https://www.virustotal.com/gui/file/ce07ebb43dcc4b95515735f5a5ade7d7a25606933272f2986ffa6c9f42577bfe) showed 7 of 70 engines flagging it on 28 December 2026, mostly with generic or machine-learning verdicts. The installer is unsigned, and rebuilding it from the published source gave an identical file.

We reported it to Microsoft as incorrectly detected on 28 December 2026 (UTC) and are waiting for a reply. [See the full results and the checks behind this](docs/VIRUS-SCANS.md#why-we-believe-these-are-false-positives). If you are not comfortable running the file, please don't turn off your antivirus to install it.

## Change the world bot count

1. With the game stopped, select your private world in **Single Player** and open **World Settings**. Check **enable bots**. For an ordinary local character, also check **i want to cheat**. This grants access to other administrator commands, so use it only in a private offline world.
2. Set **Legacy adventure bot cap** at least as high as the count you want. New worlds default to 100. Choose **Save world settings**, then start the game.
3. Type `::worldbots 50` in chat and press **Enter**. Replace 50 with your target. After the world finishes loading, use `::worldbots` to see the saved target and the current count.

The command accepts 0–1800. The launcher cap accepts 0–500. The lower limit applies. Minigame participants count toward the same population. Schedules affect arrivals, and lowering the target lets current sessions finish. Use `::worldbots 0` to stop new arrivals. You can turn **i want to cheat** back off after the change saves.

[Browse all 358 command names and aliases](docs/COMMANDS.md) for syntax, permissions, examples and retired commands. Start with a modest population. Large populations can slow down the world. See [how much memory your world needs](docs/MEMORY-AND-POPULATION.md).

## Optional world fast-forward

[**Download Living-World-Fast-Forward.cmd**](https://github.com/hocusyourpocus/2009Scape-Living-World/raw/refs/heads/main/tools/Living-World-Fast-Forward.cmd) · [Review the script](tools/Living-World-Fast-Forward.cmd)

This standalone Windows x64 tool advances **one saved V12.9 world**. It runs only when you open it. The installer and automatic updates leave it out.

1. Play the world once, then close the game and launcher. Wait for the server to finish saving. Keep enough disk space for a full world copy plus at least 2 GB.
2. Double-click the downloaded `.cmd` file. If you have several worlds, select one by number. Check the displayed world name.
3. Enter a duration using positive whole numbers. A number alone means days. You can combine units.

   | Example | Time added |
   | --- | --- |
   | `6h` | 6 hours |
   | `7` | 7 days |
   | `2 weeks 6 hours` | 14 days and 6 hours |
   | `3mo` | 90 days |
   | `1 year` | 365 days |

4. Check the total. Type **Y** to proceed, **E** to edit, or press **Enter** to cancel. Keep the game closed until you see **Save verified**. Each run starts from the current save.

The tool verifies a full backup, advances the world clock on a copy, then checks the results before replacing the original database. It uses bot schedules and estimates training, social encounters, worker activity and trades in selected goods. Residents can join, take breaks, return or retire. A quiet hour can pass without any XP gain. Advancing time does not force bots online.

The simulation skips individual game ticks. Player characters and open player orders stay unchanged. A month is 30 days. Larger populations and longer time jumps can take several minutes and increase save size.

**Known issue.** Long fast-forwards can leave few items trading on the Grand Exchange. See [#21](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/21).

**Reports and recovery.** Open `%USERPROFILE%\Living World Backups` and find the dated folder shown by the script. `Bot-Progress.html` lets you search by name and compare all 24 skills. `All-Bots.csv` includes residents and economy workers. Before playing again, you can run `Undo-Fast-Forward.cmd` in that folder to reverse the change. If the world has changed since the run, automatic undo stops. Follow `Restore.txt` to restore the full `World` copy. Restoring that snapshot rolls back any later play.

## What’s new in V12.9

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

For upgrades, installation help and graphics recovery, use the [installation guide](docs/INSTALLATION.md). Select **Stable** for signed game updates. No separate patch downloads are needed. The V10.10 maintenance fixes are not in V12.9. See [known issues](docs/TESTING-AND-KNOWN-ISSUES.md#1-github-issue-inventory).

## Project repositories

| Repository | Purpose |
| --- | --- |
| [Living World](https://github.com/hocusyourpocus/2009Scape-Living-World) | Main project, release downloads, installation instructions and release documentation |
| [Living World Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing) | Bug reports, feature requests, retesting and eligible signed prerelease updates |
| [Living World Cognitive Bots](https://github.com/hocusyourpocus/Living-World-Cognitive-Bots) | Bot source, test results and a portable kit |

All public bug and feature reports should go through Testing so feedback stays together. Read the [contribution guide](CONTRIBUTING.md) before filing a report or preparing a change.

## Attribution and distribution

The V12.9 client and server source is in [source](source/README.md) under [AGPL-3.0](LICENSE). That folder explains which 2009Scape versions it starts from and what is not included.

The project builds on the open-source [2009Scape server](https://gitlab.com/2009scape/2009scape), which is licensed under [AGPL-3.0](https://gitlab.com/2009scape/2009scape/-/blob/master/LICENSE), and retains applicable upstream attribution and notices. Individual components may have separate licensing terms. Release only materials that can be redistributed under their applicable terms. The launcher distribution is accompanied by runtime notices and corresponding source materials.

The repositories are public. Do not commit player accounts, saves, private configuration, credentials, signing keys, raw logs or unreviewed game/cache archives.
