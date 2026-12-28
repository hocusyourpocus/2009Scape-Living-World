// V7-specific chapel correction. Keep the native offer pulse, item checks,
// animations, sounds, level progression, movement cancellation and iron rules.
// Includes the two omitted altar registrations. The original modifier table
// already has teak through gilded. Its fallback now uses 100% for oak.
// The upper and lower bounds restrict the bonus to lit incense burners.
const fs=require('fs'), crypto=require('crypto')
const b=fs.readFileSync('furn15Bone.bin')
if(crypto.createHash('sha256').update(b).digest('hex')!=='2118d2de679aef8f72377161e297e6a0a4e1af15814161f0f7da996828b1e91e')throw Error('Incompatible V7 chapel handler')
function change(at,was,now){
 if(was.length!==now.length||b.subarray(at,at+was.length/2).toString('hex')!==was)throw Error('Wrong altar offset '+at)
 Buffer.from(now,'hex').copy(b,at)
}
change(5252,'14002849','14003749')
change(5135,'113ba79f00232bb60023b80024b60025c60016','113399a100232bb6002311339da30019000000')
// Native addHandler calls are eight bytes. Add 13179 and 13182 immediately
// before the return and extend Code and both local variable scopes.
change(4348,'00000072','00000082')
change(4356,'0000002a','0000003a')
for(const off of [4434,4448,4458])change(off,'00'+(off===4434?'28':'2a'),'00'+(off===4434?'38':'3a'))
const calls=Buffer.from('11337b052ab8000911337e052ab80009','hex')
fs.writeFileSync('BoneOfferPlugin.class',Buffer.concat([b.subarray(0,4400),calls,b.subarray(4400)]))

