from pathlib import Path
import hashlib,zipfile,json,struct,sys
exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
def digest(b):return hashlib.sha256(b).hexdigest().upper()
jar=Path('untouched.jar')
server=digest(jar.read_bytes())
assert server=='046FFD26F02FEE6D76360CD9AFE9F1130D15CED214E03F8FEA241FE6356B00E0'
local='core/game/system/command/sets/LocalEconomy.class'
with zipfile.ZipFile(jar) as z:data=z.read(local)
parts=chunks(data)
s=b''.join(p[1] for p in parts).decode()
assert s.encode()==Path('../trade19/adjusted19.js').read_bytes()
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
for bank,old,new in [('3254,3420','3248,3401','3248,3405'),('3093,3490','3110,3500','3107,3500'),('3094,3493','3110,3500','3107,3500')]:
 change('[['+bank+',0],['+old+',0]]','[['+bank+',0],['+new+',0]]')
change('[3093,3490,3110,3498]','[3093,3490,3107,3500]')
change('[3093,3493,3109,3497]','[3094,3493,3107,3500]')
change("['Arrow smith',41,45,{2353:1},13,42,null,898,0]","['Arrow smith',41,45,{2353:1},13,42,[3254,3420,3248,3405],898,0]")
change('function processWorkers(){',Path('stations.js').read_text()+'\nfunction processWorkers(){')
change("if(!closeTo(pos,path[p],0)||w.until>now)return","if(!metal20.ready(w,v,i,key,now)||!closeTo(pos,path[p],0)||w.until>now)return")
change("}else if(key==='work'){","}else if(key==='work'){\n if(metal20.sites[i])metal20.stop(v,i)")
change("if(key==='out'||key==='work'){w.pos=1;w.phase='out';dest=path[1]}","if(key==='out'||key==='work'){w.pos=1;w.phase='out';if(metal20.sites[i])key='out';dest=path[1]}")
change("if(key==='work'&&j[7]&&time<w.until)v.b.animate(new Anim(j[7]))","if(key==='work'&&j[7]&&time<w.until){\n if(metal20.sites[i])metal20.animate(w,v,i,time)\n else v.b.animate(new Anim(j[7]))\n }")
change("if(pos.getZ()!==dest[2]){","if(metal20.sites[i]){pathBudget--;metal20.walk(w,v,i,dest,time);return}\n if(pos.getZ()!==dest[2]){")
change(' step5++', ''' step5++
 try{metal20.monitor()}catch(e){err2('stations20',e)}''')
assert '\0' not in s and max(map(ord,s))<65536
edits=[(s[j*33000:(j+1)*33000] if j<len(parts)-1 else s[j*33000:]).encode() for j in range(len(parts))]
assert min(map(len,edits))>256
out=repl(data,parts,edits)
assert b''.join(p[1] for p in chunks(out))==s.encode()
Path('World20.js').write_bytes(s.encode())
rel='content/region/fremennik/rellekka/handlers/RellekkaZone.class'
with zipfile.ZipFile(jar) as prior: assert digest(prior.read(rel))=='C625B92F00CD8D22765EB545655FC75D391FB64BB3B8973C074FC370F68BAA68'
relbytes=Path('../forgePlayers/RellekkaZone.class').read_bytes()
assert digest(relbytes)=='A94FCD2C6265F76FD6838207C304DDE8FE4EC49FF3DEA1FE58EC46F712493583'
native=Path('../forgeNative')
packet='core/net/packet/PacketProcessor.class'
with zipfile.ZipFile(jar) as prior:assert prior.read(packet)==Path('../trade19/Packet19.class').read_bytes()
patch={rel:relbytes,local:out,packet:Path('Packet20.class').read_bytes()}
with zipfile.ZipFile(jar) as z:
 for entry in json.loads((native/'native20.json').read_text()):
  path=entry['path'];raw=(native/'patched'/path).read_bytes()
  assert digest(raw)==entry['after'] and digest(z.read(path))==entry['before']
  patch[path]=raw
 files=[]
 dest=Path('WorkshopV10_2/Files')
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




