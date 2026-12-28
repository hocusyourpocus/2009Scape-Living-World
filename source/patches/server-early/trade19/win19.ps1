param([string]$package='TradeV10_1',[string]$sub='Install test')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:AIO_TEST_NOPAUSE='1'
$root=Join-Path $PSScriptRoot "$sub\Profile & Example"
$dir=Join-Path $root '2009scape\singleplayer'
$pkg=Get-Item -LiteralPath $package
if(!(($pkg.FullName).StartsWith("$PSScriptRoot\")) -or !$dir.StartsWith("$PSScriptRoot\") -or $dir.Contains('..') -or (Test-Path -LiteralPath $dir)){throw 'isolated fixture required'}
$env:USERPROFILE=$root
$jar="$dir\game\server.jar"
$db="$dir\game\data\eco\grandexchange.db"
$conf="$dir\game\worldprops\default.conf"
$save="$dir\game\data\players\Example Player.json"
$stamp="$dir\game\Market-backup"
$orig=Get-Content source-fingerprints.txt
function digest($path){return (Get-FileHash -LiteralPath $path).Hash}
function expect($ok,$tag){if(!$ok){throw "FAIL $tag"};Write-Output "PASS $tag"}
function launch19($mode,$target,$success,$phrase){
 $file=Join-Path $pkg.FullName "$mode.cmd"
 if($target){$reply=& $file $target 2>&1}else{$reply=& $file 2>&1}
 $code=$LASTEXITCODE
 $body=$reply -join ' '
 Write-Output $body
 expect (($code -eq 0) -eq $success -and $body.Contains($phrase)) "$mode $phrase"
}
foreach($path in $db,$conf,$save){New-Item -ItemType Directory -Path (Split-Path -Parent $path) -Force|Out-Null}
foreach($file in 'jre','launch.bat'){Copy-Item -LiteralPath "Trial\$file" -Destination $dir -Recurse}
Copy-Item -LiteralPath 'Trial\game\worldprops\default.conf' -Destination $conf
Copy-Item -LiteralPath 'clean19.db' -Destination $db
Set-Content -LiteralPath $save -Value '{"synthetic":true,"revision":1}' -Encoding ascii
$hash1=digest $save
$source=(Get-ChildItem -Path 'Trial/game/Market-backup/*/server.jar' | Where-Object {(digest $_.FullName) -eq $orig[0]} |Select-Object -First 1).FullName
Copy-Item -LiteralPath $source -Destination $jar
expect ((digest $jar) -eq $orig[0] -and (digest $db) -eq $orig[2] -and (digest $conf) -eq $orig[1]) 'V9 snapshot'
launch19 Verify $null $true 'starting server matches'
launch19 Install "$root\missing" $false 'Drag the Singleplayer'
foreach($f in $jar,$db){
 $stream=[IO.File]::Open($f,'Open','ReadWrite','Read')
 try{launch19 Install $dir $false 'Close Singleplayer'}finally{$stream.Dispose()}
}
Add-Content -LiteralPath $jar -Value 'unrelated file change' -Encoding ascii
$modified=digest $jar
launch19 Install $dir $false 'Unknown server'
expect ((digest $jar) -eq $modified) 'Refused unknown archive without touching it'
Copy-Item -LiteralPath $source -Destination $jar -Force
$good=$pkg
Copy-Item -LiteralPath $good.FullName -Destination "$root\incomplete" -Recurse
$pkg=Get-Item -LiteralPath "$root\incomplete"
Add-Content -LiteralPath "$root\incomplete\Files\Setup.jar" -Value 'test' -Encoding ascii
launch19 Install $dir $false 'installer was damaged'
$pkg=$good
expect ((digest $jar) -eq $orig[0] -and !(Test-Path -LiteralPath $stamp)) 'no write on refusal'
launch19 Install $null $true 'Installed and verified V10.1'
$jh=digest $jar
expect ($jh -ne $orig[0] -and (digest $save) -eq $hash1 -and (digest $db) -eq $orig[2] -and (digest $conf) -eq $orig[1]) 'only server changed'
$bk=(Get-ChildItem -LiteralPath $stamp -Directory|Select-Object -First 1).FullName
expect ((digest "$bk\server.jar") -eq $orig[0] -and (digest "$bk\grandexchange.db") -eq $orig[2] -and (digest "$bk\players\Example Player.json") -eq $hash1) 'verified save, jar, market backup'
launch19 Verify "$dir\game" $true 'already installed'
launch19 Install "$dir\launch.bat" $true 'already installed'
expect ((digest $jar) -eq $jh -and @(Get-ChildItem $stamp -Directory).Count -eq 1) 'repeat install unchanged'
Set-Content -LiteralPath $save -Value '{"synthetic":true,"revision":2}' -Encoding ascii
Copy-Item -LiteralPath 'testC.db' -Destination $db
$hash2=digest $save
$hashdb=digest $db
expect ($hash1 -ne $hash2 -and $hashdb -ne $orig[2]) 'progress fixture'
launch19 Uninstall $null $true 'Restored the original V9'
expect ((digest $jar) -eq $orig[0] -and (digest $db) -eq $hashdb -and (digest $save) -eq $hash2 -and (digest $conf) -eq $orig[1]) 'verified rollback with newer save and market'
launch19 Uninstall $dir $true 'already present'
Write-Output "COMPLETE $jh"
