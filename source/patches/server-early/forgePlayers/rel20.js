const fs=require('fs'),read=require('../econ/read'),crypto=require('crypto')
const r=read('api/RellekkaZone'),m=r.methods.find(x=>x.name==='interact')
function check(x){if(!x)throw Error('unexpected RellekkaZone build')}
const digest=b=>crypto.createHash('sha256').update(b).digest('hex')
check(digest(r.b)==='c625b92f00cd8d22765eb545655fc75d391fb64bb3b8973c074fc370f68baa68')
const hex=s=>Buffer.from(s,'hex'),cat=(...args)=>Buffer.concat(args),u=x=>{let b=Buffer.alloc(2);b.writeUInt16BE(x);return b},l=x=>{let b=Buffer.alloc(4);b.writeUInt32BE(x);return b}
let names=[]
function add(b){let i=r.N+names.length;names.push(b);return u(i)}
function utf(s){let b=Buffer.from(s,'ascii');return add(cat(hex('01'),u(b.length),b))}
function clazz(name){return add(cat(hex('07'),utf(name)))}
function nt(name,sig){return add(cat(hex('0c'),utf(name),utf(sig)))}
function ref(c,n,sig,t='0a'){return add(cat(hex(t),c,nt(n,sig)))}
const player='core/game/node/entity/player/Player',node='core/game/node/Node',quest='content/data/Quests',repo='core/game/node/entity/player/link/quest/QuestRepository'
const scenery=clazz('core/game/node/scenery/Scenery')
const cQuest=clazz(quest),cRepo=clazz(repo)
const getRepo=ref(u(14),'getQuestRepository','()L'+repo+';'),frem=ref(cQuest,'THE_FREMENNIK_TRIALS','L'+quest+';','09'),complete=ref(cRepo,'isComplete','(L'+quest+';)Z')
const id='restrictedForge20',desc='(L'+player+';L'+node+';)Z'
const call=ref(u(r.b.readUInt16BE(r.cpEnd+2)),id,desc)
function attr(i,b){return cat(u(i),l(b.length),b)}
function method(access,name,sig,bytes,max,locals,frames){
 let prev=-1
 const tags=frames.map(pc=>{let delta=pc-prev-1;prev=pc;check(delta>=0&&delta<64);return Buffer.from([delta])})
 const stack=attr(80,cat(u(tags.length),...tags))
 return cat(u(access),utf(name),utf(sig),u(1),attr(57,cat(u(max),u(locals),l(bytes.length),bytes,u(0),u(1),stack)))
}
function emitter(){
 let bytes=Buffer.alloc(0),labels={},fixes=[]
 const out={
  add(...a){bytes=cat(bytes,...a.map(x=>typeof x==='string'?hex(x):x));return out},
  branch(op,to){fixes.push([bytes.length,to]);return out.add(op,'0000')},
  label(name){labels[name]=bytes.length;return out},
  build(access,name,sig,max,locals){for(let [i,key] of fixes){check(key in labels);bytes.writeInt16BE(labels[key]-i,i+1)}return method(access,name,sig,bytes,max,locals,Object.values(labels))}
 }
 return out
}
// Rellekka's lock branch also covers spinning, weaving and other activities.
// Retain the original message and denial path for those other object IDs.
const orig=m.code.subarray(108,127)
check(orig.toString('hex')==='19042cb60010b60011ba00120000b6001304ac')
const deny=emitter()
 .add('2bc1',scenery).branch('99','locked')
 .add('2bb6000f1110d0').branch('9f','quest')
 .add('2bb6000f1110d2').branch('a0','locked')
 .label('quest').add('2ab6',getRepo,'b2',frem,'b6',complete).branch('99','locked')
 .add('03ac')
 .label('locked').add('2a2b',Buffer.from(orig.subarray(3)))
 .build(10,id,desc,2,2)
const guard=emitter()
 .add('2dc1',scenery).branch('99','pass')
 .add('2db6000f1110d0').branch('9f','station')
 .add('2db6000f1110d2').branch('a0','pass')
 .label('station').add('2b2db8',call,'ac')
 .label('pass').add('03ac')
 .build(1,'handleUseWith','(L'+player+';Lcore/game/node/item/Item;L'+node+';)Z',2,4)
const replace=cat(hex('19042cb8'),call,Buffer.alloc(12),hex('ac'))
check(replace.length===orig.length)
replace.copy(m.code,108)
r.b.writeUInt16BE(r.b.readUInt16BE(r.methodCount)+2,r.methodCount)
const out=cat(r.b.subarray(0,8),u(r.N+names.length),r.b.subarray(10,r.cpEnd),...names,r.b.subarray(r.cpEnd,r.last),deny,guard,r.b.subarray(r.last))
fs.writeFileSync('RellekkaZone.class',out);console.log('patched',digest(out),out.length)

