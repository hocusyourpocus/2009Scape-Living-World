from pathlib import Path
import sys,json
root=Path(__file__).resolve().parent.parent
src=(root/'zip26/World26.js').read_bytes().decode()
def rev(a,b):
 global src
 assert src.count(a)==1, (a[:100],src.count(a))
 src=src.replace(a,b)
def span(a,b,change):
 global src
 start=src.index(a); end=src.index(b,start+len(a))
 src=src[:start]+change+src[end:]
rev('function menu9(p,title,labels,chooseAction){',(root/'pouch27/core.js').read_text()+'\nfunction menu9(p,title,labels,chooseAction){')
if Path('hooks.py').exists():exec(Path('hooks.py').read_text())
out=root/'zip27'
(out/'World27.js').write_bytes(src.encode())
(out/'mods.json').write_text(json.dumps(['../'+n+'/patch.py' for n in ['pouch27']+sys.argv[1:]]))

