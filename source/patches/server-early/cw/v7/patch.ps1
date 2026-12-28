$ErrorActionPreference='Stop'
node make.js
Copy-Item "$HOME\2009scape\singleplayer\game\server.jar" ..\sim\server.jar -Force
Add-Type -AssemblyName System.IO.Compression.FileSystem
$z=[IO.Compression.ZipFile]::Open("$pwd\..\sim\server.jar",'Update')
$d='core/game/system/command/sets/'
$z.GetEntry($d+'LocalSkirmish.class').Delete()
foreach($n in 'LocalSkirmish.class'){[IO.Compression.ZipFileExtensions]::CreateEntryFromFile($z,"$pwd\$n",$d+[IO.Path]::GetFileName($n))|Out-Null}
$z.Dispose()
& "$HOME\2009scape\singleplayer\jre\bin\java.exe" -Xverify:all -cp '..\sim\server.jar;.' CheckMatch
if($LASTEXITCODE){throw 'verify error'}


