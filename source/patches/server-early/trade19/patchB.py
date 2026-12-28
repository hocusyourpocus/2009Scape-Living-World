from pathlib import Path
import hashlib, struct, zipfile
def pool(b):
 n=struct.unpack_from('>H',b,8)[0];p=10;i=1
 while i<n:
  start=p;t=b[p];p+=1
  if t==1:
   l=int.from_bytes(b[p:p+2],'big');p+=2
   yield (i,b[p:p+l],start,p+l)
   p+=l
  else:p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
  i+=1+(t in (5,6))
def repl(data, parts, edits):
 for (_,old,a,z),piece in reversed(list(zip(parts,edits))):
  assert len(piece)<65535
  data=data[:a]+b'\x01'+struct.pack('>H',len(piece))+piece+data[z:]
 return data
def sha(b):return hashlib.sha256(b).hexdigest().encode('ascii')
def chunks(data):return [v for v in pool(data) if len(v[1])>200]
with zipfile.ZipFile('TradeV10/Files/Setup.jar') as original:
 entries={name:original.read(name) for name in original.namelist()}
setup=entries['Setup.class']
data=entries['Update.bin']
parts=chunks(data)
assert b''.join(p[1] for p in parts)==entries['World.js']
s=entries['World.js'].decode()
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
change("var cost=r.kind==='cart'?Math.ceil(base*(last.frontier.event.mode===5?1:1.15)):Math.ceil(base*(trust>=6?1:1.1))","var cost=r.kind==='cart'?(last.frontier.event.mode===5?base:Math.ceil(base*115/100)):(trust>=6?base:Math.ceil(base*110/100))")
change("var bid=max(1,floor(base*0.8)),units=held", "var bid=max(1,floor(base*80/100)),units=held")
change("var id=jobs[w.job][1],cost=max(1,Math.ceil(price(id).p*(f.trust>=6?1:1.1))),offer=max(1,floor(price(id).p*0.8))","var id=jobs[w.job][1]")
change("'. Buy one for '+cost+' gp or sell one for '+offer+' gp.'","'. Buy one for '+price18.cost+' gp or sell one for '+price18.offer+' gp.'")
change("function cost(id){return Math.ceil(price(id).p*(e.mode===5?1:1.15))}","function cost(id){var base=price(id).p;return e.mode===5?base:Math.ceil(base*115/100)}")
change("distance(p,trader6.b)>5||!idle6(p)){say('Stand within five tiles of Mira while idle.","distance(p,trader6.b)>2||!idle6(p)){say('Stand within two tiles of Mira while idle.")
change("var w=r.w,f=bond6(x,r),h=w.home6","if(k==='barter'&&r.d>2){say('Stand within two tiles of the resident to trade.');return}\n var w=r.w,f=bond6(x,r),h=w.home6")
change("if(!r){say(k==='bond'?", "if(!r&&k==='barter'){say('Find a town resident within two tiles.');return}\n if(!r){say(k==='bond'?")
change("ctx6(p).extra9||p.getAttribute('re-npc')||", "ctx6(p).extra9||p.getAttribute('re-npc')||p.getAttribute('re17:active')||p.getAttribute('re17-return')||")
change("s.p.removeAttribute('living18:action');s.p.removeAttribute('living18:box')","s.p.removeAttribute('living18:action');s.p.removeAttribute('living18:box');s.p.removeAttribute('living18:window')")
change("s.p.setAttribute('living18:action',s.action)","s.p.setAttribute('living18:window',s.box);s.p.setAttribute('living18:action',s.action)")
b=s.encode();assert b'\0' not in b and max(map(ord,s))<65536
edits=[(s[j*33000:(j+1)*33000] if j<len(parts)-1 else s[j*33000:]).encode() for j in range(len(parts))]
assert min(map(len,edits))>256
data=repl(data,parts,edits)
assert b''.join(p[1] for p in chunks(data))==b
for key,value in [('World.js',b),('Update.bin',data),('Packet.bin',Path('Packet19.class').read_bytes())]:
 old=sha(entries[key]); assert setup.count(old)==1
 setup=setup.replace(old,sha(value));entries[key]=value
parts=list(pool(setup))
entries['Setup.class']=repl(setup,parts,[x[1].replace(b'V10',b'V10.1') for x in parts])
Path('adjusted19.js').write_bytes(b)
with zipfile.ZipFile('TradeV10_1/Files/Setup.jar','w') as jar:
 for n,v in entries.items():
  jar.writestr(zipfile.ZipInfo(n,(2026,12,20,12,0,0)),v,zipfile.ZIP_DEFLATED,compresslevel=9)
print('Reassembled',len(edits),'script fragments. Source hash',sha(b))

