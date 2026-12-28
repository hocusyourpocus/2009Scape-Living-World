import base64,collections
def apply(src,ops):
 p=0; buf=bytearray()
 for i,j,data in ops:
  assert p<=i<=j<=len(src); buf+=src[p:i];buf+=base64.b64decode(data,validate=True);p=j
 return bytes(buf+src[p:])
def delta(a,b):
 # Unchanged regions are read from the installed archive. Use fixed anchors
 # in the original and scan the destination at every alignment.
 step=8;span=20
 old=collections.defaultdict(list)
 for i in range(0,len(a)-span+1,step):old[a[i:i+span]].append(i)
 p=q=scan=0;ops=[]
 def add(i,j,data):
  if i!=j or data:ops.append([i,j,base64.b64encode(data).decode('ascii')])
 while scan<=len(b)-span:
  where=old.get(b[scan:scan+span])
  if where:
   import bisect
   ix=bisect.bisect_left(where,p)
   if ix<len(where):
    candidates=where[ix:ix+7]
    a0=q0=end=0; length=0
    for start in candidates:
     at=start;bt=scan
     while at>p and bt>q and a[at-1]==b[bt-1]:at-=1;bt-=1
     if start-p>max(2000,(scan-q)*3+256) and a[start:start+96]!=b[scan:scan+96]:continue
     n=scan-bt+span
     while at+n<len(a) and bt+n<len(b) and a[at+n]==b[bt+n]:n+=1
     if n>length:a0,q0,length=at,bt,n
     if length>4000:break
    if length>=span:
     add(p,a0,b[q:q0]);p=a0+length;q=q0+length;scan=q;continue
  scan+=1
 add(p,len(a),b[q:])
 assert apply(a,ops)==b
 return ops

