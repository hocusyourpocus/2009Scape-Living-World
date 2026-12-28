// Resolve only the two known static multi-layer sites. Leave room data,
// collision, object indexes, default decorations and unrelated packets alone.
const fs=require('fs'),crypto=require('crypto'),read=require('../econ/read')
let r=read('../trade19/Packet19')
const sha=b=>crypto.createHash('sha256').update(b).digest('hex')
function ensure(b){if(!b)throw Error('Unexpected V10.1 packet format')}
ensure(sha(r.b)==='014464ed0a7bbe8a6f53954c3485cd0ab530f0128f45211fe244a2cfeae6e441')
const hex=s=>Buffer.from(s,'hex'),cat=(...a)=>Buffer.concat(a),u2=x=>{let b=Buffer.alloc(2);b.writeUInt16BE(x);return b},u4=x=>{let b=Buffer.alloc(4);b.writeUInt32BE(x);return b}
const extra=[],methods=[],add=b=>{let n=r.N+extra.length;extra.push(b);return u2(n)},utf=s=>{let i=r.c.indexOf(s);return i>=0?u2(i):add(cat(hex('01'),u2(s.length),Buffer.from(s)))},cls=s=>add(cat(hex('07'),utf(s)))
function ref(c,n,s){return add(cat(hex('0a'),c,add(cat(hex('0c'),utf(n),utf(s)))))}
const attr=(n,b)=>cat(utf(n),u4(b.length),b)
function method(n,s,code,max,locals,targets=[]){
 const frames=[]
 let prev=-1
 for(const t of targets){let d=t-prev-1;frames.push(d<=63?Buffer.from([d]):cat(hex('fb'),u2(d)));prev=t}
 let a=frames.length?cat(u2(1),attr('StackMapTable',cat(u2(frames.length),...frames))):u2(0)
 let ca=attr('Code',cat(u2(max),u2(locals),u4(code.length),code,u2(0),a))
 methods.push(cat(u2(10),utf(n),utf(s),u2(1),ca))
 return ref(u2(2),n,s)
}
const step=0x58a,sc='Lcore/game/node/scenery/Scenery;',loc='Lcore/game/world/map/Location;',pkt='core/net/packet/in/Packet$UseWithScenery'
const getId=ref(u2(0xa9),'getSceneryId','()I'),init=ref(u2(step),'<init>','(I'+loc+'II)V'),newloc=ref(u2(0x4cd),'<init>','(III)V')
const active=ref(u2(step),'isActive','()Z'),setActive=ref(u2(step),'setActive','(Z)V'),render=ref(u2(step),'setRenderable','(Z)V')
let buf=[],labels={},fix=[]
function emit(...bs){buf.push(...bs.map(s=>typeof s==='string'?hex(s):s))}
function mark(name){labels[name]=cat(...buf).length}
function j(op,name){fix.push([cat(...buf).length,name]);emit(op,'0000')}
function spot(z,x,y,id,top,skip){
 emit('1a',z?'04':'03');j('a0',skip)
 for(let [v,n] of [['1b',x],['1c',y],['1d',id]]){emit(v,'11',u2(n));j('a0',skip)}
 const scene='1a1b1cb80512'
 emit(scene);j('c6','standard')
 emit(scene,'b6',active);j('99','standard')
 emit(scene,'b6068b11',u2(top));j('a0','standard')
 emit('bb058a591d','bb04cd591b1c1a','b7',newloc,'100a03b7',init,'5904b6',setActive,'5904b6',render,'b0')
}
spot(0,2714,3495,2783,25761,'second')
mark('second');spot(1,3115,9323,11008,11376,'standard')
mark('standard');emit('1504');j('99','use')
emit('1a1b1c1db80715b0');mark('use');emit('1a1b1cb80512b0')
let code=cat(...buf);for(const [at,name] of fix)code.writeInt16BE(labels[name]-at,at+1)
let choose=method('workshopLookup20','(IIIII)'+sc,code,9,5,Object.values(labels))
let direct=method('workshopScenery20','(IIII)'+sc,cat(hex('1a1b1c1d04b8'),choose,hex('b0')),5,4)
let used=method('workshopItem20','(L'+pkt+';)'+sc,cat(hex('2ab6067fb604dab604dd2ab606812ab606822ab6'),getId,hex('03b8'),choose,hex('b0')),5,1)
let sa=r.methods.find(m=>m.name==='processSceneryAction'),sw=r.methods.find(m=>m.name==='processUseWith')
ensure(sa.code.subarray(24,27).equals(hex('b80715')));direct.copy(sa.code,25)
ensure(sw.code.subarray(234,264).equals(hex('2bc000a9b6067fb604dab604dd2bc000a9b606812bc000a9b60682b80512')))
sw.code.fill(0,238,264);cat(hex('b8'),used).copy(sw.code,238)
r.b.writeUInt16BE(r.b.readUInt16BE(r.methodCount)+methods.length,r.methodCount)
let out=cat(r.b.subarray(0,8),u2(r.N+extra.length),r.b.subarray(10,r.cpEnd),...extra,r.b.subarray(r.cpEnd,r.last),...methods,r.b.subarray(r.last))
fs.writeFileSync('Packet20.class',out)
console.log('Workshop lookup methods:',sha(out))

