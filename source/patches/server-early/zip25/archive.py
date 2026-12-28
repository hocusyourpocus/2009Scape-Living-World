import csv,io,json,hashlib,zipfile,re,subprocess,sys
from pathlib import Path
root=Path('LivingWorld-V10.6')
w=Path('../house25')
def get(p):return Path(p).read_text(encoding='utf-8-sig')
def sha(p):return hashlib.sha256(Path(p).read_bytes()).hexdigest().upper()
cfg=json.loads(get('release-meta.json'))
cfg2=json.loads(get('build.json'))
r=cfg['hash']
assert sha('Source/V10.6.jar')==cfg2['hash']==r==get(w/'result.sha').strip()
assert sha(w/'Lab/game/server.jar')==r
assert get(w/'markets.json')==get('../adscan25/banks.json')
assert 'Verified 17811 unmodified' in get('records.txt')
log=get(w/'result.log')
for token in ['MARKET TEST OK 16778 rectangles 62 tiles 12928','TRADE_OUTSIDE_OK','SUITE24 12 19 6 0','EXTRA24 0','END_OK']:
 assert token in log,token
assert not re.search('^FAIL|^ERROR |Exception:|^ADERROR|^\\[Hybrid GE\\] .*error',log,re.M), 'test errors'
subprocess.run([sys.executable,'-B','../traps25/verify.py',str(w/'result.log')],check=True)
assert 'RESIDENT OK 3456 assertions' in subprocess.check_output(['node','residents.js'],cwd=w,text=True)
basement=get('../basement25/final.log')
m=re.search(r'^SUMMARY (\d+) 0$',basement,re.M)
assert m and int(m[1])>=49 and 'FAIL25' not in basement and 'END_OK' in basement
assert 'PASS25 Above top cannot offer basement deletion' in basement
safety=get(w/'safety.log')
assert get(w/'safety.sha').strip()==r
assert safety.count('PASS ' )>=122 and 'END_CHECK 0' in safety and 'PASS no lingering guards' in safety and 'END_OK' in safety and 'FAILED ' not in safety
ins=get('install-checks.log')
assert ins.count('PASS ')==55 and r in ins and ins.strip().endswith('FINISHED 55')
review=root/'Review'
files=['Install.cmd','Uninstall.cmd','Verify.cmd','Files/Setup.ps1','Files/Update.gz','Review/Server-changes.csv']
def txt(k,s):
 assert '%%' not in s
 f=root/k
 f.write_bytes(('\r\n'.join(s.strip().splitlines())+'\r\n').encode('utf-8-sig'))
 files.append(k)
txt('Readme.txt',get('Readme.txt').replace('%%GUIDE%%',get('Guide.txt').strip()))
for folder,report in [('options','House-options'),('basement','Building-and-stairs'),('guards','Guardians-and-treasure'),('traps','Traps-and-doors'),('adscan','Bot-advertising')]:
 t=get('../'+folder+'25/Review.txt')
 assert len(t)>250
 if report=='Bot-advertising':
  t=t.replace('in banks.json','in Advertising-areas.csv').replace("The list matches the patch's markets.json.","The list matches the server policy.")
 if report=='Guardians-and-treasure':
  t=t.replace(' (SHA-256 prefix 6EDE716E)','')
 txt('Review/'+report+'.txt',t)
txt('Review/Installer-checks.txt',ins)
txt('Review/Included-fixes.txt','Included changes from V10.4 and V10.5\n\nHOME TELEPORTS\n\n'+get('../zip24/Readme.txt').split('\nHOME TELEPORTS\n')[1].strip().split('The Review folder lists')[0].strip())
txt('Review/Combined-tests.txt',get('Combined.txt').strip().replace('%%COUNT%%',m[1])+'\n\nInstalled server SHA-256\n'+r+'\n\n'+get('records.txt'))
f='Review/Advertising-areas.csv'
with (root/f).open('w',encoding='utf-8-sig',newline='') as out:
 writer=csv.writer(out);writer.writerow(['Area','Plane','Min X','Min Y','Max X','Max Y','Tiles'])
 areas=json.loads(get(w/'markets.json'))
 assert len(areas)==62 and len(set(v[-1] for v in areas))==39
 for x,y,X,Y,z,n in sorted(areas,key=lambda v:v[5]):
  writer.writerow([n,z,x,y,X,Y,(X-x+1)*(Y-y+1)])
files.append(f)
assert cfg['payload']==sha(root/'Files/Update.gz')
for f in files[:3]:assert sha(root/'Files/Setup.ps1') in get(root/f)
out=Path('2009Scape-Living-World-V10.6.zip')
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in sorted(files):
  p=root/f
  assert p.is_file() and p.resolve().is_relative_to(root.resolve())
  z.write(p,root.name+'/'+f)
with zipfile.ZipFile(out) as z:
 assert z.testzip() is None and len(z.namelist())==len(set(files))
 for f in files:assert z.read(root.name+'/'+f)==(root/f).read_bytes()
print('Verified',len(files),'files,',out.name,out.stat().st_size,sha(out))

