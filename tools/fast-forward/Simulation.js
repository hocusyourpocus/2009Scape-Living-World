// Bot progress. Session-level projection for Living World 12.10.
var floor=Math.floor, min=Math.min,max=Math.max,abs=Math.abs,round=Math.round,DAY=86400,CAP=100000000000000;
function ok(x,msg){if(!x)throw Error(msg)}
function nat(v,lim){return typeof v==='number'&&v>=0&&v<=lim&&floor(v)===v}
function hash(s){var h=31;for(var q=0;q<s.length;q++)h=(h*31+s.charCodeAt(q))%1000003;return h}
function personality(n){return ['quiet','friendly','frugal','competitive','easygoing'][hash(n)%5]}
function mark11(){} // The complete state is serialized in a single SQLite transaction.
function lw15Enabled(){return !!S.settings.cognitive13}
function questAllows20(){return true} // initResident19 completes implemented quests for every resident.
function canPick20(r,k,t){return r.levels[k]<99}
var S=JSON.parse(inputState),last=S,age=0,dayIndex=0,start=S.seconds,duration=elapsedHours*3600,stop=start+duration,baseDay=floor(start/DAY);
var knobs=S.settings, profiles=S.ai11&&S.ai11.profiles, town=S.town, workers=S.workers, residents=[], workforce=[];
ok(S.v===2&&profiles&&S.ai11.version===12.2&&Array.isArray(town)&&Array.isArray(workers)&&workers.length===40&&knobs,'Expected a Living World 12.10 save. Start and close this world normally first.');
ok(nat(elapsedHours,555555)&&elapsedHours>0&&nat(start,2000000000-duration)&&start%6===0&&nat(S.cycles,2000000000)&&nat(S.gp,CAP)&&nat(S.buyers,CAP)&&nat(knobs.worldTarget,20000)&&knobs.worldTarget>0,'Check the world clock, treasury and population target. Use a shorter duration if this world is near the clock limit.');
ok(S.items&&S.ledger&&S.intake13&&S.ai11.migrationDone&&nat(xpRate,1000000) && xpRate>=1,'Unrecognized world settings.');
ok(knobs.cognitive13===1&&knobs.population13===1,'This simulator requires the standard cognitive and population features enabled.');
if(!S.ai11.world16)S.ai11.world16=uniqueWorld;
var names=poolText.split(/\r?\n/),used=Object.create(null),startCount=town.length;
var seed=LWMind.hash(S.ai11.world16+'/'+start)||1731;
function rand(){seed^=seed<<13;seed^=seed>>>17;seed^=seed<<5;return seed>>>0}
function key(name){return 'p_'+String(name).toLowerCase()}
function reserve(n){if(n){used[key(n.name||n)]=true;used[key(String(n.name||n).replace(/[ _]+/g,' '))]=true}}
function reserveAll(obj){Object.keys(obj||{}).forEach(function(k){reserve(obj[k])})}
reserveAll(profiles);reserveAll(S.native);reserveAll(S.sport);reserveAll(S.lw5&&S.lw5.bots);
JSON.parse(exclusions).forEach(reserve);
var limit=min(12000,knobs.worldTarget*10);limit=max(limit,knobs.worldTarget);
var quota=max(3,min(24,Math.ceil(limit/1000)+3)),liveCount=0;
var stats={hours:0,sessions:0,work:0,contacts:0,trades:0,coins:0,xp:0,added:0,exits:0,returns:0,rests:0,blocks:0,matched:0,trained:0};
var seen=Object.create(null),budget=0,ledgerStart=S.gp+S.buyers,ledgerEnd=0,made19=0,gone19=0;
var skills='Attack Defence Strength Hitpoints Ranged Prayer Magic Cooking Woodcutting Fletching Fishing Firemaking Crafting Smithing Mining Herblore Agility Thieving Slayer Farming Runecrafting Hunter Construction Summoning'.split(' ');
var levels=[0,0],sum=0;
for(var i=1;i<99;i++){sum+=floor(i+300*Math.pow(2,i/7));levels[i+1]=floor(sum/4)}
function lvl(x){var a=1,b=100;while(b-a>1){var m=(a+b)>>1;if(levels[m]<=x)a=m;else b=m}return a}
function total(list){var n=0;for(var i=0;i<list.length;i++)n+=list[i];return n}
function initial(){var lv=[];for(var i=0;i<24;i++)lv[i]=i===3?10:i===15?3:i===23?4:1;return lv}
function actor(r){var sk={getLifepoints:function(){return r.levels[3]},getMaximumLifepoints:function(){return r.levels[3]},getStaticLevel:function(i){return r.levels[i]}};
 return {getSkills:function(){return sk}}}
function register(w,fresh){
 var k=key(w.name),r=profiles[k],id=k.slice(2);
 ok(w.name&&!seen[k]&&nat(w.cash,CAP),'Duplicate or invalid resident in this save.');
 seen[k]=true;reserve(w);if(!fresh)ledgerStart+=w.cash;
 if(!r)r=profiles[k]=initialRecord(w.name,'offline');
 ok(key(r.name)===k&&Array.isArray(r.skills)&&Array.isArray(r.levels)&&r.friends&&r.traits,'Incomplete resident profile.');
 var d=w.created13===undefined?baseDay:w.created13;
 var a=w.life13||(w.life13=population13.create(id,d,13));
 ok(a.id===id&&a.version===1&&nat(a.lastDay+1,baseDay+dayIndex+1)&&nat(a.createdDay,baseDay+dayIndex)&&/^(active|inactive|retired)$/.test(a.status)&&nat(a.sessions,2147483647),'Inconsistent resident timeline.');
 var lv=initial(),xp=lv.map(function(z){return levels[z]});
 if(r.residentSaved)ok(r.skills.length===24&&r.levels.length===24,'Resident missing saved skill values.');
 if(r.skills.length){
   ok(r.skills.length===24&&r.levels.length===24,'Partial skill record.');
   for(var h=0;h<24;h++){
     var x=r.skills[h],n=r.levels[h];ok(nat(n,99)&&n>=1&&typeof x==='number'&&x>=0&&x<=200000000,'Invalid resident skill.');
     xp[h]=max(x,levels[n],xp[h]);lv[h]=lvl(xp[h]);
   }
 }
 if(a.status!=='retired')liveCount++;
 var v={w:w,r11:r,a:a,b:actor(r),fresh:fresh,base:lv,x0:xp,gp:w.cash,time:0,n:0,xp:0,met:0,ex:0,f0:Object.keys(r.friends).length,first:0,stamp:0,focus:-1,h:hash(k),hours0:0};
 residents.push(v);
}
town.forEach(function(w){register(w,false)});
function nextName(){
 while(names.length){
  var j=rand()%names.length,n=names[j].trim();names[j]=names[names.length-1];names.pop();
  if(/^[A-Za-z0-9][A-Za-z0-9 ]{0,11}$/.test(n)&&!used[key(n)]&&n.indexOf('  ')<0&&!/^(mod |admin|owner|system|null$|constructor$)/i.test(n))return n
 }
 throw Error('No unused resident names left.')
}
var entryJobs=[0,1,4,6,8,11,14,15,33,36],entrySkills=[14,14,12,10,10,0,14,8,12,19];
function intake(day,permitted){
 var a=S.intake13;if(a.day!==day){a.day=day;a.created=0}
 while(permitted-- > 0&&a.created<quota&&liveCount<limit&&town.length<20000){
  var n=nextName(),h=hash(n),j=h%10,w={name:n,job:entryJobs[j],skill:entrySkills[j],xp:0,cash:500,gear:0,game:floor(h/10)%3,trips:0,sales:0,beginner13:true,created13:day};
  town.push(w);register(w,true);stats.added++;a.created++;budget+=500
 }
}
function activate(v){
 var r=v.r11;
 if(!v.n){
  r.skills=v.x0.slice();r.levels=v.base.slice();
  r.residentSaved=true;r.persistent=true;r.role='resident';
  if(!r.individual16&&r.birth16===undefined)r.birth16=v.a.createdDay;
  if(!r.bag)r.bag=[];if(!r.gear)r.gear=[];
  if(!r.events)r.events={xp:0,skills:{},kills:0,deaths:0,resources:0};
  if(!r.events.skills)r.events.skills={};
  r.curriculum12=null;r.want12=null;
  ok(!!lw16.get(r,true),'Unrecognized cognitive record. Nothing will be applied.');
 }
}
// The installed server supplies the catalogue, recipes, stock targets and demand.
// This simulation never fills or withdraws a human player's exchange order.
var stock=JSON.parse(stockText),products={},flow=[],itemNames={};
ok(typeof market17==='object'&&market17.version===1&&market17.jobs.length===40,'Unsupported market version in this server. Update this tool.');
JSON.parse(itemText).forEach(function(g){itemNames[g.id]=g.name});
function supplyOf(id){
 if(!market17.spec[id]&&!market17.basics[id])return 'Not simulated';
 if(noSource[id])return 'Players or live residents';
 return made17[id]?'Workers and residents':'Daily supply in game'
}
var noSource={},made17={};
market17.unavailable().forEach(function(id){noSource[id]=1});
market17.jobs.forEach(function(j){made17[j[1]]=1});
Object.keys(market17.crafts).forEach(function(k){market17.crafts[k].forEach(function(c){made17[c[0]]=1})});
Object.keys(market17.spec).concat(Object.keys(market17.basics)).concat(Object.keys(stock)).forEach(function(key){
 if(products[key])return;
 var id=+key,known=!!(market17.spec[id]||market17.basics[id]),p=S.items[id],n=stock[id]||0;
 ok(nat(n,2147483647),'Invalid exchange stock '+id);
 if(known)ok(p&&nat(p.p,2147483647)&&p.p>0&&nat(p.base,2147483647)&&p.base>0&&Array.isArray(p.history),'Invalid exchange item '+id);
 else if(!n)return;
 products[id]={p:p||{p:0},id:id,label:itemNames[id]||'Item '+id,target:known?market17.target(id):0,n0:n,n:n,start:p?p.p:0,put:0,take:0,from:supplyOf(id)};flow.push(products[id])
});
var treasury0=S.gp;
function room(v,cost){
 var w=v.w,r=v.r11,extra=(w.home6&&w.home6.bank||0)+(w.bankGP||0);
 if(r){extra+=(r.vault&&r.vault[995]||0);var b=r.bag||[];for(var j=0;j<b.length;j++)if(b[j][1]===995)extra+=b[j][2]}
 return nat(w.cash+extra+cost,CAP)&&w.cash+extra+cost<=CAP-10000000000
}
function deal(v,id,sale,qty){
 if(!knobs.industry||!knobs.trade13||!id)return 0;
 var m=products[id],w=v.w,r=v.r11,p=m.p.p;
 if(sale)qty=min(qty,max(0,m.target-m.n),floor(max(0,S.gp-market17.reserve)/p));
 else qty=min(qty,m.n,floor(max(0,w.cash-100)/p));
 if(qty<1)return 0;
 var cost=qty*p;
 if(sale?!room(v,cost):S.gp+cost>CAP)return 0;
 if(sale){
  S.gp-=cost;w.cash+=cost;m.n+=qty;m.put+=qty;m.p.sell+=qty;
  S.ledger.bought+=qty;S.ledger.paid+=cost;
  if(r){r.earned+=cost;w.trips++;w.sales++;r.events.resources=(r.events.resources||0)+qty}
  else {w.funds.sell+=cost;w.units+=qty}
 }else{
  S.gp+=cost;w.cash-=cost;m.n-=qty;m.take+=qty;m.p.buy+=qty;
  S.ledger.sold+=qty;S.ledger.received+=cost;
  if(r)r.spent+=cost;else w.funds.buy+=cost;
 }
 v.ex++;stats.trades++;stats.coins+=cost;
 if(r&&v.deep)lw16.peerReceipt(r,sale?'sale':'purchase',id,qty);
 return qty
}
// Run the server's own worker, customer and pricing rules at the simulated time.
var clock=start,cycles0=S.cycles;
var shared={S:S,customers:true,pressure:{},
 stock:function(id){return products[id]?products[id].n:0},price:function(id){return S.items[id]},
 put:function(id,n){var m=products[id];ok(nat(n,2147483647),'Invalid stock '+id);if(n>m.n)m.put+=n-m.n;else m.take+=m.n-n;m.n=n},
 room:function(w,n){return room({w:w},n)},commission:function(){},evidence:function(v,p){return p},
 worked:function(i,n){
  var v=workforce[i],f=v.w.funds,moved=f.buy+f.sell;
  v.n++;v.ex+=n;stats.work++;stats.trades+=n;stats.coins+=moved-v.funds;v.funds=moved
 }};
function market(t){
 while(clock<t){
  clock=min(t,(floor(clock/1800)+1)*1800);S.seconds=clock;
  S.cycles=cycles0+floor(clock/60)-floor(start/60);
  market17.advance(shared,1000000);
  if(clock%1800===0)market17.reprice(shared)
 }
}
// The 40 economic jobs store work XP separately from resident skills.
var jobBase=market17.jobs.map(function(j){return j[5]});
workers.forEach(function(w,i){
 ok(w.name&&nat(w.xp,9007199254740991)&&nat(w.cash,CAP)&&w.funds&&!seen[key(w.name)],'Invalid or overlapping worker profile.');
 seen[key(w.name)]=true;reserve(w);ledgerStart+=w.cash;
 workforce.push({w:w,gp:w.cash,x0:w.xp,base:lvl(w.xp+levels[jobBase[i]]),n:0,ex:0,funds:w.funds.buy+w.funds.sell,job:market17.jobs[i][0]})
});
// Return working capital that older versions of this tool took from processing jobs.
market17.prepare(shared);
// Base XP per training hour at higher levels. Session time also includes travel and breaks.
var rates=[29100,28400,30200,18500,26200,12800,29300,47500,24100,40200,19200,43100,27000,23900,20100,19200,19600,30100,14100,13800,13300,26900,33200,20100];
// Pick something this resident can make, favouring emptier shelves.
function craft(k,v,h,lot){
 var list=market17.crafts[k],best=null,low=9,wallet=v.w.cash-100;if(!list||!knobs.industry||!knobs.trade13)return null;
 for(var i=0;i<list.length;i++){
  var c=list[(i+h%list.length)%list.length],cost=0,ops=lot*c[4],out=products[c[0]];
  if(v.r11.levels[k]<c[1])continue;
  for(var id in c[2]){ops=min(ops,floor(products[id].n/c[2][id]));cost+=c[2][id]*products[id].p.p}
  if(cost)ops=min(ops,floor(wallet/cost));
  if(ops<1)continue;
  var full=out?out.n/out.target:.5;if(full<low){low=full;best={c:c,ops:ops}}
 }
 return best
}
var needs={4:1,5:1,6:1,7:1,9:1,11:1,12:1,13:1,15:1,20:1,22:1};
var danger={0:1,1:1,2:1,4:1,6:1,18:1};
function gain(v,k,n,t){
 var r=v.r11,x=r.skills,lv=r.levels;
 if(lv[k]>=99||n<1)return;
 var amt=min(n,200000000-x[k]);x[k]+=amt;lv[k]=lvl(x[k]);
 v.xp+=amt;r.earnedXP+=amt;stats.xp+=amt;
 LW14Skills.earned(r,k,t,amt,lv[k]);progression15.earned(r,k,amt,lv[k]);
}
function session(v,t,seconds,windowStart){
 S.seconds=t;age=0;
 activate(v);
 var r=v.r11,w=v.w,lv=r.levels,ids=[],mat={},h=rand(),focus=r.interests[(h>>>8)%3];
 var hours=seconds/3600,cash19=w.cash,sold19=0;
 v.time+=seconds;v.n++;v.stamp=t;v.sessionEnd=t+seconds;stats.sessions++;stats.hours+=hours;
 if(v.a.lastSession<windowStart)population13.markLogin(v.a,t);
 r.seen=t;
 v.deep=(v.n-1)%12===0;
 for(var j=0;j<24;j++){
  if(lv[j]<99){
   ids.push(j);
   if(needs[j]&&craft(j,v,h,1))mat[j]=true
  }
 }
 if(!ids.length)return;
 var base=ids[h%ids.length],p=(h>>>16)%100;
 if(p<29)base=focus;else if(p<47)base=w.skill;else if(p<65)base=v.focus;
 if(w.cash<165&&h%3)base=[8,10,14,19][(h>>>4)%4];
 if(ids.indexOf(base)<0)base=ids[h%ids.length];
 if(v.deep){
  base=lw16.pick(v,ids,lv,base,{},mat,true);v.focus=base
 }
 var k=LW14Skills.pick(r,t,ids,lv,base,{focus:focus,safe:true,material:mat,hasQuest:questAllows20});
 if(k<0){stats.blocks++;return}
 if(v.deep)lw16.chosen(v,k);
 progression15.selected20(r,k);progression15.attempt(r,k);
 var lot=1+floor(min(7,hours*1.2)),eff=.42+((h>>>3)%32)/100,plan=craft(k,v,h>>>9,lot);
 if(plan){
  for(var need in plan.c[2])ok(deal(v,+need,false,plan.c[2][need]*plan.ops)===plan.c[2][need]*plan.ops,'Ingredients did not settle.');
  if(plan.c[0])sold19=deal(v,plan.c[0],true,plan.ops*plan.c[3])
 }else if(needs[k]){eff*=.46;stats.blocks++} // Time spent sourcing own inputs.
 if((h>>>7)%13===0){
  eff*=.48;
  if(!v.deep&&v.n%4===0)lw16.receipt(v,'activity',['castle-wars','pest-novice','fishing-trawler'][v.h%3],1,0);
 }
 var n=max(1,floor(hours*eff*(xpRate/1000)*rates[k]*(.19+.81*lv[k]/99)));
 gain(v,k,n,t);
 if(danger[k])gain(v,3,floor(n/3),t);
 if(k===18)gain(v,[0,1,2,4,6][h%5],floor(n*.7),t);
 // Loot, gathered goods and spending. New GP comes only from coin drops, alchemy and general stores.
 var pay19=income19.offline({S:S,v:v,skill:k,xp:n,rate:xpRate/1000,before:cash19,sold:sold19,shopping:!!knobs.demand,fundCap:180000,rand:rand,room:room,deal:deal,stocked:function(id){return !!products[id]&&products[id].target>0}});
 made19+=pay19.made;gone19+=pay19.gone;
 r.cash=w.cash;
 if(v.deep){
  lw16.action(r,v.b,'xp',k);cognition13.event(r,'xp',k,t);
 }
 r.targetSkill=k;r.goal='Train '+skills[k];r.plan='train';
}
function mingle(v,b,t){
 if(!b||v===b||!knobs.chat||t>=b.sessionEnd||t-b.stamp>3600)return;
 S.seconds=t;
 var kind=rand()%12?'attendance':'disagreement';
 function remember(v,b){
  bind(v.r11,b.w.name,kind==='attendance'?2:-1);
  cognition13.encounter(v.r11,b.w.name,t,'meet');
  lw16.contact(v.r11,b.w.name,kind);v.met++
 }
 remember(v,b);remember(b,v);stats.contacts++
}
function elapsed(seconds){
 var d=floor(seconds/DAY),h=floor(seconds%DAY/3600),m=floor(seconds%3600/60),s=seconds%60;
 return [(d?d+'d':''),(h?h+'h':''),(m?m+'m':''),(s?s+'s':'')].filter(Boolean).join(' ')||'0h';
}
var snapshots=[],interval=max(1,Math.ceil(duration/(14*DAY)));
function sample(t){snapshots.push([elapsed(t-start),residents.length,liveCount,stats.sessions,round(stats.xp),stats.trades,stats.contacts])}
sample(start);
function nextDay(){
 var from,until,d=baseDay+dayIndex;
 // Calendar days are split at midnight, including both partial endpoints.
 from=max(start,d*DAY);until=min(stop,(d+1)*DAY);
 var bins=[],x,j;
 for(j=0;j<24;j++)bins[j]=[];
 if(until-from>=6)intake(d,floor((until-from)/6)*2);
 var first=rand()%residents.length;
 for(j=0;j<residents.length;j++){
  var v=residents[(j+first)%residents.length],a=v.a,prev=a.status;
  if(prev==='retired'){a.lastDay=d;continue}
  population13.update(a,d,13);
  if(a.status==='retired'){liveCount--;stats.exits++;continue}
  if(a.status==='inactive'){if(prev!=='inactive')stats.rests++;continue}
  if(prev==='inactive'){a.returned14=d;stats.returns++}
  for(var q=d-1;q<=d;q++){
   var win=LW14Community.windowFor(a,q,13);if(!win)continue;
   var at=max(from,win.start),end=min(until,win.end);
   if(at>=end)continue;
   var len=end-at-max(0,min(end,win.resume)-max(at,win.pause));
   if(len<120)continue;
   bins[floor((at-d*DAY)/3600)].push({v:v,t:at,len:len,windowStart:win.start})
  }
 }
 var slots=[];
 for(var hr=0;hr<24;hr++){
  market(min(until,max(from,d*DAY+hr*3600)));
  var group=bins[hr];if(!group.length)continue;
  var now=d*DAY+hr*3600;
  slots=slots.filter(function(f){return f>now});
  var roomHere=max(0,knobs.worldTarget-slots.length);
  if(group.length>roomHere)group.length=roomHere;
  group.sort(function(a,b){return a.t-b.t});
  var near=[];
  for(j=0;j<group.length;j++){
   var e=group[j],v=e.v;
   session(v,e.t,e.len,e.windowStart);slots.push(e.t+e.len);
   if(v.n%7===1&&(rand()%100)<25+v.r11.traits.social*.60){
    var side=v.h%7; mingle(v,near[side]||near[7],e.t);near[side]=v;near[7]=v
   }
  }
 }
 market(until);S.seconds=until;
 dayIndex++;
 if(until===stop||(dayIndex%interval===0&&stop-until>=interval*DAY/2))sample(until);
}
function step(days){
 for(var k=0;k<days&&S.seconds<stop;k++)nextDay();
 return elapsed(S.seconds-start)+' / '+elapsed(duration)+'   |   '+residents.length+' residents   |   '+stats.sessions+' session segments'
}
function complete(){
 ok(S.seconds===stop,'The requested duration did not complete.');
 ok(S.cycles===cycles0+floor(stop/60)-floor(start/60),'The market clock did not complete.');
 residents.forEach(function(v){
  var r=v.r11,w=v.w;
  ok(nat(w.cash,CAP)&&v.a.lastDay<=floor(stop/DAY),'Invalid ending account');
  ledgerEnd+=w.cash;
  if(!v.n)return;
  var l=r.levels,ex=r.skills,extra=0;
  if(v.xp>0)stats.trained++;
  for(var i=0;i<24;i++){
   ok(ex[i]>=v.x0[i]&&ex[i]<=200000000&&l[i]===lvl(ex[i]),'XP and level mismatch');
   extra+=ex[i]-v.x0[i]
  }
  ok(abs(extra-v.xp)<.1,'Experience did not reconcile.');
  r.observedLevels=l.slice();r.hp=l[3];
  r.combat=floor((l[1]+l[3]+floor(l[5]/2)+floor(l[23]/2))*.25+.325*max(l[0]+l[2],floor(1.5*l[4]),floor(1.5*l[6])));
  r.cash=w.cash;r.persistent=true;
  ok(lw16.get(r,false)&&r.individual16.mind.now<=stop,'Invalid ending memory.');
 });
 workforce.forEach(function(v){ledgerEnd+=v.w.cash;ok(nat(v.w.cash,CAP)&&v.w.xp>=v.x0,'Invalid worker result')});
 ok(nat(ledgerStart,9007199254740991)&&ledgerStart+budget+made19-gone19===ledgerEnd+S.gp+S.buyers,'GP did not balance.');
 ok(!lw16.stats.invalid&&!lw16.stats.errors,'Cognitive validation failed. No changes applied.');
 var rows=[];
 flow.forEach(function(m){
  ok(m.n===m.n0+m.put-m.take&&nat(m.n,2147483647),'Stock did not reconcile.');
  if(m.n!==m.n0)rows.push([m.id,m.n])
 });
 return JSON.stringify(rows)
}
function validateSaved(){
 var saved=JSON.parse(checkText),counts=JSON.parse(checkStock);
 flow.forEach(function(m){ok((counts[m.id]||0)===m.n,'Market stock readback failed for '+m.id)});
 workforce.forEach(function(v,i){
  var w=saved.workers[i];
  ok(w.name===v.w.name&&w.xp===v.w.xp&&w.cash===v.w.cash,'Worker reload failed.');
 });
 checkStock=null;
 ok(saved.seconds===start+duration&&saved.cycles===S.cycles&&saved.town.length===town.length&&saved.workers.length===40&&saved.gp===S.gp&&saved.buyers===S.buyers&&saved.market17.slot===floor(stop/600),'Database readback failed.');
 var old=last;last=saved;
 residents.forEach(function(v,i){
  var w=saved.town[i],r=saved.ai11.profiles[key(w.name)];
  ok(w.name===v.w.name&&w.cash===v.w.cash&&r&&r.name===v.r11.name,'Resident reload failed.');
  if(v.n){
   ok(r.residentSaved&&r.skills.length===24&&r.levels.length===24&&lw16.get(r,false),'Cognitive reload failed.');
   for(var k=0;k<24;k++)ok(r.skills[k]===v.r11.skills[k]&&r.levels[k]===v.r11.levels[k],'XP readback failed.');
  }
 });
 last=old;checkText=null;
 return 'Verified '+town.length+' residents, 40 workers and '+lw16.stats.decisions+' cognitive plans.'
}
'ready'

;function reportData(){
 var data={world:worldName,origin:start,end:stop,elapsedHours:elapsedHours,total:town.length,first:startCount,stats:stats,rate:xpRate/1000,skills:skills,timeline:snapshots,stock:[],people:[],workers:[],treasury:[treasury0,S.gp],repair:S.market17.repair&&S.market17.repair.at===start?S.market17.repair:null,plan:lw16.stats.decisions};
 flow.slice().sort(function(a,b){return (b.n>0)-(a.n>0)||(a.label<b.label?-1:a.label>b.label?1:a.id-b.id)}).forEach(function(m){data.stock.push([m.label,m.start,m.p.p,m.n0,m.put,m.take,m.n,m.from])});
 residents.forEach(function(v){
  var r=v.r11,lv=v.n?r.levels:v.base;
  data.people.push([v.w.name,v.fresh,v.a.status,v.a.cadence,v.a.createdDay-baseDay,round(v.time/36)/100,round(v.xp),total(v.base),total(lv),v.gp,v.w.cash,v.ex,v.met,v.f0,Object.keys(r.friends).length,v.base,lv,v.x0.map(function(x,i){return v.n?round(r.skills[i]-x):0})])
 });
 workforce.forEach(function(v,i){data.workers.push([v.w.name,v.job,v.n,v.w.xp-v.x0,v.base,lvl(v.w.xp+levels[jobBase[i]]),v.ex,v.gp,v.w.cash])});
 return JSON.stringify(data).replace(/</g,'\\u003c').replace(/>/g,'\\u003e').replace(/&/g,'\\u0026').replace(/\u2028/g,'\\u2028').replace(/\u2029/g,'\\u2029')
}
function csvData(){
 var result=[];
 function row(arr){result.push(arr.map(function(x){
  if(typeof x==='number')return String(x);
  var s=String(x);if(/^[\s]*[+\-=@\t\r]/.test(s))s="'"+s;
  return '"'+s.replace(/"/g,'""')+'"'
 }).join(','))}
 var title=['Bot','Group','Status','Schedule or job','Hours','Work shifts','XP gained','Total level before','Total level after','GP before','GP after','Market trades','Encounters','Contacts before','Contacts after','Job level before','Job level after'];
 skills.forEach(function(k){title.push(k+' before',k+' after',k+' XP gained')});row(title);
 residents.forEach(function(v){
  var r=v.r11,lv=v.n?r.levels:v.base;
  var a=[v.w.name,v.fresh?'New':'Original',v.a.status,v.a.cadence,round(v.time/36)/100,'',round(v.xp),total(v.base),total(lv),v.gp,v.w.cash,v.ex,v.met,v.f0,Object.keys(r.friends).length,'',''];
  v.base.forEach(function(n,k){a.push(n,lv[k],v.n?round(r.skills[k]-v.x0[k]):0)});row(a)
 });
 workforce.forEach(function(v,i){
  var a=[v.w.name,'Worker','Staff',v.job,'',v.n,v.w.xp-v.x0,'','',v.gp,v.w.cash,v.ex,'','','',v.base,lvl(v.w.xp+levels[jobBase[i]])];
  while(a.length<title.length)a.push('');row(a)
 });
 return result.join('\r\n')+'\r\n'
}
'ready'
