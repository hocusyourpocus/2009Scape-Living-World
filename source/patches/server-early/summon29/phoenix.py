"""V10.9: interface 669's 0-based slot 51 is Phoenix (cache 1182[52])."""
import hashlib,runpy,zipfile
from pathlib import Path
root=Path(__file__).resolve().parent
base=runpy.run_path(str(root.parent/'tab24/patch.py'))
Mod,u=base['Mod'],base['u']
C='content/global/skill/summoning/SummoningCreationPlugin'
A='content/global/skill/summoning/SummoningPouch'
sig='(I)L'+A+';'
path=C+'.class'
def patch(entries):
 raw=entries[path]
 assert hashlib.sha256(raw).hexdigest().upper()=='73506347BCDCE1402FB603F402E460486C558323D1E2A1BD0999AE6E95B27361'
 c=Mod(raw)
 # Both 50 and 51 previously resolved to the first slot-50 enum member.
 # Keep old forSlot semantics for other users, and skip no slots in 673.
 c.method('pouchFromInterface29',sig,[
   '1a1033',(0xa0,'regular'),'11',14623,'b8',c.call(A,'get',sig),'b0',
   'regular:','1a1032',(0xa4,'low'),'1a0464b8',c.call(A,'forSlot',sig),'b0',
   'low:','1ab8',c.call(A,'forSlot',sig),'b0'
 ],10,1)
 lookup=c.call(C,'pouchFromInterface29',sig)
 for name,adjust,fetch in [('handle',177,184),('handle',243,250),('lambda$handle$0',25,31)]:
  pos,_,code=c.codes[name]
  assert code[adjust:adjust+2]==b'\x04\x64' and code[fetch:fetch+3]==b'\xb8\x00\x0b'
  # Keep raw UI slot for Infuse, List and Infuse-X, preserving stack frames.
  pos+=14
  c.mods.extend([(pos+adjust,pos+adjust+2,b'\x00\x00'),(pos+fetch,pos+fetch+3,b'\xb8'+u(lookup))])
 entries[path]=c.emit()
if __name__=='__main__':
 with zipfile.ZipFile(root.parent/'zip28/Source/V10.9.jar') as zip:
  data={path:zip.read(path)}
 patch(data)
 (root/'Lab/extra'/path).write_bytes(data[path])
