# Installing Living World

[Main project](https://github.com/hocusyourpocus/2009Scape-Living-World) · [GitHub Releases](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Technical support and bugs](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing)

## Install on a new Windows x64 PC

1. Download [Living-World-Setup-0.2.8-r2-x64.exe](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.8-r2-game-12.8/Living-World-Setup-0.2.8-r2-x64.exe). This single file includes the launcher and its private Java 11 runtime. You can leave the other [release files](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8) on GitHub.
2. Verify the installer hash before running the EXE. Windows may show an unknown publisher warning because the installer is unsigned.
3. Double-click the EXE. Confirm setup and let the launcher open. Leave the internet connected for the first game download. The launcher checks the signature and SHA-256 before creating a world. You can play offline afterward.
4. Select **Single Player → Start game**. The local server can take several minutes to start. The launcher window closes when the game window opens. Log out and choose **Quit** to save and stop the local server.

### Check the installer

Open PowerShell in the download folder and run the following command.

    Get-FileHash -Algorithm SHA256 -LiteralPath .\Living-World-Setup-0.2.8-r2-x64.exe

The expected SHA-256 for this version is `4b23a1f06292521abbaa77bcddbf1617767671c7304f3a3b9f526fc1d001f50a`. If it differs, discard the download and fetch a fresh copy from the release page.

## Upgrade an existing launcher

Run revision 2 once if you have 0.2.7 or the first 0.2.8 installer. Both 0.2.8 builds share a version number, so the initial build will not automatically replace itself with this correction. Revision 2 prevents a false error after a successful Windows shortcut switch. Log out, quit and wait for the local server to stop. Back up your worlds, run the new EXE and open the updated shortcut. Existing registered worlds keep their game files, saves and settings. If a compatible game is detected on a fresh profile, you can import it or create a new world. To roll back the launcher, use the previous version’s installed Run-Living-World.cmd after closing all sessions. Keep your backups separate from the installation.

## Remember HD or SD

Choose **HD** or **SD** in the game. If prompted, choose **Yes** once you can see the new display. **No** and a countdown timeout keep the earlier setting. The next launch uses the confirmed mode for this Windows user across worlds. The separate **Remember window size** option controls dimensions. Exclusive fullscreen reopens in the last confirmed windowed layout.

If HD fails, hold **S** while the game loads to recover in SD. The launcher stores the preference in `%LOCALAPPDATA%\LivingWorldLauncher\data\graphics-mode.txt`. You can select HD again after resolving a graphics problem.

## Updates and saves

The default is **Stable**. At startup the launcher checks for signed launcher releases and game updates for the selected managed world. Before play it checks again if that world has not been checked in five minutes. If GitHub is unavailable, play continues with the installed files. Use **Skip download** to stop a slow network check.

- **Updates → Check only** previews available game changes. **Update selected** installs compatible changes now. **What's new** shows the latest installed notes.
- Save update settings after changing a checkbox or channel. Include all managed worlds if you want them checked together. Each world is verified independently. Pause a particular world to keep its version.
- Imported folders are excluded from automatic and batch updates. **Update selected** can create a managed copy after confirmation. The original remains in place.
- For experimental updates, save the **Testing** channel and choose **Clone for Testing**. Keep playing your regular world on Stable. Each channel skips worlds assigned to the other.
- The launcher downloads a complete compatible chain of signed changes, checks disk space and builds a separate copy. Before switching it verifies the original and every file in the copy, including player and economy files. Unsupported save conversions and unexpected installed file versions stop that world's update.
- **Roll back** returns to the previous version and its saved progress. It pauses updates and keeps newer progress separately. Choose **Backups → Restore backup as world** to recover that progress. Restored worlds start paused. Save files from different points in time are never merged.
- The default quick rollback history is three versions, adjustable from one to twenty. Older copies move to Backups and still consume disk space. Keep an independent backup on another drive.
- Compatible launcher updates install side by side. Reopen the desktop shortcut to use the new version. Java upgrades or a new signing key may require a later installer.
- A full game package is tied to its matching download installer. Do not mix components produced by different installer builds.
- Launcher data is normally stored in `%LOCALAPPDATA%\LivingWorldLauncher\data`. Imported worlds can reside elsewhere. Keep a backup of your game and saves before changing versions.
- Delete world moves a managed world to recoverable trash. Unlink world removes the listing for an imported installation without deleting the original files.

## Troubleshooting

Keep the original files and saves if startup fails. Record both the launcher and game versions, the exact error and what you were doing. For a failed download, reopen **Single Player → Download from GitHub**. If shortcut creation fails, run `Run-Living-World.cmd` in the installed app folder. Use `Check-Living-World-Session.cmd` after exiting the game and review any logs locally before sharing.

The in-game Report Bug control can prepare a screenshot and a diagnostic summary. The selected files are saved locally, and the player finishes submission in the [public bug form](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml). A GitHub account is needed for submitting the issue. It is not needed for local single-player gameplay.
