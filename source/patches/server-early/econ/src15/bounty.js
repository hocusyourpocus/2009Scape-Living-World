// Symmetric target exemption in the existing Bounty Hunter zone only.
// In the stock class a.checkMulti(b) tests getTarget but not getHunter.
// isAttackable calls BOTH directions. Preserve the ordinary cooldown for
// unrelated players, as well as continueAttack's entry protection.
const fs=require('fs'),a=fs.readFileSync('native-bounty.bin')
const body=Buffer.from('2bc100389900232ab4000b2bb900680200c000424e2dc6000f2db600762ca6000704a7000403ac03ac','hex')
const at=a.indexOf(body)
if(at!==14836||a.readUInt32BE(at-12)!==144||a.readUInt16BE(at-14)!==243)throw Error('Unexpected bounty activity')
const code=Buffer.from('2bc1003899002b2ab4000b2bb900680200c000424e2dc600172db600762ca5000b2db600992ca6000704a7000403ac03ac','hex')
const sm=Buffer.from('0000000100fe0000000e0004fc0029070042034001fa0000','hex')
let head=Buffer.from(a.subarray(at-12,at))
head.writeUInt32BE(8+code.length+sm.length,0)
head.writeUInt32BE(code.length,8)
fs.writeFileSync('BountyHunterActivity.class',Buffer.concat([a.subarray(0,at-12),head,code,sm,a.subarray(at-8+144)]))
