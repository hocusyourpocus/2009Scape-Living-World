// Keep the native Pikkupstix dialogue, quest check, restocking and original lines.
;(function(){
 var J=Java.type, GW=J('core.game.world.GameWorld'), P=J('core.game.system.task.Pulse')
 var Shops=J('core.game.shops.Shops'), Shop=J('core.game.shops.Shop'), Row=J('core.game.shops.ShopItem')
 var K=java.lang.Integer, shop=K.valueOf(141), owner=K.valueOf(6971)
 var primary=[12158,12159,12160,12163], other=[12168,12164,12165,12166,12167,12161,12162]
 var materials=[2859,2138,6291,3363,440,6319,1783,3095,2134,3138,6032,10033,3325,12156,1519,2349,6010,249,12153,2351]
 function install(){
  var shops=Shops.getShopsById(), npcs=Shops.getShopsByNpc(), old=shops.get(shop)
  if(!old||!npcs.get(owner))return false
  if(npcs.get(owner)!==old||String(old.getTitle())!=="Pikkupstix's Summoning Shop")throw Error('Unexpected shop binding')
  var rows=Java.from(old.getStock()), present={}
  rows.forEach(function(r){present[r.getItemId()]=true})
  if(!present[12155]||!present[12183])throw Error('Missing stock')
  var initial=rows.length
  function add(id,n,t){
   if(!present[id])rows.push(new Row(id,n,t))
   present[id]=true
  }
  primary.forEach(function(i){add(i,5000,10)})
  other.forEach(function(i){add(i,1000,20)})
  materials.forEach(function(i){add(i,250,30)})
  if(rows.length>40)throw Error('No room for all pouch ingredients')
  if(rows.length===initial)return true
  var next=new Shop(old.getTitle(),Java.to(rows,'core.game.shops.ShopItem[]'),old.getGeneral(),old.getCurrency(),old.getHighAlch(),old.getForceShared())
  shops.put(shop,next);npcs.put(owner,next)
  print('[Summoning] Pikkupstix now stocks '+rows.length+' items')
  return true
 }
 var tries=90
 var Boot=Java.extend(P,{pulse:function(){
  try{if(install())return true;if(--tries>0)return false;print('[Summoning] Startup timed out')}
  catch(e){print('[Summoning] Shop unchanged '+e+' '+e.stack)}
  return true
 }})
 GW.getPulser().submit(new Boot(1))
})()
