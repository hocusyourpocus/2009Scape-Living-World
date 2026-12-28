// Match this server revision only. Capture only native journal interface 275
// while one journal is being composed on this thread. All other writes go
// through the original dispatch. Every other packet follows its stock path.
const fs=require('fs'),crypto=require('crypto')
const b=fs.readFileSync('original-quest13.bin')
if(crypto.createHash('sha256').update(b).digest('hex').toUpperCase()!=='307E0002F43E75E70F8D21E283BC979E2D9A00C77D334465F208AFDEFFCFC3CD')throw Error('Unexpected quest base')
let pos=8,cp=[null],u=()=>{let x=b.readUInt16BE(pos);pos+=2;return x},N=u()
for(let j=1;j<N;j++){
 let t=b[pos++]
 if(t===1){let len=u();cp[j]=b.toString('utf8',pos,pos+=len)}
 else if([7,8,16,19,20].includes(t))pos+=2
 else if([3,4,9,10,11,12,17,18].includes(t))pos+=4
 else if([5,6].includes(t)){pos+=8;j++}
 else if(t===15)pos+=3
 else throw Error('unknown tag '+t)
}
const endpool=pos
pos+=2
const self=u()
pos+=2
const ifaces=u()
pos+=2*ifaces
function readMembers(fn){
 let n=u()
 for(let i=0;i<n;i++){
  pos+=2
  let name=cp[u()],desc=cp[u()],attrs=u()
  for(let k=0;k<attrs;k++){
   let kind=cp[u()],len=b.readUInt32BE(pos)
   pos+=4
   if(fn&&kind==='Code')fn(name,desc,pos,len,b.subarray(pos+8,pos+8+b.readUInt32BE(pos+4)))
   pos+=len
  }
 }
 return n
}
let pool=[],bin=x=>Buffer.from(x.flat(Infinity)),U=n=>[n>>8&255,n&255],I=n=>[U(n>>16),U(n)],add=x=>{pool.push(x);return N+pool.length-1}
let utf=s=>add([1,U(s.length),[...Buffer.from(s)]]),cls=s=>add([7,U(utf(s))]),ref=(t,c,n,d)=>add([t,U(c),U(add([12,U(utf(n)),U(utf(d))]))])
let fld='questLines13',tl='java/lang/ThreadLocal',sig='L'+tl+';',code=utf('Code'),map=utf('StackMapTable')
const TC=cls(tl),F=ref(9,self,fld,sig),Tinit=ref(10,TC,'<init>','()V'),Tget=ref(10,TC,'get','()Ljava/lang/Object;'),arr=cls('[Ljava/lang/Object;')
let mods=[]
const fieldAt=pos,fields=readMembers(),methodsAt=pos
const methods=readMembers((n,d,pos,len,code)=>{
 if(n==='<clinit>')throw Error('Unexpected static initializer')
 const string=n==='sendString'&&d==='(Ljava/lang/String;II)V'
 const script=n==='sendRunScript'&&d==='(ILjava/lang/String;[Ljava/lang/Object;)V'
 if(!string&&!script)return
 if(code.length!==20||code[19]!==177)throw Error('Unexpected '+n)
 // All other interfaces short-circuit before the thread-local read.
 let ops=[],branches=[]
 const jump=op=>{branches.push(ops.length);ops.push(op,0,0)}
 ops.push(string?28:27,17,...U(string?275:1207));jump(160)
 ops.push(178,...U(F),182,...U(Tget),192,...U(arr),58,4)
 ops.push(25,4);jump(198)
 if(string){
  ops.push(29);jump(155)
  ops.push(29,17,...U(311));jump(162)
  ops.push(25,4,29,43,83,177)
 }else{
  ops.push(25,4,17,...U(311),45,83,177)
 }
 const fallback=ops.length
 if(fallback>63)throw Error('Expected a same-frame entry')
 for(let i of branches)ops[i+2]=fallback-i
 ops.push(...code)
 const body=bin([U(8),U(5),I(ops.length),ops,U(0),U(1),U(map),I(3),U(1),fallback])
 mods.push([pos-4,pos+len,Buffer.concat([bin(I(body.length)),body])])
})
if(mods.length!==2)throw Error('Missing journal writes')
const footer=pos
let field=[U(25),U(utf(fld)),U(utf(sig)),U(0)]
let init=bin([187,U(TC),89,183,U(Tinit),179,U(F),177])
let initializer=bin([U(8),U(utf('<clinit>')),U(utf('()V')),U(1),U(code),I(12+init.length),U(2),U(0),I(init.length),[...init],U(0),U(0)])
const parts=[b.subarray(0,8),bin(U(N+pool.length)),b.subarray(10,endpool),bin(pool),b.subarray(endpool,fieldAt),bin(U(fields+1)),b.subarray(fieldAt+2,methodsAt),bin(field),bin(U(methods+1))]
let cursor=methodsAt+2
for(let [lo,hi,data] of mods){parts.push(b.subarray(cursor,lo),data);cursor=hi}
fs.writeFileSync('PacketDispatch.class',Buffer.concat([...parts,b.subarray(cursor,footer),initializer,b.subarray(footer)]))

