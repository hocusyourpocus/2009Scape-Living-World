from pathlib import Path
import zipfile,json,re,hashlib,zlib,bz2
from collections import Counter
game=Path.home()/'2009scape/singleplayer/game'
cache=game/'data/cache'
checks={
'specific':rb"(?i)(?:tool[s]?[\s_\-:]*belt|belt[\s_\-:]*tools?|tools?[\s_\-:]*pouch|coin[s]?[\s_\-:]*pouch|coin[s]?[\s_\-:]*purse|money[\s_\-:]*pouch|money[\s_\-:]*bag|money[\s_\-:]*belt|pouch[\s_\-:]*of[\s_\-:]*coins|coin[\s_\-:]*bag|wallet|gold[\s_\-:]*pouch|cash[\s_\-:]*pouch|gp[\s_\-:]*pouch|money[\s_\-:]*purse|cash[\s_\-:]*bag|currency[\s_\-:]*pouch)",
'near':rb"(?i)(?:tool[\s_\-:]*kit|tool[\s_\-:]*store|tool[\s_\-:]*leprechaun|tool[\s_\-:]*storage|tool[\s_\-:]*rack|farming[\s_\-:]*tools?|seed[\s_\-:]*bag|belt[\s_\-:]*pouch|belt[\s_\-:]*slot|gold[\s_\-:]*bag|money[\s_\-:]*box|coin[\s_\-:]*box|money[\s_\-:]*storage|money[\s_\-:]*pot|coin[\s_\-:]*storage|coin[\s_\-:]*stack|tool[\s_\-:]*box|tool[\s_\-:]*bag|coin[\s_\-:]*container|farming[\s_\-:]*equipment|coin[\s_\-:]*slot|purse|money[\s_\-:]*slot|cash[\s_\-:]*stack)"
}
c={k:re.compile(x) for k,x in checks.items()}
counts=Counter();examples={k:{} for k in checks}
def block(category,name,data):
 counts[category]+=1
 stream=name.encode()+b'\0'+data
 for k,m in c.items():
  vals=m.finditer(stream)
  for v in vals:
   txt=re.sub(rb'[^\x20-\x7e]',b' ',stream[max(0,v.start()-42):v.end()+42]).decode('ascii')
   examples[k].setdefault(category,{}).setdefault(name,[]).append(txt)
for orig in ['server','client']:
 fn=game/(orig+'.jar')
 crc=hashlib.sha256(fn.read_bytes()).hexdigest()
 print(orig,crc,flush=True)
 with zipfile.ZipFile(fn) as z:
  for n in z.namelist():
   if n.endswith('.class') or n.endswith(('.json','.kt','.js','.xml','.properties','.txt','.conf')):
    block(orig,n,z.read(n))
for leaf in (game/'plugins').rglob('*.class'):
 block('plugins',str(leaf.relative_to(game)),leaf.read_bytes())
for leaf in (game/'data/configs').glob('*.json'):
 if leaf.name!='xteas.json':block('configs',leaf.name,leaf.read_bytes())
for nm in ['default.conf']:
 block('world',nm,(game/'worldprops'/nm).read_bytes())
w=Path('../zip25/World25.js')
block('expanded world',w.name,w.read_bytes())
items=json.loads(Path('../catalog26/items.json').read_bytes())
print('named items',len(items))
for n,d in items.items():
 if not d['canonical']:continue
 if re.search(r"(?i)(?:tools?|coin|money|wallet|purse|pouch|belt|gold bag|cash bag|golden bag|gloves of silence|leprechaun|cash|gp bag|satchel)",d['name']):
  print(n,d['name'])
def integer(d):return int.from_bytes(d,'big')
with (cache/'main_file_cache.dat2').open('rb') as dat:
 for j in [3,12,17,19,22,24]:
  idx=cache/f'main_file_cache.idx{j}'
  if not idx.exists():continue
  rows=idx.read_bytes();summary=Counter()
  for k in range(len(rows)//6):
   n=integer(rows[k*6:k*6+3]);addr=integer(rows[k*6+3:k*6+6])
   if not n or not addr:continue
   b=bytearray();number=0
   try:
    while len(b)<n:
     assert addr
     dat.seek(addr*520);a=dat.read(520)
     assert integer(a[:2])==k and integer(a[2:4])==number and a[7]==j
     number+=1;addr=integer(a[4:7]);b.extend(a[8:])
    packed=integer(b[1:5]);fmt=b[0]
    if fmt==0:raw=b[5:5+packed]
    else:
     size=integer(b[5:9]);body=b[9:9+packed]
     if fmt==1:raw=bz2.decompress(b'BZh1'+body)
     elif fmt==2:raw=zlib.decompress(body,31)
     else:raise ValueError(fmt)
     assert len(raw)==size
    summary['decoded']+=1
    block('cache'+str(j),'group '+str(k),raw)
   except Exception as exc:
    summary['failed']+=1
    if summary['failed']<5:print('failed',j,k,repr(exc))
  print('index',j,summary,flush=True)
print('checked',counts)
for key,res in examples.items():
 print('matches',key,{k:len(v) for k,v in res.items()})
 Path(key+'.json').write_text(json.dumps(res,indent=2))

