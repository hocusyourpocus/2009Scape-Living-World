param([string]$name='check')
Set-Location Lab/game
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1600m -Xss6m "-Dfarm23=$name" -cp '../../classes;server.jar;..' Harness *> "../../$name.log"
$rc=$LASTEXITCODE
Get-Content "../../$name.log" -Tail 30 | ForEach-Object { $_.Substring(0,[Math]::Min(225,$_.Length)) }
if($rc){throw "failed $rc"}
