const fs=require('fs'),read=require('../econ/read')
let r=read('api/TradePacket'),m=r.methods.find(x=>x.name==='process')
const u2=x=>{const b=Buffer.alloc(2);b.writeUInt16BE(x);return b},u4=x=>{const b=Buffer.alloc(4);b.writeUInt32BE(x);return b}
const hex=x=>Buffer.from(x,'hex'),cat=(...pieces)=>Buffer.concat(pieces)
const names=[]
function add(b){let i=r.N+names.length;names.push(b);return u2(i)}
function utf(x){let a=Buffer.from(x,'ascii');return add(cat(hex('01'),u2(a.length),a))}
function attr(name,v){return cat(u2(r.c.indexOf(name)),u4(v.length),v)}
function requireThat(ok){if(!ok)throw Error('unexpected packet build')}
requireThat(r.N===2119&&m.code.length===2950&&m.code[2949]===177&&r.show(2)==='core/net/packet/PacketProcessor')
requireThat(m.code.subarray(2465,2472).equals(hex('2db6028db60292')))
for(let [k,what] of [[1564,' getAttribute (Ljava/lang/String;)Ljava/lang/Object;'],[653,' getInterfaceManager ()Lcore/game/node/entity/player/link/InterfaceManager;'],[1504,' getChatbox ()Lcore/game/component/Component;'],[658,' closeChatbox ()V']])requireThat(r.show(k).endsWith(what))
let key=add(cat(hex('08'),utf('living18:window')))
let name=utf('closeForReply19'),sig=utf('(Lcore/game/node/entity/player/Player;)Z')
let ref=add(cat(hex('0a'),u2(2),add(cat(hex('0c'),name,sig))))
// The existing ContinueOption branch closes the chatbox before the action runs.
// Check the *same* live Component first, including replies within the current tick.
// Untagged actions retain the original closeChatbox() call.
let expected=cat(hex('2a13'),key,hex('b6061c'))
let before=cat(expected,hex('c60016'),expected,hex('2ab6028db605e0a5000503ac'))
requireThat(before.length===29)
let code=cat(before,hex('2ab6028db6029204ac'))
let sm=attr('StackMapTable',cat(u2(1),Buffer.from([before.length])))
let ca=attr('Code',cat(u2(2),u2(1),u4(code.length),code,u2(0),u2(1),sm))
let method=cat(u2(10),name,sig,u2(1),ca)
cat(hex('2db8'),ref,hex('99'),u2(2949-2469)).copy(m.code,2465)
r.b.writeUInt16BE(r.b.readUInt16BE(r.methodCount)+1,r.methodCount)
let b=cat(r.b.subarray(0,8),u2(r.N+names.length),r.b.subarray(10,r.cpEnd),...names,r.b.subarray(r.cpEnd,r.last),method,r.b.subarray(r.last))
fs.writeFileSync('Packet19.class',b)
let after=read('Packet19');console.log(after.methods.slice(-1)[0].name,after.N,b.length)
