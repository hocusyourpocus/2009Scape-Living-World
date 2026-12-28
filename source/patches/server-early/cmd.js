const fs=require('fs')
function build(trial){
let s=fs.readFileSync('package/'+(trial?'Trial':'Install')+'.ps1','utf8').trim().replaceAll('$PSScriptRoot','$env:FREEQUESTDIR').replaceAll('"',"'").replaceAll("'$game\\data\\players'","(Join-Path $game 'data\\players')").replaceAll("'$work\\players'","(Join-Path $work 'players')").replaceAll("'$work\\server.jar'","(Join-Path $work 'server.jar')").replaceAll("'$tmp;$env:FREEQUESTDIR'","($tmp+';'+$env:FREEQUESTDIR)").replaceAll("'Installed. Backups in $work'","'Installed. Backups in' $work")
let lines=s.split(/\r?\n/).map(x=>x.trim()).filter(Boolean).join('; ').replaceAll('{;','{').replaceAll('; }',' }');
let cmd=['@echo off','setlocal','set "FREEQUESTDIR=%~dp0."','powershell.exe -NoProfile -Command "& { '+lines+' }"','if errorlevel 1 echo Installation failed. See details above.',trial?'':'pause',''].join('\r\n')
fs.writeFileSync('package/'+(trial?'Trial':'Install')+'.cmd',cmd)
}
build(false);build(true)
