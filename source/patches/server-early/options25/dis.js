const read=require('./read'),[name,re='.',lo='0',hi='9999']=process.argv.slice(2),r=read(name)
let names="nop null -1 0 1 2 3 4 5 l0 l1 f0 f1 f2 d0 d1 bipush sipush ldc ldc_w ldc2_w iload lload fload dload aload i0 i1 i2 i3 l0 l1 l2 l3 f0 f1 f2 f3 d0 d1 d2 d3 a0 a1 a2 a3 iaload laload faload daload aaload baload caload saload istore lstore fstore dstore astore si0 si1 si2 si3 sl0 sl1 sl2 sl3 sf0 sf1 sf2 sf3 sd0 sd1 sd2 sd3 sa0 sa1 sa2 sa3 iastore lastore fastore dastore aastore bastore castore sastore pop pop2 dup dup_x1 dup_x2 dup2 dup2_x1 dup2_x2 swap iadd ladd fadd dadd isub lsub fsub dsub imul lmul fmul dmul idiv ldiv fdiv ddiv irem lrem frem drem ineg lneg fneg dneg ishl lshl ishr lshr iushr lushr iand land ior lor ixor lxor iinc i2l i2f i2d l2i l2f l2d f2i f2l f2d d2i d2l d2f i2b i2c i2s lcmp fcmpl fcmpg dcmpl dcmpg ifeq ifne iflt ifge ifgt ifle if_ieq if_ine if_ilt if_ige if_igt if_ile if_aeq if_ane goto jsr ret switch lswitch ireturn lreturn freturn dreturn areturn return gs ps gf pf call special static inter dyn new arr aarr len throw cast instof monitor brk wide multi ifnull ifnonnull".split(' ')
function fmt(s){return String(s).replace(/(?:[a-z0-9_]+\/)+/g,'').replace(/L([A-Za-z0-9_$]+);/g,'$1,')}
for(let m of r.methods.filter(x=>new RegExp(re).test(x.name))){
let b=m.code,i=0,parts=[];console.log(m.name,fmt(m.sig))
while(i<b.length){
 let j=i,n=b[i++],arg=''
 if(n==16)arg=b.readInt8(i++)
 else if(n==17){arg=b.readInt16BE(i);i+=2}
 else if(n==18)arg=fmt(r.show(b[i++]))
 else if(n==19||n==20||n>=178&&n<=187||n==189||n==192||n==193||n==197){arg=fmt(r.show(b.readUInt16BE(i)));i+=2;if(n==185||n==186)i+=2;if(n==197)i++}
 else if(n>=153&&n<=168||n==198||n==199){arg=j+b.readInt16BE(i);i+=2}
 else if(n>=21&&n<=25||n>=54&&n<=58||n==169||n==188)arg=b[i++]
 else if(n==132){arg=b[i++]+','+b.readInt8(i++)}
 else if(n==170||n==171){i=Math.ceil(i/4)*4;arg='default '+(j+b.readInt32BE(i));i+=4;let x=n==170?b.readInt32BE(i):1;if(n==170)i+=4;let z=b.readInt32BE(i);i+=4;for(let t=x;t<=z;t++){let k=t;if(n==171){k=b.readInt32BE(i);i+=4}arg+=' '+k+'='+(j+b.readInt32BE(i));i+=4}}
 if(j>=+lo&&j<+hi)parts.push(j+' '+(names[n]||n)+(arg!==''?' '+arg:''))
}
console.log(parts.join('\n'))}

