const fs=require('fs'), read=require('../read'),inv=require('./inv.json')
for(let name in inv)if(new RegExp(process.argv[2]||'.').test(name)){
 let r=read('scn/'+name)
 let methods=r.methods.filter(m=>!['<init>','<clinit>'].includes(m.name)).map(m=>m.name+m.sig.replace(/L(?:[\w$]+\/)*/g,'').replaceAll(';',' '))
 console.log(name,methods.join(' '))
}
