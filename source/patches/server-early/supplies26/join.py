from pathlib import Path
import sys,json
import ge
import importlib.util,contextlib
here=Path.cwd()
dest=here.parent/'zip26'
stock=json.loads(Path('stock.json').read_text(encoding='utf-8-sig'))
s=ge.transform((here.parent/'zip25'/'World25.js').read_bytes().decode(),stock)
js=['menus.py']
native=['../supplies26/stats.py']
for k,f in enumerate(js):
    f=(here/f).resolve()
    key='mix'+str(k)
    m=importlib.util.spec_from_file_location(key,f)
    o=importlib.util.module_from_spec(m)
    sys.modules[key]=o
    with contextlib.chdir(f.parent):
        m.loader.exec_module(o)
        s=o.transform(s)
(dest/'World26.js').write_bytes(s.encode())
(dest/'mods.json').write_text(json.dumps(native))
print('Build',len(stock),'items',len(s),'bytes')

