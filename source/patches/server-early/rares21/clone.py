from pathlib import Path
import zipfile
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
with zipfile.ZipFile('untouched.jar') as z:
 path='core/game/system/command/sets/LocalEconomy.class'
 data=z.read(path)
 parts=chunks(data)
 s=Path('../forge20/World20.js').read_bytes().decode()
 anchor='// Direct trade for ordinary Living World bots.'
 assert s.count(anchor)==1
 s=s.replace(anchor,Path('rare21.js').read_text()+'\n'+anchor)
 edits=[(s[j*33000:(j+1)*33000] if j<len(parts)-1 else s[j*33000:]).encode() for j in range(len(parts))]
 data=repl(data,parts,edits)
 assert b''.join(p[1] for p in chunks(data))==s.encode()
 patch={path:data,'core/game/shops/Shop.class':Path('Shop21.class').read_bytes()}
 with zipfile.ZipFile('Lab/game/server.jar','w') as o:
  for item in z.infolist():
   raw=patch[item.filename] if item.filename in patch else z.read(item)
   o.writestr(item,raw)
 print('script ready',len(s), len(data))
