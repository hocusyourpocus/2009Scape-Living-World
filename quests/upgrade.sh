#!/bin/bash
# upgrade.sh old-server.jar : a character's journey between a version without the quests and one with them.
W=${W:-$HOME/lwq}; OLD=$1; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
R=$(mktemp -d "$W/runs/u-XXXXXX"); cp -r "$W/game/data" "$W/game/worldprops" "$W/game/config.json" "$W/game/plugins" "$R/"
sed -i 's/^max_adv_bots.*/max_adv_bots = 0/;s/^enable_bots.*/enable_bots = false/;s/^world_id.*/world_id = "21"/' "$R/worldprops/default.conf"; cd "$R" || exit 1
go() { echo "== $1"; local j=$2; shift 2; timeout 110 "$W/jdk/bin/java" -Xmx3g -Xss6m -Djava.awt.headless=true -cp "$j:$W/build/test" lwqtest.Upgrade "$@" 2>&1 | tee -a log.txt | grep -a "^UPG\|local.quests"; }
N=$W/build/server.jar
go "old version: an established character" "$OLD" oldhand:adult
go "update: nothing is taken away, and quests can be played" "$N" oldhand oldhand:olaf=30,devious=done newbie newbie:adult,olaf=30,devious=done
go "back to the old version" "$OLD" oldhand newbie
go "update again: progress returns" "$N" oldhand newbie
