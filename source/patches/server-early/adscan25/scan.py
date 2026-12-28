from zipfile import ZipFile
from pathlib import Path
z=ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith(('core/','content/')):continue
 b=z.read(n)
 a=n.rsplit('/',1)[-1]
 flags=[k for k in ['ChatMessage','sendChat','BankZone','inBank','isInBank','insideBank','bot_dialogue','Doubling money','Doubling Money','Selling ','Buying ','GrandExchangeZone','BankLocation'] if k.encode() in b]
 if flags or a in ('Entity.class','UpdateMasks.class','ChatMessage.class','MessageContext.class','LocalEconomy.class'):
  print(n,' '.join(flags))
  Path(a).write_bytes(b)

