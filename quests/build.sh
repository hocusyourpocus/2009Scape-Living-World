#!/bin/bash
# Builds build/server.jar (patched), build/fast.jar (short ticks, test only) and out-test.
cd /home/user/w/quests; J=/home/user/w/jdk/lib/jvm/bin
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
rm -rf out out-test; mkdir -p out out-test
./kc.sh out "" $(find src -name '*.kt') src/local/quest/AutoCompletedQuest.java 2>&1 | head -40; [ ${PIPESTATUS[0]} = 0 ] || exit 1
$J/javac -nowarn --release 11 -cp /home/user/w/game/server.jar:out -d out src/local/quest/AutoCompletedQuest.java 2>&1 | grep -v "^Note\|^warning"; [ ${PIPESTATUS[0]} = 0 ] || exit 1
python3 mk.py /home/user/w/game/server.jar out build/server.jar ${MS:-3} build/fast.jar
[ "$1" = notest ] || ./kc.sh out-test ":out" $(find test -name '*.kt') || exit 1
echo built
