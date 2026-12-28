import sqlite3, json, shutil,sys
from pathlib import Path
assert Path.cwd().name=='farm23'
target=Path('Checks/game/data/eco/grandexchange.db')
assert target.resolve().is_relative_to(Path.cwd()/'Checks')
shutil.copyfile('Market.db', target)
c=sqlite3.connect(target)
s=json.loads(c.execute('select state from hybrid_world_v2').fetchone()[0])
w=s['workers'][32]
s['settings'].update(cycle=0,schedule=0,demand=0,worldTarget=0,boats=0,pits=0,duels=0,trawl=0,vets=0,reserve=0)
w.update(pos=1,phase='work',load=45,cargo=0,bank=0,until=s['seconds']+12)
if len(sys.argv)>1 and sys.argv[1]=='home':w.update(pos=0,phase='home',load=0,cargo=17,until=s['seconds']+6)
c.execute('update hybrid_world_v2 set state=? where id=1',(json.dumps(s,separators=(',',':')),))
c.execute('update bot_offers set amount=0 where item_id=314')
c.commit()
print('Staged',w['phase'],w['load'],w['cargo'],c.execute('select amount from bot_offers where item_id=314').fetchone())
c.close()
