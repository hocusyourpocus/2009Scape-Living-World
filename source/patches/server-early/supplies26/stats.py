from pathlib import Path
import hashlib,runpy,json
Mod=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))['Mod']
def patch(entries):
 k='core/game/ge/GrandExchange$Companion'
 s='java/lang/String'
 raw=entries[k+'.class']
 assert hashlib.sha256(raw).hexdigest()=='2121834745ab6271f90bb1c808a8da025b35fa7e680473657b3525f9cca1852b'
 c=Mod(raw);sig='(IZ)Ljava/lang/String;'
 ids=sorted(item['id'] for item in json.loads(Path('stock.json').read_text(encoding='utf-8-sig')))
 assert len(ids)==138
 old=c.codes['getOfferStats'][2]
 assert old[-1]==176
 # Keep native sell-side demand and the list of current player asks.
 c.method('statsFinite26',sig,[old],2,4)
 check=['1c',(0x9a,'native')]
 for i in ids:
  check+=['1b11',i,(0x9f,'supply')]
 cat=c.call(s,'concat','(Ljava/lang/String;)Ljava/lang/String;')
 orig=c.call(k,'statsFinite26',sig)
 c.replace('getOfferStats',check+['native:','2a1b1cb7',orig,'b0',
   'supply:','2a1b1cb7',orig,'13',c.string('Bot Stock: .*'),
   '13',c.string('Supply: <col=FFFFFF>Unlimited</col>   Price: <col=FFFFFF>'),
   '2a1b03b6',c.call(k,'getRecommendedPrice','(IZ)I'),'b8',c.call(s,'valueOf','(I)Ljava/lang/String;'),
   'b6',cat,'13',c.string('</col>'),'b6',cat,
   'b6',c.call(s,'replaceFirst','(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;'),'b0'],3)
 entries[k+'.class']=c.emit()

