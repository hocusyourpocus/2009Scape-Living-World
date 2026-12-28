const fs=require('fs');
let B=(...a)=>Buffer.from(a.flat(Infinity)),U=n=>[n>>8,n&255],L=n=>[...U(n>>16),...U(n)],str=s=>[...Buffer.from(s)];
let dir='core/game/system/command/sets/',H=dir+'LocalFreeQuests',C=dir+'QuestCommandSet',P='core/game/node/entity/player/Player',Q='core/game/node/entity/player/link/quest/Quest',R=Q+'Repository',E='content/data/Quests',D='core/game/node/entity/player/link/PacketDispatch',F='kotlin/jvm/functions/Function2',O='java/lang/Object',S='java/lang/String',V='()V',reg='(L'+C+';)V',inv='(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;',one='(L'+P+';L'+E+';)I';
function builder(name,iface=[],base=1){
 let pool=[],ms=[],fields=[],cache={};
 function add(a){let k=B(a).toString('hex');if(!cache[k]){cache[k]=U(base+pool.length);pool.push(a)}return cache[k]}
 let utf=s=>add([1,U(str(s).length),str(s)]),cl=s=>add([7,utf(s)]),ref=(tag,t,n,d)=>add([tag,cl(t),add([12,utf(n),utf(d)])]),call=(op,t,n,d)=>[op,ref(10,t,n,d)],init=t=>call(183,t,'<init>',V),stat=(...x)=>call(184,...x),virt=(...x)=>call(182,...x),lit=s=>[19,add([8,utf(s)])],get=(t,n,d='L'+t+';')=>[178,ref(9,t,n,d)],make=t=>[187,cl(t),89,init(t)];
 function method(n,d,code,locals=4,acc=9,ex=[]){let body=[U(12),U(locals),L(B(code).length),code,U(ex.length),ex,U(0)];ms.push([U(acc),utf(n),utf(d),U(1),utf('Code'),L(B(body).length),body])}
 function write(file){let rest=[U(33),cl(name),cl(O),U(iface.length),iface.map(cl),U(fields.length),fields,U(ms.length),ms,U(0)];fs.writeFileSync(file,B([202,254,186,190,0,0,0,49,U(pool.length+1),pool,rest]))}
 function ctor(){method('<init>',V,[42,init(O),177],1,1)}
 return {ctor,write,utf,fields,method,ref,cl,stat,virt,lit,get,make,pool}
}
H=dir+'LocalEconomy'
let t=builder(H),eng='javax/script/ScriptEngine',m='javax/script/ScriptEngineManager',map='java/util/concurrent/ConcurrentHashMap',I='java/lang/Integer',box=t.stat(I,'valueOf','(I)Ljava/lang/Integer;')
let js=fs.readFileSync('market.js','utf8')
if(/[^\x01-\x7f]/.test(js)||js.length>1400000)throw Error('invalid script')
t.fields.push([U(25),t.utf('prices'),t.utf('L'+map+';'),U(0)])
let qn='java/util/concurrent/ArrayBlockingQueue',um='core/game/world/update/UpdateMasks',sig='(L'+um+';Lcore/game/world/update/flag/EntityFlag;Ljava/lang/Object;ZILjava/lang/Object;)Z'
t.fields.push([U(25),t.utf('nearby'),t.utf('L'+qn+';'),U(0)])
t.fields.push([U(25),t.utf('deliveries'),t.utf('L'+qn+';'),U(0)])
t.method('<clinit>',V,[t.make(map),179,t.ref(9,H,'prices','L'+map+';'),187,t.cl(qn),89,16,16,183,t.ref(10,qn,'<init>','(I)V'),179,t.ref(9,H,'nearby','L'+qn+';'),187,t.cl(qn),89,17,2,0,183,t.ref(10,qn,'<init>','(I)V'),179,t.ref(9,H,'deliveries','L'+qn+';'),177])
t.method('hear',sig,[42,43,44,29,21,4,25,5,t.stat(um,'register$default',sig),t.get(H,'nearby','L'+qn+';'),44,t.virt(qn,'offer','(Ljava/lang/Object;)Z'),87,172],6)
t.method('price','(II)I',[t.get(H,'prices','L'+map+';'),26,box,27,box,t.virt(map,'getOrDefault','(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;'),192,t.cl(I),t.virt(I,'intValue','()I'),172])
let code=[t.make(m),t.lit('nashorn'),t.virt(m,'getEngineByName','(Ljava/lang/String;)Ljavax/script/ScriptEngine;'),t.lit(js.slice(0,32000)),js.match(/[\s\S]{1,32000}/g).slice(1).map(s=>[t.lit(s),t.virt('java/lang/String','concat','(Ljava/lang/String;)Ljava/lang/String;')]),185,t.ref(11,eng,'eval','(Ljava/lang/String;)Ljava/lang/Object;'),2,0,87,177]
t.method('register',V,[code,t.virt('java/lang/Throwable','printStackTrace',V),177],1,9,[[U(0),U(B(code).length),U(B(code).length),t.cl('java/lang/Exception')]])
let ge='core/game/ge/GrandExchange',host=ge+'$Companion',sigS='(Ljava/lang/Object;II)Z'
let call=[t.get(ge,'Companion','L'+host+';'),27,28,t.virt(host,'addBotOffer','(II)Z'),89]
let ok=[t.get(H,'deliveries','L'+qn+';'),6,189,t.cl('java/lang/Object'),89,3,42,83,89,4,27,box,83,89,5,28,box,83,t.virt(qn,'offer','(Ljava/lang/Object;)Z'),87]
t.method('supply',sigS,[call,153,U(B(ok).length+3),ok,172],3)
t.write('LocalEconomy.class')
