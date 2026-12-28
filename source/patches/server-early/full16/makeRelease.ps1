$ErrorActionPreference='Stop'
$sp=Join-Path $HOME '2009scape\singleplayer'
$live='BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2'
if((Get-FileHash "$sp/game/server.jar").Hash -ne $live){throw 'live version changed'}
$until=(Get-Date).AddMinutes(10)
while((Get-Content ../econ/listen16D.log -Tail 4) -notcontains 'LISTEN16 DONE'){
 if((Get-Date) -gt $until){throw 'Check workshop progress'}
 Start-Sleep -Seconds 4
}
function Invoke-CheckedScript([string]$File,[string]$ExtraArg){
 if($ExtraArg){node $File $ExtraArg}else{node $File}
 if($LASTEXITCODE){throw "$File validation failed"}
}
Push-Location ../econ/qa16
try{
 foreach($f in 'build15Export.js','shop15Summary.js','furn15Export.js'){Invoke-CheckedScript $f}
 $rings=Import-Csv ring15Results.csv
 if($rings.Count -ne 60 -or ($rings|Where-Object {$_.Entry -ne 'true' -or $_.Return -ne 'true'})){throw 'ring'}
}finally{Pop-Location}
Invoke-CheckedScript 'guides.js'
Invoke-CheckedScript 'checks.js'
Invoke-CheckedScript 'checkGuides.js'
$zip='2009Scape-AllInOne-V8.zip'
Compress-Archive -LiteralPath AllInOne -DestinationPath $zip -Force
Expand-Archive -LiteralPath $zip -DestinationPath Check -Force
$source=@(Get-ChildItem AllInOne -Recurse -File)
$dest=@(Get-ChildItem Check -Recurse -File)
if($source.Count -ne $dest.Count){throw 'File count mismatch'}
foreach($f in $source){
 $rel=$f.FullName.Substring((Get-Location).Path.Length+1)
 if((Get-FileHash -LiteralPath $f.FullName).Hash -ne (Get-FileHash -LiteralPath "Check\$rel").Hash){throw $rel}
}
Write-Host 'Checked archive files' $source.Count
Invoke-CheckedScript 'checkGuides.js' 'Check/AllInOne/'
& ./testInstall.ps1 -Patch 'Check\AllInOne'
& ./afterPlay.ps1 -Patch 'Check\AllInOne' -GameDir clean16
if((Get-FileHash "$sp/game/server.jar").Hash -ne $live){throw 'live version changed'}
Write-Host 'Release verified' (Get-Item $zip).Length (Get-FileHash $zip).Hash
