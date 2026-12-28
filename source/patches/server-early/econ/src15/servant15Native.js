// Native V7 content/global/skill/construction/HouseManager$2.class.
// A single owner can enter multiple times with visitors. Keep the existing
// greeting path, but never register an already-live servant a second time.
const fs=require('fs'),crypto=require('crypto'),path=require('path')
const input=fs.readFileSync(path.join(__dirname,'servant15Entry.bin'))
if(crypto.createHash('sha256').update(input).digest('hex').toUpperCase()!=='4ACDC3DC9B3A27F06021480D4D05CD452C7638651597B172E5090574E8737D6C')throw Error('Unexpected V7 servant entry class')
const u=n=>[n>>8&255,n&255],d=n=>[...u(n>>>16),...u(n)]
let n=input.readUInt16BE(8),extra=[]
function add(...v){extra.push(...v);return n++}
function utf(name){let b=Buffer.from(name);return add(1,...u(b.length),...b)}
function ref(clazz,key,descriptor){let nt=add(12,...u(key),...u(descriptor));return add(10,...u(clazz),...u(nt))}
const index=ref(48,utf('getIndex'),utf('()I')),active=ref(48,utf('isActive'),33)
const name=utf('greetWhenReady15'),greet=ref(14,name,33)
// These offsets are deliberately bound to the verified V7 input.
const old=Buffer.from(input)
old.writeUInt16BE(name,1641)
old.fill(0,1661,1668) // move unconditional registration out of old pulse()
const inside=ref(40,utf('isInHouse'),utf('(Lcore/game/node/entity/player/Player;)Z'))
const servant=[42,180,0,1,180,0,5]
const code=[
 42,180,0,1,42,180,0,2,182,...u(inside),154,0,5,4,172, // ignore pending spawn after exit
 ...servant,199,0,5,4,172,                    // dissolved contract, end
 ...servant,182,...u(index),158,0,16,         // unassigned NPC -> spawn
 ...servant,182,...u(active),154,0,10,        // active NPC -> greeting only
 42,180,0,1,182,0,4,                          // HouseManager.spawnServant()
 42,182,...u(greet),172]
const frames=[0,4,16,11,25,6] // same_frame at offsets 16, 28, 54, 61
const attr=[0,2,0,1,...d(code.length),...code,0,0,0,1,0,34,...d(frames.length),...frames]
const method=[0,1,0,32,0,33,0,1,0,22,...d(attr.length),...attr]
fs.writeFileSync(path.join(__dirname,'HouseManager$2.class'),Buffer.concat([old.subarray(0,8),Buffer.from([...u(n)]),old.subarray(10,1507),Buffer.from(extra),old.subarray(1507,1533),Buffer.from([0,3]),old.subarray(1535,1828),Buffer.from(method),old.subarray(1828)]))

// Rebuilding a house switches dynamic regions. The old region removes its
// NPCs after the guest exit, so register on tick four after that cleanup.
const mgr=fs.readFileSync(path.join(__dirname,'servant15Manager.bin'))
if(crypto.createHash('sha256').update(mgr).digest('hex').toUpperCase()!=='4F62DED8D86BE5371D27F4F86F7B61A17476CB9C6A385760F9BA3E1B2C50ACD1')throw Error('Unexpected V7 house manager')
extra=[];n=mgr.readUInt16BE(8)
const rawReload=utf('rebuildHouse15'),doReload=ref(86,rawReload,253)
mgr[16041+8+16]=7 // iconst_4
mgr.writeUInt16BE(rawReload,16753)
const wrap=[42,43,28,182,...u(doReload),42,43,182,0,64,177]
const body=[0,3,0,3,...d(wrap.length),...wrap,0,0,0,0]
const reloadMethod=[0,1,1,15,0,253,0,1,0,227,...d(body.length),...body]
fs.writeFileSync(path.join(__dirname,'HouseManager.class'),Buffer.concat([mgr.subarray(0,8),Buffer.from(u(n)),mgr.subarray(10,14532),Buffer.from(extra),mgr.subarray(14532,14630),Buffer.from([0,61]),mgr.subarray(14632,24198),Buffer.from(reloadMethod),mgr.subarray(24198)]))


