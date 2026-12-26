# Installing Living World

[Main project](https://github.com/hocusyourpocus/2009Scape-Living-World) · [GitHub Releases](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Technical support and bugs](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing)

## Choose the correct download

| Package | Contents and use |
| --- | --- |
| Launcher kit | Windows x64 launcher, Java 11 and an installer builder. Requires a compatible existing game for gameplay. |
| Full offline setup | Launcher, runtime and a prepared, authorized local game package. New installations can finish without an internet connection. |
| GitHub download setup | Launcher and runtime with a matching signed base game configuration. Downloads the game from a published release. |
| Source companion | Launcher source, tests and Java runtime correspondence materials. Intended for development and licensing obligations, not ordinary game installation. |

These descriptions refer to the 0.2.5 installer workflow. Check the particular release notes for supported game builds, requirements and the exact installation instructions. The complete public download is pending publication.

## Update an existing launcher

1. Log out of the game, quit and allow the server to save and stop. Close the launcher.
2. Back up your current game if you are installing a new game build.
3. Extract the entire launcher ZIP. Run `Install-Living-World.cmd`.
4. Open the updated desktop shortcut and check its version.
5. Select your existing world in Single Player. The launcher-only update preserves existing world folders, saves and game JARs.

## Set up a new PC

Use the full offline setup or the matching GitHub download setup when published. Extract the complete ZIP, run `Install-Living-World.cmd` and open the launcher. If prompted, install the new world or import a compatible existing installation.

A standalone launcher kit has no game files. An owner can use `Create-Game-Installer.cmd` with a verified compatible game installation to prepare a separate full installer. Only share files for which you have distribution permission.

The Windows package includes Java 11. Keep its runtime directory intact. If shortcut creation fails, use `Run-Living-World.cmd` inside the installed application folder.

## Updates and saves

- Select **Stable** for the ordinary game update channel. **Testing** is for eligible signed development builds.
- Leave the read token blank for public releases. Install only an independently trusted release signing key.
- The current updater verifies signatures, package hashes and the supported installed-file versions. It does not automatically apply arbitrary files from the repository's branches or replace the launcher itself.
- A full game package is tied to its matching download installer. Do not mix components produced by different installer builds.
- Launcher data is normally stored in `%LOCALAPPDATA%\LivingWorldLauncher\data`. Imported worlds can reside elsewhere. Keep a backup of your game and saves before changing versions.
- Delete world moves a managed world to recoverable trash. Unlink world removes the listing for an imported installation without deleting the original files.

## Troubleshooting

Keep the original files and saves if startup fails. Record both the launcher and game versions, the exact error and what you were doing. V0.2.5 includes `Check-Living-World-Session.cmd`; run it after exiting the game and review any logs locally before sharing.

The in-game Report Bug control can prepare a screenshot and a diagnostic summary. The selected files are saved locally, and the player finishes submission in the [public bug form](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml). A GitHub account is needed for submitting the issue. It is not needed for local single-player gameplay.
