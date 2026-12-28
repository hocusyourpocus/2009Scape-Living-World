Set-Location ..\sim
& "$HOME\2009scape\singleplayer\jre\bin\java.exe" -Xmx1500m -cp "server.jar;..\v7" Harness *> ..\v7\test2.log
Get-Content ..\v7\test2.log -Tail 16








