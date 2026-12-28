const read=require('../econ/read');const op=('nop null -1 0 1 2 3 4 5 L0 L1 F0 F1 F2 D0 D1 bipush sipush ldc ldcw ldc2 il ll fl dl al il0 il1 il2 il3 ll0 ll1 ll2 ll3 fl0 fl1 fl2 fl3 dl0 dl1 dl2 dl3 a0 a1 a2 a3 ial lal fal dal aal bal cal sal ist lst fst dst ast ist0 ist1 ist2 ist3 lst0 lst1 lst2 lst3 fst0 fst1 fst2 fst3 dst0 dst1 dst2 dst3 ast0 ast1 ast2 ast3 iast last fast dast aast bast cast sast pop pop2 dup dupx1 dupx2 dup2 dup2x1 dup2x2 swap i+ l+ f+ d+ i- l- f- d- i* l* f* d* i/ l/ f/ d/ i% l% f% d% ineg lneg fneg dneg ishl lshl ishr lshr iushr lushr iand land ior lor ixor lxor iinc i2l i2f i2d l2i l2f l2d f2i f2l f2d d2i d2l d2f i2b i2c i2s lcmp fcmpl fcmpg dcmpl dcmpg ifeq ifne iflt ifge ifgt ifle eq ne lt ge gt le aeq ane goto jsr ret table look iret lret fret dret aret ret getS putS getF putF virtual special static iface invokedyn new newarr anew len throw cast instanceof enter exit wide multi ifnull ifnonnull').split(' ')
let n=process.argv[2],r=read(n);for(let m of r.methods.filter(m=>new RegExp(process.argv[3]||'.').test(m.name))){let b=m.code,i=0,s='',u=()=>b.readUInt16BE((i+=2)-2),int=()=>b.readInt32BE((i+=4)-4),c=x=>String(r.show(x)).replace(/(?:[\w$]+\/)+/g,'').replace(/ \(.*/g,'').replace(/ L\w+;$/g,'').replace(n+' ','').replace(/ \[L\w+;$/,'');console.log(m.name,m.code.length)
while(i<b.length){
let p=i,a=b[i++],v=op[a],k
if(a==16||a==188||a>=21&&a<=25||a>=54&&a<=58)v+=':'+b[i++]
if(a==17)v='n'+u()
if(a==18)v='@'+c(b[i++])
if(a==19||a==20||a>=178&&a<=187||a==189||a==192||a==193){v=(a>=182&&a<=186?'':v+' ')+c(u());if(a==185||a==186)i+=2}
if(a==132)v+=u()
if(a>=153&&a<=168||a==198||a==199)v+='>'+(p+b.readInt16BE((i+=2)-2))
if(a===170||a===171){i=(i+3)&~3;let d=int()+p,lo=a===170?int():0,hi=int()-(a===170?0:1);for(let t=lo;t<=hi;t++)v+=' '+(a===170?t:int())+'->'+(int()+p);v+=' def'+d}
s+=p+' '+v+' ';if((a>=153&&a<=177||a===198||a===199||s.length>162)&&s){console.log(s);s=''}
}if(s)console.log(s)}

