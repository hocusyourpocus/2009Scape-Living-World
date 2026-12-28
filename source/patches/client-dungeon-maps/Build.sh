#!/bin/bash
# Build and check the client with whole-dungeon maps. Needs Java 11 and Python 3.
# Usage: Build.sh JAVA_HOME BASE_CLIENT_JAR GAME_ROOT EMPTY_OUTPUT_DIR
# GAME_ROOT is a disposable game folder with data/ and server.jar. It is only read.
set -e
J=$(cd "$1" && pwd); base=$(realpath "$2"); game=$(realpath "$3"); out=$(realpath -m "$4")
here=$(cd "$(dirname "$0")" && pwd); src=$(cd "$here/../../client/src/rt4" && pwd); t=$(cd "$here/../client-server-v4-r3/maps" && pwd)
[ -e "$out" ] && { echo "Output exists: $out"; exit 1; }
mkdir -p "$out/new" "$out/tool" "$out/older" "$out/game"
java() { "$J/bin/java" -Djava.awt.headless=true "$@"; }
javac() { "$J/bin/javac" -encoding UTF-8 -proc:none -nowarn "$@"; }
javac -cp "$base" -d "$out/new" "$src/V4Map.java" "$src/V4Dungeons.java"
python3 "$here/pack.py" "$base" "$out/new" "" "$out/game/client.jar"
ln -s "$game/data" "$out/game/data"; ln -s "$game/server.jar" "$out/game/server.jar"
cp="$out/game/client.jar:$game/server.jar:$out/tool"
javac -cp "$cp" -d "$out/tool" "$here"/*.java "$here"/tests/*.java "$t"/installer/V4AtlasBuild.java "$t"/tests/{CandidateScenes,CandidateMapSweep,RunMapTests,MapTest,NativeCoverage,MapAudit}.java
cd "$out"
java -cp "$cp" rt4.DungeonAtlasBuild "$out/game" "$out/v4-dungeons.bin" "$here"
# The older map checks use made-up terrain, so they run without the new chart.
javac -cp "$cp" -d "$out/older" "$t/tests/stubs/rt4/V4.java"
java -cp "$out/older:$cp" RunMapTests "$out/game" | tail -1
python3 "$here/pack.py" "$base" "$out/new" "$out/v4-dungeons.bin" "$out/client.jar"
rm "$out/game/client.jar"; ln -s "$out/client.jar" "$out/game/client.jar"
java -cp "$out/client.jar:$game/server.jar:$out/tool" rt4.DungeonTest "$out/game"
sha256sum "$out/client.jar"
