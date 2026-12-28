#!/bin/bash
# upgrade-addon.sh 12.9.jar 12.10.jar addon.jar : characters moving between the releases and the add-on.
W=${W:-$HOME/lwq}; V9=$1; V10=$2; N=$3; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
R=$(mktemp -d "$W/runs/u-XXXXXX"); cp -rL "$W/game/data" "$W/game/worldprops" "$W/game/config.json" "$W/game/plugins" "$R/"
sed -i 's/^max_adv_bots.*/max_adv_bots = 0/;s/^enable_bots.*/enable_bots = false/;s/^world_id.*/world_id = "71"/' "$R/worldprops/default.conf"; cd "$R" || exit 1
go() { echo "== $1"; local j=$2; shift 2; timeout 110 "$W/jdk/bin/java" -Xmx3g -Xss6m -Djava.awt.headless=true -cp "$j:$W/build/test" lwqtest.Upgrade "$@" 2>&1 | tee -a log.txt | grep -a "^UPG\|Quest Patch"; }
go "12.9: a character from before any of the quests" "$V9" oldhand:adult
go "12.10: the same one, and one made there" "$V10" oldhand made1210:adult,olaf=30,devious=done
go "add-on: both keep the 7; one made here has to play them" "$N" oldhand made1210 made1210:feud=30,storm=done oldhand:twocats=20 fresh fresh:adult,feud=30,storm=done,olaf=30
go "back to 12.10" "$V10" oldhand made1210 fresh
go "add-on again: progress returns" "$N" oldhand made1210 fresh
