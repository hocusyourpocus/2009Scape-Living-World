# Whole-dungeon maps for the 12.10 client

Status: test build, not released. The base is the 12.9/12.10 `client.jar` (SHA-256 `a5cd7ebc...`).

The game cache holds one world map, the surface. Since 12.9 the client has drawn the 104 by 104 loaded tiles elsewhere. This change bundles a chart of every map square outside the surface map (`rt4/v4-dungeons.bin`, about 0.27 MB) and shows the whole connected area around the player.

- `source/client/src/rt4/V4Dungeons.java` reads the chart and finds the connected area.
- `source/client/src/rt4/V4Map.java` uses it in place of the loaded tiles. Taverley keeps its own chart. Surface, upper floors above ground and instances are unchanged.
- `DungeonAtlasBuild.java` makes the chart from the game cache. It stores colours, wall outlines and ladder landings. It stores no cache archives or keys.
- The Surface button shows the nearest known exit. Landings come from the server's ladder table, or from its ordinary ladder rule (same tile 6400 south, else a ladder or trapdoor within five tiles). Other entrances get a marker but no Surface button.
- If the chart is missing or damaged, the client falls back to the loaded tiles.

Build and check: `Build.sh JAVA_11_HOME BASE_CLIENT_JAR GAME_ROOT NEW_OUTPUT_FOLDER`

Known limits: areas have no names; markers show an object from the game files even if a quest hides it; parts joined only by a ladder or a wide gap are separate maps; one square (59, 155) is unreadable and 17 have no wall outlines.
