param([ValidateSet('Lab','Trial','Checks')][string]$Name='Lab')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$src=Join-Path $HOME '2009scape\singleplayer'
$d=Join-Path $PSScriptRoot $Name
$jar="$src/game/server.jar"
if((Get-FileHash -LiteralPath $jar).Hash -ne '5A61E9A3CA7D4C519944696088DE13B8F63A69C24E3804C345DC0784B35DB1BC'){throw 'Incompatible version'}
if(Test-Path -LiteralPath $d){throw 'Already exists'}
[void][IO.Directory]::CreateDirectory("$d/game/data")
foreach($n in 'launch.bat','jre'){Copy-Item -LiteralPath "$src/$n" -Destination $d -Recurse}
foreach($n in 'worldprops','config.json','plugins','server.jar'){Copy-Item -LiteralPath "$src/game/$n" -Destination "$d/game" -Recurse}
foreach($n in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$src/game/data/$n" -Destination "$d/game/data" -Recurse}
foreach($n in 'players','playerstats','logs','serverstore','eco'){[void][IO.Directory]::CreateDirectory("$d/game/data/$n")}
foreach($n in 'Harness.class','simtest.js'){Copy-Item -LiteralPath "../econ/$n" -Destination $d}
Copy-Item "$PSScriptRoot/../zip25/Source/V10.6.jar" -Destination "$d/game/server.jar" -Force
Write-Output "Clean singleplayer lab ready"

