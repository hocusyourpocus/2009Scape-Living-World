const fs=require('fs')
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
H=dir+'LocalSkirmish'
let t=builder(H),eng='javax/script/ScriptEngine',m='javax/script/ScriptEngineManager'
let js=fs.readFileSync('castle7.js','utf8').replace('function hooks(I,t,reg){',()=>fs.readFileSync('cw10.js','utf8')+'\nfunction hooks(I,t,reg){').replace(" function add(id,option,fn){"," hookCW10(I,t,reg,callback)\n function add(id,option,fn){")
.replace('function step(m){','function step(m){\n if(current===m)cwRestore10(m,false)')
.replace('current=null;restart=GW.getTicks()+40','cwRestore10(m,true);current=null;restart=GW.getTicks()+40')
if(js.length>65535||!js.includes('function cwHeal10')||!js.includes('cwRestore10(m,true);current=null'))throw Error('Castle module check failed')


if(/[^\x01-\x7f]/.test(js)) throw Error('ascii')
let code=[t.make(m),t.lit('nashorn'),t.virt(m,'getEngineByName','(Ljava/lang/String;)Ljavax/script/ScriptEngine;'),t.lit(js),185,t.ref(11,eng,'eval','(Ljava/lang/String;)Ljava/lang/Object;'),2,0,87,177]
t.method('register',V,[code,t.virt('java/lang/Throwable','printStackTrace',V),177],1,9,[[U(0),U(B(code).length),U(B(code).length),t.cl('java/lang/Exception')]])
t.write('LocalSkirmish.class')


