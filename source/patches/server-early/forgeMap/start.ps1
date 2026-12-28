$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$sp=Join-Path $HOME '2009scape\singleplayer'
if(!(Test-Path -LiteralPath world)){
 foreach($d in 'world/game/data/players','world/game/data/playerstats','world/game/data/eco','world/game/data/logs','world/game/data/serverstore','world/game/diag'){New-Item -ItemType Directory -Path $d|Out-Null}
 foreach($d in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$sp\game\data\$d" -Destination "world\game\data" -Recurse}
 foreach($d in 'worldprops','config.json','server.jar','plugins'){Copy-Item -LiteralPath "$sp\game\$d" -Destination "world\game" -Recurse}
 Copy-Item -LiteralPath ../econ/Harness.class -Destination world
}
Set-Location world/game
& "$sp\jre\bin\java.exe" -XX:TieredStopAtLevel=1 -Xmx2600m -Xss6m -cp 'server.jar;..' Harness *> ../../scan.log
Get-Content ../../scan.log -Tail 8
exit $LASTEXITCODE
