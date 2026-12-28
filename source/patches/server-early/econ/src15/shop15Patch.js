// POH workshop. Use the server's own Decoration enum for every flatpack recipe.
;(function(){
 var D=J('content.global.skill.construction.Decoration'),BH=J('content.global.skill.construction.BuildHotspot'),
 BU=J('content.global.skill.construction.BuildingUtils'),RM=J('core.game.world.map.RegionManager'),ID=J('core.cache.def.impl.ItemDefinition'),
 F2=J('kotlin.jvm.functions.Function2'),F3=J('kotlin.jvm.functions.Function3'),IT=J('core.game.node.item.Item'),Nail=J('content.global.skill.construction.NailType')
 var list=[["Chairs",8496,"CRUDE_CHAIR WOODEN_CHAIR ROCKING_CHAIR OAK_CHAIR OAK_ARMCHAIR TEAK_ARMCHAIR MAHOGANY_ARMCHAIR"],
 ["Bookcases",8510,"WOODEN_BOOKCASE OAK_BOOKCASE MAHOGANY_BOOKCASE"],
 ["Drinks barrels",8516,"BASIC_BEER_BARREL CIDER_BARREL ASGARNIAN_ALE_BARREL GREENMANS_ALE_BARREL DRAGON_BITTER_BARREL CHEFS_DELIGHT_BARREL"],
 ["Kitchen tables",8528,"KITCHEN_WOODEN_TABLE KITCHEN_OAK_TABLE KITCHEN_TEAK_TABLE"],
 ["Lecterns",8534,"OAK_LECTERN EAGLE_LECTERN DEMON_LECTERN TEAK_EAGLE_LECTERN TEAK_DEMON_LECTERN MAHOGANY_EAGLE_LECTERN MAHOGANY_DEMON_LECTERN"],
 ["Dining tables",8548,"DINING_TABLE_WOOD DINING_TABLE_OAK DINING_TABLE_CARVED_OAK DINING_TABLE_TEAK DINING_TABLE_CARVED_TEAK DINING_TABLE_MAHOGANY DINING_TABLE_OPULENT"],
 ["Benches",8562,"BENCH_WOODEN BENCH_OAK BENCH_CARVED_OAK BENCH_TEAK BENCH_CARVED_TEAK BENCH_MAHOGANY BENCH_GILDED"],
 ["Beds",8576,"WOODEN_BED OAK_BED LARGE_OAK_BED TEAK_BED LARGE_TEAK_BED FOUR_POSTER GILDED_FOUR_POSTER"],
 ["Clocks",8590,"OAK_CLOCK TEAK_CLOCK GILDED_CLOCK"],
 ["Dressers",8596,"SHAVING_STAND OAK_SHAVING_STAND OAK_DRESSER TEAK_DRESSER FANCY_TEAK_DRESSER MAHOGANY_DRESSER GILDED_DRESSER"],
 ["Wardrobes",8610,"SHOE_BOX OAK_DRAWERS OAK_WARDROBE TEAK_DRAWERS TEAK_WARDROBE MAHOGANY_WARDROBE GILDED_WARDROBE"],
 ["Crystal balls",8624,"CRYSTAL_BALL ELEMENTAL_SPHERE CRYSTAL_OF_POWER"],
 ["Globes",8630,"GLOBE ORNAMENTAL_GLOBE LUNAR_GLOBE CELESTIAL_GLOBE ARMILLARY_SPHERE SMALL_ORREY LARGE_ORREY"],
 ["Telescopes",8644,"TELESCOPE1 TELESCOPE2 TELESCOPE3"],
 ["Cape racks",9843,"OAK_CAPE_RACK TEAK_CAPE_RACK MGANY_CAPE_RACK GILDED_CAPE_RACK MARBLE_CAPE_RACK MAGIC_CAPE_RACK"],
 ["Toy boxes",9849,"OAK_TOY_BOX TEAK_TOY_BOX MAHOGANY_TOY_BOX"],
 ["Magic wardrobes",9852,"OAK_MAGIC_WARDROBE C_OAK_MAGIC_WARDROBE TEAK_MAGIC_WARDROBE C_TEAK_MAGIC_WARDROBE MGANY_MAGIC_WARDROBE GILDED_MAGIC_WARDROBE MARBLE_MAGIC_WARDROBE"],
 ["Armour cases",9859,"OAK_ARMOUR_CASE TEAK_ARMOUR_CASE MGANY_ARMOUR_CASE"],
 ["Treasure chests",9862,"OAK_TREASURE_CHEST TEAK_TREASURE_CHEST MAHOGANY_TREASURE_CHEST"],
 ["Costume boxes",9865,"OAK_COSTUME_BOX TEAK_COSTUME_BOX MAHOGANY_COSTUME_BOX"]]
 var groups=[['Parlour',[0,1]],['Kitchen and dining',[2,3,5,6]],['Study',[4,11,12,13]],['Bedroom',[7,8,9,10]],['Costume room',[14,15,16,17,18,19]]], packs={},installMethod
 for each(var mt in BU.class.getDeclaredMethods())if(String(mt.getName())==='setDecoration'&&mt.getParameterCount()===6){installMethod=mt;mt.setAccessible(true)}
 function item(id){return String(ID.forId(id).getName())}
 function valid(p,o){
  if(!p||!o||!p.isActive()||!o.isActive()||p.isTeleporting()||p.inCombat()||distance(p,o)>4)return false
  var l=o.getLocation(),now=RM.getObject(l.getZ(),l.getX(),l.getY(),o.getId())
  return !!now&&now.isActive()&&now.getId()===o.getId()&&now.getLocation().equals(l)
 }
 function bind(id,op,fn){
  if(IL6.get(id,1,op))return
  var H=Java.extend(F2,{invoke:function(p,o){if(valid(p,o))fn(p,o);return true}})
  IL6.add(id,1,Java.to([op],'java.lang.String[]'),new H())
 }
 function use(id,target,fn){
  if(IL6.get(id,target,1))return
  var H=Java.extend(F3,{invoke:function(p,a,b){
   var o=a.getId()===id?b:a
   if(o.getId()===target&&valid(p,o)&&p.getInventory().getAmount(id)>0)fn(p,o)
   return true
  }})
  IL6.add(id,target,1,new H())
 }
 function menu(p,o,title,labels,cb,page){
  var offset=page||0,short=labels.slice(offset,offset+4)
  if(labels.length>4)short.push(offset+4<labels.length?'More options':'First page')
  if(short.length===1)short.push('Cancel')
  menu9(p,title,short,function(i){
   if(!valid(p,o))return
   if(i===4&&labels.length>4){menu(p,o,title,labels,cb,offset+4<labels.length?offset+4:0);return}
   if(i+offset<labels.length)cb(i+offset)
  })
 }
 function needs(p,msg){msg6(p,msg);return false}
 function qty(a){return a[1]+' x '+item(a[0])}
 function trade(p,req,out,skill,xp){
  var inv=p.getInventory(),items=[],missing=[],full=inv.freeSlots()<1
  for each(var a in req){
   if(inv.getAmount(a[0])<a[1])missing.push(qty(a))
   items.push(new IT(a[0],a[1]))
   if(inv.getAmount(a[0])===a[1]||!ID.forId(a[0]).isStackable())full=false
  }
  if(missing.length)return needs(p,'You still need '+missing.join(', ')+'.')
  if(full&&(!ID.forId(out).isStackable()||inv.getAmount(out)<1))return needs(p,'Make space for the finished item.')
  if(!inv.remove(Java.to(items,'core.game.node.item.Item[]')))return false
  if(!inv.add(new IT(out,1),false)){
   for each(var it in items)inv.add(new IT(it.getId(),it.getAmount()),false)
   return false
  }
  p.getSkills().addExperience(skill,xp)
  p.animate(BU.BUILD_MID_ANIM)
  msg6(p,'You made '+item(out)+'.')
  return true
 }
 function cap(o){return [20,40,60,80,99][o.getId()-13704]||0}
 function recipe(d){
  var req=[]
  for each(var mat in d.getItems())req.push([mat.getId(),mat.getAmount()])
  return req
 }
 function build(p,o,t){
  if(!valid(p,o))return false
  var d=t.d,level=d.getLevel(),inv=p.getInventory()
  if(level>cap(o))return needs(p,'A higher workbench tier is required for this flatpack.')
  if(level>p.getSkills().getLevel(22))return needs(p,'You need level '+level+' Construction.')
  var req=recipe(d),n=d.getNailAmount()
  for each(var id in d.getTools())if(!inv.getAmount(id))return needs(p,'You need a '+item(id)+'.')
  if(n>0){
   var type=Nail.get(p,n)
   if(!type)return needs(p,'You need '+n+' nails of the same type.')
   req.push([type.getItemId(),n])
  }
  return trade(p,req,t.out,22,d.getExperience())
 }
 function show(p,o){
  menu(p,o,'Flatpacks up to level '+cap(o),groups.map(function(g){return g[0]}),function(j){
   var gr=groups[j]
   menu(p,o,gr[0],gr[1].map(function(n){return list[n][0]}),function(k){
    var entry=list[gr[1][k]]
    menu(p,o,entry[0],entry[2].map(function(t){return t.d.getLevel()+' - '+item(t.out)}),function(b){
     var t=entry[2][b],d=t.d,r=recipe(d).map(qty)
     if(d.getNailAmount()>0)r.push(d.getNailAmount()+' nails')
     msg6(p,'Hammer, saw and '+r.join(', ')+'.')
     menu(p,o,item(t.out),['Make one flatpack','Cancel'],function(a){if(a===0)build(p,o,t)})
    })
   })
  })
 }
 function install(p,o,t){
  if(!installMethod||!valid(p,o))return false
  var hm=p.getHouseManager(),inv=p.getInventory()
  if(!hm.isInHouse(p)||!hm.isBuildingMode())return needs(p,'Enter your own house in building mode first.')
  var l=o.getLocation(),room=hm.getRoom(l),hot=hm.getHotspot(o)
  if(!room||!hot||hot.getDecorationIndex()!==-1)return false
  var bh=hot.getHotspot(),k=bh.getDecorationIndex(t.d)
  if(k<0||bh.getObjectId(hm.getStyle())!==o.getId()||bh.getDecorations()[k]!==t.d)return false
  if(!inv.remove(new IT(t.out,1)))return false
  try{
   var region=hm.getHouseRegion()
   installMethod.invoke(null,Java.to([p,region,room,hot,o,t.d],'java.lang.Object[]'))
  }finally{if(hot.getDecorationIndex()!==k)inv.add(new IT(t.out,1),false)}
  if(hot.getDecorationIndex()!==k)return false
  p.animate(BU.BUILD_MID_ANIM)
  msg6(p,'You assemble the flatpack.')
  return true
 }
 list.forEach(function(v){
  v[2]=v[2].split(' ').map(function(n,j){var t={d:D.valueOf(n),out:v[1]+j*(v[1]<9000?2:1)};packs[n]=t;return t})
 })
 for each(var b in BH.values()){
  var decs=b.getDecorations()
  if(decs)for each(var dv in decs)if(dv&&packs[String(dv.name())]){
   ;(function(t,slot){if(slot>0)use(t.out,slot,function(p,o){install(p,o,t)})})(packs[String(dv.name())],b.getObjectId())
  }
 }
 for(var bi=13704;bi<=13708;bi++)bind(bi,'work-at',show)
 var emblems=[['Steel full helm',38,37,13716,[[1157,1]],8682],['Rune full helm',38,37,13716,[[1163,1]],8464],['Steel kiteshield',43,40,13717,[[1193,1]],8746],['Rune kiteshield',43,40,13717,[[1201,1]],8714],['Banner',48,42,13718,[[960,1],[8790,1]],8650]]
 function paint(p,o,v,crest){
  if(!valid(p,o)||o.getId()<v[3]||o.getId()>13718)return false
  if(!crest||p.getHouseManager().getCrest()!==crest)return needs(p,'Ask the herald about your family crest.')
  if(p.getSkills().getLevel(12)<v[1])return needs(p,'You need level '+v[1]+' Crafting.')
  return trade(p,v[4],v[5]+crest.ordinal()*2,12,v[2])
 }
 function herald(p,o,v){
  var crest=p.getHouseManager().getCrest()
  if(!crest)return needs(p,'Ask the herald about your family crest.')
  msg6(p,'Crest - '+crest.getName()+'. Materials - '+v[4].map(qty).join(', ')+'. This is permanent.')
  menu(p,o,v[0],['Apply my crest','Cancel'],function(k){if(k===0)paint(p,o,v,crest)})
 }
 for(var a=13716;a<=13718;a++){
  bind(a,a===13716?'make-helmet':'use',function(p,o){
   var opts=emblems.filter(function(v){return v[3]<=o.getId()})
   menu(p,o,'Family crest',opts.map(function(v){return v[0]}),function(i){herald(p,o,opts[i])})
  })
  emblems.forEach(function(v){if(a>=v[3])v[4].forEach(function(t){use(t[0],a,function(p,o){herald(p,o,v)})})})
 }
 // From the common workshop salvage pool. The existing paid repairs are untouched.
 var repairs=[[687,13713,9,8,[53,882,884,886,888]],[689,13713,12,14,[1379,1381,1383,1385,1387]],[686,13714,13,25,[1277,1279,1281,1283,1285,1291,1293,1295,1297,1299]],[697,13715,13,25,[1117,1115,1119,1125,1121]],[698,13715,13,25,[1075,1067,1069,1077,1071]]]
 repairs.forEach(function(r){
  for(var id=r[1];id<=13715;id++)use(r[0],id,function(p,o){
   var pool=r[4]
   trade(p,[[r[0],1]],pool[Math.floor(Math.random()*pool.length)],r[2],r[3])
  })
 })
})()

