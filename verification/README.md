# Living World 0.2.8 revision 2 verification

The one-time publishing workflow has been retired. Only run the Windows tests on clean, disposable GitHub-hosted Windows runners. They install the game, create test worlds and operate desktop windows. They are unsuitable for a personal profile.

- [Upgrade and Java 11 acceptance](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969343501) includes two populated worlds, a full backup, desktop shortcut activation and signed update tests.
- [Published downloads and fresh Windows test](https://github.com/hocusyourpocus/2009Scape-Living-World/actions/runs/51969734455) verifies the public build. No account credentials or player saves are used.
- The matching launcher tests, packaging helpers and source are in the Sources ZIP on [the tagged release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8).

Run the Python download checker from an empty scratch folder. The upgrade harness uses an authenticated clean base from the three base assets in the installer's download directory. The fresh test uses only the publicly downloadable installer.

```powershell
pwsh -File .\Check-Windows-0.2.8-r2.ps1 -SetupSha256 4b23a1f06292521abbaa77bcddbf1617767671c7304f3a3b9f526fc1d001f50a -JarSha256 89ed78c983271388480edaef000f4e7fb0f1be44f8b519ac15ce1fbef3609f55 -Fresh
```
