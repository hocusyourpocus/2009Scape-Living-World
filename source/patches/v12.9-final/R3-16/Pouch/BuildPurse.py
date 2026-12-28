"""Compile the local F6 fix into an exact R3 + 1.6 test pair with JDK 11."""
from pathlib import Path
import hashlib, json, os, subprocess as sp, sys
from zipfile import ZipFile, ZIP_DEFLATED
root=Path(__file__).resolve().parent
jar=Path(sys.argv[1]).resolve(strict=True)
jdk=Path(sys.argv[2]).resolve(strict=True)
def sha(data):return hashlib.sha256(data).hexdigest()
input_sha=sha(jar.read_bytes())
if input_sha!='6f85f5056b8b3dff5ac4bfdcc58037d2ecc4af6406883e58a929f4b024b9d521':
    raise RuntimeError('Use the exact combined R3 and 1.6 test client.')
built=root/'build'
built.mkdir(exist_ok=True)
sp.run([jdk/'javac.exe','-proc:none','-encoding','UTF-8','-cp',jar,'-d',built,root/'Purse16.java'],check=True,cwd=root)
replaced={}
target=root/'client.jar'
with ZipFile(jar) as origin,ZipFile(target,'w',compression=ZIP_DEFLATED,compresslevel=2) as out:
    names=origin.namelist()
    assert len(names)==len(set(names))
    for entry in origin.infolist():
        name=entry.filename
        raw=origin.read(entry)
        if name.startswith('rt4/Purse16$') or name=='rt4/Purse16.class':
            if name.endswith('.class'):
                new=(built/name).read_bytes()
                if raw!=new:
                    replaced[name]=dict(before=sha(raw),after=sha(new))
                raw=new
        entry.date_time=(1980,1,1,0,0,0)
        out.writestr(entry,raw,compress_type=ZIP_DEFLATED,compresslevel=2)
with ZipFile(jar) as src,ZipFile(target) as dst:
    assert src.namelist()==dst.namelist() and dst.testzip() is None
    for n in names:
        want=(built/n).read_bytes() if n in replaced else src.read(n)
        if want!=dst.read(n):raise RuntimeError(n)
assert 'rt4/Purse16.class' in replaced
output=sha(target.read_bytes())
result=dict(client_input=input_sha,client_output=output,files=len(names),edits=replaced,source=sha((root/'Purse16.java').read_bytes()))
(root/'manifest.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
print('Client SHA-256',output)
print('Total entries',len(names))
print('Updated',*list(replaced))
