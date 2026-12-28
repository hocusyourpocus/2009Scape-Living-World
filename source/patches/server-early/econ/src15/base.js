(function(){
'use strict'
var J=Java.type, GW=J('core.game.world.GameWorld'), Pulse=J('core.game.system.task.Pulse'), DB=J('core.game.ge.GEDB'), GE=J('core.game.ge.GrandExchange').Companion, Offer=J('core.game.ge.GrandExchangeOffer'), State=J('core.game.ge.OfferState'), I=J('java.lang.Integer'), prices=J('core.game.system.command.sets.LocalEconomy').prices
var AI=J('core.game.bots.AIPlayer'), L=J('core.game.world.map.Location'), PF=J('core.game.world.map.path.Pathfinder'), Anim=J('core.game.world.update.flag.context.Animation'), Item=J('core.game.node.item.Item'), Repo=J('core.game.world.repository.Repository')
var UNIT=J('kotlin.Unit').INSTANCE, cmd='core.game.system.command.', mapping=J(cmd+'CommandMapping').INSTANCE
var people=[],last=null,err='',tick=0,db=null,S=null,book={},dirty={},orders=[],floor=Math.floor,min=Math.min,max=Math.max
function log(s){java.lang.System.out.println('[Hybrid GE] '+s)}
function check(v,s){if(!v)throw Error(s)}
// [anchor GP, target units, maximum reserve replenishment per active hour, expenditure per production cycle]
var spec={954:[45,120,20,0],1941:[20,480,100,0],583:[20,50,10,0],440:[95,140,20,0],453:[175,280,40,0],2353:[510,90,8,1],2:[160,600,80,15],
1779:[85,160,24,0],1777:[158,200,18,6],377:[200,90,10,0],379:[245,100,15,4],383:[800,60,6,0],385:[960,70,8,3],
1511:[35,280,20,3],1521:[50,300,25,4],1519:[25,320,25,6],1517:[40,250,16,4],1515:[380,200,12,3],1513:[1180,90,4,1],
7936:[105,500,60,8],561:[245,240,24,5],563:[300,180,20,3],556:[13,600,80,12],882:[7,500,60,8],
1739:[120,80,10,0],1741:[155,60,6,2],317:[14,70,10,1],315:[20,60,10,2],526:[76,180,12,4],536:[2100,60,0,1],1753:[1650,60,0,1]}
// role, product, units, input costs, skill, starting level, bank and work tiles, animation, tool
var jobs=[
['Iron miner',440,8,{},14,36,[3185,3436,3178,3391],625,1275],
['Coal miner',453,16,{},14,62,[3013,3356,3021,3339],625,1275],
['Smelter',2353,8,{440:1,453:2},13,51,[3093,3490,3110,3498],899,2347],
['Cannon smith',2,24,{2353:1},13,54,[3093,3493,3109,3497],899,2347],
['Flax picker',1779,10,{},12,12,[2725,3492,2741,3444],827,0],
['Spinner',1777,10,{1779:1},12,34,[2723,3491,2716,3469],894,0],
['Lobster fisher',377,7,{},10,53,[2808,3440,2835,3432],619,0],
['Cook',379,7,{377:1},7,62,[2808,3439,2819,3445],896,0],
['Shark fisher',383,5,{},10,82,[2811,3441,2843,3431],618,0],
['Chef',385,5,{383:1},7,89,[2810,3439,2815,3446],896,0],
['Tanner',1741,4,{1739:1},12,23,[3269,3167,3274,3191],0,0],
['Hide trader',1739,4,{},0,29,[3254,3269,3258,3275],0,1323],
['Rune trader',561,6,{7936:1},20,57,[3168,3488,3160,3492],0,1381],
['Law trader',563,5,{7936:1},20,62,[3161,3487,3166,3493],0,1383],
['Essence miner',7936,20,{},14,47,[3254,3420,3253,3401],0,1275],
['Willow cutter',1519,6,{},8,39,[3092,3242,3086,3230],867,1359]]
var extra={
314:[6,550,75,4],52:[8,360,60,0],53:[18,360,45,0],39:[10,290,45,0],40:[13,250,30,2],41:[40,220,30,1],884:[36,380,45,6],886:[66,300,40,5],
58:[84,60,0,1],847:[280,65,0,2],66:[447,60,0,0],855:[680,60,0,2],2351:[160,100,8,2],2349:[98,90,6,1],436:[57,130,12,1],438:[56,130,12,1],
554:[8,700,70,12],555:[14,700,70,10],557:[11,700,70,10],558:[12,450,55,8],559:[10,400,35,3],560:[290,300,28,4],562:[135,360,40,5],564:[184,180,15,3],565:[405,250,20,3],566:[335,160,10,2],1436:[48,480,50,5],
335:[70,95,10,2],333:[89,85,12,3],331:[95,85,10,2],329:[115,85,12,3],359:[130,95,12,2],361:[155,95,12,3],371:[365,85,10,2],373:[420,85,10,3],2138:[67,65,5,1],2140:[86,65,5,1],
227:[90,120,15,1],199:[200,50,3,0],249:[235,60,5,1],221:[28,80,8,1],121:[425,40,3,2],2434:[8500,25,2,0],2436:[1500,28,2,0],2440:[4200,24,2,0],2442:[2850,24,2,0],2444:[2100,25,2,0],2446:[261,38,4,1],3040:[1650,24,2,0],
1737:[90,65,8,0],1759:[133,60,8,2],532:[320,90,5,1],1925:[9,55,6,0],590:[16,30,3,0],946:[24,35,3,0],952:[45,35,3,0],2347:[25,35,3,0],1733:[8,30,3,0],1755:[22,30,3,0],954:[35,40,4,0]}
Object.keys(extra).forEach(function(id){spec[id]=extra[id]})
spec[882][0]=32;spec[1436][0]=38;spec[556][0]=15
var paths=[[[3183,3435,0],[3178,3391,0],[3176,3368,0]],[[3093,3490,0],[3087,3457,0],[3081,3421,0]],[[3093,3490,0],[3110,3500,0]],[[3094,3493,0],[3110,3500,0]],[[2727,3493,0],[2738,3444,0]],[[2724,3493,0],[2716,3469,0],[2715,3471,1],[2711,3471,1]],[[2809,3441,0],[2835,3432,0]],[[2809,3441,0],[2817,3446,0]],[[2811,3441,0],[2843,3431,0]],[[2811,3441,0],[2817,3446,0]],[[3269,3167,0],[3271,3193,0]],[[3254,3269,0],[3258,3275,0]],[[3167,3487,0],[3161,3492,0]],[[3161,3487,0],[3166,3493,0]],[[3254,3420,0],[3253,3401,0]],[[3092,3243,0],[3086,3231,0]],[[3010,3355,0],[3001,3356,0]],[[2722,3493,0],[2718,3481,0]],[[2727,3493,0],[2726,3501,0]],[[2727,3493,0],[2705,3463,0]],[[3092,3243,0],[3087,3227,0]],[[2808,3441,0],[2817,3446,0]],[[3184,3439,0],[3186,3433,0]],[[3180,3434,0],[3180,3433,0]],[[3254,3420,0],[3248,3401,0]],[[3166,3486,0],[3162,3493,0]],[[3184,3440,0],[3187,3435,0]],[[3254,3420,0],[3253,3401,0]],[[3166,3493,0],[3160,3489,0]],[[3161,3492,0],[3168,3487,0]],[[2444,3083,0],[2439,3091,0]],[[2444,3083,0],[2439,3095,0]],[[3243,3271,0],[3239,3294,0]],[[3184,3440,0],[3209,3426,0]],[[3161,3487,0],[3167,3492,0]],[[3092,3243,0],[3052,3253,0],[3020,3258,0]],[[3093,3490,0],[3103,3508,0]],[[3094,3493,0],[3091,3496,0]],[[3167,3487,0],[3160,3492,0]],[[3162,3493,0],[3166,3486,0]]]
var extraJobs=[
['Woodcutter',1511,12,{},8,12,null,879,1353],
['Oak cutter',1521,12,{},8,24,null,867,1355],
['Maple cutter',1517,10,{},8,51,null,867,1357],
['Yew cutter',1515,6,{},8,67,null,867,1357],
['Net fisher',317,8,{},10,8,null,621,0],
['Shrimp cook',315,8,{317:1},7,19,null,896,0],
['Bow carver',58,7,{1519:1},9,44,null,1248,0],
['Bow stringer',847,7,{58:1,1777:1},9,46,null,0,0],
['Arrow smith',41,45,{2353:1},13,42,null,898,0],
['Shaft carver',52,60,{1511:1},9,18,null,1248,0],
['Fletcher',53,45,{52:1,314:1},9,28,null,0,0],
['Steel fletcher',886,45,{53:1,41:1},9,36,null,0,0],
['Food merchant',0,0,{},7,32,null,0,0],
['Supply trader',0,0,{},9,41,null,0,0],
['Castle supplier',0,0,{},10,32,null,0,0],
['Castle outfitter',0,0,{},9,42,null,0,0]]
jobs=jobs.concat(extraJobs)
var itemName=function(id){return String(J('core.cache.def.impl.ItemDefinition').forId(+id).getName())}
jobs.push(['Poultry keeper',314,45,{},0,8,null,827,0],
['Water carrier',227,10,{},12,17,null,827,0],
['Apothecary',121,7,{249:1,227:1,221:1},15,26,null,363,0],
['Reagent trader',221,12,{},15,18,null,0,0],
['Herb gatherer',199,8,{},19,27,null,827,0],
['Herbalist',249,8,{199:1},15,23,null,0,0],
['Air runner',556,32,{1436:1},20,45,null,0,1381],
['Essence trader',1436,20,{},14,17,null,0,0])
function isMerchant(i){return i>=28&&i<=31}
var config={pits:12,duels:10,trawl:10,vets:25,worldTarget:500,boats:4,population:40,chat:2,industry:1,cycle:1,merchants:1,reserve:1,castle:1,schedule:1,demand:1}
function profile(i){
 return {name:String(AI.getRandomName()).slice(0,12),cash:isMerchant(i)?180000:50000,xp:0,units:0,bank:0,rep:0,gear:0}
}
function migrate(){
 if(S.v===1&&S.workers.length===16){
 while(S.workers.length<jobs.length)S.workers.push(profile(S.workers.length))
 if(S.items[882]&&S.items[882].base===7)delete S.items[882]
 S.v=2
 }
 if(S.v===2&&S.workers.length===32){while(S.workers.length<jobs.length)S.workers.push(profile(S.workers.length));S.settings.population=40}
 check(S.v===2&&S.workers.length===jobs.length,'Unsupported saved data')
 S.settings=S.settings||{}
 Object.keys(config).forEach(function(k){if(S.settings[k]===undefined)S.settings[k]=config[k]})
 S.ledger=S.ledger||{sold:0,bought:0,paid:0,received:0,gear:0,merchant:0,loads:0,events:[],fallback:0}
 S.workers.forEach(function(w,i){
 if(!w.funds)w.funds={buy:0,sell:0}
 if(!w.hold)w.hold={}
 if(!w.trips)w.trips=0
 if(w.persona===undefined)w.persona=personality(w.name)
 })
 Object.keys(spec).forEach(price)
}
function note(s){
 S.ledger.events.push([S.cycles,s]);if(S.ledger.events.length>20)S.ledger.events.shift()
}




function exec(sql){var st=db.createStatement();try{return st.executeUpdate(sql)}finally{st.close()}}
function query(sql,fn){var st=db.createStatement();try{var rs=st.executeQuery(sql);try{while(rs.next())fn(rs)}finally{rs.close()}}finally{st.close()}}
function readStock(){book={};dirty={};query('SELECT item_id,amount FROM bot_offers',function(r){var id=r.getInt(1);check(book[id]===undefined,'Duplicate stock '+id);book[id]=r.getInt(2)})}
function stock(id){return book[id]||0}
function put(id,n){check(n>=0&&n<=2147483647&&floor(n)===n,'Invalid stock');book[id]=n;dirty[id]=1}
function flush(){
 Object.keys(dirty).forEach(function(id){
 if(!exec('UPDATE bot_offers SET amount='+book[id]+' WHERE item_id='+id))exec('INSERT INTO bot_offers(item_id,amount) VALUES('+id+','+book[id]+')')
 });dirty={}
}
function price(id){
 if(!S.items[id]){
 var a=spec[id]?spec[id][0]:max(1,GE.hybridBase(+id,false))
 S.items[id]={p:a,base:a,buy:0,sell:0,used:0,history:[]}
 }return S.items[id]
}
function fresh(){var v={buyers:120000,v:2,seconds:0,cycles:0,gp:3000000,trades:0,reserves:0,items:{},workers:[]}
 jobs.forEach(function(j,i){v.workers.push(profile(i))})
 return v}
function load(){
 exec('CREATE TABLE IF NOT EXISTS hybrid_world_v2 (id INTEGER PRIMARY KEY, state TEXT NOT NULL)')
 S=null;query('SELECT state FROM hybrid_world_v2 WHERE id=1',function(r){S=JSON.parse(String(r.getString(1)))})
 if(!S){var old=false;query("SELECT name FROM sqlite_master WHERE type='table' AND name='hybrid_world_v1'",function(){old=true});if(old)query('SELECT state FROM hybrid_world_v1 WHERE id=1',function(r){S=JSON.parse(String(r.getString(1)))})}
 if(!S)S=fresh()
 if(S.buyers===undefined)S.buyers=120000;migrate()
 Object.keys(spec).forEach(price);identities=S.native||{};delete S.native
}
function save(){
 var st=db.prepareStatement('INSERT OR REPLACE INTO hybrid_world_v2(id,state) VALUES(1,?)')
 try{S.native=identities;st.setString(1,JSON.stringify(S));delete S.native;st.executeUpdate()}finally{st.close()}
}
function sync(){
 last=S
 Object.keys(S.items).forEach(function(id){prices.put(I.valueOf(+id),I.valueOf(S.items[id].p))})
}
function consume(id,n){
 var v=price(id),q=min(n,stock(id),floor(S.buyers/v.p))
 if(q>0){put(id,stock(id)-q);v.buy+=q;S.gp+=q*v.p;S.buyers-=q*v.p;commission(id,q,q*v.p)}
}
function reserveStock(id,need,v,a){
 if(!a||stock(id)>0||need<=0)return
 if(S.settings.merchants){
 for(var i=28;i<S.workers.length&&need>0;i++){
 var w=S.workers[i],h=w.hold[id]
 if(!h||h.n<=0)continue
 var q=min(need,h.n,floor(S.gp/v.p));if(q<=0)continue
 w.funds.sell+=q*v.p;w.cash+=q*v.p;S.gp-=q*v.p
 h.n-=q;w.profit=(w.profit||0)+q*(v.p-h.cost);w.units+=q;put(id,stock(id)+q);need-=q
 S.ledger.merchant+=q;w.activity='Released '+q+' '+itemName(id)
 }
 }
 if(!S.settings.reserve||stock(id)>0||v.used>=a[2])return
 var q=min(need,a[2]-v.used,max(1,Math.ceil(a[2]/3)))
 if(q<1)return
 put(id,q);v.used+=q;S.reserves+=q;S.ledger.fallback+=q
}
function pressure(offers){
 recentPressure={}
 var it=offers.iterator()
 while(it.hasNext()){
 var o=it.next(),id=o.getItemID()
 if(id<1||id===995||!o.isActive()||o.getAmountLeft()<1)continue
 var v=price(id),q=o.getAmountLeft(),bid=o.getOfferedValue()
 if(o.getSell()&&bid<=v.p||!o.getSell()&&bid>=v.p){
 var l=spec[id]?spec[id][1]:20
 recentPressure[id]=max(-l,min(l,(recentPressure[id]||0)+(o.getSell()?-q:q)))
 }
 }
}
function revalue(){
 Object.keys(S.items).forEach(function(id){
 var a=spec[id],v=price(id),target=a?a[1]:10,r=(target-stock(id))/target,orders=recentPressure[id]||0
 var flow=(v.buy-v.sell+orders)/target
 if(!a&&v.buy+v.sell===0&&orders===0)return
 if(v.day===undefined||S.cycles%1440===30)v.day=v.p
 var velocity=0.022*(r+flow)
 if(v.buy+v.sell===0&&!orders&&stock(id)===0)velocity=0
 var proposed=v.p*(1+min(0.03,max(-0.03,velocity)))
 var low=max(v.base*0.7,v.day*0.9),high=min(v.base*1.45,v.day*1.1)
 v.p=max(1,Math.round(max(low,min(high,proposed))))
 v.windowBuy=v.buy;v.windowSell=v.sell;v.buy=0;v.sell=0
 })
 // Prevent price drift from permanently shutting down processing careers.
 jobs.forEach(function(j){if(!j[1])return
 var cost=0,v=price(j[1])
 Object.keys(j[3]).forEach(function(id){cost+=j[3][id]*price(id).p})
 if(!cost)return
 var limit=min(v.day*1.1,v.base*1.45),floorPrice=Math.ceil(cost*1.04/factor(j[1]))
 if(v.p<floorPrice)v.p=max(v.p,min(Math.round(limit),Math.ceil(v.p*1.03),floorPrice))
 })
 Object.keys(S.items).forEach(function(k){
 var v=price(k)
 v.history.push(v.p);if(v.history.length>48)v.history.shift()
 })
}
function demand(){
 S.cycles++
 S.buyers=min(180000,S.buyers+22500)
 var ids=Object.keys(spec),count=ids.length
 for(var k=0;k<count;k++){
 var id=ids[(k+S.cycles*7)%count],a=spec[id],target=a[1],n=a[3]
 if(n<1)continue
 var extra=stock(id)>2*target?min(n*2,floor((stock(id)-target)/40)):0
 var amount=max(0,n+extra-floor(Math.random()*max(2,n*0.4)))
 consume(id,min(amount,max(0,stock(id)-floor(target*0.05))))
 }
 gameDemand();if(S.cycles%60===0)Object.keys(S.items).forEach(function(id){S.items[id].used=0})
 if(S.cycles%30===0)revalue()
}
function clearOffer(o){
 var id=o.getItemID(),ask=o.getOfferedValue(),left=o.getAmountLeft(),sale=o.getSell()
 if(left<=0||ask<1||id<=0||id===995||!o.isActive())return
 var a=spec[id],v=price(id),q,unit,limit=a?a[1]:max(1,min(100,floor(150000/v.p)))
 if(sale){
 if(ask>v.p)return
 unit=ask
 q=min(left,max(0,limit-stock(id)),floor(S.gp/unit),max(1,floor(limit/6)))
 }else{
 if(ask<v.p)return
 unit=v.p;reserveStock(id,left,v,a);q=min(left,stock(id))
 }
 q=min(q,floor((2147483647-o.getTotalCoinExchange())/unit),floor(2147483647/ask))
 if(q<1)return
 var other=new Offer()
 other.setItemID(id);other.setAmount(q);other.setSell(!sale);other.setOfferedValue(unit);other.setOfferState(State.REGISTERED);other.setBot(true)
 other.setTimeStamp(sale?o.getTimeStamp()+1:o.getTimeStamp()-1)
 q=min(q,other.getAmountLeft())
 if(q<1)return
 var before=o.getCompletedAmount()
 GE.exchange(o,other)
 check(o.getCompletedAmount()-before===q,'Settlement mismatch '+id)
 put(id,stock(id)+(sale?q:-q));S.gp+=(sale?-1:1)*unit*q
 if(sale){v.sell+=q;S.ledger.bought+=q;S.ledger.paid+=q*unit}
 else{commission(id,q,q*unit);v.buy+=q;S.ledger.sold+=q;S.ledger.received+=q*unit}
 S.trades++
 note((sale?'Bought ':'Sold ')+q+' '+itemName(id)+' at '+unit+' gp')
}


var ok=false,calls=0,historyTimes=[],worldPerf=0,dbFailures=0
var Callback=Java.extend(J('kotlin.jvm.functions.Function1'),{invoke:function(c){
 db=c
 try{
 check(c.getAutoCommit(),'GE connection busy')
 c.setAutoCommit(false)
 try{
 if(!last)load();else S=last
 S.sport=S.sport||{};S.tally=S.tally||{}
 S.seconds+=6;applySettings()
 var offers=GE.getValidOffers()
 readStock()
 var listings=intake()
 pressure(offers)
 if(S.seconds%60===0)demand()
 processWorkers()
 settleTown();dockOrders();foundry5()
 var it=offers.iterator()
 while(it.hasNext())clearOffer(it.next())
 check(S.gp>=0&&S.buyers>=0,'Treasury underflow')
 var changed=Object.keys(dirty).length>0
 if(changed)flush()
 if(changed||listings||!last||S.seconds%30===0||Object.keys(requests).length)save()
 c.commit();ok=true
 }catch(e){c.rollback();throw e}finally{c.setAutoCommit(true)}
 }catch(e){dbFailures++;err=String(e);log(err+' '+e.stack)}finally{db=null}
 return UNIT
}})
var callback=new Callback()
var inbox=J('core.game.system.command.sets.LocalEconomy').deliveries,inFlight=[],nativeFields={}
function field(obj,key){
 var kind=String(obj.getClass().getName())+'#'+key
 if(!nativeFields[kind]){var f=obj.getClass().getDeclaredField(key);f.setAccessible(true);nativeFields[kind]=f}
 return nativeFields[kind].get(obj)
}
function intake(){
 S.consigned=S.consigned||{}
 var record
 while(inFlight.length<512&&(record=inbox.poll())!==null){
 try{
 var b=field(field(record[0],'this$0'),'bot'),k=+record[1],q=+record[2],a=active['b'+b.getUid()]
 if(!a||a.b!==b||q<=0||k<=0||k===995)continue
 var item=J('core.cache.def.impl.ItemDefinition').forId(k)
 if(!item.isUnnoted())k=item.getNoteId()
 if(k>0)inFlight.push({role:a.key,id:k,n:q})
 }catch(e){log('Consignment skipped '+e)}
 }
 // Listings earn no money on arrival. Only withdraw from actual incoming payments.
 inFlight.forEach(function(o){
 var p=identities[o.role]
 if(!p)return
 var queue=S.consigned[o.id]||[],n=o.n
 queue.forEach(function(h){if(h.role===o.role){h.n+=n;n=0}})
 if(n)queue.push({role:o.role,n:n})
 S.consigned[o.id]=queue
 p.listed=(p.listed||0)+o.n;p.recent=o.id
 })
 return inFlight.length
}
function commission(id,units,amount){
 if(!S.consigned||!S.consigned[id]||!amount)return
 var list=S.consigned[id],left=units
 while(left>0&&list.length){
 var h=list[0],qty=min(h.n,left),p=identities[h.role],pay=floor(amount*qty*0.60/units)
 if(p&&pay>0){
 p.cash=(p.cash||0)+pay;p.earned=(p.earned||0)+pay;p.sold=(p.sold||0)+qty
 S.gp-=pay;S.ledger.commission=(S.ledger.commission||0)+pay
 if(p.clothes){
 var bundle=[[10,1061,250],[9,1059,450],[1,1021,1400],[2,1731,9500]],tier=p.tier||0
 if(tier<bundle.length&&p.cash>=bundle[tier][2]*2){
 var t=bundle[tier];p.cash-=t[2];S.ledger.gear+=t[2];p.tier=tier+1;p.clothes[t[0]]=t[1]
 var rr=Object.keys(active).filter(function(k){return active[k].key===h.role})[0]
 if(rr)active[rr].refresh=true
 }
 }
 }
 left-=qty;h.n-=qty;if(!h.n)list.shift()
 }
 if(!list.length)delete S.consigned[id]
}
function payoutView(say,term){
 var a=Object.keys(identities).map(function(k){return identities[k]}).filter(function(p){return p.listed&&(!term||(p.name+' '+p.role).toLowerCase().indexOf(term)>=0)})
 a.sort(function(x,y){return (y.earned||0)-(x.earned||0)||y.listed-x.listed})
 say(a.length+' local suppliers. Total earned '+(last.ledger.commission||0)+' gp.')
 a.slice(0,5).forEach(function(p){say(p.name+' '+p.listed+' listed / '+(p.sold||0)+' sold / '+(p.cash||0)+' gp left')})
}


function transaction(){
 ok=false
 try{DB.run(callback)}finally{
 if(ok){
 if(!last||S.cycles%30===0&&S.seconds%60===0)sync()
 else last=S
 err='';requests={};inFlight=[]
 }else{
 last=null;S=null;book={};dirty={}
 if(!err)err='GE did not respond. Retrying.'
 }
 }
}
function stats(){
 var a=historyTimes.slice().sort(function(x,y){return x-y})
 return 'Updates '+calls+', warm p95 '+(a.length?a[floor(a.length*0.95)].toFixed(1):'pending')+' ms, errors '+dbFailures+'.'
}


function applySettings(){Object.keys(requests).forEach(function(k){S.settings[k]=requests[k]})}

var Builder=J('core.game.bots.PvMBotsBuilder'),PC1=J('content.minigame.pestcontrol.bots.PestControlTestBot'),PC2=J('content.minigame.pestcontrol.bots.PestControlTestBot2')
var pcHelper=J('content.minigame.pestcontrol.PestControlHelper').INSTANCE
var cwCount=0,pcCount=0,waitingPC=0,pcQueue=null,pestA=0,pestB=0,encounterAt=0,gamesPlayed=0
function groupScan(){
 var it=Repo.getPlayers().iterator(),cw=0,pc=0,wait=0,a=0,b=0
 while(it.hasNext()){
 var pl=it.next()
 if(!pl||!pl.isActive())continue
 if(pl instanceof PC1||pl instanceof PC2){
 if(pl instanceof PC1)a++;else b++
 if(pcHelper.isInPestControlInstance(pl))pc++
 else if((pl instanceof PC1)?pcHelper.landerContainsLoc(pl.getLocation()):pcHelper.landerContainsLoc2(pl.getLocation()))wait++
 continue
 }
 var l=pl.getLocation(),x=l.getX(),y=l.getY()
 if(x<2368||x>2431||!((y>=3072&&y<=3135)||(y>=9481&&y<=9529)))continue
 var cape=pl.getEquipment().get(1)
 if(cape&&(cape.getId()===4041||cape.getId()===4042))cw++
 }
 if(cw>=4&&cwCount<4)gamesPlayed++
 if(pc>=4&&pcCount<4)gamesPlayed++
 cwCount=cw;pcCount=pc;waitingPC=wait;pestA=a;pestB=b
}
function gameDemand(){
 if(!S.settings.demand)return
 var crews=floor(cwCount/8)+floor(pcCount/8)
 if(crews===0)return
 // Event visitors use the same finite customer budget. Never charge players or award tickets.
 var bal=S.buyers
 consume(886,crews*2);consume(556,crews*2);consume(562,crews);consume(379,crews)
 if(pcCount>=8)consume(385,floor(pcCount/8))
 S.ledger.eventGP=(S.ledger.eventGP||0)+bal-S.buyers
}
function crewRequest(s,say){
 if(s!=='novice'&&s!=='intermediate'){
 groupScan()
 say('Pest Control: '+pestA+' novice, '+pestB+' intermediate bots.')
 say(waitingPC+' aboard and '+pcCount+' playing. Use pest novice or pest intermediate.')
 return
 }
 if(pcQueue){say('A crew is assembling.');return}
 var start=s==='novice'
 groupScan()
 if(start?(GW.getPCnBotsSpawned()||pestA>0):(GW.getPCiBotsSpawned()||pestB>0)){say('That crew already exists for this session.');return}
 if(start)GW.setPCnBotsSpawned(true);else GW.setPCiBotsSpawned(true)
 pcQueue={novice:start,left:start?35:50,created:0}
 say('Assembling '+pcQueue.left+' '+s+' bots. The crew lasts until server shutdown.')
}
function addCrew(){
 if(!pcQueue)return
 var g=pcQueue
 try{
 for(var i=0;i<2&&g.left>0;i++){
 var a=g.novice?Builder.createPestControlTestBot(new L(2657,2640,0)):Builder.createPestControlTestBot2(new L(2644,2644,0))
 if(!a)throw Error('Could not start PC bot')
 g.created++;g.left--
 }
 if(!g.left){log('Pest Control ready: '+g.created);pcQueue=null}
 }catch(e){
 log('Crew paused with '+g.created+' created. '+e)
 if(!g.created){if(g.novice)GW.setPCnBotsSpawned(false);else GW.setPCiBotsSpawned(false)}
 pcQueue=null
 }
}
var shiftHour=0
function hour(){
 shiftHour=Number(java.time.LocalTime.now().getHour())
}
function workShift(w,i){
 if(!S.settings.schedule)return true
 var h=shiftHour,days=h>=16&&h<23?10:h>=11&&h<16?9:h>=7&&h<11?8:h>=23?7:6
 // Rotate the reduced population so the same supply chain is never permanently excluded.
 return (i*7+floor(S.cycles/15)+h)%10<days
}
function minigameMenu(a,param,say){
 if(a==='pest'){crewRequest(param,say);return true}
 if(a==='games'){
 groupScan()
 say('Castle Wars: '+cwCount+' equipped competitors. Pest Control: '+pcCount+' playing, '+waitingPC+' aboard.')
 say('Event customers have spent '+(last.ledger.eventGP||0)+' gp. Use ::economy demand on/off for demand.')
 say('::economy pest novice or intermediate starts a crew until shutdown.')
 return true
 }
 return false
}

function control(p,args,say){
 var a=String(args[1]||'').toLowerCase(),param=String(args[2]||'').toLowerCase(),cfg=last.settings,g=last.ledger
 if(Object.prototype.hasOwnProperty.call(titles,a)){say("Use ::gamebots help for crew sizes.");return true}
 if(minigameMenu(a,param,say))return true
 if(a==='help'){
 say('games | pest | schedule on/off | demand on/off')
 say('workers 1-40 | near | find name | price item | numeric ID')
 say('stats | ledger | suppliers | events | shortage | offers | settings')
 say('chat on/replies/off | population 0-40 | cycle on/off')
 say('industry, merchants, reserve, castle each accept on or off')
 say('Example: ::economy price bow string')
 return true
 }
 if(a==='settings'){
 say('Schedule '+(cfg.schedule?'on':'off')+' / local hour '+shiftHour+' / event demand '+(cfg.demand?'on':'off'));say('Worker cap '+cfg.population+' / 40. Chat '+['off','replies','on'][cfg.chat]+'.')
 say(['cycle','industry','merchants','reserve','castle'].map(function(k){return k+' '+(cfg[k]?'on':'off')}).join(' / '))
 return true
 }
 if(Object.prototype.hasOwnProperty.call(config,a)){
 var v=param==='on'?(a==='chat'?2:1):param==='off'?0:a==='chat'&&param==='replies'?1:-1
 if(a==='population')v=/^\d+$/.test(param)&&Number(param)<=40?Number(param):-1
 if(v<0){say('Use '+a+' '+(a==='population'?'0-40':a==='chat'?'on, replies or off':'on or off'));return true}
 requests[a]=v;say(a+' '+param+' queued for the next market update.')
 if(a==='population'||a==='industry')say('Workers finish their current trips before leaving.')
 return true
 }
 if(a==='suppliers'){payoutView(say,Java.from(args).slice(2).join(' ').toLowerCase());return true}
 if(a==='near'){
 var loc=locals(p);say(loc.length+' supported bots within 8 tiles.')
 loc.sort(function(a,b){return a.d-b.d}).slice(0,5).forEach(function(r){say(r.name+' - '+r.role+' ('+r.d+' tiles)')})
 return true
 }
 if(a==='stats'){
 say(walked+' paths, '+routeFaults+' failed, '+responses+' local replies or remarks.')
 say(stats());say('Last update '+runTime.toFixed(1)+' ms. Peak '+worst.toFixed(1)+' ms including startup.')
 say(g.loads+' completed trips. '+Object.keys(spec).length+' supplies tracked.')
 say('Clock '+last.cycles+' active minutes. Next price check in '+(30-last.cycles%30)+' min.')
 return true
 }
 if(a==='ledger'){
 say('Bought from you: '+g.bought+' items for '+g.paid+' gp.')
 say('Sold to you: '+g.sold+' items for '+g.received+' gp.')
 say('Merchant units moved '+g.merchant+'. Emergency units '+g.fallback+'.')
 say('Worker gear spending '+g.gear+' gp. Trade fund '+last.gp+' gp.')
 return true
 }
 if(a==='events'){
 if(!g.events.length)say('No fills or levels yet.')
 g.events.slice(-6).forEach(function(e){say('Minute '+e[0]+' - '+e[1])})
 return true
 }
 if(a==='shortage'){
 var ids=Object.keys(spec).filter(function(k){return stock(k)<spec[k][1]/4})
 say(ids.length+' supplies below a quarter of their target stock.')
 ids.sort(function(a,b){return (recentPressure[b]||0)-(recentPressure[a]||0)||stock(a)/spec[a][1]-stock(b)/spec[b][1]}).slice(0,5).forEach(function(k){say(itemName(k)+' ('+k+'): '+stock(k)+' / '+spec[k][1]+' at '+last.items[k].p+' gp')})
 return true
 }
 if(a==='offers'){
 var offers=GE.getValidOffers(),it=offers.iterator(),n=0
 say(offers.size()+' open orders in this world.')
 while(it.hasNext()&&n++<6){
 var o=it.next(),id=o.getItemID(),priceNow=GE.getRecommendedPrice(id,false),ask=o.getOfferedValue()
 var reason=o.getSell()?(ask>priceNow?'ask above price':last.gp<ask?'low funds':'waiting for capacity'):(ask<priceNow?'bid too low':stock(id)===0?'waiting for stock':'queued')
 say(itemName(id)+' x'+o.getAmountLeft()+' at '+ask+' gp - '+reason)
 }
 return true
 }
 if(a==='find'||a==='price'){
 var target=Java.from(args).slice(2).join(' ').toLowerCase().replace(/_/g,' ').trim(),matches=0
 if(!target){say('Add a name, for example ::economy price steel bar');return true}
 if(a==='price'){
 Object.keys(spec).filter(function(k){return itemName(k).toLowerCase().indexOf(target)>=0}).sort(function(x,y){return itemName(x).length-itemName(y).length}).slice(0,6).forEach(function(k){say(itemName(k)+' ('+k+') '+last.items[k].p+' gp / '+stock(k)+' in stock');matches++})
 }else{
 last.workers.forEach(function(w,i){if(matches<6&&(w.name+' '+jobs[i][0]).toLowerCase().indexOf(target)>=0){
 var v=people[i]
 say('#'+(i+1)+' '+w.name+' - '+jobs[i][0]+' '+(activeWorker(v)?String(v.b.getLocation()):'on break'));matches++}})
 Object.keys(active).forEach(function(id){var u=active[id];if(matches<6&&(nick(u.b)+' '+u.role).toLowerCase().indexOf(target)>=0){say(nick(u.b)+' - '+u.role+' '+String(u.b.getLocation()));matches++}})
 }
 if(matches===0)say(a==='price'?'No tracked supply match. Try a numeric ID.':'No current profile matches.')
 return true
 }
 return false
}

var nameField=AI.class.getDeclaredField('username');nameField.setAccessible(true)
function level(w,i){
 var sum=0,base=jobs[i][5],offset=0
 for(var l=1;l<99;l++){
 if(l===base)offset=floor(sum/4)
 sum+=floor(l+300*Math.pow(2,l/7))
 if(l>=base&&offset+w.xp<floor(sum/4))return l
 }return 99
}
function restoreLook(b,w){
 var a=b.getAppearance(),parts=['Hair','Beard','Torso','Arms','Wrists','Skin','Legs','Feet']
 if(!w.look){
 w.sex=String(a.getGender().name());w.look=parts.map(function(n){var p=a['get'+n]();return p?[p.getLook(),p.getColor()]:null})
 }else{
 a.setGender(J('core.game.node.entity.player.link.appearance.Gender').valueOf(w.sex))
 parts.forEach(function(n,i){var p=a['get'+n](),v=w.look[i];if(p&&v){p.changeLook(v[0]);p.changeColor(v[1])}})
 }
}
var Native=J('core.game.bots.AIRepository').Companion, identities={}, active={}, slots={}, seenNames={}, lastKnown={}, nativeCount=0
var eligible=/^(Adventurer|DraynorFisher|CannonballSmelter|LawCrafter|Idler|CosmicCrafter|FletchingBankstander|FarmerThiever|SharkCatcher|CoalMiner|VarrockSmither|GnomeAgility|ShootingStarBot|SeersMagicTrees|ManThiever|CowKiller|NatureCrafter|NonBankingMiner|GenericSlayerBot|DraynorWillows|ChickenKiller|GreenDragonKiller|LobsterCatcher|GnomeBowstring|GlassBlowingBankstander|VarrockEssenceMiner|SeersFlax)$/
var crafts={DraynorFisher:10,CannonballSmelter:13,LawCrafter:20,CosmicCrafter:20,FletchingBankstander:9,FarmerThiever:17,SharkCatcher:10,CoalMiner:14,VarrockSmither:13,GnomeAgility:16,SeersMagicTrees:8,ManThiever:17,NatureCrafter:20,NonBankingMiner:14,DraynorWillows:8,LobsterCatcher:10,GnomeBowstring:12,GlassBlowingBankstander:12,VarrockEssenceMiner:14,SeersFlax:12}
function hash(s){var h=31;for(var q=0;q<s.length;q++)h=(h*31+s.charCodeAt(q))%1000003;return h}
function nick(b){return String(b.getUsername()).toLowerCase()}
function personality(name){return ['quiet','friendly','frugal','competitive','easygoing'][hash(name)%5]}
function registry(){
 var map=Native.getPulseRepository(),array=map.values().toArray(),all={},old=active,live={},list=[],taken={}
 var it=Repo.getPlayers().iterator()
 while(it.hasNext()){var a=it.next();if(a&&a.isActive())all[nick(a)]=a}
 for(var i=0;i<array.length;i++){
 var pulse=array[i],sc=pulse.getBotScript(),b=sc.bot,role=String(sc.getClass().getSimpleName())
 if(!eligible.test(role)||!b||!(b instanceof AI)||pulse.isPlayer()||!b.isActive()||AI.get(b.getUid())!==b)continue
 var id='b'+b.getUid(),record=old[id]
 if(record&&record.b===b&&record.role===role){live[id]=record;taken[record.key]=1}
 else list.push({pulse:pulse,b:b,role:role,id:id})
 }
 list.sort(function(a,b){return a.b.getUid()-b.b.getUid()})
 list.forEach(function(r){
 var z=0,b=r.b,key,name,orig=nick(b)
 do{key=r.role+'_'+(++z)}while(taken[key]&&z<400)
 if(taken[key])return
 var p=identities[key]
 if(!p)p=identities[key]={name:String(b.getUsername()),role:r.role,visits:0,minutes:0,seed:hash(orig),skill:crafts[r.role],xp:0}
 name=p.name.toLowerCase()
 if(name!==orig&&(all[name]||map.containsKey(name)||map.get(orig)!==r.pulse))return
 if(name!==orig){
 nameField.set(b,new java.lang.String(p.name))
 map.put(name,r.pulse);map.remove(orig);delete all[orig];all[name]=b
 }
 p.visits++;r.key=key;taken[key]=1;live[r.id]=r
 restoreLook(b,p)
 if(p.skill!==undefined){
 var sk=b.getSkills()
 if(p.level>0){sk.setStaticLevel(p.skill,p.level);sk.setLevel(p.skill,p.level)}
 if(!p.clothes){
 p.clothes={}
 ;[0,1,2,4,7,9,10].forEach(function(slot){var it=b.getEquipment().get(slot);if(it)p.clothes[slot]=it.getId()})
 }else{
 Object.keys(p.clothes).forEach(function(slot){b.getEquipment().replace(new Item(p.clothes[slot]),+slot)})
 b.getEquipment().refresh()
 }
 }
 b.getAppearance().sync()
 })
 active=live;nativeCount=Object.keys(live).length
 Object.keys(live).forEach(function(id){
 var r=live[id],p=identities[r.key],b=r.b
 if(!p)return
 if(p.skill!==undefined){
 var lv=b.getSkills().getStaticLevel(p.skill)
 if(lv>=1&&lv<=99)p.level=max(lv,p.level||1)
 }
 if(r.refresh&&p.clothes){Object.keys(p.clothes).forEach(function(slot){b.getEquipment().replace(new Item(p.clothes[slot]),+slot)});b.getEquipment().refresh();b.getAppearance().sync();r.refresh=false}
 if(p.lastMinute!==last.cycles){p.minutes++;p.lastMinute=last.cycles}
 })
}
function outfit(b,i,w){
 var j=jobs[i],s=b.getSkills(),lv=level(w,i),eq=b.getEquipment(),seed=hash(w.name),tier=w.gear||0
 var tool=j[8],atk=1,def=1
 if(j[4]===14&&tool){tool=lv>=41&&tier>0?1275:lv>=31?1271:lv>=21?1273:1269;atk=tool===1275?40:tool===1271?30:tool===1273?20:5}
 if(j[4]===8&&tool){tool=lv>=41&&tier>0?1359:lv>=31?1357:1355;atk=tool===1359?40:tool===1357?30:20}
 if(tool===2347)tool=0
 var hat=[1167,null,null,579,null,1017][seed%6],top=[1129,1005,1757,544,577][seed%5],legs=[1095,542,1011][seed%3]
 if(j[4]===7){hat=1949;top=1005;legs=1095}
 if(j[4]===13||j[4]===14){hat=seed%2?1139:null;top=1757;legs=1095}
 if(j[4]===10){hat=null;top=seed%2?1129:544;legs=1095}
 if(j[4]===20){hat=579;top=577;legs=1011}
 if(j[4]===0){atk=lv;def=20;hat=1169;top=1133;legs=1097}
 s.setStaticLevel(0,atk);s.setLevel(0,atk);s.setStaticLevel(1,def);s.setLevel(1,def)
 s.setStaticLevel(j[4],lv);s.setLevel(j[4],lv);s.updateCombatLevel()
 function putgear(slot,id){eq.replace(id?new Item(id):null,slot)}
 putgear(0,hat);putgear(1,tier?[1007,1019,1021,1023,1027,1029][seed%6]:null)
 putgear(2,tier>=2?1731:null);putgear(3,tool);putgear(4,top);putgear(7,legs)
 putgear(9,seed%2||tier?1059:null);putgear(10,tier>=3?88:1061)
 eq.refresh();b.getAppearance().sync()
}
function upgrade(w){
 var tier=w.gear||0,price=[15000,24000,42000][tier]
 if(price&&w.cash>=price+(personality(w.name)==='frugal'?110000:70000)){w.gear=tier+1;w.cash-=price;w.spent=(w.spent||0)+price}
}

var waiting={},routeFaults=0,walked=0,lastPaths=0,pathBudget=5,applied={},requests={},recentPressure={},runTime=0,worst=0
function enabled(i){
 if(!S.settings.industry||i>=S.settings.population)return false
 if(isMerchant(i)&&!S.settings.merchants)return false
 if(isMerchant(i)&&i>=30&&!S.settings.castle)return false
 if(!workShift(S.workers[i],i))return false
 if(!S.settings.cycle)return true
 var seed=hash(S.workers[i].name),duration=16+(seed%16),pause=2+seed%4
 return (S.cycles+seed)%(duration+pause)<duration
}
function spot(a){return new L(a[0],a[1],a[2])}
function closeTo(l,p,r){return l.getZ()===p[2]&&max(Math.abs(p[0]-l.getX()),Math.abs(p[1]-l.getY()))<=r}
function activeWorker(v){return !!v&&AI.get(v.b.getUid())===v.b&&v.b.isActive()}
function factor(id){return id===556?4:id===2?4:(id===41||id===52?15:1)}
function prepare(w,i){
 var j=jobs[i],id=j[1],p=price(id),limit=spec[id][1],cost=0,inputs=Object.keys(j[3]),ratio=factor(id)
 var count=min(floor(j[2]/ratio),floor((limit-stock(id)-w.bank)/ratio))
 inputs.forEach(function(k){
 var q=j[3][k];cost+=price(k).p*q;count=min(count,floor(stock(k)/q))
 })
 if(cost>0)count=min(count,floor((w.cash-500)/cost))
 if(count<1||cost>=ratio*p.p||w.bank>=j[2]*2)return false
 if(id===53||id===886)count=floor(count/15)*15
 if(count<1)return false
 inputs.forEach(function(k){var qty=j[3][k]*count;put(k,stock(k)-qty);price(k).buy+=qty})
 w.cash-=cost*count;S.gp+=cost*count;w.funds.buy+=cost*count;inputs.forEach(function(k){var n=j[3][k]*count;commission(k,n,price(k).p*n)})
 w.load=count*ratio;w.paid=cost*count;w.phase='out';w.pos=1;w.until=S.seconds+6
 return true
}
function deposit(w,i){
 var j=jobs[i],id=j[1],v=price(id),amount=min(w.bank,max(0,spec[id][1]-stock(id)),floor(S.gp/v.p))
 if(amount>0){
 var pay=amount*v.p;w.bank-=amount;w.cash+=pay;w.funds.sell+=pay;S.gp-=pay;put(id,stock(id)+amount);v.sell+=amount
 }
 var balance=w.cash;upgrade(w);S.ledger.gear+=balance-w.cash
}
function tradeStock(w,i){
 var catalogue=[[379,385,315,333,373,361],[453,440,2353,1519,1777,1511,7936,1521],[379,385,561,563,556,560],[2,882,886,554,555,562]][i-28]
 var id=0,best=0,buy=false
 catalogue.forEach(function(k){
 var h=w.hold[k],r=stock(k)/spec[k][1],p=price(k),need=recentPressure[k]||0
 if(h&&h.n>0&&(r<0.65||need>0||p.p>=h.cost*1.04||S.cycles-h.time>45)){
 var score=2+need+max(0,1-r);if(score>best){best=score;id=k;buy=false}
 }else if((!h||!h.n)&&r>0.87&&w.cash>p.p*2&&r>best){best=r;id=k;buy=true}
 })
 if(!id)return
 var p=price(id),h=w.hold[id],q=0,coin=0
 if(buy){
 q=min(30,floor((stock(id)-spec[id][1]*0.74)/2),floor((w.cash-1000)/p.p))
 if(q<1)return
 coin=q*p.p;w.cash-=coin;S.gp+=coin;w.funds.buy+=coin
 commission(id,q,coin);put(id,stock(id)-q);w.hold[id]={n:q,cost:p.p,time:S.cycles}
 }else{
 q=min(h.n,max(0,spec[id][1]-stock(id)),floor(S.gp/p.p))
 if(q<1)return
 coin=q*p.p;w.cash+=coin;S.gp-=coin;w.funds.sell+=coin;w.profit=(w.profit||0)+q*(p.p-h.cost)
 h.n-=q;put(id,stock(id)+q);w.units+=q
 }
 w.xp+=q;S.ledger.merchant+=q;w.activity=(buy?'Bought ':'Sold ')+q+' '+itemName(id)
}
function processWorkers(){
 S.workers.forEach(function(w,i){
 var v=people[i],path=paths[i],end=path.length-1,now=S.seconds,merchant=isMerchant(i)
 if(!activeWorker(v)||v.delay>now)return
 var pos=v.b.getLocation(),key=w.phase||'bank',p=w.pos||0
 if(!closeTo(pos,path[p],0)||w.until>now)return
 if(key==='bank'){
 if(!merchant)deposit(w,i)
 if(!enabled(i))return
 if(merchant){w.phase='out';w.pos=1;w.until=now+6}
 else if(!prepare(w,i)){w.until=now+24+6*(i%4);w.activity='Waiting for supplies or demand'}
 else w.activity='Heading to work'
 }else if(key==='out'){
 if(p<end){w.pos=p+1;return}
 w.phase='work';w.until=now+12+6*((hash(w.name)+w.trips)%4);w.activity=merchant?'Checking prices':'Working'
 }else if(key==='work'){
 if(merchant)tradeStock(w,i)
 else{
 var prev=level(w,i)
 w.cargo=w.load;w.load=0;w.paid=0;w.xp+=Math.ceil(12*w.cargo/factor(jobs[i][1]))
 if(level(w,i)>prev)note(w.name+' reached level '+level(w,i)+' as '+jobs[i][0])
 w.activity='Taking '+w.cargo+' '+itemName(jobs[i][1])+' to the bank'
 }
 w.phase='home';w.pos=end-1;w.until=now+6
 }else if(key==='home'){
 if(p>0){w.pos=p-1;return}
 w.trips++;S.ledger.loads++
 if(!merchant){
 w.bank+=w.cargo;w.units+=w.cargo;w.cargo=0;deposit(w,i)
 w.activity=w.bank?'Waiting to sell '+w.bank:'Banking'
 }
 w.phase='bank';w.until=now+6+6*((w.trips+i)%3)
 }
 })
}
function showBag(b,w,i){
 var bag=b.getInventory();bag.clear()
 var j=jobs[i]
 function add(k,n){if(n>0)bag.add(new Item(+k,n))}
 if(w.load)Object.keys(j[3]).forEach(function(k){add(k,w.load*j[3][k]/factor(j[1]))})
 if(w.cargo)add(j[1],w.cargo)
 if(i===2||i===3||i===24)add(2347,1)
 if(i===6)add(301,1)
 if(i===8)add(311,1)
 if(i===20)add(303,1)
 if(i===22||i===25)add(946,1)
 bag.refresh()
}
function visit(i){
 var w=last.workers[i],v=people[i],path=paths[i],time=last.seconds,key=w.phase||'bank',j=jobs[i],dest=path[w.pos||0]
 if(v&&!activeWorker(v))v=people[i]=null
 if(!enabled(i)&&key==='bank'){
 if(v){AI.deregister(v.b.getUid());people[i]=null}return
 }
 if(!v){
 if(pathBudget<1||newLimit<1)return
 newLimit--
 pathBudget--
 var start=spot(path[0]),b=new AI(start)
 v=people[i]={b:b,delay:time+6,tries:0}
 nameField.set(b,new java.lang.String(w.name));restoreLook(b,w);outfit(b,i,w)
 if(key==='home'){w.pos=0;dest=path[0]}
 if(key==='out'||key==='work'){w.pos=1;w.phase='out';dest=path[1]}
 }
 if(v.phase!==key||v.gear!==w.gear||v.level!==level(w,i)){
 if(key==='bank')outfit(v.b,i,w)
 showBag(v.b,w,i);v.phase=key;v.gear=w.gear;v.level=level(w,i)
 }
 var pos=v.b.getLocation()
 if(closeTo(pos,dest,0)){
 v.tries=0
 if(key==='work'&&j[7]&&time<w.until)v.b.animate(new Anim(j[7]))
 return
 }
 if(v.b.getWalkingQueue().hasPath()||pathBudget<1||time<v.delay)return
 if(pos.getZ()!==dest[2]){
 if(i===5&&Math.abs(pos.getX()-2715)<=2&&Math.abs(pos.getY()-3470)<=2){
 v.b.animate(new Anim(828));v.b.teleport(spot(dest));v.delay=time+6;return
 }
 }else{
 pathBudget--
 var way=PF.find(pos,spot(dest)),q=way.getPoints().peekLast()
 if(q&&q.getX()===dest[0]&&q.getY()===dest[1]){
 v.b.getSettings().setRunToggled((i+w.trips)%3===0)
 way.walk(v.b);walked++;v.delay=time+6;v.tries=0;return
 }
 }
 v.tries++;routeFaults++;v.delay=time+18
 if(v.tries>=3){AI.deregister(v.b.getUid());people[i]=null}
}
var newLimit=0
function population(){
 newLimit=3;pathBudget=5
 var start=(last.seconds/6*5)%jobs.length
 for(var k=0;k<jobs.length;k++){
 var i=(k+start)%jobs.length
 try{visit(i)}catch(e){log('worker '+i+' '+e+' '+e.stack);if(people[i])people[i].delay=last.seconds+60}
 }
 lastPaths=5-pathBudget
}


function run(){
 var start=Number(java.lang.System.nanoTime())
 try{
 hour(); if(!last||last.seconds%30===0){try{groupScan()}catch(ge){log('Event scan '+ge)}}transaction()
 if(last&&!err){
 if(!nativeCount||last.seconds%30===0){try{registry()}catch(re){log('Profile scan '+re)}}
 population()
 }
 }catch(e){err=String(e);log(err+' '+e.stack)}
 runTime=(Number(java.lang.System.nanoTime())-start)/1e6;worst=max(worst,runTime);calls++;if(calls>6){historyTimes.push(runTime);if(historyTimes.length>120)historyTimes.shift()}
}
var Loop=Java.extend(Pulse,{pulse:function(){run();return false}})
var queue=J('core.game.system.command.sets.LocalEconomy').nearby,reply=null,lastSpeak=-5000,ambient=0,spoken={},responses=0
var ScriptAPI=J('core.game.bots.ScriptAPI')
var skills=['Attack','Defence','Strength','Hitpoints','Ranged','Prayer','Magic','Cooking','Woodcutting','Fletching','Fishing','Firemaking','Crafting','Smithing','Mining','Herblore','Agility','Thieving','Slayer','Farming','Runecrafting','Hunter','Construction','Summoning']
function distance(p,b){
 var x=p.getLocation(),y=b.getLocation()
 return x.getZ()!==y.getZ()?999:max(Math.abs(x.getX()-y.getX()),Math.abs(x.getY()-y.getY()))
}
function locals(p){
 var a=[]
 function candidate(b,i,role,w){
 if(!b||b===p||!b.isActive()||b.getSkills().getLifepoints()<=0||distance(p,b)>8)return
 a.push({b:b,index:i,role:role,w:w,name:nick(b),d:distance(p,b)})
 }
 people.forEach(function(v,i){if(activeWorker(v))candidate(v.b,i,jobs[i][0],last.workers[i])})
 Object.keys(active).forEach(function(k){
 var r=active[k]
 if(!r||AI.get(r.b.getUid())!==r.b)return
 candidate(r.b,-1,r.role.replace(/([a-z])([A-Z])/g,'$1 $2'),identities[r.key])
 })
 visitors5.forEach(function(v){if(activeWorker(v))candidate(v.b,-5,ports5[v.k][0],v.w)})
 club.forEach(function(v){if(activeWorker(v))candidate(v.b,-4,titles[v.kind],v.w)})
 roster.forEach(function(v){if(activeWorker(v))candidate(v.b,-3,games[v.w.game],v.w)})
 residents.forEach(function(v){if(v&&activeWorker(v))candidate(v.b,-2,jobs[v.w.job][0],v.w)})
 return a
}
function choose(list){return list[floor(Math.random()*list.length)]}
function makeAnswer(r,text){
 var w=r.w,i=r.index,persona=personality(r.name),who=r.role.toLowerCase(),j=i>=0?jobs[i]:null
 var id=j?j[1]:0,subject=j?j[4]:w.skill
 if(/\b(ge|price|stock|how much|selling|buying)\b/.test(text)){
 var keys=Object.keys(spec).filter(function(k){return text.indexOf(itemName(k).toLowerCase())>=0})
 keys.sort(function(a,b){return itemName(b).length-itemName(a).length})
 if(keys.length)id=+keys[0]
 if(!id)return 'Which item? Try price shark or price coal.'
 return itemName(id)+' is '+last.items[id].p+' gp. '+stock(id)+' on the GE last I checked.'
 }
 if(/\b(lvl|lvls|levels?|stats?|cb)\b/.test(text)){
 if(/\b(cb|combat)\b/.test(text))return 'Combat lvl '+r.b.getProperties().getCombatLevel()+'.'
 if(subject===undefined)return 'Just passing through atm.'
 return skills[subject]+' '+(j?level(w,i):r.b.getSkills().getStaticLevel(subject))+'. '+choose(['Getting there.','What about you?','Been training a bit.'])
 }
 if(/\b(castle wars|cw|cwars)\b/.test(text))return choose(['Meet by the green portal?','Hope someone defends this time.','I always check the scoreboard first.'])
 if(/\b(what are you|wyd|doing|making|job|working|what u|training)\b/.test(text)){
 if(i<0)return 'Just doing a bit of '+who+' stuff.'
 if(isMerchant(i))return w.activity||'Looking at prices.'
 if(w.cargo)return 'Banking '+w.cargo+' '+itemName(id).toLowerCase()+'.'
 if(w.load)return 'Working on '+itemName(id).toLowerCase()+'.'
 return 'Waiting for a good time to make more '+itemName(id).toLowerCase()+'.'
 }
 if(/\b(ty|thanks|thank you|cheers)\b/.test(text))return choose(['np','Anytime.','No worries!'])
 if(/\b(bye|cya|gtg|later)\b/.test(text))return choose(['cya','gl!','See ya around.'])
 if(/\b(hi|hey|yo|hello|sup|hiya|howdy|morning|evening)\b/.test(text)){
 if(w.met)return choose(['Hey again!','Back already?','Good to see you again.'])
 if(persona==='quiet')return 'hi'
 return choose(['Hey!','Hiya, hows it going?','Hey, good luck training.','Sup?'])
 }
 return null
}
function sendLine(r,t){
 if(!r.b||!r.b.isActive()||AI.get(r.b.getUid())!==r.b)return false
 new ScriptAPI(r.b).sendChat(String(t).slice(0,78));spoken[r.name]=GW.getTicks();lastSpeak=GW.getTicks();responses++
 return true
}
function hear(){
 var now=GW.getTicks()
 if(!last||!last.settings.chat){queue.clear();reply=null;return}
 if(reply&&now>=reply.time){
 var z=reply;reply=null
 if(z.p.isActive()&&distance(z.p,z.r.b)<=9&&sendLine(z.r,z.line)){
 var w=z.r.index>=0?last.workers[z.r.index]:z.r.w
 w.met=(w.met||0)+1
 }
 }
 for(var t=0;t<16;t++){
 var msg=queue.poll()
 if(!msg)break
 var p=msg.getPlayer()
 if(!p||!p.isActive()||reply||now-lastSpeak<6)continue
 var text=String(msg.getText()).toLowerCase().trim()
 if(!text||text[0]==='/'||text.indexOf('::')===0)continue
 var a=locals(p)
 a.forEach(function(r){r.score=friendBias(p,r)+(text.indexOf(r.name)>=0?-50:0)+r.d+((now-(spoken[r.name]||-1000)<25)?5:0)+Math.random()})
 a.sort(function(a,b){return a.score-b.score})
 if(!a.length)continue
 var line=answer(a[0],text,p)
 if(line)reply={p:p,r:a[0],time:now+2+floor(Math.random()*4),line:line}
 }
 if(now<ambient||reply||now-lastSpeak<120||last.settings.chat<2)return
 ambient=now+220+floor(Math.random()*380)
 var it=Repo.getPlayers().iterator()
 while(it.hasNext()){
 var pl=it.next()
 if(!pl||pl.isArtificial()||!pl.isActive())continue
 var a=locals(pl).filter(function(r){return r.index>=0&&personality(r.name)!=='quiet'&&now-(spoken[r.name]||-2000)>500})
 if(!a.length)continue
 var r=choose(a),w=r.w,j=jobs[r.index],msg
 if(isMerchant(r.index))msg=choose(['Anyone selling supplies?','Might wait for a better price.','Checking the market for a bit.'])
 else if(w.cargo)msg=choose(['Bank run.','Another load done.','Got '+w.cargo+' to bank.'])
 else if(w.load)msg=choose(['Going for '+min(99,level(w,r.index)+1)+' '+skills[j[4]]+'.','Anyone else training here?','Just a few more '+itemName(j[1]).toLowerCase()+'.'])
 else msg=choose(['Might take a break.','Wonder how much '+itemName(j[1]).toLowerCase()+' goes for now.'])
 sendLine(r,msg);break
 }
}
var SocialPulse=Java.extend(Pulse,{pulse:function(){
 try{addCrew();hear()}catch(e){log('conversation '+e+' '+e.stack);queue.clear();reply=null}
 return false
}})
GW.getPulser().submit(new SocialPulse(2))


var Fn=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,args){
 function say(s){if(p.isArtificial())print(s);p.getPacketDispatch().sendMessage('[GE] '+s)}
 try{
 if(err)say('Error '+err)
 if(!last){say('Market starting.');return UNIT}
 var id=Number(args[1]);if(control(p,args,say))return UNIT
 if(args[1]=='workers'){
 var i=Number(args[2]||1)-1
 if(!(i>=0&&i<jobs.length&&floor(i)===i)){say('Use ::economy workers 1 to 40');return UNIT}
 var w=last.workers[i]
 say(w.name+' - '+jobs[i][0]+' level '+level(w,i)+(people[i]?' (online)':' (away)'))
 say(personality(w.name)+' / outfit '+w.gear+' / trips '+w.trips);say(w.activity||'Starting shift');say(w.cash+' gp, '+w.units+' made, '+w.bank+' stored, '+w.xp+' work XP')
 }else if(id>0&&id<65536&&floor(id)===id){
 var v=last.items[id]
 say('Item '+id+' - '+GE.getBotstockForId(id)+' in stock, '+GE.getRecommendedPrice(id,false)+' gp')
 if(spec[id])say('Emergency allowance left '+(spec[id][2]-v.used)+' this hour.')
 if(v&&v.history.length)say('Recent prices '+v.history.slice(-6).join(', '))
 }else{
 say(nativeCount+' local profiles active, '+Object.keys(identities).length+' saved or in memory.');say('Hybrid market - '+last.cycles+' active minutes, '+last.trades+' fills.')
 say(people.filter(function(x){return x}).length+' workers online, '+last.gp+' gp in reserve.')
 say(walked+' paths, '+routeFaults+' missed. Use ::economy workers 1')
 }
 }catch(e){log(e+' '+e.stack)}
 return UNIT
}})
mapping.register(new (J(cmd+'Command'))('economy',J(cmd+'Privilege').ADMIN,'::economy [item ID]','Show local economy details',new Fn()))
GW.getPulser().submit(new Loop(10))
log('Hybrid economy registered')

var roads=[["Lumbridge",3223,3215,3224,3217],["Lumbridge",3225,3226,3225,3215],["Lumbridge",3223,3212,3224,3224],["Lumbridge",3226,3217,3220,3225],["Lumbridge",3220,3222,3223,3222],["Lumbridge",3224,3217,3215,3220],["Lumbridge",3225,3215,3218,3212],["Lumbridge",3224,3224,3215,3223],["Lumbridge",3220,3225,3218,3227],["Lumbridge",3223,3222,3223,3215],["Lumbridge",3215,3220,3225,3226],["Lumbridge",3218,3212,3223,3212],["Lumbridge",3215,3223,3226,3217],["Lumbridge",3218,3227,3220,3222],["Lumbridge",3221,3238,3221,3241],["Lumbridge",3215,3237,3225,3244],["Lumbridge",3217,3246,3225,3236],["Lumbridge",3221,3240,3222,3234],["Lumbridge",3214,3245,3209,3243],["Lumbridge",3221,3241,3210,3245],["Lumbridge",3225,3244,3225,3239],["Lumbridge",3225,3236,3209,3240],["Lumbridge",3222,3234,3220,3248],["Lumbridge",3209,3243,3221,3238],["Lumbridge",3210,3245,3215,3237],["Lumbridge",3225,3239,3217,3246],["Lumbridge",3209,3240,3221,3240],["Lumbridge",3220,3248,3214,3245],["Lumbridge",3242,3288,3244,3285],["Lumbridge",3245,3287,3244,3292],["Lumbridge",3242,3296,3241,3284],["Lumbridge",3244,3285,3243,3294],["Lumbridge",3244,3284,3242,3294],["Lumbridge",3244,3292,3245,3288],["Lumbridge",3241,3284,3245,3286],["Lumbridge",3244,3293,3242,3288],["Lumbridge",3243,3294,3245,3284],["Lumbridge",3242,3294,3245,3287],["Lumbridge",3245,3288,3242,3296],["Lumbridge",3245,3286,3243,3293],["Lumbridge",3255,3269,3259,3272],["Lumbridge",3255,3265,3259,3258],["Lumbridge",3260,3272,3257,3265],["Lumbridge",3256,3268,3257,3261],["Lumbridge",3253,3272,3259,3274],["Lumbridge",3259,3272,3255,3264],["Lumbridge",3259,3258,3261,3270],["Lumbridge",3257,3265,3258,3274],["Lumbridge",3257,3261,3254,3274],["Lumbridge",3259,3274,3255,3269],["Lumbridge",3261,3270,3260,3272],["Lumbridge",3258,3274,3256,3268],["Lumbridge",3254,3274,3253,3272],["Varrock",3262,3418,3262,3424],["Varrock",3262,3425,3249,3426],["Varrock",3256,3426,3246,3414],["Varrock",3253,3420,3248,3427],["Varrock",3262,3424,3261,3426],["Varrock",3249,3426,3257,3426],["Varrock",3246,3414,3261,3417],["Varrock",3248,3427,3262,3418],["Varrock",3261,3426,3253,3421],["Varrock",3247,3428,3262,3425],["Varrock",3261,3417,3253,3420],["Varrock",3213,3425,3206,3433],["Varrock",3216,3421,3208,3431],["Varrock",3214,3432,3217,3431],["Varrock",3213,3432,3220,3429],["Varrock",3206,3433,3207,3427],["Varrock",3208,3431,3216,3435],["Varrock",3217,3431,3214,3424],["Varrock",3220,3429,3216,3433],["Varrock",3205,3430,3213,3425],["Varrock",3207,3427,3216,3421],["Varrock",3216,3435,3214,3432],["Varrock",3214,3424,3213,3432],["Varrock",3216,3433,3204,3429],["Varrock",3195,3404,3195,3408],["Varrock",3190,3404,3200,3404],["Varrock",3187,3408,3200,3408],["Varrock",3193,3411,3185,3403],["Varrock",3191,3407,3188,3407],["Varrock",3195,3408,3201,3406],["Varrock",3200,3404,3200,3401],["Varrock",3200,3408,3187,3400],["Varrock",3185,3403,3189,3403],["Varrock",3188,3407,3195,3404],["Varrock",3201,3406,3190,3404],["Varrock",3200,3401,3187,3408],["Varrock",3187,3400,3193,3411],["Varrock",3189,3403,3191,3407],["Varrock",3240,3456,3235,3451],["Varrock",3230,3453,3235,3455],["Varrock",3228,3463,3226,3460],["Varrock",3232,3455,3236,3455],["Varrock",3233,3448,3232,3463],["Varrock",3235,3455,3239,3461],["Varrock",3236,3455,3240,3456],["Varrock",3232,3463,3230,3453],["Varrock",3239,3461,3228,3463],["Grand Exchange",3170,3485,3161,3490],["Grand Exchange",3158,3495,3157,3488],["Grand Exchange",3167,3482,3164,3483],["Grand Exchange",3171,3481,3163,3481],["Grand Exchange",3161,3489,3168,3494],["Grand Exchange",3161,3490,3159,3494],["Grand Exchange",3157,3488,3161,3488],["Grand Exchange",3164,3483,3158,3492],["Grand Exchange",3163,3481,3168,3495],["Grand Exchange",3168,3494,3170,3485],["Grand Exchange",3161,3488,3167,3482],["Grand Exchange",3158,3492,3171,3481],["Grand Exchange",3168,3495,3161,3489],["Grand Exchange",3151,3481,3156,3481],["Grand Exchange",3159,3484,3162,3487],["Grand Exchange",3154,3480,3147,3486],["Grand Exchange",3160,3474,3149,3486],["Grand Exchange",3156,3481,3152,3481],["Grand Exchange",3162,3487,3147,3484],["Grand Exchange",3147,3486,3147,3478],["Grand Exchange",3149,3486,3155,3474],["Grand Exchange",3147,3488,3151,3481],["Grand Exchange",3152,3481,3159,3484],["Grand Exchange",3147,3484,3154,3480],["Grand Exchange",3147,3478,3160,3474],["Grand Exchange",3155,3474,3149,3488],["Grand Exchange",3176,3490,3182,3489],["Grand Exchange",3166,3485,3169,3492],["Grand Exchange",3181,3487,3173,3501],["Grand Exchange",3179,3494,3177,3493],["Grand Exchange",3182,3489,3174,3499],["Grand Exchange",3169,3492,3172,3500],["Grand Exchange",3173,3501,3172,3487],["Grand Exchange",3176,3495,3182,3500],["Grand Exchange",3177,3493,3176,3490],["Grand Exchange",3174,3499,3166,3485],["Grand Exchange",3172,3500,3181,3487],["Grand Exchange",3172,3487,3177,3494],["Grand Exchange",3182,3500,3179,3494],["Grand Exchange",3170,3483,3164,3467],["Grand Exchange",3170,3473,3161,3471],["Grand Exchange",3164,3475,3171,3474],["Grand Exchange",3163,3469,3171,3476],["Grand Exchange",3160,3477,3165,3474],["Grand Exchange",3164,3467,3159,3475],["Grand Exchange",3171,3474,3165,3478],["Grand Exchange",3171,3476,3174,3474],["Grand Exchange",3165,3474,3170,3483],["Grand Exchange",3159,3475,3170,3473],["Grand Exchange",3160,3470,3164,3475],["Grand Exchange",3165,3478,3163,3469],["Grand Exchange",3174,3474,3160,3477],["Edgeville",3101,3493,3087,3488],["Edgeville",3098,3484,3087,3497],["Edgeville",3090,3485,3092,3486],["Edgeville",3091,3496,3085,3498],["Edgeville",3086,3496,3089,3489],["Edgeville",3087,3488,3087,3495],["Edgeville",3087,3497,3085,3485],["Edgeville",3092,3486,3090,3491],["Edgeville",3085,3498,3090,3484],["Edgeville",3089,3489,3101,3493],["Edgeville",3087,3495,3098,3484],["Edgeville",3085,3485,3090,3485],["Edgeville",3090,3491,3091,3496],["Edgeville",3090,3484,3086,3496],["Barbarian Village",3090,3419,3081,3421],["Barbarian Village",3089,3426,3088,3419],["Barbarian Village",3074,3416,3078,3416],["Barbarian Village",3077,3418,3079,3422],["Barbarian Village",3081,3421,3079,3427],["Barbarian Village",3088,3419,3076,3425],["Barbarian Village",3078,3416,3089,3422],["Barbarian Village",3079,3422,3077,3425],["Barbarian Village",3082,3418,3090,3419],["Barbarian Village",3079,3427,3089,3426],["Barbarian Village",3076,3425,3074,3416],["Barbarian Village",3089,3422,3077,3418],["Barbarian Village",3077,3425,3083,3418],["Draynor",3092,3238,3099,3241],["Draynor",3094,3245,3098,3238],["Draynor",3086,3245,3097,3235],["Draynor",3095,3236,3085,3250],["Draynor",3090,3238,3092,3236],["Draynor",3099,3241,3092,3243],["Draynor",3098,3238,3084,3248],["Draynor",3097,3235,3084,3247],["Draynor",3085,3250,3086,3240],["Draynor",3092,3243,3094,3245],["Draynor",3084,3248,3086,3245],["Draynor",3084,3247,3095,3236],["Draynor",3086,3240,3090,3238],["Draynor",3094,3226,3088,3229],["Draynor",3093,3237,3092,3229],["Draynor",3083,3236,3087,3228],["Draynor",3085,3237,3090,3234],["Draynor",3087,3222,3084,3234],["Draynor",3088,3229,3093,3234],["Draynor",3092,3229,3091,3237],["Draynor",3087,3228,3095,3230],["Draynor",3090,3234,3094,3227],["Draynor",3084,3234,3094,3226],["Draynor",3093,3234,3093,3237],["Draynor",3091,3237,3083,3236],["Draynor",3095,3230,3085,3237],["Draynor",3094,3227,3087,3222],["Al Kharid",3275,3172,3276,3161],["Al Kharid",3276,3159,3275,3163],["Al Kharid",3271,3162,3270,3164],["Al Kharid",3274,3167,3262,3173],["Al Kharid",3277,3162,3271,3165],["Al Kharid",3276,3161,3274,3163],["Al Kharid",3275,3163,3277,3166],["Al Kharid",3270,3164,3277,3159],["Al Kharid",3271,3165,3275,3172],["Al Kharid",3274,3163,3276,3159],["Al Kharid",3277,3166,3271,3162],["Al Kharid",3277,3159,3274,3167],["Al Kharid",3269,3164,3277,3162],["Al Kharid",3270,3187,3278,3179],["Al Kharid",3269,3185,3268,3192],["Al Kharid",3269,3186,3268,3193],["Al Kharid",3278,3179,3280,3180],["Al Kharid",3268,3186,3269,3182],["Al Kharid",3277,3181,3279,3179],["Al Kharid",3268,3192,3269,3184],["Al Kharid",3268,3193,3270,3187],["Al Kharid",3280,3180,3268,3185],["Al Kharid",3269,3182,3278,3180],["Al Kharid",3279,3179,3269,3185],["Duel Arena",3317,3227,3321,3235],["Duel Arena",3324,3228,3312,3242],["Duel Arena",3310,3237,3313,3231],["Duel Arena",3314,3237,3317,3236],["Duel Arena",3324,3240,3315,3230],["Duel Arena",3321,3235,3317,3235],["Duel Arena",3312,3242,3316,3229],["Duel Arena",3313,3231,3308,3238],["Duel Arena",3317,3236,3309,3235],["Duel Arena",3315,3230,3317,3227],["Duel Arena",3317,3235,3324,3228],["Duel Arena",3316,3229,3310,3237],["Duel Arena",3308,3238,3314,3237],["Duel Arena",3309,3235,3324,3240],["Falador",3013,3357,3005,3362],["Falador",3015,3364,3012,3363],["Falador",3013,3355,3015,3356],["Falador",3017,3364,3005,3363],["Falador",3010,3363,3005,3364],["Falador",3005,3362,3021,3361],["Falador",3012,3363,3008,3352],["Falador",3015,3356,3012,3356],["Falador",3005,3363,3006,3352],["Falador",3005,3364,3013,3357],["Falador",3021,3361,3015,3364],["Falador",3008,3352,3013,3355],["Falador",3012,3356,3017,3364],["Falador",3006,3352,3010,3363],["Falador",2948,3366,2947,3364],["Falador",2947,3363,2948,3366],["Falador",2958,3380,2972,3374],["Falador",2961,3381,2968,3380],["Falador",2965,3384,2966,3374],["Falador",2972,3374,2964,3384],["Falador",2966,3376,2971,3375],["Falador",2968,3380,2958,3381],["Falador",2966,3374,2958,3380],["Falador",2964,3384,2966,3377],["Falador",2971,3375,2961,3381],["Falador",2958,3381,2964,3382],["Falador",2963,3381,2965,3384],["Falador",3013,3376,3010,3383],["Falador",3009,3377,3006,3375],["Falador",3002,3379,3002,3386],["Falador",3000,3376,3008,3381],["Falador",3010,3383,3005,3383],["Falador",2998,3384,3013,3370],["Falador",3006,3375,3007,3377],["Falador",3002,3386,3009,3374],["Falador",3008,3381,3013,3376],["Falador",3005,3383,2998,3383],["Falador",3013,3370,3009,3377],["Falador",3007,3377,3002,3379],["Falador",3009,3374,3000,3376],["Port Sarim",3023,3225,3027,3221],["Port Sarim",3020,3217,3020,3224],["Port Sarim",3022,3229,3020,3225],["Port Sarim",3022,3217,3022,3225],["Port Sarim",3019,3213,3024,3218],["Port Sarim",3027,3221,3021,3228],["Port Sarim",3020,3224,3023,3226],["Port Sarim",3020,3225,3028,3217],["Port Sarim",3022,3225,3019,3214],["Port Sarim",3024,3218,3023,3225],["Port Sarim",3021,3228,3020,3217],["Port Sarim",3023,3226,3022,3229],["Port Sarim",3028,3217,3022,3217],["Port Sarim",3013,3246,3014,3248],["Rimmington",2954,3209,2948,3215],["Rimmington",2955,3214,2949,3217],["Rimmington",2963,3206,2960,3212],["Rimmington",2960,3211,2960,3215],["Rimmington",2952,3210,2957,3214],["Rimmington",2948,3215,2955,3211],["Rimmington",2960,3215,2954,3216],["Rimmington",2957,3214,2954,3209],["Rimmington",2955,3211,2955,3214],["Rimmington",2949,3216,2963,3206],["Rimmington",2954,3216,2952,3210],["Catherby",2804,3437,2804,3434],["Catherby",2812,3447,2805,3432],["Catherby",2810,3448,2814,3438],["Catherby",2802,3441,2816,3447],["Catherby",2815,3436,2806,3433],["Catherby",2814,3438,2804,3443],["Catherby",2816,3447,2807,3441],["Catherby",2806,3433,2804,3437],["Catherby",2803,3434,2812,3447],["Catherby",2805,3434,2810,3448],["Catherby",2804,3443,2802,3441],["Catherby",2807,3441,2815,3436],["Catherby",2840,3432,2840,3435],["Catherby",2844,3433,2840,3437],["Catherby",2834,3434,2840,3433],["Catherby",2841,3433,2841,3436],["Catherby",2844,3432,2842,3439],["Catherby",2840,3435,2830,3438],["Catherby",2840,3437,2832,3435],["Catherby",2840,3433,2838,3435],["Catherby",2841,3436,2842,3432],["Catherby",2842,3439,2840,3432],["Catherby",2830,3438,2844,3433],["Catherby",2832,3435,2834,3434],["Catherby",2838,3435,2841,3433],["Seers Village",2724,3499,2717,3487],["Seers Village",2731,3488,2732,3493],["Seers Village",2725,3485,2722,3499],["Seers Village",2718,3485,2733,3490],["Seers Village",2718,3501,2724,3501],["Seers Village",2717,3487,2729,3485],["Seers Village",2732,3493,2726,3500],["Seers Village",2722,3499,2720,3486],["Seers Village",2733,3490,2732,3485],["Seers Village",2729,3485,2731,3488],["Seers Village",2726,3500,2725,3485],["Seers Village",2720,3486,2718,3485],["Seers Village",2714,3477,2710,3480],["Seers Village",2712,3479,2715,3481],["Seers Village",2714,3480,2711,3477],["Seers Village",2710,3480,2714,3477],["Seers Village",2715,3481,2712,3479],["Seers Village",2711,3477,2714,3480],["Seers Village",2747,3442,2735,3445],["Seers Village",2742,3442,2733,3449],["Seers Village",2744,3448,2736,3438],["Seers Village",2739,3446,2746,3448],["Seers Village",2740,3445,2733,3445],["Seers Village",2735,3445,2740,3444],["Seers Village",2733,3449,2745,3444],["Seers Village",2736,3438,2740,3450],["Seers Village",2746,3448,2739,3443],["Seers Village",2733,3445,2747,3442],["Seers Village",2740,3444,2742,3442],["Seers Village",2745,3444,2744,3448],["Seers Village",2740,3450,2739,3446],["Seers Village",2739,3443,2740,3445],["Ardougne",2618,3334,2615,3339],["Ardougne",2609,3338,2618,3333],["Ardougne",2615,3334,2624,3334],["Ardougne",2625,3336,2610,3330],["Ardougne",2617,3334,2614,3334],["Ardougne",2615,3339,2613,3333],["Ardougne",2618,3333,2617,3336],["Ardougne",2624,3334,2616,3338],["Ardougne",2610,3330,2613,3338],["Ardougne",2614,3334,2618,3334],["Ardougne",2613,3333,2609,3338],["Ardougne",2617,3336,2615,3334],["Ardougne",2616,3338,2625,3336],["Ardougne",2613,3338,2617,3334],["Ardougne",2662,3289,2662,3281],["Ardougne",2661,3281,2663,3282],["Ardougne",2663,3291,2649,3292],["Ardougne",2663,3290,2647,3291],["Ardougne",2662,3281,2656,3277],["Ardougne",2663,3282,2649,3291],["Ardougne",2649,3292,2662,3284],["Ardougne",2647,3291,2652,3276],["Ardougne",2647,3292,2662,3289],["Ardougne",2656,3277,2661,3281],["Ardougne",2649,3291,2663,3291],["Ardougne",2662,3284,2663,3290],["Ardougne",2652,3276,2657,3277],["Ardougne",2666,3301,2655,3310],["Ardougne",2655,3312,2662,3313],["Ardougne",2668,3300,2658,3305],["Ardougne",2656,3308,2658,3310],["Ardougne",2654,3306,2666,3307],["Ardougne",2655,3310,2660,3309],["Ardougne",2662,3313,2670,3299],["Ardougne",2658,3310,2668,3304],["Ardougne",2666,3307,2666,3301],["Ardougne",2660,3309,2655,3312],["Ardougne",2670,3299,2668,3300],["Ardougne",2659,3306,2656,3308],["Ardougne",2668,3304,2654,3306],["Yanille",2603,3087,2608,3101],["Yanille",2612,3093,2615,3085],["Yanille",2613,3100,2610,3092],["Yanille",2614,3100,2607,3097],["Yanille",2608,3101,2612,3095],["Yanille",2615,3085,2606,3092],["Yanille",2610,3092,2612,3101],["Yanille",2618,3094,2605,3094],["Yanille",2607,3097,2603,3087],["Yanille",2606,3092,2613,3100],["Yanille",2612,3101,2604,3092],["Yanille",2605,3094,2614,3100],["Castle Wars",2445,3089,2441,3089],["Castle Wars",2442,3084,2439,3088],["Castle Wars",2444,3088,2444,3085],["Castle Wars",2440,3085,2443,3088],["Castle Wars",2443,3085,2440,3087],["Castle Wars",2441,3089,2443,3090],["Castle Wars",2444,3085,2443,3092],["Castle Wars",2443,3088,2441,3086],["Castle Wars",2440,3087,2445,3089],["Castle Wars",2443,3090,2442,3084],["Castle Wars",2440,3089,2444,3088],["Castle Wars",2443,3092,2440,3085],["Castle Wars",2441,3086,2443,3085],["Pest Control",2660,2647,2661,2651],["Pest Control",2662,2646,2661,2649],["Pest Control",2663,2648,2655,2650],["Pest Control",2659,2647,2662,2652],["Pest Control",2661,2651,2655,2649],["Pest Control",2662,2650,2661,2647],["Pest Control",2661,2649,2661,2646],["Pest Control",2655,2650,2659,2650],["Pest Control",2662,2652,2660,2647],["Pest Control",2655,2649,2663,2649],["Pest Control",2661,2646,2663,2648],["Pest Control",2659,2650,2659,2647],["Canifis",3512,3472,3505,3488],["Canifis",3505,3480,3512,3480],["Canifis",3504,3488,3503,3483],["Canifis",3505,3488,3506,3481],["Canifis",3512,3480,3505,3487],["Canifis",3514,3472,3510,3472],["Canifis",3514,3474,3506,3475],["Canifis",3503,3483,3512,3472],["Canifis",3510,3472,3511,3485],["Canifis",3506,3475,3504,3488],["Fishing Guild",2589,3418,2583,3423],["Fishing Guild",2594,3421,2586,3421],["Fishing Guild",2588,3420,2586,3419],["Fishing Guild",2589,3423,2593,3419],["Fishing Guild",2583,3423,2590,3415],["Fishing Guild",2591,3421,2588,3421],["Fishing Guild",2586,3421,2590,3422],["Fishing Guild",2586,3419,2590,3414],["Fishing Guild",2593,3419,2589,3418],["Fishing Guild",2590,3415,2591,3423],["Fishing Guild",2588,3421,2594,3421],["Fishing Guild",2590,3422,2588,3420],["Fishing Guild",2590,3414,2589,3423],["Taverley",2895,3444,2896,3451],["Taverley",2895,3449,2905,3457],["Taverley",2896,3454,2905,3456],["Taverley",2900,3444,2896,3453],["Taverley",2895,3441,2892,3450],["Taverley",2896,3451,2894,3455],["Taverley",2905,3457,2896,3445],["Taverley",2905,3456,2893,3450],["Taverley",2896,3453,2901,3444],["Taverley",2892,3450,2895,3444],["Taverley",2894,3455,2895,3449],["Taverley",2896,3445,2896,3454],["Taverley",2893,3450,2900,3444],["Taverley",2901,3444,2895,3441],["Burthorpe",2896,3539,2898,3541],["Burthorpe",2898,3555,2906,3550],["Burthorpe",2903,3543,2890,3541],["Burthorpe",2899,3553,2900,3543],["Burthorpe",2893,3543,2898,3553],["Burthorpe",2906,3550,2900,3542],["Burthorpe",2890,3541,2896,3546],["Burthorpe",2900,3543,2896,3539],["Burthorpe",2897,3540,2892,3542],["Burthorpe",2900,3542,2903,3543],["Burthorpe",2896,3546,2899,3553],["Brimhaven",2768,3173,2767,3175],["Brimhaven",2775,3180,2776,3170],["Brimhaven",2769,3178,2774,3179],["Brimhaven",2768,3175,2766,3172],["Brimhaven",2771,3173,2773,3174],["Brimhaven",2767,3175,2779,3169],["Brimhaven",2776,3170,2774,3171],["Brimhaven",2774,3179,2772,3170],["Brimhaven",2766,3172,2775,3174],["Brimhaven",2773,3174,2768,3173],["Brimhaven",2779,3169,2775,3180],["Brimhaven",2774,3171,2769,3178],["Brimhaven",2772,3170,2768,3175],["Brimhaven",2775,3174,2771,3173],["Shilo Village",2857,2948,2853,2961],["Shilo Village",2850,2946,2861,2950],["Shilo Village",2849,2947,2861,2949],["Shilo Village",2847,2951,2845,2949],["Shilo Village",2860,2950,2856,2949],["Shilo Village",2853,2961,2856,2959],["Shilo Village",2861,2950,2853,2959],["Shilo Village",2861,2949,2858,2962],["Shilo Village",2845,2949,2857,2951],["Shilo Village",2857,2951,2860,2950],["Karamja",2920,3175,2926,3168],["Karamja",2921,3177,2923,3174],["Karamja",2925,3176,2916,3174],["Karamja",2923,3173,2917,3168],["Karamja",2924,3178,2930,3168],["Karamja",2926,3168,2924,3173],["Karamja",2923,3174,2925,3180],["Karamja",2916,3174,2925,3173],["Karamja",2917,3168,2917,3176],["Karamja",2930,3168,2920,3175],["Karamja",2924,3173,2921,3177],["Karamja",2925,3180,2925,3176],["Karamja",2917,3176,2924,3178],["Camelot",2754,3478,2753,3474],["Camelot",2751,3476,2752,3472],["Camelot",2752,3474,2764,3469],["Camelot",2757,3481,2752,3479],["Camelot",2761,3477,2757,3480],["Camelot",2753,3474,2764,3481],["Camelot",2764,3469,2759,3471],["Camelot",2752,3479,2763,3477],["Camelot",2757,3480,2754,3478],["Camelot",2764,3481,2751,3476],["Camelot",2751,3471,2752,3474],["Camelot",2759,3471,2757,3481],["Gnome Stronghold",2473,3496,2461,3493],["Gnome Stronghold",2471,3484,2458,3484],["Gnome Stronghold",2473,3488,2459,3496],["Gnome Stronghold",2461,3486,2460,3489],["Gnome Stronghold",2460,3497,2474,3487],["Gnome Stronghold",2461,3493,2472,3485],["Gnome Stronghold",2458,3484,2462,3486],["Gnome Stronghold",2459,3496,2460,3488],["Gnome Stronghold",2460,3489,2459,3497],["Gnome Stronghold",2474,3487,2473,3496],["Gnome Stronghold",2462,3486,2473,3488],["Gnome Stronghold",2460,3488,2461,3486],["Tree Gnome Village",2524,3165,2527,3163],["Tree Gnome Village",2518,3165,2526,3162],["Tree Gnome Village",2524,3163,2518,3163],["Tree Gnome Village",2519,3164,2528,3173],["Tree Gnome Village",2527,3163,2520,3165],["Tree Gnome Village",2526,3162,2520,3169],["Tree Gnome Village",2525,3173,2527,3170],["Tree Gnome Village",2518,3163,2523,3172],["Tree Gnome Village",2528,3173,2524,3165],["Tree Gnome Village",2520,3169,2524,3172],["Tree Gnome Village",2527,3170,2524,3163],["Tree Gnome Village",2523,3172,2519,3164],["Lletya",2345,3168,2348,3166],["Lletya",2345,3169,2344,3171],["Lletya",2344,3160,2346,3167],["Lletya",2349,3166,2353,3168],["Lletya",2348,3166,2344,3163],["Lletya",2344,3171,2346,3169],["Lletya",2346,3167,2349,3165],["Lletya",2353,3168,2345,3168],["Lletya",2344,3163,2345,3169],["Lletya",2346,3169,2352,3168],["Lletya",2348,3159,2344,3160],["Draynor",3084,3245,3082,3254],["Draynor",3081,3257,3087,3249],["Draynor",3086,3246,3083,3244],["Draynor",3077,3254,3082,3248],["Draynor",3075,3256,3084,3244],["Draynor",3082,3254,3080,3250],["Draynor",3087,3249,3079,3257],["Draynor",3083,3244,3077,3243],["Draynor",3082,3248,3083,3250],["Draynor",3080,3250,3081,3257],["Draynor",3079,3257,3086,3246],["Draynor",3077,3243,3077,3254],["Draynor",3083,3250,3075,3256]]
var sets={
 meleegear:[10828,6570,6585,11724,11726,11732,7462,6737,4151,8850,11694,11283],
 rangegear:[11718,11720,11722,10499,6585,2577,7462,6733,9185,11283,[9244,1000],11235,[11212,500]],
 magegear:[4708,4712,4714,2412,6585,6920,6922,6731,6914,13738,4675,[555,3000],[560,2000],[565,1000]]
}
var pvp={
 meleegear:[13896,13887,13893,13899,13902],
 rangegear:[13876,13870,13873,[13879,250],[13883,250]],
 magegear:[13864,13858,13861,13867]
}
function deliver(p,id,args,say){
 var bag=p.getInventory(),mode=String(args[1]||'').toLowerCase()
 if(mode&&mode!=='pvp'){say('Use ::'+id+' or ::'+id+' pvp for the degradable extras.');return}
 var chosen=mode?pvp[id]:sets[id]
 var spec=chosen.map(function(v){return Array.isArray(v)?v:[v,1]})
 if(bag.freeSlots()<spec.length){say('Free '+spec.length+' inventory spaces for this set. Nothing added.');return}
 var before=[],amounts=[],total=[]
 for(var k=0;k<28;k++){var it=bag.get(k);before.push(it);amounts.push(it?it.getAmount():0)}
 for(var n=0;n<spec.length;n++){
 var entry=spec[n],has=bag.getAmount(entry[0])
 if(has>2147483647-entry[1]){say('Make room in your existing stack first.');return}
 total.push(has+entry[1])
 }
 try{
 for(var i=0;i<spec.length;i++){
 var a=spec[i]
 if(!bag.add(new Item(a[0],a[1]),false)||bag.getAmount(a[0])!==total[i])throw Error('Could not grant '+a[0])
 }
 bag.refresh()
 }catch(e){
 for(var m=0;m<28;m++){if(before[m])before[m].setAmount(amounts[m]);bag.replace(before[m],m,false)}
 bag.refresh();say('Set cancelled. Original inventory restored.');log(e);return
 }
 say((mode?'Degradable PvP extras':'High-level '+id.replace('gear','')+' kit')+' added to inventory. Equipment unchanged.')
}
function registerExtra(key,usage,desc,handler){
 var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,args){
 function say(s){if(p.isArtificial())print('CMD '+s);p.getPacketDispatch().sendMessage(String(s))}
 try{handler(p,key,args,say)}catch(e){say('Command could not finish. See the server log.');log(key+' '+e+' '+e.stack)}
 return UNIT
 }})
 mapping.register(new (J(cmd+'Command'))(key,J(cmd+'Privilege').ADMIN,usage,desc,new F()))
}
Object.keys(sets).forEach(function(k){registerExtra(k,'::'+k+' [pvp]','High-level equipment',deliver)})


var lastFault=0;var residents=[],online=0,passed=0,misses=0,age=0,turn=0,unfilled=0,interest=[0,0,0],games=['Castle Wars','novice Pest Control','intermediate Pest Control']
function settleTown(){
 var town=S.town||(S.town=[]),seen={}
 if(town.length<S.settings.worldTarget){
 town.concat(S.workers).forEach(function(w){seen[w.name.toLowerCase()]=1})
 for(var c=0;town.length<S.settings.worldTarget&&c<15;c++){
 var name=String(AI.getRandomName()).slice(0,12),seed=hash(name)
 if(seen[name.toLowerCase()])continue
 seen[name.toLowerCase()]=1
 var job=[0,1,4,6,8,11,14,15,33,36][seed%10]
 town.push({name:name,job:job,skill:jobs[job][4],xp:0,cash:4000+seed%20000,gear:seed%3,game:floor(seed/10)%3,trips:0,sales:0})
 }
 }
 if(!S.settings.industry)return
 for(var i=(S.seconds/6)%120;i<town.length;i+=120){
 var v=residents[i],w=town[i]
 if(!v||!activeWorker(v)||w.trips<=w.sales)continue
 var id=jobs[w.job][1],p=price(id),fee=max(1,floor(p.p*0.88))
 if(stock(id)<spec[id][1]&&S.gp>fee+100000){
 put(id,stock(id)+1);S.gp-=fee;w.cash+=fee;w.sales++;p.sell++;S.ledger.bought++;S.ledger.paid+=fee
 S.townSales=(S.townSales||0)+1;upgrade(w)
 }
 var food=[315,333,379,385][w.gear],cost=price(food).p
 if(S.settings.demand&&w.cash>cost*4&&stock(food)>spec[food][1]/2){
 put(food,stock(food)-1);w.cash-=cost;S.gp+=cost;commission(food,1,cost);price(food).buy++
 S.ledger.sold++;S.ledger.received+=cost;S.townMeals=(S.townMeals||0)+1
 }
 }
}
function countWorld(){
 var it=Repo.getPlayers().iterator(),size=0
 while(it.hasNext()){var pl=it.next();if(pl&&pl.isArtificial()&&pl.isActive())size++}
 return size
}
function gather(){
 online=countWorld();matchPlayers()
 var mode=last.settings.boats,goal=last.settings.worldTarget,list=last.town
 interest=[0,0,0]
 for(var i=0;i<list.length&&i<goal;i++){
 var w=list[i]
 if((hash(w.name)+floor(last.seconds/300))%5<2)interest[w.game]++
 }
 if(!pcQueue&&age>=100){
 var auto=mode===4&&goal>=300
 if(!GW.getPCnBotsSpawned()&&((mode&1)||(auto&&interest[1]>=35)))crewRequest('novice',log)
 else if(age>=180&&!GW.getPCiBotsSpawned()&&((mode&2)||(auto&&interest[2]>=50)))crewRequest('intermediate',log)
 }
 unfilled=goal-online-(pcQueue?pcQueue.left:0)
}
var volunteers={},links={}
roads.forEach(function(r){links[r[1]+","+r[2]]=r})
function balance(){
 var list=last.town
 for(var step=0;step<4&&unfilled;step++){
 if(unfilled>0){
 var i=0
 while(residents[i]||reserved[i]||volunteers[i]>age)i++
 if(i>=list.length)return
 var w=list[i],road=roads[(i*137)%roads.length],b=new AI(new L(road[1],road[2],0))
 residents[i]={w:w,b:b,road:road,side:3,next:age+i%37}
 unfilled--;nameField.set(b,new java.lang.String(w.name));restoreLook(b,w);outfit(b,w.job,w)
 }else{
 var j=residents.length-1
 while(j>=0&&!residents[j])j--
 if(pcQueue){
 var want=pcQueue.novice?1:2
 for(var m=j;m>=0;m--){var guest=residents[m];if(guest&&guest.w.game===want&&(hash(guest.w.name)+floor(last.seconds/300))%5<2){j=m;volunteers[j]=age+90;break}}
 }
 if(j<0)return
 var v=residents[j]
 if(activeWorker(v))AI.deregister(v.b.getUid())
 residents[j]=null;unfilled++
 }
 }
}
function walkTown(v,i){
 if(!activeWorker(v)){residents[i]=null;return}
 if(age<v.next||v.b.getWalkingQueue().hasPath())return
 var w=v.w,l=v.b.getLocation(),r=v.road,t=v.side
 if(l.getX()===r[t]&&l.getY()===r[t+1]&&l.getZ()===0){
 passed++;v.side=4-t
 var continuation=links[r[t]+","+r[t+1]]
 if(t===3&&continuation&&continuation[0]===r[0]&&Math.random()<0.72){v.road=continuation;v.side=3}
 if(t===3&&last.settings.industry){
 w.trips++;w.xp+=12+hash(w.name)%40
 var lv=level(w,w.job)
 if(lv!==v.b.getSkills().getStaticLevel(w.skill)||v.gear!==w.gear){outfit(v.b,w.job,w);v.gear=w.gear}
 }
 v.next=age+8+floor(Math.random()*60);return
 }
 var way=PF.find(l,new L(r[t],r[t+1],0)),q=way.getPoints().peekLast()
 v.next=age+12
 if(q&&q.getX()===r[t]&&q.getY()===r[t+1]){way.walk(v.b);v.fail=0}
 else{misses++;if((v.fail=(v.fail||0)+1)>=3){AI.deregister(v.b.getUid());residents[i]=null}}
}
var TownPulse=Java.extend(Pulse,{pulse:function(){
 if(!last||err||!last.town)return false
 try{
 age++
 if(age%10===0)gather()
 balance()
 for(var k=0;k<min(residents.length,12);k++){
 var i=turn++%residents.length,v=residents[i]
 if(v)walkTown(v,i)
 }
 }catch(e){if(!lastFault||age-lastFault>=30){lastFault=age;log('Town '+e+' '+e.stack)}}
 return false
}})
GW.getPulser().submit(new TownPulse(1))
registerExtra('worldbots','::worldbots [0-500]','Adjust total AI target',function(p,key,args,say){
 if(!last)return
 if(args[1]){
 if(!/^\d+$/.test(String(args[1]))||+args[1]>500){say('Use ::worldbots 0 to 500');return}
 requests.worldTarget=+args[1];say('Queued target '+args[1]+'. Native crews and workers stay active.');return
 }
 say(countWorld()+' bots / target '+last.settings.worldTarget+', '+residents.filter(Boolean).length+' town bots.')
 say(passed+' walks, '+misses+' missed. '+(last.townSales||0)+' sales, '+(last.townMeals||0)+' meals.')
 say('Profiles in CW / novice / intermediate: '+headcounts.join(' / '))
 say('Interested in CW '+interest[0]+', novice '+interest[1]+', intermediate '+interest[2]+'.')
})
registerExtra('gamebots','::gamebots [auto|novice|intermediate|both|off|castlewars]','Persistent crews',function(p,key,args,say){
 var mode=String(args[1]||'status').toLowerCase()
 if(last&&sportCmd(mode,args,say,p))return
 if(!last)return
 if(mode==='castlewars'){mapping.get('minibots').getHandle().invoke(p,Java.to(['minibots','auto'],'java.lang.String[]'));return}
 var options=['off','novice','intermediate','both','auto'],code=options.indexOf(mode)
 if(code<0){say('PC setting '+options[last.settings.boats]+'. Use auto, novice, intermediate, both or off.');crewRequest('status',say);return}
 requests.boats=code;say('PC '+mode+' queued. Existing crews stay until shutdown.')
})

var roster=[],reserved={},headcounts=[0,0,0]
function matchPlayers(){
 var candidates=[],present={},it=Repo.getPlayers().iterator(),slots=[[],[],[]],names={}
 reserved={};headcounts=[0,0,0]
 roster=roster.filter(function(v){
 if(!activeWorker(v))return false
 reserved[v.i]=true;present[v.b.getUid()]=true;headcounts[v.w.game]++;return true
 })
 while(it.hasNext()){
 var b=it.next()
 if(!b||!b.isActive())continue
 names[nick(b)]=true
 if(!(b instanceof AI)||present[b.getUid()])continue
 if(b instanceof PC1)slots[1].push(b)
 else if(b instanceof PC2)slots[2].push(b)
 else{
 var l=b.getLocation(),x=l.getX(),y=l.getY()
 if(x<2368||x>2431||!((y>=3072&&y<=3135)||(y>=9481&&y<=9529)))continue
 var cape=b.getEquipment().get(1)
 if(cape&&(cape.getId()===4041||cape.getId()===4042))slots[0].push(b)
 }
 }
 if(!slots[0].length&&!slots[1].length&&!slots[2].length)return
 for(var i=0;i<last.town.length;i++){
 var w=last.town[i]
 if(!reserved[i]&&!residents[i]&&!names[w.name.toLowerCase()]&&slots[w.game].length)candidates.push(i)
 }
 candidates.sort(function(a,b){return Number(volunteers[b]>age)-Number(volunteers[a]>age)||Number(!!last.town[b].trips)-Number(!!last.town[a].trips)||(last.town[a].rounds||0)-(last.town[b].rounds||0)||b-a})
 candidates.forEach(function(i){
 var w=last.town[i],b=slots[w.game].pop()
 if(!b)return
 nameField.set(b,new java.lang.String(w.name));b.getAppearance().sync()
 roster.push({b:b,i:i,w:w});reserved[i]=true;delete volunteers[i];w.rounds=(w.rounds||0)+1;headcounts[w.game]++
 })
}

var conversations={},recentLines={}
function friendBias(p,r){
 var old=conversations[nick(p)]
 return old&&old.name===r.name&&GW.getTicks()-old.at<65?-18:0
}
var topics=[
 [/\b(how are (you|u)|how r (you|u)|hru|how goes it|whats up|how you been|how is it going|hows it going|how s it going|wassup|how you doing)\b/,'Pretty good! How about you?|Bit tired of bank runs tbh. You?|Good, nearly ready for a break.'],
 [/\b(castle ?wars?|cwars?|cw|c wars|flag|sara|zammy)\b/,'I like defending the stairs. You run the flag?|Check the lobby scoreboard. Is blue ahead?|Green portal if we want random teams.|I always forget the bandages.'],
 [/\b(pest ?control|pc|void knight|lander|pests?)\b/,'Keep an eye on the knight. I hate losing him.|Novice boat or intermediate?|I go after the spinners first. You?|Worth it for the Void gear.'],
 [/\b(barbarian assault|barb assault|ba|trouble brewing|soul wars|fist of guthix|duel arena|fight pits|clan wars)\b/,'Never learnt that one. Fancy Castle Wars?|I usually stick to Pest Control.|You might have to find another team for that.'],
 [/\b(team up|join me|play|wanna come|minigames?|favo[u]?rite game|party up|group up)\b/,'I fancy {game}. What about you?|Probably {game} after a bank run.|I would pick {game} today.'],
 [/\b(quest|quests|questing|qp)\b/,'I always bring teleports for quests.|Got a quest cape in mind?|I keep getting distracted by skilling.'],
 [/\b(make money|money making|earn (money|gp)|get rich|make (some )?(cash|gp)|profit|moneymaking)\b/,'Check coal prices before you head to the mine.|I compare flax and bow string prices before spinning.|Raw fish can sell well. Check the GE first.'],
 [/\b(tips?|advice|help|new here|new player|noob|beginner)\b/,'Try fishing near a bank. Less running.|Ask me price coal or price shark.|Save some gp for food and teleports.'],
 [/\b(bank|where am i|where are (you|we)|what town|location)\b/,'{place} Check the map for the bank icon.|{place} Look for the dollar sign on the map.|{place} I use the minimap to find a bank.'],
 [/\b(joke|funny|make me laugh)\b/,'Why did the lobster blush? It saw the salad dressing.|My best drop? My connection.|I tried to catch fog. Mist.|Bought a broken pickaxe. What a rip ore.'],
 [/\b(gear|wearing|outfit|armou?r|weapon|fashion|boots|cape)\b/,'I like a cape that matches my boots.|Still saving for my next upgrade.|You like the outfit? Took a while to pick.'],
 [/\b(gz|gzz|gratz|congrats|congratulations|well done|nice one)\b/,'Ty!|Cheers, took long enough.|Thanks! Your turn next.'],
 [/\b(i got|i just got|just hit|i hit|i reached|i leveled|i levelled|got 99|ding)\b/,'Gz! How long did it take?|Nice one! What next?|Grats!'],
 [/\b(gg|good game|gf|good fight)\b/,'gg!|Good one. Rematch?|Close one, well played.'],
 [/\b(trade|free stuff|free gp|give me|lend me|spare change|follow me|add me)\b/,'Sorry, keeping to myself today.|I only trade through the GE.|Busy right now, sorry.'],
 [/\b(bot|bots|real player|are you real|ai|npc)\b/,'Yep, local bot. Ask me about my goals.|Simulated player here. How is training going?|Bot here. Want a price check?'],
 [/\b(your name|ur name|who are you|who r u|who is this)\b/,'I go by {name}.|{name} here. You?|Call me {name}.'],
 [/\b(good night|night|bye|cya|see ya|later|gtg|gn|farewell|logging off)\b/,'Cya, gl!|Take care!|Later, good luck with the grind.'],
 [/\b(thx|tysm|ty|thanks|thank you|cheers|appreciate it|tyvm)\b/,'np!|No worries.|Anytime.|Glad to help.'],
 [/\b(lol|lmao|haha+|rofl|xd)\b/,'lol|Haha, fair.|Heh :)'],
 [/\b(sorry|my bad|oops|mb)\b/,'All good.|No worries.|Happens to me too.'],
 [/\b(gl|good luck|glhf)\b/,'Gl to you too!|Ty, you too.|Cheers, you too!'],
 [/\b(bored|boring|tired)\b/,'Maybe a game of {game}?|Try another skill for a bit.|Time for a bank break?'],
 [/\b(hi+|he+y+|yo+|hello+|hiya|sup|howdy|morning|evening|greetings|hola|ello|hai|heya)\b/,'Hiya! What are you training?|Hey there!|Yo!|Hey, how goes it?|Hi!']
]
function answer(r,raw,p){
 var t=raw.replace(/['`]/g,'').replace(/[^a-z0-9]+/g,' ').trim(),w=r.w,old=conversations[nick(p)],j=r.index===-2?w.job:r.index
 var key='',msg='',game=games[w.game===undefined?hash(r.name)%3:w.game],skill=j>=0?jobs[j][4]:w.skill
 var here=r.index===-2?residents.filter(function(v){return v&&v.w===w})[0]:null
 var place=here?'Near '+here.road[0]+'.':'Just passing through.'
 function phrase(k,s){
 var opts=s.split('|'),lastChoice=recentLines[k],pick=choose(opts.filter(function(x){return x!==lastChoice}))||opts[0]
 recentLines[k]=pick;key=k
 return pick.replace('{name}',r.name).replace('{game}',game).replace('{place}',place)
 }
 if((msg=benchTalk(r,t,phrase))){}
 else if(/\b(price|cost|stock|selling|buying|worth|how much|pricecheck|market price|pc on)\b/.test(t)&&!/\b(cash|money|rich|gp do|gp have)\b/.test(t)){
 var q=makeAnswer(r,'price '+t)
 msg=phrase('quote','Looks like |I see |Last check, ')+q
 }else if(/\b(lvl|lvls|levels?|stats?|cb|combat|total level|wc|woodcutting|mining|fishing|smithing|cooking|magic|strength|attack|ranged|defence|prayer|agility|fletching|runecrafting|herblore|crafting|slayer|construction|hunter|thieving|firemaking|farming|summoning)\b/.test(t)){
 var s=r.b.getSkills(),lbl='',aliases={wc:8,fm:11,att:0,def:1,str:2,hp:3,range:4,mage:6,rc:20,fish:10,mine:14}
 t.split(' ').forEach(function(word){if(aliases[word]!==undefined)skill=aliases[word];var n=skills.map(function(x){return x.toLowerCase()}).indexOf(word);if(n>=0)skill=n})
 if(/\btotal\b/.test(t)){var sum=0;for(var k=0;k<skills.length;k++)sum+=s.getStaticLevel(k);lbl='Total '+sum}
 else if(/\b(cb|combat)\b/.test(t)||skill===undefined)lbl='Combat '+r.b.getProperties().getCombatLevel()
 else lbl=skills[skill]+' '+s.getStaticLevel(skill)
 msg=lbl+phrase('lvl','. What about you?|. Getting there!|. Still training.')
 }else if(/\b(rich|cash|money|gp|wealth|coins)\b/.test(t)&&!/\b(make|earn|get rich|making)\b/.test(t)){
 msg=w.cash===undefined?phrase('cash','Saving up.|Enough for supplies.|Not rich yet!'):phrase('purse','About |I have |Carrying ')+w.cash+' gp.'
 }else if(/\b(goals?|plans?|next|aiming|grinding for)\b/.test(t)&&skill!==undefined){
 msg=phrase('goal','Going for |I want |Training for ')+min(99,r.b.getSkills().getStaticLevel(skill)+1)+' '+skills[skill]+'.'
 }else if(/\b(wyd|doing|what (are )?(you|u)|job|working|training|grinding|skilling|profession)\b/.test(t)&&!/\b(wearing|name|how|game|play|bot|real|money|quest|where)\b/.test(t)){
 msg=r.index===-3?phrase('match','Playing {game}!|In {game} right now.|Trying to win {game}.'):r.index===-2?phrase('work','I am a {role}. Bank run soon.|Working as a {role}. You?|{role} today. Might try {game}.').replace('{role}',r.role.toLowerCase()):makeAnswer(r,'what are you doing')+phrase('busy',' You?| What about you?| How about you?')
 }else{
 for(var i=0;i<topics.length;i++)if(topics[i][0].test(t)){msg=phrase('t'+i,topics[i][1]);break}
 if(!msg&&friendBias(p,r)){
 if(/^(yes|yeah|yep|sure|ok|okay|good|fine|nice|great|cool|same|not bad|im good|sounds good)\b/.test(t))msg=phrase('yes','Nice!|Sounds good.|Good stuff!')
 if(/^(no|nah|nope|not really)\b/.test(t))msg=phrase('no','Fair enough.|Maybe next time.|No worries.')
 if(/^(why|how come|tell me more|and you|wbu|what about you)\b/.test(t))msg=phrase('more','I like a change from training. Maybe {game}.|Saving up for gear mostly.|I like seeing the levels go up.')
 }
 if(!msg&&raw.indexOf(r.name)>=0)msg=phrase('name','You called?|Yep? Ask me about skills or prices.|What is up?')
 }
 if(msg)conversations[nick(p)]={name:r.name,at:GW.getTicks()}
 return msg
}


var club=[],titles={pits:'Fight Pits',duels:'Duel Arena',trawl:'Fishing Trawler',vets:'Veteran Pest Control'},limits={pits:24,duels:20,trawl:16,vets:50}
var codes={fightpits:'pits',pits:'pits',duelarena:'duels',duels:'duels',trawler:'trawl',trawl:'trawl',veteran:'vets',vets:'vets'}
var Act=J('core.game.activity.ActivityManager'),Duel=J('content.minigame.duel.DuelSession'),PC=J('content.minigame.pestcontrol.PestControlSession'),PT2=J('core.game.node.entity.player.link.prayer.PrayerType'),RM2=J('core.game.world.map.RegionManager')
var Pits=J('content.region.karamja.tzhaar.handlers.TzhaarFightPitsPlugin'),Gate=J('core.game.system.command.sets.LocalGate'),empty=Java.to([],'java.lang.Object[]'),now2=0,errors2={},matches=[],arenaGate=null,oldGate=null
function pfField(n){var f=Pits.class.getDeclaredField(n);f.setAccessible(true);return f}
var warF=pfField('WAR_PLAYERS'),lobbyF=pfField('LOBBY_PLAYERS'),minsF=pfField('minutes')
function err2(k,e){if(!errors2[k]||now2-errors2[k]>90){log('V2 '+k+' '+e+' '+e.stack);errors2[k]=now2}}
function tally(k,n){var t=last.tally;t[k]=(t[k]||0)+(n===undefined?1:n)}
function stat(k){return last.tally[k]||0}
function members(k){return club.filter(function(v){return v.kind===k&&activeWorker(v)})}
function describe(say){
 if(last.lw5)say("V3-V5: "+visitors5.length+" active, "+last.lw5.wars+" wars. Use ::league and ::gamebots activities.")
 say('Pits '+members('pits').length+', duels '+members('duels').length+', trawler '+members('trawl').length+', veteran '+members('vets').length)
 say('Crew supplies '+stat('provisions')+' gp, '+stat('dockGE')+' units from GE. Pits food eaten '+stat('food'))
 say('Pits wins '+stat('pitwins')+', duel wins '+stat('duelwins')+', timeouts '+stat('timeouts'))
 say('Trips '+stat('boats')+', sunk '+stat('sunk')+', patches '+stat('holes')+', nets '+stat('nets')+', bails '+stat('bails'))
 say('PC bot finishes W/L: N '+stat('nwin')+'/'+stat('nloss')+' I '+stat('iwin')+'/'+stat('iloss')+' V '+stat('vwin')+'/'+stat('vloss'))
 say('Rewarded PC bots '+stat('rewarded')+', duel guests '+stat('guestduels')+', trawler loot rolls '+stat('fishrolls'))
 say('PC targets: portals '+stat('portals')+', spinners '+stat('spinners')+', gates '+stat('gates')+', assists '+stat('assists'))
}
function sportCmd(mode,args,say,p){
 if(mode==='challenge'){challenge2(p,say);return true}
 if(order5(mode,args,say))return true
 var k=codes[mode]
 if(typeof k==='string'){
 var v=String(args[2]||'')
 if(!v){say(titles[k]+': '+members(k).length+' online. Target '+last.settings[k]+'. Use a count or off.');return true}
 var n=v==='off'?0:+v
 if((v!=='off'&&!/^\d+$/.test(v))||n>limits[k]||(n>0&&n<({duels:2,pits:2,trawl:3,vets:5})[k])||k==='duels'&&n%2){say('Use off or '+({pits:'2-24',duels:'2-20 (even)',trawl:'3-16',vets:'5-50'})[k]);return true}
 requests[k]=n;say(titles[k]+' target '+n+' queued. Active rounds finish first.');return true
 }
 if(mode==='stats'){
 describe(say)
 var term=Array.prototype.slice.call(Java.from(args),2).join(' ').toLowerCase()
 if(term){var found=Object.keys(last.sport).map(function(id){return last.sport[id]}).filter(function(w){return w.name.toLowerCase().indexOf(term)>=0})
 found.slice(0,4).forEach(function(w){say(w.name+' '+titles[w.kind]+': '+w.wins+' W / '+w.loss+' L, '+w.work+' actions, '+w.cash+' gp')})
 if(!found.length)say('No V2 profile by that name.')}
 return true
 }
 if(mode==='help'){say('fightpits 12 | duelarena 10 | trawler 10 | veteran 25');say('Use off in place of a count. stats [name] | challenge | roster | auto | both | castlewars');return true}
 if(mode==='roster'){var page=max(0,min(9,floor(Number(args[2])||1)-1));Object.keys(titles).forEach(function(id){say(titles[id]+': '+members(id).slice(page*5,page*5+5).map(function(v){return v.w.name}).join(', '))});return true}
 if(mode==='status')describe(say)
 return false
}
function benchTalk(r,t,phrase){
 if(r.index===-5)return chat5(r,t,phrase)
 var v=r.index===-4?club.filter(function(z){return z.b===r.b})[0]:null
 if(r.index===-3&&r.w.game>0&&/\b(role|job|doing|wyd)\b/.test(t)){var nativeRole=pcWatch['p'+r.b.getUid()];if(nativeRole)return phrase('pcrole','Right now I am |My job is |This round I am ')+pcRole(nativeRole.i)+'.'}
 if(v&&/\b(record|wins?|losses|score|stats|won)\b/.test(t))return phrase('record','So far |My record is |I have ')+v.w.wins+' wins and '+v.w.loss+' losses.'
 if(v&&/\b(wyd|doing|job|role|play|plan|busy|goal|team)\b/.test(t))return phrase('role','My role is |Currently |Today I am ')+v.duty+' at '+titles[v.kind]+'.'
 if(/\b(fight pits|fightpits|pits|tokkul)\b/.test(t))return phrase('pits','Last one standing wins. Watch your prayer.|Who is champion now?|Save some food for the last fight.')
 if(/\b(duel|duels|dueling|duelling|stake|duel arena)\b/.test(t))return phrase('duel','Friendly duels only for me.|I like a close matchup.|Check the rules before you accept.')
 if(/\b(trawler|murphy|bail|leaks|swamp paste)\b/.test(t))return phrase('boat','Bring swamp paste and a bailing bucket.|I always pack spare rope.|Patch the leaks first, then bail!')
 if(/\b(veteran|spinners?|void knight|portals?)\b/.test(t))return phrase('pc2','Stop the spinners healing portals!|Watch the knight while we push.|Wait for the shields to drop.')
 return ''
}
function equip2(b,slot,id,n){b.getEquipment().replace(new Item(id,n||1),slot)}
function dress(v){
 var b=v.b,s=b.getSkills(),type=v.type,lv=v.kind==='vets'?99:76+v.w.seed%24
 for(var i=0;i<7;i++){s.setStaticLevel(i,lv);s.setLevel(i,lv)}
 s.setLifepoints(lv);s.updateCombatLevel();b.getEquipment().clear()
 if(v.kind!=='trawl'){
 equip2(b,4,choose([[1127,3140,4720],[2503,2501,10370],[4091,4101,4111]][type]))
 equip2(b,7,[1079,2497,4093][type]);equip2(b,2,1704);equip2(b,10,[4131,2577,4097][type])
 equip2(b,3,[choose([4151,4587,1305]),861,1387][type])
 if(type===1)equip2(b,13,892,1500)
 if(type===2){var book=J('core.game.node.entity.player.link.SpellBookManager$SpellBook').MODERN;b.getSpellBookManager().setSpellBook(book);b.getProperties().setAutocastSpell(book.getSpell(38))
 ;[556,560,562,565,558,554].forEach(function(id){supply(v,id,1000)})}
 }else{equip2(b,4,1133);equip2(b,7,1095);equip2(b,10,1061)}
 b.getEquipment().refresh();b.getAppearance().sync()
}
function supply(v,id,n){
 var bag=v.b.getInventory(),q=n-bag.getAmount(id)
 if(q>0)bag.add(new Item(id,q),false)
}
function spawn2(k,i){
 var key=k+i,w=last.sport[key],xy={pits:[2399,5177],duels:[3364+i%5,3275+floor(i/5)],trawl:[2670+i%5,3172+floor(i/5)],vets:[2638,2653]}[k]
 var b=new AI(new L(xy[0],xy[1],0))
 if(!w){var name=String(b.getUsername()).slice(0,12);w=last.sport[key]={name:name,kind:k,wins:0,loss:0,work:0,cash:35000,seed:hash(name)}}
 var v={b:b,w:w,kind:k,i:i,key:key,delay:now2+4,type:k==='vets'?1:i%3,duty:k==='trawl'?['patching leaks','bailing','checking nets','helping the crew'][i%4]:k==='vets'?pcRole(i):['melee','ranged','magic'][i%3]}
 club.push(v);nameField.set(b,new java.lang.String(w.name));dress(v)
}
function retire2(v){if(activeWorker(v))AI.deregister(v.b.getUid());club.splice(club.indexOf(v),1)}
function allowed2(k){return last.settings[k]}
function manage2(){
 var added=0
 Object.keys(titles).forEach(function(k){
 var a=members(k),count=allowed2(k)
 for(var i=0;i<count&&added<3;i++)if(!a.some(function(v){return v.i===i})){added++;spawn2(k,i)}
 })
}
function result2(v,won){v.w[won?'wins':'loss']++;v.w.last=won?'win':'loss'}
function travel2(v,l){
 var b=v.b
 if(b.getWalkingQueue().hasPath()||distanceLoc(b.getLocation(),l)===0)return
 var way=PF.find(b.getLocation(),l),q=way.getPoints().peekLast()
 if(q&&Math.abs(q.getX()-l.getX())<2&&Math.abs(q.getY()-l.getY())<2)way.walk(b)
}
function distanceLoc(a,b){return a.getZ()!==b.getZ()?999:max(Math.abs(a.getX()-b.getX()),Math.abs(a.getY()-b.getY()))}
function relax(v){
 var b=v.b,cp=b.getProperties().getCombatPulse()
 if(cp.isAttacking())cp.stop()
 b.getPrayer().reset();b.getWalkingQueue().reset();b.getSkills().setLifepoints(b.getSkills().getMaximumLifepoints());b.getInterfaceManager().close()
}
function sportTick(){
 if(!last||!last.sport||err)return
 if(now2%40===0)club=club.filter(function(v){if(activeWorker(v))return true;boxing.remove(v.b);return false})
 now2++
 if(now2<25)return
 if(now2%4===1)try{manage2()}catch(e){err2('spawn',e)}
 try{arenaTick()}catch(e){err2('arena',e)}
 if(now2%3===0)try{trawlTick()}catch(e){err2('boat',e)}
 if(now2%4===0)try{pestTick()}catch(e){err2('pest',e)}
}
var SportsPulse=Java.extend(Pulse,{pulse:function(){try{sportTick()}catch(e){err2('loop',e)}return false}})
GW.getPulser().submit(new SportsPulse(1))


var lastWar=0,boxing=new java.util.IdentityHashMap(),lastDuel=0
function permit2(x,y){
 if(pvp5(x,y))return 2
 var v=boxing.get(x)||boxing.get(y)
 if(!v||x===y||!x.isActive()||!y.isActive())return 0
 var other=x===v.b?y:x
 if(v.kind==='duels'){
 var m=v.match
 if(!m||m.player&&(!m.rz||m.knockout||!m.player.getZoneMonitor().getZones().contains(m.rz))||m.d.getFightState()!==1||other!==m.d.getOpposite(v.b)||x.getExtension(Duel.class)!==m.d||y.getExtension(Duel.class)!==m.d)return 0
 if(!duelFloor(x)||!duelFloor(y))return 0
 return 2
 }
 var war=warF.get(null)
 if(v.kind==='pits'&&war.size()>1&&minsF.getInt(null)>=4&&war.contains(x)&&war.contains(y)&&inPit(x)&&inPit(y))return 2
 return 0
}
function duelFloor(b){var l=b.getLocation();return l.getZ()===0&&l.getX()>=3325&&l.getX()<=3396&&l.getY()>=3201&&l.getY()<=3280}
function inPit(b){var l=b.getLocation();return l.getZ()===0&&l.getX()>=2368&&l.getX()<=2420&&l.getY()>=5120&&l.getY()<=5168}
function gate2(){
 if(Gate.rule===arenaGate&&arenaGate)return
 var parent=Gate.rule
 Gate.rule=function(x,y){
 var answer=parent?parent.applyAsInt(x,y):0
 if(answer)return answer
 try{return permit2(x,y)}catch(e){err2('pair',e);return 0}
 }
 arenaGate=Gate.rule
}
function faceOff(v,enemy,pits){
 var b=v.b,cp=b.getProperties().getCombatPulse(),s=b.getSkills(),hp=s.getLifepoints(),foe=boxing.get(enemy),item=enemy.getEquipment().get(3),style=foe?foe.type:item&&[861,859,9185].indexOf(item.getId())>=0?1:0
 if(hp<=0||enemy.getSkills().getLifepoints()<=0||!permit2(b,enemy))return
 if(pits&&hp<42&&now2>=(v.ate||0)&&b.getInventory().remove(new Item(379,1))){
 s.heal(12);b.animate(new Anim(829));v.ate=now2+6;v.w.work++;tally('food')
 if(v.type!==0&&distance(b,enemy)<=2){cp.stop();travel2(v,new L(2382+floor(Math.random()*20),5137+floor(Math.random()*23),0));return}
 }
 if(pits&&v.cover!==style&&now2>=(v.pray||0)){
 b.getPrayer().reset();b.getPrayer().toggle([PT2.PROTECT_FROM_MELEE,PT2.PROTECT_FROM_MISSILES,PT2.PROTECT_FROM_MAGIC][style]);v.cover=style;v.pray=now2+10;tally('prayer')
 }
 if(!cp.isAttacking()||cp.getVictim()!==enemy){b.attack(enemy);v.w.work++}
}
function pitTick(){
 var war=warF.get(null),lobby=lobbyF.get(null),n=war.size(),plug=Act.getActivity('fight pits')
 if(!plug)return
 var line=Java.from(war.toArray())
 members('pits').forEach(function(v){
 var b=v.b
 for(var z=0;z<10&&lobby.contains(b)&&(war.contains(b)||lobby.indexOf(b)!==lobby.lastIndexOf(b));z++)lobby.remove(b)
 if(v.delay>now2)return
 boxing.put(b,v)
 if(war.contains(b)){
 if(n===1&&lastWar>1){result2(v,true);tally('pitwins');v.live=false;relax(v);supply(v,379,4)}
 if(n===1&&v.i>=allowed2('pits')){plug.leave(b,false);boxing.remove(b);retire2(v);return}
 if(n<2)return
 v.live=true
 if(b.getSkills().getLifepoints()<=1&&war.size()>1){if(!v.critical)v.critical=now2;else if(now2-v.critical>8){plug.death(b,v.target||b);v.critical=0;tally("yielded");return}}else v.critical=0
 if(minsF.getInt(null)<4||now2%3!==v.i%3)return
 var enemies=line.filter(function(z){return z!==b&&z.isActive()&&inPit(z)&&z.getSkills().getLifepoints()>0})
 var old=v.target
 if(old&&enemies.indexOf(old)>=0&&now2<v.stick){faceOff(v,old,true);return}
 var best=999,foe
 enemies.forEach(function(z){var score=distance(b,z)+z.getSkills().getLifepoints()*0.09+Math.random()*4-(nick(z)===v.w.rival?6:0)
 if(score<best){best=score;foe=z}})
 if(foe){v.target=foe;v.stick=now2+24;faceOff(v,foe,true)}
 }else{
 if(v.live){result2(v,false);if(v.target)v.w.rival=nick(v.target);v.target=null;v.live=false;v.joined=0;v.critical=0;v.cover=-1;relax(v);supply(v,379,4);b.teleport(new L(2399,5175,0));v.delay=now2+12;return}
 if(v.i>=allowed2('pits')){lobby.remove(b);boxing.remove(b);retire2(v);return}
 if(!lobby.contains(b)&&!v.joined){supply(v,379,4);plug.start(b,false,empty);v.joined=now2}
 else if(!lobby.contains(b)&&now2-v.joined>10){if(b.getLocation().getY()!==5175)b.teleport(new L(2399,5175,0));b.setAttribute("fight_pits",java.lang.Boolean.TRUE);plug.enter(b);v.joined=now2}
 }
 })
 lastWar=n
}
function victory2(v){var ui=v.b.getInterfaceManager().getOpened();return !!ui&&ui.getId()===633}
function finish2(m,win){
 if(win){result2(win,true);var lose=win===m.a?m.b:m.a;result2(lose,false);lose.w.rival=win.w.name;tally('duelwins')}
 else tally('timeouts')
 ;[m.a,m.b].forEach(function(v){
 v.match=null;v.delay=now2+15+floor(Math.random()*40)
 if(activeWorker(v)){relax(v);v.b.removeExtension(Duel.class);v.b.teleport(new L(3364+v.i%5,3275+floor(v.i/5),0))}
 })
 matches.splice(matches.indexOf(m),1)
}
function duelTick(){
 matches.slice().forEach(function(m){
 if(m.player){guestTick(m);return}
 var d=m.d,a=m.a,b=m.b,t=now2-m.at
 if(!activeWorker(a)||!activeWorker(b)){d.end();finish2(m,null);return}
 if(t===3||t===7||t===11||t===15)d.requestAccept(t===3||t===11?a.b:b.b,null)
 if(t<18)return
 if(victory2(a)||victory2(b)){finish2(m,victory2(a)?a:b);return}
 if(d.getFightState()===1&&t%3===0){faceOff(a,b.b,false);faceOff(b,a.b,false)}
 if(t>420||t>35&&d.getAcceptState()<8||t>35&&d.getFightState()===2){d.end();finish2(m,null)}
 })
 if(now2%5)return
 var avail=[]
 members('duels').forEach(function(v){
 if(v.match)return
 if(v.i>=allowed2('duels')){boxing.remove(v.b);retire2(v);return}
 if(v.delay<=now2&&!v.b.getExtension(Duel.class)){boxing.put(v.b,v);avail.push(v)}
 })
 offerNearby(avail)
 if(avail.length<2)return
 var a=avail.shift(),style=a.w.seed%5
 function priority(b){return (style===1?Math.abs(a.w.seed%24-b.w.seed%24):style===2&&a.type===b.type?-8:0)+(a.w.rival===b.w.name?-15:0)+((b.w.seed+floor(now2/70))%11)}
 avail.sort(function(x,y){return priority(x)-priority(y)})
 var b=avail[0],d=new Duel(a.b,b.b,false)
 a.b.addExtension(Duel.class,d);b.b.addExtension(Duel.class,d)
 a.match=b.match={a:a,b:b,d:d,at:now2};matches.push(a.match);d.openRules()
}
function arenaTick(){gate2();pitTick();duelTick()}


var waitingFor=null,inviteAt=0
function challenge2(p,say){
 if(!duelFloor(p)||p.inCombat()||p.getExtension(Duel.class)||p.getInterfaceManager().isOpened()||p.getSkills().getLifepoints()<1||p.isTeleporting()){say('Come to the Duel Arena lobby, close interfaces and leave combat first.');return}
 if(!allowed2('duels')){say('Enable duelarena bots first.');return}
 waitingFor={p:p,until:now2+160};say('Waiting for a nearby friendly opponent. Stay by the bots. No stakes.')
}
function offer2(v,p){
 var b=v.b,d=new Duel(b,p,false)
 b.addExtension(Duel.class,d);p.addExtension(Duel.class,d)
 v.match={a:v,b:{b:p},d:d,at:now2,player:p}
 matches.push(v.match);d.openRules()
}
function guestTick(m){
 var d=m.d,p=m.player,v=m.a,b=v.b,t=now2-m.at
 if(d.getFightState()===1&&p.isActive()&&p.getExtension(Duel.class)===d&&b.getExtension(Duel.class)===d){
 guestGuard(m)
 if(m.knockout){if(t%5===0&&duelFloor(p))p.teleport(new L(3365,3276,0));return}
 if(t%3===0)faceOff(v,p,false)
 return
 }
 if(d.getFightState()===2||p.getExtension(Duel.class)!==d||b.getExtension(Duel.class)!==d||!p.isActive()){
 freeGuard(m)
 if(m.knockout||victory2(v)||victory2(m.b)){result2(v,m.knockout||victory2(v));tally('guestduels')}
 if(b.getExtension(Duel.class)===d&&d.getFightState()!==2)Duel.decline(b)
 v.match=null;v.delay=now2+30;matches.splice(matches.indexOf(m),1)
 if(activeWorker(v)){relax(v);b.teleport(new L(3364+v.i%5,3275+floor(v.i/5),0))}
 return
 }
 if(d.getAcceptState()>=7)return
 if(t>150||d.getRuleSize()>0){p.getPacketDispatch().sendMessage('This bot accepts standard friendly rules only.');Duel.decline(b);return}
 if(t%6===0&&(d.getAcceptState()===1||d.getAcceptState()===5)&&p.getAttribute('duel:accepted'))d.requestAccept(b,null)
}
function offerNearby(avail){
 if(waitingFor){
 var p=waitingFor.p
 if(now2>waitingFor.until||!p.isActive()||!duelFloor(p)||p.getExtension(Duel.class)||p.inCombat()||p.isTeleporting()||p.getInterfaceManager().isOpened()){waitingFor=null;return}
 for(var i=0;i<avail.length;i++)if(distance(avail[i].b,p)<=9){var v=avail.splice(i,1)[0];waitingFor=null;offer2(v,p);return}
 }
 if(!avail.length||last.settings.chat<2||now2<inviteAt||waitingFor)return
 inviteAt=now2+150
 var it=Repo.getPlayers().iterator()
 while(it.hasNext()){
 var pl=it.next()
 if(!pl||pl.isArtificial()||!pl.isActive()||!pl.isAdmin()||pl.inCombat()||pl.getExtension(Duel.class)||distance(avail[0].b,pl)>8)continue
 sendLine(avail[0],choose(['Fancy a friendly? Try ::gamebots challenge','No stakes, just a friendly? ::gamebots challenge','Up for a duel? ::gamebots challenge']));inviteAt=now2+800;return
 }
}

function guestGuard(m){
 var p=m.player,Z='core.game.world.map.zone.',dest=new L(3365,3276,0)
 if(!m.rz){
 var Safe=Java.extend(J(Z+'MapZone'),{startDeath:function(b,k){
 if(b!==p||!m.rz||!duelFloor(b)||b.getExtension(Duel.class)!==m.d)return true
 b.getSkills().setLifepoints(b.getSkills().getMaximumLifepoints())
 b.getImpactHandler().setDisabledTicks(12)
 b.getProperties().getCombatPulse().stop()
 m.a.b.getProperties().getCombatPulse().stop()
 b.setAttribute('duel:forfeit',java.lang.Boolean.TRUE)
 m.knockout=true;b.teleport(dest)
 return false
 }})
 var zone=new Safe('FriendlyBotDuel',true,Java.to([],Z+'ZoneRestriction[]'))
 zone.setZoneType(J(Z+'ZoneType').SAFE.getId())
 m.rz=new (J(Z+'RegionZone'))(zone,new (J(Z+'ZoneBorders'))(3325,3201,3396,3280))
 }
 if(!p.getZoneMonitor().getZones().contains(m.rz))p.getZoneMonitor().getZones().add(0,m.rz)
}
function freeGuard(m){
 if(m.rz){m.player.getZoneMonitor().getZones().remove(m.rz);m.rz=null}
}

var seaCart=[[1941,60,20],[954,6,45],[583,1,20]]
function buyBoat(v){
 if(!v.w.delivery){v.shopping=true;return false}
 var bag=v.b.getInventory()
 seaCart.forEach(function(x){supply(v,x[0],x[1])})
 if(!seaCart.every(function(x){return bag.getAmount(x[0])>=x[1]}))return false
 v.w.delivery=false;v.shopping=false
 v.b.getSkills().setStaticLevel(10,75);v.b.getSkills().setLevel(10,75)
 return true
}
function dockOrders(){
 club.forEach(function(v){
 if(!v.shopping||v.kind!=='trawl'||v.w.delivery||!activeWorker(v)||S.sport[v.key]!==v.w||v.i>=S.settings.trawl)return
 var bag=v.b.getInventory(),bill=0
 var cart=seaCart.map(function(x){
 var id=x[0],n=max(0,x[1]-bag.getAmount(id)),p=price(id)
 var q=S.settings.demand?min(n,stock(id),max(0,floor(stock(id)*0.25))):0
 bill+=q*p.p+(n-q)*x[2];return [id,q,q*p.p]
 })
 if(v.w.cash<bill){v.w.cash+=2000;v.shopping=false;v.delay=now2+300;v.duty='earning supply money';return}
 cart.forEach(function(x){
 var id=x[0],q=x[1],paid=x[2]
 if(!q)return
 put(id,stock(id)-q);S.gp+=paid;commission(id,q,paid);price(id).buy+=q
 S.ledger.sold+=q;S.ledger.received+=paid
 S.tally.dockGE=(S.tally.dockGE||0)+q
 })
 v.w.cash-=bill;v.w.delivery=true
 S.tally.provisions=(S.tally.provisions||0)+bill
 })
}

var Tloot=J('content.minigame.fishingtrawler.TrawlerLoot'),boats2=[]
function endBoat(v){
 var b=v.b,g=v.trip,ok=!g.getBoatSank()&&g.getTimeLeft()<=0

 if(v.cap)tally(ok?'boats':'sunk')
 result2(v,ok)
 if(ok){
 var rolls=Number(b.getAttribute('/save:ft-rolls')||0)
 if(rolls>0){b.removeAttribute('ft-rolls');Tloot.addLootAndMessage(b,75,rolls,false);tally('fishrolls',rolls)}
 }else{b.getAppearance().setDefaultAnimations();b.getAppearance().sync();b.getLocks().unlockTeleport();b.removeAttribute('ft-session')}
 v.trip=null;v.cap=false;v.waiting=false;v.delay=now2+28;v.b.getInterfaceManager().close();b.teleport(new L(2666,3162,0))
}
function trawlTick(){
 var fleets=[],act=Act.getActivity('fishing trawler')
 if(!act)return
 members('trawl').forEach(function(v){
 var b=v.b,g=b.getAttribute('ft-session')
 if(v.delay>now2)return
 if(v.trip&&!v.trip.isActive()){
 if(v.trip.getBoatSank()&&!v.sinking){v.sinking=now2+24;return}
 if(v.sinking&&v.sinking>now2)return
 v.sinking=0;endBoat(v);return
 }
 if(g&&g.isActive()){
 var f=fleets.filter(function(w){return w.g===g})[0]
 if(!f){f={g:g,list:[]};fleets.push(f)}
 if(!v.trip){v.cap=!f.list.length;v.trip=g;v.waiting=false}
 f.list.push(v);return
 }
 if(v.i>=allowed2('trawl')){act.removePlayer(b);retire2(v);return}
 if(!v.waiting&&buyBoat(v)){
 b.teleport(new L(2670+v.i%5,3172+floor(v.i/5),0));act.addPlayer(b);v.waiting=now2
 }else if(v.waiting&&now2-v.waiting>250){act.removePlayer(b);v.waiting=false}
 })
 fleets.forEach(function(f){
 var g=f.g,base=g.getBase(),list=f.list,leaks=[],net=g.getNetRipped(),claimed=false
 if(g.getLeakingHoles()>0)for(var x=29;x<=36;x++)for(var r=23;r<=26;r+=3){
 var o=RM2.getObject(base.transform(x,r,0))
 if(o&&o.getId()===2167)leaks.push(o)
 }
 list.sort(function(a,b){return (a.i%4)-(b.i%4)})
 list.forEach(function(v){
 var b=v.b,bag=b.getInventory(),role=v.i%4
 if(v.act>now2||!g.isActive())return
 if(net&&!claimed&&bag.getAmount(954)>0&&(role===2||!list.some(function(z){return z.i%4===2&&z.b.getInventory().getAmount(954)>0}))){
 claimed=true;v.duty='repairing the net'
 var aft=base.transform(29,25,0)
 if(distanceLoc(b.getLocation(),aft)>1){travel2(v,aft);return}
 g.repairNet(b);if(!g.getNetRipped()){b.animate(new Anim(827));tally('nets');v.w.work++;v.act=now2+6}
 return
 }
 if(g.getWaterAmount()>0&&(role===1||!leaks.length||g.getWaterAmount()>120)&&bag.getAmount(583)){
 v.duty='bailing';b.animate(new Anim(4471));g.setWaterAmount(max(0,g.getWaterAmount()-20));tally('bails');v.w.work++;v.act=now2+6;return
 }
 if(leaks.length&&bag.getAmount(1941)>0){
 v.duty='patching leaks'
 leaks.sort(function(y,z){return distanceLoc(b.getLocation(),y.getLocation())-distanceLoc(b.getLocation(),z.getLocation())})
 var obj=leaks.shift(),l=obj.getLocation()
 if(distanceLoc(b.getLocation(),l)>1){travel2(v,l.transform(0,l.getY()-base.getY()===23?1:-1,0));return}
 if(RM2.getObject(l)&&RM2.getObject(l).getId()===2167){
 var old=g.getLeakingHoles();g.repairHole(b,obj)
 if(g.getLeakingHoles()<old){b.animate(new Anim(827));tally('holes');v.w.work++;v.act=now2+6}
 }
 return
 }
 if(now2%30===0)travel2(v,base.transform(v.i%4===2?29:30+v.i%7,24+v.i%2,0))
 })
 })
}


var PCObjects=J('content.minigame.pestcontrol.PCObjectHandler'),pcObj=new PCObjects(),pcWatch={},pcCycle=0
function pcRole(i){return ['guarding the knight','hunting spinners','guarding gates','supporting teammates','attacking portals','attacking portals','attacking portals','attacking portals'][i%8]}
function alive2(e){return e&&e.isActive()&&e.getSkills().getLifepoints()>0}
function fightPC(v,group){
 var s=group.s,b=v.b,loc=b.getLocation(),base=group.base,knight=s.getSquire()
 if(!alive2(b)||!alive2(knight)||distanceLoc(loc,base)>64)return
 var cp=b.getProperties().getCombatPulse(),role=v.i%8,portal=group.targets.length?group.targets[0]:null
 var danger=group.threat,foe=null,kind='',spin=null,near=null,dist=100
 group.enemies.forEach(function(n){
 var d=distance(b,n)
 if(d<dist){dist=d;near=n}
 if(n.getId()>=3747&&n.getId()<=3751||String(n.getClass().getSimpleName()).indexOf('Spinner')>=0){
 if(!spin||d<distance(b,spin))spin=n
 }
 })
 var guard=role===0||role===2||role===3&&danger
 if(role===1&&spin||spin&&distance(b,spin)<7&&role===3){foe=spin;kind='spinners'}
 else if(guard&&danger){foe=danger;kind=role===3?'assists':'defences'}
 else if(!guard&&portal){foe=portal;kind='portals'}
 else if(near&&dist<9){foe=near;kind=role===2?'gatefights':'assists'}
 if(!foe){
 if(!cp.isAttacking()){
 var dest=role===2?base.transform(32,27,0):base.transform(30+v.i%6,30+v.i%5,0)
 if(distanceLoc(loc,dest)>4)travel2(v,dest)
 }
 return
 }
 if(kind==='portals'){
 var x=loc.getX()-base.getX(),y=loc.getY()-base.getY(),tx=foe.getLocation().getX()-base.getX()
 if(x>=20&&x<=45&&y>=26&&y<=43){
 var gate=tx<10?[19,32,20,32,17,32]:tx>50?[46,32,45,32,48,32]:[32,25,32,26,32,23]
 var gl=base.transform(gate[0],gate[1],0),o=RM2.getObject(gl)
 if(o&&[14233,14235].indexOf(o.getId())>=0&&s.getBarricades().contains(o)){
 if(distanceLoc(loc,gl)<=1){pcObj.handle(b,o,'open');tally('gates')}
 else if(!cp.isAttacking())travel2(v,base.transform(gate[2],gate[3],0))
 return
 }
 }
 }
 if(!cp.isAttacking()||cp.getVictim()!==foe){b.attack(foe);tally(kind);if(v.w)v.w.work++}
}
function pestTick(){
 var groups=[],act=Act.getActivity('pest control veteran')
 if(!act)return
 pcCycle++
 var set=members('vets')
 set.forEach(function(v){
 var b=v.b,s=b.getExtension(PC.class)
 if(s&&v.prev===s&&(!s.getRegion().isActive()||distanceLoc(b.getLocation(),s.getRegion().getBaseLocation())>64&&s.getTicks()>12)){b.removeExtension(PC.class);b.removeAttribute("pc_zeal");b.getInterfaceManager().closeOverlay();v.delay=now2+12;tally("reboard");return}
 if(s||v.delay>now2)return
 if(v.i>=allowed2('vets')){act.getWaitingPlayers().remove(b);retire2(v);return}
 if(!act.getWaitingPlayers().contains(b)&&!s){
 if(v.pc){v.delay=now2+15;v.pc=false;return}
 if(act.start(b,false,empty)){b.teleport(new L(2633+v.i%3,2650+v.i%4,0));v.delay=now2+10}
 }
 })
 var it=Repo.getPlayers().iterator(),index=0
 while(it.hasNext()){
 var pl=it.next()
 if(!pl||!pl.isActive()||!(pl instanceof PC1||pl instanceof PC2))continue
 var k='p'+pl.getUid(),r=pcWatch[k]
 if(!r||r.b!==pl){
 r=pcWatch[k]={b:pl,i:index,kind:pl instanceof PC1?'n':'i'}
 pl.setAttribute('pc_role',index%8===0||index%8===2?'defend_squire':'attack_portals')
 }
 set.push(r);index++
 }
 set.forEach(function(v){
 var b=v.b,s=b.getExtension(PC.class),code=v.kind==='vets'?'v':v.kind
 if(v.prev&&v.prev!==s){
 var earned=b.getSavedData().getActivityData().getPestPoints()>v.pcPoints
 if(earned)tally("rewarded")
 var won=earned||v.evidence.some(function(z){return z.b.getSavedData().getActivityData().getPestPoints()>z.pts})
 if(v.w)result2(v,won)
 tally(code+(won?'win':'loss'));v.prev=null;v.won=false
 }
 if(!s||!s.getSquire()||!s.getRegion().isActive())return
 v.pc=true;var entered=v.prev!==s;v.prev=s
 var team=groups.filter(function(g){return g.s===s})[0]
 if(!team){
 var base=s.getRegion().getBaseLocation(),enemies=[],threat=null,knight=s.getSquire(),arr=Java.from(s.getRegion().getPlanes()[0].getNpcs().toArray())
 arr.forEach(function(n){
 if(!n||n===knight||!alive2(n)||n.getId()<3727||n.getId()>3780)return
 enemies.push(n)
 if(distance(n,knight)<7&&(!threat||distance(n,knight)<distance(threat,knight)))threat=n
 })
 var targets=Java.from(s.getAportals().toArray()).filter(alive2)
 team={s:s,evidence:[],base:base,targets:targets,enemies:enemies,threat:threat};groups.push(team)
 }
 if(entered){v.pcPoints=b.getSavedData().getActivityData().getPestPoints();v.evidence=team.evidence;v.evidence.push({b:b,pts:v.pcPoints})}else if(!team.evidence.length)team.evidence=v.evidence
 if(v.i%2===pcCycle%2)fightPC(v,team)
 })
}



var ports5={
blast:['Blast Furnace',1943,4961,'bf blastfurnace'],
guild:['Warriors Guild',2879,3546,'wg warriors warriorsguild warrior'],
brim:['Brimhaven Agility Arena',2809,3190,'aa brimhaven brimhavenarena agilityarena'],
vines:['Vinesweeper',1631,4704,'vine vinesweeper vs'],
puro:['Puro-Puro',2591,4318,'puropuro implings'],
pyramid:['Agility Pyramid',3345,2827,'ap agilitypyramid'],
barrows:['Barrows',3565,3289,'barrow'],
plunder:['Pyramid Plunder',3288,2801,'pp pyramidplunder'],
mta:['Mage Training Arena',3363,3304,'magetraining magetrainingarena'],
garden:['Sorceress Garden',3321,3140,'sg sorceress sorceressgarden sorceresssgarden'],
clues:['Treasure Trails bank',3184,3436,'tt cluescroll treasuretrails trails'],
caves:['Fight Caves',2443,5169,'fc fightcave fightcaves jad'],
clanwars:['Clan Wars',3271,3682,'clw clans clanwar'],
castlewars:['Castle Wars',2442,3090,'cw cwars castlewar'],
pest:['Pest Control',2656,2655,'pc pestcontrol void'],
novice:['Novice boat',2657,2641,'pcn pcnovice'],
intermediate:['Intermediate boat',2644,2645,'pci pcintermediate'],
veteran:['Veteran boat',2638,2653,'pcv pcveteran'],
pits:['Fight Pits',2399,5179,'fp fightpits'],
duel:['Duel Arena',3365,3275,'da duels duelarena'],
trawler:['Fishing Trawler',2666,3161,'ft fishingtrawler'],
magearena:['Mage Arena bank',2541,4717,'ma kolodion'],
gnomefood:['Gnome Restaurant',2447,3509,'gnomerestaurant gnomecooking',1],
champions:['Champions Challenge',3186,9758,'championschallenge'],
beacons:['All Fired Up',3221,3474,'allfiredup afu'],
falconry:['Falconry',2373,3620,'falcon'],
tears:['Tears of Guthix',3254,9517,'tog tearsofguthix',2]
}


var points5={"blast":[[1942,4960,0],[1942,4961,0],[1942,4962,0],[1943,4960,0],[1944,4960,0],[1941,4959,0],[1941,4960,0],[1941,4961,0],[1941,4962,0],[1942,4959,0],[1943,4959,0],[1944,4959,0],[1945,4959,0],[1945,4960,0],[1945,4962,0],[1945,4963,0]],"guild":[[2879,3546,0],[2878,3546,0],[2879,3545,0],[2879,3547,0],[2880,3545,0],[2880,3546,0],[2880,3547,0],[2877,3544,0],[2877,3548,0],[2879,3544,0],[2879,3548,0],[2880,3544,0],[2880,3548,0],[2881,3544,0],[2881,3545,0],[2881,3546,0],[2881,3547,0],[2881,3548,0]],"brim":[[2809,3190,0],[2809,3189,0],[2809,3191,0],[2810,3191,0],[2807,3191,0],[2807,3192,0],[2808,3192,0],[2809,3188,0],[2809,3192,0],[2810,3188,0],[2810,3192,0],[2811,3188,0],[2811,3189,0],[2808,3193,0],[2809,3187,0],[2809,3193,0],[2810,3187,0],[2810,3193,0],[2812,3188,0],[2812,3189,0],[2812,3190,0]],"vines":[[1631,4704,0],[1630,4704,0],[1630,4705,0],[1631,4705,0],[1632,4703,0],[1632,4704,0],[1631,4706,0],[1632,4702,0],[1632,4706,0],[1632,4701,0],[1627,4700,0],[1627,4707,0],[1627,4708,0],[1628,4700,0],[1628,4708,0],[1629,4700,0],[1630,4700,0],[1631,4700,0],[1632,4700,0],[1633,4700,0],[1634,4700,0],[1634,4708,0],[1635,4700,0],[1635,4707,0],[1635,4708,0]],"puro":[[2591,4318,0],[2590,4317,0],[2590,4318,0],[2590,4319,0],[2591,4317,0],[2592,4317,0],[2592,4318,0],[2589,4316,0],[2589,4317,0],[2589,4318,0],[2589,4319,0],[2589,4320,0],[2590,4316,0],[2590,4320,0],[2591,4316,0],[2592,4316,0],[2593,4316,0],[2593,4317,0],[2593,4318,0],[2593,4319,0],[2593,4320,0]],"pyramid":[[3345,2827,0],[3344,2826,0],[3344,2827,0],[3344,2828,0],[3345,2826,0],[3345,2828,0],[3346,2826,0],[3346,2827,0],[3346,2828,0],[3343,2826,0],[3343,2827,0],[3343,2828,0],[3343,2829,0],[3344,2829,0],[3345,2829,0],[3346,2825,0],[3346,2829,0],[3347,2825,0],[3347,2826,0],[3347,2827,0],[3347,2828,0],[3347,2829,0]],"barrows":[[3565,3289,0],[3564,3288,0],[3564,3289,0],[3564,3290,0],[3565,3288,0],[3565,3290,0],[3566,3288,0],[3566,3289,0],[3566,3290,0],[3563,3287,0],[3563,3288,0],[3563,3289,0],[3563,3290,0],[3563,3291,0],[3564,3287,0],[3564,3291,0],[3565,3287,0],[3565,3291,0],[3566,3287,0],[3566,3291,0],[3567,3287,0],[3567,3288,0],[3567,3289,0],[3567,3290,0],[3567,3291,0]],"plunder":[[3288,2801,0],[3287,2801,0],[3287,2802,0],[3288,2802,0],[3289,2801,0],[3289,2802,0],[3286,2801,0],[3286,2802,0],[3286,2803,0],[3287,2803,0],[3288,2803,0],[3289,2803,0],[3290,2801,0],[3290,2802,0],[3290,2803,0]],"mta":[[3363,3304,0],[3362,3303,0],[3362,3304,0],[3362,3305,0],[3363,3303,0],[3363,3305,0],[3364,3303,0],[3364,3304,0],[3364,3305,0],[3361,3302,0],[3361,3303,0],[3361,3304,0],[3361,3305,0],[3361,3306,0],[3362,3302,0],[3362,3306,0],[3363,3302,0],[3363,3306,0],[3364,3302,0],[3364,3306,0],[3365,3302,0],[3365,3303,0],[3365,3304,0],[3365,3305,0],[3365,3306,0]],"garden":[[3321,3140,0],[3320,3139,0],[3320,3140,0],[3321,3139,0],[3321,3141,0],[3322,3139,0],[3322,3140,0],[3319,3138,0],[3319,3139,0],[3319,3140,0],[3320,3138,0],[3321,3138,0],[3321,3142,0],[3322,3138,0],[3323,3138,0]],"clues":[[3184,3436,0],[3183,3435,0],[3184,3435,0],[3184,3437,0],[3185,3435,0],[3185,3436,0],[3185,3437,0],[3183,3434,0],[3184,3434,0],[3184,3438,0],[3185,3434,0],[3185,3438,0],[3186,3434,0],[3186,3435,0],[3186,3436,0],[3186,3437,0],[3186,3438,0]],"caves":[[2443,5169,0],[2442,5168,0],[2442,5169,0],[2442,5170,0],[2443,5168,0],[2443,5170,0],[2444,5168,0],[2444,5169,0],[2444,5170,0],[2441,5168,0],[2441,5169,0],[2441,5170,0],[2441,5171,0],[2442,5167,0],[2442,5171,0],[2443,5167,0],[2443,5171,0],[2444,5167,0],[2444,5171,0],[2445,5167,0],[2445,5168,0],[2445,5169,0],[2445,5170,0],[2445,5171,0]],"clanwars":[[3271,3682,0],[3270,3681,0],[3270,3682,0],[3271,3681,0],[3271,3683,0],[3272,3681,0],[3272,3682,0],[3269,3680,0],[3269,3681,0],[3269,3682,0],[3270,3680,0],[3271,3680,0],[3271,3684,0],[3272,3680,0],[3273,3680,0],[3273,3681,0],[3273,3682,0]],"castlewars":[[2442,3090,0],[2441,3089,0],[2441,3090,0],[2441,3091,0],[2442,3089,0],[2442,3091,0],[2443,3089,0],[2443,3090,0],[2443,3091,0],[2440,3088,0],[2440,3089,0],[2440,3090,0],[2440,3091,0],[2440,3092,0],[2441,3088,0],[2441,3092,0],[2442,3088,0],[2442,3092,0],[2443,3088,0],[2443,3092,0],[2444,3088,0],[2444,3089,0],[2444,3090,0],[2444,3091,0],[2444,3092,0]],"pest":[[2655,2656,0],[2657,2654,0],[2654,2653,0],[2654,2654,0],[2654,2655,0],[2654,2656,0],[2654,2657,0],[2655,2657,0],[2656,2657,0],[2657,2653,0],[2657,2657,0],[2658,2654,0],[2658,2656,0],[2658,2657,0],[2653,2652,0],[2653,2653,0],[2653,2654,0],[2653,2655,0],[2653,2656,0],[2654,2652,0],[2655,2658,0],[2656,2658,0],[2657,2658,0],[2658,2658,0],[2659,2654,0],[2659,2657,0],[2659,2658,0]],"novice":[[2657,2641,0],[2657,2640,0],[2657,2642,0],[2657,2639,0],[2657,2643,0],[2654,2642,0],[2654,2643,0],[2657,2638,0],[2657,2644,0],[2653,2642,0],[2653,2643,0],[2657,2645,0],[2652,2642,0],[2652,2643,0],[2652,2644,0],[2652,2646,0],[2653,2646,0],[2654,2646,0],[2655,2646,0],[2656,2646,0],[2659,2646,0],[2660,2646,0],[2661,2646,0],[2662,2646,0]],"intermediate":[[2644,2645,0],[2644,2644,0],[2644,2646,0],[2645,2646,0],[2644,2643,0],[2644,2647,0],[2646,2646,0],[2644,2642,0],[2644,2648,0],[2646,2648,0],[2647,2646,0],[2647,2647,0],[2647,2648,0],[2644,2649,0],[2646,2649,0],[2647,2649,0],[2648,2645,0],[2648,2646,0],[2648,2647,0],[2648,2648,0],[2648,2649,0]],"veteran":[[2638,2653,0],[2638,2652,0],[2638,2654,0],[2639,2652,0],[2638,2655,0],[2640,2652,0],[2641,2652,0],[2642,2652,0],[2643,2652,0],[2644,2647,0],[2644,2648,0],[2644,2649,0],[2644,2650,0],[2644,2651,0],[2644,2652,0]],"pits":[[2399,5179,0],[2399,5178,0],[2399,5180,0],[2400,5178,0],[2400,5179,0],[2400,5180,0],[2399,5177,0],[2400,5177,0],[2401,5178,0],[2401,5179,0],[2401,5180,0],[2402,5179,0],[2402,5180,0],[2403,5180,0],[2404,5180,0]],"duel":[[3365,3275,0],[3364,3274,0],[3364,3275,0],[3364,3276,0],[3365,3274,0],[3365,3276,0],[3366,3274,0],[3366,3275,0],[3366,3276,0],[3363,3274,0],[3363,3275,0],[3363,3276,0],[3363,3277,0],[3364,3273,0],[3364,3277,0],[3365,3277,0],[3366,3273,0],[3366,3277,0],[3367,3274,0],[3367,3275,0],[3367,3276,0],[3367,3277,0]],"trawler":[[2666,3161,0],[2665,3161,0],[2666,3162,0],[2667,3161,0],[2667,3162,0],[2664,3160,0],[2664,3161,0],[2668,3161,0],[2663,3160,0],[2663,3161,0],[2663,3164,0],[2664,3164,0],[2662,3157,0],[2662,3160,0],[2662,3161,0],[2662,3164,0],[2662,3165,0],[2663,3157,0],[2666,3165,0]],"magearena":[[2541,4717,0],[2540,4716,0],[2540,4717,0],[2540,4718,0],[2541,4716,0],[2541,4718,0],[2542,4716,0],[2542,4717,0],[2542,4718,0],[2539,4715,0],[2539,4716,0],[2539,4717,0],[2539,4718,0],[2539,4719,0],[2540,4715,0],[2540,4719,0],[2541,4715,0],[2542,4715,0],[2543,4717,0],[2543,4718,0]],"gnomefood":[[2448,3509,1],[2448,3510,1],[2448,3511,1],[2449,3508,1],[2449,3509,1],[2449,3511,1],[2450,3509,1],[2450,3510,1],[2450,3511,1],[2449,3505,1],[2449,3504,1],[2441,3503,1],[2447,3503,1],[2448,3503,1],[2449,3503,1],[2450,3503,1],[2451,3503,1]],"champions":[[3186,9758,0],[3185,9757,0],[3185,9759,0],[3186,9757,0],[3186,9759,0],[3187,9758,0],[3187,9759,0],[3185,9756,0],[3185,9760,0],[3186,9756,0],[3187,9756,0],[3187,9760,0],[3188,9756,0],[3188,9757,0],[3188,9758,0],[3188,9759,0],[3188,9760,0]],"beacons":[[3221,3474,0],[3220,3473,0],[3220,3474,0],[3221,3473,0],[3221,3475,0],[3222,3473,0],[3222,3474,0],[3222,3475,0],[3220,3472,0],[3221,3472,0],[3221,3476,0],[3222,3472,0],[3222,3476,0],[3223,3472,0],[3223,3473,0],[3223,3474,0],[3223,3475,0],[3223,3476,0]],"falconry":[[2371,3622,0],[2372,3622,0],[2373,3622,0],[2370,3622,0],[2371,3623,0],[2372,3623,0],[2373,3623,0],[2374,3623,0],[2375,3623,0],[2376,3622,0],[2376,3623,0],[2369,3622,0],[2371,3624,0],[2372,3624,0],[2373,3624,0],[2374,3624,0],[2375,3624,0],[2376,3624,0],[2377,3622,0],[2377,3623,0],[2377,3624,0]],"tears":[[3251,9516,2],[3254,9517,2],[3253,9517,2],[3255,9517,2],[3256,9516,2],[3256,9517,2],[3256,9518,2],[3257,9516,2],[3257,9517,2],[3257,9518,2],[3258,9516,2],[3258,9517,2],[3258,9518,2],[3259,9516,2],[3259,9517,2],[3259,9518,2]]}
var visitors5=[],M5='content.minigame.',G5='content.global.skill.',Player5=J('core.game.node.entity.player.Player'),Object5=J('core.game.node.scenery.Scenery')
var groups5={blast:5,guild:2,brim:6,vines:4,puro:4,pyramid:4,barrows:2,plunder:3,mta:4,garden:4,clues:4,caves:1,clanwars:12}
var aliases5={},step5=0,mapped5=false,retry5={},live5={},totals5={},issued5={},staff5=0
Object.keys(ports5).forEach(function(k){
 aliases5[k]=k;ports5[k][3].split(' ').forEach(function(s){aliases5[s]=k})
 aliases5[normalize5(ports5[k][0])]=k
})
function normalize5(s){return String(s).toLowerCase().replace(/[^a-z0-9]/g,'')}
function lookup5(s){var k=aliases5[normalize5(s)];return typeof k==='string'?k:null}
function point5(k){return spot(points5[k][0])}
function direct5(b,k){
 if(!b||!b.isActive()||b.isTeleporting()||b.inCombat()||b.getExtension(Duel.class)||b.getExtension(PC.class)||b.getAttribute('ft-session')||b.getAttribute('fight_caves'))return false
 return b.getTeleporter().send(point5(k),J('core.game.node.entity.player.link.TeleportManager$TeleportType').NORMAL)
}
function install5(){
 var old=mapping.get('to')
 if(!old)return
 var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,args){
 var key=normalize5(Java.from(args).slice(1).join(' ')),k=lookup5(key)
 function say(s){if(p.isArtificial())print('PORT '+s);p.getPacketDispatch().sendMessage(s)}
 if(key==='minigames'||key==='games'){
 say('::to followed by a destination. Full names and shortcuts work.')
 say('bf  wg  brim  vines  puro  ap  barrows  pp  mta  garden  clues  caves')
 say('clanwars  cw  pc  pcn  pci  pcv  pits  duel  ft')
 say('magearena  gnomefood  champions  beacons  falconry  tears')
 return UNIT
 }
 if(!k)return old.getHandle().invoke(p,args)
 try{if(!direct5(p,k))say('Finish your current activity or movement before teleporting.')
 else say(ports5[k][0]+(k==='clanwars'?' - stay inside the hall to avoid the Wilderness.':k==='clues'?' - Varrock west bank meeting point.':'.'))}catch(e){err2('teleport',e)}
 return UNIT
 }})
 mapping.register(new (J(cmd+'Command'))('to',old.getPrivilege(),old.getUsage(),old.getDescription(),new F()));mapped5=true
}
function world5(){
 var x=S.lw5
 if(!x){x=S.lw5={targets:{},bots:{},clans:[],profiles:{},wars:0,events:0,work:{},market:{bought:0,bars:0,spent:0,paid:0},time:0}
 for(var i=0;i<4;i++)x.clans.push({name:['Ember','Tide','Oak','Frost'][i],wins:0,losses:0,draws:0,points:0,rivals:[0,0,0,0]})
 }
 Object.keys(groups5).forEach(function(k){if(x.targets[k]===undefined)x.targets[k]=groups5[k]})
 Object.keys(issued5).forEach(function(k){x.targets[k]=issued5[k]})
 x.time+=6
 return x
}
function waveInfo5(x){
 var best=0,waves=0
 Object.keys(x.bots).forEach(function(id){var w=x.bots[id];best=max(best,w.bestWave||0);waves+=w.waves||0})
 return 'Caves: best wave '+best+', '+waves+' waves cleared, '+(x.work.caves||0)+' capes.'
}
function order5(mode,args,say){
 var k=lookup5(mode),x=last.lw5
 if(!x)return false
 if(mode==='activities'||mode==='v3'||mode==='v4'||mode==='v5'){
 var ks=Object.keys(groups5)
 for(var i=0;i<ks.length;i+=3)say(ks.slice(i,i+3).map(function(t){return t+' '+crew5(t).length+'/'+x.targets[t]+' ('+(x.work[t]||0)+')'}).join(' | '))
 say(waveInfo5(x));say('Online / target (completed). ::gamebots NAME NUMBER or off')
 say('::league help for teams and events. ::to minigames for locations.');return true
 }
 if(mode==='help')say('V3-V5: ::gamebots activities | ::league help | ::to minigames')
 if(!k||!groups5[k])return false
 var cap={caves:2,barrows:6,guild:4,clanwars:24,vines:6,plunder:6,puro:8}[k]||12,raw=String(args[2]||''),n=raw==='off'?0:Number(raw)
 if(!raw){if(k==='caves')say(waveInfo5(x));say(ports5[k][0]+' '+crew5(k).length+'/'+x.targets[k]+', '+(x.work[k]||0)+' completions.');return true}
 if((raw!=='off'&&!/^\d+$/.test(raw))||n>cap||k==='clanwars'&&n&&(n%2||n<4)){say('Use off or '+(k==='clanwars'?'an even total from 4':'1')+' to '+cap+'.');return true}
 issued5[k]=n;requests.worldTarget=requests.worldTarget===undefined?last.settings.worldTarget:requests.worldTarget
 say(ports5[k][0]+' target '+n+' queued. Active rounds drain first.');return true
}
function crew5(k){return visitors5.filter(function(v){return v.k===k&&activeWorker(v)})}
function record5(v,amount){
 var x=last.lw5,w=v.w
 w.tasks++;w.score+=amount;x.work[v.k]=(x.work[v.k]||0)+1
 x.clans[w.team].points+=amount
 if(x.event&&x.event.k===v.k)x.event.scores[w.team]+=amount
}
function fail5(v){v.w.failed++;v.next=step5+70;v.phase=0}
function find5(l,r){
 for(var d=0;d<=r;d++)for(var dx=-d;dx<=d;dx++)for(var dy=-d;dy<=d;dy++){
 if(max(Math.abs(dx),Math.abs(dy))!==d)continue
 var t=l.transform(dx,dy,0)
 if(!RM2.isClipped(t)&&!RM2.getObject(t))return t
 }
 return null
}
function move5(v,l,range){
 var b=v.b,pos=b.getLocation()
 if(distanceLoc(pos,l)<=range){v.stuck=0;return true}
 if(b.getWalkingQueue().hasPath()&&v.stuck++<7)return false
 var dest=find5(l,range)
 if(!dest){v.blocked=true;return false}
 if(distanceLoc(pos,dest)<=22&&v.stuck<4){travel2(v,dest);v.stuck++;return false}
 b.getWalkingQueue().reset();b.teleport(dest);v.stuck=0;v.next=step5+4;return false
}
function shift5(v,l){var p=find5(l,4);if(!p)return false;v.b.getWalkingQueue().reset();v.b.teleport(p);v.stuck=0;v.next=step5+5;return true}
function stage5(v,phase,delay){v.phase=phase;v.stuck=0;v.since=step5;v.next=step5+delay}
function reset5(v,wait){
 var b=v.b
 if(b.getProperties().getCombatPulse().isAttacking())b.getProperties().getCombatPulse().stop()
 b.getPrayer().reset();b.getSkills().setLifepoints(b.getSkills().getMaximumLifepoints())
 b.getInterfaceManager().close();b.getWalkingQueue().reset()
 var a=points5[v.k]
 b.teleport(spot(a[(v.i+v.w.tasks)%a.length]));v.target=null;v.done=false;v.blocked=false;stage5(v,0,wait)
}
function add5(k,i){
 var id=k+'_'+i,w=last.lw5.bots[id],a=points5[k],b=new AI(spot(a[(i*3)%a.length]))
 if(!w){var n=String(b.getUsername()).slice(0,12);w=last.lw5.bots[id]={name:n,team:(i+Object.keys(groups5).indexOf(k))%4,score:0,tasks:0,failed:0,cash:35000,wins:0,loss:0}}
 w.seed=Math.abs(hash(w.name))||1;var v={key:id,k:k,i:i,b:b,w:w,phase:0,next:step5+6+i%15,since:step5,stuck:0,kind:'league',type:k==='clanwars'||k==='barrows'?i%3:k==='guild'?0:1}
 visitors5.push(v);nameField.set(b,new java.lang.String(w.name))
 if(['clanwars','caves','barrows','guild'].indexOf(k)>=0) dress(v)
 else{b.getEquipment().clear();equip2(b,4,[1133,1113,2501,1131][i%4]);equip2(b,7,1095);equip2(b,10,1061);equip2(b,1,[1007,1019,1021,1023][w.team])}
 var sk=b.getSkills()
 for(var h=0;h<24;h++){var lv=h<7?92+w.team*2:76+(i*5+h)%21;sk.setStaticLevel(h,lv);sk.setLevel(h,lv)}
 sk.setLifepoints(sk.getMaximumLifepoints());sk.updateCombatLevel()
 if(k==='puro'){equip2(b,3,11259);supply(v,11260,6)}
 if(k==='barrows'&&v.type===0)equip2(b,3,4151)
 if(k==='caves'){equip2(b,3,9185);equip2(b,13,9144,3000);supply(v,385,20)}
 if(k==='vines'||k==='clues')supply(v,952,1)
 if(k==='mta'){supply(v,6885,1);b.getSavedData().getActivityData().setStartedMta(true)}
 b.getEquipment().refresh();b.getAppearance().sync()
}
function drop5(v){
 if(v.foe&&v.foe.isActive())v.foe.clear()
 if(v.k==='plunder'&&Pl5.hasPlayer(v.b))Pl5.unregisterPlayer(v.b)
 if(v.k==='mta')Mta5.exit(v.b)
 if(activeWorker(v))AI.deregister(v.b.getUid())
 visitors5.splice(visitors5.indexOf(v),1)
}
function fill5(){
 var x=last.lw5,adds=0
 Object.keys(groups5).forEach(function(k){
 var count=x.targets[k]
 for(var i=0;i<count&&adds<2;i++){
 var key=k+'_'+i
 if(!visitors5.some(function(v){return v.key===key})){adds++;add5(k,i)}
 }
 })
}
function visit5(v){
 if(!activeWorker(v)){visitors5.splice(visitors5.indexOf(v),1);return}
 if(v.i>=last.lw5.targets[v.k]&&!v.war&&!v.cave&&!v.foe){drop5(v);return}
 if(v.k==='clanwars'||v.next>step5)return
 if(v.k!=='caves'&&(v.blocked||step5-v.since>420)){
 if(v.foe&&v.foe.isActive())v.foe.clear()
 v.foe=null;v.w.failed++
 if(v.k==='plunder'&&Pl5.hasPlayer(v.b))Pl5.unregisterPlayer(v.b)
 reset5(v,30);return
 }
 v.next=step5+4
 acts5[v.k](v)
}
var acts5={},Engine5=Java.extend(Pulse,{pulse:function(){
 if(!last||!last.lw5||err)return false
 step5++
 try{if(!mapped5)install5();if(step5>15&&step5%3===0)fill5()}catch(e){err2('populate5',e)}
 if(step5%2===0)try{competition5()}catch(e){err2('clanwar',e)}
 if(step5%20===0)try{leagueTick5()}catch(e){err2('league',e)}
 visitors5.slice().forEach(function(v){if(v.jad&&activeWorker(v)){try{protectJad5(v)}catch(e){err2('jad',e)}}
 if(v.i%2!==step5%2&&v.i<last.lw5.targets[v.k])return
 try{visit5(v)}catch(e){v.next=step5+60;err2(v.key,e)}})
 return false
}})
GW.getPulser().submit(new Engine5(1))


function method5(t,name,types){var m=t.class.getDeclaredMethod(name,Java.to(types,'java.lang.Class[]'));m.setAccessible(true);return m}
function field5(c,n){var f=c.class.getDeclaredField(n);f.setAccessible(true);return f}
function use5(b,id,n){return b.getInventory().remove(new Item(id,n||1))}
function addItem5(b,id,n){return b.getInventory().add(new Item(id,n||1),false)}
function spotNPC5(b){return Java.from(b.getViewport().getCurrentPlane().getNpcs().toArray())}
function foundry5(){
 var x=world5(),m=x.market
 if(!S.settings.industry)return
 visitors5.forEach(function(v){
 if(v.k!=='blast'||!activeWorker(v))return
 var w=x.bots[v.key]
 if(!w||w!==v.w)return
 if(w.bars&&stock(2353)<spec[2353][1]*2){
 var fee=max(1,floor(price(2353).p*0.95)),n=min(w.bars,3)
 if(S.gp>100000+n*fee){
 put(2353,stock(2353)+n);price(2353).sell+=n;S.gp-=n*fee;w.cash+=n*fee;w.bars-=n
 m.bars+=n;m.paid+=n*fee;S.ledger.bought+=n;S.ledger.paid+=n*fee
 }
 }
 if(w.ore||w.bars>=9||!v.want)return
 var q=2,ids=[440,453],total=(price(440).p+price(453).p)*q
 if(total>w.cash||ids.some(function(id){return stock(id)<q+2}))return
 ids.forEach(function(id){var cost=price(id).p*q;put(id,stock(id)-q);price(id).buy+=q;S.gp+=cost;commission(id,q,cost)})
 S.ledger.sold+=2*q;S.ledger.received+=total;m.bought+=2*q;m.spent+=total;w.cash-=total;w.ore=q;v.want=false
 })
}
var BF5=J(M5+'blastfurnace.BFPlayerState'),Steel5=J(G5+'smithing.smelting.Bar').STEEL
acts5.blast=function(v){
 var b=v.b,w=v.w
 if(!last.settings.industry)return
 if(v.phase===0){
 if(!w.ore){v.want=true;v.since=step5;v.next=step5+18;return}
 if(!move5(v,new L(1943,4967,0),2))return
 v.furnace=new BF5(b);var c=v.furnace.getContainer()
 c.addCoal(w.ore);c.addOre(440,w.ore);b.animate(new Anim(827));stage5(v,1,7)
 }else if(v.phase===1){
 var pump=v.i%2
 if(!move5(v,new L(pump?1950:1947,pump?4961:4966,0),2))return
 b.animate(new Anim(pump?2432:2430))
 if(v.furnace.processOresIntoBars())stage5(v,2,15)
 }else{
 if(!move5(v,new L(1940,4963,0),2))return
 v.furnace.coolBars()
 if(v.furnace.claimBars(Steel5,w.ore)&&b.getInventory().getAmount(2353)>=w.ore&&use5(b,2353,w.ore)){J('core.api.ContentAPIKt').setVarbit(b,936,0,true);
 w.bars=(w.bars||0)+w.ore;w.ore=0;record5(v,2);b.animate(new Anim(827));stage5(v,0,75+v.i*8)
 }
 }
}
var WG5='content.region.asgarnia.burthorpe.handlers.wguild.animator.AnimationRoom',AnimRoom5=J(WG5),Set5=J(WG5+'$ArmourSet'),Bronze5=Set5.class.getEnumConstants()[0],room5=new AnimRoom5(),animate5=method5(AnimRoom5,'animateArmour',[Player5.class,Object5.class,Set5.class]),ground5=J('core.game.node.item.GroundItemManager')
function loot5(v,id,l){
 var it=ground5.get(id,l,v.b)
 if(it&&it.getDropper()===v.b&&it.isActive()&&addItem5(v.b,id,it.getAmount())){ground5.destroy(it);return true}
 return false
}
function eat5(v){
 var b=v.b,s=b.getSkills()
 if(s.getLifepoints()>0&&s.getLifepoints()<55&&(!v.ate||step5-v.ate>=8)&&use5(b,385)){s.heal(20);v.ate=step5;b.animate(new Anim(829))}
}
function attack5(v,n){
 var b=v.b,cp=b.getProperties().getCombatPulse()
 if(!alive2(n)||!alive2(b))return
 eat5(v)
 if(!cp.isAttacking()||cp.getVictim()!==n)b.attack(n)
}
acts5.guild=function(v){
 var b=v.b,p=new L(2851,3536,0)
 if(!v.phase){
 if(!move5(v,p.transform(0,1,0),0))return
 if(crew5('guild').some(function(o){return o!==v&&o.phase===1})){v.next=step5+12;return}
 ;[1155,1117,1075].forEach(function(id){supply(v,id,1)})
 animate5.invoke(room5,Java.to([b,RM2.getObject(p),Bronze5],'java.lang.Object[]'));stage5(v,1,13);return
 }
 if(v.phase===1){
 var targets=spotNPC5(b).filter(function(n){return n.getId()===4278&&n.isActive()&&distance(b,n)<7&&String(n.getClass().getSimpleName())==='AnimatedArmour'})
 if(targets.length){
 var owned=targets.filter(function(n){return field5(J('content.region.asgarnia.burthorpe.handlers.wguild.animator.AnimatedArmour'),'player').get(n)===b})
 if(owned.length){v.foe=owned[0];stage5(v,2,2);return}
 }
 if(step5-v.since>28){b.removeAttribute('animated_set');reset5(v,35)}
 return
 }
 if(v.foe&&v.foe.isActive()){v.deathLoc=v.foe.getLocation();attack5(v,v.foe);return}
 var l=v.deathLoc||v.foe.getLocation()
 if(!move5(v,l,1))return
 ;[1155,1117,1075].forEach(function(id){loot5(v,id,l)})
 if(loot5(v,8851,l)){record5(v,4);v.w.tokens=b.getInventory().getAmount(8851)}
 else v.w.failed++
 v.foe=null;b.removeAttribute('animated_set');stage5(v,0,50+v.i*12)
}
var Br5=J(G5+'agility.brimhaven.BrimhavenArena'),disps5=field5(Br5,'DISPENSERS').get(null),brArena5=new Br5(),tag5=method5(Br5,'setDispenser',[Player5.class])
acts5.brim=function(v){
 var b=v.b
 if(v.phase===0){tag5.invoke(brArena5,b);stage5(v,1,3);return}
 var l=disps5[+b.getAttribute('brim-tag')],o=RM2.getObject(l)
 if(!o){stage5(v,0,8);return}
 if(!move5(v,l,1))return
 var n=b.getInventory().getAmount(2996)
 brArena5.interact(b,o,null)
 if(b.getInventory().getAmount(2996)>n){record5(v,2);v.w.tickets=n+1}
 stage5(v,0,34+floor(Math.random()*36))
}
var Vines5=J(M5+'vinesweeper.Vinesweeper').Companion
acts5.vines=function(v){
 var b=v.b
 if(!v.patch){
 for(var i=0;i<45;i++){
 var l=new L(1606+floor(Math.random()*51),4678+floor(Math.random()*50),0)
 if(Vines5.isHole(l)&&find5(l,1)){v.patch=l;v.since=step5;break}
 }
 if(!v.patch){v.next=step5+30;return}
 }
 var p=v.patch
 if(!move5(v,p,1))return
 v.patch=null
 if(!Vines5.isHole(p))return
 if(Vines5.isSeed(p)){supply(v,12625,1);Vines5.plantFlag(b,RM2.getObject(p));v.w.flags=(v.w.flags||0)+1}
 else{b.animate(new Anim(830));var a=Number(b.getAttribute('/save:vinesweeper:points')||0);Vines5.dig(b,p)
 if(Number(b.getAttribute('/save:vinesweeper:points')||0)>a)record5(v,1)}
 stage5(v,0,84+v.i*7)
}
var Net5=J(G5+'hunter.bnet.BNetTypes'),Catch5=J(G5+'hunter.bnet.BNetPulse')
acts5.puro=function(v){
 var b=v.b
 if(!v.imp||!v.imp.isActive()||distance(b,v.imp)>30){
 var options=spotNPC5(b).filter(function(n){return n.isActive()&&n.getId()>=6055&&n.getId()<=6064})
 options.sort(function(a,c){return distance(b,a)-distance(b,c)})
 if(!options.length){reset5(v,45);return}
 v.imp=options[v.i%min(5,options.length)];v.since=step5
 }
 var n=v.imp
 if(!move5(v,n.getLocation(),2))return
 if(b.getInventory().getAmount(11260)<1){b.getInventory().clear();supply(v,11260,6)}
 var type=Net5.forNpc(n)
 if(type&&n.isActive()){
 var pulse=new Catch5(b,n,type.getNode()),before=b.getInventory().getAmount(11260)
 if(pulse.checkRequirements()){pulse.animate();pulse.reward();pulse.reward()
 if(b.getInventory().getAmount(11260)<before){record5(v,2);v.w.caught=(v.w.caught||0)+1}}
 }
 v.imp=null;stage5(v,0,65+floor(Math.random()*72))
}
var Ap5=J(G5+'agility.pyramid.AgilityPyramidCourse'),course5=new Ap5(),top5=method5(Ap5,'handlePyramidTop',[Player5.class,Object5.class]),levels5=[[3354,2831,0],[3364,2851,1],[3362,2849,2],[3360,2837,3],[3040,4695,2],[3043,4697,3]]
acts5.pyramid=function(v){
 var b=v.b,a=b.getSavedData().getActivityData()
 if(v.phase<levels5.length){b.animate(new Anim(828));b.teleport(spot(levels5[v.phase]));stage5(v,v.phase+1,20+v.i);return}
 if(v.phase===6){a.setTopGrabbed(false);top5.invoke(course5,b,RM2.getObject(spot(levels5[5])));stage5(v,7,8);return}
 if(a.isTopGrabbed()&&use5(b,6970)){record5(v,6);v.w.cash+=1000}else v.w.failed++
 Ap5.addConfig(b,10869,0,true);a.setTopGrabbed(false);reset5(v,50)
}


var Crypt5=J(M5+'barrows.BarrowsCrypt'),Chest5=J(M5+'barrows.RewardChest'),Pl5=J(M5+'pyramidplunder.PlunderUtils').INSTANCE
var Mta5=J(M5+'mta.MTAType').ENCHANTERS,En5=J(M5+'mta.impl.EnchantingZone'),deposit5=method5(En5,'deposit',[Player5.class])
var garden5=field5(J(M5+'sorceress.GardenObjectsPlugin$defineListeners$1'),'INSTANCE').get(null)
var Map5=J('content.global.activity.ttrail.ClueScrollPlugin'),Trail5=J('content.global.activity.ttrail.TreasureTrailManager'),clues5=null
var Caves5=J('content.region.karamja.tzhaar.handlers.TzhaarFightCavesPlugin')
function bonus5(v,skill,xp){if(xp>0)v.b.getSkills().addExperience(skill,xp)}
function clearCrypt5(v){
 var b=v.b
 if(v.foe&&v.foe.isActive())v.foe.clear()
 b.removeAttribute('barrow:npc')
 var d=b.getSavedData().getActivityData()
 for(var j=0;j<6;j++){b.removeAttribute('brother:'+j);d.getBarrowBrothers()[j]=false}
 d.setBarrowKills(0);v.foe=null
}
acts5.barrows=function(v){
 var b=v.b,d=b.getSavedData().getActivityData()
 if(v.phase===0){
 clearCrypt5(v);b.getInventory().clear();supply(v,385,18);supply(v,2434,3);v.doses11=0
 b.getPrayer().reset();b.getSkills().rechargePrayerPoints()
 if(v.type===2){
 supply(v,556,800);supply(v,560,200)
 b.getProperties().setAutocastSpell(J('core.game.node.entity.player.link.SpellBookManager$SpellBook').MODERN.getSpell(38))
 }else if(v.type===1){equip2(b,13,892,1500);b.getEquipment().refresh()}
 v.index=0;stage5(v,1,6);return
 }
 if(v.phase===1){
 var c=Crypt5.getCrypt((v.index+v.i)%6),origin=c.getEnterLocation(),pos=find5(origin,4)
 v.crypt=c
 if(!pos){fail5(v);return}
 shift5(v,pos);stage5(v,2,9);return
 }
 if(v.phase===2){
 var z=b.getLocation(),enemy=null
 for each(var delta in [[1,0],[-1,0],[0,-1],[0,1]]){
 var l=z.transform(delta[0],delta[1],0)
 if(!RM2.isClipped(l)&&!RM2.getObject(l)){enemy=l;break}
 }
 if(!enemy||z.getZ()!==3||!v.crypt.spawnBrother(b,enemy)){
 clearCrypt5(v);v.w.failed++;reset5(v,65);return
 }
 v.foe=b.getAttribute('barrow:npc')
 b.getPrayer().reset()
 b.getPrayer().toggle([PT2.PROTECT_FROM_MAGIC,PT2.PROTECT_FROM_MELEE,PT2.PROTECT_FROM_MELEE,PT2.PROTECT_FROM_MISSILES,PT2.PROTECT_FROM_MELEE,PT2.PROTECT_FROM_MELEE][v.crypt.getIndex()])
 stage5(v,3,3);return
 }
 if(v.phase===3){
 if(v.foe&&v.foe.isActive()){
 if(!alive2(b)||b.getLocation().getZ()!==3){clearCrypt5(v);v.w.failed++;reset5(v,75);return}
 if(b.getSkills().getPrayerPoints()<8&&(v.doses11||use5(b,2434))){
 if(!v.doses11)v.doses11=4
 v.doses11--;b.getSkills().incrementPrayerPoints(7+floor(b.getSkills().getStaticLevel(5)/4));b.animate(new Anim(829))
 }
 attack5(v,v.foe);return
 }
 if(!d.getBarrowBrothers()[v.crypt.getIndex()]){clearCrypt5(v);v.w.failed++;reset5(v,75);return}
 b.removeAttribute('barrow:npc');v.foe=null;v.index++;v.w.brothers=(v.w.brothers||0)+1
 if(v.index<6){stage5(v,1,7);return}
 shift5(v,new L(3551,9693,0));stage5(v,4,14);return
 }
 if(Java.from(d.getBarrowBrothers()).every(function(x){return x})){
 Chest5.reward(b);v.w.loot=(v.w.loot||0)+max(0,28-b.getInventory().freeSlots()-b.getInventory().getAmount(385));record5(v,32)
 }else v.w.failed++
 clearCrypt5(v);reset5(v,110)
}
acts5.plunder=function(v){
 var b=v.b
 if(!v.phase){
 if(Pl5.hasPlayer(b))Pl5.unregisterPlayer(b)
 b.getInventory().clear();Pl5.registerPlayer(b);Pl5.loadNextRoom(b);v.artifacts=0;stage5(v,1,10);return
 }
 if(!Pl5.hasPlayer(b)||!Pl5.getRoom(b)){v.w.failed++;reset5(v,60);return}
 var room=Pl5.getRoom(b),num=room.getRoom()
 if(v.phase===1){
 var l=room.getEntrance(),options=[]
 for(var dx=-11;dx<=11;dx++)for(var dy=-11;dy<=11;dy++){
 var o=RM2.getObject(l.transform(dx,dy,0))
 if(o&&o.getId()>=16501&&o.getId()<=16516)options.push(o)
 }
 v.urn=options.length?choose(options).getLocation():room.getMummyLoc()
 stage5(v,2,5);return
 }
 if(v.phase===2){
 if(!move5(v,v.urn,1))return
 b.animate(new Anim(827))
 if(Pl5.rollUrnSuccess(b,false)){
 var item=Pl5.rollArtifact(b,1)
 if(item>0&&addItem5(b,item,1)){bonus5(v,17,Pl5.getUrnXp(b,false));v.artifacts++;v.w.artifacts=(v.w.artifacts||0)+1}
 }
 stage5(v,3,8);return
 }
 if(num<min(8,1+floor((b.getSkills().getStaticLevel(17)-21)/10))){
 Pl5.loadNextRoom(b);stage5(v,1,10);return
 }
 Pl5.expel(b,false)
 if(v.artifacts>0)record5(v,9);else v.w.failed++
 stage5(v,0,85)
}
acts5.mta=function(v){
 var b=v.b,bag=b.getInventory(),s=b.getSavedData().getActivityData()
 if(!v.phase){
 Mta5.enter(b);stage5(v,1,12);return
 }
 if(v.phase===1){
 var loc=new L(3352,9654,0)
 if(!move5(v,loc,2))return
 var o=RM2.getObject(loc)
 if(!o){fail5(v);return}
 Mta5.getZone().interact(b,o,null);stage5(v,2,5);return
 }
 if(v.phase===2){
 if(use5(b,6899)&&addItem5(b,6902)){
 b.animate(new Anim(722));s.incrementPizazz(2,1);bonus5(v,6,14)
 }else{v.w.failed++;stage5(v,1,15);return}
 if(bag.getAmount(6902)<5){stage5(v,1,5);return}
 stage5(v,3,8);return
 }
 if(!move5(v,new L(3363,9649,0),2))return
 deposit5.invoke(Mta5.getZone(),b)
 if(bag.getAmount(6902)===0){record5(v,5);v.w.pizazz=s.getPizazzPoints(2)}
 if(bag.freeSlots()<8){bag.clear();supply(v,6885,1)}
 Mta5.exit(b);stage5(v,0,55)
}
var trees5=[[2915,5491,0],[2931,5463,0],[2912,5450,0],[2891,5475,0]]
acts5.garden=function(v){
 var b=v.b,l=spot(trees5[(v.i+v.w.tasks)%4])
 if(!v.phase){shift5(v,new L(2910,5476,0));stage5(v,1,18);return}
 if(v.phase===1){
 var p=new L(floor((2910+l.getX())/2),floor((5476+l.getY())/2),0)
 shift5(v,p);stage5(v,2,24);return
 }
 if(v.phase===2){
 if(!move5(v,l,1))return
 var o=RM2.getObject(l)
 if(!o){fail5(v);return}
 b.getInventory().clear();garden5.invoke(b,o);stage5(v,3,10);return
 }
 if([10844,10845,10846,10847].some(function(i){return b.getInventory().getAmount(i)>0}))record5(v,4)
 else v.w.failed++
 if(v.w.tasks%4===0)reset5(v,45);else stage5(v,1,21)
}
acts5.clues=function(v){
 var b=v.b
 if(!clues5)clues5=Java.from(Map5.getClueScrolls().values().toArray()).filter(function(c){
 if(String(c.getClass().getSimpleName())!=='MapCluePlugin'||c.getObject()!==0||String(c.getLevel())!=='EASY')return false
 var l=c.getLocation()
 return l.getY()<3500&&l.getX()>2400&&l.getX()<3600&&find5(l,1)
 })
 if(!clues5.length)return
 if(!v.phase){
 b.getInventory().clear();supply(v,952,1)
 v.map=choose(clues5);v.trail=new Trail5(b);b.setAttribute('tt-manager',v.trail);v.trail.startTrail(v.map)
 stage5(v,1,9);return
 }
 if(v.phase===1){
 var c=v.map
 if(!addItem5(b,c.getClueId())){fail5(v);return}
 shift5(v,c.getLocation().transform(3,0,0));stage5(v,2,16);return
 }
 if(!move5(v,v.map.getLocation(),1))return
 b.animate(new Anim(830));v.map.dig(b);b.getInterfaceManager().close()
 if(b.getInventory().getAmount(2714)>0){
 v.w.digs=(v.w.digs||0)+1
 if(v.trail.isCompleted()||!v.trail.hasTrail()){record5(v,7);v.trail.clearTrail();reset5(v,75);return}
 use5(b,2714);v.map=choose(clues5);v.trail.setClue(v.map);stage5(v,1,14)
 }else{v.w.failed++;reset5(v,60)}
}
var jadStyle5=field5(J('content.region.karamja.tzhaar.handlers.TzhaarFightCaveNPC$CombatAction'),'style')
function protectJad5(v){
 if(!v.jad||!alive2(v.jad))return
 var style=String(jadStyle5.get(v.jad.getSwingHandler(false)).name())
 var p=v.b.getPrayer(),guard=style==='RANGE'?PT2.PROTECT_FROM_MISSILES:style==='MELEE'?PT2.PROTECT_FROM_MELEE:PT2.PROTECT_FROM_MAGIC
 if(!p.getActive().contains(guard)){p.reset();p.toggle(guard)}
}
acts5.caves=function(v){
 var b=v.b
 if(!v.cave){
 if(v.i>=last.lw5.targets.caves)return
 b.getInventory().clear();supply(v,385,20);supply(v,2434,8);b.getSkills().rechargePrayerPoints()
 v.sips=0;v.mark=null;v.hits=0;v.change=step5;equip2(b,7,4751);equip2(b,2,6585);equip2(b,5,11283);equip2(b,0,10828);equip2(b,1,10499);equip2(b,9,7462);equip2(b,13,9144,3000)
 b.removeAttribute('fc_wave');b.removeAttribute('fc_offset')
 v.cave=new Caves5(b);v.cave.configure();v.cave.start(b,false,empty);v.jad=null;v.wave=-1;v.since=step5;v.next=step5+28;return
 }
 var wave=Number(b.getAttribute('fc_wave')||0)
 if(wave>v.wave&&wave<63){var prevWave=v.wave;v.wave=wave;v.since=step5;v.w.bestWave=max(v.w.bestWave||0,wave+1);if(prevWave>=0&&wave>0){v.w.waves=(v.w.waves||0)+1;v.w.score++;last.lw5.clans[v.w.team].points++;var e=last.lw5.event;if(e&&e.k==='caves')e.scores[v.w.team]++}}
 if(!b.getAttribute('fight_caves')||distanceLoc(b.getLocation(),v.cave.getBase())>80){
 v.jad=null;if(b.getInventory().getAmount(6570)>0){v.w.bestWave=63;v.w.waves=(v.w.waves||0)+1;record5(v,100)}else v.w.failed++
 v.cave=null;reset5(v,120);return
 }
 if(step5-v.since>(v.wave===62?1800:520)||v.i>=last.lw5.targets.caves){v.jad=null;v.cave.leave(b,Math.max(0,Math.min(62,v.wave)));v.cave=null;stage5(v,0,120);return}
 var monsters=spotNPC5(b).filter(function(n){return alive2(n)&&n.getId()>=2734&&n.getId()<=2746})
 if(!monsters.length)return
 if(b.getSkills().getPrayerPoints()<15&&(v.sips||use5(b,2434))){
 if(!v.sips)v.sips=4
 v.sips--;b.getSkills().incrementPrayerPoints(30);b.animate(new Anim(829))
 }
 var threat=monsters.some(function(n){return n.getId()===2743||n.getId()===2744||n.getId()===2745})?PT2.PROTECT_FROM_MAGIC:monsters.some(function(n){return n.getId()===2739||n.getId()===2740})?PT2.PROTECT_FROM_MISSILES:PT2.PROTECT_FROM_MELEE
 v.jad=monsters.filter(function(n){return n.getId()===2745})[0]
 if(v.jad)protectJad5(v)
 else if(!b.getPrayer().getActive().contains(threat)){b.getPrayer().reset();b.getPrayer().toggle(threat)}
 function priority(n){
 var id=n.getId()
 return distance(b,n)-(id===2739||id===2740?55:id===2741||id===2742?22:id===2734||id===2735?12:id===2746?120:id===2745?35:0)
 }
 monsters.sort(function(a,c){return priority(a)-priority(c)})
 var n=monsters[0],hp=n.getSkills().getLifepoints()
 if(v.mark!==n||v.hits!==hp){v.mark=n;v.hits=hp;v.change=step5}
 if(step5-v.change>46){
 v.change=step5
 var l=n.getLocation(),side=choose([[3,0],[0,3],[-3,0],[0,-3]]),dest=find5(l.transform(side[0],side[1],0),2)
 if(dest&&distanceLoc(dest,v.cave.getBase())<80){b.getProperties().getCombatPulse().stop();b.getWalkingQueue().reset();b.teleport(dest);return}
 }
 attack5(v,n)
}




var invite5={},measure5={},names5=['Ember','Tide','Oak','Frost'],events5=['brim','pyramid','mta','vines','guild','puro','garden','plunder','clues','blast','barrows','caves']
function member5(p){
 var x=last.lw5,key='member_'+nick(p)
 if(!x.profiles[key])x.profiles[key]={name:String(p.getUsername()),team:-1,score:0,tasks:0,invites:true}
 return x.profiles[key]
}
function clanName5(w){return w.team<0?'Independent':names5[w.team]}
function opponent5(c,i){
 var j=i^1
 for(var t=0;t<4;t++)if(t!==i&&c.rivals[t]>c.rivals[j])j=t
 return names5[j]
}
function offer5(p,k,id){
 var w=member5(p),picks=visitors5.filter(function(v){return v.k===k&&activeWorker(v)})
 var v=picks.length?choose(picks):null
 if(id===undefined)id=v?v.w.team:floor(Math.random()*4)
 invite5[nick(p)]={until:step5+300,k:k,id:id}
 p.getPacketDispatch().sendMessage((v?v.w.name:'Captain')+' invites you to '+ports5[k][0]+'. ::league accept to travel.')
 if(w.team===-1)p.getPacketDispatch().sendMessage(names5[id]+' is recruiting. ::league join '+names5[id]+' to join.')
}
function eventLine5(){
 var x=last.lw5,e=x.event
 return !e?'Season starting':ports5[e.k][0]+' contest, '+max(0,e.end-x.time)+'s left. '+names5.map(function(n,i){return n+' '+e.scores[i]}).join(', ')
}
function battleLine5(){
 var m=battle5
 if(!m||m.closed)return 'Next: '+brackets5[last.lw5.wars%6].map(function(i){return names5[i]}).join(' vs ')
 return names5[m.ids[0]]+' '+m.lists[0].size()+' vs '+names5[m.ids[1]]+' '+m.lists[1].size()+(m.live?' fighting':' preparing')
}
function leagueTick5(){
 var x=last.lw5,e=x.event
 if(!e||x.time>=e.end){
 if(e){
 var top=Math.max.apply(null,e.scores)
 var ids=[]
 e.scores.forEach(function(n,i){if(n===top&&n>0){ids.push(names5[i]);x.clans[i].points+=15}})
 x.previous=ports5[e.k][0]+': '+(ids.length?ids.join(' and ')+' won with '+top:'no finishers')
 x.events++
 }
 var k=events5[x.events%events5.length]
 for(var i=0;i<events5.length&&!x.targets[k];i++)k=events5[(x.events+i+1)%events5.length]
 x.event={k:k,scores:[0,0,0,0],end:x.time+600}
 }
 var it=Repo.getPlayers().iterator()
 while(it.hasNext()){
 var pl=it.next()
 if(!pl||!pl.isActive()||pl.isArtificial()||!pl.isAdmin())continue
 var w=member5(pl),prev=measure5[nick(pl)],d=pl.getSavedData().getActivityData(),l=pl.getLocation()
 var observed=[d.getPestPoints(),d.getPizazzPoints(2),Number(pl.getAttribute('/save:vinesweeper:points')||0),pl.getInventory().getAmount(2996),pl.getInventory().getAmount(8851),pl.getInventory().getAmount(6970)]
 var keys=['pest','mta','vines','brim','guild','pyramid']
 if(prev&&prev.p===pl&&w.team>=0){
 observed.forEach(function(n,i){if(n<=prev.s[i])return
 var h=keys[i]
 if(i===3&&!(l.getZ()===3&&l.getY()>9500&&l.getY()<9650))return
 if(i===4&&!(l.getX()>=2835&&l.getX()<2880&&l.getY()>3525&&l.getY()<3565))return
 if(i===5&&!(l.getX()>3000&&l.getX()<3100&&l.getY()>4650&&l.getY()<4750))return
 var gain=[4,1,1,2,4,6][i]
 w.score+=gain;w.tasks++;x.clans[w.team].points+=gain
 if(x.event.k===h)x.event.scores[w.team]+=gain
 })
 }
 measure5[nick(pl)]={s:observed,p:pl}
 if(w.invites&&last.settings.chat===2&&step5>=140&&x.time>=(w.nextInvite||0)&&!pl.inCombat()&&!pl.getInterfaceManager().isOpened()&&!pl.getExtension(PC.class)&&!pl.getExtension(Duel.class)&&!pl.getAttribute('fight_caves')&&!pl.getAttribute('ft-session')){
 offer5(pl,x.event.k);w.nextInvite=x.time+600
 }
 }
}
function chat5(r,t,phrase){
 var w=r.w,team=clanName5(w),c=last.lw5.clans[w.team]
 if(/\b(join|recruit|invite|apply)\b/.test(t))return phrase('recruit','Try |You can sign up with |Use ' )+'::league join '+team
 if(/\b(clan|team|rival|rivals|war|wars)\b/.test(t))return phrase('rival','I am with |I play for |My clan is ')+team+'. Our rival is '+opponent5(c,w.team)+'.'
 if(/\b(score|record|points|wins|win|rank)\b/.test(t))return phrase('teampts','I have |Up to |My record is ')+w.score+' points for '+team+'.'
 if(/\b(doing|wyd|job|working|activity|goal|training)\b/.test(t))return phrase('games5','Training at |Busy with |Having a go at ')+r.role+'.'
 return ''
}
function leagueCmd5(p,key,args,say){
 if(!last||!last.lw5)return
 var x=last.lw5,w=member5(p),mode=String(args[1]||'status').toLowerCase(),arg=String(args[2]||'').toLowerCase(),id=names5.map(function(n){return n.toLowerCase()}).indexOf(arg)
 if(mode==='help'){say('::league join Ember / Tide / Oak / Frost | leave | invite | accept');say('clans | top | me | events | war | invites on/off | roster Ember');return}
 if(mode==='join'){
 if(id<0){say('Choose Ember, Tide, Oak or Frost.');return}
 w.team=id;say('Joined '+names5[id]+' in the local league. Your clan chat is unchanged.');return
 }
 if(mode==='leave'){w.team=-1;say('You left the local league.');return}
 if(mode==='me'){say(w.name+' / '+clanName5(w)+' / '+w.score+' points / '+w.tasks+' scoring updates.');return}
 if(mode==='invites'){if(arg==='on'||arg==='off')w.invites=arg==='on';say('Activity invites '+(w.invites?'on':'off'));return}
 if(mode==='accept'){
 var inv=invite5[nick(p)]
 if(!inv||inv.until<step5){say('No current invite. Use ::league invite');return}
 if(direct5(p,inv.k)){say('Heading to '+ports5[inv.k][0]);delete invite5[nick(p)]}
 else say('Leave combat or finish your current activity first.')
 return
 }
 if(mode==='invite'&&!x.event){say('Contest starting shortly.');return}
 if(mode==='invite'){offer5(p,x.event.k);say('::league accept takes you to '+ports5[x.event.k][0]);return}
 if(mode==='events'){say(eventLine5());if(x.previous)say('Previous '+x.previous);return}
 if(mode==='war'||mode==='status'){say(battleLine5());if(x.lastWar)say('Last match: '+(x.lastWar.winner<0?'draw':names5[x.lastWar.teams[x.lastWar.winner]]+' won'))
 if(mode==='war')return
 say(eventLine5());say('::league help | ::league clans | ::league top');return}
 if(mode==='clans'){
 x.clans.slice().sort(function(a,b){return b.points-a.points}).forEach(function(c){say(c.name+' '+c.points+' pts, '+c.wins+' W / '+c.losses+' L / '+c.draws+' D. Rival: '+opponent5(c,names5.indexOf(c.name)))})
 return
 }
 var list=Object.keys(x.bots).map(function(k){return x.bots[k]}).concat(Object.keys(x.profiles).map(function(k){return x.profiles[k]}))
 if(mode==='roster'){if(id<0)id=w.team;if(id<0){say('Example: ::league roster Ember');return}
 list=list.filter(function(t){return t.team===id})}
 else if(mode!=='top'){say('Use ::league help');return}
 list.sort(function(a,b){return b.score-a.score})
 var n=max(0,min(40,(floor(Number(args[mode==='top'?2:3])||1)-1)))*5
 list.slice(n,n+5).forEach(function(z,i){say((n+i+1)+'. '+z.name+' / '+clanName5(z)+' / '+z.score+' points')})
}
registerExtra('league','::league help','Local teams and competitions',leagueCmd5)
registerExtra('leaders','::leaders','Local leaderboards',function(p,k,a,s){leagueCmd5(p,k,['league',String(a[1]||'top'),a[2]],s)})

var ClanAct5=J(M5+'clanwars.ClanWarsActivityPlugin'),Repo5=J('core.game.system.communication.ClanRepository'),battle5=null,break5=110
var brackets5=[[0,1],[2,3],[0,2],[1,3],[0,3],[1,2]]
var lists5=[field5(ClanAct5,'firstClanPlayers'),field5(ClanAct5,'secondClanPlayers')],wall5=field5(ClanAct5,'pulse')
function nearWar5(a,m){
 var l=a.getLocation(),x=l.getX()-m.base.getX(),y=l.getY()-m.base.getY()
 return x>=0&&x<=63&&y>=0&&y<=127&&l.getZ()===0
}
function pvp5(x,y){
 var m=battle5
 if(!m||m.closed||!m.ready||!m.live||!m.map.containsKey(x)||!m.map.containsKey(y))return false
 var a=m.map.get(x),b=m.map.get(y)
 return a.side!==b.side&&m.lists[a.side].contains(x)&&m.lists[b.side].contains(y)&&nearWar5(x,m)&&nearWar5(y,m)
}
function warOpen5(pool){
 var x=last.lw5,ids=brackets5[x.wars%6],teams=[[],[]]
 pool.forEach(function(v){var j=ids.indexOf(v.w.team);if(j>=0)teams[j].push(v)})
 var n=min(teams[0].length,teams[1].length)
 if(!n)return
 var act=new ClanAct5(),m={act:act,started:step5,map:new java.util.IdentityHashMap(),ids:ids,units:[],clans:[],lists:[],size:n}
 act.configure();m.base=act.getBase()
 for(var j=0;j<2;j++){
 var team=x.clans[ids[j]],c=new Repo5('LW'+team.name)
 c.setName(team.name);m.clans.push(c);m.lists.push(lists5[j].get(act))
 teams[j].sort(function(a,b){return a.w.tasks-b.w.tasks})
 for(var i=0;i<n;i++){
 var v=teams[j][i],b=v.b
 v.side=j;v.war=m;v.down=false;v.weak=0;v.stuck=0;v.lastPos=null
 b.getCommunication().setClan(c);supply(v,379,2)
 m.units.push(v);m.map.put(b,v)
 }
 }
 battle5=m
 if(!act.start(teams[0][0].b,false,Java.to([teams[1][0].b],'java.lang.Object[]')))throw Error('clan entry')
 m.units.forEach(function(v){if(!m.lists[v.side].contains(v.b))act.join(v.b)})
 log('League match '+x.clans[ids[0]].name+' vs '+x.clans[ids[1]].name+' '+n+' a side')
}
function warClose5(m,draw){
 var a=m.lists[0].size(),b=m.lists[1].size(),win=draw||a===b?-1:(a>b?0:1),x=last.lw5
 m.closed=true;m.live=false;m.ends=step5+15
 if(m.clans[0].getClanWar()===m.act)m.act.finishWar()
 x.wars++;x.lastWar={teams:m.ids,winner:win,remaining:[a,b]}
 m.ids.forEach(function(id,j){var c=x.clans[id]
 c.rivals[m.ids[1-j]]++;if(win===-1)c.draws++;else if(win===j){c.wins++;c.points+=20}else c.losses++
 })
 m.units.forEach(function(v){
 var won=v.side===win
 if(win>=0)result2(v,won)
 v.w.tasks++;v.w.score+=won?10:2
 if(activeWorker(v)){v.b.getProperties().getCombatPulse().stop();v.b.getWalkingQueue().reset()}
 })
 x.work.clanwars=x.wars
}
function warClean5(m){
 battle5=null;break5=step5+100
 m.units.forEach(function(v){
 v.war=null
 if(!activeWorker(v))return
 var b=v.b
 if(b.getCommunication().getClan()===m.clans[v.side])b.getCommunication().setClan(null)
 b.getSkullManager().setWilderness(false);b.getSkullManager().setSkullCheckDisabled(false);b.getInterfaceManager().closeOverlay()
 relax(v);reset5(v,25)
 })
}
function competition5(){
 var m=battle5
 if(!m){
 if(step5<break5||step5%10)return
 var pool=crew5('clanwars'),t=last.lw5.targets.clanwars
 if(t>=4&&pool.length===t&&pool.every(function(v){return v.next<=step5}))warOpen5(pool)
 return
 }
 if(m.closed){if(step5>=m.ends)warClean5(m);return}
 var dt=step5-m.started
 if(dt>1120||m.units.some(function(v){return !activeWorker(v)})){warClose5(m,true);return}
 if(!m.lists[0].size()||!m.lists[1].size()||!m.clans[0].getClanWar()){warClose5(m,false);return}
 m.ready=!wall5.get(m.act).isRunning()&&dt>=206
 m.live=m.ready
 if(dt<8||dt%4!==0)return
 m.units.forEach(function(v){
 var b=v.b
 if(!m.lists[v.side].contains(b)||!nearWar5(b,m)||!m.lists[1-v.side].size())return
 var pos=b.getLocation(),ly=pos.getY()-m.base.getY(),lx=pos.getX()-m.base.getX()
 if(!m.live){
 if(Math.abs(ly-64)>6){
 var y=v.side?max(69,ly-15):min(59,ly+15)
 move5(v,m.base.transform(26+v.i%9,y,0),3)
 }
 return
 }
 var targets=Java.from(m.lists[1-v.side].toArray()).filter(function(z){return pvp5(b,z)&&alive2(z)})
 if(!targets.length)return
 targets.sort(function(a,c){return distance(b,a)-distance(b,c)})
 var target=targets[0],hp=b.getSkills().getLifepoints()
 if(hp<=1){if(!v.weak)v.weak=step5;else if(step5-v.weak>8)m.act.death(b,target);return}
 v.weak=0
 if(hp<36&&use5(b,379))b.getSkills().heal(12)
 if(distance(b,target)>14){
 var ty=target.getLocation().getY()-m.base.getY()
 move5(v,m.base.transform(28+v.i%6,ly+max(-14,min(14,ty-ly)),0),2)
 }else attack5(v,target)
 })
}

})()
