param([string]$Patch='Encounters')
$ErrorActionPreference='Stop'
$env:AIO_TEST_NOPAUSE='1'
$pdir=(Get-Item -LiteralPath $Patch).FullName
$fixture=Join-Path (Get-Location).Path ('Test path & clean [copy] '+[Guid]::NewGuid().ToString('N').Substring(0,6))
$game=Join-Path $fixture 'game';$pkg=Join-Path $fixture 'Encounters'
foreach($sub in 'worldprops','data\players\retained','data\eco'){[IO.Directory]::CreateDirectory((Join-Path $game $sub))|Out-Null}
$jar=Join-Path $game 'server.jar'; $db=Join-Path $game 'data\eco\grandexchange.db'
$marker=Join-Path $game 'data\players\retained\profile'
$cfg=Join-Path $game 'worldprops\default.conf'
$other=Join-Path $game 'client.jar'
$base='BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2'
$final='DB8CE7CD1AD50472241B719D431EB93BFAA7632AC20718A7AB4DD08C580BCB36'
$jarBase=(Get-Item -LiteralPath ../full16/installed.jar).FullName
$jarLive=(Get-Item -LiteralPath build2.jar).FullName
$backup=Join-Path $game 'Encounters-backup'
Copy-Item -LiteralPath $pdir -Destination $pkg -Recurse
Copy-Item -LiteralPath $jarBase -Destination $jar
[IO.File]::WriteAllText($cfg,"enable_bots = true"+[Environment]::NewLine+"i_want_to_cheat = false")
$cfhash=(Get-FileHash -LiteralPath $cfg).Hash
[IO.File]::WriteAllText($other,'untouched')
[IO.File]::WriteAllText($db,'fixture')
[IO.File]::WriteAllText($marker,'fresh save')
$script:total=0
function Invoke-SetupCase([string]$test,[string]$cmd,[bool]$success,[string]$expected,[string]$phrase,[string]$arg=''){
 $path=Join-Path $pkg ($cmd+'.cmd')
 $lines=if($arg){& $path $arg 2>&1}else{& $path 2>&1}
 $code=$LASTEXITCODE
 $res=$lines -join [Environment]::NewLine
 if((($code -eq 0) -ne $success) -or ((Get-FileHash -LiteralPath $jar).Hash -ne $expected) -or ($res -notmatch $phrase)){throw "$test failed. Code $code. $res"}
 if([IO.File]::ReadAllText($other) -ne 'untouched' -or (Get-FileHash -LiteralPath $cfg).Hash -ne $cfhash){throw 'Other files changed'}
 Write-Host 'CHECK PASS' $test
 $script:total++
}
Invoke-SetupCase 'Recognize original from beside launch.bat' Verify $true $base 'compatible starting'
$gz=Join-Path $pkg 'Files\Update.gz';$scriptFile=Join-Path $pkg 'Files\Setup.ps1'
[IO.File]::AppendAllText($gz,'damaged')
Invoke-SetupCase 'Reject corrupt payload' Install $false $base 'damaged'
[IO.File]::Copy((Join-Path $pdir 'Files\Update.gz'),$gz,$true)
[IO.File]::AppendAllText($scriptFile,'changed')
Invoke-SetupCase 'Reject changed installer script' Install $false $base 'Setup file check failed'
[IO.File]::Copy((Join-Path $pdir 'Files\Setup.ps1'),$scriptFile,$true)
[IO.File]::AppendAllText($jar,'unsupported')
Invoke-SetupCase 'Reject wrong server' Install $false (Get-FileHash -LiteralPath $jar).Hash 'Different server build'
[IO.File]::Copy($jarBase,$jar,$true)
[IO.File]::WriteAllText($db+'-journal','test')
Invoke-SetupCase 'Reject busy exchange' Install $false $base 'active Grand Exchange'
Remove-Item -LiteralPath ($db+'-journal')
$busy=[IO.File]::Open($db,'Open','ReadWrite','None')
try {Invoke-SetupCase 'Reject locked database' Install $false $base 'exclusive access'} finally {$busy.Dispose()}
[IO.File]::Copy($jarLive,$jar,$true)
Invoke-SetupCase 'Do not take over standalone V9' Install $true $final 'already present'
Invoke-SetupCase 'No uninstall without ownership' Uninstall $false $final 'No matching Encounters backup'
[IO.File]::Copy($jarBase,$jar,$true)
Invoke-SetupCase 'One-click install from path with spaces and symbols' Install $true $final 'Installed and verified'
$records=@(Get-ChildItem -LiteralPath $backup -Directory)
if($records.Count -ne 1){throw 'backup count'}
$bdir=$records[0].FullName;$saved=Join-Path $bdir 'server.jar'
if((Get-FileHash -LiteralPath $saved).Hash -ne $base -or [IO.File]::ReadAllText((Join-Path $bdir 'grandexchange.db')) -ne 'fixture' -or [IO.File]::ReadAllText((Join-Path $bdir 'players\retained\profile')) -ne 'fresh save'){throw 'incomplete backup'}
Invoke-SetupCase 'Detect exact V9 after install' Verify $true $final 'Random Events V9'
Invoke-SetupCase 'Idempotent repeat install' Install $true $final 'already present'
if(@(Get-ChildItem -LiteralPath $backup -Directory).Count -ne 1){throw 'duplicate backup'}
[IO.File]::AppendAllText($saved,'wrong')
Invoke-SetupCase 'Reject damaged backup' Uninstall $false $final 'damaged original backup'
[IO.File]::Copy($jarBase,$saved,$true)
[IO.File]::WriteAllText($db,'later database')
[IO.File]::WriteAllText($marker,'updated progress')
Invoke-SetupCase 'Rollback after play' Uninstall $true $base 'Previous server restored'
if([IO.File]::ReadAllText($marker) -ne 'updated progress' -or [IO.File]::ReadAllText($db) -ne 'later database'){throw 'lost progress'}
Invoke-SetupCase 'Repeat rollback' Uninstall $true $base 'already present'
Invoke-SetupCase 'Explicit game folder install' Install $true $final 'Installed and verified' $game
Invoke-SetupCase 'Select correct backup when reinstalling' Uninstall $true $base 'Previous server restored' $fixture
$nested=Join-Path $fixture '2009Scape-Encounters-V9'
[IO.Directory]::CreateDirectory($nested)|Out-Null
$pkg=Join-Path $nested 'Encounters'
Copy-Item -LiteralPath $pdir -Destination $pkg -Recurse
[IO.File]::Move($db,$db+'.test')
[IO.Directory]::Move((Join-Path $game 'data\players'),(Join-Path $game 'data\players.test'))
Invoke-SetupCase 'First run with Windows extraction folder and no database or players' Install $true $final 'Installed and verified'
if([IO.File]::Exists($db) -or [IO.Directory]::Exists((Join-Path $game 'data\players'))){throw 'Unwanted test data'}
Invoke-SetupCase 'Read-only verification after nested extraction' Verify $true $final 'Random Events V9'
Invoke-SetupCase 'Invalid explicit selection cannot fall back to another game' Install $false $final 'No Singleplayer installation' $pkg
Invoke-SetupCase 'Uninstall from nested path' Uninstall $true $base 'Previous server restored'
Write-Host 'All installer checks verified' $script:total

