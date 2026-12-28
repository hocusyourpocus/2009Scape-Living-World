param([string]$Version='build1')
$ErrorActionPreference='Stop'
if($Version -notmatch '^build\d+$'){throw 'version'}
if((Get-FileHash ../full16/installed.jar).Hash -ne 'BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2'){throw 'V8 reference mismatch'}
node build17.js
if($LASTEXITCODE){throw 'compiler'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$file=(Join-Path $pwd ($Version+'.jar'))
Copy-Item -LiteralPath ../full16/installed.jar -Destination $file
$j=[IO.Compression.ZipFile]::Open($file,'Update')
try{
foreach($path in 'core/game/system/command/sets/LocalEconomy.class','core/game/system/timer/impl/AntiMacro.class','content/global/ame/events/quizmaster/QuizMasterDialogueFile$addConversation$3.class'){
 $e=$j.GetEntry($path)
 if(!$e){throw $path}
 $f=(Get-Item -LiteralPath $e.Name).FullName
 $dt=$e.LastWriteTime
 $e.Delete()
 $e=[IO.Compression.ZipFileExtensions]::CreateEntryFromFile($j,$f,$path,'Optimal')
 $e.LastWriteTime=$dt
}
}finally{$j.Dispose()}
Copy-Item module17.json ($Version+'.json')
Write-Host $Version (Get-FileHash $file).Hash

