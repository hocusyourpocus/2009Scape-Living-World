param([string]$Jar,[string]$Out='retest',[ValidateSet('pack','combined')][string]$Suite='combined')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if($Out -notmatch '^[A-Za-z0-9-]+$'){throw 'test log name'}
$target=(Get-Item -LiteralPath 'Trial/game').FullName
if($target -ne (Join-Path $PSScriptRoot 'Trial/game')){throw 'trial path'}
if($Jar){
 $jarFile=(Get-Item -LiteralPath $Jar).FullName
 Copy-Item -LiteralPath $jarFile -Destination "$target/integrated.jar"
 Write-Output ((Get-FileHash "$target/integrated.jar").Hash)
 $class='integrated.jar;..'
}else{$class='server.jar;..'}
Set-Location $target
$report=Join-Path $PSScriptRoot "$Out.log"
& ../jre/bin/java.exe -XX:TieredStopAtLevel=1 -Xmx1800m -Xss6m "-Dfarm23=$Suite" -cp $class Harness *> $report
$rc=$LASTEXITCODE
Select-String -LiteralPath $report -Pattern '^FAILED|^END_CHECK|^ERROR|^END_OK'|ForEach-Object {$_.Line}
Write-Output "Passed $(@(Select-String -LiteralPath $report -Pattern '^PASS ').Count)"
if($rc -or !(Select-String -LiteralPath $report -Pattern '^END_OK')){throw 'House options tests failed'}

