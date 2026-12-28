param([ValidatePattern('^[a-zA-Z0-9]{1,22}$')][string]$Case='Ref',[string]$Installer,[switch]$Cheats,[switch]$Resume)
$ErrorActionPreference='Stop'
$live=Join-Path $HOME '2009scape\singleplayer'
$folder=Join-Path $PSScriptRoot $Case
$src=Join-Path $PSScriptRoot '..\patch22\Source'
$serverHash='3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147'
$cleanHash='DB550017851C6B0C610F451C8CBCD7777B15E93033E3892F7C477A958D2428EB'
$jar=Join-Path $folder 'game\server.jar'
$log=Join-Path $PSScriptRoot ($Case+'.log')
if(!$Resume){
 if(Test-Path -LiteralPath $folder){throw "Already present $folder"}
 New-Item -ItemType Directory -Path "$folder\game\data","$folder\game\worldprops" |Out-Null
 foreach($f in 'launch.bat','jre'){Copy-Item -LiteralPath "$live\$f" -Destination $folder -Recurse}
 foreach($f in 'config.json','plugins'){Copy-Item -LiteralPath "$live\game\$f" -Destination "$folder\game" -Recurse}
 foreach($f in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$live\game\data\$f" -Destination "$folder\game\data" -Recurse}
 foreach($f in 'players','playerstats','logs','serverstore','eco'){New-Item -ItemType Directory -Path "$folder\game\data\$f" | Out-Null}
 $conf=[IO.File]::ReadAllText("$live\game\worldprops\default.conf")
 if(!$Cheats){$conf=$conf -replace '(?m)^(\s*i_want_to_cheat\s*=\s*)true','$1false'}
 [IO.File]::WriteAllText("$folder\game\worldprops\default.conf",$conf)
 foreach($f in 'Harness.class','simtest.js'){Copy-Item -LiteralPath "$PSScriptRoot\..\econ\$f" -Destination $folder}
 if($Installer){
  $cmd=(Resolve-Path -LiteralPath $Installer).Path
  if([IO.Path]::GetFileName($cmd) -ne 'Install.cmd'){throw 'Invalid installer path'}
  Copy-Item -LiteralPath "$src\Clean.jar" -Destination $jar
  if((Get-FileHash -LiteralPath $jar).Hash -ne $cleanHash){throw 'clean input hash mismatch'}
  $env:AIO_TEST_NOPAUSE='1'
  $env:USERPROFILE=$folder
  & $cmd $folder *> "$log-install.txt"
  if($LASTEXITCODE){throw "Install failed. See $log-install.txt"}
 }else{Copy-Item -LiteralPath "$src\V10.3.jar" -Destination $jar}
}
if((Get-FileHash -LiteralPath $jar).Hash -ne $serverHash){throw 'target hash mismatch'}
foreach($f in 'players','playerstats','eco','serverstore'){
 if(@(Get-ChildItem -LiteralPath "$folder\game\data\$f" -Force).Count){throw "smoke must start with empty $f"}
}
Write-Host 'Before boot: no profiles, no exchange, no server state'
Push-Location -LiteralPath "$folder\game"
try {
 & ..\jre\bin\java.exe -XX:TieredStopAtLevel=1 -Xmx1930m -Xss6m -cp 'server.jar;..' Harness *> $log
 $exitCode=$LASTEXITCODE
 Get-Content -LiteralPath $log |Select-String '^CHECK|^READY|^PASS|^ERROR|^POST|^BOTS|^SUMMARY|^\[Shopkeepers\]|^\[Encounters\]|^\[Farm\]'|ForEach-Object{$_.Line.Substring(0,[Math]::Min(155,$_.Line.Length))}
 if($exitCode -or !(Test-Path -LiteralPath data\eco\grandexchange.db) -or !(Select-String -LiteralPath $log -Pattern '^PASS ALL' -Quiet) -or (Select-String -LiteralPath $log -Pattern 'Exception|ReferenceError|TypeError|ERROR|boot failed|startup failed' -Quiet)){throw 'smoke failed'}
 if((Get-FileHash -LiteralPath $jar).Hash -ne $serverHash){throw 'unexpected server change'}
}finally{Pop-Location}

