import re,pathlib
for prefix in ('Modern','Lunar'):
 s=pathlib.Path('out',prefix+'Listeners.log').read_text().split('METHOD defineListeners ')[1].split('METHOD ')[0]
 for m in re.finditer(r'new @\d+ '+prefix+r'Listeners\$defineListeners\$(\d+)\n',s):
  cl=m[1]; context=s[:m.start()].strip().splitlines()[-4:]
  q=pathlib.Path('out',prefix+'Listeners$defineListeners$'+cl+'.log').read_text()
  if 'teleport' not in q.lower():continue
  print(prefix,cl,context[-4].strip(),[j.split()[-1] for j in q.splitlines() if any(k in j for k in ['sipush ','bipush '])], list(dict.fromkeys(re.findall(r' (?:\S*[Tt]eleport\S*|[tT]ele\S*|quest\S*) ',q))))


