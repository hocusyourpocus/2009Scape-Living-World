const fs=require('fs'),vm=require('vm'),crypto=require('crypto'),assert=require('assert/strict')
const hash=f=>crypto.createHash('sha256').update(fs.readFileSync(f)).digest('hex').toUpperCase()
const file=(process.argv[2]||'build2')+'.jar',out='Encounters/',lib='../full16/'
const get=f=>fs.readFileSync(f,'utf8').replace(/^\ufeff/,'')
const final=hash(file),start=hash(lib+'clean.jar'),v8=hash(lib+'installed.jar')
const template=get(lib+'pack.js')
const slice=template.indexOf('const a=readzip')
assert(slice>0)
for(let sub of ['Review','Files'])fs.mkdirSync(out+sub,{recursive:true})
for(let initial of [true,false]){
 const fr=initial?'clean':'installed',data=initial?'Full':'Update',cnt=initial?33:3
 const src=template.slice(0,slice)+'\nconst a=readzip("../full16/'+fr+'.jar"),b=readzip("'+file+'")\n'+template.slice(template.indexOf('const dif=')).
 replace('dif.length,31','dif.length,'+cnt).replace('b.n-a.n,5','b.n-a.n,'+(initial?5:0)).replaceAll('AllInOne/','Encounters/').replace("out+'Update.gz'","out+'"+data+".gz'").replace('ChangedClasses.csv',data+'Classes.csv').replaceAll('delta.json',data+'17.json')
 vm.runInNewContext(src,{require,Buffer,console:{log(){}}})
}
const full=hash(out+'Files/Full.gz'),delta=hash(out+'Files/Update.gz')
function sub(s){
 return s.replaceAll('AllInOne-V8','Encounters-V9').replaceAll('AllInOne','Encounters').replaceAll('All-in-One through Wild Frontier V8','Random Events V9').replaceAll('All-in-One','Encounters').replaceAll('All 31 class changes','Random Events V9 and all previous changes').replaceAll('all 31 changes through Wild Frontier V8','Random Events V9').replaceAll('All 31 class','Random Events V9').replaceAll('Detect exact V8','Detect exact V9').replaceAll('standalone V8','standalone V9').replaceAll('Original server restored','Previous server restored')
}
const installer=sub(get(lib+'AllInOne/Files/Setup.ps1'))
 .replace("$original='"+start+"'","$clean='"+start+"'\n$v8='"+v8+"'\n$original=$clean")
 .replace("$result='"+v8+"'","$result='"+final+"'")
 .replace(/\$update='[A-F0-9]+'/,"$update='"+delta+"'")
 .replace('42890455',fs.statSync(file).size)
 .replace('$current=Get-ServerDigest $jar',"$current=Get-ServerDigest $jar\nif($current -eq $v8){$original=$v8;Write-Host 'Detected the complete V8 server.'}\nif($current -eq $clean){$payload=Join-Path $Root 'Files\\Full.gz';$update='"+full+"';Write-Host 'Detected a clean server. V8 changes are included.'}")
 .replace(" $saved=Join-Path $last 'server.jar'"," $saved=Join-Path $last 'server.jar'\n $original=[IO.File]::ReadAllText((Join-Path $last 'original.sha256'))\n if($original -notin $clean,$v8){throw 'Unknown prior version. No files changed.'}")
 .replace('The original server is already present','The prior version is already present')
 .replace('compatible original server','compatible starting server')
 .replace('damaged Files\\Update.gz','damaged patch data')
 .replace('Use a clean copy of the supported Singleplayer release','Use V8 or the supported clean Singleplayer release')
 .replace('The update is not installed.','V9 is not installed.')
 .replace('for the custom admin commands and Castle Wars bot controls','for ::allemotes, ::randomevent and Castle Wars bot controls')
 .replace('Start Singleplayer normally. No in-game installation command is required.',"Start Singleplayer normally. Events occur automatically. Try ::allemotes with Cheats enabled.")
fs.writeFileSync(out+'Files/Setup.ps1',installer)
vm.runInNewContext(sub(get(lib+'commands.js')),{require})
for(let initial of [true,false]){
 let run=sub(get(lib+'testInstall.ps1')).replace('compatible original','compatible starting')
  .replace("$final='"+v8+"'","$final='"+final+"'")
  .replace("$base='"+start+"'","$base='"+(initial?start:v8)+"'")
  .replace('LiteralPath clean.jar','LiteralPath ../full16/'+(initial?'clean':'installed')+'.jar')
  .replace('LiteralPath installed.jar','LiteralPath '+file)
  .replaceAll('Files\\Update.gz',initial?'Files\\Full.gz':'Files\\Update.gz')
 fs.writeFileSync('test'+(initial?'Base':'V8')+'.ps1',run)
}
console.log('Source builds',start,v8)
console.log('Installer scripts',hash(out+'Files/Setup.ps1'),'output',file,final)


