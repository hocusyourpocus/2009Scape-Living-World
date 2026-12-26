# Installing Living World

[Main project](https://github.com/hocusyourpocus/2009Scape-Living-World) · [GitHub Releases](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Technical support and bugs](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing)

## Install on a new Windows x64 PC

1. Download [Living-World-Setup-0.2.7-x64.exe](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.7-game-12.8/Living-World-Setup-0.2.7-x64.exe). This single file includes the launcher and its private Java 11 runtime. You can leave the other [release files](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.7-game-12.8) on GitHub.
2. Verify the installer hash before running the EXE. Windows may show an unknown publisher warning because the installer is unsigned.
3. Double-click the EXE. Confirm setup and let the launcher open. Leave the internet connected for the first game download. The launcher checks the signature and SHA-256 before creating a world. You can play offline afterward.
4. Select **Single Player → Start game**. The local server can take several minutes to start. The launcher window closes when the game window opens. Log out and choose **Quit** to save and stop the local server.

### Check the installer

Open PowerShell in the download folder and run the following command.

    Get-FileHash -Algorithm SHA256 -LiteralPath .\Living-World-Setup-0.2.7-x64.exe

The expected SHA-256 for this version is `64e452ca523148f739199de0079b1d715be2f86280411902702c11fdf789949c`. If it differs, discard the download and fetch a fresh copy from the release page.

## Upgrade an existing launcher

Log out, quit and wait for the local server to stop. Back up your worlds, run the new EXE and open the updated shortcut. Existing registered worlds keep their game files, saves and settings. If a compatible game is detected on a fresh profile, you can import it or create a new world. To roll back the launcher, use the previous version’s installed Run-Living-World.cmd after closing all sessions. Keep your backups separate from the installation.

## Remember HD or SD

Choose **HD** or **SD** in the game. If prompted, choose **Yes** once you can see the new display. **No** and a countdown timeout keep the earlier setting. The next launch uses the confirmed mode for this Windows user across worlds. The separate **Remember window size** option controls dimensions. Exclusive fullscreen reopens in the last confirmed windowed layout.

If HD fails, hold **S** while the game loads to recover in SD. The launcher stores the preference in `%LOCALAPPDATA%\LivingWorldLauncher\data\graphics-mode.txt`. You can select HD again after resolving a graphics problem.

## Updates and saves

- Select **Stable** for the ordinary game update channel. **Testing** is for eligible signed development builds.
- Leave the read token blank for public releases. Install only an independently trusted release signing key.
- The current updater verifies signatures, package hashes and the supported installed-file versions. It does not automatically apply arbitrary files from the repository's branches or replace the launcher itself.
- A full game package is tied to its matching download installer. Do not mix components produced by different installer builds.
- Launcher data is normally stored in `%LOCALAPPDATA%\LivingWorldLauncher\data`. Imported worlds can reside elsewhere. Keep a backup of your game and saves before changing versions.
- Delete world moves a managed world to recoverable trash. Unlink world removes the listing for an imported installation without deleting the original files.

## Troubleshooting

Keep the original files and saves if startup fails. Record both the launcher and game versions, the exact error and what you were doing. For a failed download, reopen **Single Player → Download from GitHub**. If shortcut creation fails, run `Run-Living-World.cmd` in the installed app folder. Use `Check-Living-World-Session.cmd` after exiting the game and review any logs locally before sharing.

The in-game Report Bug control can prepare a screenshot and a diagnostic summary. The selected files are saved locally, and the player finishes submission in the [public bug form](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml). A GitHub account is needed for submitting the issue. It is not needed for local single-player gameplay.
