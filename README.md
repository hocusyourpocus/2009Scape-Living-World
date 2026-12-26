# Living World

Living World is a single-player project built from the 2009Scape community project, with a dedicated Windows launcher and additional local gameplay features. It is an independent community project.

[**Downloads & releases**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Installation guide](docs/INSTALLATION.md) · [Development history](CHANGELOG.md) · [Report a bug](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml) · [Suggest a feature](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=02-feature.yml)

## Windows x64 download

[**Download Living World 0.2.8 revision 2**](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.8-r2-game-12.8/Living-World-Setup-0.2.8-r2-x64.exe) · [Release notes, checksums and source](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8)

Run the EXE and confirm setup. Java 11 is included. On a clean PC the launcher downloads the signed V12.8 game with client V3. Once your world is ready, select **Single Player → Start game**. No GitHub account is needed to install or play.

Windows may display an unknown publisher warning because the installer is unsigned. See the [installation guide](docs/INSTALLATION.md) to verify SHA-256 before running it. Back up existing worlds before upgrading.

**Upgrading from 0.2.7 or the first 0.2.8 build** requires this installer once. Revision 2 corrects a false error after a successful Windows shortcut update. Afterward, the launcher checks for signed updates automatically. In **Updates**, choose which worlds to include, pause updates or roll back. [Learn how updates protect your saves](docs/INSTALLATION.md#updates-and-saves).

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

For upgrades, installation help and graphics recovery, use the [installation guide](docs/INSTALLATION.md). Select **Stable** for signed game updates. The current release includes the earlier fixes. No separate patch downloads are needed.

## Project repositories

| Repository | Purpose |
| --- | --- |
| [Living World](https://github.com/hocusyourpocus/2009Scape-Living-World) | Main project, release downloads, installation instructions and release documentation |
| [Living World Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing) | Bug reports, feature requests, retesting and eligible signed prerelease updates |

All public bug and feature reports should go through Testing so feedback stays together. Read the [contribution guide](CONTRIBUTING.md) before filing a report or preparing a change.

## Attribution and distribution

The project builds on the open-source 2009Scape project and retains applicable upstream attribution and notices. Individual components may have separate licensing terms. Release only materials that can be redistributed under their applicable terms. The launcher distribution is accompanied by runtime notices and corresponding source materials.

The repositories are public. Do not commit player accounts, saves, private configuration, credentials, signing keys, raw logs or unreviewed game/cache archives.
