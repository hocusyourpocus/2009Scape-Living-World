const fs=require('fs'),hash=require('crypto').createHash('sha256').update(fs.readFileSync('AllInOne/Files/Setup.ps1')).digest('hex').toUpperCase()
for(let fn of ['Install','Verify','Uninstall']){
let lines=['@echo off','setlocal DisableDelayedExpansion','title 2009Scape All-in-One - '+fn,'set "AIOHOME=%~dp0."','set "AIOPATH=%~1"',
"powershell.exe -NoLogo -NoProfile -STA -Command \"$ErrorActionPreference='Stop'; try { $base=[IO.Path]::GetFullPath($env:AIOHOME); $f=Join-Path $base 'Files\\Setup.ps1'; $bytes=[IO.File]::ReadAllBytes($f); if ([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($bytes)).Replace('-','') -ne '"+hash+"') {throw 'Setup file check failed. Extract the entire ZIP again.'}; & ([scriptblock]::Create([Text.Encoding]::UTF8.GetString($bytes))) -Mode '"+fn+"' -Root $base -Target $env:AIOPATH } catch { Write-Host ('Could not finish. '+$_.Exception.Message) -ForegroundColor Red; exit 1 }\"",
'set "STATUS=%ERRORLEVEL%"','if not "%STATUS%"=="0" echo Please read the message above.','if not defined AIO_TEST_NOPAUSE pause','exit /b %STATUS%','']
fs.writeFileSync('AllInOne/'+fn+'.cmd',lines.join('\r\n'))
}
