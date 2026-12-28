param([string]$Package='LivingWorld-Patch-01',[ValidateSet('Checks','Final')][string]$Name='Checks',[switch]$Short)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$pkg=(Get-Item -LiteralPath $Package).FullName
if(!$pkg.StartsWith("$PSScriptRoot\") -or [IO.Path]::GetFileName($pkg) -ne 'LivingWorld-Patch-01'){throw 'unintended package'}
$base=Join-Path $PSScriptRoot $Name
if(Test-Path -LiteralPath $base){throw 'Already tested here'}
$profileDir=Join-Path $base 'User & Example [3]'
$env:USERPROFILE=$profileDir
$env:AIO_TEST_NOPAUSE='1'
$finalHash=(Get-FileHash -LiteralPath Source/V10.3.jar).Hash
$testCount=0
function Check-PatchResult($Pass,$Label){
 if(!$Pass){throw "CHECK FAILED $Label"}
 $script:testCount++;Write-Output "PASS $Label"
}
function Get-TestDigest($File){return (Get-FileHash -LiteralPath $File).Hash}
function Invoke-PatchRun($Mode,$Target,$OK,$Phrase){
 $cmd=Join-Path $pkg ($Mode+'.cmd')
 if($Target){$msg=& $cmd $Target 2>&1}else{$msg=& $cmd 2>&1}
 $code=$LASTEXITCODE
 $output=$msg -join ' '
 if((($code -eq 0) -ne $OK) -or !$output.Contains($Phrase)){throw "$Mode $code expected '$Phrase' got $output"}
 Check-PatchResult $true "$Mode $Phrase"
}
function New-PatchFixture($Zone,$Version){
 $script:dir=$Zone
 $script:game=Join-Path $dir 'game'
 $script:jar=Join-Path $game 'server.jar'
 $script:config=Join-Path $game 'worldprops\default.conf'
 $script:account=Join-Path $game 'data\players\local.json'
 $script:ge=Join-Path $game 'data\eco\grandexchange.db'
 $script:history=Join-Path $game 'LivingWorld-Patches\V10.3'
 foreach($path in $config,$account,$ge){[void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($path))}
 [IO.File]::Copy("$PSScriptRoot\Source\$Version.jar",$jar)
 [IO.File]::WriteAllText($config,"enable_bots = true" + [Environment]::NewLine + "i_want_to_cheat = false")
 [IO.File]::WriteAllText((Join-Path $dir 'launch.bat'),'@echo fixture')
 if($Version -ne 'Clean'){
  [IO.File]::WriteAllText($account,'{"level":4}')
  [IO.File]::WriteAllText($ge,'test market')
 }
 $script:original=Get-TestDigest $jar;$script:setting=Get-TestDigest $config
}
$versions=if($Short){@('Clean','V8','V10.1')}else{@('Clean','V8','V9','V10','V10.1','V10.2')}
foreach($v in $versions){
 if($v -eq 'Clean'){
  New-PatchFixture "$profileDir\2009scape\singleplayer" $v
  $target=$null
 }else{
  New-PatchFixture "$base\$v & Copy [5]\singleplayer" $v
  $target=switch ($v){'V9' {$game} 'V10' {(Join-Path $dir 'launch.bat')} 'V10.1' {[IO.Path]::GetDirectoryName($dir)} 'V10.2' {$jar} default {$dir}}
 }
 Write-Output "START $v"
 Invoke-PatchRun Verify $target $true "Detected    $v"
 Check-PatchResult ((Get-TestDigest $jar) -eq $original -and !(Test-Path -LiteralPath $history)) 'verify read-only'
 Invoke-PatchRun Install $target $true 'Installed and verified Living World V10.3'
 $prev=@(Get-ChildItem -LiteralPath $history -File -Recurse -Filter previous.jar)
 Check-PatchResult ($prev.Count -eq 1 -and (Get-TestDigest $prev[0].FullName) -eq $original -and (Get-TestDigest $jar) -eq $finalHash) "$v exact backup and target"
 Check-PatchResult ((Get-TestDigest $config) -eq $setting) "$v settings preserved"
 if($v -eq 'Clean'){
  Check-PatchResult (![IO.File]::Exists($account) -and ![IO.File]::Exists($ge)) 'no imported players or economy'
 }else{
  Check-PatchResult ([IO.File]::ReadAllText($account) -eq '{"level":4}' -and [IO.File]::ReadAllText($ge) -eq 'test market') 'existing game data untouched'
 }
 [IO.File]::WriteAllText($account,'{"level":23}')
 [IO.File]::WriteAllText($ge,'later sale')
 Invoke-PatchRun Verify $target $true 'already installed'
 Invoke-PatchRun Install $target $true 'already installed'
 Check-PatchResult (@(Get-ChildItem -LiteralPath $history -Directory).Count -eq 1 -and (Get-TestDigest $jar) -eq $finalHash) "$v repeat install is a no-op"
 Invoke-PatchRun Uninstall $target $true "Restored $v."
 Check-PatchResult ((Get-TestDigest $jar) -eq $original -and (Get-TestDigest $config) -eq $setting -and [IO.File]::ReadAllText($account) -eq '{"level":23}' -and [IO.File]::ReadAllText($ge) -eq 'later sale') "$v exact restore with later play retained"
 if($v -eq 'Clean' -and !$Short){
  Invoke-PatchRun Uninstall $target $true 'Nothing changed'
  Invoke-PatchRun Install $target $true 'Installed and verified'
  Check-PatchResult (@(Get-ChildItem -LiteralPath $history -Directory).Count -eq 2) 'reinstall retains previous rollback'
  Invoke-PatchRun Uninstall $target $true 'Restored Clean.'
 }
}
if(!$Short){
 New-PatchFixture "$base\Isolated test\singleplayer" 'V10.1'
 $default="$profileDir\2009scape\singleplayer\game\server.jar"
 Invoke-PatchRun Install "$base\invalid" $false 'No compatible game folder'
 Check-PatchResult ((Get-TestDigest $default) -eq (Get-TestDigest 'Source/Clean.jar')) 'bad drag path never falls back to default'
 foreach($locked in $jar,$ge){
  $f=[IO.File]::Open($locked,'Open','Read','Read')
  try{Invoke-PatchRun Install $dir $false 'Close Singleplayer'}finally{$f.Dispose()}
 }
 [IO.File]::WriteAllText(($ge+'-wal'),'active')
 Invoke-PatchRun Install $dir $false 'database is active'
 [IO.File]::Delete($ge+'-wal')
 [IO.File]::AppendAllText($jar,'custom')
 $odd=Get-TestDigest $jar
 Invoke-PatchRun Install $dir $false 'Unknown server'
 Check-PatchResult ((Get-TestDigest $jar) -eq $odd) 'custom server preserved'
 [IO.File]::Copy("$PSScriptRoot\Source\V10.1.jar",$jar,$true)
 $good=$pkg;$pkg=Join-Path $dir 'Patch test'
 Copy-Item -LiteralPath $good -Destination $pkg -Recurse
 Invoke-PatchRun Verify $null $true 'Detected    V10.1'
 [IO.File]::AppendAllText("$pkg\Files\Update.gz",'damaged')
 Invoke-PatchRun Install $null $false 'damaged update data'
 [IO.File]::AppendAllText("$pkg\Files\Setup.ps1",'damaged')
 Invoke-PatchRun Install $null $false 'Setup file check failed'
 $pkg=$good
 Check-PatchResult ((Get-TestDigest $jar) -eq $original -and !(Test-Path -LiteralPath $history)) 'installation refused without touching server'
 Invoke-PatchRun Install $dir $true 'Installed and verified'
 $backup=Get-ChildItem -LiteralPath $history -File -Recurse -Filter previous.jar
 [IO.File]::AppendAllText($backup.FullName,'damaged')
 Invoke-PatchRun Uninstall $dir $false 'damaged backup'
 Check-PatchResult ((Get-TestDigest $jar) -eq $finalHash) 'corrupt backup never restored'
 New-PatchFixture "$base\Existing standalone\singleplayer" 'V10.3'
 Invoke-PatchRun Install $dir $true 'already installed'
 Invoke-PatchRun Uninstall $dir $false 'No matching'
 Check-PatchResult ((Get-TestDigest $jar) -eq $finalHash -and !(Test-Path -LiteralPath $history)) 'standalone V10.3 installation retained'
}
Write-Output "FINISHED $testCount"
