# 18 playable quests for the combined release

Mountain Daughter, Spirits of the Elid, Olaf's Quest, Devious Minds, Throne of Miscellania, Shades of Mort'ton,
Horror from the Deep, Haunted Mine, In Search of the Myreque, Elemental Workshop II, Garden of Tranquillity,
Death to the Dorgeshuun, Ghosts Ahoy, Myths of the White Lands, Tai Bwo Wannai Trio, Wanted!, Between a Rock, Troll Romance.

## Applying
`python3 add-quests.py in.jar out.jar` (quest-classes.zip beside it). Run it last.
It adds 775 classes under `local/quests/` and replaces `local/quest/AutoCompletedQuest.class`. Nothing else changes.
It stops if that class is not V12.9's, if the quests are already there, or if the zip is not the tested one.

| | sha256 |
|---|---|
| input (combined server.jar) | e0bbde4fb22cd380bf87f901201d3125cce5fc125944079f57f19a20022fff81 |
| output | a700266107a3e4b2750a8b3d44df237b3ac5dadd3a512694eef678c67e857467 |
| quest-classes.zip | b3ae368b65d4384c598b1034c7d5c08526f3a05380ddb210dbe6a2308ed845c9 |

The output hash may differ with another Python/zlib; the contents will not. A later input jar gives a new hash.

## What players see
- Characters from before the update: all 78 quests stay complete, with the same points and access. They can still play the 18.
- New characters: these 18 start unfinished and must be played. The other 60 stay automatically complete.
- Bots: every quest stays complete.

## Tests
Simulated players sending real client packets to the real server, on disposable copies of the combined build:
- All 18 quests played start to finish, each with a save and reload. Wanted! failed twice and Between a Rock once because a
  wandering NPC was out of reach of the test's click. The test now clicks again, as a player would. Both then passed.
- Upgrade and rollback: V12.9, this build, V12.9, this build, with an established and a new character.
- A 100 second start of the real server with and without the quests: same messages, no new errors. No bot activity was
  recorded in either run, so this does not test busy bots.

Not tested: the graphical client, a long run with active bots, and the 18 quests played by an established character
from start to finish (only starting, finishing and saving were checked for those).

## Saves
New fields: quest list entries 20000 and up (played stage), 29999 (marks new or established), and attributes `/save:lwq:<quest>:<name>`.
Going back to V12.9: the character loads and sees all 78 as complete. Progress is kept in the attributes and returns after updating again.
Items and experience earned in the quests stay with the character.
