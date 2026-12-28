import pathlib,json,re
p=pathlib.Path.home()/'2009scape/singleplayer/game/data/configs'
for f in p.glob('*.json'):
 if f.name in ['xteas.json']:continue
 s=f.read_text(encoding='utf-8-sig')
 occ=list(re.finditer(r'(?<!\d)(6040|6041|12622)(?!\d)',s))
 if occ:
  print(f.name,len(occ))
  for m in occ[:6]:print(s[m.start()-123:m.end()+77].replace('\n',' '))
