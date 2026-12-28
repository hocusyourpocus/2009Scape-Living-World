const read=require('../read'),fs=require('fs')
const names='nop null -1 0 1 2 3 4 5 0L 1L f0 f1 f2 d0 d1 bi si ldc ldcw ldc2 iload lload fload dload aload il0 il1 il2 il3 ll0 ll1 ll2 ll3 fl0 fl1 fl2 fl3 dl0 dl1 dl2 dl3 al0 al1 al2 al3 ial lal fal dal aal bal cal sal istore lstore fstore dstore astore is0 is1 is2 is3 ls0 ls1 ls2 ls3 fs0 fs1 fs2 fs3 ds0 ds1 ds2 ds3 as0 as1 as2 as3 ias las fas das aas bas cas sas pop pop2 dup dupx1 dupx2 dup2 dup2x1 dup2x2 swap iadd ladd fadd dadd isub lsub fsub dsub imul lmul fmul dmul idiv ldiv fdiv ddiv irem lrem frem drem ineg lneg fneg dneg ishl lshl ishr lshr iushr lushr iand land ior lor ixor lxor iinc i2l i2f i2d l2i l2f l2d f2i f2l f2d d2i d2l d2f i2b i2c i2s lcmp fcmpl fcmpg dcmpl dcmpg ifeq ifne iflt ifge ifgt ifle if_ieq if_ine if_ilt if_ige if_igt if_ile if_aeq if_ane goto jsr ret tableswitch lookupswitch iret lret fret dret aret return getstatic putstatic getfield putfield call supercall static iface dynamic new newarr anewarr length throw cast instanceof enter exit wide multi ifnull ifnonnull gotow jsrw'.split(' ')
for(let f of fs.readdirSync('asm').filter(f=>f.endsWith('.class'))){
let x=read('asm/'+f.slice(0,-6)),out=[]
for(let m of x.methods){
 out.push('\n## '+m.name+' '+m.sig)
 let b=m.code
 for(let i=0;i<b.length;){let here=i,t=b[i++],a=names[t],u=()=>{i+=2;return b.readUInt16BE(i-2)},v=()=>{i+=2;return b.readInt16BE(i-2)},z=()=>{i+=4;return b.readInt32BE(i-4)}
 function symbol(k){return (x.show(k)||'').replace(/(?:[\w]+\/)+([A-Z]\w*)/g,'$1')}
 if(t===16)a+=' '+b.readInt8(i++)
 else if(t===17)a+=' '+v()
 else if(t===18)a+=' '+symbol(b[i++])
 else if([19,20,187,189,192,193,197].includes(t)||t>=178&&t<=186){a+=' '+symbol(u());if(t===185||t===186)i+=2;if(t===197)i++}
 else if((t>=21&&t<=25)||(t>=54&&t<=58)||[169,188].includes(t))a+=' '+b[i++]
 else if(t===132)a+=' '+b[i++]+' '+b.readInt8(i++)
 else if(t>=153&&t<=168||[198,199].includes(t))a+=' '+(here+v())
 else if(t===170||t===171){i=(i+3)&~3;a+=' else '+(here+z());let lo=t===170?z():0,hi=t===170?z():z()-1;for(let j=lo;j<=hi;j++)a+=' '+(t===170?j:z())+':'+(here+z())}
 else if(t===196){let t2=b[i++];i+=t2===132?4:2}
 else if(t>=200)a+=' '+z()
 out.push(here+' '+a)
 }
}
fs.writeFileSync('asm/'+f.slice(0,-6)+'.txt',out.join('\n'))
}
