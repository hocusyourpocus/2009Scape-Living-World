from pool import *
from transform import transform
import sys
name='core/game/system/command/sets/LocalEconomy.class'
data=z.read(name)
ps=chunks(data)
s=b''.join(p[1] for p in ps).decode()
s=transform(s)
if 'test' in sys.argv:
 s=s.replace("var lobby=new RZ(new Lobby('Local Clan Wars entry'", "var lobby=new RZ(new Lobby('Local Clan Wars entry'")
s=s.encode()
w=(len(s)+len(ps)-1)//len(ps)
b=repl(data,ps,[s[i*w:(i+1)*w] for i in range(len(ps))])
assert b''.join(p[1] for p in chunks(b))==s
dest=Path('Lab')/name
dest.parent.mkdir(parents=True,exist_ok=True)
dest.write_bytes(b)
print('Updated local tests only',len(b))
