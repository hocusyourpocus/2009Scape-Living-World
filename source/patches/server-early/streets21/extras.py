exec(script('add21.py'))
s+='\n'+script('../shop21/shopkeepers21.js')
def imports21(folder,manifest):
 for e in json.loads(Path(folder,manifest).read_text()):
  p=e['path']
  raw=(Path(folder)/'patched'/p).read_bytes()
  with zipfile.ZipFile(jar) as z:assert digest(z.read(p))==e['before'] and digest(raw)==e['after']
  native(p,raw)
imports21('.','movement2.json')
exec(script('vendors.py'))

exec(script('activities.py'))
exec(script('finalize.py'))
exec(script('garden.py'))
