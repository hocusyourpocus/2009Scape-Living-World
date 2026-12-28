const fs=require('fs'),read=require('../econ/read'),crypto=require('crypto')
const hex=s=>Buffer.from(s,'hex'),cat=(...a)=>Buffer.concat(a)
const u=x=>{let b=Buffer.alloc(2);b.writeUInt16BE(x);return b},u4=x=>{let b=Buffer.alloc(4);b.writeUInt32BE(x);return b}
const sha=b=>crypto.createHash('sha256').update(b).digest('hex').toUpperCase()
function check(x,msg){if(!x)throw Error(msg||'unexpected input')}
function edit(name,digest){
 let r=read(name),parts=[],methods=[],original=sha(r.b),self=u(r.b.readUInt16BE(r.cpEnd+2))
 check(original===digest,'input version mismatch: '+name+' '+original)
 let path=r.show(self.readUInt16BE())+'.class',fields=[]
 let add=b=>{let i=r.N+parts.length;parts.push(b);return u(i)}
 let pool={}
 function make(k,fun){if(!pool[k])pool[k]=fun();return pool[k]}
 function utf(s){return make('s:'+s,()=>r.c.includes(s)?u(r.c.indexOf(s)):add(cat(hex('01'),u(s.length),Buffer.from(s))))}
 function type(s){return make('t:'+s,()=>add(cat(hex('07'),utf(s))))}
 function ref(cls,n,d,tag='0a'){return make(tag+':'+cls+' '+n+d,()=>add(cat(hex(tag),typeof cls==='string'?type(cls):cls,add(cat(hex('0c'),utf(n),utf(d))))))}
 function int(v){return make('i:'+v,()=>add(cat(hex('03'),u4(v))))}
 function field(n,d){
   fields.push(cat(u(2),utf(n),utf(d),u(0)))
   return add(cat(hex('09'),self,add(cat(hex('0c'),utf(n),utf(d)))))
 }
 function attr(n,b){return cat(utf(n),u4(b.length),b)}
 function body(){
  let chunks=[],labels={},jumps=[],bytes=0
  function emit(...part){for(let a of part){let p=typeof a==='string'?hex(a):a;chunks.push(p);bytes+=p.length}}
  function mark(k){labels[k]=bytes}
  function branch(op,k){jumps.push([k,bytes]);emit(op,'0000')}
  function finish(name,desc,stack,locals,access=10){
    let code=cat(...chunks)
    for(let [k,j] of jumps){check(labels[k]!=null,'missing '+k);code.writeInt16BE(labels[k]-j,j+1)}
    const targets=[...new Set(jumps.map(([k])=>labels[k]))].sort((a,b)=>a-b)
    const frames=[];let last=-1
    for(const t of targets){let d=t-last-1;frames.push(d<64?Buffer.from([d]):cat(hex('fb'),u(d)));last=t}
    let sm=frames.length?cat(u(1),attr('StackMapTable',cat(u(frames.length),...frames))):u(0)
    let ca=attr('Code',cat(u(stack),u(locals),u4(code.length),code,u(0),sm))
    methods.push(cat(u(access),utf(name),utf(desc),u(1),ca))
    return ref(self,name,desc)
  }
  return {emit,mark,branch,finish}
 }
 function output(){
   r.b.writeUInt16BE(r.b.readUInt16BE(r.methodCount)+methods.length,r.methodCount)
   const count=r.cpEnd+8+2*r.b.readUInt16BE(r.cpEnd+6)
   r.b.writeUInt16BE(r.b.readUInt16BE(count)+fields.length,count)
   const out=cat(r.b.subarray(0,8),u(r.N+parts.length),r.b.subarray(10,r.cpEnd),...parts,r.b.subarray(r.cpEnd,r.methodCount),...fields,r.b.subarray(r.methodCount,r.last),...methods,r.b.subarray(r.last))
   let dest='patched/'+path;fs.mkdirSync(require('path').dirname(dest),{recursive:true});fs.writeFileSync(dest,out)
   return {path,before:original,after:sha(out)}
 }
 return {r,ref,int,type,output,body,field}
}
module.exports={fs,read,hex,cat,u,sha,check,edit}
