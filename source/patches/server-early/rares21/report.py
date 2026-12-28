from pathlib import Path
import re
base=Path('econ')
srcs=[(base/f'{s}.js').read_text() for s in ['qa','t3','t4','t6','t7']]
srcs[1]+="\nassert(chat(p)===232,'No menu via dialogue')\n"
srcs[2]=srcs[2].replace("print('DIALOGUE',p.getAttribute('shop')===is)","assert(p.getAttribute('shop')===is,'Dialogue did not open seasonal page')").replace('function replenish(s,num){for(var i=0;i<num;i++){s.tick()}}','')
srcs[3]=srcs[3].removeprefix('close(p);')
(base/'final21.js').write_text('\n'.join(srcs))
log=Path('build2.log').read_text()
allitems=[(int(i),name,int(price),slot) for i,name,price,slot in re.findall(r'^VERIFIED (\d+) (.+?) (\d+) ([A-Z]+) (?:true|false) \d+\s*$',log,re.M)]
assert len(allitems)==len(set(e[0] for e in allitems))==46,len(allitems)
assert 'END_CHECKS' in log
s="""THESSALIA'S FINE CLOTHES
Varrock square

Right-click Thessalia and choose Trade. You can also talk to her,
ask what she has, then choose to buy clothes. Fine clothes opens her
original 12-item shop. Change-clothes still opens the makeover screen.

The two new pages use standard shop controls. Each item starts with
two in stock. One returns every 100 game ticks until full. The rare
pages do not buy items back. Prices apply only at this shop.
Existing item stats and trade restrictions still apply.

"""
for tier,label in [(100000,'CLASSIC RARES'),(10000,'SEASONAL RARES')]:
 items=[(i,name,slot) for i,name,price,slot in allitems if price==tier]
 s+=f'{label}   /   {tier:,} coins each   /   {len(items)} items\n\n'
 for i,name,slot in items:s+=f'{i:>5}  {name:<25}  {slot.title()}\n'
 s+='\n'
s+='The catalog focuses on wearable holiday collectibles and novelty props.\nIt excludes consumables, quest props, combat weapons and display copies.\n'
Path('Thessalia.txt').write_text(s,encoding='ascii')
print(len(allitems),'items in catalog')

