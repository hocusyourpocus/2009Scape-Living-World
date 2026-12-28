# Living World Fast-Forward for Game 12.12

**Playing 12.13?** This EXE refuses 12.13 worlds. Use [Living-World-Fast-Forward-12.13.cmd](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-game-12.13/Living-World-Fast-Forward-12.13.cmd) instead.

[Download the standalone Windows x64 EXE](https://github.com/hocusyourpocus/2009Scape-Living-World/raw/refs/heads/main/tools/Living-World-Fast-Forward.exe) · [How to use it](../../README.md#optional-world-fast-forward) · [Game 12.12](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.12)

This is an optional offline utility. The launcher does not run, install or update it. The application is unsigned. Microsoft Defender found no threats in the tested EXE on December 28, 2026. On VirusTotal, [2 of 69 engines flagged it](../../docs/VIRUS-SCANS.md#fast-forward-exe-for-1212), including Microsoft. We believe these are false positives. A scan cannot guarantee safety. Keep protection enabled and compare the SHA-256 before running.

```text
210cfed8ecf8a06bb596da81d99de83c55f2e50a45ddedef27f08747b95df8ce  Living-World-Fast-Forward.exe
```

## Compatibility and recovery

- Use Windows x64 with .NET Framework 4.8 and the Windows system libraries Chakra.dll and winsqlite3.dll. No separate PowerShell, Java or Node installation is needed to run the utility.
- Select an official 12.12 launcher world with standard cognitive and population features, a positive resident target and a clean shutdown. Custom servers, imported folders outside the launcher and private-server connections are unsupported.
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

Use Windows x64, the .NET 8 SDK and Windows .NET Framework 4.8. From this folder, run the commands below in PowerShell. The build uses local framework assemblies and the SDK compiler. The test input must be a **small, cleanly closed 12.12 test world**, ideally created for testing. Substitute its folder path below.

```powershell
.\Build.ps1
Get-FileHash ..\Living-World-Fast-Forward.exe -Algorithm SHA256
.\Test.ps1 -World 'C:\TestWorld'
```

The tests read a few files from that world and operate on private copies under a new temporary directory. They print the location for inspection. Remove those copies when finished. The compiler, framework versions, resource bytes and line endings can affect the output hash. Two clean builds with SDK 8.0.428 on the test PC produced the same file.

## Verification on December 28, 2026

**On Windows, with this EXE.** All 58 automated checks passed on a small 12.12 world. They cover duration parsing, world selection, refusal of 12.9, 12.10 and 12.11 worlds, launcher and file locks, journals, interrupted saves in both formats, invalid stock, cancellation, concurrent edits, character protection, open player offers, report output, changed backups, repeated runs and undo.

A 24-hour run on a copy of a large 12.12 world took 1 minute 16 seconds and verified 14,325 residents and 40 workers. Undo restored the original database byte for byte. Peak memory was about 2 GB. That copy had an interrupted save, which the tool correctly refused. The save was merged offline before the run. The 12.12 server has not opened this large result.

**With the 12.12 server, on Linux.** The same simulation code ran in Node on a new 12.12 world with 915 residents.

| Time advanced | Residents after | Item types in stock | 12.12 server reopened, ran and saved it |
| --- | ---: | ---: | --- |
| 6 hours | 915 | 73 | Not run |
| 1 day | 930 | 79 | Not run |
| 30 days | 1,365 | 90 | Yes |
| 365 days | 6,390 | 89 | Yes |

No player login or graphical gameplay was tested on an advanced world.

The source and executable are distributed with the project under [AGPL-3.0](../../LICENSE). Game data, test saves and the server JAR are excluded.
