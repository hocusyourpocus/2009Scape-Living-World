import json
import math
cells=json.load(open('cells.json'))
spawns=json.load(open('spawns.json'))
sites=json.load(open('sites.json'))
for p in sites:
 x,y=p
 print(p,'nearest NPC',min((max(abs(x-l[0]),abs(y-l[1])),name,*l) for _,name,_,l,m in spawns))
 print(p,'nearest object/clipping',min((max(abs(x-a),abs(y-b)),a,b,str(v[5])) for k,v in cells.items() if v[1] or v[5] for a,b in [map(int,k.split(','))]))
for a in [(3184,3509),(3185,3508),(3184,3508),(3144,3514),(3144,3513),(3141,3506),(3164,3464),(3164,3462),(3173,3498),(3164,3499),(3161,3499)]:print(a,cells['%d,%d'%a])
