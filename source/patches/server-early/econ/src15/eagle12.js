; (function(){
'use strict'
var T=Java.type,K='EAGLES_PEAK',api=T('core.api.ContentAPIKt'),il=T('core.game.interaction.InteractionListeners')
var L=T('core.game.world.map.Location'),N=T('core.game.node.entity.npc.NPC'),I=T('core.game.node.item.Item'),O=T('core.game.node.scenery.Scenery'),B=T('core.game.node.scenery.SceneryBuilder'),R=T('core.game.world.map.RegionManager'),E=T('core.game.event.NPCKillEvent'),H=T('core.game.event.EventHook')
var start=[2607,3264,0],shop=[3281,3398,0],camp=[2319,3506,0],cave=[2328,3494,0],door=[2003,4948,3],ped=[1974,4914,2],hunt=[1971,4886,2],shout=[2000,4949,3],guard=[2007,4948,3],nest=[2018,4948,3],hunter=[2318,3504,0]
var flights=[[5130,2014,4948,3,3404,3158,0,'desert'],[5131,2015,4946,3,2513,2929,0,'jungle'],[5132,2019,4946,3,2740,3830,1,'polar']]
var gold=[19937,19946,19948,19938,19939,19949,19948,19936,19947,19941,19937]
var hints=['Feed the corner to the south.','Pull the south-west lever.','Pull the lever north of the tracks.','Feed the eastern horizontal track.','Feed the southern vertical track.','Pull the lever in the far south-east.','Push the north lever up.','Feed the track just north of that lever.','Pull the far north-west lever.','Feed the western track in the south.','Feed the first corner once more.','The western pedestal is clear. Take the gold feather.']
var npcs={},battles={}
function spot(a){return new L(a[0],a[1],a[2])}
function near(p,a,r){var l=p.getLocation();return !!l&&l.getZ()===a[2]&&Math.max(Math.abs(l.getX()-a[0]),Math.abs(l.getY()-a[1]))<=r}
function playerAt(p,o){var l=o.getLocation();return near(p,[l.getX(),l.getY(),l.getZ()],4)}
function go(p,a){if(p.inCombat()){say(p,'Finish fighting first.');return}p.getWalkingQueue().reset();p.teleport(spot(a))}
function say(p,s){p.getPacketDispatch().sendMessage(String(s))}
function stage(p){return stageQuest12(p,K)}
function step(p,n){return advanceQuest12(p,K,n)}
function num(p,k){return Number(p.getAttribute('ep12:'+k)||0)}
function set(p,k,v){p.setAttribute('/save:ep12:'+k,java.lang.Integer.valueOf(v))}
function get(p,id){return p.getInventory().getAmount(id)}
function worn(p,id,slot){var q=p.getEquipment().get(slot);return !!q&&q.getId()===id}
function ready(p){return worn(p,10171,1)&&worn(p,10172,0)}
function room(p,count){if(p.getInventory().freeSlots()>=count)return true;say(p,'Please free '+count+' inventory spaces.');return false}
function give(p,i,n){return p.getInventory().add(new I(i,n||1))}
function take(p,i,n){return p.getInventory().remove(new I(i,n||1))}
function hasAll(p,list){return list.every(function(v){return get(p,v[0])>=v[1]})}
function trade(p,req,out){
 if(!hasAll(p,req))return false
 var used=[],given=[]
 try{
  req.forEach(function(a){for(var i=0;i<a[1];i++){if(!take(p,a[0]))throw Error('payment failed');used.push(a[0])}})
  out.forEach(function(id){if(!give(p,id))throw Error('no space');given.push(id)})
  return true
 }catch(e){given.forEach(function(id){take(p,id)});used.forEach(function(id){give(p,id)});say(p,'Free more space for the exchange.');return false}
}
function menu(p,title,labels,fn){
 var d=p.getDialogueInterpreter(),used=false,at=p.getLocation(),s=stage(p)
 if(d.getActions().size()||d.getDialogue()){say(p,'Finish your current dialogue first.');return}
 var A=Java.extend(T('core.game.dialogue.DialogueAction'),{handle:function(actor,button){
 if(used||actor!==p||button<2||button>labels.length+1)return;used=true
 if(stage(p)!==s||!near(p,[at.getX(),at.getY(),at.getZ()],2)||p.inCombat())return
 fn(button-2)
 }})
 api.sendDialogueOptions(p,title,Java.to(labels,'java.lang.String[]'));d.addAction(new A())
}
function on(kind,ids,op,fn){
 ids.forEach(function(id){
 if(il.get(id,kind,op))return
 var A=Java.extend(T('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
 if(kind===0?get(p,id)>0:playerAt(p,o))fn(p,o,id)
 return true
 }})
 il.add(id,kind,Java.to([op],'java.lang.String[]'),new A())
 })
}
function use(id,ids,kind,fn){
 ids.forEach(function(t){
 if(il.get(id,t,kind))return
 var A=Java.extend(T('kotlin.jvm.functions.Function3'),{invoke:function(p,a,b){var o=b.getId()===id?a:b;if(get(p,id)>0&&playerAt(p,o))fn(p,o,t);return true}})
 il.add(id,t,kind,new A())
 })
}
function ensureNpc(id,a){
 var n=npcs[id]
 if(n&&n.isActive())return
 n=new N(id,spot(a));n.setRespawn(false);n.init();npcs[id]=n
}
function populate(){
 ensureNpc(5127,shout);ensureNpc(5128,nest);ensureNpc(5133,guard);ensureNpc(5129,hunter)
 var l=spot(ped);if(!R.getObject(l))B.add(new O(19984,l))
}
function msg(p,s){
 if(!s)return 'Speak to Charlie near the south gate of Ardougne Zoo. You need 27 Hunter.'
 if(s===10)return 'Inspect the books in the abandoned camp north of Eagles\' Peak. Read the bird book.'
 if(s===15)return 'Use the metal feather on the rocky outcrop above camp. A long path avoids the 25 Agility climb.'
 if(s===20)return 'Enter the mountain. Shout to Nickolaus near the stone door to the south.'
 if(s===25)return 'Bring 10 eagle feathers, yellow dye, swamp tar and 50 coins to the fancy-dress shop in Varrock.'
 if(s===30)return 'Explore the three tunnels and recover the bronze, silver and golden feathers. Open the stone door.'
 if(s===45)return 'Wear the beak and cape. Walk past the eagle beyond the door with a spare disguise.'
 if(s===50)return 'Give the second beak and cape to Nickolaus in the hidden study.'
 if(s===60)return 'Return to Nickolaus at his tent to learn about trapping ferrets.'
 if(s===70)return 'Bring the ferret to Charlie at the zoo.'
 return 'Charlie has his ferret. I can use a rope on the three eagles in the study.'
}
function vars(p,s){
 api.setVarbit(p,2780,s===100?40:s>=70?35:s>=60?30:s>=30?25:s>=25?20:s>=20?15:s>=15?10:s>=10?5:0,true)
 api.setVarbit(p,3106,s>=45?7:0,true)
 var g=num(p,'gold')
 ;[2,9,3,6].forEach(function(min,i){api.setVarbit(p,3090+i,g>=min&&!(i===2&&g>=7)?1:0,true)})
 if(s>=20)populate()
 if(s===100)flights.forEach(function(a){ensureNpc(a[0],a.slice(1,4))})
}
if(!findQuest12(K))registerQuest12({key:K,qp:2,xp:[[21,2500]],icon:10171,rewards:['2,500 Hunter XP','A lesson in ferret trapping','Eagle transport with a rope'],eligible:function(p){return p.getSkills().getStaticLevel(21)>=27},
 updateVarps:vars,journal:function(p,s){
 var lines=[msg(p,s)]
 if(s===30){
 lines.push('West: release all four winches after trying the bronze pedestal.')
 lines.push('North-west: inspect the plinth, follow the trail and face the kebbit.')
 lines.push('East: '+hints[num(p,'gold')])
 lines.push('Bring all three feathers to the door.')
 }
 if(s>=25&&s<60)lines.push('For lost disguises, return to the tailor with fresh materials.')
 return lines
}})
on(2,[5138],'talk-to',function(p){
 if(!near(p,start,8))return
 var s=stage(p)
 if(!s){
 if(p.getSkills().getStaticLevel(21)<27)return say(p,'Charlie: I need a tracker with Hunter level 27.')
 menu(p,'Charlie: My ferret and its tracker are missing!',['I will look for Nickolaus.','I will come back later.'],function(i){if(!i&&near(p,start,8)&&step(p,10))say(p,'Charlie: Search the tent by the western mountains, north of the gnomes.')});return
 }
 if(s===70){
 if(!get(p,10092))return say(p,'Charlie: Please bring the ferret. Check with Nickolaus at camp if it got away.')
 menu(p,'Charlie: Is that our missing ferret?',['Hand over the ferret.','Keep it for now.'],function(i){if(i||!near(p,start,8)||!take(p,10092))return;if(!step(p,100))give(p,10092);else vars(p,100)});return
 }
 say(p,msg(p,s))
})
on(1,[19787,19886],'inspect',function(p){
 if(!near(p,camp,4)||stage(p)<10||stage(p)>=20)return say(p,'A stack of worn field notes.')
 if(!get(p,10173)&&room(p,1))give(p,10173)
 say(p,'A page in the bird book has something tucked inside. Read it.')
})
on(0,[10173],'read',function(p){
 var s=stage(p);if(s===10||s===15){if(!get(p,10174)&&!give(p,10174))return say(p,'Make room for something hidden in the binding.')
 if(s===10)step(p,15);say(p,'A metal feather slides out. It fits the outline in the outcrop above camp.');return}
 say(p,'Field notes: a convincing plumage can fool even a watchful eagle.')
})
on(1,[19849],'climb',function(p){
 if(!near(p,[2323,3499,0],6))return
 if(p.getSkills().getLevel(16)<25)return say(p,'You need 25 Agility here. Take the mountain path instead.')
 go(p,p.getLocation().getY()>=3500?[2324,3497,0]:[2322,3502,0])
})
function unlock(p){
 if(!near(p,cave,4))return
 if(stage(p)===15&&take(p,10174)){step(p,20);say(p,'The feather turns like a key. A passage opens.');return}
 say(p,stage(p)<20?'The notch is shaped like a feather. Read the bird book.':'The passage is already open.')
}
use(10174,[19790,19925],1,unlock)
on(1,[19790,19925],'inspect',function(p){if(stage(p)>=20&&near(p,cave,4))go(p,[1995,4982,3]);else unlock(p)})
on(1,[19790,19926],'enter',function(p){if(stage(p)>=20&&near(p,cave,4)){populate();go(p,[1995,4982,3])}else unlock(p)})
on(2,[5127],'shout-to',function(p){
 if(stage(p)===20&&near(p,shout,5)){
 menu(p,'Nickolaus: That bird thinks I am its lunch!',['I will find us two disguises.','Stay put a little longer.'],function(i){if(!i&&step(p,25))say(p,msg(p,25))})
 }else say(p,msg(p,stage(p)))
})
on(1,[19922],'take',function(p){
 if(stage(p)<20||!near(p,[2010,4960,3],22))return
 if(get(p,10167)>=10)return say(p,'You have enough feathers for two costumes.')
 if(give(p,10167))say(p,'You collect an eagle feather. '+get(p,10167)+' of 10.')
})
function tailor(p,n){
 if(!near(p,shop,9))return
 function normal(){p.getDialogueInterpreter().open(554,Java.to([n],'java.lang.Object[]'))}
 if(stage(p)<25||stage(p)>=60){normal();return}
 menu(p,'Asyff: Two sets of plumage, you say?',['Make two disguises for 50 coins.','Show me the usual options.','No thanks.'],function(i){
 if(i===1)return normal()
 if(i!==0||!near(p,shop,9))return
 var cost=[[10167,10],[1765,1],[1939,1],[995,50]]
 if(!hasAll(p,cost))return say(p,msg(p,25))
 if(!room(p,1))return
 if(trade(p,cost,[10171,10172,10171,10172])){if(stage(p)===25)step(p,30);say(p,'Asyff: Keep one cape and beak for yourself. Take the other set to your friend.')}
 })
}
on(2,[554],'talk-to',tailor)

on(1,[33018],'enter',function(p,o){
 if(stage(p)<20)return
 var l=o.getLocation(),x=l.getX(),y=l.getY()
 if(l.getZ()!==3)return
 if(x===1992&&y===4982)return go(p,[2328,3496,0])
 if(stage(p)<30)return say(p,'You should help Nickolaus prepare disguises first.')
 if(x===1985&&y===4948){populate();go(p,[1974,4909,2])}
 if(x===1985&&y===4971)go(p,[1947,4869,2])
 if(x===2023&&y===4981){go(p,[1956,4907,2]);say(p,hints[num(p,'gold')])}
})
on(1,[19906,19900,19894],'enter',function(p,o,i){
 go(p,i===19906?[1987,4949,3]:i===19900?[1987,4971,3]:[2021,4981,3])
})
on(1,[19984,19980],'take-from',function(p){
 if(stage(p)!==30||!near(p,ped,4))return
 if(!num(p,'net')){set(p,'net',1);return say(p,'The net springs upward! Four taut lines run to the corner winches.')}
 if(num(p,'lines')!==15)return say(p,'The net is still taut. Release the remaining winches.')
 if(!get(p,10177)&&give(p,10177))say(p,'You recover the bronze feather.')
})
on(1,[19976,19977,19978,19979],'operate',function(p,o,i){
 if(stage(p)!==30||!near(p,ped,10))return
 if(!num(p,'net'))return say(p,'The cable is slack. Look at the pedestal.')
 var old=num(p,'lines'),v=old|(1<<(i-19976))
 set(p,'lines',v);say(p,v===15?'The net has dropped. Take the bronze feather.':old===v?'That line is already loose.':'You release a cable.')
})
on(1,[19974,19969,19970],'inspect',function(p,o,i){
 if(stage(p)!==30)return
 var a=num(p,'trail'),k=[19974,19969,19970].indexOf(i)
 if(a===k){set(p,'trail',k+1);api.setVarbit(p,3099,k+1,true)}
 say(p,['Inspect the empty pedestal first.','A trail heads east. Inspect the rocks near the bend.','The tracks turn north-east. Inspect the next rocks.','The tracks end at an opening in the north wall.','The silver feather is yours.'][num(p,'trail')])
})
on(1,[19971],'inspect',function(p){say(p,'No tracks here. Look along the eastern trail from the empty pedestal.')})
on(1,[36713],'inspect',function(p){
 if(stage(p)!==30||!near(p,hunt,5))return
 if(num(p,'trail')<3)return say(p,'Track the thief from the pedestal first.')
 if(num(p,'trail')===4){if(!get(p,10176)&&give(p,10176))say(p,'You recover the silver feather.');return}
 var k=String(p.getUsername()),prev=battles[k]
 if(prev&&prev.n.isActive()&&prev.n.getSkills().getLifepoints()>0&&prev.p===p)return say(p,'Defeat the kebbit you disturbed first.')
 if(prev){prev.p.unhook(prev.h);if(prev.n.isActive())prev.n.clear()}
 var n=new N(5137,spot([1971,4883,2])),Hook=Java.extend(H,{process:function(pl,e){
 if(pl!==p||e.getNpc()!==n||stage(p)!==30)return
 set(p,'trail',4);p.unhook(h);delete battles[k];say(p,'You defeated the thief. Inspect the opening to recover the silver feather.')
 }}),h=new Hook()
 n.setRespawn(false);n.init();p.hook(E.class,h);battles[k]={p:p,n:n,h:h}
 say(p,'A giant kebbit bolts from the opening! Defeat it and check the den.')
})
function puzzle(p,id,food){
 if(stage(p)!==30||!near(p,[1951,4904,2],30))return
 var k=num(p,'gold')
 if(gold[k]===id){
 if(food&&!take(p,10178))return say(p,'Take some seed from the holder first.')
 set(p,'gold',++k);vars(p,30)
 }
 say(p,hints[k])
}
on(1,[19919],'take-from',function(p){
 if(stage(p)!==30)return
 if(get(p,10178)<6)give(p,10178,6-get(p,10178))
 say(p,'Use odd bird seed on a feeder. '+hints[num(p,'gold')])
})
on(1,[19945],'pull',function(p){if(stage(p)===30){set(p,'gold',0);vars(p,30);say(p,'The eagle tracks reset.')}})
use(10178,[19936,19937,19938,19939,19940,19941,19942,19943,19944],1,function(p,o,i){puzzle(p,i,true)})
;['pull-down','push-up'].forEach(function(op){on(1,[19946,19947,19948,19949,19877,19878],op,function(p,o,i){
 if(i<19946){var l=o.getLocation(),x=l.getX();i=x===1935?19946:x===1925?19947:x===1943?19948:19949}
 if((op==='push-up')!==(num(p,'gold')===6))return say(p,hints[num(p,'gold')])
 puzzle(p,i,false)
})})
on(1,[19950],'take-from',function(p){
 if(stage(p)!==30)return
 if(num(p,'gold')!==11)return say(p,hints[num(p,'gold')])
 if(!get(p,10175)&&give(p,10175))say(p,'The golden feather slides free of the pedestal.')
})
function open(p){
 if(!near(p,door,5))return
 if(p.getLocation().getX()>2003)return go(p,[2001,4948,3])
 if(stage(p)===30){
 if(num(p,'lines')!==15||num(p,'trail')!==4||num(p,'gold')!==11||!trade(p,[[10175,1],[10176,1],[10177,1]],[]))return say(p,'The locks require the three feathers from the western, north-western and eastern tunnels.')
 step(p,45);say(p,'All three locks click open.')
 }
 if(stage(p)>=45)go(p,[2005,4948,3]);else say(p,msg(p,stage(p)))
}
on(1,[19991,19843,19914,19915,19916,19917,19918,4765],'open',open)
;[10175,10176,10177].forEach(function(i){use(i,[19991,19843],1,open)})
on(2,[5133],'walk-past',function(p){
 if(!near(p,guard,5)||stage(p)<45)return
 if(p.getLocation().getX()>2007)return go(p,[2005,4948,3])
 if(stage(p)<60&&!ready(p))return say(p,'The eagle blocks you. Wear an eagle cape and a fake beak.')
 if(stage(p)===45)step(p,50)
 go(p,[2012,4948,3])
})
on(2,[5128],'talk-to',function(p){
 if(!near(p,nest,5))return
 if(stage(p)!==50)return say(p,msg(p,stage(p)))
 if(!ready(p)||!get(p,10171)||!get(p,10172))return say(p,'Nickolaus: Wear your own costume and bring me the second set.')
 menu(p,'Nickolaus: A spare disguise for me?',['Hand over a cape and beak.','Wait here.'],function(i){
 if(!i&&ready(p)&&trade(p,[[10171,1],[10172,1]],[])){step(p,60);say(p,'Nickolaus: Meet me at the tent. I will show you how to catch that ferret.')}
 })
})
on(2,[5129],'talk-to',function(p){
 var s=stage(p)
 if(!near(p,hunter,5))return
 if(s===70&&!get(p,10092)){if(room(p,1))give(p,10092);return}
 if(s!==60)return say(p,msg(p,s))
 menu(p,'Nickolaus: Let the ferret enter the trap first.',['Set the box trap and wait.','Maybe later.'],function(i){
 if(i||!room(p,2))return
 if(trade(p,[],[10008,10092])){step(p,70);say(p,'The door snaps shut. You have caught a ferret for Charlie.')}
 })
})
flights.forEach(function(a){use(954,[a[0]],2,function(p,n){
 if(stage(p)!==100||!near(p,a.slice(1,4),5))return say(p,'Finish helping Charlie first.')
 if(a[0]===5130&&!num(p,'desert'))return say(p,'Push the boulder at the cave north-west of Uzer first. You need 45 Strength.')
 if(a[0]===5132&&p.getSkills().getLevel(16)<35)return say(p,'You need 35 Agility to use the polar handholds.')
 var b=a.slice(4,7),dest=null
 for(var r=0;r<=5&&!dest;r++)for(var x=-r;x<=r&&!dest;x++)for(var y=-r;y<=r;y++){
 var l=[b[0]+x,b[1]+y,b[2]]
 if(!R.isClipped(spot(l))&&!R.getObject(spot(l))){dest=l;break}
 }
 if(!dest)return say(p,'No safe landing is available.')
 if(dest){say(p,'You loop the rope around the '+a[7]+' eagle.');go(p,dest)}
})})
function returnFlight(p,route){
 if(stage(p)!==100)return say(p,'You need to finish Eagles\' Peak first.')
 if(route===19425){
  if(!near(p,[3405,3159,0],5))return
  if(!num(p,'desert')){
   if(p.getSkills().getLevel(2)<45)return say(p,'Moving the boulder takes 45 Strength.')
   set(p,'desert',1);say(p,'You move the boulder aside and clear the desert route.')
  }
 }
 if(route===19753&&!num(p,'vine'))return say(p,'Prop up the young vine with a teasing stick, garden cane or thatch spar first.')
 if(route===19762&&p.getSkills().getLevel(16)<35)return say(p,'You need 35 Agility to cross the polar handholds.')
 if(!get(p,954))return say(p,'Bring a rope to hitch a ride back to the peak.')
 menu(p,'Ride an eagle back to the peak?',['Loop my rope around the saddle.','Stay here.'],function(i){if(i===0&&get(p,954)){populate();go(p,[1995,4982,3])}})
}
on(1,[19425,19753,19762],'enter',function(p,o,id){returnFlight(p,id)})
;[4189,6281,6283,6285,10029].forEach(function(i){use(i,[19966,19753],1,function(p){
 if(stage(p)!==100||!near(p,[2512,2927,0],6)||num(p,'vine'))return
 if(take(p,i)){set(p,'vine',1);api.setVarbit(p,3109,3,true);say(p,'You prop up the vine. You can now reach the jungle cave.')}
})})
on(1,[19966],'climb',function(p){returnFlight(p,19753)})
on(1,[19846,19847],'climb',function(p){returnFlight(p,19762)})
})()

