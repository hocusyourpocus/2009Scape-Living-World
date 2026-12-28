#!/bin/bash
# Builds $W/build/server.jar (patched), $W/build/fast.jar (short ticks, test only) and the test classes.
W=${W:-$HOME/lwq}; H=$(cd "$(dirname "$0")" && pwd); J=$W/jdk/bin; export W
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
O=$(mktemp -d "$W/cls-XXXXXX"); mkdir -p "$O/main" "$O/test" "$W/build"
"$H/kc.sh" "$O/main" "" $(find "$H/src" -name '*.kt') "$H/src/local/quest/AutoCompletedQuest.java" 2>&1 | head -60; [ ${PIPESTATUS[0]} = 0 ] || exit 1
$J/javac -nowarn --release 11 -cp "$W/game/server.jar:$O/main" -d "$O/main" "$H/src/local/quest/AutoCompletedQuest.java" 2>&1 | grep -v "^Note\|^warning"
[ -f "$O/main/local/quest/AutoCompletedQuest.class" ] || exit 1
python3 "$H/mk.py" "$W/game/server.jar" "$O/main" "$W/build/server.jar" 3 "$W/build/fast.jar" || exit 1
"$H/kc.sh" "$O/test" ":$O/main" $(find "$H/test" -name '*.kt') || exit 1
ln -sfn "$O/test" "$W/build/test"; echo built
