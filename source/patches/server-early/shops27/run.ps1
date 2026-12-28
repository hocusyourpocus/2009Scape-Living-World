param([switch]$Mock,[switch]$Integrated)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$cp=if($Integrated){'server.jar;..'}else{'../extra;server.jar;..'}
$arg=if($Mock){'-Dmock=true'}else{'-Dmock=false'}
$log=if($Mock){'mock.log'}elseif($Integrated){'integrated.log'}else{'shops.log'}
Set-Location Lab/game
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1600m -Xss6m '-Dfarm23=shopping' $arg -cp $cp Harness *> "../../$log"
$rc=$LASTEXITCODE
Get-Content "../../$log" -Tail 20|ForEach-Object {$_.Substring(0,[Math]::Min(260,$_.Length))}
if($rc){throw "failed $rc"}

