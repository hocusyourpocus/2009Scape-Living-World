# Technical notes for this correction

Use the installer at the top level of the ZIP to play. These files are for review and offline regression testing in a separate work area. Keep the installation package unchanged.

## Routes

The installed server loads the movement helper through its existing Java 11 script engine. `StudyWalk16.java` constructs a bounded index of surface tiles and walls. It reads areas incrementally, checks a small number of active areas for changes each tick, and limits route searches. An occupied resource can be approached from an adjacent open tile. Index data, parent pointers and per-trip plans remain in memory. The travel helper does not write to the world, move a character or complete a trip.

`walk.js` connects the index to the existing training system. It filters known destinations and intermediate stops, requests short paths and submits only successful paths whose endpoints match the request. If the scheduler has no work budget available, it waits. Invalidated paths can be replanned. Ordinary interactions, native collision checks, quest checks, risk exclusions and existing arrival checks still apply. The original walker is available outside covered ground. When destinations are repeatedly unavailable in one area, the resident can spend a short interval on the existing local work or exploration routines. Supply requests and social commitments take priority.

The Lumbridge restock detour uses the existing bank waypoint and return handlers. It follows the northern road to the bank at (3381,3269,0). There is no teleport, toll exemption, item grant, eligibility override or change to the ownership limit.

For a replay, work in a copy of the Routes directory with a full JDK 11 on PATH. Set the PowerShell variable `$game` to an absolute path to a disposable game copy containing the installed server and cache. Run these lines from that copied directory.

```powershell
$cp = ".;$game\server.jar"
javac -proc:none -encoding UTF-8 -cp $cp GridTest.java TravelChecks.java BankWalk.java BankReplay.java TaverleyWalk.java
java -Xmx1800m -cp $cp TravelChecks $game
java -Xmx1800m -cp $cp BankWalk $game
java -Xmx1800m -cp $cp BankReplay $game
java -Xmx1800m -cp $cp TaverleyWalk $game
```

Those commands use the installed movement classes. Do not put local replacement classes on the classpath. BankWalk derives the road from the cache and tests its waypoints in both directions. BankReplay reads the exact destination list, transitions and follower functions from the installed script. It uses a stand-in actor, clock and budget while the game pathfinder validates the movements. TravelChecks counts warm-up iterations, so the total assertion count can vary with CPU time. Its six trips and 131 validated waypoints are the fixed comparison.

## Pouch

`Purse16.java` keeps the fresh server balance visible while requesting a new one-use identifier after a transfer. A matching refresh preserves the result. Changed balances, edits, lockout, timeout, logout and identity changes invalidate stale state. The server decides whether to accept a transfer. A click during a refresh may require another review. Check the balance and inventory before retrying.

Run the focused checks in a writable copy of the Pouch directory with Python 3 and JDK 11. Pass the paths to the installed client, the installed server and the JDK bin folder.

```powershell
python -B CheckPurse.py "$game\client.jar" "$game\server.jar" "$env:JAVA_HOME\bin"
```

The optional fourth argument is the uncorrected combined laboratory client for reproducing the disappearing message.

## Build provenance

The two developer comparison scripts require the earlier combined R3 and 1.6 laboratory artifacts. BuildPurse.py takes that client and a JDK 11 bin directory and generates a test client in its working folder. BuildScript.py takes that server and a new output filename and reconstructs the edited script. The pouch manifest records the intermediate development archive. Installer compression can change whole-archive hashes. Catalog.json and the two patch manifests identify the ordered contents of the installed pair.

The package includes source for the corrections and focused tests. The existing game, cache, unrelated original sources, personal saves and launcher are separate. The patch contains only the upgrade data required for the specified R3 and 1.4 input.
