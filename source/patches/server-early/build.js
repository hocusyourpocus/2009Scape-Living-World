const fs=require('fs'),read=require('./read');
let B=(...a)=>Buffer.from(a.flat(Infinity)),U=n=>[n>>8,n&255],L=n=>[...U(n>>16),...U(n)],str=s=>[...Buffer.from(s)];
let dir='core/game/system/command/sets/',H=dir+'LocalFreeQuests',C=dir+'QuestCommandSet',P='core/game/node/entity/player/Player',Q='core/game/node/entity/player/link/quest/Quest',R=Q+'Repository',E='content/data/Quests',D='core/game/node/entity/player/link/PacketDispatch',F='kotlin/jvm/functions/Function2',O='java/lang/Object',S='java/lang/String',V='()V',reg='(L'+C+';)V',inv='(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;',one='(L'+P+';L'+E+';)I';
let qs=read('Quests').c.filter(x=>typeof x=='string'&&/^[A-Z_]{4,}$/.test(x)).slice(1,19);qs.push(qs.splice(4,1)[0]);
function builder(name,iface=[],base=1){
 let pool=[],ms=[],fields=[],cache={};
 function add(a){let k=B(a).toString('hex');if(!cache[k]){cache[k]=U(base+pool.length);pool.push(a)}return cache[k]}
 let utf=s=>add([1,U(str(s).length),str(s)]),cl=s=>add([7,utf(s)]),ref=(tag,t,n,d)=>add([tag,cl(t),add([12,utf(n),utf(d)])]),call=(op,t,n,d)=>[op,ref(10,t,n,d)],init=t=>call(183,t,'<init>',V),stat=(...x)=>call(184,...x),virt=(...x)=>call(182,...x),lit=s=>[19,add([8,utf(s)])],get=(t,n,d='L'+t+';')=>[178,ref(9,t,n,d)],make=t=>[187,cl(t),89,init(t)];
 function method(n,d,code,locals=4,acc=9,ex=[]){let body=[U(12),U(locals),L(B(code).length),code,U(ex.length),ex,U(0)];ms.push([U(acc),utf(n),utf(d),U(1),utf('Code'),L(B(body).length),body])}
 function write(file){let rest=[U(33),cl(name),cl(O),U(iface.length),iface.map(cl),U(fields.length),fields,U(ms.length),ms,U(0)];fs.writeFileSync(file,B([202,254,186,190,0,0,0,49,U(pool.length+1),pool,rest]))}
 function ctor(){method('<init>',V,[42,init(O),177],1,1)}
 return {ctor,write,utf,fields,method,ref,cl,stat,virt,lit,get,make,pool}
}
let {ctor,write,method,cl,stat,virt,lit,get,make,ref:mapRef}=builder(H,[F]);ctor();
let r=read('QuestCommandSet'),desc=r.show(33).split(' ').pop();
method('register',reg,[42,lit('freequests'),1,1,lit('Finish unfinished Free Quests only.'),make(H),16,6,1,stat(dir+'CommandSet','define$default',desc),177]);
let packet=[42,virt(P,'getPacketDispatch','()L'+D+';')],say=virt(D,'sendMessage','(Ljava/lang/String;)V'),sb='java/lang/StringBuilder',append=virt(sb,'append','(Ljava/lang/String;)Ljava/lang/StringBuilder;'),done=virt(sb,'toString','()Ljava/lang/String;');
let start=[stat(R,'getQuests','()Ljava/util/Map;'),43,185,refMap(),2,0,192,cl(Q),77,44,199,U(5),3,172,44,42,virt(Q,'isCompleted','(L'+P+';)Z'),153,U(5),3,172,44,42,virt(Q,'finish','(L'+P+';)V'),44,42,virt(Q,'isCompleted','(L'+P+';)Z'),172];
function refMap(){return mapRef(11,'java/util/Map','get','(Ljava/lang/Object;)Ljava/lang/Object;')}
let end=B(start).length;
method('finishOne',one,[start,87,packet,make(sb),lit('Check quest and rewards: '),append,43,virt(E,'getQuestName','()Ljava/lang/String;'),append,done,say,3,172],3,9,[[U(0),U(end),U(end),cl('java/lang/Exception')]]);
method('invoke',inv,[43,192,cl(P),75,3,62,qs.map(n=>[29,42,get(E,n),stat(H,'finishOne',one),96,62]),packet,make(sb),lit('Free quests completed this run: '),append,29,virt(sb,'append','(I)Ljava/lang/StringBuilder;'),done,say,get('kotlin/Unit','INSTANCE'),176],4,1);
write('LocalFreeQuests.class');
let extra=builder(C,[],r.N),ins=extra.stat(H,'register',reg),pos=r.methods.find(m=>m.name=='defineCommands').off,at=pos+8+r.b.readUInt32BE(pos+4)-1;
let edits=[[8,2,U(r.N+extra.pool.length)],[r.cpEnd,0,extra.pool],[pos-4,4,L(r.b.readUInt32BE(pos-4)+4)],[pos+4,4,L(r.b.readUInt32BE(pos+4)+4)],[at,0,[42,ins]]];
fs.writeFileSync('edits.json',JSON.stringify(edits.map(([p,n,a])=>[p,n,B(a).toString('base64')])));
let t=builder('TestRegistration');t.method('main','([Ljava/lang/String;)V',[t.make(C),t.virt(C,'defineCommands',V),177]);t.write('TestRegistration.class');
console.log(qs,edits)
module.exports={builder,qs,B,U,H,P,Q,R,E,D,O,S,V,inv,one};
