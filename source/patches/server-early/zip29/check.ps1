param([switch]$Dummy,[switch]$Keep,[string]$Package='')
$ErrorActionPreference='Stop'
Set-StrictMode -Version 2.0
$dirBase=if($Dummy){Join-Path $PSScriptRoot 'Demo'}else{$PSScriptRoot}
$meta=Get-Content -LiteralPath (Join-Path $dirBase 'release-meta.json') -Raw|ConvertFrom-Json
$sourceRoot=Join-Path $dirBase 'Source'
if(!$Package){$Package=Join-Path $dirBase 'LivingWorld-V10.10'}
$pkg=(Get-Item -LiteralPath $Package).FullName
$base=Join-Path $dirBase ('qa-'+[guid]::NewGuid().ToString('N').Substring(0,8))
$profileDir=Join-Path $base 'User & Sample [2]'
$log=Join-Path $dirBase 'install-checks.log'
$priorProfile=$env:USERPROFILE
$priorQuiet=$env:AIO_TEST_NOPAUSE
$count=0
function Assert-FixturePath([string]$p,[string]$boundary){
 $full=[IO.Path]::GetFullPath($p)
 if(!$full.StartsWith($boundary+'\',[StringComparison]::OrdinalIgnoreCase)){throw "Not a test path $full"}
 $q=$full
 while($q.Length -ge $boundary.Length){
  if([IO.File]::Exists($q) -or [IO.Directory]::Exists($q)){
   if([IO.File]::GetAttributes($q) -band [IO.FileAttributes]::ReparsePoint){throw "Linked path was not expected $q"}
  }
  $q=[IO.Path]::GetDirectoryName($q)
 }
}
function Write-CheckLog([string]$msg){
 Add-Content -LiteralPath $log -Value $msg -Encoding ascii
 Write-Output $msg
}
function Check-Result($Test,[string]$Message){
 if(!$Test){throw "Failed check $Message"}
 $script:count++
 Write-CheckLog "PASS $Message"
}
function Get-TestHash([string]$file){
 return (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash
}
function Invoke-TestCommand([string]$Action,[string]$Target,[bool]$ShouldSucceed,[string]$Phrase){
 if($Action -notin 'Verify','Install','Uninstall'){throw 'Wrong command'}
 $cmd=Join-Path $pkg ($Action+'.cmd')
 Assert-FixturePath $cmd $dirBase
 if($Target){
  Assert-FixturePath $Target $base
  $output=& $cmd $Target 2>&1
 }else{
  if($env:USERPROFILE -ne $profileDir){throw 'Test profile is missing'}
  foreach($q in $pkg,[IO.Path]::GetDirectoryName($pkg),[IO.Path]::GetDirectoryName([IO.Path]::GetDirectoryName($pkg))){
   foreach($k in 'server.jar','game\server.jar'){
    if([IO.File]::Exists((Join-Path $q $k))){Assert-FixturePath $q $base}
   }
  }
  $output=& $cmd 2>&1
 }
 $status=$LASTEXITCODE
 $text=$output -join ' '
 $script:lastResponse=$text
 if((($status -eq 0) -ne $ShouldSucceed) -or !$text.Contains($Phrase)){throw "$Action $status expected '$Phrase' got $text"}
 Check-Result $true "$Action returned '$Phrase'"
}
function New-GameFixture([string]$Path,[string]$Version){
 Assert-FixturePath $Path $base
 if($Version -notin 'V10.3','V10.4','V10.5','V10.6','V10.7','V10.8','V10.9','V10.10'){throw 'Unexpected fixture version'}
 $script:dir=$Path
 $script:game=Join-Path $dir 'game'
 $script:jar=Join-Path $game 'server.jar'
 $script:settings=Join-Path $game 'worldprops\default.conf'
 $script:player=Join-Path $game 'data\players\fixture.json'
 $script:market=Join-Path $game 'data\eco\grandexchange.db'
 $script:backup=Join-Path $game 'LivingWorld-Patches\V10.10'
 foreach($f in $settings,$player,$market){[void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($f))}
 [IO.File]::Copy((Join-Path $sourceRoot "$Version.jar"),$jar)
 [IO.File]::WriteAllText($settings,"enable_bots = true" + [Environment]::NewLine + "i_want_to_cheat = false")
 [IO.File]::WriteAllText((Join-Path $dir 'launch.bat'),'@echo fixture')
 [IO.File]::WriteAllText($player,'{"level":4}')
 [IO.File]::WriteAllText($market,'test exchange')
 $script:before=Get-TestHash $jar
 $script:configHash=Get-TestHash $settings
}
Assert-FixturePath $pkg $dirBase
Assert-FixturePath $sourceRoot $dirBase
Assert-FixturePath $base $dirBase
Assert-FixturePath $log $dirBase
if([IO.Path]::GetFileName($pkg) -ne 'LivingWorld-V10.10'){throw 'Wrong package name'}
if(Test-Path -LiteralPath $base){throw 'Test folder already exists'}
if($meta.current -ne 'V10.10' -or $meta.sources.'V10.3' -ne '3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147' -or $meta.sources.'V10.4' -ne '9E60A27AE7CEF1C79AEDAC3ED900B043757D5BC3A6AF0578FB5760AFB5E65A1E' -or $meta.sources.'V10.5' -ne 'F327F023B2745449FB9F792A954BF1DB8B94DB72B1C721F52C61ACF7BB52D75D' -or $meta.sources.'V10.6' -ne '5A61E9A3CA7D4C519944696088DE13B8F63A69C24E3804C345DC0784B35DB1BC' -or $meta.sources.'V10.7' -ne 'CF5F57AC3F7611EFC715C0D41745ECB8C27035E72963ECCDF3FE00521BA67E30' -or $meta.sources.'V10.8' -ne 'CB81889B7E29DA203B3EF32AAC12222CB14B85771CAD1DED5085F2CEF20C5D84' -or $meta.sources.'V10.9' -ne '0FD4D9321B02CD5A9EF2A681752357F2A15C401D3A9E3158C8D3D561C4FFA0D9' -or @($meta.sources.PSObject.Properties).Count -ne 7){throw 'Unexpected source versions'}
$finalHash=$meta.hash
$pass=$false
try{
 [void][IO.Directory]::CreateDirectory($base)
 $env:USERPROFILE=$profileDir
 $env:AIO_TEST_NOPAUSE='1'
 Set-Content -LiteralPath $log -Encoding ascii -Value "Windows installer tests   $finalHash"
 Write-CheckLog ("Checked payload " + (Get-TestHash (Join-Path $pkg "Files\Update.gz")))
 Write-CheckLog ("Checked setup " + (Get-TestHash (Join-Path $pkg "Files\Setup.ps1")))
 Check-Result ((Get-TestHash "$sourceRoot\V10.10.jar") -eq $finalHash) 'Target JAR digest'
 foreach($v in 'V10.9','V10.3','V10.4','V10.5','V10.6','V10.7','V10.8'){
  if($v -eq 'V10.9'){
   New-GameFixture "$profileDir\2009scape\singleplayer" $v
   $target=''
  }else{
   New-GameFixture "$base\$v & Copy [5]\singleplayer" $v
   $target=$dir
  }
  if($v -eq 'V10.9'){
   $olderBackup=Join-Path $game 'LivingWorld-Patches\V10.9\20261220-170000-000-000000000001'
   [void][IO.Directory]::CreateDirectory($olderBackup)
   $sentinel=Join-Path $olderBackup 'previous.jar'
   [IO.File]::WriteAllText($sentinel,'previous installer backup')
  }
  Write-CheckLog "START $v"
  Check-Result ($before -eq $meta.sources.$v) "$v input digest"
  Invoke-TestCommand Verify $target $true "Detected    $v"
  Check-Result ((Get-TestHash $jar) -eq $before -and !(Test-Path -LiteralPath $backup)) "$v verification is read-only"
  Invoke-TestCommand Install $target $true 'Installed and verified Living World V10.10'
  $prev=@(Get-ChildItem -LiteralPath $backup -Recurse -File -Filter previous.jar)
  Check-Result ($prev.Count -eq 1 -and (Get-TestHash $prev[0].FullName) -eq $before -and (Get-TestHash $jar) -eq $finalHash) "$v exact backup and installation"
  Check-Result ((Get-TestHash $settings) -eq $configHash -and [IO.File]::ReadAllText($player) -eq '{"level":4}' -and [IO.File]::ReadAllText($market) -eq 'test exchange') "$v settings, save and market retained"
  [IO.File]::WriteAllText($player,'{"level":23,"attributes":{"money-pouch27":"1234"}}')
  [IO.File]::WriteAllText($market,'later sale')
  Invoke-TestCommand Verify $target $true 'already installed'
  Invoke-TestCommand Install $target $true 'already installed'
  Check-Result (@(Get-ChildItem -LiteralPath $backup -Directory).Count -eq 1 -and (Get-TestHash $jar) -eq $finalHash) "$v repeat installation is a no-op"
  Invoke-TestCommand Uninstall $target $true "Restored $v."
  Check-Result ($lastResponse.Contains('cannot access the money pouch') -eq ($v -notin 'V10.8','V10.9')) "$v appropriate money pouch rollback guidance"
  Check-Result ((Get-TestHash $jar) -eq $before -and (Get-TestHash $settings) -eq $configHash -and [IO.File]::ReadAllText($player) -eq '{"level":23,"attributes":{"money-pouch27":"1234"}}' -and [IO.File]::ReadAllText($market) -eq 'later sale') "$v rollback with later game progress retained"
  if($v -eq 'V10.9'){
   Check-Result ([IO.File]::ReadAllText($sentinel) -eq 'previous installer backup') 'V10.9 prior backup retained after rollback'
   Invoke-TestCommand Install (Join-Path $dir 'game') $true 'Installed and verified'
   $stamp=Get-ChildItem -LiteralPath $backup -Recurse -File -Filter installed.sha256 | Sort-Object FullName -Descending | Select-Object -First 1
   [IO.File]::WriteAllText($stamp.FullName,'test-mismatch')
   Invoke-TestCommand Uninstall $dir $false 'receipt does not match'
   Check-Result ((Get-TestHash $jar) -eq $finalHash) 'Bad installation receipt leaves server unchanged'
   [IO.File]::WriteAllText($stamp.FullName,$finalHash)
   Invoke-TestCommand Uninstall $dir $true 'Restored V10.9.'
   Check-Result ((Get-TestHash $jar) -eq $before -and [IO.File]::ReadAllText($sentinel) -eq 'previous installer backup') 'Repaired receipt allows a clean V10.9 restore'
  }
  if($v -eq 'V10.4'){
   Invoke-TestCommand Uninstall $target $true 'Nothing changed'
   Invoke-TestCommand Install (Join-Path $dir 'launch.bat') $true 'Installed and verified'
   Check-Result (@(Get-ChildItem -LiteralPath $backup -Directory).Count -eq 2) 'Reinstallation retains backup history'
   Invoke-TestCommand Uninstall $jar $true 'Restored V10.4.'
  }
 }
 New-GameFixture "$base\Faults\singleplayer" 'V10.3'
 $default="$profileDir\2009scape\singleplayer\game\server.jar"
 Invoke-TestCommand Install "$base\invalid" $false 'No compatible game folder'
 Check-Result ((Get-TestHash $default) -eq $meta.sources.'V10.9') 'An invalid drag path never falls back to the default installation'
 foreach($locked in $jar,$market){
  $lock=[IO.File]::Open($locked,'Open','Read','Read')
  try{Invoke-TestCommand Install $dir $false 'Close Singleplayer'}finally{$lock.Dispose()}
 }
 [IO.File]::WriteAllText(($market+'-wal'),'active')
 Invoke-TestCommand Install $dir $false 'database is active'
 Remove-Item -LiteralPath ($market+'-wal')
 [IO.File]::AppendAllText($jar,'unsupported')
 $unknown=Get-TestHash $jar
 Invoke-TestCommand Install $dir $false 'Unknown server build'
 Check-Result ((Get-TestHash $jar) -eq $unknown) 'Unknown build unchanged'
 [IO.File]::Copy("$sourceRoot\V10.3.jar",$jar,$true)
 $good=$pkg
 $pkg=Join-Path $dir 'Package test'
 Copy-Item -LiteralPath $good -Destination $pkg -Recurse
 Invoke-TestCommand Verify '' $true 'Detected    V10.3'
 [IO.File]::AppendAllText("$pkg\Files\Update.gz",'damage')
 Invoke-TestCommand Install '' $false 'damaged update data'
 [IO.File]::AppendAllText("$pkg\Files\Setup.ps1",'damage')
 Invoke-TestCommand Install '' $false 'Setup file check failed'
 $pkg=$good
 Check-Result ((Get-TestHash $jar) -eq $before -and !(Test-Path -LiteralPath $backup)) 'Invalid package rejected without touching server'
 Invoke-TestCommand Install $dir $true 'Installed and verified'
 $prior=Get-ChildItem -LiteralPath $backup -Recurse -File -Filter previous.jar
 [IO.File]::AppendAllText($prior.FullName,'damage')
 Invoke-TestCommand Uninstall $dir $false 'damaged backup'
 Check-Result ((Get-TestHash $jar) -eq $finalHash) 'Corrupt backup rejected'
 New-GameFixture "$base\Standalone\singleplayer" 'V10.10'
 Invoke-TestCommand Install $dir $true 'already installed'
 Invoke-TestCommand Uninstall $dir $false 'No matching'
 Check-Result ((Get-TestHash $jar) -eq $finalHash -and !(Test-Path -LiteralPath $backup)) 'Existing V10.10 without a backup left alone'
 Write-CheckLog "FINISHED $count"
 $pass=$true
}finally{
 $env:USERPROFILE=$priorProfile
 $env:AIO_TEST_NOPAUSE=$priorQuiet
 if($pass -and !$Keep){
  Assert-FixturePath $base $dirBase
  $here=(Resolve-Path -LiteralPath $base).Path
  if($here -ne $base -or [IO.Path]::GetDirectoryName($here) -ne $dirBase -or [IO.Path]::GetFileName($here) -notmatch '^qa-[0-9a-f]{8}$'){throw 'Unexpected cleanup directory'}
  if(Get-ChildItem -LiteralPath $here -Recurse -Force -Attributes ReparsePoint){throw 'Linked fixture paths cannot be removed'}
  Remove-Item -LiteralPath $here -Recurse -Force
 }else{Write-Output "Fixtures retained in $base"}
}
