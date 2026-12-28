const fs=require('fs');
function read(n){
let b=fs.readFileSync(n==='build15ConstructionInterface'?'ConstructionInterface.class':n+'.bin'),i=8,u=()=>{let v=b.readUInt16BE(i);i+=2;return v},N=u(),c=[null],raw=[];
for(let k=1;k<N;k++){
 let p=i,t=b[i++];if(t==1){let l=u();c[k]=b.toString('utf8',i,i+=l)}else if([7,8,16,19,20].includes(t))c[k]=[u()];else if([9,10,11,12,18,17].includes(t))c[k]=[u(),u()];else if(t==15)i+=3;else if(t==3||t==4)i+=4;else if(t==5||t==6){i+=8;k++}else throw Error(t);raw[k]=b.subarray(p,i)}
let methodCount,cpEnd=i,show=j=>Array.isArray(c[j])?c[j].map(show).join(' '):c[j],methods=[];
i+=6;i+=2*u()+2;
for(let g=0;g<2;g++){
if(g)methodCount=i;let count=u();for(let j=0;j<count;j++){
 let start=i,acc=u(),name=c[u()],sig=c[u()],m=u();
 for(let l=0;l<m;l++){let a=c[u()],len=b.readUInt32BE(i);i+=4;if(a=='Code')methods.push({name,sig,acc,start,off:i,code:b.subarray(i+8,i+8+b.readUInt32BE(i+4))});i+=len}
}}
return {methodCount,last:i,b,N,c,cpEnd,show,methods,raw}}

// V7-native POH adjustments. The input bytecode must match the original V7 class signatures.
const u2=n=>[n>>>8&255,n&255],u4=n=>[...u2(n>>>16),...u2(n)],pack=(...a)=>Buffer.from(a.flat(Infinity))
const C='content/global/skill/construction/',P='core/game/node/entity/player/Player',S='core/game/node/scenery/Scenery',D=C+'Decoration',H=C+'Hotspot',B=C+'BuildHotspot',M=C+'HouseManager',T=C+'BuildHotspotType',R=C+'Room',Y=C+'HousingStyle',O=C+'CrestType',L='core/game/world/map/Location',K='core/game/node/entity/skill/Skills'
const c='L'+D+';',p='L'+P+';',h='L'+H+';',b='L'+B+';',s='L'+S+';',m='L'+M+';'
const menu='('+b+')['+c, placed='('+p+h+c+')I', ref='('+h+')'+c, target='('+m+s+')'+h, eligible='('+p+c+')Z'
function edit(name,fn){
 const r=read('build15'+name),{b:src}=r,extra=[],methods=[]
 function add(...args){extra.push(pack(...args));return r.N+extra.length-1}
 const utf=t=>{let x=Buffer.from(t);return add(1,u2(x.length),[...x])}
 const cls=t=>u2(add(7,u2(utf(t))))
 const index=(tag,c,k,d)=>u2(add(tag,cls(c),u2(add(12,u2(utf(k)),u2(utf(d))))))
 const call=(c,k,d)=>[182,index(10,c,k,d)],stat=(c,k,d)=>[184,index(10,c,k,d)],field=(c,k)=>[178,index(9,c,k,'L'+c+';')]
 function method(n,d,count,body){
 let code=[],labels={},refs=[]
 const put=(...s)=>code.push(...s.flat(Infinity)),jump=(op,l)=>{refs.push([code.length,l]);put(op,0,0)},at=l=>labels[l]=code.length
 body(put,jump,at)
 for(let [o,l] of refs){if(labels[l]===undefined)throw Error(l);code.splice(o+1,2,...u2(labels[l]-o))}
 let fs=[],prev=-1
 for(let z of [...new Set(Object.values(labels))].sort((a,b)=>a-b)){let delta=z-prev-1;prev=z;fs.push(delta<64?[delta]:[251,...u2(delta)])}
 let stack=pack(u2(fs.length),fs),attr=pack(u2(5),u2(count),u4(code.length),code,u2(0),u2(1),u2(utf('StackMapTable')),u4(stack.length),[...stack])
 methods.push(pack(u2(9),u2(utf(n)),u2(utf(d)),u2(1),u2(utf('Code')),u4(attr.length),[...attr]))
 }
 function code(n){return r.methods.find(q=>q.name===n).code}
 function patch(n,i,hex,data){let v=code(n),orig=Buffer.from(hex,'hex'),replacement=pack(data);if(!orig.equals(v.subarray(i,i+orig.length))||replacement.length>orig.length)throw Error(name+' '+n+' '+i);v.fill(0,i,i+orig.length);replacement.copy(v,i)}
 fn({call,stat,field,method,code,patch,cls})
 if(name==='Decoration')src.writeUInt16BE(3,r.methods.find(t=>t.name==='getDecoration').off)
 const originalCount=src.readUInt16BE(r.methodCount)
 const all=Buffer.concat([src.subarray(0,8),pack(u2(r.N+extra.length)),src.subarray(10,r.cpEnd),...extra,src.subarray(r.cpEnd,r.methodCount),pack(u2(originalCount+methods.length)),src.subarray(r.methodCount+2,r.last),...methods,src.subarray(r.last)])
 fs.writeFileSync(name+'.class',all)
}
edit('Decoration',({call,stat,field,method,patch,cls})=>{
 // Crest decorations use a different object ID for every family crest.
 method('getPlaced15',placed,3,(put,jump,at)=>{
 put(43,call(H,'getHotspot','()'+b),call(B,'getType','()L'+T+';'),field(T,'CREST'));jump(166,'base')
 function base(){put(44,42,call(P,'getHouseManager','()'+m),call(M,'getStyle','()L'+Y+';'),call(D,'getObjectId','(L'+Y+';)I'))}
 base();put(42,call(P,'getHouseManager','()'+m),call(M,'getCrest','()L'+O+';'),call(O,'ordinal','()I'),96,172)
 at('base');base();put(172)
 })
 patch('getDecoration',118,'19092ab60022b6002eb6002f',[42,25,8,25,9,stat(D,'getPlaced15',placed)])
 method('installed15',ref,1,(put)=>put(42,call(H,'getHotspot','()'+b),call(B,'getDecorations','()['+c),42,call(H,'getDecorationIndex','()I'),50,176))
 // Keep all entries in the persistent enum. Only the player-facing menu excludes upgrades.
 method('buildMenu15',menu,1,(put,jump,at)=>{
 const opts=()=>call(B,'getDecorations','()['+c)
 const take=n=>put(42,opts(),3+n,stat('java/util/Arrays','copyOf','([Ljava/lang/Object;I)[Ljava/lang/Object;'),192,cls('['+c),176)
 for(let n of ['WORKBENCH','PORTAL1','PORTAL2','PORTAL3']){put(42,field(B,n));jump(165,'three')}
 for(let n of ['TOOL1','TOOL2','TOOL3','TOOL4','TOOL5','CRAFTING']){put(42,field(B,n));jump(165,'one')}
 put(42,opts(),176);at('three');take(3);at('one');take(1)
 })
})
edit('BuildOptionPlugin',({call,stat,field,method,patch})=>{
 // Invisible wall cells share the corner menu. Placement remains linked to every ring component.
 let own=C+'BuildOptionPlugin'
 method('resolve15',target,2,(put,jump,at)=>{
 const spot=()=>[42,43,call(M,'getHotspot','('+s+')'+h)]
 put(spot());jump(198,'normal')
 for(let n of ['CR_INVISIBLE_WALL','CR_INVISIBLE_WALL2','CR_INVISIBLE_WALL3']){
 put(spot(),call(H,'getHotspot','()'+b),field(B,n));jump(165,'corner')}
 at('normal');put(spot(),176)
 at('corner');put(42,43,call(S,'getLocation','()L'+L+';'),call(M,'getRoom','(L'+L+';)L'+R+';'),field(B,'CR_CORNER'),call(R,'getHotspot','('+b+')'+h),176)
 })
 patch('handle',190,'b60022',stat(own,'resolve15',target))
})
edit('ConstructionInterface',({stat,patch})=>{
 for(let i of [154,175,201])patch('handle',i,'b60011',stat(D,'buildMenu15',menu))
})
edit('BuildingUtils',({stat,call,method,code,patch})=>{
 const v=code('removeDecoration')
 // Resolve the refund recipe before removeDecoration resets the saved index.
 const drop=[...v.subarray(238,250)]
 patch('removeDecoration',238,'2a19042d19072b1905b800682bb60020b800693a09',[25,7,stat(D,'installed15',ref),58,9,drop])
 for(let i of [48,56,66,141])patch('openBuildInterface',i,'b60007',stat(D,'buildMenu15',menu))
 // Display the full cost check, including the two extra rune requirements.
 method('eligible15',eligible,2,(put,jump,at)=>{
 put(42,call(P,'getSkills','()L'+K+';'),16,22,call(K,'getLevel','(I)I'),43,call(D,'getLevel','()I'));jump(161,'no')
 put(42,call(P,'getInventory','()Lcore/game/container/Container;'),43,call(D,'getItems','()[Lcore/game/node/item/Item;'),call('core/game/container/Container','containsItems','([Lcore/game/node/item/Item;)Z'),172)
 at('no');put(3,172)
 })
 patch('openBuildInterface',192,'2ab600111016b600131906b60014a10007',[42,25,6,stat(C+'BuildingUtils','eligible15',eligible),0,0,0,0,0,0,0,0,153,0,7])
})

