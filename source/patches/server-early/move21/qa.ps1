param([Parameter(Mandatory=$true)][string]$Jar,[ValidateSet('Trial','Control')][string]$Name='Trial',[ValidateSet('test','full')][string]$Mode='test')
$ErrorActionPreference='Stop'
$jarPath=(Resolve-Path -LiteralPath $Jar).Path
Push-Location -LiteralPath $PSScriptRoot
try {
 if(Test-Path -LiteralPath $Name){throw "Disposable lab $Name already exists. Use -Name Control for a second run."}
 & ./prep.ps1 -name $Name
 Copy-Item -LiteralPath $jarPath -Destination "$Name/game/server.jar" -Force
 Set-Location -LiteralPath "$Name/game"
 & ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1472m -Xss6m "-Dmove21=$Mode" -cp 'server.jar;..' Harness *> "../../qa-$Name.log"
 $code=$LASTEXITCODE
 Get-Content "../../qa-$Name.log" -Tail 26
 if($code -or !(Select-String -LiteralPath "../../qa-$Name.log" -Pattern '^RESULT (test|full) \d+ 0$' -Quiet)){throw "Movement QA failed, exit $code"}
} finally {Pop-Location}
