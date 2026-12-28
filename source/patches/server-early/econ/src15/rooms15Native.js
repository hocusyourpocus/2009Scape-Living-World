// V7-only guards for room creation, stair links, guest exits and portal entry.
// Pure Node. Only the embedded, unmodified room classes are read by this build step.
const fs=require('fs'),assert=require('assert/strict')
const pre='content/global/skill/construction/',H=pre+'HouseRoomChecks',HM=pre+'HouseManager',HL=pre+'HouseLocation',R=pre+'Room',RP=pre+'RoomProperties',P='core/game/node/entity/player/Player',BO=pre+'BuildingUtils',ST='java/lang/String',O='java/lang/Object',DI='core/game/dialogue/DialogueInterpreter',Sk='core/game/node/entity/skill/Skills',Inv='core/game/container/Container',It='core/game/node/item/Item',Int='java/lang/Integer'
const u=n=>[n>>8&255,n&255],l=n=>[...u(n>>16),...u(n)],B=(...a)=>Buffer.from(a.flat(Infinity)),c=n=>'L'+n+';',sig='('+c(P)+c(R)+'III[ZZ)V'
function pool(base){
 const p=[],cache=new Map()
 const save=(...a)=>{let b=B(a),key=b.toString('hex');if(!cache.has(key)){cache.set(key,p.length+base);p.push(b)}return u(cache.get(key))}
 const utf=s=>save(1,u(Buffer.byteLength(s)),[...Buffer.from(s)]),cl=s=>save(7,utf(s)),ref=(n,t,m,d)=>save(n,cl(t),save(12,utf(m),utf(d)))
 return {p,utf,cl,m:(t,m,d)=>ref(10,t,m,d),s:t=>[19,save(8,utf(t))],g:(t,n)=>[178,ref(9,t,n,c(t))]}
}
const q=pool(1),ms=[]
const call=(t,m,d)=>[182,q.m(t,m,d)],stat=(t,m,d)=>[184,q.m(t,m,d)],msg=(t)=>[42,q.s(t),call(P,'sendMessage','(Ljava/lang/String;)V')]
function method(n,d,vars,fn){
 const b=[],labels={},jumps=[]
 function emit(...a){b.push(...a.flat(Infinity))}
 function mark(k){labels[k]=b.length}
 function j(op,k){jumps.push([b.length,k]);emit(op,0,0)}
 fn(emit,j,mark)
 for(const [i,k] of jumps){assert(k in labels);let off=u(labels[k]-i);b[i+1]=off[0];b[i+2]=off[1]}
 let body=B(u(12),u(vars),l(b.length),b,u(0),u(0));ms.push(B(u(9),q.utf(n),q.utf(d),u(1),q.utf('Code'),l(body.length),[...body]))
}
let house=call(P,'getHouseManager','()'+c(HM)),inside=call(HM,'isInHouse','('+c(P)+')Z'),entry=call(P,'getAttribute','('+c(ST)+c(O)+')'+c(O))
method('currentHouse','('+c(P)+')'+c(HM),1,(e,j,m)=>{
 e(42,q.s('poh_entry'),42,house,entry,192,q.cl(HM),176)
})
method('admit','('+c(P)+c(P)+')V',2,(e,j,m)=>{
 // Called after the normal visitor, lock, online and building-mode checks.
 e(43,house,42,inside);j(154,'end')
 e(42,q.s('con:portal'),2,stat(Int,'valueOf','(I)'+c(Int)),entry,192,q.cl(Int),call(Int,'intValue','()I'),43,house,call(HM,'getLocation','()'+c(HL)),call(HL,'getPortalId','()I'));j(159,'go')
 e(msg('Use the house portal where your friend lives.'),177)
 m('go');e(42,q.s('poh_owner'),43,call(P,'getUsername','()'+c(ST)),call(P,'setAttribute','('+c(ST)+c(O)+')V'),43,house,42,3,call(HM,'enter','('+c(P)+'Z)V'))
 m('end');e(177)
})
method('blocked','('+c(DI)+c(RP)+')V',2,(e,j,m)=>{
 e(42,3,4,189,q.cl(ST),89,3,43,q.g(RP,'DUNGEON_PIT'));j(166,'other')
 e(q.s('Dungeon pits are unavailable here. No coins were spent.'));j(167,'say')
 m('other');e(q.s("There's no space to build this room."))
 m('say');e(83,call(DI,'sendPlainMessage','(Z[Ljava/lang/String;)Lcore/game/component/Component;'),87,177)
})
method('buildRoom',sig,10,(e,j,m)=>{
 // Locals 7 owner manager, 8 canonical room type, 9 price.
 e(42,house,58,7,25,7,42,inside);j(153,'stale')
 e(25,7,call(HM,'isBuildingMode','()Z'));j(153,'stale')
 e(25,7,28,29,21,4,call(HM,'hasRoomAt','(III)Z'));j(154,'stale')
 e(25,7,call(HM,'getRoomAmount','()I'),25,7,42,call(HM,'getMaximumRooms','('+c(P)+')I'));j(162,'limit')
 e(43,call(R,'getProperties','()'+c(RP)),58,8,25,8,q.g(RP,'SKILL_HALL_2'));j(166,'quest')
 e(q.g(RP,'SKILL_HALL'),58,8)
 m('quest');e(25,8,q.g(RP,'QUEST_HALL_2'));j(166,'lvl')
 e(q.g(RP,'QUEST_HALL'),58,8)
 m('lvl');e(42,call(P,'getSkills','()'+c(Sk)),16,22,call(Sk,'getStaticLevel','(I)I'),25,8,call(RP,'getLevel','()I'));j(161,'low')
 e(25,8,call(RP,'getCost','()I'),54,9,21,9);j(158,'stale')
 e(42,call(P,'getInventory','()'+c(Inv)),17,u(995),21,9,call(Inv,'contains','(II)Z'));j(153,'funds')
 e(42,call(P,'getInventory','()'+c(Inv)),187,q.cl(It),89,17,u(995),21,9,183,q.m(It,'<init>','(II)V'),call(Inv,'remove','('+c(It)+')Z'));j(153,'funds')
 e(42,43,28,29,21,4,25,5,21,6,stat(BO,'buildRoom',sig),177)
 m('limit');e(msg('Your house already has the maximum number of rooms.'),177)
 m('low');e(msg('Your Construction level is too low for that room.'),177)
 m('funds');e(msg('You need more coins to build that room.'),177)
 m('stale');e(msg('Choose an empty room slot in your own house in building mode.'),177)
})
const tail=B(u(49),q.cl(H),q.cl(O),u(0),u(0),u(ms.length))
fs.writeFileSync('HouseRoomChecks.class',Buffer.concat([B(202,254,186,190,0,0,0,49,u(q.p.length+1)),...q.p,tail,...ms,B(u(0))]))
// Existing bytecode edits are length preserving; branch targets and frame tables are untouched.
function patch(n,fn){
 let b=fs.readFileSync('rooms15'+n+'.bin'),i=8,U=()=>{let x=b.readUInt16BE(i);i+=2;return x},N=U(),p=pool(N),poolEntries=[],names=[],methods={}
 for(let k=1;k<N;k++){
 let at=i,t=b[i++]
 if(t===1){let len=U();names[k]=b.toString('utf8',i,i+len);i+=len}
 else if([7,8,16,19,20].includes(t))i+=2
 else if([3,4,9,10,11,12,17,18].includes(t))i+=4
 else if(t===15)i+=3
 else if(t===5||t===6){i+=8;k++}
 else throw Error('Unknown constant type '+t)
 poolEntries[k]=b.subarray(at,i)
 }
 let cpEnd=i;i+=6;let ifaces=U();i+=ifaces*2
 for(let g=0;g<2;g++){let size=U();while(size--){
 i+=2;let name=names[U()];i+=2;let a=U();while(a--){let key=names[U()],len=b.readUInt32BE(i);i+=4;if(key==='Code'){let body=b.subarray(i+8,i+8+b.readUInt32BE(i+4));if(!methods[name]||methods[name].length<body.length)methods[name]=body}i+=len}
 }}
 function replace(src,dst){let j=names.indexOf(src);assert(j>0,src);poolEntries[j]=B(1,u(Buffer.byteLength(dst)),[...Buffer.from(dst)])}
 function edit(f,start,end,data){let c=methods[f],d=B(data);assert(c&&c.length>=end&&d.length<=end-start,f);c.fill(0,start,end);d.copy(c,start)}
 fn(methods,(name,d)=>[184,p.m(H,name,d)],replace,edit)
 fs.writeFileSync(n+'.class',Buffer.concat([b.subarray(0,8),B(u(N+p.p.length)),...poolEntries.filter(Boolean),...p.p,b.subarray(cpEnd)]))
}
patch('StaircasePlugin',(v,helper,replace,edit)=>{
 // The physical dungeon is on plane zero in a separate map. Use getRoom(Location).
 assert.equal(v.climb.subarray(29,45).toString('hex'),'2cb600401904b6002832150632150732')
 edit('climb',29,45,[44,25,4,182,0,79])
})
patch('StaircasePlugin$BuildDialogue',(v,helper,replace,edit)=>{
 const h=v.handle
 for(let i of [257,582,755,1008]){assert.equal(h.subarray(i,i+3).toString('hex'),'b80027');edit('handle',i,i+3,helper('buildRoom',sig))}
 // Place both ends of the route BEFORE a dynamic map reload.
 for(let [a,b,d] of [[233,260,270],[731,758,767],[984,1011,1021]]){
 let chunk=Buffer.concat([h.subarray(b,d),h.subarray(a,b)]);chunk.copy(h,a)
 }
 replace('Skill Hall','Skill Hall (25, 15,000 coins)')
 replace('Quest Hall','Quest Hall (35, 25,000 coins)')
 replace('Dungeon Stairs','Dungeon Stairs (70, 7,500 coins)')
 replace('want to build a throne room upstairs?', 'want a throne room (level 60, 150,000 coins)?')
 replace('want to build an Oubilette?', 'want an oubliette (level 65, 150,000 coins)?')
})
patch('ConstructionInterface',(v,helper,replace,edit)=>{
 assert.equal(v.handle.subarray(493,496).toString('hex'),'b60026')
 edit('handle',493,496,helper('currentHouse','('+c(P)+')'+c(HM)))
 // Only the 22 room buttons; roof and internal stair variants are not standalone rooms.
 assert.equal(v.handle.subarray(553,557).toString('hex'),'b8002ebe')
 edit('handle',553,557,[16,22])
})
patch('PortalOptionPlugin$PortalDialogue',(v,helper,replace,edit)=>{
 assert.equal(v.lambda$handle$0.subarray(146,168).toString('hex'),'2c12372bc00006b600382cb6000f2ab4000e03b6001f')
 edit('lambda$handle$0',146,168,[42,180,0,14,44,helper('admit','('+c(P)+c(P)+')V')])
})
patch('BuildRoomDialogue',(v,helper,replace,edit)=>{
 replace('Your house is too large. TODO: correct message','That room is outside the current size limit for your house.')
 assert.equal(v.open.subarray(496,514).toString('hex'),'2ab400100304bd00115903123753b6001357')
 edit('open',496,514,[42,180,0,16,44,helper('blocked','('+c(DI)+c(RP)+')V')])
})

