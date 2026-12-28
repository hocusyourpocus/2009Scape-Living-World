from pathlib import Path
import csv,io,json,hashlib,zipfile,re
root=Path('LivingWorld-V10.7')
w=Path('../supplies26')
def get(p):return Path(p).read_text(encoding='utf-8-sig')
def digest(p):return hashlib.sha256(Path(p).read_bytes()).hexdigest().upper()
info=json.loads(get('release-meta.json'))
revision=info['hash']
assert revision==digest('Source/V10.7.jar')==digest(w/'Lab/game/server.jar')==digest(w/'Trial/game/server.jar')
base=json.loads(get('build.json'))
assert base['hash']==revision and base['changes']['V10.6']==2
assert info['payload']==digest(root/'Files/Update.gz')
assert '17821 unmodified' in get('records.txt')
ins=get('install-checks.log')
assert ins.count('PASS ')==66 and ins.strip().endswith('FINISHED 66') and revision in ins
for src,h in info['sources'].items():
 assert digest('Source/'+src+'.jar')==h and 'PASS '+src+' exact backup and installation' in ins
def log(name,*markers):
 t=get(w/(name+'.log'))
 assert 'END_OK' in t and not re.search('^FAIL|Error:|^ERROR|Exception:|Exception in',t,re.M), name
 for marker in markers:assert marker in t,(name,marker)
 return t
ge=log('finalGE','GUI_DATA_OK 282','BULK_SUCCESS 1009','CATALOG_OK 138','PROGRESS 40000 80003','DENIALS NotEnoughItemsOrCoins TooManyCoins')
r=log('routes','ALL_PLOTS 45 180 0')
d=log('denied','LIMITS_OK 26 69 0')
rc=log('finalkeep','RESTART_OK')
route=json.loads(get(w/'routes.json'))
assert len(route)==45 and len(set(x['menu'] for x in route))==45
for x in route:
 row=next(a for a in r.splitlines() if a.startswith('POSITION26 '+x['key']+' '))
 assert row.endswith('[{}, {}, {}] true'.format(x['tx'],x['ty'],x['tz']))
a=json.loads(get(w/'stock.json'))
assert a==json.loads(get('../catalog26/stock.json')) and len(a)==138
files=['Install.cmd','Uninstall.cmd','Verify.cmd','Files/Setup.ps1','Files/Update.gz','Review/Server-changes.csv']
for cmd in files[:3]:assert digest(root/'Files/Setup.ps1') in get(root/cmd) and 'V10.7' in get(root/cmd)
def txt(k,s):
 assert '%%' not in s
 p=root/k
 p.write_bytes(('\r\n'.join(s.strip().splitlines())+'\r\n').encode('utf-8-sig'))
 files.append(k)
txt('Readme.txt',get('Readme.txt'))
for folder,report in [('farmitems','Original-amulets'),('farmspots','Farm-plot-audit'),('access','Access-requirements'),('catalog','GE-selection'),('inspect','Tool-belt-and-wallet')]:
 txt('Review/'+report+'.txt',get('../'+folder+'26/Review.txt'))
for fromfile,f,z in [(w/'Destinations.csv','Farming-destinations.csv',45),('../catalog26/stock.csv','GE-items.csv',138)]:
 data=list(csv.reader(io.StringIO(get(fromfile))))
 assert len(data)==z+1 and all(len(v)==len(data[0]) for v in data)
 if z==138:assert [(int(x[0]),x[1]) for x in data[1:]]==[(v['id'],v['name']) for v in a]
 with (root/f).open('w',encoding='utf-8-sig',newline='') as fd:csv.writer(fd).writerows(data)
 files.append(f)
txt('Review/Installer-checks.txt',ins)
txt('Review/Tests.txt',get('Tests.txt')+'\n\nInstalled server SHA-256\n'+revision+'\n\n'+get('records.txt'))
out=Path('2009Scape-Living-World-V10.7.zip')
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for name in sorted(files):
  p=root/name
  assert p.is_file() and p.resolve().is_relative_to(root.resolve())
  z.write(p,root.name+'/'+name)
with zipfile.ZipFile(out) as z:
 assert z.testzip() is None and len(z.namelist())==len(set(files))
 for name in files:assert z.read(root.name+'/'+name)==(root/name).read_bytes()
print('Verified',len(files),'files,',out.name,out.stat().st_size,digest(out))

