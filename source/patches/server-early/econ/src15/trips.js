// Expeditions use existing handlers. Do not manufacture loot or move a spectator.
var outposts8={14:['High',3164,3685,5,94],15:['High',3164,3685,5,92],20:['Runite',3059,3884,8,90],21:['Muddy',3089,3858,8,83],22:['Vault',3288,3930,8,91],23:['Course',3004,3937,3,82],24:['Obelisk',3306,3915,8,86],25:['KBD',3017,3850,8,96],26:['Maze',3069,3857,8,90],27:['Ditch',3090,3520,8,74],28:['Chaos',3261,3931,8,97],29:['Bank',3090,3955,8,75],30:['Escape',3153,3924,8,84],31:['KBD',3017,3850,8,93],40:['West',3022,3624,8,78],41:['Runite',3061,3884,8,91]}
var stats8={},sc8=J('core.game.interaction.IntType').SCENERY
function count8(k){stats8[k]=(stats8[k]||0)+1}
function prep8(v){
 var b=v.b,key=v.site[0]
 if(key==='Runite'){b.getSkills().setStaticLevel(14,96);b.getSkills().setLevel(14,96);supply(v,1275,1)}
 if(key==='Eels'){b.getSkills().setStaticLevel(10,77);b.getSkills().setLevel(10,77);supply(v,1585,1);supply(v,313,3)}
 if(key==='Muddy')supply(v,991,1)
 if(key==='KBD'){equip2(b,5,1540);b.getEquipment().refresh();b.getAppearance().sync()}
}
function use8(v,x,y,id,opt){
 var b=v.b,l=new L(x,y,0),o=RM2.getObject(l)
 if(!o||o.getId()!==id||distanceLoc(b.getLocation(),l)>(id===1816?2:1)||b.getLocks().isInteractionLocked())return false
 var fn=IL6.get(id,1,opt),old=defs6[1].getOptionHandler(id,opt)
 return !!(fn?fn.invoke(b,o):old?old.handle(b,o,opt):IL6.run(id,sc8,opt,b,o))
}
function task8(v,humans){
 var b=v.b,l=b.getLocation(),key=v.site[0],x=l.getX(),y=l.getY(),s=v.phase,age=step5-v.born,inv=b.getInventory(),cp=cp7(b)
 function end(ok){if(ok)count8(key);v.retire=true}
 function used(ok,t){if(ok){v.phase++;v.next=step5+t}}
 eat5(v)
 if(cp.isAttacking()||b.inCombat())return
 if(age>330){end(false);return}
 if(key==='KBD'&&s>=2||key==='Chaos'){
 var id=key==='Chaos'?3200:50
 if(id===50&&(x<2220||x>2310||y<4650||y>4730)){end(false);return}
 if(v.target&&!alive2(v.target)){end(v.target.getSkills().getLifepoints()<=0);return}
 if(id===50&&!v.inside){count8('Lair');v.inside=true}
 if(id===50&&y<4690){travel2(v,new L(2272,4692,0));return}
 var foes=spotNPC5(b).filter(function(n){return n.getId()===id&&alive2(n)&&distance(b,n)<15&&!n.inCombat()})
 if(foes.length){v.target=foes[0];attack5(v,v.target);if(!v.attempt){count8(key+' fights');v.attempt=true}}
 return
 }
 if(key==='Eels'){
 if(inv.getAmount(2148)>=3){end(true);return}
 var water=RM2.getObject(new L(3070,3839,0))
 if(water&&water.getId()===14428){extras8(b,water,v);v.next=step5+16}
 return
 }
 if(key==='Deposit'){
 if(s){end(!inv.getAmount(385)&&b.getBank().getAmount(385)>0);return}
 var box=RM2.getObject(new L(3138,3628,0))
 if(box&&box.getId()===39830){extras8(b,box,v);used(true,10)}
 return
 }
 if(key==='Runite'){
 if(inv.getAmount(451)>0){end(true);return}
 var a=x===3059
 if(!s)used(use8(v,a?3059:3060,a?3885:3884,a?14859:14860,'mine'),40)
 else if(age>125)end(false)
 return
 }
 if(key==='Vault'){
 if(!s)used(use8(v,3288,3931,14773,'open'),5)
 else if(s===1){v.before=inv.freeSlots();used(use8(v,3288,3931,14774,'search'),6)}
 else end(inv.freeSlots()<v.before)
 return
 }
 if(key==='Muddy'){
 if(!s)used(use8(v,3089,3859,170,'open'),6)
 else end(!inv.getAmount(991)&&inv.getAmount(995)>0)
 return
 }
 if(key==='Obelisk'){
 if(s){end(distanceLoc(l,v.home)>20);return}
 if(humans.some(function(h){return distance(h,b)<12}))return
 used(use8(v,3305,3914,14831,'activate'),18);return
 }
 if(key==='KBD'){
 if(!s)used(use8(v,3017,3849,1765,'climb-down'),10)
 else if(y>10000){
 if(distanceLoc(l,new L(3067,10252,0))>2)travel2(v,new L(3067,10253,0))
 else used(use8(v,3067,10252,1816,'pull'),14)
 }
 return
 }
 if(key==='Maze'){
 if(!s)used(use8(v,3069,3856,1767,'climb-down'),10)
 else if(s===1&&y>10000){if(!v.down){count8('Descent');v.down=true}
 for(var j=-1;j<=1;j++)for(var k=-1;k<=1;k++)if(use8(v,x+j,y+k,32015,'climb-up')){used(true,10);return}}
 else if(s===2)end(y===3857)
 return
 }
 var route={Bank:[3090,3956,5959,'pull',y===4712],Escape:[3153,3923,1815,'pull',x===2561],Ditch:[3090,3521,23271,'cross',y>3521],West:[3022,3625,14745,'climb-up',l.getZ()===1]}[key]
 if(!s)used(use8(v,route[0],route[1],route[2],route[3]),15)
 else end(route[4])
}
function report8(say){var lines=Object.keys(stats8).map(function(k){return k+' '+stats8[k]});if(!lines.length)say('Waiting for results.');while(lines.length)say('This boot: '+lines.splice(0,6).join(', '))}

var ready8=false,high8=false
var DR8=J('core.game.world.map.build.DynamicRegion'),Region8=J('core.game.world.map.Region'),Bounds8=J('core.game.world.map.zone.ZoneBorders')
function rebuild8(){
 var arr=[],bounds=new Bounds8(3200,5632,3391,5823)
 for(var x=50;x<53;x++)for(var y=88;y<91;y++){
 var id=x*256+y,old=RM2.forId(id)
 for(var z=0;z<4;z++)if(!old.getPlanes()[z].getPlayers().isEmpty()||!old.getPlanes()[z].getNpcs().isEmpty())throw Error('Crater occupied')
 var a=DR8.copy(id-2048,new L(x*64,y*64,0))
 if(a.getId()!==id)throw Error('Bad region '+a.getId())
 a.setBorders(bounds);a.setPermanent(true)
 a.getRegionZones().addAll(old.getRegionZones());arr.push(a)
 }
 var all=Java.to(arr,'core.game.world.map.build.DynamicRegion[]')
 arr.forEach(function(a){a.link(all);RM2.addRegion(a.getId(),a)})
}
outposts8[34]=['Fog',1661,5694,9,78];outposts8[35]=['Fog',1661,5698,9,82]
outposts8[36]=['Clay',3134,3635,9,70];outposts8[37]=['Clay',3135,3635,9,75]
outposts8[38]=['Spar',2858,5923,9,88];outposts8[39]=['Spar',2862,5925,9,93]
outposts8[44]=['Eels',3070,3838,8,76];outposts8[45]=['Deposit',3137,3628,8,72]
