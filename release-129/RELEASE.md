## Windows x64 · Launcher 0.2.9 · Game V12.9

**New players** can download [Living-World-Setup-0.2.9-x64.exe](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.9-game-12.9/Living-World-Setup-0.2.9-x64.exe). Run this one file. It includes Java 11 and downloads the signed game on first use. Stay online until setup finishes. You can play offline afterward.

**Existing players** should log out, quit and let the server save. Make an independent backup. On Launcher 0.2.8, open **Updates**, select **Stable** and choose **Update selected** if automatic updates are off. Reopen the desktop shortcut after the launcher update. On older versions, run the new EXE once. Imported folders need a manual update to a managed copy. Modified or private test builds may have different files. Keep those worlds intact and use their matching backups.

The Windows EXE has no Authenticode signature and may show an unknown publisher warning. Check the downloaded file with PowerShell.

```powershell
Get-FileHash -Algorithm SHA256 -LiteralPath .\Living-World-Setup-0.2.9-x64.exe
```

Expected SHA-256 is `8952402787f67cdec64718f29c5a148698ca1864c412ee568b6a46cf21ba6304`.

## What changed

- Client V4 R3 adds XP tracking and goals, a money pouch, interface scaling, camera controls, scrollable menus, improved banking and chat, and Taverley mapping. Use **F6** for the pouch, **F7** for XP and **F8** for preferences.
- Cognitive Bots 1.6 brings shared residents, social and trading behavior, and travel fixes. In your private world, enable **enable bots** and **i want to cheat** in World Settings, save and start the game. The latter enables administrator commands. Enter `::worldbots 50`, then `::worldbots` to check the saved target. The world cap and login schedules still apply.
- The launcher recognizes the new pair, remembers the correct update sequence across channels and supports the V4 display adapter. Stable upgrades from the public V12.8 release replace just the two game JARs. No intermediate patch or save conversion is required.

## Testing and recovery

The Windows setup backend was tested for installation and reinstallation on a separate profile. The launcher passed signed setup, update, rollback and recovery checks. The earlier paired game evaluation recorded 63 passes and four partial cases. The 100% and 150% Windows scaling checks, native 720p exclusive fullscreen, broader dungeon coverage and final comprehensive review remain incomplete. High populations can cause delays and bots may die on long trips to Taverley.

**Updates → Roll back** returns to pre-update progress and pauses that world. Use **Backups → Restore backup as world** to open later progress separately.

[Command guide](https://github.com/hocusyourpocus/2009Scape-Living-World/blob/main/docs/COMMANDS.md) · [Installation and recovery](https://github.com/hocusyourpocus/2009Scape-Living-World/blob/main/docs/INSTALLATION.md) · [Report a problem](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new/choose)

The additional assets support automatic updates and source access. The source companion covers the launcher, installer and Java runtime. GitHub's generated repository archives are for development.