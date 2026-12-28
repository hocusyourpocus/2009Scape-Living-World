# Replay native server tests against a V10.1 clone. The installed game is read-only.
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if(Test-Path -LiteralPath Lab){throw 'A Lab folder already exists. Run only in a clean test workspace.'}
& ./prep.ps1
& node gen.js
if($LASTEXITCODE){throw 'Failed static route validation'}
Push-Location Lab/game
try {
  & ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1710m -Xss6m '-Drun21=1' -cp 'server.jar;..' Harness *> ../../recheck.log
  if($LASTEXITCODE){throw 'Harness failed'}
} finally {
  Pop-Location
}
$log=Get-Content -LiteralPath recheck.log -Raw
if($log.Contains('PART_FAILED')){throw 'Server test reported a failed step'}
foreach($marker in 'ALL_ROUTES_PASS','[Shopkeepers] 181 indoor routes, 2 corrected spawns','SWORDS 24375','SWORDS 24376','TRADES 551 4 4','TRADES 552 3 3','TRADES 533 4 4','TRADES 557 1 1','RETURN 551','RETURN 533') {
  if(!$log.Contains($marker)){throw "Missing test output $marker"}
}
Select-String -Path recheck.log -Pattern '^ALL |^TRADES |^SWORDS |^RETURN |^ALL_ROUTES_PASS|^\[Shopkeepers\]'

