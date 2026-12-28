# Quest patch (work in progress)

Playable versions of the quests that Living World V12.9 only marks as complete. Not released yet.

- `src/local/quests`: shared tools. `LwQuest` (stages, journal, rewards), `Hooks` (interactions placed in front of the
  game's own handlers), `Talk` (conversations written top to bottom), `World` (items, opponents, private areas).
- `src/local/quests/content`: one file per quest. `MountainDaughter.kt` is the pattern to follow.
- `src/local/quest/AutoCompletedQuest.java`: registers the playable quests first, then keeps the completion marker for the rest.
- `test`: a test-only player that plays each quest through the server's own packet handling. Never shipped.

All dialogue is newly written. Story, items, places, puzzle solutions and the order of dialogue choices follow the
original quests, so existing walkthroughs still apply. Characters that existed before the patch keep their access.

`mk.py base-server.jar compiled-classes out.jar` adds the classes to a server.jar. Licensed under the AGPL v3 like the server.
