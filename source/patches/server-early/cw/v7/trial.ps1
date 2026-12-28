$ErrorActionPreference='Stop'
New-Item -ItemType Directory -Force installtest\game\data\players |Out-Null
Set-Content installtest\game\data\players\sample.json '{}'
Copy-Item "$HOME\2009scape\singleplayer\game\server.jar" installtest\game\server.jar -Force
.\CastleWars-v7\TestInstall.cmd
if((Get-FileHash installtest\game\server.jar).Hash -eq (Get-FileHash "$HOME\2009scape\singleplayer\game\server.jar").Hash){throw 'Install failed'}
Copy-Item installtest\game\server.jar ..\sim\server.jar -Force
.\CastleWars-v7\TestUninstall.cmd
if((Get-FileHash installtest\game\server.jar).Hash -ne (Get-FileHash "$HOME\2009scape\singleplayer\game\server.jar").Hash){throw 'Rollback failed'}
Write-Output 'Rollback matched v6'
Get-ChildItem installtest\CastleWars-v7-backup -File -Recurse|Select-Object Name,Length




