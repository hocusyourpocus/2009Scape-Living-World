$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
$py=Join-Path (Split-Path (Split-Path (Get-Command node).Source) -Parent |Split-Path -Parent) 'python\python.exe'
& $py pack.py
if($LASTEXITCODE){throw 'pack failed'}
$env:AIO_TEST_NOPAUSE='1'
$d=(Resolve-Path Lab).Path
if((Get-FileHash -LiteralPath "$d/game/server.jar").Hash -ne (Get-FileHash untouched.jar).Hash){throw 'base'}
Copy-Item -LiteralPath market.db -Destination "$d/game/data/eco/grandexchange.db"
& ./WorkshopV10_2/Install.cmd $d *> candidate.log;Get-Content candidate.log -Tail 4
if($LASTEXITCODE){throw 'install'}
Get-FileHash "$d/game/server.jar"|Select-Object -ExpandProperty Hash
