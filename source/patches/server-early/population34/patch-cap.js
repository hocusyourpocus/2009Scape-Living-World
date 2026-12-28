const fs=require('fs'),buf=fs.readFileSync('LocalEconomy-original.class');
let p=10,parts=[buf.subarray(0,10)],n=buf.readUInt16BE(8),changed=0;
const repl=[['::worldbots [0-500]','::worldbots [0-1800]'],['+args[1]>500','+args[1]>1800'],['Use ::worldbots 0 to 500','Use ::worldbots 0 to 1800']];
for(let i=1;i<n;i++){
 const a=p,t=buf[p++];
 if(t===1){let len=buf.readUInt16BE(p);p+=2;let bytes=buf.subarray(p,p+len);p+=len;
 for(const [old,v] of repl){let loc=bytes.indexOf(Buffer.from(old));if(loc!==-1){if(bytes.indexOf(Buffer.from(old),loc+1)!==-1)throw Error('duplicate '+old);bytes=Buffer.concat([bytes.subarray(0,loc),Buffer.from(v),bytes.subarray(loc+old.length)]);changed++;console.log('Changed cap anchor',old)}}
 let head=Buffer.alloc(3);head[0]=1;head.writeUInt16BE(bytes.length,1);parts.push(head,bytes);
 }else{let len=({3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2})[t];if(len===undefined)throw Error('tag '+t);p+=len;parts.push(buf.subarray(a,p));if(t===5||t===6)i++;}
}
if(changed!==3)throw Error('expected 3 anchors, got '+changed);
parts.push(buf.subarray(p));fs.writeFileSync('LocalEconomy-benchmark.class',Buffer.concat(parts));
