#!/bin/bash
# run.sh [quest keys, comma separated] [extra -D...]: plays the tests in a new disposable copy of the world.
W=${W:-$HOME/lwq}; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
G=$W/game; mkdir -p "$W/runs"; R=$(mktemp -d "$W/runs/q-XXXXXX"); mkdir "$R/data"
for f in "$G"/data/*; do if [ "$(basename "$f")" = cache ]; then ln -s "$f" "$R/data/cache"; else cp -r "$f" "$R/data/"; fi; done
cp -r "$G/worldprops" "$G/config.json" "$R/"; [ -d "$G/plugins" ] && cp -r "$G/plugins" "$R/"
sed -i 's/^max_adv_bots.*/max_adv_bots = 0/;s/^enable_bots.*/enable_bots = false/' "$R/worldprops/default.conf"
[ -n "$PORT" ] && sed -i "s/^world_id.*/world_id = \"$PORT\"/" "$R/worldprops/default.conf"
ln -sfn "$R" "$W/runs/${RUN:-latest}"
k=$1; shift; cd "$R" || exit 1
timeout ${LIM:-70} "$W/jdk/bin/java" -Xmx${MEM:-3g} -Xss6m -Djava.awt.headless=true -Duser.home="$R" -Dlwq.only=$k "$@" -cp "$W/build/fast.jar:$W/build/test" lwqtest.Main > log.txt 2>&1
echo "exit $?"
grep -a -A3 "^java.*Exception\|^java.*Error\|^kotlin.*Exception" log.txt | sort | uniq -c | sort -rn | head -8
grep -a "LWQ\|Quest Patch\|Quest Completion\|lwqtest\|local.quests" log.txt | grep -v PulseRunner | head -${N:-40}
