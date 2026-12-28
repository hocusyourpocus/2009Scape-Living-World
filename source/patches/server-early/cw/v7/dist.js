const fs=require('fs'),hash=f=>require('crypto').createHash('sha256').update(fs.readFileSync(f)).digest('hex').toUpperCase()
const dest='CastleWars-v7';fs.mkdirSync(dest,{recursive:true})
for(let f of ['LocalSkirmish.class','CheckMatch.class','skirmish.js'])fs.copyFileSync(f,dest+'/'+f)
let s=fs.readFileSync('../v2/CastleWars-v2/Install.cmd','utf8').replaceAll('CastleWars-v2','CastleWars-v7').replace(/1B85[A-F0-9]{60}/,'FB05B3198B7038CB82D76C17B1713E2C6B5A106702B101DD57443220FB5D2A20').replace(/68340B[A-F0-9]{58}/,hash('LocalSkirmish.class')).replace(/E17430[A-F0-9]{58}/,hash('CheckMatch.class')).replace(/\$gate=Join-Path.*?Add-Type/,'Add-Type').replace(/\$entry=\$z.GetEntry.*?\$z.GetEntry\(\$dir/,()=>'$z.GetEntry($dir').replace(/\[IO.Compression.ZipFileExtensions\].*?\$gate.*?Out-Null; /,'').replace('original build','required V6 build')
s=s.replace('::minibots castlewars 20','::minibots castlewars 50');let u=s.slice(0,s.indexOf('if((Get-LocalDigest $jar)'))+String.raw`$work=Get-ChildItem -LiteralPath $backup -Directory | Sort-Object Name -Descending | Select-Object -First 1 -ExpandProperty FullName; $old=Join-Path $work 'server.jar'; if((Get-LocalDigest $old) -ne $expected -or (Get-LocalDigest $jar) -ne [IO.File]::ReadAllText((Join-Path $work 'installed.sha256'))){throw 'Server changed or backup missing. No changes made.'}; $tmp=Join-Path $work 'restore.jar'; Copy-Item -LiteralPath $old -Destination $tmp; Check-Closed; [IO.File]::Replace($tmp,$jar,(Join-Path $work 'removed.jar')); Write-Host 'Restored Castle Wars V6. Free Quests and current saves retained.' }"
if errorlevel 1 echo Restore failed.
pause
`.replace(/\r?\n/g,'\r\n')
for(let [name,cmd] of [['Install',s],['Uninstall',u]]){
 fs.writeFileSync(dest+'/'+name+'.cmd',cmd)
 fs.writeFileSync(dest+'/Test'+name+'.cmd',cmd.replace("Join-Path $HOME '2009scape\\singleplayer\\game'",()=>"'"+process.cwd()+"\\installtest\\game'").replace("Join-Path (Split-Path $game) 'jre\\bin\\java.exe'",()=>"Join-Path $HOME '2009scape\\singleplayer\\jre\\bin\\java.exe'").replace('pause',''))
}






