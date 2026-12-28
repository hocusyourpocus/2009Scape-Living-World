param([string]$Package='Lumbridge-Farm-V10.4')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:AIO_TEST_NOPAUSE='1'
$target=(Resolve-Path 'Trial').Path
if($target -ne (Join-Path $PSScriptRoot 'Trial')){throw 'target'}
$pkg=(Resolve-Path -LiteralPath $Package).Path
$m=Get-Content build.json -Raw | ConvertFrom-Json
$before=$m.sources.'V10.3'
$after=$m.hash
$inputs=@('Trial/game/data/eco/grandexchange.db','Trial/game/worldprops/default.conf','Trial/game/data/players/farm-test.sentinel')
Set-Content -LiteralPath $inputs[2] -Value "test" -Encoding ascii
$pre=(Get-FileHash -LiteralPath $inputs).Hash -join '|'
function Invoke-FarmCheck([string]$Mode,[string]$Expect){
 $lines=& "$pkg/$Mode.cmd" $target
 if($LASTEXITCODE -ne 0){throw ($lines -join ' ')}
 if((Get-FileHash -LiteralPath 'Trial/game/server.jar').Hash -ne $Expect){throw "$mode postcheck"}
 if(((Get-FileHash -LiteralPath $inputs).Hash -join '|') -ne $pre){throw "data changed by $mode"}
 Write-Output ('PASS '+$mode+' '+$Expect.Substring(0,8)+' persisted files unchanged')
}
Invoke-FarmCheck Verify $after
Invoke-FarmCheck Install $after
Invoke-FarmCheck Uninstall $before
Invoke-FarmCheck Verify $before
Invoke-FarmCheck Install $after
Invoke-FarmCheck Verify $after
Remove-Item -LiteralPath $inputs[2]
Write-Output 'INSTALLER_OK'
