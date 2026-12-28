# Add-on: 7 more playable quests for Game 12.10 (test build, not released)

Icthlarin's Little Helper, A Tail of Two Cats, Meeting History, Eadgar's Ruse, Fairytale I, The Feud, Shadow of the Storm.

| | SHA-256 |
|---|---|
| input: published 12.10 `server.jar` | bedd1d9a68e221811314a80c0cdf31a8e24aa270bf0573eb3040bbc12390a442 |
| `addon-classes.zip` | 2291a6474e0148b0b168511b8793a609a112aa7e0537cfb8ad30f3cea77031f9 |
| output: test `server.jar` | e1c9a7e8379b5a796daf4ae7d34ad55dce929e6c1a58e06b057d542c532da168 |

`python3 make-addon.py add 12.10-server.jar out.jar` rebuilds the output. Another Python or zlib may give another output hash with the same contents.
It adds 381 classes and replaces 5: `Catalogue`, `Legacy`, `LwQuest`, `QuestPatch` and `WorldKt` in `local/quests/`. The first 18 quests' own classes are unchanged.

## What players see
- Characters from before 12.10, and characters made on 12.10: the 7 stay complete, with the same points and access. They can still be played.
- Characters made with the add-on: the 7 start unfinished. The other 53 missing quests stay automatically complete.
- Bots: every quest stays complete.

## Tests (simulated players sending real client packets to the real server, on disposable copies)
- All 25 quests start to finish as a new character and as an established one, and the 7 again as a character made on 12.10.
- A route search was added for the villagers in The Feud after one run found a lured villager stuck. It passed every run since.
- Between a Rock stopped on a walk in two runs because the test did not click again. It now does, and passed three times.
- 12.9, 12.10, add-on, 12.10, add-on with three characters: points, access and progress were right at every step.
- A 100 second start of 12.10 and of the add-on: same messages, no new errors.

Not tested: the graphical client, people playing, Windows, and a long run with busy bots.
One run logged a save error in the base game's own code (`PlayerSaver` reading `varpMap` while it changed). It is not caused by the quests.

## Saves
New: quest list entry 29998 (marks characters made after the 7 became playable). Everything else is as in 12.10.

## Licence
AGPL, as 2009Scape. Sources are in `quest-sources.tgz`.
