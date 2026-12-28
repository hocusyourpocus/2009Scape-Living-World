from patch import *
with zipfile.ZipFile('../zip27/Source/V10.8.jar') as z:
 entries={n:z.read(n) for n in z.namelist()}
with zipfile.ZipFile('../zip26/Source/V10.7.jar') as z:
 for n,b in entries.items():
  if b'svc27' in b:entries[n]=z.read(n)
edits=patch(entries)
Path('edits.tsv').write_text('\n'.join('\t'.join(map(str,row)) for row in edits))
targets=sorted({e[0][:-6].replace('/','.') for e in edits})
Path('econ/targets.js').write_text('var targets='+str(targets))
print(len(edits),'sites',len(targets),'classes')
with zipfile.ZipFile('Lab/game/server.jar','w',zipfile.ZIP_DEFLATED,compresslevel=1) as out:
 for n,b in entries.items():out.writestr(n,b)
