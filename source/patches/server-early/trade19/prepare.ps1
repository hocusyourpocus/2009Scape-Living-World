$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$src=Join-Path $HOME '2009scape\singleplayer'
$dest=Join-Path $PSScriptRoot 'Trial'
if(Test-Path $dest){throw 'exists'}
New-Item -ItemType Directory -Path "$dest\game\data"|Out-Null
$g="$dest\game"
foreach($f in 'launch.bat','jre'){Copy-Item -LiteralPath (Join-Path $src $f) -Destination $dest -Recurse}
foreach($f in 'server.jar','worldprops','config.json','plugins'){Copy-Item -LiteralPath "$src\game\$f" -Destination $g -Recurse}
foreach($d in 'players','playerstats','logs','serverstore','eco'){New-Item -ItemType Directory -Path "$g\data\$d"|Out-Null}
$orig="$src\game\data\eco\grandexchange.db"
if(Get-ChildItem "$orig-*"){throw 'active exchange'}
Copy-Item -LiteralPath $orig -Destination "$g\data\eco"
if((Get-FileHash $orig).Hash -ne (Get-FileHash "$g\data\eco\grandexchange.db").Hash){throw 'db shift'}
foreach($f in 'server.jar','worldprops/default.conf','data/eco/grandexchange.db'){(Get-FileHash "$src/game/$f").Hash |Add-Content source-fingerprints.txt}
$env:AIO_TEST_NOPAUSE='1'
& "$dest\jre\bin\java.exe" -version 2>&1 | ForEach-Object { "$_" }
& ./TradeV10/Install.cmd $dest *> install19.log
$exit=$LASTEXITCODE
Get-Content install19.log -Last 20
if($exit){throw 'Unable to install V10'}
Copy-Item -LiteralPath "$g\server.jar" -Destination ./installed.jar
(Get-FileHash installed.jar).Hash
foreach($d in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$src\game\data\$d" -Destination "$g\data" -Recurse}
Write-Host 'Game files ready'
