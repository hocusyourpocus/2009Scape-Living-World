param([string]$Patch='Check\AllInOne',[ValidateSet('clean16','clean16B','clean16C')][string]$GameDir='clean16B')
$ErrorActionPreference='Stop'
$env:AIO_TEST_NOPAUSE='1'
$dir=(Get-Item -LiteralPath "..\econ\$GameDir").FullName
$code=(Get-Item -LiteralPath $Patch).FullName
$final=(Get-FileHash .\installed.jar).Hash
$original=(Get-FileHash .\clean.jar).Hash
$jar=Join-Path $dir 'server.jar'
$db=Join-Path $dir 'data\eco\grandexchange.db'
$cfg=Join-Path $dir 'worldprops\default.conf'
if((Get-FileHash $jar).Hash -ne $final){throw 'Unexpected test server'}
if((Get-Item $db).Length -lt 1000){throw 'No real database'}
$before=(Get-FileHash $db).Hash
$settings=(Get-FileHash $cfg).Hash
foreach($mode in 'Verify','Uninstall','Verify','Install','Verify'){
 $result=& (Join-Path $code "$mode.cmd") $dir
 if($LASTEXITCODE -ne 0){throw $result}
 if($mode -eq 'Uninstall' -and (Get-FileHash $jar).Hash -ne $original){throw 'Incorrect restore'}
 if($mode -eq 'Install' -and (Get-FileHash $jar).Hash -ne $final){throw 'Incorrect reinstall'}
 if((Get-FileHash $db).Hash -ne $before -or (Get-FileHash $cfg).Hash -ne $settings){throw 'Database or settings changed'}
 Write-Host $GameDir $mode ($result|Where-Object {$_ -match 'Verified\.|restored|Installed and verified'})
}
$last=Get-ChildItem -LiteralPath "$dir\AllInOne-backup" -Directory |Sort-Object Name -Descending|Select-Object -First 1
if((Get-FileHash -LiteralPath (Join-Path $last.FullName 'grandexchange.db')).Hash -ne $before){throw 'Market backup mismatch'}
Write-Host "Post-play check passed. Preserved and backed up all $((Get-Item $db).Length) database bytes."
