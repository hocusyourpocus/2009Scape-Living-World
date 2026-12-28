param([string]$Name='probe')
$ErrorActionPreference='Stop'
Set-Location "$PSScriptRoot/Lab/game"
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1600m -Xss6m "-Dfarm23=$Name" -cp '../extra;../../../charms29/classes;server.jar;..' Harness *> "../../$Name.log"
$rc=$LASTEXITCODE
Get-Content "../../$Name.log" -Tail 14|ForEach-Object {$_.Substring(0,[Math]::Min(260,$_.Length))}
if($rc){throw "failed $rc"}

