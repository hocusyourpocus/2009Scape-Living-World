// Node build step in re17. The native 4-in-a-row prompt and saved score now agree.
const fs=require('fs'),assert=require('node:assert/strict'),crypto=require('crypto'),read=require('../read')
const name='QuizMasterDialogueFile$addConversation$3'
const a=read(process.argv[2]||'../econ/nat17dump/'+name)
const b=a.b,m=a.methods.find(x=>x.name==='invoke'&&x.sig.endsWith('NPC;)V'))
assert.equal(crypto.createHash('sha256').update(b).digest('hex'),'70397516a132b74b97c3e3f345f5ca76d54f2517cde6a7178d72c946884c6df7')
assert.equal(a.show(63),'/save:quizmaster:questions-correct')
assert.equal(a.show(77),'wrong')
assert.match(a.show(67),/setAttribute/)
const z=m.code,p=m.off,q=p+8+z.length
assert.equal(z.length,144)
assert.equal(z.subarray(134).toString('hex'),'2ab4000d124db60049b1')
// At the wrong-answer branch before the original goto("wrong").
// Assign integer zero through the original ContentAPIKt.setAttribute.
const reset=Buffer.from('2bc00028123f03b80030b80043','hex'),len=reset.length
for(const pos of [119,131]){
 assert.equal(z[pos],0xa7)
 assert.equal(pos+z.readInt16BE(pos+1),143)
 z.writeInt16BE(143+len-pos,pos+1)
}
b.writeUInt32BE(z.length+len,p+4)
b.writeUInt32BE(b.readUInt32BE(p-4)+len,p-4)
assert.equal(b.readUInt32BE(q),3)
let cursor=q+4
for(let k=0;k<3;k++){
 const key=a.show(b.readUInt16BE(cursor)),size=b.readUInt32BE(cursor+2),start=cursor+6
 if(key==='StackMapTable'){
  assert.equal(b[start+size-1],8);b[start+size-1]+=len
 }else if(key==='LineNumberTable'){
  for(let j=start+2;j<start+size;j+=4)if(b.readUInt16BE(j)>134)b.writeUInt16BE(b.readUInt16BE(j)+len,j)
 }else if(key==='LocalVariableTable'){
  for(let j=start+2;j<start+size;j+=10){assert.equal(b.readUInt16BE(j+2),144);b.writeUInt16BE(144+len,j+2)}
 }else throw Error('Unknown attribute '+key)
 cursor=start+size
}
const split=p+8+134
const fixed=Buffer.concat([b.subarray(0,split),reset,b.subarray(split)])
fs.writeFileSync(name+'.class',fixed)
console.log(name+'.class',fixed.length)

