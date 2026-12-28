// Run with Node from re17. Reads the V8 AntiMacro.class supplied as argv[2].
// Adds one optional handler. Retains original scheduling, NPC and reward logic.
const fs = require('fs'), crypto = require('crypto'), assert = require('assert/strict'), read = require('../read')
const r = read((process.argv[2]||'../econ/disp17/AntiMacro').replace(/\.class$/,''))
const b = r.b
assert.equal(crypto.createHash('sha256').update(b).digest('hex'),'3252b012cc2d5c42c7f6dba660402e718eda5f081d0ba9bd568fb3f9a66d7307')
const concat=(...p)=>Buffer.concat(p.map(v=>Buffer.isBuffer(v)?v:Buffer.from(Array.isArray(v)?v:[v])))
const u2=n=>{let a=Buffer.alloc(2);a.writeUInt16BE(n);return a}
const u4=n=>{let a=Buffer.alloc(4);a.writeUInt32BE(n);return a}
const cp=[]
function entry(tag,...v){cp.push(concat(tag,...v));return r.N+cp.length-1}
const utf=s=>entry(1,u2(Buffer.byteLength(s)),Buffer.from(s))
const cl=s=>entry(7,u2(utf(s)))
const nt=(a,b)=>entry(12,u2(a),u2(b))
const am=2, pred='java/util/function/BiPredicate'
const fieldName=utf('eventExtension'),fieldType=utf('L'+pred+';')
const field=entry(9,u2(am),u2(nt(fieldName,fieldType)))
const fn=utf('eligibleWithExtension'),fnType=utf('(Lcore/game/node/entity/Entity;)Z')
const hook=entry(10,u2(am),u2(nt(fn,fnType)))
const test=entry(11,u2(cl(pred)),u2(nt(utf('test'),utf('(Ljava/lang/Object;Ljava/lang/Object;)Z'))))
const error=cl('java/lang/RuntimeException')
const report=entry(10,u2(error),u2(nt(utf('printStackTrace'),utf('()V'))))
const busy=entry(8,u2(utf('re17:active')))
const attr=(n,v)=>concat(u2(n),u4(v.length),v)
const p=[],labels={},jumps=[]
const emit=(...v)=>p.push(...concat(...v))
const label=k=>{labels[k]=p.length}
const jump=(op,k)=>{jumps.push([p.length,k]);emit(op,0,0)}
// If either the native engine or our listener already has an active event,
// suppress this roll. Explicit native events skip extension selection.
emit(0x2a,0x2b,0xb7,u2(52));jump(0x99,'no')  // !canSpawn(entity)
emit(0x2b,0x13,u2(busy),0x01,0xb8,u2(223));jump(0xc7,'no')
emit(0x2a,0xb4,u2(31));jump(0xc7,'yes')       // nextRandom != null
emit(0xb2,u2(field));jump(0xc6,'yes')
emit(0x2a,0x2b,0xb7,u2(56),0x4d)            // candidate = rollEventPool(entity)
label('call')
emit(0xb2,u2(field),0x2b,0x2c,0xb9,u2(test),3,0)
label('endCall')
jump(0x9a,'no')                               // handled by extension
emit(0x2a,0x2c,0xb5,u2(31))                   // original choice for native spawn
label('yes');emit(0x04,0xac)
label('no');emit(0x03,0xac)
// Do not allow a script exception to remove a player's persistent timer.
// Avoid a second NPC if the callback threw after starting an event.
label('except');emit(0xb6,u2(report),0x03,0xac)
let bytes=Buffer.from(p)
for(let [i,k] of jumps)bytes.writeInt16BE(labels[k]-i,i+1)
assert(labels.yes<64)
const sm=concat(u2(3),labels.yes,labels.no-labels.yes-1,64+labels.except-labels.no-1,7,u2(error))
const code=concat(u2(3),u2(3),u4(bytes.length),bytes,u2(1),u2(labels.call),u2(labels.endCall),u2(labels.except),u2(error),u2(1),attr(359,sm))
const method=concat(u2(0x1002),u2(fn),u2(fnType),u2(1),attr(355,code))
const member=concat(u2(0x0049),u2(fieldName),u2(fieldType),u2(0))
const on=r.methods.find(m=>m.name==='onRegister').code
const admin=on.indexOf(Buffer.from('2a04b50015','hex'))
assert(admin>0)
on.fill(0,admin,admin+5)  // remove only forced paused=true for ADMINISTRATOR
const run=r.methods.find(m=>m.name==='run').code
const offset=run.indexOf(Buffer.from('2a2bb70034','hex'))
assert(offset>0)
run.writeUInt16BE(hook,offset+3)
function endOfMember(i){
 const n=b.readUInt16BE(i+6)
 i+=8
 for(let z=0;z<n;z++)i+=6+b.readUInt32BE(i+2)
 return i
}
const a=r.cpEnd,fl=a+8+b.readUInt16BE(a+6)*2,nf=b.readUInt16BE(fl)
let ml=fl+2
for(let k=0;k<nf;k++)ml=endOfMember(ml)
const nm=b.readUInt16BE(ml)
let ma=ml+2
for(let k=0;k<nm;k++)ma=endOfMember(ma)
const patched=concat(b.subarray(0,8),u2(r.N+cp.length),b.subarray(10,a),...cp,b.subarray(a,fl),u2(nf+1),b.subarray(fl+2,ml),member,u2(nm+1),b.subarray(ml+2,ma),method,b.subarray(ma))
fs.writeFileSync('AntiMacro.class',patched)
console.log('AntiMacro.class',patched.length,'bytes')

