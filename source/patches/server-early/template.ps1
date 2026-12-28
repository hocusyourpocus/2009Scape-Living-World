$ErrorActionPreference='Stop'
$game=Join-Path $HOME '2009scape\singleplayer\game'
$jar=Join-Path $game 'server.jar'
$mod=Join-Path $PSScriptRoot 'LocalFreeQuests.class'
$backup=Join-Path (Split-Path $game) 'FreeQuests-backup'
$expected='DB550017851C6B0C610F451C8CBCD7777B15E93033E3892F7C477A958D2428EB'
function Check-Closed {
 if(Get-Process java,javaw -ErrorAction SilentlyContinue | Where-Object {$_.Path -like "*\2009scape\singleplayer\*" -or !$_.Path}){throw 'Log out and close Singleplayer first.'}
}
Check-Closed
if((Get-FileHash -LiteralPath $jar).Hash -ne $expected){throw 'Server differs from the original build or mod already installed. No changes made.'}
if((Get-FileHash -LiteralPath $mod).Hash -ne 'MODHASH'){throw 'Missing or damaged mod. Extract the whole ZIP first.'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$work=Join-Path $backup (Get-Date -Format 'yyyyMMdd-HHmmss-fff')
New-Item -Path $work -ItemType Directory | Out-Null
Copy-Item -LiteralPath "$game\data\players" -Destination "$work\players" -Recurse
$tmp=Join-Path $work 'candidate.jar'
Copy-Item -LiteralPath $jar -Destination $tmp
$z=[IO.Compression.ZipFile]::Open($tmp,'Update')
$dir='core/game/system/command/sets/'
try {
 $entry=$z.GetEntry($dir+'QuestCommandSet.class')
 $s=$entry.Open()
 $ms=New-Object IO.MemoryStream
 $s.CopyTo($ms)
 $s.Close()
 $old=$ms.ToArray()
 $out=New-Object IO.MemoryStream
 $last=0
 $edits='EDITS' | ConvertFrom-Json
 foreach($e in $edits){
  $out.Write($old,$last,($e[0]-$last))
  $v=[Convert]::FromBase64String($e[2])
  $out.Write($v,0,$v.Length)
  $last=$e[0]+$e[1]
 }
 $out.Write($old,$last,($old.Length-$last))
 $entry.Delete()
 $s=$z.CreateEntry($dir+'QuestCommandSet.class').Open()
 $out.WriteTo($s)
 $s.Close()
 [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($z,$mod,$dir+'LocalFreeQuests.class') | Out-Null
} finally {$z.Dispose()}
$java=Join-Path (Split-Path $game) 'jre\bin\java.exe'
Push-Location $work
try {
 & $java '-Xverify:all' '-cp' "$tmp;$PSScriptRoot" TestRegistration
 if($LASTEXITCODE -ne 0){throw 'Registration test failed. Server unchanged.'}
} finally {Pop-Location}
Check-Closed
if((Get-FileHash -LiteralPath $jar).Hash -ne $expected){throw 'Server changed during installation.'}
[IO.File]::Replace($tmp,$jar,"$work\server.jar")
Write-Host "Installed. Backups in $work"
Write-Host 'Start Singleplayer with Cheats enabled. Enter ::freequests in chat.'
