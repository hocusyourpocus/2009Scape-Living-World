from pathlib import Path
from zipfile import ZipFile
import hashlib,copy,json
root=Path(__file__).resolve().parent
entry='content/region/fremennik/waterbirth/handlers/WaterBirthDungeonZone$2.class'
sha=lambda b:hashlib.sha256(b).hexdigest()
old=bytes.fromhex('1cab00000000005000000002000000010000001b00000002000000372bb2')
new=bytes.fromhex('1cab00000000005000000002000000020000001b00000003000000372bb2')
def fix(data):
 assert sha(data)=='a9d3bdea0882dc7fa469a00c8799b3996b83c4cdae49c3586a05dae4b2814220'
 assert data.count(old)==1 and data.count(new)==0
 out=data.replace(old,new)
 assert sum(a!=b for a,b in zip(data,out))==2
 return out
if __name__=='__main__':
 src=root/'fixture/game/server.jar';assert sha(src.read_bytes())=='15f3fb28c2f4387ba21c216af35bc21444a9ea3f08d0f0dff8b736f67585febf'
 dst=root/'server.jar';tmp=root/'candidate.tmp';assert not dst.exists()
 with ZipFile(src) as a:
  data=fix(a.read(entry))
  p=root/'modified'/entry;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
  print(p,sha(data),flush=True)
  with ZipFile(tmp,'x') as z:
   z.comment=a.comment
   for i in a.infolist():
    z.writestr(copy.copy(i),data if i.filename==entry else a.read(i))
  with ZipFile(tmp) as z:
   assert a.namelist()==z.namelist()
   assert [name for name in z.namelist() if a.getinfo(name).CRC!=z.getinfo(name).CRC]==[entry]
   assert z.read(entry)==data
  tmp.rename(dst)
 report=dict(base=sha(src.read_bytes()),result=sha(dst.read_bytes()),className=entry,classHash=sha(data),intent='Options 2 and 3 route to the original Up and Down branches. Only two switch keys change.')
 (root/'build.json').write_text(json.dumps(report,indent=2))
 print(report)

