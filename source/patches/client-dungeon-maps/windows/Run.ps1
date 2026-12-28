# Play-tests the packed client on Windows against a disposable copy of a test world.
# Run.ps1 SOURCE_WORLD JAVA_HOME [SERVER_JAR]. Everything is written beside this script.
param([string]$source,[string]$javaHome,[string]$serverJar)
$ErrorActionPreference='Stop'
$here=$PSScriptRoot;$w="$here\world";$java="$javaHome\bin\java.exe"
if(Get-NetTCPConnection -State Listen -EA 0|?{$_.LocalPort -in 43594,43595}){throw 'Game port in use'}
if(!(Test-Path $w)){robocopy $source $w /E /XD home logs /NFL /NDL /NJH /NJS|Out-Null;if($LASTEXITCODE -ge 8){throw 'Copy failed'}}
if($serverJar){Copy-Item $serverJar "$w\server.jar" -Force}
Copy-Item "$here\client.jar" "$w\client.jar" -Force
Copy-Item "$here\maptester.json" "$w\data\players\maptester.json" -Force
New-Item -ItemType Directory -Force "$w\home","$w\data\logs","$here\results"|Out-Null
$common=@("-Duser.home=`"$w\home`"")
$server=Start-Process $java ($common+@('-Xmx8g','-Xss6m','-jar','server.jar')) -WorkingDirectory $w -PassThru -WindowStyle Hidden -RedirectStandardOutput "$here\results\server.log" -RedirectStandardError "$here\results\server.err.log"
try{
 $clock=[Diagnostics.Stopwatch]::StartNew()
 while(!(Get-NetTCPConnection -State Listen -LocalPort 43595 -EA 0)){if($server.HasExited -or $clock.Elapsed.TotalSeconds -gt 240){throw 'Server did not start'};Start-Sleep 1}
 Start-Sleep 5
 foreach($mode in 'sd','small','full'){
  $client=Start-Process $java ($common+@('-Xmx1g','-cp',"`"$here\tool;client.jar`"",'rt4.WinCheck',$mode,"`"$here\results`"")) -WorkingDirectory $w -PassThru -RedirectStandardOutput "$here\results\$mode.log" -RedirectStandardError "$here\results\$mode.err.log"
  if(!$client.WaitForExit(240000)){$client.Kill();"$mode timed out"}
  Select-String -LiteralPath "$here\results\$mode.log" -Pattern 'FAIL|RESULT|no picture'|%{$_.Line}
 }
}finally{if(!$server.HasExited){$server.Kill()}}
