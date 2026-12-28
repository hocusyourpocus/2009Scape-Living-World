$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if (!(Test-Path -LiteralPath Lab/game/server.jar)){ & ./clone.ps1 }
Copy-Item -LiteralPath ../zip27/Source/V10.8.jar -Destination ./Lab/game/server.jar -Force
$hash=(Get-FileHash -LiteralPath ./Lab/game/server.jar).Hash
Set-Location Lab/game
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1500m -Xss6m "-Dfarm23=allcases" -cp "../;server.jar" Harness *> ../../allcases.log
$result=$LASTEXITCODE
$lines=Get-Content -LiteralPath ../../allcases.log
$pass=@($lines|Where-Object {$_ -match '^PASS '}).Count
$lines|Where-Object {$_ -match '^FAIL|^ERROR|^PASS|^END_OK|Exception|^CLAN-DELTA'}
Write-Output "Build $hash"
if($result -ne 0 -or $pass -ne 15 -or !($lines -contains 'END_OK') -or ($lines -match '^FAIL|^ERROR')){throw "Death regression failed: $pass of 15"}
