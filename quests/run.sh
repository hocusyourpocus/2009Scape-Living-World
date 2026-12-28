#!/bin/bash
# run.sh [quest keys, comma separated] [extra -D...]: tests in a new disposable copy of the world.
# The game cache is only read, so it is linked. Each run gets its own folder; runs/latest points at the last one.
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
G=/home/user/w/game; mkdir -p /home/user/w/runs; R=$(mktemp -d /home/user/w/runs/q-XXXXXX)
mkdir "$R/data"
for f in "$G"/data/*; do if [ "$(basename "$f")" = cache ]; then ln -s "$f" "$R/data/cache"; else cp -r "$f" "$R/data/"; fi; done
cp -r "$G/worldprops" "$G/config.json" "$G/plugins" "$R/"
sed -i 's/^max_adv_bots.*/max_adv_bots = 0/;s/^enable_bots.*/enable_bots = false/' "$R/worldprops/default.conf"
ln -sfn "$R" /home/user/w/runs/${RUN:-latest}
k=$1; shift; cd "$R" || exit 1
timeout ${LIM:-70} /home/user/w/jdk/lib/jvm/bin/java -Xmx3g -Xss6m -Djava.awt.headless=true -Duser.home="$R" -Dlwq.only=$k "$@" -cp /home/user/w/quests/build/fast.jar:/home/user/w/quests/out-test lwqtest.Main > log.txt 2>&1
echo "exit $?"
grep -a -A3 "^java.*Exception\|^java.*Error\|^kotlin.*Exception" log.txt | sort | uniq -c | sort -rn | head -8
grep -a "LWQ\|Quest Patch\|Quest Completion\|lwqtest\|local.quests" log.txt | grep -v PulseRunner | head -${N:-40}
