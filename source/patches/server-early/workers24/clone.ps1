param([ValidateSet('Lab','Trial','Checks')][string]$Name='Lab')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$src=Join-Path $HOME '2009scape\singleplayer'
$d=Join-Path $PSScriptRoot $Name
$jar="$src/game/server.jar"
if((Get-FileHash -LiteralPath $jar).Hash -ne '3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147'){throw 'Incompatible version'}
if(Test-Path -LiteralPath $d){throw 'Already exists'}
[void][IO.Directory]::CreateDirectory("$d/game/data")
foreach($n in 'launch.bat','jre'){Copy-Item -LiteralPath "$src/$n" -Destination $d -Recurse}
foreach($n in 'worldprops','config.json','plugins','server.jar'){Copy-Item -LiteralPath "$src/game/$n" -Destination "$d/game" -Recurse}
foreach($n in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$src/game/data/$n" -Destination "$d/game/data" -Recurse}
foreach($n in 'players','playerstats','logs','serverstore','eco'){[void][IO.Directory]::CreateDirectory("$d/game/data/$n")}
foreach($n in 'Harness.class','simtest.js'){Copy-Item -LiteralPath "../econ/$n" -Destination $d}
if(!(Test-Path -LiteralPath 'Market.db')){
 $db="$src/game/data/eco/grandexchange.db"
 for($j=0;$j -lt 15;$j++){
  if(!(Get-ChildItem "$db-*")){
   $pre=(Get-FileHash -LiteralPath $db).Hash
   Copy-Item -LiteralPath $db -Destination Market.db
   if(!(Get-ChildItem "$db-*") -and $pre -eq (Get-FileHash -LiteralPath $db).Hash -and $pre -eq (Get-FileHash -LiteralPath Market.db).Hash){break}
  }
  Start-Sleep -Milliseconds 300
 }
 if($j -ge 15){throw 'Busy exchange'}
}
Copy-Item Market.db "$d/game/data/eco/grandexchange.db"
Write-Output 'Isolated test copy ready.'

