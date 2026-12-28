from pathlib import Path
import runpy
tools=runpy.run_path(str(Path(__file__).resolve().parents[1]/'house25/speech.py'))
Pool,Code,h,i=[tools[k] for k in ('Pool','Code','h','i')]
C='core/game/system/MoneyPouch'
P='Lcore/game/node/entity/player/Player;'
F='kotlin/jvm/functions/Function4'
S='Ljava/lang/String;'
def patch(entries):
 p=Pool();cls=p.cls(C);obj=p.cls('java/lang/Object');methods=[]
 fid=p.field(C,'handler','L'+F+';')
 field=h(0x49)+p.utf('handler')+p.utf('L'+F+';')+h(0)
 for name,params,ret in [('open','','V'),('snapshot','',S),('restore',S,'V'),('give','I'+S,'Z'),('take','I'+S,'Z'),('deposit','I','Z'),('withdraw','I','Z')]+[(a,'','Z') for a in ['auto','enabled','toggle']]+[(a,'','I') for a in ['balance','available','room']]:
  sig='('+P+params+')'+ret
  c=Code()
  c.emit(178,fid);c.jump(198,'offline')
  c.emit(178,fid,42,19,p.string(name),27 if params.startswith('I') else 3,184,p.call('java/lang/Integer','valueOf','(I)Ljava/lang/Integer;'),44 if params=='I'+S else 43 if params==S else 1,185,p.member(11,F,'invoke','('+'Ljava/lang/Object;'*4+')Ljava/lang/Object;'),5,0)
  if ret=='V':c.emit(87,177)
  elif ret==S:c.emit(192,p.cls('java/lang/String'),176)
  else:c.emit(192,p.cls('java/lang/Number'),182,p.call('java/lang/Number','intValue','()I'),172)
  c.mark('offline')
  if ret=='V':c.emit(177)
  elif ret==S:c.emit(19,p.string(''),176)
  else:c.emit(3,172)
  data=c.finish()
  code=h(5)+h(3)+i(len(data))+data+h(0)+h(0)
  methods.append(h(0x29)+p.utf(name)+p.utf(sig)+h(1)+p.utf('Code')+i(len(code))+code)
 assert C+'.class' not in entries
 entries[C+'.class']=bytes.fromhex('cafebabe00000031')+p.serialize()+h(0x31)+cls+obj+h(0)+h(1)+field+h(len(methods))+b''.join(methods)+h(0)

