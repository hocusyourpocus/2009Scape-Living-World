from pathlib import Path
s=Path('../streets21/World21.js').read_bytes().decode()
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
change("[[3243,3271,0],[3239,3294,0]]","[[3229,3300,0],[3234,3297,0]]")
change("['Poultry keeper',314,45,{},0,8,null,827,0]","['Poultry keeper',314,45,{},0,8,null,0,0]")
change("return {monitor:monitor,sites:stations,usable:usable,ready:ready","return {touch:touch,monitor:monitor,sites:stations,usable:usable,ready:ready")
change('function processWorkers(){',Path('flock.js').read_text().strip()+'\n\nfunction processWorkers(){')
change("if(!metal20.ready(w,v,i,key,now)||","if(i===32&&!farm23.ready(w,v,key,now))return\n if(!metal20.ready(w,v,i,key,now)||")
change("else w.activity='Heading to work'","else w.activity=i===32?'Looking for the flock':'Heading to work'")
change("w.activity='Taking '+w.cargo+' '+itemName(jobs[i][1])+' to the bank'","w.activity=i===32?'Taking feathers to the coop':'Taking '+w.cargo+' '+itemName(jobs[i][1])+' to the bank'")
change("w.activity=w.bank?'Waiting to sell '+w.bank:'Banking'","w.activity=w.bank?'Waiting to sell '+w.bank:(i===32?'Sorting feathers at the coop':'Banking')")
change("w.phase='bank';w.until=now+6+6*((w.trips+i)%3)","w.phase='bank';w.until=now+(i===32?12+6*floor(Math.random()*4):6+6*((w.trips+i)%3))")
change("if(metal20.sites[i])key='out';dest=path[1]","if(i===32||metal20.sites[i])key='out';dest=path[1]")
change("if(closeTo(pos,dest,0)){","if(i===32){farm23.walk(w,v,key,time);return}\n if(closeTo(pos,dest,0)){")
Path('World23.js').write_bytes(s.encode())
p=Path('Setup.template')
p.write_text(p.read_text().replace('the original Windows build, V8, V9, V10, V10.1 and V10.2','V10.3 only (Patch 01 or standalone)'))

