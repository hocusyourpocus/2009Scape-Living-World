var wm=J('java.lang.Integer')
function mapOb(l){var chunk=RM.getRegionChunk(l);if(!chunk)return []
 var objects=chunk.getObjects(l.getX()%8,l.getY()%8);return objects?Java.from(objects).filter(function(o){return o&&o.getId()>=0}):[]}
function flags(l){return RM.getClippingFlag(l)}
function trip(a,b){var path=PF.find(a,b),pt=path.getPoints().peekLast();return !!(pt&&pt.getX()===b.getX()&&pt.getY()===b.getY()&&path.isSuccessful())}
function walkable(l){return RM.isLandscape(l)&&!(flags(l)&0x12c0100)}
function nearTile(stand,dest,start,sx,sy,flag){
 var a=stand,x=a.getX(),y=a.getY(),z=a.getZ()
 var r={x:x,y:y,mask:flags(a),targetMask:flags(dest),land:RM.isLandscape(a),stand:walkable(a),interaction:false,clear:false,inbound:null}
 var dx=dest.getX()-x,dy=dest.getY()-y
 var bits=dx===1?[8,128]:dx===-1?[128,8]:dy===1?[2,32]:[32,2]
 r.interaction=PF.canInteract(x,y,1,start.getX(),start.getY(),sx,sy,flag,z,clip)
 r.clear=!(r.mask&bits[0])&&!(r.targetMask&bits[1])
 if(r.interaction&&r.clear&&r.stand){
  var dirs=[[1,0],[0,1],[-1,0],[0,-1]]
  for(var it=0;it<dirs.length;it++){
   var q=a.transform(dirs[it][0],dirs[it][1],0)
   if(!walkable(q))continue
   if(trip(q,a)&&trip(a,q)){r.inbound=[q.getX(),q.getY()];break}
  }
 }
 return r
}
function vars(id){
 var def=SD.forId(id),opts=Java.from(def.getOptions()||[]).filter(function(q){return !!q}).map(function(q){return String(q).toLowerCase()})
 return {id:id,name:String(def.getName()),opt:opts,handlers:opts.map(function(q){return handler(id,q)}),links:use(id),bar:!!IL.get(2351,id,1),ore:!!IL.get(440,id,1)}
}
var report=[]
function packetStation(a){
 var x=a.x,y=a.y,z=a.z,l=spot(x,y,z),r=a.rotation
 RG.load(RM.forId((x>>6)*256+(y>>6)))
 var base=SD.forId(a.base),w=r%2?base.getSizeY():base.getSizeX(),h=r%2?base.getSizeX():base.getSizeY(),face=base.getWalkingFlag()
 if(r)face=((face<<r)&15)+(face>>(4-r))
 var obs=mapOb(l),match=obs.filter(function(v){return v.getId()===a.base}),sub=RM.getObject(l),o=match[0]
 var row={a:a,w:w,h:h,walking:face,primary:get(sub),all:obs.map(get),active:!!(o&&o.isActive()),variants:a.variants.map(vars),tiles:[]}
 if(o)row.observed=[o.getSizeX(),o.getSizeY(),o.getRotation(),o.getType()]
 for(var dx=0;dx<w;dx++){
  row.tiles.push(nearTile(l.transform(dx,-1,0),l.transform(dx,0,0),l,w,h,face))
  row.tiles.push(nearTile(l.transform(dx,h,0),l.transform(dx,h-1,0),l,w,h,face))
 }
 for(var dy=0;dy<h;dy++){
  row.tiles.push(nearTile(l.transform(-1,dy,0),l.transform(0,dy,0),l,w,h,face))
  row.tiles.push(nearTile(l.transform(w,dy,0),l.transform(w-1,dy,0),l,w,h,face))
 }
 report.push(row)
}
for each(var row0 in s0){try{packetStation(row0)}catch(e){print('FAIL_STATION',row0.base,row0.x,row0.y,e,e.stack)}}
save('report.json',report)
print('REPORT',report.length)

