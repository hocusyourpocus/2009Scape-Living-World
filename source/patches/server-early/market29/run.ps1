param([string]$Test='probe',[string]$Jar='server.jar',[string]$Group='Lab')
$ErrorActionPreference='Stop'
Set-Location "$PSScriptRoot\$Group\game"
$log="../../$Group-$Test.log"
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1900m -Xss6m "-Dfarm23=$Test" -cp "$Jar;.." Harness *> $log
$code=$LASTEXITCODE
Get-Content $log -Tail 20
exit $code
