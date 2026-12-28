# Installing Living World

[Main project](https://github.com/hocusyourpocus/2009Scape-Living-World) · [GitHub Releases](https://github.com/hocusyourpocus/2009Scape-Living-World/releases) · [Technical support and bugs](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing)

## Install on a new Windows x64 PC

1. Download [Living-World-Setup-0.2.11-x64.exe](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Setup-0.2.11-x64.exe). This single file includes the launcher and its private Java 11 runtime. You can leave the other [release files](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) on GitHub.
2. Verify the installer hash before running the EXE. Windows may show an unknown publisher warning because the installer is unsigned.
3. Double-click the EXE. Confirm setup and let the launcher open. Leave the internet connected for the first game download. This creates a V12.9 world with Client V4 R3, then updates it to 12.13. The launcher checks the signature and SHA-256 of every download. You can play offline afterward.
4. On the **Play** screen, choose **Play**. The first start takes the longest. The launcher window closes when the game window opens. Log out and choose **Quit** to save and stop the local server.

### Check the installer

Open PowerShell in the download folder and run the following command.

    Get-FileHash -Algorithm SHA256 -LiteralPath .\Living-World-Setup-0.2.11-x64.exe

The expected SHA-256 for this version is `bf7051358567876a937bb66d0d94bde144af4af9081ea0d70858d5e4a8bc595b`. If it differs, discard the download and fetch a fresh copy from the release page.

Your antivirus may flag the EXE even when the hash matches. The [12.13 release notes](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13) list the scan results for this installer. We believe the detections are false positives. [Read why](VIRUS-SCANS.md#why-we-believe-these-are-false-positives) for the similar 0.2.9 installer before you decide whether to run it.

## Update from the launcher

You don't need to download anything from GitHub. Launcher 0.2.8 or later updates itself and your world.

1. Log out in the game, choose **Quit** and wait for the local server to finish saving.
2. Keep a separate backup of your world on another drive if you can. The launcher also keeps its own copy from before the update.
3. Open Living World from the desktop shortcut while online. With the default settings, the update starts by itself. Large worlds take longer, because the launcher copies and checks the whole world. Leave the window open until **What's new** appears.
4. If nothing happens, open **Updates** in the old launcher, or **Settings → This PC → Updates** in 0.2.11. Check that the channel is **Stable**, then choose **Update selected** for the world and **Update launcher** for the launcher.
5. Close the launcher and open it again from the desktop shortcut. For this release the launcher is **0.2.11** and your world is **12.13**. The new launcher has four sections: Play, Worlds, Settings and Help. See [where things moved](#where-things-moved).

Characters, items, orders and settings are kept. To go back, use **Help → Undo the last update → Go back**. See [Updates and saves](#updates-and-saves) for what happens to newer progress.

| If you see | What to do |
| --- | --- |
| **Updates paused** | Choose **Resume updates**, then **Update selected**. A world is paused after a rollback or a restore. |
| **Imported world, manual updates only** | Choose **Update selected** and confirm the managed copy. Your original folder stays as it is. |
| **This update requires a different installed server.jar** or **client.jar** | The game files were changed or aren't a published version. Nothing was updated. Keep the world and its backup. |
| **Free more disk space** | The update needs room for a second full copy of the world. Free some space and try again. |
| **Local port is in use** | A game server is still running. Close the game, wait for it to finish saving and try again. |
| **Launcher update skipped**, or the old launcher still opens | Run the [0.2.11 installer](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Setup-0.2.11-x64.exe) once. Your worlds stay in place. |

### Other starting points

| Starting point | What to do |
| --- | --- |
| V12.8 world | Follow the steps above. The launcher installs every update up to 12.13 together. |
| Launcher 0.2.7 or earlier | Run the [0.2.11 installer](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Setup-0.2.11-x64.exe) once. Select your existing world and check **Settings → This PC → Updates**. |
| Existing Testing clone | Keep the Testing channel selected for that clone. Testing 1 updates to Testing 2. A V12.8 Testing copy can take both signed steps. |
| Private patches, mods or unknown files | The updater checks both installed JARs. If it declines a build, leave the original alone. Preserve a complete backup and use a separate supported copy. Avoid mixing individual JARs or overwriting played saves. |

The EXE installs the launcher alongside prior versions. Existing registrations skip the fresh game download. The Stable game update starts from the published V12.8 pair with Client V3 and installs both new JARs in one managed copy. Manual V4 or 1.4/1.5/1.6 patch steps are unnecessary.

For launcher recovery, close all sessions and open the prior version’s installed `Run-Living-World.cmd`. For game rollback and save recovery, see [Updates and saves](#updates-and-saves).

## Where things moved

Launcher 0.2.11 has four sections. Everything from the earlier launcher is still there.

| Before | Now |
| --- | --- |
| Single Player, Start game | Play |
| Multiplayer, Backups, world list | Worlds |
| World Settings | Settings → This world |
| Client Settings, Mods & Plugins | Settings → Game window |
| Launcher Settings, Updates | Settings → This PC |
| Diagnostics, Screenshots, Roll back | Help |

## Set the population

1. With the game stopped, select your private world on **Worlds**, then open **Settings → This world**. Turn on **Residents**. For an ordinary local character, also turn on **Admin commands**. This grants access to other administrator commands, so use it only in a private offline world.
2. Set **Adventure bot limit** at least as high as the count you want. New worlds default to 100. The change saves by itself. Start the game.
3. Type `::worldbots 50` in chat and press **Enter**. Replace 50 with your target. After the world finishes loading, use `::worldbots` to see the saved target and the current count.

The command accepts 0–1800. The launcher cap accepts 0–500. The lower limit applies. Minigame participants count toward the same population. Schedules affect arrivals, and lowering the target lets current sessions finish. Use `::worldbots 0` to stop new arrivals. You can turn **Admin commands** back off after the change saves.

Large worlds need more memory than the default. Check [Memory and population limits](MEMORY-AND-POPULATION.md) before you fast-forward or open a world with more than about 11,000 residents.

See [In-game commands](COMMANDS.md) for examples, aliases and required permissions.

## Remember HD or SD

Choose **HD** or **SD** in the game. If prompted, choose **Yes** once you can see the new display. **No** and a countdown timeout keep the earlier setting. The next launch uses the confirmed mode for this Windows user across worlds. The separate **Remember window size** option controls dimensions. Exclusive fullscreen reopens in the last confirmed windowed layout.

If HD fails, hold **S** while the game loads to recover in SD. The launcher stores the preference in `%LOCALAPPDATA%\LivingWorldLauncher\data\graphics-mode.txt`. You can select HD again after resolving a graphics problem.

## Updates and saves

The default is **Stable**. At startup the launcher checks for signed launcher releases and game updates for the selected managed world. Before play it checks again if that world has not been checked in five minutes. If GitHub is unavailable, play continues with the installed files. Use **Skip download** to stop a slow network check.

- **Settings → This PC → Updates → Check only** previews available game changes. **Update selected** installs compatible changes now. **What's new** shows the latest installed notes.
- Update settings save as you change them. Choose **Advanced** for the game channel, **All managed worlds** and **Quick rollbacks**. Each world is verified independently. Choose **Pause updates** to keep a world on its version.
- Imported folders are excluded from automatic and batch updates. **Update selected** can create a managed copy after confirmation. The original remains in place.
- For experimental updates, choose **Advanced**, set **Game channel** to **Testing** and choose **Clone for Testing**. Keep playing your regular world on Stable. Each channel skips worlds assigned to the other.
- The launcher downloads a complete compatible chain of signed changes, checks disk space and builds a separate copy. Before switching it verifies the original and every file in the copy, including player and economy files. Unsupported save conversions and unexpected installed file versions stop that world's update.
- **Go back** returns to the previous version and its saved progress. It pauses updates and keeps newer progress separately. Choose **Worlds → Restore a backup** to recover that progress. Restored worlds start paused. Save files from different points in time are never merged.
- The default quick rollback history is three versions, adjustable from one to twenty. Older copies move to Backups and still consume disk space. Keep an independent backup on another drive.
- Compatible launcher updates install side by side. Reopen the desktop shortcut to use the new version. Java upgrades or a new signing key may require a later installer.
- A full game package is tied to its matching download installer. Do not mix components produced by different installer builds.
- Launcher data is normally stored in `%LOCALAPPDATA%\LivingWorldLauncher\data`. Imported worlds can reside elsewhere. Keep a backup of your game and saves before changing versions.
- Delete world moves a managed world to recoverable trash. Unlink world removes the listing for an imported installation without deleting the original files.

## Troubleshooting

Keep the original files and saves if startup fails. Record both the launcher and game versions, the exact error and what you were doing. For a failed download, open **Worlds → Add a world → Download from GitHub**. If shortcut creation fails, run `Run-Living-World.cmd` in the installed app folder. Use `Check-Living-World-Session.cmd` after exiting the game and review any logs locally before sharing.

The in-game Report Bug control can prepare a screenshot and a diagnostic summary. The selected files are saved locally, and the player finishes submission in the [public bug form](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new?template=01-bug.yml). A GitHub account is needed for submitting the issue. It is not needed for local single-player gameplay.
