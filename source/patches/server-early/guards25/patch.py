from pathlib import Path
def transform(s):
 marker='// Host-only, instance-scoped dungeon switch and throne room lever.'
 assert s.count(marker)==1
 b=Path(__file__).resolve().parent
 s=s.replace(marker,b.joinpath('guards.js').read_text('ascii')+'\n'+marker)
 s=s.replace("if(p.getAttribute(active)&&p.getAttribute(where)===region){off(p);msg(p,'The dungeon challenge has ended.');return}","if(p.getAttribute(active)&&p.getAttribute(where)===region){guard25.stop(p);off(p);msg(p,'The dungeon challenge has ended.');return}")
 s=s.replace("  var token=new java.lang.Object()\n  p.setAttribute(active,java.lang.Boolean.TRUE);p.setAttribute(where,region);p.setAttribute(counter,token)","  var token=new java.lang.Object()\n  guard25.stop(p)\n  p.setAttribute(active,java.lang.Boolean.TRUE);p.setAttribute(where,region);p.setAttribute(counter,token)")
 i=s.index('  var End=Java.extend(Pulse,{pulse:function(){',s.index(' function challenge(p,o){'))
 j=s.index("  msg(p,'Dungeon challenge started.",i)
 s=s[:i]+"""  var game=guard25.start(p,h,region,token)
  if(!game){off(p);return}
  var End=Java.extend(Pulse,{pulse:function(){
   try{
    if(p.getAttribute(counter)!==token){guard25.stop(p,game);return true}
    if(!present(p,h,region)||!guard25.tick(game)){guard25.stop(p,game);off(p);return true}
    return false
   }catch(e){guard25.stop(p,game);off(p);err2('house-challenge',e);return true}
  }})
  GW.getPulser().submit(new End(1))
"""+s[j:]
 i=s.index("   if(!matchMode(owner)){p.sendMessage('The treasure chest")
 # Replace only the body of chest, retaining the five original scenery bindings.
 j=s.index('\n }',i)
 s=s[:i]+"""   return guard25.chest(p,o,op,owner,hm)"""+s[j:]
 for check in ['guard25.stop(p);off(p);','guard25.stop(p)\n  p.setAttribute(active','guard25.start(p,h,region,token)','guard25.chest(']:assert check in s,check
 return s

if __name__=='__main__':
 exec(Path('../trade19/patchB.py').read_text().split('with zipfile.ZipFile(')[0])
 local='core/game/system/command/sets/LocalEconomy.class'
 with zipfile.ZipFile('Lab/game/server.jar') as z: data=z.read(local)
 parts=chunks(data)
 s=b''.join(p[1] for p in parts).decode()
 s=transform(s)
 width=(len(s)+len(parts)-1)//len(parts)
 out=repl(data,parts,[s[i*width:(i+1)*width].encode() for i in range(len(parts))])
 with zipfile.ZipFile('Lab/game/demo.jar','w',zipfile.ZIP_DEFLATED) as f:f.writestr(local,out)

