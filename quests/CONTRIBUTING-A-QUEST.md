# Adding one quest

Read `src/local/quests/*.kt` and `content/MountainDaughter.kt` first, then `test/Harness.kt` and `test/Tests.kt`.

1. Research the quest's steps from public guides (the RuneScape wikis' quick guides list every numbered dialogue choice).
   Target the game as it was in late 2009 (revision 530), not later reworks.
2. Look up real ids. `tools/find.sh "name"` finds items, characters and scenery with their placements.
   `python3 tools/map.py x y z` draws an area. `python3 tools/reach.py z x,y x,y` says which tiles can walk to each other.
   `ref/vb.tsv` gives the varbit that switches scenery and characters between forms. Never guess an id.
3. Write `src/local/quests/content/<Name>.kt` as an `object` extending `LwQuest`, with quest points and button ids from the
   `register(...)` line in `AutoCompletedQuest.java`. Add it to `Catalogue.kt`.
4. Write `test/<Name>Test.kt` with an `object T<Name> : QuestTest(<Name>)` that plays the whole quest through clicks, and add it to `Tests.kt`.
   Include at least one relog part-way, one attempt to do a step too early, and the final rewards.
   `tele` may be used only for long ordinary travel. Quest routes, doors and obstacles must be walked and clicked.
5. Run `W=... ./t.sh <key>` until it passes.

Rules
- **Write all dialogue yourself.** Do not copy lines from the original game, wikis or transcripts. Keep each conversation's
  purpose, the facts and clues, and the number, order and meaning of its choices, so walkthroughs still work.
- Keep the original items, places, puzzle solutions, skill checks, fights and rewards (XP amounts, items, quest points).
- A handler returns `false` when the quest has nothing to say, so the game's existing behaviour still runs. Characters with
  other jobs (kings, shopkeepers, bankers) must keep working before, during and after the quest.
- Never lock a player out: a lost quest item must be obtainable again, a full pack must not lose anything, and leaving a fight or
  private area must be safe. Change progress together with the item exchange, before the last line of a conversation.
- Use `p.played(quest)` for "has this player really done it", and `p.questRepository.isComplete` for access requirements.
- Do not edit the shared files or other quests; if a shared tool is missing, put a private helper in your quest file and say so.
