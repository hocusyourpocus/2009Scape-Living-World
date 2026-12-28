
// Thessalia: the native NPC trade option and her "buy some clothes" dialogue
// converge on store 60. Keep the original store, services and inventory intact.
;(function(){
 var shops21=J('core.game.shops.Shops'),Store21=J('core.game.shops.Shop'),Line21=J('core.game.shops.ShopItem')
 var key21=J('java.lang.Integer'),repo21=J('core.game.world.repository.Repository'),attempts21=0
 var classics=[1038,1040,1042,1044,1046,1048,1050,1037,1053,1055,1057]
 // Use the wearable (not display-only) chicken outfit and standard event IDs.
 var seasonal=[6856,6857,6858,6859,6860,6861,6862,6863,10507,
  14595,14603,14602,14605,14596,9920,9925,9924,9923,9922,9921,
  11789,14076,14077,14081,14078,14079,14080,11021,11020,11022,11019,
  12645,4565,4566,14654]
 function page21(label,cost,ids){
  var stock=ids.map(function(id){return new Line21(id,2,100)})
  var store=new Store21("Thessalia's "+label,Java.to(stock,'core.game.shops.ShopItem[]'),false,995,false,false)
  store.rarePrice21=cost
  if(store.rarePrice21!==cost)throw Error('Shop price support missing')
  return store
 }
 function atShop21(p,n){return n&&n.isActive()&&n.getId()===548&&p.isActive()&&distance(p,n)<=2}
 function init21(){
  var all=shops21.getShopsById(),base=shops21.getShopsByNpc().get(key21.valueOf(548))
  if(!base||base!==all.get(key21.valueOf(60)))return false
  if(base.rareMenu21)return true
  var cid=key21.valueOf(210548),sid=key21.valueOf(210549)
  if(all.containsKey(cid)||all.containsKey(sid))throw Error('Shop ID already used')
  var original=null,it=repo21.getNpcs().iterator()
  while(it.hasNext()){var n=it.next();if(n&&n.getId()===548){original=n;break}}
  if(!original)return false
  var classic=page21('Classic Rares',100000,classics),special=page21('Seasonal Rares',10000,seasonal)
  var Choose21=Java.extend(J('java.util.function.Predicate'),{test:function(p){
   try{
    if(p.isArtificial())return false
    if(!atShop21(p,original))return false
    return menu9(p,"Thessalia's Fine Clothes",['Fine clothes','Classic rares (100,000 coins each)','Seasonal rares (10,000 coins each)','No, thank you.'],function(i){
     if(i===3)return
     if(!atShop21(p,original)){p.sendMessage('Please speak to Thessalia again.');return}
     if(i===0)base.openDirect21(p)
     else if(i===1||i===2)(i===1?classic:special).openFor(p)
    })
   }catch(e){err2('Thessalia',e);return false}
  }})
  // Register with the normal shop restocker. Other merchants retain their own prices.
  all.put(cid,classic);all.put(sid,special)
  base.rareMenu21=new Choose21()
  log('Thessalia: '+classics.length+' classic and '+seasonal.length+' seasonal rares')
  return true
 }
 var Start21=Java.extend(Pulse,{pulse:function(){
  try{if(init21())return true;if(++attempts21<60)return false;log('Thessalia shop unavailable')}
  catch(e){err2('Thessalia-setup',e)}
  return true
 }})
 GW.getPulser().submit(new Start21(1))
})()

