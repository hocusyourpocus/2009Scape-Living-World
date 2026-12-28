var xDbg=0;
var xq=[],xp=[],xr=[],xDone=0,xFile=String(java.lang.System.getProperty('lab.links'));
var XR=J('core.game.world.map.RegionManager'),XP=J('core.net.packet.PacketProcessor'),XA=J('core.net.packet.in.Packet$SceneryAction'),XI=J('core.cache.def.impl.SceneryDefinition');
function xKind(o){o=String(o).toLowerCase();if(o==='climb-up'||o==='climb-out'||o==='ascend')return 1;if(o==='climb-down'||o==='descend')return 2;if(/^(enter|exit|climb|leave|pass|pass-through)$/.test(o))return 5;return 0}
function xStands(j){
 try{J('core.game.world.map.Region').load(XR.forId(((j.x>>6)<<8)|(j.z>>6)))}catch(e){}var o=XR.getObject(j.p,j.x,j.z,j.id);if(!o)return null;
 var d=o.getDefinition(),w=d.sizeX||1,h=d.sizeY||1;if(o.getRotation()%2){var q=w;w=h;h=q}
 var a=[],bad=[];for(var x=-1;x<=w;x++)for(var z=-1;z<=h;z++){var inX=x>=0&&x<w,inZ=z>=0&&z<h;if(!inX&&!inZ)continue;
  var l=new L(j.x+x,j.z+z,j.p);var g=false;try{g=XR.isTeleportPermitted(l)}catch(e){}(g?a:bad).push(l)}
 if(!a.length)a=bad;
 a.sort(function(m,n){return (m.getX()-j.x)*(m.getX()-j.x)+(m.getY()-j.z)*(m.getY()-j.z)-(n.getX()-j.x)*(n.getX()-j.x)-(n.getY()-j.z)*(n.getY()-j.z)});
 return a}
function xNew(){var b;try{b=new (J('core.game.bots.AIPlayer'))(new L(3222,3218,0))}catch(e){return null}b.setAttribute('tutorial:complete',java.lang.Boolean.TRUE);for(var k=0;k<24;k++)try{b.getSkills().setStaticLevel(k,99);b.getSkills().setLevel(k,99)}catch(e){}return b}
function xFresh(s){if(s.used){try{s.b.clear()}catch(e){labSay('CLR',String(e))}s.b=null;s.used=false}if(!s.b)s.b=xNew();return !!s.b}
function xGo(s){
 if(!xFresh(s)){s.wait=true;return}s.wait=false;
 var p=s.b;p.getPulseManager().clear();try{p.getLocks().unlock()}catch(e){try{p.unlock()}catch(f){}}
 try{p.getInterfaceManager().close();p.getDialogueInterpreter().close()}catch(e){}
 for(;;){
  if(!s.j){s.j=xq.shift();if(!s.j)return;s.n=0;s.a=null;try{s.a=xStands(s.j)}catch(e){s.why=String(e)}
   if(!s.a||!s.a.length){print('EXIT '+[s.j.x,s.j.z,s.j.p,s.j.id,s.j.t,s.a?'nostand':'noobject'].join(' '));s.j=null;xDone++;continue}}
  if(s.n>=Math.min(4,s.a.length)){print('EXIT '+[s.j.x,s.j.z,s.j.p,s.j.id,s.j.t,'stayed'].join(' '));s.j=null;xDone++;continue}
  break}
 s.used=true;s.l=s.a[s.n++];p.getProperties().setTeleportLocation(s.l);s.at=age;s.sent=false}
function labRun(){
 if(lab.done){if(age===lab.exit)J('java.lang.System').exit(0);return}
 if(!xp.length){if(age<5)return;
  labFile.readAllLines(labPath.get(xFile)).forEach(function(t){var a=String(t).split(' ').map(Number);if(a[4]!==2)xq.push({x:a[0],z:a[1],p:a[2],id:a[3],t:a[4]})});
  for(var i=0;i<150;i++){var b=xNew();if(!b){labSay('SLOTS',i);break}xp.push({b:b,j:null})}
  xp.forEach(xGo);labSay('START',{jobs:xq.length});return}
 xp.forEach(function(s){if(s.wait){xGo(s);return}if(!s.j)return;var p=s.b,l=p.getLocation(),t=age-s.at;
  try{p.getSkills().setLifepoints(99)}catch(e){}
  if(!s.sent){if(t>=2){s.sent=true;if(l.getDistance(s.l)>2){xGo(s);return}
    var o=XR.getObject(s.j.p,s.j.x,s.j.z,s.j.id),d=o?o.getChild(p).getDefinition():null,ops=d?d.getOptions():null,n=-1;
    if(ops)for(var i=0;i<ops.length;i++)if(ops[i]&&xKind(ops[i])===s.j.t){n=i;break}
    if(n<0){s.n=99;xGo(s);return}
    if(xDbg<40){xDbg++;labSay('DBG',[s.j.x,s.j.z,s.j.id,String(l),String(ops[n]),String(p.getLocks().isInteractionLocked()),String(p.getLocks().isMovementLocked())]);s.dbg=1}XP.enqueue(new XA(p,n,s.j.id,s.j.x,s.j.z))}return}
  if(Math.abs(l.getX()-s.l.getX())>12||Math.abs(l.getY()-s.l.getY())>12||l.getZ()!==s.l.getZ()){s.seen=s.seen||age;if(age-s.seen<2)return;s.seen=0;
   print('EXIT '+[s.j.x,s.j.z,s.j.p,s.j.id,s.j.t,'to',l.getX(),l.getY(),l.getZ()].join(' '));s.j=null;xDone++;xGo(s);return}
  if(s.dbg&&t===8){s.dbg=0;labSay('DB2',[s.j.x,s.j.z,String(l),String(p.getPulseManager().getCurrent()),String(p.getProperties().getTeleportLocation()),String(p.isActive()),String(p.getLocks().isMovementLocked())])}
  if(t>14)xGo(s)});
 if(age%100===0)labSay('AT',{age:age,done:xDone,left:xq.length});
 if(!xq.length&&xp.every(function(s){return !s.j&&!s.wait||!s.j})){labSay('END',xDone);J('java.lang.Runtime').getRuntime().halt(0)}
}
