const fs=require('fs')
for(const arg of process.argv.slice(2)){
const [n,exp,k]=arg.split(':');process.argv[2]=n;process.argv[3]=exp||'.'
const prev=console.log;let lines=[]
console.log=(...a)=>lines.push(a.join(' '))
delete require.cache[require.resolve('../forgeNative/d.js')]
require('../forgeNative/d.js')
console.log=prev
let found=lines.filter((l,i)=>!k||new RegExp(k,'i').test(l))
console.log(n,found.join('\n'))}

