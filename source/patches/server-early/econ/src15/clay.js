// Scenery occupies one isolated dynamic region. Round inventory never enters the GE.
var nodes9=[[39548,-8,0,1,-1],[39548,8,0,1,-1],[39550,-11,7,2,14],[39565,11,-7,2,10],[39576,-5,-9,3,21],[39588,5,9,3,8],[39552,1,-12,4,14],[39563,-1,12,4,10],[39586,-11,-10,5,8],[39574,11,10,5,21]]
function makeField9(){
 var region=DR8.create(8755);region.setPermanent(true)
 var m=region.getBaseLocation().transform(41,43,0),f={region:region,center:m,nodes:[],kilns:[],bases:[],all:[]}
 function obj(id,x,y,kind,tier,skill,side){
 var l=m.transform(x,y,0),o=new Object5(id,l),n={id:id,l:l,kind:kind,tier:tier||0,skill:skill,side:side}
 SCB9.add(o);f.all.push(n);return n
 }
 nodes9.forEach(function(a){f.nodes.push(obj(a[0],a[1],a[2],'node',a[3],a[4]))})
 ;[-1,1].forEach(function(s,i){f.bases.push(obj(39533,13*s,0,'base',0,0,i));f.kilns.push(obj(39546,4*s,-3*s,'kiln'));tables10.forEach(function(t){obj(t[0],t[3]*s,t[4],'stock',0,0,i)});obj(39515,10*s,-5,'exit',0,0,i);obj(39547,13*s,-4,'altar',0,0,i)})
 obj(39546,0,0,'kiln');field9=f
}
function spawnClay9(u){
 var l=field9.bases[u.side].l.transform(u.side?-2:2,0,0)
 put9(u,l);u.safe=step5+10;u.hp=99;u.bag=[];u.job='gather';u.next=0;u.source=null;u.wep=0;u.arm=0;u.tool=0;u.food=0;u.extra=0;u.style='weapon';u.boost=0;u.target=null;u.conceal=0
 if(u.v){for(var j=7;j<=22;j++){var lv=62+(u.index*11+j*7)%38;u.b.getSkills().setStaticLevel(j,lv);u.b.getSkills().setLevel(j,lv)}u.b.getEquipment().clear();u.b.getEquipment().refresh();u.b.getAppearance().sync()}
}
function beginClay9(g){
 g.stock=[[],[]];g.barr=[0,0];g.stop=g.start+2000
 field9.nodes.forEach(function(n){n.left=20+floor(Math.random()*14)})
 g.list.forEach(function(u){spawnClay9(u);u.guard=u.index===4||u.index===5;u.burglar=u.index===8||u.index===9
 tell9(u,'Stealing Creation - '+(u.side?'blue':'red')+' team. Collect clay, process at a kiln and deposit at your base.')
 tell9(u,'Right-click a participant for Supplies. Use Match options to find clay, a kiln and your base.')
 })
}
function dist9(u,n){return distanceLoc(u.b.getLocation(),n.l)}
function near9(u,ls){return ls.slice().sort(function(a,b){return dist9(u,a)-dist9(u,b)})[0]}
function approach9(u,n){
 if(dist9(u,n)<=2)return true
 if(u.v&&!u.b.getWalkingQueue().hasPath()){
 var pos=u.b.getLocation(),dx=pos.getX()-n.l.getX(),dy=pos.getY()-n.l.getY(),goal=n.l.transform(dx<0?-1:2,dy<0?-1:2,0)
 walk9(u,find5(goal,2)||goal)
 }
 return false
}
function can9(u,n){return n.left>0&&(n.skill<0||u.b.getSkills().getLevel(n.skill)>=(n.tier-1)*20)}
function gather9(u,n){
 if(space10(u)<1||!n||!can9(u,n)||!approach9(u,n)||u.next>step5)return false
 n.left--;u.bag.push({kind:'clay',tier:n.tier});u.score+=15*n.tier;u.next=step5+(u.tool>=n.tier?3:6)
 u.b.animate(new Anim(n.skill===14?625:n.skill===8?879:827));count8('gathers');return true
}
function make9(u,kind){
 var skill={tool:12,weapon:13,armour:13,food:7,barrier:22,bow:9,staff:12,potion:15,pouch:23}[kind]
 if(typeof skill!=='number'||dist9(u,near9(u,field9.kilns))>2)return 0
 var made=0
 u.bag.forEach(function(it){if(it.kind!=='clay'||u.b.getSkills().getLevel(skill)<(it.tier-1)*20)return
 it.kind=kind;made++;u.score+=15*it.tier})
 if(made){count8('kilns');u.b.animate(new Anim(898))}
 return made
}
function equip9(u,kind){
 for(var i=0;i<u.bag.length;i++){
 var it=u.bag[i];if(it.kind!==kind)continue
 if(kind==='pouch'){if(u.extra>=it.tier*2)return false;u.extra=it.tier*2;tell9(u,'Your familiar carries '+u.extra+' extra items.')}
 else if(kind==='barrier')u.g.barr[u.side]+=it.tier*20
 else if(kind==='food')u.food+=1
 else if(kind==='potion')u.boost=step5+50
 else if(kind==='tool')u.tool=it.tier
 else if(kind==='armour')u.arm=it.tier
 else if(/^(weapon|bow|staff)$/.test(kind)){u.wep=it.tier;u.style=kind}
 else return false
 u.bag.splice(i,1);return true
 }
 return false
}
function value9(it){return it.tier*(it.kind==='clay'?15:30)}
function deposit9(u){
 if(dist9(u,field9.bases[u.side])>2||!u.bag.length)return false
 var s=u.g.stock[u.side];u.bag.forEach(function(it){u.score+=value9(it);s.push(it)})
 u.bag=[];count8('deposits');return true
}
function duel9(u,q,steal){
 if(!q||q===u||u.g!==q.g||u.g.done||q.side===u.side)return
 if(q.safe>step5||u.safe>step5||q.conceal>step5||dist9(q,field9.bases[q.side])<=2||dist9(u,field9.bases[u.side])<=2){
 if(steal)tell9(u,'Wait until both players are outside their protected base.');return
 }
 if(u.next>step5){if(steal)tell9(u,'Wait before trying again.');return}
 var d=distance(u.b,q.b)
 if(steal){
 if(d>1){tell9(u,'Move beside your opponent to pickpocket them.');return}
 if(space10(u)<1){tell9(u,'Your bag is full.');return}
 if(!q.bag.length){tell9(u,'Your opponent has an empty bag.');return}
 u.next=step5+6
 if(u.b.getSkills().getLevel(17)+floor(Math.random()*80)>=q.b.getSkills().getLevel(17)+20){u.bag.push(q.bag.pop());count8('thefts');tell9(q,'A rival stole an item.');tell9(u,'You stole '+u.bag[u.bag.length-1].kind+'.')}else tell9(u,'You failed to steal anything.')
 return
 }
 if(d>(u.wep&&u.style!=='weapon'?7:1))return
 u.next=step5+4;u.b.animate(new Anim(u.style==='staff'?711:u.style==='bow'?426:422))
 var hit=max(0,1+floor(Math.random()*(7+u.wep*4))-q.arm+(u.boost>step5?4:0))
 if(dist9(q,field9.bases[q.side])<=5&&u.g.barr[q.side]>0){u.g.barr[q.side]=max(0,u.g.barr[q.side]-hit);return}
 u.score+=min(q.hp,hit)*5;q.hp-=hit
 if(q.hp<=0){
 while(q.bag.length&&space10(u)>0)u.bag.push(q.bag.pop())
 count8('clay KOs');tell9(q,'Defeated. Returning to base.');spawnClay9(q)
 }
}
function botClay9(u){
 if(u.next>step5)return
 var g=u.g,base=field9.bases[u.side]
 if(u.job==='fight'){
 var q=g.list.filter(function(o){return u.side!==o.side&&o.safe<=step5&&dist9(o,field9.bases[o.side])>2}).sort(function(a,b){return distance(a.b,u.b)-distance(b.b,u.b)})[0]
 if(!q||u.timeout<step5){u.job='deposit';return}
 if(distance(u.b,q.b)>1)walk9(u,q.b.getLocation())
 if(u.burglar&&q.bag.length)duel9(u,q,true);else duel9(u,q,false)
 return
 }
 if(u.job==='gather'){
 if(!u.source||!can9(u,u.source)){
 var nodes=field9.nodes.filter(function(n){return can9(u,n)})
 if(!nodes.length){u.job=u.bag.length?'kiln':'deposit';return}
 u.source=choose(nodes)
 }
 if(!gather9(u,u.source)){if(u.bag.length>=26)u.job='kiln';return}
 if(u.bag.length>=(u.guard||u.burglar?5:12)||!u.source.left)u.job='kiln'
 }else if(u.job==='kiln'){
 var n=near9(u,field9.kilns);if(!approach9(u,n))return
 var kind=u.guard?'weapon':u.burglar?'armour':choose(['food','tool','barrier','armour'])
 make9(u,kind);if(kind==='tool'&&!u.tool||kind==='barrier'&&g.barr[u.side]<20||u.guard||u.burglar)equip9(u,kind)
 u.job=u.guard||u.burglar?'fight':'deposit';u.timeout=step5+95;u.next=step5+3
 }else if(approach9(u,base)){deposit9(u);u.source=null;u.job='gather';u.next=step5+4}
}
function clayTick9(g){
 var t=step5-g.start
 if(!g.final&&(!field9.nodes.some(function(n){return n.left})||step5>=g.stop-100)){g.stop=step5+100;g.final=true;say8(g,'One minute remains. Deliver your supplies.')}
 if(step5>=g.stop){close9(g,null);return}
 if(t%2!==0)return
 g.list.forEach(function(u){
 if(u.safe>step5)return
 if(u.v){botClay9(u);return}
 if(u.source&&(!can9(u,u.source)||dist9(u,u.source)>2||space10(u)<1)){if(!u.source.left)tell9(u,'This resource is exhausted.');else if(space10(u)<1)tell9(u,'Your bag is full.');u.source=null}
 if(u.source)gather9(u,u.source)
 if(u.target)duel9(u,u.target,false)
 if(t%50===0)clayCmd9(u,'status',[])
 })
}
function score9(g){var s=[0,0];g.list.forEach(function(u){s[u.side]+=u.score});return s}
function clayCmd9(u,op,a,n){
 var arg=a[1],g=u.g,home=field9.bases[u.side],stock=g.stock[u.side]
 if(op==='guide'){var q=near9(u,field9.nodes.filter(function(v){return can9(u,v)}));tell9(u,'Source '+(q?q.l:'empty')+' / kiln '+near9(u,field9.kilns).l+' / base '+home.l);return}
 if(op==='gather'){if(space10(u)<1){tell9(u,'Your bag is full.');return}if(n&&!n.left){tell9(u,'This resource is exhausted.');return}n=n||near9(u,field9.nodes.filter(function(v){return can9(u,v)}));if(!n||!can9(u,n)||dist9(u,n)>2){tell9(u,'Move beside a resource within your skill level. ::sc guide');return}
 u.source=n;u.target=null;tell9(u,'Gathering class '+n.tier+'. Move away to stop.');return}
 if(op==='make'){u.source=null;tell9(u,'Made '+make9(u,arg||'tool')+'. Stand by a kiln with clay and sufficient skill.');return}
 if(op==='use'){tell9(u,equip9(u,arg)?'Using '+arg+'.':'No matching item.');return}
 if(op==='eat'){if(u.hp>=99){tell9(u,'You are already at full health.');return}if(!u.food)equip9(u,'food');if(!u.food){tell9(u,'No food available.');return}u.food--;u.hp=min(99,u.hp+20);tell9(u,'You eat and recover to '+u.hp+' HP.');return}
 if(op==='deposit'){tell9(u,deposit9(u)?'Deposited. Score '+u.score:'Bring supplies to your own base.');return}
 if(op==='take'&&dist9(u,home)<=5&&space10(u)>0){for(var i=0;i<stock.length;i++)if(stock[i].kind===arg&&u.score>=value9(stock[i])){u.score-=value9(stock[i]);u.bag.push(stock.splice(i,1)[0]);tell9(u,'Withdrawn.');return}tell9(u,'Insufficient score or stock.');return}
 if(op==='fight'||op==='steal'){var enemy=g.list.filter(function(o){return o.side!==u.side}).sort(function(a,b){return distance(u.b,a.b)-distance(u.b,b.b)})[0]
 u.source=null;if(op==='steal'){u.target=null;duel9(u,enemy,true)}else{u.target=enemy;tell9(u,'Target '+nick(enemy.b)+'. Close the distance to attack.')}return}
 if(op==='stop'){u.target=null;u.source=null;return}
 if(op==='bag'){tell9(u,u.bag.map(function(it){return it.kind+it.tier}).join(' ').slice(0,160)||'Empty');return}
 tell9(u,'Red/blue '+score9(g).join('/')+' | you '+u.score+' | HP '+u.hp+' | items '+u.bag.length+' | '+Math.ceil((g.stop-step5)*0.6)+'s remaining.')
}
;[[39533,'deposit-all','deposit'],[39546,'process','make']].concat(nodes9.map(function(n){return [n[0],'collect','gather']})).forEach(function(x){listen9(x[0],1,x[1],function(p,node){
 var u=rosters9.get(p);if(!u||u.g.key!=='Clay')return
 var n=field9.all.filter(function(a){return a.id===node.getId()&&distanceLoc(a.l,node.getLocation())===0})[0]
 if(n&&x[2]==='deposit'&&n.side!==u.side){tell9(u,'Use your own team deposit table.');return}
 if(n&&x[2]==='make'){kilnMenu9(u);return}
 if(n)clayCmd9(u,x[2],['','tool'],n)
})})

var tables10=[
 [39534,'take-clay','clay',13,4],[39535,'take-barrier','barrier',16,-6],[39536,'take-tool','tool',16,-4],
 [39537,'take-weapon','weapon',16,-2],[39538,'take-armour','armour',16,0],[39539,'take-bow','bow',16,2],
 [39540,'take-armour','armour',16,4],[39541,'take-weapon','staff',16,6],[39542,'take-armour','armour',13,6],
 [39543,'take-potion','potion',13,-6],[39544,'take-food','food',13,-2],[39545,'take-pouch','pouch',13,2]
]
function space10(u){return 28+u.extra-u.food-u.bag.length}
function table10(u,n,kind){
 if(u.side!==n.side){tell9(u,'Only your team can use your own supply tables.');return}
 if(dist9(u,n)>3){tell9(u,'Stand beside the supply table first.');return}
 var stock=u.g.stock[u.side],found=stock.filter(function(it){return it.kind===kind}).sort(function(a,b){return b.tier-a.tier})
 if(!found.length){tell9(u,'No '+kind+' is in team storage. Process clay at a kiln and deposit the supplies.');return}
 if(space10(u)<1){tell9(u,'Your bag is full.');return}
 var it=found.filter(function(q){return value9(q)<=u.score})[0]
 if(!it){tell9(u,'You need at least '+value9(found[found.length-1])+' personal points.');return}
 stock.splice(stock.indexOf(it),1);u.score-=value9(it);u.bag.push(it)
 tell9(u,'Took class '+it.tier+' '+kind+' for '+value9(it)+' points.')
 if(kind!=='clay')menu9(u.b,'Use '+kind+' now?',['Use','Keep in bag'],function(i){
 if(!i&&rosters9.get(u.b)===u&&u.bag.indexOf(it)>=0)clayCmd9(u,'use',['use',kind])
 })
}
tables10.forEach(function(t){listen9(t[0],1,t[1],function(p,o){
 var u=rosters9.get(p);if(!u||u.g.key!=='Clay')return
 var n=field9.all.filter(function(r){return r.id===o.getId()&&distanceLoc(r.l,o.getLocation())===0})[0]
 if(n)table10(u,n,t[2])
})})
