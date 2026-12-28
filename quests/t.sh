#!/bin/bash
# t.sh key[,key]: rebuild, test, and show the end of the transcript of anything that failed
W=${W:-$HOME/lwq}; H=$(cd "$(dirname "$0")" && pwd); export W
"$H/build.sh" 2>&1 | head -${E:-30}; [ ${PIPESTATUS[0]} = 0 ] || exit 1
"$H/run.sh" "$1"; L="$W/runs/${RUN:-latest}"
for k in $(grep -a "LWQ FAIL" "$L/log.txt" | awk '{print $3}'); do tail -${L_:-25} "$L/transcripts/$k.txt"; done
