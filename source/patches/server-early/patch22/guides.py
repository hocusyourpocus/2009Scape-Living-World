from pathlib import Path
import re
docs=[*Path('../full16/AllInOne').glob('*.html'),*Path('../re17/Encounters').glob('*.html')]
for p in docs:
 t=p.read_text(encoding='utf8')
 print(p.name,sorted(set(re.findall(r'href="([^"#]+)',t)))[:35])
 print(re.findall(r'.{0,25}(?:Install.cmd|Uninstall.cmd|V8|V9|README.txt).{0,55}',t)[:6])
