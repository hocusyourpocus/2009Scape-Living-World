#!/bin/bash
# Writes id tables from the game cache to $W/ref: items, npcs, scenery, placements, varbits, walk map.
W=${W:-$HOME/lwq}; H=$(cd "$(dirname "$0")" && pwd); J=$W/jdk/bin; mkdir -p "$W/ref/c"; cd "$W/ref"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
$J/javac -nowarn -cp "$W/game/server.jar" -d c "$H"/tools/*.java && for c in D DV IT; do $J/java -cp "$W/game/server.jar:c" $c "$W/game/data" ; done
W=$W "$H/build.sh" && W=$W LIM=170 MEM=6g "$H/run.sh" "" -Dlwq.dump=1 && cp "$W/runs/latest/clip.bin" "$W/ref/clip.bin"; ls -la "$W/ref"
