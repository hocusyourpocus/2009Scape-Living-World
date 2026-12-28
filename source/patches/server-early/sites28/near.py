exec(open('sites.py').read().split('for p in plots:')[0])
for p in [p for p in plots if p['key'] in ('ARDOUGNE_FLOWER_C','DRAYNOR_BELLADONNA')]:
 print(p)
 c=ch(p);ts=t(p)
 group=[a for a in plots if ch(a)==c]
 for s,d in path([ts],limit=8).items():
  e=dist(s,edges[p['key']])
  if e>4 or s in exclude:continue
  ways=[j for j in ns(s) if j in openxy]
  if len(ways)<2:continue
  keep=all(t(g) in path(ns(c),{s},g['steps']) for g in group)
  road=all(j in path(ways[:1],{s},5) for j in ways)
  if not road or not keep:continue
  blanks=len(rect(s[0]-1,s[1]-1,3,3)&openxy)
  print(s,'edge',e,'len',d,'ways',len(ways),'blanks',blanks,'chest',nearest(s,chests),'npc',nearest(s,static),'land',nearest(s,lands))

