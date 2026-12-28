from pathlib import Path
import hashlib,zipfile,json,struct,sys
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
def digest(b):return hashlib.sha256(b).hexdigest().upper()
jar=Path('untouched.jar')
server=digest(jar.read_bytes())
assert server=='046FFD26F02FEE6D76360CD9AFE9F1130D15CED214E03F8FEA241FE6356B00E0'
base20=Path('../forge20')
before=json.loads((base20/'manifest.json').read_text())
assert before['base']==server
patch={}
with zipfile.ZipFile(jar) as z:
 for e in before['files']:
  raw=(base20/'WorkshopV10_2/Files'/e['file']).read_bytes()
  assert digest(z.read(e['path']))==e['original'] and digest(raw)==e['patched']
  patch[e['path']]=raw
local='core/game/system/command/sets/LocalEconomy.class'
data=patch[local]
parts=chunks(data)
s=b''.join(p[1] for p in parts).decode()
assert s.encode()==(base20/'World20.js').read_bytes()
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
def block(a,b,t):
 global s
 start=s.index(a);end=s.index(b,start)
 s=s[:start]+t+'\n'+s[end:]
def script(p):return Path(p).read_text(encoding='utf-8-sig').strip()+'\n'
def native(path,raw):
 assert path not in patch
 with zipfile.ZipFile(jar) as z:assert raw!=z.read(path)
 patch[path]=raw
exec(script('routes.py'))
exec(script('extras.py'))
assert '\0' not in s and max(map(ord,s))<65536
width=(len(s)+len(parts)-1)//len(parts)
edits=[s[j*width:(j+1)*width].encode() for j in range(len(parts))]
assert min(map(len,edits))>256 and max(map(len,edits))<65535
out=repl(data,parts,edits)
assert b''.join(p[1] for p in chunks(out))==s.encode()
Path('World21.js').write_bytes(s.encode())
patch[local]=out
with zipfile.ZipFile(jar) as z:
 files=[]
 dest=Path('WorkshopV10_3/Files')
 dest.mkdir(exist_ok=True,parents=True)
 for n,(path,payload) in enumerate(patch.items()):
  name='change'+str(n)+'.bin'
  (dest/name).write_bytes(payload)
  files.append(dict(path=path,original=digest(z.read(path)),patched=digest(payload),file=name))
 manifest=dict(base=server,files=files)
 Path('manifest.json').write_text(json.dumps(manifest,indent=2))
 if 'trial' in sys.argv:
  with zipfile.ZipFile('Trial/game/server.jar','w') as o:
   for item in z.infolist():
    raw=patch[item.filename] if item.filename in patch else z.read(item)
    o.writestr(item,raw)
print('Rebuilt JS and verified all inputs',len(s),len(patch))
