// Keep the native rescue path for entrants without a Bounty Hunter activity.
const fs=require('fs'),src=fs.readFileSync('original-crater.bin')
const B=Buffer.from.bind(Buffer),u=n=>B([n>>8,n&255]),i=n=>B([0,0,n>>8,n&255]),cat=Buffer.concat.bind(Buffer)
const utf=s=>cat([B([1]),u(s.length),B(s)])
if(src.readUInt16BE(8)!==153||src.subarray(3209,3247).toString('hex')!=='2b1218b8001e2bc1002099001b2ab6002203322bc00024b6002899000b2a2bc00020b7002cb1')throw Error('Unexpected build')
const more=cat([utf('content/minigame/bountyhunter/BountyHunterActivity'),B([7,0,153]),utf('getExtension'),utf('(Ljava/lang/Class;)Ljava/lang/Object;'),B([12,0,155,0,156,10,0,32,0,157])])
let pos=10
for(let j=1;j<153;j++){
 const tag=src[pos++]
 if(tag===1)pos+=2+src.readUInt16BE(pos)
 else if([7,8,16,19,20].includes(tag))pos+=2
 else if([9,10,11,12,18,17,3,4].includes(tag))pos+=4
 else throw Error('pool '+tag)
}
const code=cat([src.subarray(3209,3238),B([43,192,0,32,18,154,182,0,158,199,0,11]),src.subarray(3238,3247)])
code[12]+=12;code[28]+=12
let attrs=B(src.subarray(3247,3201+src.readUInt32BE(3197)))
for(let offset=4;offset<attrs.length;){
 let type=attrs.readUInt16BE(offset),p=offset+6
 if(type===148)attrs[p+2]+=12
 else if(type===145){for(let k=p+2;k<p+2+4*attrs.readUInt16BE(p);k+=4)if(attrs.readUInt16BE(k)>=29)attrs[k+1]+=12}
 else if(type===146){for(let k=p+2;k<p+2+10*attrs.readUInt16BE(p);k+=10)attrs[k+3]+=12}
 else throw Error(type)
 offset=p+attrs.readUInt32BE(offset+2)
}
fs.writeFileSync('UnimplementedCraterArea.class',cat([src.subarray(0,8),u(159),src.subarray(10,pos),more,src.subarray(pos,3197),i(src.readUInt32BE(3197)+12),src.subarray(3201,3205),i(code.length),code,attrs,src.subarray(3247+attrs.length)]))
