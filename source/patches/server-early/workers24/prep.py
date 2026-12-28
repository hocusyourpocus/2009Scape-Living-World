from pathlib import Path
import shutil,sqlite3,json,re,sys
root=Path.cwd()
assert root.name=='workers24'
lab=sys.argv[1] if len(sys.argv)>1 else 'Trial'
assert lab in ('Trial','Checks')
dest=Path(lab+'/game/data/eco/grandexchange.db')
assert dest.resolve().is_relative_to(root/lab)
shutil.copyfile('Market.db',dest)
if len(sys.argv)>2 and sys.argv[2]=='live':quit()
s=Path('../zip24/World24.js').read_text()
spec={int(k):list(map(int,v.split(','))) for k,v in re.findall(r'(\d+):\[(\d+,\d+,\d+,\d+)\]',s[:s.index('function isMerchant(')])}
print('prices',len(spec))
db=sqlite3.connect(dest)
d=json.loads(db.execute('select state from hybrid_world_v2').fetchone()[0])
d['settings'].update(industry=1,cycle=0,schedule=0,demand=0,merchants=1,castle=1,population=40,worldTarget=0,boats=0,pits=0,duels=0,trawl=0,vets=0,reserve=0)
d['gp']=10000000
for i,w in enumerate(d['workers']):
 w.update(pos=0,phase='bank',load=0,cargo=0,bank=0,paid=0,until=0,trips=0,units=0,cash=100000,hold={},activity='Starting')
for k,a in d['items'].items():
 a.update(p=a['base'])
 if int(k) in spec:
  price,cap,_,_=spec[int(k)]
  qty=max(cap//2,1)
  if k in ('373','1777','385','554'):qty=cap-1
  db.execute('update bot_offers set amount=? where item_id=?',(qty,int(k)))
  if not db.execute('select 1 from bot_offers where item_id=?',(int(k),)).fetchone():db.execute('insert into bot_offers(item_id,amount) values(?,?)',(int(k),qty))
db.execute('update hybrid_world_v2 set state=? where id=1',(json.dumps(d,separators=(',',':')),))
db.commit();db.close()
