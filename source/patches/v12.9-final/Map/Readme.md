# Client V4 world map repair

V4Map.java contains the full replacement for rt4.V4Map. V4Map.diff shows the changes from the original V4 R3 source. The unmodified source first reproduced all four installed map class files exactly with Java 11. Only rt4/V4Map.class differs in the repaired client. MapBuild.json records the two archives and their ordered catalogs.

## Reproduce the development build

Use the integrated V4 and 1.6 input identified by baseClient in MapBuild.json and an empty working copy of this source folder. Keep the original JAR elsewhere. From the working copy, run the following with Java 11 and Python 3.

```powershell
javac -J-XX:ActiveProcessorCount=1 -J-Xmx128m -encoding UTF-8 -proc:none -cp prior-client.jar -d compiled V4Map.java
python -B -S BuildMap.py prior-client.jar repaired-client.jar
```

Choose unused filenames and compare the class and ordered catalog hashes. ZIP compression or timestamp metadata can change an archive digest. The builder checks order and fails unless the only changed entry is the map class. It needs no network, source cache, game launch or live character.

## Behavior

The native surface and the installed Taverley atlas retain their controls. Static local maps read current terrain, keep overlapping explored tiles within the existing bounds, and inspect visible or previously seen floors. Centre and right-click return to the player's current position. A visible exit with a confirmed distant landing on the loaded native map offers Surface and Return. The preview centres on that exit's recorded landing and keeps the player's normal surface camera unchanged. A merged historical marker outside the current scene cannot enable it. Instances show only the active room and current floor.

Ladders can occupy normal scenery, walls, wall decorations or ground decorations. The local scene now reads all four object slots and observes in-place object changes. A registered ladder over an opening may receive a marker when its scene object is present and adjacent visible floor geometry exists. Its empty tile stays empty. Unreadable regions, access rights and walking collision remain separate from map rendering. No travel command, marker feed, save data or setting key was added.
