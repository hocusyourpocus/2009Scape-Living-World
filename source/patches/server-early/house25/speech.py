"""Patch the public-chat mask only, before either queue accepts the packet."""
from pathlib import Path
import hashlib,json,struct,re
BASE='2795DC0FC0C5E63C35B5215DBB8A955F44469C5DC32640BAD72593DF26D9DEDF'
U='core/game/world/update/UpdateMasks'
G='core/game/world/update/MarketSpeech25'
E='core/game/node/entity/Entity'
P='core/game/node/entity/player/Player'
L='core/game/world/map/Location'
F='core/game/world/update/flag/EntityFlag'
C='core/game/world/update/flag/context/ChatMessage'
S='java/lang/String'
R='java/util/regex/Pattern'
W='java/util/regex/Matcher'
SIG=f'(L{U};L{F};Ljava/lang/Object;)Z'
DM=f'(L{P};)Z'
# Deliberately preserve direct replies, hints and conversation about market prices.
pattern=(r"(?is)(?:^\s*(?:(?:flash[123]|wave2?|shake|scroll|slide|glow[123]|red|green|cyan|purple|white|yellow):\s*)*"
 r"(?:selling\b|buying\b(?!\s+runes from aubury)|(?:buy|sell)\s*[:>]|wts\b|wtb\b|doubling\s+(?:coins|money|gp|gold)|trimming\s+armou?r|anyone selling\b)"
 r"|\b(?:let'?s\s+barter|trading\s+(?:runes|in Varrock Square)|for an epic trade|need more arrows,.*plenty to spare|cutting high-level gems for free|dancing for coins|building snow men for gp)\b"
 r"|\b(?:bank\s*sale|b sale|for sale|trade me\b|(?:want to|wanna)\s+buy\b|will pay top price\b|selling\s+supplies\?))")
def h(x):return struct.pack('>H',x)
def i(x):return struct.pack('>I',x)
def b(x):return bytes([x])
class Pool:
 def __init__(self,start=1):self.start=start;self.rows=[];self.m={}
 def add(self,a):
  if a not in self.m:self.m[a]=h(self.start+len(self.rows));self.rows.append(a)
  return self.m[a]
 def utf(self,x):
  data=x.encode('ascii');return self.add(b(1)+h(len(data))+data)
 def cls(self,x):return self.add(b(7)+self.utf(x))
 def string(self,x):return self.add(b(8)+self.utf(x))
 def member(self,t,owner,name,sig):return self.add(b(t)+self.cls(owner)+self.add(b(12)+self.utf(name)+self.utf(sig)))
 def field(self,*a):return self.member(9,*a)
 def call(self,*a):return self.member(10,*a)
 def serialize(self):return h(self.start+len(self.rows))+b''.join(self.rows)
class Code:
 def __init__(self):self.data=bytearray();self.todo=[];self.labels={}
 def emit(self,*chunks):
  for c in chunks:self.data.extend(b(c) if isinstance(c,int) else c)
 def jump(self,op,to):
  self.todo.append((len(self.data),to));self.emit(op,b'\0\0')
 def mark(self,l):
  assert l not in self.labels;self.labels[l]=len(self.data)
 def finish(self):
  for loc,label in self.todo:struct.pack_into('>h',self.data,loc+1,self.labels[label]-loc)
  return bytes(self.data)
def synth(rects):
 p=Pool();cls=p.cls(G);obj=p.cls('java/lang/Object');methods=[]
 def add(c,name,sig,stack,locals):
  data=c.finish()
  code=h(stack)+h(locals)+i(len(data))+data+h(0)+h(0)
  methods.append(h(8 if name=='<clinit>' else 9)+p.utf(name)+p.utf(sig)+h(1)+p.utf('Code')+i(len(code))+code)
 fid=p.field(G,'ads','L'+R+';')
 field=h(0x1a)+p.utf('ads')+p.utf('L'+R+';')+h(0)
 c=Code();c.emit(19,p.string(pattern),184,p.call(R,'compile','(Ljava/lang/String;)L'+R+';'),179,fid,177)
 add(c,'<clinit>','()V',1,0)
 c=Code()
 c.emit(42);c.jump(198,'no')
 c.emit(42,182,p.call(P,'getLocation','()L'+L+';'),76,43);c.jump(198,'no')
 for j,prop in enumerate('XYZ'):
  c.emit(43,182,p.call(L,'get'+prop,'()I'),54,2+j)
 for j,(x,y,r,s,z,label) in enumerate(rects):
  assert 0<=x<=r<16384 and 0<=y<=s<16384 and z in range(4)
  for slot,val,op in ((2,x,161),(2,r,163),(3,y,161),(3,s,163),(4,z,160)):
   c.emit(21,slot,17,h(val));c.jump(op,j)
  c.emit(4,172);c.mark(j)
 c.mark('no');c.emit(3,172)
 add(c,'inMarket',DM,2,5)
 c=Code()
 c.emit(42,182,p.call(U,'isUpdating','()Z'));c.jump(154,'yes')
 c.emit(43,178,p.field(F,'Chat','L'+F+';'));c.jump(165,'chat')
 c.emit(43,178,p.field(F,'ForceChat','L'+F+';'));c.jump(166,'no')
 c.mark('chat');c.emit(42,182,p.call(U,'getOwner','()L'+E+';'),78,45,193,p.cls(P));c.jump(153,'no')
 c.emit(45,192,p.cls(P),182,p.call(P,'isArtificial','()Z'));c.jump(153,'no')
 c.emit(44,193,p.cls(C));c.jump(153,'plain')
 c.emit(44,192,p.cls(C),182,p.call(C,'getText','()Ljava/lang/String;'),77);c.jump(167,'text')
 c.mark('plain');c.emit(44,193,p.cls(S));c.jump(153,'no')
 c.mark('text');c.emit(44);c.jump(198,'no')
 c.emit(178,fid,44,192,p.cls(S),182,p.call(R,'matcher','(Ljava/lang/CharSequence;)L'+W+';'),182,p.call(W,'find','()Z'));c.jump(153,'no')
 c.emit(45,192,p.cls(P),184,p.call(G,'inMarket',DM));c.jump(154,'no')
 c.mark('yes');c.emit(4,172);c.mark('no');c.emit(3,172)
 add(c,'skip',SIG,2,4)
 return bytes.fromhex('cafebabe00000031')+p.serialize()+h(0x31)+cls+obj+h(0)+h(1)+field+h(len(methods))+b''.join(methods)+h(0)
def patch(entries):
 banks=json.loads(Path('markets.json').read_text(encoding='utf-8-sig'))
 raw=entries[U+'.class']
 assert hashlib.sha256(raw).hexdigest().upper()==BASE
 assert struct.unpack_from('>H',raw,8)[0]==323 and G+'.class' not in entries
 p=Pool(323)
 # Replace the original updating.get() test with the same check plus the
 # speech policy. Keep stack height, instruction span, original return and frames.
 old=bytes.fromhex('2ab4002cb6007999000503ac')
 assert raw.count(old)==1 and raw.find(old)==6777
 new=bytes.fromhex('2a2b2cb8')+p.call(G,'skip',SIG)+b(0)+old[7:]
 assert len(new)==len(old)
 raw=raw.replace(old,new)
 import runpy
 mod=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24/patch.py'))['Mod'](raw)
 last=mod.end
 data=p.serialize()
 entries[U+'.class']=raw[:8]+data[:2]+raw[10:last]+data[2:]+raw[last:]
 entries[G+'.class']=synth(banks)
def transform(s):
 def ch(a,t):
  nonlocal s
  assert s.count(a)==1,(a,s.count(a))
  s=s.replace(a,t)
 ch('function sendLine(r,t){',"""var market25=J('core.game.world.update.MarketSpeech25')
function canAdvertise25(r){return !!(r&&r.b&&r.b.isActive()&&market25.inMarket(r.b))}
function sendLine(r,t){""")
 ch("if(isMerchant(r.index))msg=choose(['Anyone selling supplies?',","if(isMerchant(r.index))msg=choose([canAdvertise25(r)?'Anyone selling supplies?':'Taking the long way back.',")
 ch("c.tradeAt=step5+300;var r=nearest6(p,true)\n if(r&&r.w.home6.stock)sendLine(r,'Selling '+itemName(jobs[r.w.job][1])+'. Right-click Trade with me.')","""var r=locals(p).filter(function(v){return v.index===-2&&v.d<=6&&v.w&&v.w.home6&&v.w.home6.stock>0&&canAdvertise25(v)}).sort(function(u,v){return u.d-v.d})[0]
 if(r&&sendLine(r,'Selling '+itemName(jobs[r.w.job][1])+'. Right-click Trade with me.'))c.tradeAt=step5+300
 else c.tradeAt=step5+15""")
 return s

