from delta import *
m=json.loads(Path('release-meta.json').read_text())
pkg=Path(m['folder'])
s=Path(__file__).resolve().with_name('Setup.template').read_text()
def array(a):return ','.join("'"+str(x)+"'" for x in a)
for k,v in dict(current=m['current'],label=m['milestone'],hash=m['hash'],payload=m['payload'],keys=array(m['sources']),digests=array(m['sources'].values()),decoded=m['decoded'],length=m['length']).items():
 t='__'+k.upper()+'__'
 assert t in s
 s=s.replace(t,str(v))
assert '__' not in s
setup=pkg/'Files/Setup.ps1';lines(setup,s)
digest22=digest(setup)
for action in ['Install','Verify','Uninstall']:
 t=(Path(__file__).resolve().parents[1]/'full16'/'AllInOne'/(action+'.cmd')).read_text()
 t=t.replace('2009Scape All-in-One','2009Scape Living World '+m['milestone']+' '+m['current'])
 t=t.replace('78F1CA19A66D1B348EA7D44674EEC332C8C6CD4B5801CF8C09661725A3C1C79B',digest22)
 assert digest22 in t and "-Mode '"+action+"'" in t and 'All-in-One' not in t
 lines(pkg/(action+'.cmd'),t)
print('Setup digest',digest22)

