// Apply against the two original V10.1 bot classes in this directory.
const fs=require('fs'),crypto=require('crypto'),read=require('../econ/read')
const hex=s=>Buffer.from(s,'hex'),cat=(...p)=>Buffer.concat(p),u2=n=>{let b=Buffer.alloc(2);b.writeUInt16BE(n);return b},u4=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
function check(v,msg='unexpected V10.1 class'){if(!v)throw Error(msg)}
const N='core/game/node/Node',P='core/game/node/entity/player/Player',L='core/game/world/map/Location',R='core/game/world/map/RegionManager',S='core/game/node/scenery/Scenery',F='core/game/world/map/path/Pathfinder'
const desc=c=>'L'+c+';',loc=desc(L),nd=desc(N)
const digest=b=>crypto.createHash('sha256').update(b).digest('hex').toUpperCase()
function build(name,oldHash,smelt){
 const r=read(name),full='content/global/bots/'+name,extra=[],replacement=[]
 check(digest(r.b)===oldHash && r.show(2)===full)
 function add(b){let i=r.N+extra.length;extra.push(b);return u2(i)}
 function utf(s){let j=r.c.indexOf(s);if(j>0)return u2(j);let b=Buffer.from(s);return add(cat(hex('01'),u2(b.length),b))}
 function type(s){return add(cat(hex('07'),utf(s)))}
 function call(c,n,d){let ref=type(c),sig=add(cat(hex('0c'),utf(n),utf(d)));return add(cat(hex('0a'),ref,sig))}
 function attr(n,b){return cat(utf(n),u4(b.length),b)}
 const current=call(P,'getLocation','()'+loc),target=call(N,'getLocation','()'+loc),face=call(P,'faceLocation','('+loc+')Z')
 const flags=call(R,'getClippingFlag','('+loc+')I'),clip=add(cat(hex('03'),u4(smelt?0x12c0108:0x12c0100)))
 const method=smelt?'atFalador20':'atAnvil20',signature=smelt?'()'+nd:'('+desc(P)+nd+')Z'
 const invoke=call(full,method,signature)
 const m=r.methods.find(m=>m.name===(smelt?'tick':'pulse')),out=[],jump=[],labels={}
 const inst=(...ps)=>out.push(...ps.map(p=>typeof p==='string'?hex(p):p))
 const dest=n=>labels[n]=cat(...out).length
 const branch=(op,n)=>{let j=cat(...out).length;inst(op,'0000');jump.push([j,n])}
 let stack,locals,frames
 if(smelt){
  const eq=call(L,'equals','(III)Z'),create=call(L,'create','(III)'+loc),furnace=call(R,'getObject','(III)'+desc(S)),id=call(N,'getId','()I'),edge=call(R,'getClippingFlag','(III)I')
  const bot='2ab400a7',stand=cat(hex('11'),u2(2975),hex('11'),u2(3369),hex('03')),west=cat(hex('03'+'11'),u2(2976),hex('11'),u2(3369))
  inst(bot,'b6',current,'4c','2b',stand,'b6',eq);branch('9a','standing')
  inst('2ab40088',stand,'b8',create,'b600df01b0')
  dest('standing')
  // Check the standing tile and both faces of the shared edge.
  inst('2b','b8',flags,'13',clip,'7e');branch('9a','fail')
  inst(west,'b8',edge,'1100807e');branch('9a','fail')
  inst('03','11',u2(2976),'11',u2(3368),'b8',furnace,'4d2c');branch('c6','fail')
  inst('2c','b6',id,'11',u2(11666));branch('a0','fail')
  inst(bot,'11',u2(2976),'11',u2(3369),'03','b8',create,'b6',face,'572cb0')
  dest('fail');inst('01b0')
  frames=cat(u2(2),hex('fc'),u2(labels.standing),hex('07'),type(L),hex('fb'),u2(labels.fail-labels.standing-1))
  stack=5;locals=3
  // Keep original ore, quest, inventory, banking, and GE code. The initial
  // route ends at the western opening, and both operations check again here.
  check(m.code.readUInt16BE(875)===2974)
  m.code.writeUInt16BE(2975,875)
  for(const off of [911,1006]){
   check(m.code.subarray(off,off+12).equals(hex('2ab40088112d9204b6011f4c')))
   cat(hex('2ab7'),invoke,hex('594cc6'),u2(1493-off-6),hex('000000')).copy(m.code,off)
  }
 }else{
  const x=call(L,'getX','()I'),y=call(L,'getY','()I'),z=call(L,'getZ','()I'),active=call(N,'isActive','()Z'),found=call(R,'getObject','('+loc+')'+desc(S)),near=call(F,'canInteractSized','(IIIIIIIIII)Z')
  inst('2ab6',current,'4d2bb6',target,'4e')
  inst('2bb6',active);branch('99','fail')
  inst('2db8',found,'2b');branch('a6','fail')
  inst('2cb6',z,'2db6',z);branch('a0','fail')
  inst('2cb8',flags,'13',clip,'7e');branch('9a','fail')
  inst('2cb6',x,'2cb6',y,'04042db6',x,'2db6',y,'0404032cb6',z,'b8',near);branch('99','fail')
  inst('2a2db6',face,'5704ac')
  dest('fail');inst('03ac')
  frames=cat(u2(1),hex('fd'),u2(labels.fail),hex('07'),type(L),hex('07'),type(L))
  stack=10;locals=4
  // An out-of-range pulse should finish so the normal selector can replan.
  check(m.code.length===75&&m.code.subarray(11,18).equals(hex('b60027b6002d57')))
  cat(hex('b8'),invoke,hex('99'),u2(73-14),hex('00')).copy(m.code,11)
  // The native reward consumes a bar and uses THIS id for the product.
  // SmithingType.TYPE_ARROW_TIP applies the standard 15 per bar.
  check(m.code[43]===17 && m.code.readUInt16BE(44)===2353)
  m.code.writeUInt16BE(41,44)
  const map=attr('StackMapTable',cat(u2(1),hex('fb'),u2(73)))
  const len=r.b.readUInt32BE(m.off-4),end=m.off+len,p=m.off+8+m.code.length
  check(r.b.readUInt16BE(p)===0&&r.b.readUInt16BE(p+2)===2)
  r.b.writeUInt16BE(3,p+2);r.b.writeUInt32BE(len+map.length,m.off-4)
  replacement.push([end,map])
 }
 const body=cat(...out)
 for(const [a,n] of jump)body.writeInt16BE(labels[n]-a,a+1)
 const methodCode=attr('Code',cat(u2(stack),u2(locals),u4(body.length),body,u2(0),u2(1),attr('StackMapTable',frames)))
 const helper=cat(u2(smelt?2:10),utf(method),utf(signature),u2(1),methodCode)
 r.b.writeUInt16BE(r.b.readUInt16BE(r.methodCount)+1,r.methodCount)
 replacement.push([r.last,helper])
 let seq=[r.b.subarray(0,8),u2(r.N+extra.length),r.b.subarray(10,r.cpEnd),...extra],prev=r.cpEnd
 for(const [i,b] of replacement){seq.push(r.b.subarray(prev,i),b);prev=i}
 const result=cat(...seq,r.b.subarray(prev))
 const file='patched/'+full+'.class';fs.mkdirSync('patched/content/global/bots',{recursive:true});fs.writeFileSync(file,result)
 check(read('patched/'+full).methods.slice(-1)[0].name===method)
 return {path:full+'.class',before:oldHash,after:digest(result)}
}
let records=[build('CannonballSmelter','EE85F596F6FB08A0984BD0A445BBEEAEA06BEDDBDB4CD8A4666A0FB11B5710B7',true),build('VarrockSmither$tick$1','23E6B654684C263B820B9C6139757F85A32DDE5D1039FA023CAAEC1C5D3E72E1',false)]
// The steel arrow tips recipe starts at level 35, not level 33.
const level=read('VarrockSmither'),before=digest(level.b),path='content/global/bots/VarrockSmither.class'
check(before==='8547AC2CE12A042C2F9A8814672AF7A8CF51F6DCCB8B896819B64CA905AA234E')
const init=level.methods.find(a=>a.name==='<init>').code
check(init.subarray(29,33).equals(hex('10211063')))
init[30]=35
fs.writeFileSync('patched/'+path,level.b)
records.push({path,before,after:digest(level.b)})
fs.writeFileSync('native20.json',JSON.stringify(records,null,2));console.log(records)
