#!/bin/bash
# f.sh regex : ids by name (items, npcs with spawn, objects with placements)
W=${W:-$HOME/lwq}; export W; R=$W/ref; cd "$R"
echo "ITEMS"; grep -iP "^\d+\t[^\t]*($1)" itemx.tsv | sed 's/null, //g;s/, null//g' | head -${N:-40}
echo "NPCS"; python3 - "$1" <<'P'
import sys,re,json,os; W=os.environ["W"]
sp={e['npc_id']:e['loc_data'] for e in json.load(open(W+"/game/data/configs/npc_spawns.json"))}
for l in open('npcx.tsv'):
    r=l.rstrip().split('\t')
    if re.search(sys.argv[1],r[1],re.I): print(*r,sp.get(r[0],'')[:70])
P
echo "OBJS"; grep -iP "^\d+\t[^\t]*($1)" obj.tsv | cut -f1,2,4,5 | sed 's/null, //g;s/, null//g' | head -${N:-40} | while IFS= read -r l; do i=${l%%	*}; echo "$l  @ $(awk -F'\t' -v i=$i '$1==i{printf "%s,%s,%s t%s; ",$2,$3,$4,$5; if(++n>4)exit}' loc.tsv)"; done
