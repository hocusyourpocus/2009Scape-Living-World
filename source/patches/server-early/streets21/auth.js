const {fs,read,hex,cat,u,sha,check,edit}=require('./helper')
const Q='core/game/node/entity/impl/WalkingQueue',Point='core/game/world/map/Point',Deque='java/util/ArrayDeque',E='core/game/node/entity/Entity',P='core/game/node/entity/player/Player',L='core/game/world/map/Location'
function auth({r,ref,int,type,output,body,field},stepIndex){
 const approved=field('approvedAction21','Ljava/util/ArrayDeque;'),plane=field('approvedPlane21','I')
 const isAI=ref(P,'isArtificial','()Z')
 const poll=ref(Deque,'poll','()Ljava/lang/Object;'),peek=ref(Deque,'peek','()Ljava/lang/Object;'),z=ref(L,'getZ','()I')
 // Every reset invalidates authorizations, even when restarting the same path.
 let reset=body()
 reset.emit('2a01b5',approved,'2ab4000bb6000cb0')
 let clear=reset.finish('resetAction21','()L'+L+';',1+1,1,2)
 let rm=r.methods.find(m=>m.name==='reset'&&m.sig==='(Z)V')
 check(rm.code.subarray(0,7).equals(hex('2ab4000bb6000c')))
 cat(hex('2ab7'),clear,hex('000000')).copy(rm.code,0)
 // Only three engine call sites supply approved action points. Require their
 // freshly reset queue sentinel and cap the number of tiles in the action.
 let s=body()
 s.emit('2ab4000bc1',type(P));s.branch('99','done')
 s.emit('2ab4000bc0',type(P),'b6',isAI);s.branch('99','done')
 s.emit('2ab40004b900710100');s.branch('9a','done')
 s.emit('2ab40004b9',ref('java/util/Deque','peek','()Ljava/lang/Object;','0b'),'0100c00014b60026');s.branch('c7','done')
 s.emit('2ab40004b9',ref('java/util/Deque','size','()I','0b'),'01001b0460');s.branch('a3','done')
 s.emit('2a2ab4000bb6000cb6',z,'b5',plane)
 s.emit('2abb',type(Deque),'592ab40004b7',ref(Deque,'<init>','(Ljava/util/Collection;)V'),'b5',approved)
 s.emit('2ab4',approved,'b6',poll,'57')
 s.mark('done');s.emit('b1')
 let save=s.finish('rememberAction21','(I)V',5,2,2)
 for(const [name,desc,code,max] of [['nativeStile21','(II)V','2a1b1cb6005c','08'],['nativeGate21' ,'(II)V','2a1b1cb6005c','04'],['nativeAgility21','(IIZ)V','2a1b1d','1020']]){
  let wr=body();wr.emit(desc==='(IIZ)V'?'2a1b1c1db6005e':code,'2a',max,'b7',save,'b1')
  wr.finish(name,desc,4,desc==='(IIZ)V'?4:3,1)
 }
 // Consume each saved step at most once. Object identity and coordinates must
 // both match, so neither a duplicated path nor a queued step after relocation
 // inherits permission. First mismatch revokes the remainder.
 let a=body()
 a.emit('2ab4',approved);a.branch('c6','no')
 a.emit('2ab4',approved,'b6',poll,'2b');a.branch('a6','drop')
 a.emit('2ab4',plane,'2cb6',z);a.branch('a0','drop')
 a.emit('2bb600672cb6005a');a.branch('a0','drop')
 a.emit('2bb600682cb6005b');a.branch('a0','drop')
 a.emit('04ac');a.mark('drop');a.emit('2a01b5',approved);a.mark('no');a.emit('03ac')
 let allow=a.finish('consumeAction21','(L'+Point+';L'+L+';)Z',2,3,2)
 const gate=body()
 gate.emit('2ab4000bc1',type(P));gate.branch('99','delegate')
 gate.emit('2ab4000bc0',type(P),'b6',isAI);gate.branch('99','delegate')
 gate.emit('2a2b2db7',allow);gate.branch('9a','delegate')
 gate.emit('2c2db8',stepIndex);gate.branch('99','fail')
 gate.mark('delegate');gate.emit('2ab4000bb6002d2c2db6002eac');gate.mark('fail');gate.emit('03ac')
 let index=gate.finish('moveIfAllowed21','(L'+Q+';L'+Point+';L'+L+';L'+L+';)Z',3,4)
 const m=r.methods.find(m=>m.name==='update')
 for(let [get,move,point] of [[439,455,'2a2c0000000000'],[488,499,'2a190400000000']]){
  check(m.code.subarray(get,get+7).equals(hex('2ab4000bb6002d'))&&m.code.subarray(move,move+3).equals(hex('b6002e')),'queue hook')
  hex(point).copy(m.code,get);cat(hex('b8'),index).copy(m.code,move)
 }
 return output()
}
function nativeActions(){
 return [['DoorActionHandler$1','4EAFB5299926A3EF5F1973C07DCC3B629CDE2E17D15830CD49D1D56A90938972',77],['DoorActionHandler$2','16B409F819A3D5682CC9163977609E2B98017652B774CBB0982E5E47BB1DA316',65],['AgilityHandler','C683B57E778514C771EBA6ACA1784329DF7A8CF27B8FFD3FA927575842B09937',72]].map(([n,h,i])=>{
  const {r,ref,output}=edit(n,h),ag=n==='AgilityHandler',sig=ag?'(IIZ)V':'(II)V'
  const m=r.methods.find(m=>m.name===(ag?'walk':'pulse')&&m.code.length>i+2)
  check(m.code[i]===0xb6&&r.show(m.code.readUInt16BE(i+1))===Q+' addPath '+sig,'unexpected action call '+n)
  ref(Q,ag?'nativeAgility21':'nativeGate21',sig).copy(m.code,i+1);return output()
 })
}
module.exports={auth,nativeActions}

