param([string]$folder="WorkshopV10_2",[string]$tag="Checks",[switch]$short)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if($tag -notin 'Checks','Final'){throw 'unknown fixture'}
$env:AIO_TEST_NOPAUSE='1'
$prof="$PSScriptRoot\$tag\Profile & spaces"
$env:USERPROFILE=$prof
$dest="$prof\2009scape\singleplayer"
if(Test-Path -LiteralPath $dest){throw 'fixture exists'}
$pkg=Get-Item -LiteralPath $folder
if(!$pkg.FullName.StartsWith("$PSScriptRoot\") -or $pkg.Name -ne 'WorkshopV10_2'){throw 'outside'}
function verify20($pass,$name){if(!$pass){throw "FAIL $name"};Write-Output "PASS $name"}
function sha20($file){return (Get-FileHash -LiteralPath $file).Hash}
function exec20($mode,$target,$pass,$phrase){
 $cmd="$($pkg.FullName)\$mode.cmd"
 if($target){$s=& $cmd $target 2>&1}else{$s=& $cmd 2>&1}
 $c=$LASTEXITCODE
 $reply=$s -join ' '
 Write-Output $reply
 verify20 ((($c -eq 0) -eq $pass) -and $reply.Contains($phrase)) "$mode $phrase"
}
$jar="$dest\game\server.jar"
$eco="$dest\game\data\eco\grandexchange.db"
$save="$dest\game\data\players\QA.json"
$conf="$dest\game\worldprops\default.conf"
$back="$dest\game\Workshop-backup\V10.2\server-v10.1.jar"
foreach($f in $save,$eco,$conf){New-Item -ItemType Directory -Path (Split-Path -Parent $f) -Force|Out-Null}
Copy-Item -LiteralPath Lab/jre -Destination $dest -Recurse
Copy-Item -LiteralPath Lab/launch.bat -Destination $dest
Copy-Item -LiteralPath Lab/game/worldprops/default.conf -Destination $conf
Copy-Item -LiteralPath untouched.jar -Destination $jar
Set-Content -LiteralPath $eco -Value 'dummy exchange' -Encoding ascii
Set-Content -LiteralPath $save -Value '{"test":1}' -Encoding ascii
$h0=sha20 $jar;$d0=sha20 $eco;$s0=sha20 $save;$c0=sha20 $conf
if(!$short){
 exec20 Verify $null $true 'V10.1 is present'
 exec20 Install "$prof\missing" $false 'Drag the Singleplayer'
 foreach($f in $jar,$eco){
  $lk=[IO.File]::Open($f,'Open','ReadWrite','Read')
  try{exec20 Install $dest $false 'Close Singleplayer'}finally{$lk.Dispose()}
 }
 Add-Content -LiteralPath $jar -Value 'extra data' -Encoding ascii
 $diff=sha20 $jar
 exec20 Install $dest $false 'Unknown server'
 verify20 ((sha20 $jar) -eq $diff) 'unknown build unchanged'
 Copy-Item -LiteralPath untouched.jar -Destination $jar -Force
 $good=$pkg
 Copy-Item -LiteralPath $good.FullName -Destination "$prof\Bad copy" -Recurse
 $pkg=Get-Item -LiteralPath "$prof\Bad copy"
 Add-Content -LiteralPath "$prof\Bad copy\Files\change0.bin" -Value 'damaged' -Encoding ascii
 exec20 Install $dest $false 'Damaged package'
 Add-Content -LiteralPath "$prof\Bad copy\Files\Apply.js" -Value 'damaged' -Encoding ascii
 exec20 Install $dest $false 'installer was damaged'
 $pkg=$good
 verify20 ((sha20 $jar) -eq $h0 -and !(Test-Path -LiteralPath $back)) 'no installation on refusal'
}
exec20 Install $null $true 'Installed and verified Workshop V10.2'
$h1=sha20 $jar
verify20 ($h1 -ne $h0 -and (sha20 $back) -eq $h0 -and (sha20 $save) -eq $s0 -and (sha20 $eco) -eq $d0 -and (sha20 $conf) -eq $c0) 'correct backup, account and economy retained'
verify20 ($h1 -eq (sha20 Lab/game/server.jar)) 'identical to game-tested build'
exec20 Verify "$dest\game" $true 'already installed'
if(!$short){
 exec20 Install "$dest\launch.bat" $true 'already installed'
 verify20 ((sha20 $jar) -eq $h1) 'idempotent'
 Add-Content -LiteralPath $back -Value 'bad' -Encoding ascii
 exec20 Uninstall $dest $false 'backup missing or damaged'
 verify20 ((sha20 $jar) -eq $h1) 'damaged backup not restored'
 Copy-Item -LiteralPath untouched.jar -Destination $back -Force
}
Set-Content -LiteralPath $save -Value '{"test":2}' -Encoding ascii
Set-Content -LiteralPath $eco -Value 'newer exchange' -Encoding ascii
$d1=sha20 $eco;$s1=sha20 $save
exec20 Uninstall $null $true 'Restored Direct Trading V10.1'
verify20 ((sha20 $jar) -eq $h0 -and (sha20 $save) -eq $s1 -and (sha20 $eco) -eq $d1 -and (sha20 $conf) -eq $c0) 'rollback exact with current data preserved'
if(!$short){exec20 Uninstall $dest $true 'V10.1 is present'}
Write-Output "WIN_COMPLETE $h1"
