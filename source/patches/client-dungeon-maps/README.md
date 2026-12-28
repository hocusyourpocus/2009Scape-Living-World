# Whole-dungeon maps for the 12.11 client

Status: test build, not released. The base is the `client.jar` shared by 12.9, 12.10 and 12.11 (SHA-256 `a5cd7ebc...`).

The game cache holds one world map, the surface. Since 12.9 the client has drawn the 104 by 104 loaded tiles elsewhere. This change bundles a chart of every map square outside the surface map (`rt4/v4-dungeons.bin`, about 0.27 MB) and shows the whole connected area around the player.

- `source/client/src/rt4/V4Dungeons.java` reads the chart and finds the connected area.
- `source/client/src/rt4/V4Map.java` uses it in place of the loaded tiles. Taverley keeps its own chart. Surface, upper floors above ground and instances are unchanged.
- `DungeonAtlasBuild.java` makes the chart from the game cache plus `exits.txt` and `names.txt`. It stores colours, wall outlines, ways out and names. It stores no cache archives or keys.
- `exits.txt` lists 191 ways out. Each was used once on a disposable 12.11 server through the real object-click packet, and the line records where it led. `probe/exits.js` is the test script. An object that did not lead to the surface in that test gets a marker but no Surface button.
- `names.txt` holds 90 points for 55 places, each with its evidence: a tested way out, or a creature that lives there. The title shows the nearest point inside the same area, so connected places such as Edgeville Dungeon and Varrock Sewers each keep their name.
- If the chart is missing or damaged, the client falls back to the loaded tiles.

Build and check: `Build.sh JAVA_11_HOME BASE_CLIENT_JAR GAME_ROOT NEW_OUTPUT_FOLDER`

Known limits: places not in `names.txt` are titled "Dungeon map" or "Area map"; places reached by rope, boat or conversation, such as the mole lair, have no Surface button; markers show an object from the game files even if a quest hides it; parts joined only by a ladder or a wide gap are separate maps; one square (59, 155) is unreadable and 17 have no wall outlines.

Windows play-test: compile `windows/WinCheck.java` against the new client into `windows/tool`, put `client.jar` and a finished `maptester.json` beside `Run.ps1`, then `Run.ps1 TEST_WORLD JAVA_11_HOME`. It works on a copy.

Two builds are not byte-identical: the client picks a slightly random brightness at start, so some chart colours shift by one step (8 of 255). Shapes, names and ways out are the same. Ship the exact `client.jar` that was tested.
