# Living World Fast-Forward for Game 12.10

[Download the standalone Windows x64 EXE](https://github.com/hocusyourpocus/2009Scape-Living-World/raw/refs/heads/main/tools/Living-World-Fast-Forward.exe) · [How to use it](../../README.md#optional-world-fast-forward) · [Game 12.10](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.10)

This is an optional offline utility. The launcher does not run, install or update it. The application is unsigned. Microsoft Defender found no threats in the tested EXE on December 28, 2026. A scan cannot guarantee safety. Keep protection enabled and compare the SHA-256 before running.

```text
701fe1b1f8c2c0cb5cfbb1cd1ee8817251a2464199f49b5cce74cec7b0d3499e  Living-World-Fast-Forward.exe
```

## Compatibility and recovery

- Use Windows x64 with .NET Framework 4.8 and the Windows system libraries Chakra.dll and winsqlite3.dll. No separate PowerShell, Java or Node installation is needed to run the utility.
- Select an official 12.10 launcher world with standard cognitive and population features, a positive resident target and a clean shutdown. Custom servers, imported folders outside the launcher and private-server connections are unsupported.
- The application locks the launcher, server and economy files, checks the server hash and verifies a complete backup. Free disk space must cover the world plus the larger of 2 GiB or three times the database size. Long jumps may need more.
- All writes to the economy take place in a staging database. After integrity, progression, cash, stock and file comparisons pass, the application uses Windows file replacement and verifies both databases. It does not write to player character files or settle player offers.
- **Cancel** is available before the final replacement. Cancellation or a failed check can leave a partial working folder. Only a completed, verified run is a recovery point.
- Open the dated folder under `%USERPROFILE%\Living World Backups` for `Bot-Progress.html`, `All-Bots.csv`, the original `World` folder and `Restore.txt`. Keep these files private.
- Run `Undo-Fast-Forward.exe` from that folder before further play. Undo compares the current world files with the recorded hashes and checks the original database. It keeps the displaced database in a separate dated folder. A manual full restore will lose later progress.
- If the tool reports an interrupted save, start the world with the matching game version, close the game normally and wait for the server to finish. Never remove a database journal by hand.

## Simulation

The C# application embeds the session projection and HTML report. It reads the market, income and resident modules from the verified local server, using the code from the 12.10 optional tool as its starting point. It does not launch a batch file, invoke a shell for simulation, start the game or contact a network service.

Time advances in whole hours. Months are 30 days and years are 365 days. The maximum is 555,555 hours, subject to the existing world's remaining clock range. Sessions, training, contacts and trades are estimates. They do not replay every game tick. Player quests, player purchases, minigame rewards and goods that depend on live shopping are outside this model. The registered roster can be much larger than the online population.

## Rebuild and test

Use Windows x64, the .NET 8 SDK and Windows .NET Framework 4.8. From this folder, run the commands below in PowerShell. The build uses local framework assemblies and the SDK compiler. The test input must be a **small, cleanly closed 12.10 test world**, ideally created for testing. Substitute its folder path below.

```powershell
.\Build.ps1
Get-FileHash ..\Living-World-Fast-Forward.exe -Algorithm SHA256
.\Test.ps1 -World 'C:\TestWorld'
```

The tests read a few files from that world and operate on private copies under a new temporary directory. They print the location for inspection. Remove those copies when finished. The compiler, framework versions, resource bytes and line endings can affect the output hash. Two clean builds with SDK 8.0.428 on the test PC produced the same file.

## Windows verification on December 28, 2026

All 54 automated checks passed. They cover duration parsing, world selection, unsupported builds, launcher and file locks, journals, interrupted profile saves, invalid stock, cancellation, concurrent edits, character protection, open player offers, report output, changed backups, repeated runs and undo.

Separate checks of the compiled application used an isolated fresh world and an existing 12.10 test world. Counts are from those runs and will vary by save.

| Check | Fresh world | Large world |
| --- | ---: | ---: |
| Time advanced | 365 days | 24 hours |
| Residents before | 2 | 14,325 |
| Residents after | 5,477 | 14,325 |
| Workers after | 40 | 40 |
| Session segments | 801,810 | 11,029 |
| Item types with bot stock after | 76 | 77 |
| Original database restored byte for byte | Yes | Yes |

The server's own 12.10 save loader read both results. Independent checks covered exact clock changes, database integrity, report counts, finite rare stock and player offers. The 12.10 server also started on a copy of the year-end result, advanced the world and shut down cleanly. No player login or graphical gameplay was required.

The source and executable are distributed with the project under [AGPL-3.0](../../LICENSE). Game data, test saves and the server JAR are excluded.
