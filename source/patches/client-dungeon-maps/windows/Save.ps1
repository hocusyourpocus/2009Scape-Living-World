# Checks that quick logouts keep progress. Save.ps1 SOURCE_WORLD JAVA_HOME SERVER_JAR LABEL
param([string]$source,[string]$javaHome,[string]$serverJar,[string]$label)
$ErrorActionPreference='Stop'
$here=$PSScriptRoot;$w="$here\world-$label";$out="$here\save-$label";$java="$javaHome\bin\java.exe"
if(Get-NetTCPConnection -State Listen -EA 0|?{$_.LocalPort -in 43594,43595}){throw 'Game port in use'}
if(Test-Path $w){throw 'World copy already exists'}
robocopy $source $w /E /XD home logs /NFL /NDL /NJH /NJS|Out-Null;if($LASTEXITCODE -ge 8){throw 'Copy failed'}
Copy-Item $serverJar "$w\server.jar" -Force
Copy-Item "$here\client.jar" "$w\client.jar" -Force
Copy-Item "$here\maptester.json" "$w\data\players\maptester.json" -Force
New-Item -ItemType Directory -Force "$w\home","$w\data\logs",$out|Out-Null
$common=@("-Duser.home=`"$w\home`"")
$server=Start-Process $java ($common+@('-Xmx8g','-Xss6m','-jar','server.jar')) -WorkingDirectory $w -PassThru -WindowStyle Hidden -RedirectStandardOutput "$out\server.log" -RedirectStandardError "$out\server.err.log"
try{
 $clock=[Diagnostics.Stopwatch]::StartNew()
 while(!(Get-NetTCPConnection -State Listen -LocalPort 43595 -EA 0)){if($server.HasExited -or $clock.Elapsed.TotalSeconds -gt 240){throw 'Server did not start'};Start-Sleep 1}
 Start-Sleep 5
 $client=Start-Process $java ($common+@('-Xmx1g','-cp',"`"$here\tool;client.jar`"",'rt4.SaveCheck',"`"$out`"")) -WorkingDirectory $w -PassThru -RedirectStandardOutput "$out\client.log" -RedirectStandardError "$out\client.err.log"
 if(!$client.WaitForExit(240000)){$client.Kill();'client timed out'}
}finally{if(!$server.HasExited){$server.Kill()}}
Select-String -LiteralPath "$out\client.log" -Pattern '^WIN'|%{$_.Line}
"Save errors in the server log: $(@(Select-String -Path "$out\server*.log" -Pattern 'Could not save|AccessDenied').Count)"
