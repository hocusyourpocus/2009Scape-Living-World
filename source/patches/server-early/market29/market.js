 // The GE stock is independent of each original storefront. Only Turael uses native shared stock.
 var counters=[
  {x:3158,id:545,key:290100,label:'Crafting Supplies',skill:'Crafting',
   tips:['Use a needle and thread on leather to make armour.','Use a chisel to cut gems for jewellery.'],
   rows:[[1733,50],[1734,1000],[1755,50],[1592,20],[1597,20],[1595,20],[1599,20],[2976,20],[5523,20],[9434,20],[11065,20],[1785,20],[1783,100]]},
  {x:3161,id:4251,key:290101,label:'Farming Supplies',skill:'Farming',
   tips:['I stock every seed up to level 10 Farming.','Allotments need 3 seeds, hops need 4.','Use 1 seed in a flower, herb or bush patch.'],rows:goods},
  {x:3164,id:8273,key:159,label:'Slayer Equipment',skill:'Slayer'},
  {x:3167,id:558,key:290103,label:'Fishing Supplies',skill:'Fishing',
   tips:['Use bait with a fishing rod and feathers with a fly rod.','A small net needs no bait.'],
   rows:[[303,30],[305,30],[307,30],[309,30],[311,30],[301,30],[313,1000],[314,1000]]},
  {x:3170,id:594,key:290104,label:'Mining Supplies',skill:'Mining',
   tips:['Use a pickaxe to mine copper and tin.','Smelt one of each at a furnace for a bronze bar.'],
   rows:[[1265,20],[1267,20],[1269,20],[1273,20],[1271,20],[1275,20],[2347,30]]}
 ]
 function openCounters(index,trade0,talk0){
  if(!index.get(K.valueOf(159)))throw Error('Missing Slayer shop')
  var D=J('core.game.world.map.Direction')
  counters.forEach(function(c){
   if(!c.rows)return
   if(index.containsKey(K.valueOf(c.key)))throw Error('Shop ID in use '+c.key)
   if(c.id!==id&&(IL.get(c.id,2,'trade')||IL.get(c.id,2,'talk-to')))throw Error('Interaction conflict '+c.id)
   var rows=c.rows.map(function(r){return new Row(r[0],r[1],100)})
   c.shop=new Shop(c.label,Java.to(rows,'core.game.shops.ShopItem[]'),false,995,false,false)
  })
  counters.forEach(function(c){
   if(c.rows&&c.id!==id){
    bind('trade',trade0,trade,c.id)
    bind('talk-to',talk0,talk,c.id)
   }
   c.home=new L(c.x,3503,0)
   var n=N.create(c.id,c.home,D.SOUTH,empty)
   n.setNeverWalks(true);n.setWalks(false);n.setWalkRadius(0);n.setRespawn(false);n.init()
   n.setWalks(false);n.setNeverWalks(true);n.setWalkRadius(0)
   if(c.rows){index.put(K.valueOf(c.key),c.shop);registered.put(n,c)}
  })
  print('[Exchange] '+counters.length+' skill merchants on the north side')
 }
