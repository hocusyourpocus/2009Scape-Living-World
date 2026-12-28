'use strict';
const fs = require('fs'), crypto = require('crypto'), assert = require('assert');
const src = require('../econ/read')('Shop');
const hash = b=>crypto.createHash('sha256').update(b).digest('hex');
assert.strictEqual(hash(src.b),'9e5819959b2adb48994128f28f11991b0a5007d3660aed17078bff05a2348c3b');
const concat=(...a)=>Buffer.concat(a.map(v=>typeof v==='number'?Buffer.from([v]):v));
const u2=n=>{let b=Buffer.alloc(2); b.writeUInt16BE(n);return b};
const u4=n=>{let b=Buffer.alloc(4); b.writeUInt32BE(n);return b};
const pool=[], fields=[], methods=[];
const include=(...parts)=>{pool.push(concat(...parts));return u2(src.N+pool.length-1)};
const utf=s=>include(1,u2(Buffer.byteLength(s)),Buffer.from(s));
const fieldOrMethod=(tag,cls,name,sig)=>include(tag,cls,include(12,utf(name),utf(sig)));
const self=src.b.subarray(src.cpEnd+2,src.cpEnd+4);
const field=(name,desc)=>{
  fields.push(concat(u2(65),utf(name),utf(desc),u2(0)));
  return fieldOrMethod(9,self,name,desc);
};
const hook=field('rareMenu21','Ljava/util/function/Predicate;');
const price=field('rarePrice21','I');
const pred=fieldOrMethod(11,include(7,utf('java/util/function/Predicate')),'test','(Ljava/lang/Object;)Z');
const attr=(key,value)=>concat(utf(key),u4(value.length),value);
// Only the new shop instances opt in. Vanilla stores call the original bytecode unchanged.
function wrap(name,newName,locals,head,call){
 let m=src.methods.find(m=>m.name===name);
 let impl=fieldOrMethod(10,self,newName,m.sig);
 utf(newName).copy(src.b,m.start+2);
 const code=concat(head,call,0xb7,impl,name==='openFor'?0xb1:name==='getSellPrice'?0xb0:0xac);
 const frames=attr('StackMapTable',concat(u2(1),head.length));
 const body=concat(u2(7),u2(locals),u4(code.length),code,u2(0),u2(1),frames);
 methods.push(concat(u2(m.acc),utf(name),utf(m.sig),u2(1),attr('Code',body)));
}
// Delegate the choice of shop to a single menu shared by Talk-to and Trade.
wrap('openFor','openDirect21',2,
 concat(0x2a,0xb4,hook,0xc6,u2(17),0x2a,0xb4,hook,0x2b,0xb9,pred,2,0,0x99,u2(4),0xb1),
 concat(0x2a,0x2b));
wrap('getGPCost','standardCost21',4,
 concat(0x2a,0xb4,price,0x9e,u2(8),0x2a,0xb4,price,0xac),concat(0x2a,0x2b,0x1c,0x1d));
// A -1 quote is the native refusal path in Value and Sell, avoiding one-coin accidental resales.
const refuse=src.methods.find(m=>m.name==='getSellPrice').code.subarray(23,42);
assert.strictEqual(refuse.toString('hex'),'bb01e35901bb0155590202b7015eb701e6b0'.replace(/^bb/,'57bb'));
wrap('getSellPrice','standardOffer21',3,
 concat(0x2a,0xb4,price,0x9e,u2(3+refuse.length-1),refuse.subarray(1)),concat(0x2a,0x2b,0x1c));
const f=src.cpEnd+8+2*src.b.readUInt16BE(src.cpEnd+6);
const inc=(at,by)=>u2(src.b.readUInt16BE(at)+by);
const result=concat(src.b.subarray(0,8),inc(8,pool.length),src.b.subarray(10,src.cpEnd),...pool,
 src.b.subarray(src.cpEnd,f),inc(f,fields.length),...fields,src.b.subarray(f+2,src.methodCount),
 inc(src.methodCount,methods.length),src.b.subarray(src.methodCount+2,src.last),...methods,src.b.subarray(src.last));
console.log('Shop21',result.length,hash(result));fs.writeFileSync('Shop21.class',result);


