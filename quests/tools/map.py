"""m.py x y z [halfw halfh]: ASCII walk map plus named scenery/npcs with ids. # blocked, . open, | - walls, ~ no floor"""
import sys,struct,json,collections
x,y,z=map(int,sys.argv[1:4]); w=int(sys.argv[4]) if len(sys.argv)>4 else 25; h=int(sys.argv[5]) if len(sys.argv)>5 else w
import os; W=os.environ.get('W',os.path.expanduser('~/lwq')); R=W+'/ref'
b=open(R+'/clip.bin','rb').read(); S=4+16384*4; reg={struct.unpack_from('>i',b,i)[0]:i+4 for i in range(0,len(b),S)}
def f(X,Y):
    o=reg.get((X>>6)<<8|Y>>6)
    if o is None: return None
    return struct.unpack_from('>i',b,o+4*(z*4096+(X&63)*64+(Y&63)))[0]
ob={l.split('\t')[0]:l.rstrip('\n').split('\t') for l in open(R+'/obj.tsv')}
names=collections.OrderedDict(); mark={}
for l in open(R+'/loc.tsv'):
    i,X,Y,Z,t=l.split('\t'); X=int(X);Y=int(Y)
    if int(Z)==z and abs(X-x)<=w and abs(Y-y)<=h:
        r=ob.get(i)
        if r and (r[1]!='null' or r[3]!='null'):
            names.setdefault((i,r[1],r[3],r[4]),set()).add((X,Y)); mark[(X,Y)]='o'
npc=collections.defaultdict(list)
N={l.split('\t')[0]:l.split('\t')[1] for l in open(R+'/npc.tsv')}
for e in json.load(open(W+'/game/data/configs/npc_spawns.json')):
    for q in e['loc_data'].split('-{'):
        q=q.strip('{}- ')
        if not q: continue
        X,Y,Z=[int(v) for v in q.split(',')[:3]]
        if Z==z and abs(X-x)<=w and abs(Y-y)<=h: npc[(e['npc_id'],N.get(e['npc_id']))].append((X,Y)); mark[(X,Y)]='N'
if '-q' not in sys.argv:
  for Y in range(y+h,y-h-1,-1):
    s=''
    for X in range(x-w,x+w+1):
        v=f(X,Y)
        c='~' if v is None or v==-1 else '#' if v&(0x100|0x200000|0x40000) else '|' if v&0x88 else '-' if v&0x22 else '.'
        if (X,Y) in mark: c={'o':'o','N':'N'}[mark[(X,Y)]] if c not in '#~' or mark[(X,Y)]=='N' else 'O'
        s+=c
    print(Y,s)
  print('x from',x-w,'to',x+w)
for k,v in names.items(): 
    if k[3].replace('null','').strip('[], ') or k[2]!='null': print(*[str(q)[:70] for q in k],sorted(v)[:8],len(v))
for k,v in npc.items(): print('NPC',*k,v[:6])
