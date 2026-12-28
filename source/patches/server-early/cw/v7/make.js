const fs=require('fs'),read=require('./read');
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
let js=fs.readFileSync('skirmish.js','utf8')
if(/[^\x01-\x7f]/.test(js)) throw Error('ascii')
let code=[t.make(m),t.lit('nashorn'),t.virt(m,'getEngineByName','(Ljava/lang/String;)Ljavax/script/ScriptEngine;'),t.lit(js),185,t.ref(11,eng,'eval','(Ljava/lang/String;)Ljava/lang/Object;'),2,0,87,177]
t.method('register',V,[code,t.virt('java/lang/Throwable','printStackTrace',V),177],1,9,[[U(0),U(B(code).length),U(B(code).length),t.cl('java/lang/Exception')]])
t.write('LocalSkirmish.class')
/*let r=read('QuestCommandSet'),extra=builder(C,[],r.N),ins=extra.stat(H,'register',V),pos=r.methods.find(m=>m.name=='defineCommands').off,at=pos+8+r.b.readUInt32BE(pos+4)-1;
let edits=[[8,2,U(r.N+extra.pool.length)],[r.cpEnd,0,extra.pool],[pos-4,4,L(r.b.readUInt32BE(pos-4)+3)],[pos+4,4,L(r.b.readUInt32BE(pos+4)+3)],[at,0,ins]]
fs.writeFileSync('edits.json',JSON.stringify(edits.map(([p,n,a])=>[p,n,B(a).toString('base64')])))
let data=r.b;for(let [p,n,a] of edits.reverse())data=Buffer.concat([data.subarray(0,p),B(a),data.subarray(p+n)])
fs.mkdirSync('mod',{recursive:true});fs.writeFileSync('mod/QuestCommandSet.class',data)
*/let test=builder('CheckMatch')
test.method('main','([Ljava/lang/String;)V',[test.make(C),test.virt(C,'defineCommands',V),['freequests','minibots','allquest'].map(n=>[test.get('core/game/system/command/CommandMapping','INSTANCE'),test.lit(n),test.virt('core/game/system/command/CommandMapping','get','(Ljava/lang/String;)Lcore/game/system/command/Command;'),test.virt(O,'getClass','()Ljava/lang/Class;'),87]),177]);test.write('CheckMatch.class')
let boot=builder('Harness')
boot.method('main','([Ljava/lang/String;)V',[boot.make(m),boot.lit('nashorn'),boot.virt(m,'getEngineByName','(Ljava/lang/String;)Ljavax/script/ScriptEngine;'),boot.lit("function exit(i){java.lang.System.exit(i)};load('../v7/boot.js');"),185,boot.ref(11,eng,'eval','(Ljava/lang/String;)Ljava/lang/Object;'),2,0,87,177]);boot.write('Harness.class')

// Per-match gate. 0 delegates to the original method, 1 denies, 2 allows.
let gate='core/game/system/command/sets/LocalGate',sig='(Ljava/lang/Object;Ljava/lang/Object;)I',fn='java/util/function/ToIntBiFunction',fd='L'+fn+';';
let g=builder(gate);g.fields.push([U(73),g.utf('rule'),g.utf(fd),U(0)])
g.method('test',sig,[g.get(gate,'rule',fd),77,44,199,U(5),3,172,44,42,43,185,g.ref(11,fn,'applyAsInt',sig),3,0,172],3)
g.write('LocalGate.class')
let r=read('Player'),a=builder(P,[],r.N),rename=[],methods=[];
for(let nm of ['isAttackable','continueAttack']){
 let m=r.methods.find(x=>x.name==nm),orig='cwOriginal'+nm;
 rename.push([m.start+2,2,a.utf(orig)])
 // 0..4 load verdict; 5 dup; 6 ifeq 13; 9 iconst_1,10 isub,11 ireturn; 12 pop
 let code=[42,43,a.stat(gate,'test',sig),89,153,U(6),4,100,172,87,42,43,44,29,a.virt(P,orig,m.sig),172]
 let sm=[U(1),76,1],body=[U(4),U(4),L(B(code).length),code,U(0),U(1),a.utf('StackMapTable'),L(B(sm).length),sm]
 methods.push([U(1),a.utf(nm),a.utf(m.sig),U(1),a.utf('Code'),L(B(body).length),body])
}
let edits=[[8,2,U(r.N+a.pool.length)],[r.cpEnd,0,a.pool],[r.methodCount,2,U(r.b.readUInt16BE(r.methodCount)+2)],...rename.sort((x,y)=>x[0]-y[0]),[r.last,0,methods]]
fs.writeFileSync('delta.json',JSON.stringify(edits.map(([p,n,v])=>[p,n,B(v).toString('base64')])))
let data=r.b;for(let [p,n,v] of edits.reverse())data=Buffer.concat([data.subarray(0,p),B(v),data.subarray(p+n)])
fs.mkdirSync('mod',{recursive:true});fs.writeFileSync('mod/Player.class',data)






