from pathlib import Path
import re
for n in range(1,15):
 p=Path('out/TeleportManager$TeleportType$'+str(n)+'$1.log')
 if not p.exists():p=Path('out/TeleportManager$TeleportType$'+str(n)+'.log')
 d=p.read_text()
 print(n,' '.join(sorted({x.rsplit(' ',1)[-1] for x in re.findall(r'@\d+ [\w$]+ \w+ (?=\()',d) if 'setTeleport' in x})),re.findall('ldc @\\d+ (.*)',d)[:9],[(k,d.count(k)) for k in ('setTeleportLocation','setLocation','getInventory','getEquipment','getAttribute') if k in d])
