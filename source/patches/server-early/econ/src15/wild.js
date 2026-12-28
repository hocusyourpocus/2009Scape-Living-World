// Wild Frontier. Native zone checks, combat pulses, death and loot.
var Beacon7=J('content.minigame.allfiredup.AFUBeacon'),fire7=new (J('content.minigame.allfiredup.AFUBeaconListeners'))()
function tend7(v){
 var b=v.b,t=v.site[0]==='Temple'?Beacon7.TEMPLE:Beacon7.PLATEAU,l=t.getLocation()
 if(b.inCombat())return
 if(step5-v.born>140){v.retire=true;return}
 if(distanceLoc(b.getLocation(),l)>1){travel2(v,v.home);return}
 var state=String(t.getState(b))
 if(state==='EMPTY'&&b.getInventory().getAmount(1511)>=20){fire7.fillBeacon(b,t,true);v.next=step5+16}
 else if(state==='FILLED'){fire7.lightBeacon(b,t,true);v.next=step5+16}
 else if(state==='LIT'&&!v.lit){v.lit=true;total7.lit=(total7.lit||0)+1;v.next=step5+40}
 else if(v.lit)v.retire=true
}
var pack7=[],cool7=[],total7={fights:0,losses:0,laps:0,mages:0,dragons:0},Course7=J('content.global.skill.agility.WildernessCourse')
var BH7=J('content.minigame.bountyhunter.BountyHunterActivity'),CT7=J('content.minigame.bountyhunter.CraterType'),entries7=field5(BH7,'players')
function crater7(v){
 var b=v.b,h=b.getExtension(BH7.class),e=h&&entries7.get(h).get(b)
 if(!e){if(step5-v.born>26)v.retire=true;return}
 var t=e.getTarget(),c=cp7(b)
 eat5(v)
 if(reactCrater10(v,h,e)||c.isAttacking()||b.inCombat())return
 if(step5-v.born>1100){v.retire=true;return}
 if(!t||!alive2(t)||t.getExtension(BH7.class)!==h||!entries7.get(h).containsKey(t)){
 if(!v.waiting)v.waiting=step5
 if(step5-v.waiting>105)v.retire=true
 return
 }
 v.waiting=0
 if(!inCrater10(t,h,entries7.get(h)))return
 var l=t.getLocation(),d=distance(b,t)
 if(d<=9){if(!v.engaged)total7.craters=(total7.craters||0)+1;if(!v.engaged)count8(v.site[0]+' contacts');v.engaged=true;attack5(v,t);return}
 if(b.getWalkingQueue().hasPath())return
 var pos=b.getLocation()
 for(var r=18;r>=6;r-=6){
 var goal=find5(pos.transform(Math.round((l.getX()-pos.getX())*min(1,r/d)),Math.round((l.getY()-pos.getY())*min(1,r/d)),0),4)
 if(goal)travel2(v,goal)
 if(b.getWalkingQueue().hasPath()){v.blocked=0;return}
 }
 if((v.blocked=(v.blocked||0)+1)>5)v.retire=true
}
var sites7=[
 ['Gate',3050,3920,1,78],['Gate',3056,3920,1,93],
 ['Arena',3101,3930,2,86],['Course',3004,3937,3,80],
 ['Rogues',3270,3924,1,97],['Rogues',3267,3920,1,79],
 ['Dragons',2979,3616,4,74],['Arena',3111,3934,1,91],
 ['Ice',2969,3915,1,59],['Ice',2975,3918,1,84],
 ['Deserted',3190,3922,1,91],['Deserted',3196,3923,1,71],
 ['East',3340,3691,4,84],['North',3102,3813,4,87],
 ['Gate',3053,3925,1,40],['Arena',3099,3938,2,72],['Low',3152,3672,5,35],['Low',3152,3672,5,34],['Mid',3158,3680,5,63],['Mid',3158,3680,5,67]]
function config7(){return last.wild7||(last.wild7={count:54})}
function cp7(p){return p.getProperties().getCombatPulse()}
function level7(p){return p.getProperties().getCurrentCombatLevel()}
function deep7(p){
 var s=p.getSkullManager()
 return alive2(p)&&s.isWilderness()&&!s.isWildernessDisabled()&&!s.hasWildernessProtection()&&wilderness6.isInZone(p)&&wilderness6.getWilderness(p)>=49&&p.getLocation().getZ()===0
}
function valid7(a,b){
 return a!==b&&deep7(a)&&deep7(b)&&distance(a,b)<=13&&Math.abs(level7(a)-level7(b))<=min(a.getSkullManager().getLevel(),b.getSkullManager().getLevel())
}
function spawn7(i){
 var site=outposts8[i]||(i===32?['Temple',2947,3836,6,85]:i===33?['Plateau',2965,3931,6,93]:sites7[i%sites7.length]),role=site[3],home=new L(site[1],site[2],0),l=role>=3&&role!==4?home:find5(home.transform(floor(Math.random()*7)-3,floor(Math.random()*7)-3,0),4)
 if(site[0]==='Eels'&&RM2.isClipped(l))l=find5(l,1)
 if(!l||role<8&&role!==5&&!wilderness6.isInZone(l))return
 var b=new AI(l),s=b.getSkills(),t=role===2||site[0]==='Arena'?2:role===4||role===6||role===8?0:(i+floor(Math.random()*3))%(site[4]<59?2:3),lv=site[4]+floor(Math.random()*3)
 var v=pack7[i]={b:b,site:site,role:role,type:t,home:home,born:step5,phase:0,next:step5+10,roam:0}
 b.getInventory().clear();b.getEquipment().clear()
 for(var j=0;j<7;j++){s.setStaticLevel(j,lv);s.setLevel(j,lv)}
 s.setStaticLevel(16,92);s.setLevel(16,92);s.setLifepoints(lv);s.updateCombatLevel()
 equip2(b,3,[lv<60?1333:choose([1333,1303,4587]),lv<50?857:861,1387][t])
 equip2(b,4,[lv<50?1121:1127,lv<50?1133:2501,577][t])
 equip2(b,7,[lv<50?1071:1079,lv<50?1095:2495,1011][t])
 equip2(b,10,1061);equip2(b,2,1725)
 if(role===4)equip2(b,5,1540)
 if(t===1)equip2(b,13,890,90)
 if(t===2){
 var book=J('core.game.node.entity.player.link.SpellBookManager$SpellBook').MODERN
 b.getSpellBookManager().setSpellBook(book);b.getProperties().setAutocastSpell(book.getSpell(38))
 ;[556,560,562,554,558].forEach(function(id){supply(v,id,id===556?160:40)})
 }
 supply(v,385,4);b.getEquipment().refresh();b.getAppearance().sync()
 if(role!==5&&role!==9)b.getInteraction().set(attackOpt8)
 if(role===8)prep8(v)
 if(role===6){s.setStaticLevel(11,99);s.setLevel(11,99);supply(v,590,1);supply(v,1511,20)}
 if(role===5){
 var h=new BH7(lv<40?CT7.LOW_LEVEL:lv<80?CT7.MID_LEVEL:CT7.HIGH_LEVEL)
 if(!h.start(b,true,Java.to([],'java.lang.Object[]')))v.retire=true
 }
 if(role===3)v.course=new Course7(b)
}
var legs7=[[3004,3937,3004,3938,'squeeze-through',3004,3950],[3005,3953,3005,3952,'swing-on',3005,3958],[3002,3960,3001,3960,'cross',2996,3960],[3002,3945,3001,3945,'walk-across',2994,3945],[2994,3937,2993,3936,'climb',2994,3933]]
function lap7(v){
 var b=v.b,a=legs7[v.phase],l=b.getLocation()
 if(v.crossing&&l.getX()===a[5]&&l.getY()===a[6]){
 v.crossing=false;v.phase=(v.phase+1)%5;if(!v.phase)total7.laps++
 v.stuck=0;return
 }
 if(b.getWalkingQueue().hasPath())return
 if((v.stuck=(v.stuck||0)+1)>16||l.getY()>6400){v.retire=true;return}
 if(l.getX()!==a[0]||l.getY()!==a[1]){travel2(v,new L(a[0],a[1],0));return}
 var o=RM2.getObject(new L(a[2],a[3],0))
 if(o&&v.course.handle(b,o,a[4])){v.crossing=true;v.next=step5+25}
}
function roam7(v){
 var b=v.b
 if(v.roam>step5||b.getWalkingQueue().hasPath())return
 v.roam=step5+12+floor(Math.random()*14)
 var l=find5(v.home.transform(floor(Math.random()*13)-6,floor(Math.random()*13)-6,0),2)
 if(l&&wilderness6.isInZone(l)&&(v.role!==1||l.getY()>=3904))travel2(v,l)
}
function ai7(v,humans){
 var b=v.b,c=cp7(b),near=distanceLoc(b.getLocation(),v.home),foe=c.getVictim(),p=null
 if(v.next>step5)return
 if(v.role===10){riskBot8(v);return}
 if(v.role===9)return
 if(v.role===8){task8(v,humans);return}
 if(v.role===5){crater7(v);return}
 if(!wilderness6.isInZone(b)||near>40){if(!b.inCombat())v.retire=true;return}
 if(v.npc&&!alive2(v.npc)){if(v.npc.getSkills().getLifepoints()<=0)total7[v.role===2?'mages':'dragons']++;v.npc=null}
 eat5(v)
 if(deep7(b))humans.some(function(h){
 if(!valid7(b,h))return false
 var under=cp7(h).getVictim()===b
 if(under||v.role===1&&!c.isAttacking()&&ctx6(h).hunt7&&!h.inCombat()&&!b.inCombat()&&!h.isTeleporting()&&distance(b,h)<=8&&!hunted7.contains(h)&&!(ctx6(h).ambush7>step5)){p=h;return true}
 return false
 })
 if(p){hunted7.add(p);ctx6(p).ambush7=step5+20;if(foe!==p){v.enemy=p;attack5(v,p)}return}
 if(foe&&foe instanceof Player5){
 if(!valid7(b,foe)||near>24){c.stop();v.enemy=null;return}
 if(c.isAttacking())return
 }
 if(v.enemy&&valid7(b,v.enemy)&&near<=22&&b.inCombat()&&(!v.enemy.isArtificial()||pack7.some(function(u){return u&&u.b===v.enemy}))){attack5(v,v.enemy);return}
 v.enemy=null
 if(c.isAttacking()&&alive2(foe))return
 if(b.inCombat())return
 if(step5-v.born>1600||!b.getEquipment().get(3)||v.type===1&&!b.getEquipment().get(13)||v.type===2&&b.getInventory().getAmount(556)<5){v.retire=true;return}
 if(v.role===6){tend7(v);return}
 if(v.role===3){lap7(v);return}
 if(v.role===1){
 if(v.site[0]==='Arena'){roam7(v);return}
 if(step5-v.born>32&&deep7(b)&&Math.random()<0.16){
 var peers=pack7.filter(function(o){return o&&o.role===1&&o.site[0]===v.site[0]&&activeWorker(o)&&!o.b.inCombat()&&!cp7(o.b).isAttacking()&&distance(b,o.b)<=9&&valid7(b,o.b)})
 if(peers.length){
 var rival=choose(peers);v.enemy=rival.b;rival.enemy=b;attack5(v,rival.b);attack5(rival,b);total7.fights++;return
 }}
 roam7(v);return
 }
 var choices=spotNPC5(b).filter(function(n){var id=n.getId();return (v.role===2?id>=912&&id<=914:id===941||id>=4677&&id<=4680)&&alive2(n)&&!n.inCombat()&&distance(b,n)<=11})
 if(choices.length){v.npc=choose(choices);attack5(v,v.npc)}else roam7(v)
}
var hunted7=new java.util.HashSet()
function pulse7(){
 if(!last||step5%4!==0)return
 if(!ready8){ready8=true;try{rebuild8();high8=true}catch(e){err2('crater8',e);delete outposts8[14];delete outposts8[15]}}
 var humans=[],it=Repo.getPlayers().iterator(),n=config7().count
 while(it.hasNext()){var p=it.next();if(p&&p.isActive()&&(!p.isArtificial()||session6['p_'+nick(p)]&&session6['p_'+nick(p)].p===p))humans.push(p)}
 tickGames8();balanceCrater10();hunted7.clear()
 pack7.forEach(function(v){if(v&&activeWorker(v)&&cp7(v.b).isAttacking()&&cp7(v.b).getVictim())hunted7.add(cp7(v.b).getVictim())})
 var added=0
 for(var i=0;i<max(n,pack7.length);i++)try{
 var v=pack7[i]
 if(!v){if(i<n&&!(cool7[i]>step5)&&added<3){added++;spawn7(i)}continue}
 if(!activeWorker(v)){pack7[i]=null;cool7[i]=step5+60;continue}
 if(!alive2(v.b)){if(!v.dead&&v.role===5)count8(v.site[0]+' deaths');if(!v.dead){if(v.role===10)count8('Risk deaths');total7.losses++;v.dead=step5}if(step5-v.dead<45)continue}
 if(i>=n||v.retire||v.dead){
 if(v.dead&&step5-v.dead<15||v.role===3&&v.crossing&&v.next>step5||v.role===6&&v.next>step5)continue
 if(!v.dead&&v.b.inCombat()){
 if(humans.some(function(h){return cp7(h).getVictim()===v.b||cp7(v.b).getVictim()===h||h.inCombat()&&distance(h,v.b)<14}))continue
 if(!v.closing)v.closing=step5
 if(step5-v.closing<16)continue
 }
 cp7(v.b).stop();v.b.getWalkingQueue().reset()
 if(v.role===5){var h=v.b.getExtension(BH7.class);if(h&&entries7.get(h).containsKey(v.b))h.leave(v.b,false)}
 AI.deregister(v.b.getUid());pack7[i]=null;cool7[i]=step5+(v.role===8?155:30)+floor(Math.random()*36);continue
 }
 ai7(v,humans)
 }catch(e){err2('wild7',e)}
}
cmd6('wildbots',function(p,k,a,say,c){
 if(!last){say('World loading.');return}
 var op=(a[0]||'').toLowerCase(),w=config7()
 if(op==='hunt'||op==='passive'){c.hunt7=op==='hunt';say(c.hunt7?'Ambushes ON for this session. Wilderness deaths can cost gear.':'No new patrol ambushes. Current fights and retaliation continue.');return}
 if(op==='off'||op==='on'||/^([0-9]|[1-5][0-9]|6[0-4])$/.test(op)){w.count=op==='off'?0:op==='on'?54:+op;requests.worldTarget=last.settings.worldTarget;say('Wilderness target '+w.count+'. Player fights finish first.');return}
 var live=pack7.filter(function(v){return v&&activeWorker(v)&&alive2(v.b)})
 if(op==='stats'){report8(say);return}
 if(op==='areas'){say('Full clay teams: ::wildbots 54. Use ::fog or ::sc for match controls.');say('Games: Fog, Clay, Spar, Risk (44 bots). Try ::wildgame.');say('Trips: Runite, Muddy, Vault, Obelisk, KBD, Maze, Ditch, Chaos, Bank, Escape, West, Eels, Deposit. ::wildbots stats');say('PvP: Gate, Ice, Rogues, Deserted. Training: Arena, Course, Temple, Plateau. Dragons: Dragons, East, North. Bounty Hunter: Low, Mid, High.');return}
 if(op==='find'){
 var list=live.filter(function(v){return a[1]?v.site[0].toLowerCase()===a[1].toLowerCase():v.role===1})
 list.sort(function(x,y){return distance(p,x.b)-distance(p,y.b)})
 if(!list.length)say('No match. Gate, Ice, Rogues, Deserted, Arena, Course, Dragons, East, North, Low, Mid, Temple, Plateau.')
 list.slice(0,4).forEach(function(v){say(v.site[0]+' '+nick(v.b)+' lvl '+level7(v.b)+' '+v.b.getLocation()+' '+['melee','range','mage'][v.type]+(v.b.inCombat()?' - fighting':' - free'))});return
 }
 say('Wild '+live.length+'/'+w.count+' | ambushes '+(c.hunt7?'ON':'OFF')+' | PvP level 49+. Death risks gear.')
 say('Patrol bouts '+total7.fights+', losses '+total7.losses+', laps '+total7.laps+', mage downs '+total7.mages+', dragon downs '+total7.dragons+', crater contacts '+(total7.craters||0)+', beacons '+(total7.lit||0))
 say('::wildbots stats | areas | find [area] | hunt | passive | 0-64 | off | on')
})


