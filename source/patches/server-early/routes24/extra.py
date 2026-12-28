import json,base64,gzip,re
from pathlib import Path
s=Path('../farm23/World23.js').read_text()
b=re.search(r'var blob6=(.+)\.join\(""\)',s)[1]
book=json.loads(gzip.decompress(base64.b64decode(''.join(json.loads(b)))))
book['routes']['rimmington']=[[2954,3209,0],[2955,3214,0],[2952,3210,0],[2954,3216,0],[2957,3214,0]]
print('Book',book.keys())
print('Routes',[(k,v[0]) for k,v in book['routes'].items()])
print('NPCs',len(book['live']))
links=json.loads(re.search(r'^var links=(.+)$',Path('local.js').read_text(),re.M)[1])
print('CW',len(links),[e[:4] for e in links[:4]])
for k in book:
 if k in ['story','stories','starters','quests','stops']:print(k,str(book[k])[:320])
a={k:json.loads(v[0]) for k,v in book['live'].items() if v}
Path('econ/extra.js').write_text('var routes24='+json.dumps(book['routes'])+';\nvar links24='+json.dumps(links)+';\nvar npc24='+json.dumps(a)+';\n')

storyIds=[int(i) for i in re.findall(r"^\s*\[(\d+),'",s.split('var tales6=')[1].split('\n]')[0],re.M)]
with Path('econ/extra.js').open('a') as f:
 f.write('var starts24='+json.dumps(book['starts'])+';\nvar story24='+json.dumps(storyIds)+';\n')
print('Story',len(storyIds))

