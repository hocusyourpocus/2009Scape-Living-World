#!/bin/bash
# find.sh regex [items|npcs|objs] : ids by name (items; characters with spawns; scenery with placements)
export W=${W:-$HOME/lwq}; exec python3 -I "$(dirname "$0")/find.py" "$@"
