"""r.py z x,y x,y ...: which of these points can walk to each other (doors shut), component size and bounds"""
import sys,struct,collections
import os; W=os.environ.get('W',os.path.expanduser('~/lwq')); R=W+'/ref'
b=open(R+'/clip.bin','rb').read(); S=4+16384*4; reg={struct.unpack_from('>i',b,i)[0]:i+4 for i in range(0,len(b),S)}
z=int(sys.argv[1]); P=[tuple(map(int,a.split(','))) for a in sys.argv[2:]]
def f(X,Y):
    o=reg.get((X>>6)<<8|Y>>6)
    if o is None: return -1
    return struct.unpack_from('>i',b,o+4*(z*4096+(X&63)*64+(Y&63)))[0]
M=[(1,0,0x1280180),(-1,0,0x1280108),(0,1,0x1280120),(0,-1,0x1280102)]
def comp(s,lim=60000):
    q=collections.deque([s]); seen={s}
    while q and len(seen)<lim:
        x,y=q.popleft()
        for dx,dy,m in M:
            t=(x+dx,y+dy)
            if t in seen: continue
            v=f(*t)
            if v==-1 or v&m: continue
            seen.add(t); q.append(t)
    return seen
C=[]
for p in P:
    if f(*p)==-1 or f(*p)&0x1280100: print(p,"BLOCKED"); continue
    for i,c in enumerate(C):
        if p in c: print(p,'= group',i); break
    else:
        c=comp(p); C.append(c); xs=[a for a,_ in c]; ys=[a for _,a in c]; print(p,'group',len(C)-1,'size',len(c),'x',min(xs),max(xs),'y',min(ys),max(ys))
