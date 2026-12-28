import zipfile,re,struct,pathlib,collections,csv
z=zipfile.ZipFile('Lab/game/server.jar')
targets=collections.defaultdict(list)
for x in csv.reader(open('network-objects.csv')):
 if x[2].isdigit() and not x[-1] and x[1]!='guide':targets[int(x[2])].append(x[0])
req={i:re.compile(b'|'.join(map(re.escape,[b'\x03'+struct.pack('>I',i)]+([b'\x11'+struct.pack('>H',i)] if i<=32767 else [])))) for i in targets}
byId=collections.defaultdict(list)
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('content/','core/')):continue
 b=z.read(n)
 if len(b)>140000:continue
 for i,p in req.items():
  if p.search(b):
   byId[i].append(n.rsplit('/',1)[1][:-6]);pathlib.Path('scn/'+n.split('/')[-1]).write_bytes(b)
for k in sorted(targets):print(k,targets[k][0],len(targets[k]),', '.join(byId.get(k,[])))

