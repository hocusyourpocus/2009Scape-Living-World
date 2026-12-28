const fs=require('fs'),hash=require('crypto')
const dest='TradeV10_1'
fs.mkdirSync(dest+'/Files',{recursive:true})
if(!fs.existsSync(dest+'/Files/Setup.jar'))fs.copyFileSync('TradeV10/Files/Setup.jar',dest+'/Files/Setup.jar')
const h=hash.createHash('sha256').update(fs.readFileSync(dest+'/Files/Setup.jar')).digest('hex').toUpperCase()
for(const mode of ['Install','Verify','Uninstall']){
 const src=fs.readFileSync('TradeV10/'+mode+'.cmd','ascii')
 const s=src.replace(/if \(\(Get-FileHash.*? -ne '[0-9A-F]+'\)/,"$sha=[Security.Cryptography.SHA256]::Create();try { $digest=[BitConverter]::ToString($sha.ComputeHash([IO.File]::ReadAllBytes($setup))).Replace('-','') } finally { $sha.Dispose() }; if ($digest -ne '"+h+"')").replace('2009Scape V10 -','2009Scape V10.1 -')
 if(!s.includes(h)||s.includes('Get-FileHash'))throw Error('wrapper')
 fs.writeFileSync(dest+'/'+mode+'.cmd',s,'ascii')
}
