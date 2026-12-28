import json, re,collections
data=json.load(open("cells.json"))
spawns=json.load(open("spawns.json"))
code=open('../zip28/World28.js',encoding="utf8").read()
pts={(int(x),int(y)) for x,y in re.findall(r'(31[4-8]\d),(34[6-9]\d|350\d)',code)}
occ={(x,y) for _,_,_,s,t in spawns for l in [s,t] if l for x,y,z in [l] if z==0}
def tile(x,y):
 a,b,c,_,_,f=data[f'{x},{y}']
 return '@' if (x,y) in occ else 'o' if (x,y) in pts else '#' if not a else 'x' if b else '.'
print('    ',''.join(str(x%10) for x in range(3140,3190)))
for y in range(3510,3471,-1):print(y,''.join(tile(x,y) for x in range(3140,3190)))
print(collections.Counter(c[5] for c in data.values()))
print(*spawns,sep='\n')
