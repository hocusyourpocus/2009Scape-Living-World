function dis(name,re){const read=require('../read'),r=read("scn/"+name),filter=re||'.'
const names='nop aconst_null iconst_m1 iconst_0 iconst_1 iconst_2 iconst_3 iconst_4 iconst_5 lconst_0 lconst_1 fconst_0 fconst_1 fconst_2 dconst_0 dconst_1 bipush sipush ldc ldc_w ldc2_w iload lload fload dload aload iload_0 iload_1 iload_2 iload_3 lload_0 lload_1 lload_2 lload_3 fload_0 fload_1 fload_2 fload_3 dload_0 dload_1 dload_2 dload_3 aload_0 aload_1 aload_2 aload_3 iaload laload faload daload aaload baload caload saload istore lstore fstore dstore astore istore_0 istore_1 istore_2 istore_3 lstore_0 lstore_1 lstore_2 lstore_3 fstore_0 fstore_1 fstore_2 fstore_3 dstore_0 dstore_1 dstore_2 dstore_3 astore_0 astore_1 astore_2 astore_3 iastore lastore fastore dastore aastore bastore castore sastore pop pop2 dup dup_x1 dup_x2 dup2 dup2_x1 dup2_x2 swap iadd ladd fadd dadd isub lsub fsub dsub imul lmul fmul dmul idiv ldiv fdiv ddiv irem lrem frem drem ineg lneg fneg dneg ishl lshl ishr lshr iushr lushr iand land ior lor ixor lxor iinc i2l i2f i2d l2i l2f l2d f2i f2l f2d d2i d2l d2f i2b i2c i2s lcmp fcmpl fcmpg dcmpl dcmpg ifeq ifne iflt ifge ifgt ifle if_icmpeq if_icmpne if_icmplt if_icmpge if_icmpgt if_icmple if_acmpeq if_acmpne goto jsr ret tableswitch lookupswitch ireturn lreturn freturn dreturn areturn return getstatic putstatic getfield putfield invokevirtual invokespecial invokestatic invokeinterface invokedynamic new newarray anewarray arraylength athrow checkcast instanceof monitorenter monitorexit wide multianewarray ifnull ifnonnull goto_w jsr_w'.split(' ')
function show(i){return r.raw[i]?.[0]===3?r.raw[i].readInt32BE(1):String(r.show(i)).replace(/([a-zA-Z0-9$_]+\/)+/g,'').replace(/;|\(L/g,n=>n===';'?' ':'(')}
for(let m of r.methods)if(new RegExp(filter).test(m.name)){
 console.log('\n## '+m.name+' '+m.sig.replace(/([a-zA-Z0-9$_]+\/)+/g,'')+' '+m.acc)
 let b=m.code,i=0
 while(i<b.length){
 let start=i, op=b[i++],p='',u1=()=>b[i++],u2=()=>{i+=2;return b.readUInt16BE(i-2)},s2=()=>{i+=2;return b.readInt16BE(i-2)},s4=()=>{i+=4;return b.readInt32BE(i-4)}
 if(op===16)p=b.readInt8(i++)
 if(op===17)p=s2()
 if(op===18)p=show(u1())
 if([19,20,178,179,180,181,182,183,184,185,186,187,189,192,193,197].includes(op))p=show(u2())
 if(op===185||op===186)i+=2
 if(op===197)i++
 if(op>=21&&op<=25||op>=54&&op<=58||op===169||op===188)p=u1()
 if(op===132)p=u1()+' '+b.readInt8(i++)
 if(op>=153&&op<=168||op===198||op===199)p=start+s2()
 if(op===200||op===201)p=start+s4()
 if(op===170||op===171){i=(i+3)&~3;p='default='+ (start+s4());let low=op===170?s4():0,high=s4()-(op===171?1:0);for(let j=low;j<=high;j++)p+=' '+(op===170?j:s4())+'='+(start+s4())}
 if(op===196){let wide=u1();p=names[wide]+' '+u2();if(wide===132)p+=' '+s2()}
 console.log(start,names[op],p)
 }
}
};module.exports=dis;
