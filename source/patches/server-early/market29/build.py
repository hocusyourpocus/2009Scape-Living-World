from pathlib import Path
import sys, io, zipfile, json, shutil
d=Path(__file__).resolve().parent
w=d.parent
sys.path.insert(0,str(w/'zip28'))
import assemble as a
a.sys.dont_write_bytecode=True
source=w/'zip28'/'Source'/'V10.9.jar'
raw=source.read_bytes()
assert a.sha(raw)=='0FD4D9321B02CD5A9EF2A681752357F2A15C401D3A9E3158C8D3D561C4FFA0D9'
with zipfile.ZipFile(io.BytesIO(raw)) as jar:
 entries={n:jar.read(n) for n in jar.namelist()}
before=dict(entries)
chunks,repl=a.script_helpers()
orig=entries[a.TARGET]
parts=chunks(orig)
data=b''.join(p[1] for p in parts)
assert data==(w/'zip28/World28.js').read_bytes()
code=data.decode()
def swap(old,new):
 global code
 assert code.count(old)==1,old
 code=code.replace(old,new)
swap(' function closeEnough(p,n,s){',(d/'market.js').read_text().rstrip()+'\n function closeEnough(p,n,s){')
swap('Stand beside the garden supplier and finish fighting first.','Stand beside the supplier and finish fighting first.')
swap("  var until=G.getTicks()+100,used=false\n  var A=Java.extend(Act,{handle:function(player,b){",'''  var until=G.getTicks()+100,used=false
  var options=s.skill?['Show me your supplies.','Any tips for '+s.skill+'?','Goodbye.']:['Show me your farming supplies.','Which of your seeds grow here?','Goodbye.']
  var A=Java.extend(Act,{handle:function(player,b){''')
swap("   var lines=advice[s.type]||","   var lines=s.tips||advice[s.type]||")
swap("Api.sendDialogueOptions(p,'Garden supplier - '+s.type.toLowerCase()+' patch',Java.to(['Show me your farming supplies.','Which of your seeds grow here?','Goodbye.'],'java.lang.String[]'))","Api.sendDialogueOptions(p,s.skill?s.label:'Garden supplier - '+s.type.toLowerCase()+' patch',Java.to(options,'java.lang.String[]'))")
swap(' function bind(action,prior,run){',' function bind(action,prior,run,merchant){')
swap("  IL.add(id,2,Java.to([action]","  IL.add(merchant||id,2,Java.to([action]")
swap("  print('[Farm vendors] '+registered.size()+' suppliers, '+goods.length+' stock lines each')","  print('[Farm vendors] '+registered.size()+' suppliers, '+goods.length+' stock lines each')\n  openCounters(index,trade0,talk0)")
modules=[]
if 'charm' in sys.argv or 'final' in sys.argv:modules+=['../charms29/patch.py']
if 'summon' in sys.argv or 'final' in sys.argv:
 modules+=['../summon29/patch.py']
 if 'phoenix' in sys.argv:modules+=['../summon29/phoenix.py']
 code+='\n'+(w/'summon29/summon.js').read_text(encoding='utf-8-sig')+'\n'
assert '\0' not in code and max(map(ord,code))<=0xffff
sc=code.encode()
(d/'World29.js').write_bytes(sc)
n=(len(code)+len(parts)-1)//len(parts)
pieces=[code[i*n:(i+1)*n].encode() for i in range(len(parts))]
assert all(200<len(p)<65535 for p in pieces)
entries[a.TARGET]=repl(orig,parts,pieces)
a.invoke(entries,modules,{})
assert b''.join(p[1] for p in chunks(entries[a.TARGET]))==sc
changed={n for n,b in entries.items() if before.get(n)!=b}
print('Script chunks',len(parts),n,'Classes',sorted(changed))
result=a.rebuild(raw,entries,changed)
dest=(w/'release29/World29.jar') if 'final' in sys.argv else (d/'preview.jar')
dest.write_bytes(result)
print(dest.name,a.sha(result))

