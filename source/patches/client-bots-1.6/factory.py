from clients import *
import collections, base64, csv, difflib, itertools, re
sys.path.insert(0,str(W/'v12'));from delta import delta,apply
ROOT_NAME='Cognitive-Bots-1.6'
ZNAME='Living-World-Cognitive-Bots-1.6-Integrated.zip'
SCRIPT='local/livingworld/Autonomy11.js'
MONEY='core/game/system/MoneyPouch.class'
CONTROL='core/game/system/command/sets/LocalEconomy.class'
VARIANTS=(*VERSIONS,'R214','R2122','V314')
ALIASES={**EXTRA,'V314':'V3'}
LABELS={'V3':'V3 with Cognitive Bots 1.5','V4R1':'Client V4 first testing build with 1.5','V4R2':'Client V4 R2 with 1.5','R214':'Client V4 R2 with 1.4','R2122':'Client V4 R2 built over 1.2.2','V314':'V3 with Cognitive Bots 1.4'}
def source(ver):
 return OLD/'kit/verified14/game' if ver=='V314' else SRC/ver
def bjson(data):return json.dumps(data,separators=(',',':'),ensure_ascii=True).encode('ascii')
def crlf(s):return s.replace('\r','').replace('\n','\r\n').encode('utf8')
def script_edits(before,after):
 src=before.splitlines(True);dst=after.splitlines(True);pos=[0,*itertools.accumulate(map(len,src))]
 edits=[]
 for op,i,j,u,v in difflib.SequenceMatcher(None,src,dst,autojunk=False).get_opcodes():
  if op=='equal':continue
  start,end=pos[i],pos[j]
  block=b''.join(dst[u:v]);lo,hi=0,len(block)
  while start<end and lo<hi and before[start]==block[lo]:start+=1;lo+=1
  while start<end and lo<hi and before[end-1]==block[hi-1]:end-=1;hi-=1
  edits.append([start,end,base64.b64encode(block[lo:hi]).decode('ascii')])
 assert apply(before,edits)==after
 return edits
def catalog(p):
 h=hashlib.sha256()
 with ZipFile(p) as z:
  for e in z.infolist():h.update(e.filename.encode()+b'\0'+hashlib.sha256(z.read(e)).digest())
 return h.hexdigest().upper()
def compare(a,b,order=True):
 with ZipFile(a)as za,ZipFile(b)as zb:
  n=za.namelist()
  assert collections.Counter(n)==collections.Counter(zb.namelist())
  if order:assert n==zb.namelist()
  for e in n:assert za.read(e)==zb.read(e),e
  return len(n)
def server(ver,dev=False):
 assert ver in VERSIONS
 dest=OUT/ver/('preview.jar' if dev else 'server.jar')
 dest.parent.mkdir(exist_ok=True,parents=True)
 if dev:
  with tempfile.TemporaryDirectory(dir=K)as tx:
   tx=Path(tx)
   with ZipFile(SRC/ver/'server.jar') as a:
    rewrite(SRC/ver/'server.jar',dest,tx,{SCRIPT:a.read(SCRIPT)+b'\n// offline installer exercise - do not ship\n'})
  return dest
 c=C/'candidate.jar'
 if ver=='V3':
  shutil.copyfile(c,dest)
  return dest
 base=SRC/ver/'server.jar'
 assert sha(base)==json.loads((K/'sources.json').read_text())[ver]['server.jar']
 with tempfile.TemporaryDirectory(dir=K)as work:
  work=Path(work);cls=work/'overlay';cls.mkdir()
  # Re-run the same GP patch on this build's own V4 server hooks.
  with ZipFile(C/'nogp.jar')as prior:
   rewrite(base,work/'input.jar',cls,{SCRIPT:prior.read(SCRIPT)})
  run(sys.executable,'-B',C/'gp/build.py','patch',work/'input.jar',work/'gp.jar')
  javac(K/'src/Balance16.java',cp=work/'gp.jar',out=cls)
  java('Patch16',work/'gp.jar',cls,'server',cp=f'{K}/tools;{work}/gp.jar')
  rewrite(work/'gp.jar',dest,cls)
  with ZipFile(c)as ordinary,ZipFile(dest)as z,ZipFile(base)as v4base,ZipFile(SRC/'V3/server.jar')as old:
   assert z.read(SCRIPT)==ordinary.read(SCRIPT) and z.read(MONEY)==ordinary.read(MONEY)
   variant={x for x in v4base.namelist() if x not in old.NameToInfo or old.read(x)!=v4base.read(x)}
   for k in ordinary.namelist():
    if k not in variant:assert z.read(k)==ordinary.read(k),k
   assert 'lw4/server/Balance16.class' in z.NameToInfo and b'balanceLong' in z.read('lw4/server/Balance16.class')
   assert b'lw4/server/Balance16' in z.read('lw4/server/ServerV4.class')
   print('Verified',ver,'native overlap',sorted(x for x in variant if x in old.NameToInfo and x in ordinary.NameToInfo and ordinary.read(x)!=old.read(x)),flush=True)
 return dest
def bundle(src,dst,key,files):
 with ZipFile(src)as a,ZipFile(dst)as b:
  names=a.namelist();rest=[n for n in b.namelist() if n not in a.NameToInfo]
  assert collections.Counter(b.namelist())==collections.Counter(names+rest)
  allowed='META-INF/versions/9/module-info.class'
  assert all(n==allowed or c==1 for n,c in collections.Counter(names).items())
  out=hashlib.sha256();base=hashlib.sha256();changes=[]
  for e in a.infolist():
   n=e.filename;old=a.read(e);base.update(n.encode()+b'\0'+hashlib.sha256(old).digest())
  # Reproduce source ordering even where a historical installer appended its helper last.
  for e in [*a.infolist(),*[b.getinfo(n) for n in rest]]:
   n=e.filename
   if n==allowed:
    v=a.read(e);out.update(n.encode()+b'\0'+hashlib.sha256(v).digest());continue
   v=b.read(n);out.update(n.encode()+b'\0'+hashlib.sha256(v).digest())
   new=n not in a.NameToInfo
   old=None if new else a.read(n)
   if old==v:continue
   assert re.fullmatch(r'[A-Za-z0-9_$-]+(?:/[A-Za-z0-9_$-]+)+\.(class|js|json)',n),n
   assert not any(h in v.lower() for h in (b'labcheck',b'lab_native',b'livecheck',b'labhook',b'soakcheck',str(Path.home()).lower().encode('utf8'))),n
   data=v
   item=dict(name=n,before='0'*64 if new else digest(old),after=digest(v),delta=not new)
   if not new:
    edits=script_edits(old,v) if n.endswith('.js') else delta(old,v)
    assert edits and apply(old,edits)==v
    for edit in edits:
     if len(edit[2])>=6000:
      block=base64.b64decode(edit[2],validate=True);h=digest(block)
      assert files.setdefault('blocks/'+h[:20]+'.dat',block)==block
      edit[2]='@'+h
    data=bjson(dict(changes=edits));item['payloadHash']=digest(data)
   leaf='files/'+digest(data)[:20]+('.new' if new else '.json')
   assert files.setdefault(key+'/'+leaf,data)==data
   item['payload']=leaf;changes.append(item)
  assert changes
  meta=dict(version=key,baseFingerprint=base.hexdigest().upper(),resultFingerprint=out.hexdigest().upper(),entries=changes)
  data=bjson(meta);files[key+'/patch.json']=data
  print(key,'entries',len(changes),'base',meta['baseFingerprint'][:8],'target',meta['resultFingerprint'][:8],flush=True)
  return dict(Key=key,Hash=sha(src),Base=meta['baseFingerprint'],New=meta['resultFingerprint'])
def build(dev=False,versions=VARIANTS):
 fp=json.loads((K/'sources.json').read_text())
 files={};pairs=[];index={};rows=[]
 for ver in versions:
  target=ALIASES.get(ver,ver);m={}
  for kind,n in [('s','server.jar'),('c','client.jar')]:
   base=source(ver)/n
   if ver in fp:assert sha(base)==fp[ver][n]
   if ver=='V314':assert sha(base)==('9DC81408AC8AF552BCBABAB97BEA387065C0E82FB4D4E2BB1C7DE51825E4D8F9' if kind=='s' else fp['V3'][n])
   out=OUT/target/('preview.jar' if dev and kind=='s' else n)
   key=('server-'+ver) if kind=='s' else 'client-'+target
   if key not in index:index[key]=bundle(base,out,key,files)
   for k,v in index[key].items():m[kind+k]=v
   assert m[kind+'Hash']==sha(base)
  m['label']=LABELS[ver]
  pairs.append('    @{'+ ';'.join(f"{k}='{v}'" for k,v in m.items())+'}')
  rows.append(dict(ver=ver,**m))
 hashes='\n'.join(f"    '{k}' = '{digest(files[k+'/patch.json'])}'" for k in sorted(index))
 script=(K/'Patch.ps1').read_text(encoding='ascii')
 assert script.count('    # MANIFEST_SHA256')==script.count('    # PAIRS')==1
 files['Patch.ps1']=crlf(script.replace('    # MANIFEST_SHA256',hashes).replace('    # PAIRS','\n'.join(pairs)))
 for name in ['Check','Install','Restore','RestoreWorld','Recover']:files[name+'.cmd']=crlf((K/(name+'.cmd')).read_text(encoding='ascii'))
 if dev:files['NOT-FOR-USE.txt']=b'Only an installer development test.'
 dump(K/('dev.json' if dev else 'catalogs.json'),rows)
 return files
def writezip(out,files):
 assert out.resolve().parent==K and not out.is_symlink()
 assert len(set(n.lower() for n in files))==len(files)
 assert all(not n.startswith(('/','\\')) and not any(t in n for t in ('\\','..',':')) and len(n)<170 for n in files)
 assert 'SHA256SUMS.txt' not in files
 files=dict(files)
 files['SHA256SUMS.txt']=('\n'.join(digest(content)+'  '+n for n,content in sorted(files.items()))+'\n').encode('utf8')
 with ZipFile(out,'w')as z:
  for n,content in files.items():
   item=zipfile.ZipInfo(ROOT_NAME+'/'+n,(2026,12,26,12,0,0))
   z.writestr(item,content,compress_type=zipfile.ZIP_DEFLATED,compresslevel=9)
 with ZipFile(out)as z:
  assert z.testzip() is None
  for n,content in files.items():assert z.read(ROOT_NAME+'/'+n)==content
 print(out.name,sha(out),out.stat().st_size,'bytes',flush=True)
if __name__=='__main__':
 dev='dev' in sys.argv
 for v in VERSIONS:server(v,dev)
 writezip(K/('dry.zip' if dev else 'trial.zip'),build(dev))
