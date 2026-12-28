param([ValidateSet('Lab','Trial','Checks')][string]$Name='Lab')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$src=Join-Path $HOME '2009scape\singleplayer'
$d=Join-Path $PSScriptRoot $Name
$jar="$src/game/server.jar"
if((Get-FileHash -LiteralPath $jar).Hash -ne '0FD4D9321B02CD5A9EF2A681752357F2A15C401D3A9E3158C8D3D561C4FFA0D9'){throw 'Incompatible version'}
if(Test-Path -LiteralPath $d){throw 'Already exists'}
[void][IO.Directory]::CreateDirectory("$d/game/data")
foreach($n in 'launch.bat','jre'){Copy-Item -LiteralPath "$src/$n" -Destination $d -Recurse}
foreach($n in 'worldprops','config.json','plugins','server.jar'){Copy-Item -LiteralPath "$src/game/$n" -Destination "$d/game" -Recurse}
foreach($n in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$src/game/data/$n" -Destination "$d/game/data" -Recurse}
foreach($n in 'players','playerstats','logs','serverstore','eco'){[void][IO.Directory]::CreateDirectory("$d/game/data/$n")}
foreach($n in 'Harness.class','simtest.js'){Copy-Item -LiteralPath "../econ/$n" -Destination $d}
Write-Output "Clean singleplayer lab ready"



