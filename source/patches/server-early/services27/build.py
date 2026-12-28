from patch import *
with zipfile.ZipFile('../zip27/Source/V10.8.jar') as z:
 entries={n:z.read(n) for n in z.namelist()}
 if b'svc27Owner' not in entries[L+'.class']:
  edits=patch(entries)
  Path('edits.tsv').write_text('\n'.join('\t'.join(map(str,row)) for row in edits))
  targets=sorted({e[0][:-6].replace('/','.') for e in edits})
  Path('econ/targets.js').write_text('var targets='+str(targets))
  print(len(edits),'sites',len(targets),'classes')
  with zipfile.ZipFile('Lab/game/server.jar','w',zipfile.ZIP_DEFLATED,compresslevel=1) as out:
   for n,b in entries.items():out.writestr(n,b)
 else:print('already patched')
