const fs=require('fs');
function read(n){
let b=fs.readFileSync(n+'.class'),i=8,u=()=>{let v=b.readUInt16BE(i);i+=2;return v},N=u(),c=[null],raw=[];
for(let k=1;k<N;k++){
 let p=i,t=b[i++];if(t==1){let l=u();c[k]=b.toString('utf8',i,i+=l)}else if([7,8,16,19,20].includes(t))c[k]=[u()];else if([9,10,11,12,18,17].includes(t))c[k]=[u(),u()];else if(t==15)i+=3;else if(t==3||t==4)i+=4;else if(t==5||t==6){i+=8;k++}else throw Error(t);raw[k]=b.subarray(p,i)}
let methodCount,cpEnd=i,show=j=>Array.isArray(c[j])?c[j].map(show).join(' '):c[j],methods=[];
i+=6;i+=2*u()+2;
for(let g=0;g<2;g++){
if(g)methodCount=i;let count=u();for(let j=0;j<count;j++){
 let start=i,acc=u(),name=c[u()],sig=c[u()],m=u();
 for(let l=0;l<m;l++){let a=c[u()],len=b.readUInt32BE(i);i+=4;if(a=='Code')methods.push({name,sig,acc,start,off:i,code:b.subarray(i+8,i+8+b.readUInt32BE(i+4))});i+=len}
}}
return {methodCount,last:i,b,N,c,cpEnd,show,methods,raw}}
module.exports=read;
if(require.main===module){let [n,pat,cp]=process.argv.slice(2),r=read(n);for(let m of r.methods)if(new RegExp(pat).test(m.name))console.log(m.name,m.sig,m.acc,m.off,m.code.toString('hex').slice(0,350));if(cp)r.c.forEach((_,i)=>{if(new RegExp(cp).test(r.show(i)))console.log(i,r.show(i))})}

