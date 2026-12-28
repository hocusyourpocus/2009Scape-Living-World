exec(open('static.py').read().split('totals=')[0])
for k in z.namelist():
 if not k.endswith('.class') or not any(t in k for t in ['TrollheimPlugin.class','TrollStrongholdListener$defineListeners$unlockGodricCellDoor$1','UllekListeners$defineListeners$4','TouristTrapPlugin$5','LostCityListeners$defineListeners$1$1','TravelToKeldagrimPulse','TravelFromKeldagrimPulse','GnomeCopterActivity.class','WildernessCourse$handlePipe$1','WaterfallPlugin.class','BarbarianOutpostCourse$getSwimPulse$1']):continue
 b=z.read(k)
 refs,methods=whole(b)
 for (m,ix),c in methods.items():
  for mat in literal.finditer(c):
   ref=refs.get(u(mat[5],0),'')
   if '/Location' not in ref or not ('<init>' in ref or '.create' in ref):continue
   x=u(mat[1],0);y=u(mat[2],0);plane=mat[3][0]-3 if mat[3] else 0
   if x not in [3228,2511,2452,3162,2942,2911,3278,3419,2907,2892,2906,2823,3004,2545]:continue
   print(k.split('/')[-1],m,mat.start(),x,y,plane)
   print([(q.start()-mat.start(),refs[u(q[1],0)].split('(')[0].split('/')[-1]) for q in invoke.finditer(c) if u(q[1],0) in refs and mat.start()-12<=q.start()<mat.start()+95][:12])

