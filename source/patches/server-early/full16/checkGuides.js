const fs=require('fs'),vm=require('vm'),A=require('assert/strict')
const D=process.argv[2]||'AllInOne/'
for(let p of ['Play','Construction']){
 const s=fs.readFileSync(D+p+'.html','utf8')
 let n=0
 for(let [,f] of s.matchAll(/href="([^"]+)"/g)){
  A(f.startsWith('#')?s.includes('id="'+f.slice(1)+'"'):fs.existsSync(D+f),f);n++
 }
 const ids={},create=()=>({value:'',textContent:'',innerHTML:'',appendChild(){},replaceChildren(){}})
 for(let [,id] of s.matchAll(/id="([^"]+)"/g))ids[id]=create()
 if(ids.level)ids.level.value=99
 const document={getElementById:id=>ids[id],createElement:create}
 vm.runInNewContext(s.match(/<script>([\s\S]*?)<\/script>/)[1],{document},{timeout:2000})
 function check(q){let count=ids.count.textContent;console.log(p,n,'links /',count);A(count.startsWith(q+' of '),count)}
 if(p==='Play'){
  check(149);ids.status.value='Available';ids.status.onchange();check(71)
  ids.status.value='Coming soon';ids.status.onchange();check(78)
  ids.status.value='';ids.term.value='tower of life';ids.term.oninput();check(1)
 }else{
  check(698);A(ids.count.textContent.includes('102 distinct flatpacks'))
  ids.kind.value='Upgrade';ids.kind.oninput();check(25);ids.reset.onclick();check(698)
  ids.query.value='crude wooden chair';ids.query.oninput();check(3)
 }
}
let items=fs.readdirSync(D,{recursive:true}).filter(f=>fs.statSync(D+f).isFile())
console.log(items.length,'files')
for(let f of items){
 A(!/\.(jar|sqlite|db|conf|exe)$/.test(f),f)
 if(f.endsWith('gz'))continue
 const s=fs.readFileSync(D+f,'utf8')
 A(!/USERNAME|[A-Za-z]:[\\/]Users[\\/]|C:\\home\\agent/i.test(s),f)
 if(f.endsWith('.csv'))A(!/(?:\r?\n|,)"?[=@+][-a-z]/i.test(s),f)
}
