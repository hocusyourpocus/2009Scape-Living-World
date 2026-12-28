$ErrorActionPreference='Stop'
$root="$pwd\trial"
New-Item -ItemType Directory -Force "$root\game\data\players" | Out-Null
Copy-Item "$HOME\2009scape\singleplayer\game\server.jar" "$root\game\server.jar" -Force
Set-Content "$root\game\data\players\example.json" '{}'
(Get-Content package\Install.ps1 -Raw).Replace("Join-Path $([char]36)HOME '2009scape\singleplayer\game'","'$root\game'").Replace("Join-Path (Split-Path $([char]36)game) 'jre\bin\java.exe'","'$HOME\2009scape\singleplayer\jre\bin\java.exe'") | Set-Content package\Trial.ps1
& .\package\Trial.ps1
