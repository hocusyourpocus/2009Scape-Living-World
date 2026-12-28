$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$sp=Join-Path $HOME '2009scape\singleplayer'
if(!(Test-Path -LiteralPath Source)){New-Item -ItemType Directory Source|Out-Null}
foreach($inputSpec in @(@('Clean','../full16/clean.jar','DB550017851C6B0C610F451C8CBCD7777B15E93033E3892F7C477A958D2428EB'),@('V8','../full16/installed.jar','BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2'),@('V9','../re17/build2.jar','DB8CE7CD1AD50472241B719D431EB93BFAA7632AC20718A7AB4DD08C580BCB36'),@('V10.1',"$sp\game\server.jar",'046FFD26F02FEE6D76360CD9AFE9F1130D15CED214E03F8FEA241FE6356B00E0'))){
 if((Get-FileHash -LiteralPath $inputSpec[1]).Hash -ne $inputSpec[2]){throw 'base'}
 Copy-Item -LiteralPath $inputSpec[1] -Destination ("Source\"+$inputSpec[0]+'.jar')
}
$env:AIO_TEST_NOPAUSE='1'
foreach($v in '2','3'){
 $d=Join-Path $PSScriptRoot "Prepare$v"
 if(Test-Path -LiteralPath $d){throw 'staging already exists'}
 New-Item -ItemType Directory "$d\game\worldprops","$d\game\data\eco"|Out-Null
 Copy-Item -LiteralPath "$sp\jre" -Destination $d -Recurse
 Copy-Item -LiteralPath "$sp\launch.bat" -Destination $d
 Copy-Item -LiteralPath Source\V10.1.jar -Destination "$d\game\server.jar"
 Set-Content -LiteralPath "$d\game\worldprops\default.conf" -Encoding ascii -Value 'enable_bots=true'
 $pack=if($v -eq '2'){'../forge20/WorkshopV10_2'}else{'../streets21/WorkshopV10_3'}
 $hash=if($v -eq '2'){'49D1A30A9119AF8AFAD0B700F187F8258C5D4A345FE459645A213F9FF2EC7416'}else{'3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147'}
 & "$pack/Install.cmd" $d *> "prepare$v.log"
 if($LASTEXITCODE -or (Get-FileHash -LiteralPath "$d\game\server.jar").Hash -ne $hash){Get-Content "prepare$v.log" -Tail 8;throw 'release build mismatch'}
 Copy-Item -LiteralPath "$d\game\server.jar" -Destination "Source\V10.$v.jar"
 Write-Output "V10.$v reproduced"
}
