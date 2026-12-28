"""Create a single offline payload for the exact supported snapshots."""
from pathlib import Path
import hashlib,struct,io,zipfile,json,gzip,csv,sys
def sha(b):return hashlib.sha256(b).hexdigest().upper()
def digest(p):return sha(Path(p).read_bytes())
def lines(p,s): Path(p).write_bytes(('\r\n'.join(s.strip().splitlines())+'\r\n').encode('ascii'))
def readjar(name,expected):
 raw=Path('Source',name+'.jar').read_bytes()
 assert sha(raw)==expected,(name,sha(raw))
 parts={}
 with zipfile.ZipFile(io.BytesIO(raw)) as z:
  for item in z.infolist():
   assert item.filename not in parts
   pos=item.header_offset
   assert raw[pos:pos+4]==b'PK\x03\x04'
   p=pos+30+sum(struct.unpack_from('<HH',raw,pos+26))
   assert 0<=p<=p+item.compress_size<=len(raw)
   parts[item.filename]=(p,item.compress_size,sha(z.read(item)))
 return raw,parts
def main():
 conf=json.loads(Path('build.json').read_text())
 root=Path(conf['folder']);(root/'Files').mkdir(parents=True,exist_ok=True);(root/'Review').mkdir(exist_ok=True)
 target=conf['current'];latest,idx=readjar(target,conf['hash'])
 sources=conf['sources'];count=len(sources)
 peers=[];names=set(idx);modified={}
 for key,need in sources.items():
  f,parts=readjar(key,need)
  assert names>=set(parts)
  peers.append((f,parts))
  changed=[p for p in idx if p not in parts or parts[p][2]!=idx[p][2]]
  assert all(p.endswith('.class') for p in changed)
  modified[key]=len(changed)
  if key in conf['changes']: assert modified[key]==conf['changes'][key],modified
  print(key,len(parts),len(changed),'updated')
 conf['changes']=modified
 Path('build.json').write_text(json.dumps(conf,indent=2)+'\n',encoding='ascii')
 patches=[];pos=0;records=0
 def literal(until):
  if pos<until:patches.extend([struct.pack('<i',pos-until),latest[pos:until]])
 for p,(i,n,h) in sorted(idx.items(),key=lambda kv:kv[1][0]):
  if n<9 or any(p not in m or m[p][2]!=h for _,m in peers):continue
  offsets=[m[p][0] for _,m in peers]
  if any(m[p][1]!=n or f[o:o+n]!=latest[i:i+n] for o,(f,m) in zip(offsets,peers)):continue
  literal(i)
  patches.append(struct.pack('<'+'i'*(count+1),n,*offsets));records+=1
  pos=i+n
 literal(len(latest))
 buf=b''.join(patches)
 out=gzip.compress(buf,compresslevel=9,mtime=0)
 (root/'Files'/'Update.gz').write_bytes(out)
 assert len(out)<16_000_000
 print(records,'source slices;',len(out),'compressed bytes')
 with (root/'Review'/'Server-changes.csv').open('w',encoding='utf-8-sig',newline='') as fp:
  writer=csv.writer(fp)
  writer.writerow(['Server entry',*['From '+k for k in sources],'Result SHA-256'])
  for path,(_,_,h) in sorted(idx.items()):
   modes=['Add' if path not in m else 'Keep' if m[path][2]==h else 'Update' for _,m in peers]
   if any(mode!='Keep' for mode in modes):writer.writerow([path,*modes,h])
 # Round-trip each supported input independently before signing off.
 for ix,(f,m) in enumerate(peers):
  pointer=0;rebuilt=bytearray()
  while pointer<len(buf):
   length=struct.unpack_from('<i',buf,pointer)[0];pointer+=4
   if length>0:
    start=struct.unpack_from('<i',buf,pointer+4*ix)[0];pointer+=4*count
    rebuilt.extend(f[start:start+length])
   else:
    assert length<0
    rebuilt.extend(buf[pointer:pointer-length]);pointer-=length
  assert pointer==len(buf) and rebuilt==latest
 meta=dict(length=len(latest),payload=sha(out),decoded=len(buf),entries=len(idx),**conf)
 Path('release-meta.json').write_text(json.dumps(meta,indent=2))
 print('Checked all sources against exact release',target,meta['hash'])
if __name__=='__main__':main()
