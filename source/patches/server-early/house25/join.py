from pathlib import Path
import sys,importlib.util,os,json,contextlib
root=Path.cwd()
js=['speech.py','../guards25/patch.py','../traps25/transform.py']
native=['speech.py','../options25/patch.py','../basement25/navigation25.py']
s=(root/'World24.js').read_bytes().decode('utf8')
for k,f in enumerate(js):
    f=(root/f).resolve()
    print('Apply',f.parent.name,f.name)
    key='mix'+str(k)
    m=importlib.util.spec_from_file_location(key,f)
    o=importlib.util.module_from_spec(m)
    sys.modules[key]=o
    with contextlib.chdir(f.parent):
        m.loader.exec_module(o)
        s=o.transform(s)
dest=root.parent/'zip25'
(dest/'World25.js').write_bytes(s.encode())
(dest/'mods.json').write_text(json.dumps([os.path.relpath((root/f).resolve(),dest).replace(chr(92),'/') for f in native],indent=2))
print(len(s))

