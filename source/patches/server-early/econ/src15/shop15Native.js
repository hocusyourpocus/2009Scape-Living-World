const fs=require('fs'),assert=require('assert/strict'),crypto=require('crypto'),manifest=require('./shop15Native.json')
function bytes(hex){return Buffer.from(hex.replace(/ /g,''),'hex')}
const w=v=>{let b=Buffer.alloc(2);b.writeUInt16BE(v);return b},u=v=>{let b=Buffer.alloc(4);b.writeUInt32BE(v);return b},cat=(...parts)=>Buffer.concat(parts),word=n=>w(n).toString('hex')
for(let row of manifest){
 let b=fs.readFileSync(row.input),off=8,tab=[],extra=[],methods={}
 assert.equal(crypto.createHash('sha256').update(b).digest('hex'),row.sha)
 let get=()=>{let t=b.readUInt16BE(off);off+=2;return t},n=get()
 for(let i=1;i<n;i++){let tag=b[off++];if(tag===1){let len=get();tab[i]=b.toString('utf8',off,off+=len)}else if(tag===5||tag===6){off+=8;i++}else off+=[7,8,16,19,20].includes(tag)?2:tag===15?3:4}
 const cpEnd=off,thisClass=b.readUInt16BE(off+2),add=data=>{extra.push(data);return n++},str=t=>add(cat(bytes('01'),w(Buffer.byteLength(t)),Buffer.from(t))),member=(cl,name,desc)=>add(cat(bytes('0a'),w(cl),w(add(cat(bytes('0c'),w(str(name)),w(str(desc)))))))
 off+=6;let num=get();off+=num*2;let methodCount
 for(let kind=0;kind<2;kind++){
 if(kind===1)methodCount=off
 for(let count=get();count>0;count--){
 off+=2;let key=tab[get()],sig=tab[get()]
 for(let a=get();a>0;a--){let attr=tab[get()],len=b.readUInt32BE(off);off+=4;if(attr==='Code')methods[key]={sig,code:b.subarray(off+8,off+8+b.readUInt32BE(off+4))};off+=len}
 }}
 function replace(method,pos,before,after){
 let a=bytes(before),v=bytes(after),m=methods[method].code;assert.deepEqual(m.subarray(pos,pos+a.length),a);assert(v.length<=a.length);m.fill(0,pos,pos+a.length);v.copy(m,pos)
 }
 function helper(name,sig,hex,depth,locals,frames=[]){
 let call=member(thisClass,name,sig),c=bytes(hex),stack=[]
 if(frames.length){let sm=cat(w(frames.length),Buffer.from(frames));stack.push(cat(w(str('StackMapTable')),u(sm.length),sm))}
 let code=cat(w(depth),w(locals),u(c.length),c,w(0),w(stack.length),...stack)
 let fn=cat(w(2),w(str(name)),w(str(sig)),w(1),w(str('Code')),u(code.length),code)
 b=cat(b.subarray(0,8),w(n),b.subarray(10,cpEnd),...extra,b.subarray(cpEnd,methodCount),w(b.readUInt16BE(methodCount)+1),b.subarray(methodCount+2,off),fn,b.subarray(off))
 return call
 }
 switch(row.id){
 case 'level': // The selected spellbook must not bypass a failed Magic check.
 replace('canMake',32,'2bb60060b600651100c0a00012','');break
 case 'trowel': // Store five supplies a farming tool, not an archaeology quest item.
 replace('handle',829,'1102a4','1114cd');break
 case 'cat':{
 // Every recipe is 15 XP except the clockwork cat, which is 30.
 let m=methods.craftItem,eq=member(add(cat(bytes('07'),w(str('java/lang/Object')))),'equals','(Ljava/lang/Object;)Z')
 let call=n+3
 replace('craftItem',172,'2ab40028b60029100c140038b6003a','2a2bb7'+word(call))
 assert.equal(helper('awardWorkshopXp',m.sig,'2ab40028b60029100c2bb20027b6'+word(eq)+'870f631400386bb6003ab1',6,2),call)
 break}
 case 'repairs':{
 // Avoid checking or removing a zero-quantity coin stack for a no-cost repair.
 let m=methods.exchangeItems,call=n+3
 replace('handle',124,'b70080','b7'+word(call))
 let s='1c99000b2a2b1c2db70080b1'+'2ab4004eb6008f04bd002359032b53b6009999000c2ab4004eb6008f2db6009c57b1'
 let z=bytes(s),jump=z.indexOf(bytes('b60099'))+3
 z.writeUInt16BE(z.length-1-jump,jump+1)
 assert.equal(helper('settleRepair',m.sig,z.toString('hex'),5,4,[12,z.length-1-12-1]),call)
 break}
 default:throw Error(row.id)
 }
 fs.writeFileSync(row.path.split('/').pop(),b);console.log(row.path,b.length)
}
