from pathlib import Path
import zipfile,json,hashlib
records=json.loads(Path('movement2.json').read_text())+json.loads(Path('tele.json').read_text())
ch={e['path']:(Path('patched')/e['path']).read_bytes() for e in records}
with zipfile.ZipFile('untouched.jar') as z, zipfile.ZipFile('Lab/game/server.jar','w') as o:
 for r in records:
  assert hashlib.sha256(z.read(r['path'])).hexdigest().upper()==r['before']
  assert hashlib.sha256(ch[r['path']]).hexdigest().upper()==r['after']
 for e in z.infolist():
  o.writestr(e, ch[e.filename] if e.filename in ch else z.read(e))


