exec(open('static.py').read().split('totals=')[0])
for k in z.namelist():
 if not k.endswith('.class') or not any(t in k for t in ['UllekListeners','TravelToKeldagrimPulse','TravelFromKeldagrimPulse','GnomeCopterActivity','WildernessCourse$handlePipe$1']):continue
 b=z.read(k)
 refs,methods=whole(b)
 for (m,ix),c in methods.items():
  if m in ('<init>','<clinit>','invokeSuspend') or 'Gnome' in k and m not in ('pulse','landGnomeCopter','start'):continue
  R=[(q.start(),refs[u(q[1],0)].split('(')[0].split('/')[-1]) for q in invoke.finditer(c) if u(q[1],0) in refs]
  if len(R)<3:continue
  coords=[(x.start(),u(x[1],0),u(x[2],0),x[3][0]-3 if x[3] else 0)for x in literal.finditer(c) if '/Location' in refs.get(u(x[5],0),'')]
  print(k.split('/')[-1],m,str(coords)[:180]);print(' '.join(str(t)+'.'+f for t,f in R)[:1200])

