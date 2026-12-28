from pool import *
import csv,struct,json,collections
u=lambda b,i:struct.unpack_from('>H',b,i)[0]
def whole(b):
 i=1;j=10;cp={}
 while i<u(b,8):
  t=b[j];j+=1
  if t==1:
   n=u(b,j);j+=2;cp[i]=b[j:j+n].decode('utf8',errors='replace');j+=n
  else:
   n={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
   if t in [7,8]:cp[i]=(t,u(b,j))
   elif t in [9,10,11,12]:cp[i]=(t,u(b,j),u(b,j+2))
   j+=n
  i+=1+(t in (5,6))
 def name(i):
  q=cp.get(i,'')
  if type(q)==str:return q
  if q[0] in [7,8]:return name(q[1])
  if q[0]==12:return name(q[1])+name(q[2])
  return name(q[1])+'.'+name(q[2])
 refs={i:name(i) for i,q in cp.items() if type(q)==tuple and q[0] in [10,11]}
 j+=8+2*u(b,j+6)
 methods={}
 for t in [0,1]:
  count=u(b,j);j+=2
  for k in range(count):
   m=cp[u(b,j+2)];attrs=u(b,j+6);j+=8
   for a in range(attrs):
    an=cp[u(b,j)];ln=int.from_bytes(b[j+2:j+6],'big');j+=6
    if an=='Code':
     n=int.from_bytes(b[j+4:j+8],'big');methods[(m,k)]=b[j+8:j+8+n]
    j+=ln
 return refs,methods
invoke=re.compile(rb'[\xb6-\xb9](..)',re.S)
literal=re.compile(rb'\x11(..)\x11(..)([\x03-\x06])?([\xb6-\xb9])(..)',re.S)
totals=collections.Counter();rows=[];mapped=[]
for k in z.namelist():
 if not k.startswith(('content/','core/')) or not k.endswith('.class'):continue
 b=z.read(k)
 if not any(p in b for p in (b'teleport',b'Teleport',b'getTeleporter',b'TELEPORT_DESTINATIONS')):continue
 refs,methods=whole(b)
 for (m,ix),c in methods.items():
  sites=[]
  for mat in invoke.finditer(c):
   ref=refs.get(u(mat[1],0),'')
   if re.search(r'\.(?:setTeleportLocation|teleport|teleportTo|teleportToLocation|teleportPlayer|teleportWithFamiliar|teleportToHome|teleportToHouse|sendTeleport|sendTeleportSpell|teleportToDestination|startTeleport|useTeleport)\(|TeleportManager\.(?:send|send\$default)\(',ref):sites.append((mat.start(),ref.split('(')[0].split('/')[-1]))
  points=[]
  for mat in literal.finditer(c):
   ref=refs.get(u(mat[5],0),'')
   if '/Location' not in ref or not ('<init>' in ref or '.create' in ref):continue
   x=u(mat[1],0);y=u(mat[2],0);plane=mat[3][0]-3 if mat[3] else 0
   if x>16383 or y>16383: continue
   points.append((mat.start(),x,y,plane))
  for off,f in sites:
   hits=[q for q in points if 0<off-q[0]<45]
   loc=hits[-1][1:] if hits else ()
   mapped.append((k[:-6],m,off,f,'/'.join(map(str,loc))))
   totals[f]+=1
   if loc:rows.append((k[:-6],m,*loc))
with open('native.csv','w',newline='') as h:
 writer=csv.writer(h);writer.writerow(['Class','Method','Offset','Call','Nearby location candidate']);writer.writerows(mapped)
print('NATIVE',len(mapped),len(rows),len(set(r[2:] for r in rows)),totals.most_common(8))
print('CW',[r for r in rows if 3263<=r[2]<=3280 and 3670<=r[3]<=3696])
s=Path('../farm23/World23.js').read_bytes().decode()
js=[]
for name,source in [('Living World',s),('Castle Wars',Path('local.js').read_text())]:
 for i,line in enumerate(source.splitlines(),1):
  if len(line)>1000:continue
  for match in re.finditer(r'(?:\.teleport\(|\.setTeleportLocation\(|\.getTeleporter\(\)\.send\(|travel\(p,|jump6\(p,\[|put9\(\w+,)\s*(?:(new L|tile9|locOrb10)\()?\s*(\d{3,5}),\s*(\d{3,5})(?:,\s*([0-3]))?(?=[\)\]])',line):
   x,y,k=map(int,[match[2],match[3],match[4] or (2 if match[1]=='locOrb10' else 0)])
   js.append([name,str(i),x,y,k])
print('JS',len(js))
Path('econ/coords.js').write_text('var native24='+json.dumps(rows)+';\nvar custom24='+json.dumps(js)+';\n')

