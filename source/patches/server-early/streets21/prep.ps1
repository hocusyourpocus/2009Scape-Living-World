param([string]$name="Lab")
$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
$src=Join-Path $HOME '2009scape\singleplayer'
if($name -notin 'Lab','Trial','Control'){throw 'bad target'}
$d=Join-Path $PSScriptRoot $name
if(Test-Path -LiteralPath $d){throw 'already present'}
New-Item -ItemType Directory -Path "$d/game/data" |Out-Null
foreach($f in 'launch.bat','jre'){Copy-Item -LiteralPath "$src/$f" -Destination $d -Recurse}
foreach($f in 'worldprops','config.json','plugins','server.jar'){Copy-Item -LiteralPath "$src/game/$f" -Destination "$d/game" -Recurse}
foreach($f in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$src/game/data/$f" -Destination "$d/game/data" -Recurse}
foreach($sub in 'players','playerstats','logs','serverstore','eco'){New-Item -ItemType Directory -Path "$d/game/data/$sub"|Out-Null}
if((Get-FileHash "$d/game/server.jar").Hash -ne '046FFD26F02FEE6D76360CD9AFE9F1130D15CED214E03F8FEA241FE6356B00E0'){throw 'build changed'}
if(!(Test-Path ./untouched.jar)){Copy-Item -LiteralPath "$d/game/server.jar" -Destination ./untouched.jar}
if(!(Test-Path ./market.db)){
 $o="$src/game/data/eco/grandexchange.db"
 for($i=0;$i -lt 5;$i++){
  if(!(Get-ChildItem "$o-*")){Copy-Item -LiteralPath $o -Destination ./market.db;if((Get-FileHash ./market.db).Hash -eq (Get-FileHash $o).Hash){break}}
  Start-Sleep -Milliseconds 300
 }
 if($i -ge 5){throw 'market snapshot busy'}
}
Copy-Item -LiteralPath ./market.db -Destination "$d/game/data/eco/grandexchange.db"
Copy-Item -LiteralPath ../econ/Harness.class -Destination $d
Copy-Item -LiteralPath ../econ/simtest.js -Destination $d
Write-Output 'Disposable server ready.'
