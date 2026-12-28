const [,,n,pat='.',as='',bs='']=process.argv,r=require('./read')('raw/'+n)
for(let m of r.methods.filter(m=>new RegExp(pat).test(m.name))){
console.log('METHOD',m.name,m.sig)
let b=m.code,ref=j=>r.show(j)?.replaceAll(/([a-z0-9]+\/)+/g,'').replaceAll(/\sL[^;]+;/g,'')
let ops={'00':'nop','01':'null','02':'-1','03':'0','04':'1','05':'2','06':'3','07':'4','08':'5','10':'bipush','11':'sipush','12':'ldc','13':'wldc','14':'dldc','15':'iload','19':'aload','1a':'iload0','1b':'iload1','1c':'iload2','1d':'iload3','2a':'this','2b':'arg1','2c':'arg2','2d':'arg3','2e':'iaload','32':'aaload','36':'istore','3a':'astore','3b':'istore0','3c':'istore1','3d':'istore2','3e':'istore3','4c':'astore1','4d':'astore2','4e':'astore3','4f':'iastore','53':'aastore','57':'pop','59':'dup','5a':'dup_x1','60':'iadd','64':'isub','68':'imul','6c':'idiv','84':'iinc','99':'ifeq','9a':'ifne','9b':'iflt','9c':'ifge','9d':'ifgt','9e':'ifle','9f':'ifcmpeq','a0':'ifcmpne','a1':'ifcmplt','a2':'ifcmpge','a3':'ifcmpgt','a4':'ifcmple','a5':'ifAEQ','a6':'ifANE','a7':'goto','aa':'switch','ab':'lookup','ac':'ireturn','b0':'areturn','b1':'return','b2':'gs','b3':'ps','b4':'gf','b5':'pf','b6':'iv','b7':'is','b8':'st','b9':'if','ba':'dyn','bb':'new','bc':'newarray','bd':'anewarray','be':'length','bf':'throw','c0':'checkcast','c1':'instanceof','c6':'ifnull','c7':'ifnonnull'}
for(let i=0;i<b.length;){let x=i,k=b[i++].toString(16).padStart(2,'0'),v='',s=ops[k]||k,u=()=>{let v=b.readUInt16BE(i);i+=2;return v},w=()=>{let v=b.readInt32BE(i);i+=4;return v}
if(['b2','b3','b4','b5','b6','b7','b8','b9','ba','bb','bd','c0','c1','13','14'].includes(k)){let j=u();v='@'+j+' '+ref(j);if(k==='b9'||k==='ba')i+=2}
else if(k==='12'){let j=b[i++];v='@'+j+' '+ref(j)}
else if((k>='99'&&k<='a8')||k==='c6'||k==='c7'){v=b.readInt16BE(i)+x;i+=2}
else if(k==='11'||k==='84'){v=b.readInt16BE(i);i+=2}
else if(['10','15','16','17','18','19','36','37','38','39','3a','bc'].includes(k)){v=b.readInt8(i++)}
else if(k==='aa'||k==='ab'){i=(i+3)&~3;let out={'d':x+w()},a=k==='aa'?w():0,z=k==='aa'?w():w()-1;for(let j=a;j<=z;j++){let h=k==='aa'?j:w(),y=w();if(x+y!==out.d)out[h]=x+y}v=JSON.stringify(out)}
if(x>=Number(as||0)&&x<Number(bs||1e8))console.log(x,s,v)
}
}

