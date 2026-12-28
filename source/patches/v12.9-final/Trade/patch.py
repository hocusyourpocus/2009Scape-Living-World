
from pathlib import Path
import hashlib,json,copy
from zipfile import ZipFile
root=Path(__file__).resolve().parent
entry='local/livingworld/Autonomy11.js'
raw=b" if(lw14Enabled()&&(v.pending12||v.before11||v.training11)){\n  tradeHint21({v:v,p:p},'Let me finish this action before we trade.');"
updated=b" if(b.getWalkingQueue().hasPath()||(lw14Enabled()&&(v.pending12||v.before11||v.training11))){\n  tradeHint21({v:v,p:p},'Let me finish this action before we trade.');"
sha=lambda b:hashlib.sha256(b).hexdigest()
def fix(data):
 assert data.count(raw)==1 and data.count(updated)==0
 at=data.index(raw)
 assert data.index(b'function nativeTradeStart14(p,b){')<at<data.index(b'function closeTrade14(t,decline){')
 return data.replace(raw,updated)
if __name__=='__main__':
 orig=root/'../../checked/server.jar';dst=root/'server.jar';temp=root/'trial.tmp'
 assert sha(orig.read_bytes())=='d8f5d865e6d9c1c40ed7b9b5d00c48e78631a783f0a03d50cf1a58c6696418bb' and not dst.exists()
 with ZipFile(orig) as a:
  before=a.read(entry);after=fix(before)
  (root/'Autonomy11.js').write_bytes(after)
  with ZipFile(temp,'x')as z:
   z.comment=a.comment
   for i in a.infolist():z.writestr(copy.copy(i),after if i.filename==entry else a.read(i))
  with ZipFile(temp) as z:
   assert a.namelist()==z.namelist()
   assert [key for key in z.namelist() if a.getinfo(key).CRC!=z.getinfo(key).CRC]==[entry]
   assert z.read(entry)==after
 temp.rename(dst)
 result=dict(base=sha(orig.read_bytes()),jar=sha(dst.read_bytes()),className=entry,before=sha(before),after=sha(after),changed='One extra hasPath() check in nativeTradeStart14 uses the existing busy reply. All other trade phases and movement behavior are unchanged.')
 (root/'build.json').write_text(json.dumps(result,indent=2)+'\n')
 print(result)

