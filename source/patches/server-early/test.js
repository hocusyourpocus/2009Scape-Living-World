const {builder,qs,B,U,H,P,Q,R,E,D,O,S,V,inv,one}=require('./build'),fs=require('fs'),path=require('path');
function out(n,fn){let t=builder(n);t.ctor();fn(t);fs.mkdirSync(path.dirname('mock/'+n),{recursive:true});t.write('mock/'+n+'.class')}
out(P,t=>t.method('getPacketDispatch','()L'+D+';',[t.make(D),176],1,1));
out(D,t=>t.method('sendMessage','(Ljava/lang/String;)V',[t.get('java/lang/System','out','Ljava/io/PrintStream;'),43,t.virt('java/io/PrintStream','println','(Ljava/lang/String;)V'),177],2,1));
out(Q,t=>{t.fields.push([U(1),t.utf('complete'),t.utf('Z'),U(0)]);let f=t.ref(9,Q,'complete','Z');t.method('isCompleted','(L'+P+';)Z',[42,180,f,172],2,1);t.method('finish','(L'+P+';)V',[42,4,181,f,177],2,1)});
let M='java/util/HashMap',sig='L'+M+';';
out(R,t=>{t.fields.push([U(9),t.utf('list'),t.utf(sig),U(0)]);t.method('<clinit>',V,[t.make(M),179,t.ref(9,R,'list',sig),177]);t.method('getQuests','()Ljava/util/Map;',[t.get(R,'list',sig),176])});
out('TestFree',t=>{
let run=[t.make(H),t.make(P),1,t.virt(H,'invoke',inv),87],list=t.get(R,'list',sig),member=t.get(E,'ANIMAL_MAGNETISM'),check=[list,member,t.virt(M,'get','(Ljava/lang/Object;)Ljava/lang/Object;'),192,t.cl(Q),180,t.ref(9,Q,'complete','Z'),153,U(5),1,191];
t.method('main','([Ljava/lang/String;)V',[[...qs,'ANIMAL_MAGNETISM'].map((q,i)=>[list,t.get(E,q),t.make(Q),i===0?[89,4,181,t.ref(9,Q,'complete','Z')]:[],t.virt(M,'put','(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;'),87]),run,check,run,check,177])})
