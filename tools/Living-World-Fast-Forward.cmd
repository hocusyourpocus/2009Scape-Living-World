@echo off
setlocal DisableDelayedExpansion
title Living World - Optional fast-forward
set "LW_ADVANCE_SELF=%~f0"
set "LW_ADVANCE_PS=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if exist "%SystemRoot%\Sysnative\WindowsPowerShell\v1.0\powershell.exe" set "LW_ADVANCE_PS=%SystemRoot%\Sysnative\WindowsPowerShell\v1.0\powershell.exe"
"%LW_ADVANCE_PS%" -NoLogo -NoProfile -Command "$ErrorActionPreference='Stop';try{$text=[IO.File]::ReadAllText($env:LW_ADVANCE_SELF);$start=$text.IndexOf([char]10+'# BEGIN FAST FORWARD');if($start -lt 0){throw 'Incomplete file.'};& ([scriptblock]::Create($text.Substring($start+1)))}catch{Write-Host '';Write-Host ('Stopped. '+$_.Exception.Message) -ForegroundColor Yellow;exit 1}"
set "LW_RESULT=%errorlevel%"
echo.
pause
exit /b %LW_RESULT%
# BEGIN FAST FORWARD
$ErrorActionPreference='Stop'
[Environment]::CurrentDirectory=[Environment]::SystemDirectory
$profileRoot=[Environment]::GetFolderPath('UserProfile')
$launcherData=Join-Path $profileRoot 'AppData\Local\LivingWorldLauncher\data'
$archives=Join-Path $profileRoot 'Living World Backups'
$scriptFile=$env:LW_ADVANCE_SELF
$undoMode=0
$undo=($undoMode -eq 1 -or [IO.Path]::GetFileName($scriptFile) -eq 'Undo-Fast-Forward.cmd')
$expectedJar='81281C4EE3D149D6D5DBB30E9E0594F91C882A556AF7AA49668EE1B137E8EF4A'
$utf=[Text.UTF8Encoding]::new($false)
$relDb='data\eco\grandexchange.db'
function Confirm-Ordinary([string]$path){
 $attr=[IO.File]::GetAttributes($path)
 if($attr -band [IO.FileAttributes]::ReparsePoint){throw "Unexpected link or cloud placeholder at $path"}
}
function Get-SourceStream([string]$file){
 try { return [IO.File]::Open($file,[IO.FileMode]::Open,[IO.FileAccess]::Read,[IO.FileShare]::None) }
 catch {throw "Close Living World, its launcher and server, then try again. Cannot lock $file"}
}
function Get-StreamHash($stream){
 $alg=[Security.Cryptography.SHA256]::Create()
 try{$stream.Position=0;return [BitConverter]::ToString($alg.ComputeHash($stream)).Replace('-','')}
 finally{$alg.Dispose();$stream.Position=0}
}
function Get-LocalHash([string]$file){
 $infile=[IO.File]::OpenRead($file)
 try{return Get-StreamHash $infile}finally{$infile.Dispose()}
}
function Get-TreeFiles([string]$root){
 Confirm-Ordinary $root
 foreach($entry in [IO.Directory]::GetFileSystemEntries($root)){
  Confirm-Ordinary $entry
  if([IO.Directory]::Exists($entry)){Get-TreeFiles $entry}else{$entry}
 }
}
function Get-Digest([string]$path){
 if($path -eq $dbPath){return Get-StreamHash $dbLock}
 if($path -eq $server){return Get-StreamHash $jarLock}
 return Get-LocalHash $path
}
function Write-Snapshot([string]$base){
 [void][IO.Directory]::CreateDirectory($base)
 $list=@(Get-TreeFiles $world)
 $bytes=0L
 foreach($p in $list){$bytes+=([IO.FileInfo]$p).Length}
 $drive=[IO.DriveInfo]::new([IO.Path]::GetPathRoot($base))
 if($drive.AvailableFreeSpace -lt $bytes+2GB){throw 'There is not enough disk space for a full backup and simulation. Free at least 2 GB in addition to the world size.'}
 $copyRoot=Join-Path $base 'World'
 [void][IO.Directory]::CreateDirectory($copyRoot)
 foreach($dirPath in [IO.Directory]::GetDirectories($world,'*',[IO.SearchOption]::AllDirectories)){
  Confirm-Ordinary $dirPath
  [void][IO.Directory]::CreateDirectory((Join-Path $copyRoot $dirPath.Substring($world.Length+1)))
 }
 $map=@{}
 foreach($p in $list){
  $rel=$p.Substring($world.Length+1)
  $out=Join-Path $copyRoot $rel
  [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($out))
  if($p -eq $dbPath -or $p -eq $server){
   $handle=if($p -eq $dbPath){$dbLock}else{$jarLock}
   $handle.Position=0
   $fileStream=[IO.File]::Open($out,'CreateNew','Write','None')
   try{$handle.CopyTo($fileStream);$fileStream.Flush($true)}finally{$fileStream.Dispose()}
  }else{[IO.File]::Copy($p,$out,$false)}
  $map[$rel]=Get-Digest $p
  if($map[$rel] -ne (Get-LocalHash $out)){throw "Backup verification failed for $rel"}
 }
 [IO.File]::WriteAllText((Join-Path $base 'Hashes.json'),($map | ConvertTo-Json -Depth 3),$utf)
 Write-Host ('Verified '+$list.Count+' files in the full backup.') -ForegroundColor Green
 return $map
}
function Confirm-WorldUnchanged($map){
 $files=@(Get-TreeFiles $world)
 if($files.Count -ne $map.Count){throw 'The world file list changed. Close the game and retry.'}
 foreach($f in $files){
  $key=$f.Substring($world.Length+1)
  if(!$map.ContainsKey($key) -or (Get-Digest $f) -ne $map[$key]){throw "The world changed during the run. Check $key"}
 }
}
function Get-WorldModules([string]$path){
 Add-Type -AssemblyName System.IO.Compression.FileSystem
 $zip=[IO.Compression.ZipFile]::OpenRead($path)
 try{
  $reader=[IO.StreamReader]::new($zip.GetEntry('local/livingworld/Autonomy11.js').Open(),[Text.Encoding]::UTF8)
  try{$lines=$reader.ReadToEnd() -split '\r?\n'}finally{$reader.Dispose()}
 }finally{$zip.Dispose()}
 # The byte-checked 12.9 build defines these independent ES5 modules in the server.
 $parts=@('1567-3412','3510-3590','4160-4347','7618-7652','4593-4679','8317-8337','11518-11521','9723-9729')
 $pieces=foreach($part in $parts){
  $a,$b=$part.Split('-')
  ($lines[([int]$a-1)..([int]$b-1)] -join [Environment]::NewLine)
 }
 $code=$pieces -join ([Environment]::NewLine+';'+[Environment]::NewLine)
 return $code.Replace('return {presence:presence,','return {windowFor:windowFor,presence:presence,')
}
function Confirm-EconomyClosed {
 foreach($suffix in @('-journal','-shm','-wal')){
  if([IO.File]::Exists($dbPath+$suffix)){throw 'A database journal is present. Start this world once, then exit normally before trying again.'}
 }
}
function ConvertTo-WorldHours([string]$value){
 $inputText=$value.Trim().ToLowerInvariant()
 if(!$inputText -or $inputText.Length -gt 120){return 0}
 if($inputText -match '^[0-9]+$'){$inputText+='d'}
 $rest=$inputText
 $sum=0L
 while($rest.Length){
  if($rest -notmatch '^([0-9]{1,6})\s*(hours?|hrs?|h|days?|d|weeks?|wks?|w|months?|mos?|years?|yrs?|y)\s*'){return 0}
  $amount=[long]$Matches[1]
  $unit=$Matches[2].Substring(0,1)
  $rest=$rest.Substring($Matches[0].Length)
  $multiplier=@{h=1;d=24;w=168;m=720;y=8760}[$unit]
  if(!$amount){return 0}
  $sum+=$amount*$multiplier
  if($sum -gt 555555){return 0}
 }
 return [int]$sum
}
function Format-WorldHours([int]$hours){
 $d=[int][math]::Floor($hours/24)
 $h=$hours%24
 $units=@()
 if($d -eq 1){$units+='1 day'}elseif($d -gt 1){$units+="$d days"}
 if($h -eq 1){$units+='1 hour'}elseif($h -gt 1){$units+="$h hours"}
 return $units -join ' '
}
function Read-WorldHours([string]$worldName){
 Write-Host ''
 Write-Host 'Choose how far to advance the saved world.' -ForegroundColor Cyan
 Write-Host 'Examples   6h   7 days   2 weeks 6 hours   3mo   1 year'
 Write-Host 'A number alone means days. One month = 30 days. One year = 365 days.'
 Write-Host 'Use whole units. Long runs can take several minutes and produce large saves.'
 Write-Host 'The tool backs up this world and estimates bot activity from play schedules.'
 Write-Host 'Short periods can pass with no bots online. Player characters stay unchanged.'
 while($true){
  $value=Read-Host 'Duration (Enter cancels)'
  if([string]::IsNullOrWhiteSpace($value) -or $value.Trim() -match '^(q|quit|cancel)$'){return 0}
  $hours=ConvertTo-WorldHours $value
  if(!$hours){Write-Host 'Use a positive whole number with h, d, w, mo or y within the world clock range.' -ForegroundColor Yellow;continue}
  $label=Format-WorldHours $hours
  Write-Host ("Advance "+$worldName+" by "+$label+" and save the result?") -ForegroundColor Yellow
  $answer=Read-Host 'Y to proceed, E to edit, or Enter to cancel'
  if($answer -match '^\s*y(es)?\s*$'){return $hours}
  if($answer -notmatch '^\s*e(dit)?\s*$'){return 0}
 }
}

function Invoke-FastForward {
 if(![Environment]::Is64BitProcess){throw 'This release needs 64-bit Windows.'}
 if(![IO.File]::Exists((Join-Path $launcherData 'launcher.json'))){throw 'Living World Launcher data was not found. Create your world, play once and exit normally.'}
 Confirm-Ordinary $launcherData
 $lockPath=Join-Path $launcherData 'launcher.lock'
 if([IO.File]::Exists($lockPath)){Confirm-Ordinary $lockPath}
 $launcherLock=$null;$dbLock=$null;$jarLock=$null;$swapped=$false
 try {
  try{$launcherLock=[IO.File]::Open($lockPath,'OpenOrCreate','ReadWrite','None')}
  catch{throw 'Living World or its launcher is open. Exit through the game window, wait for the server to finish saving and try again.'}
  $config=[IO.File]::ReadAllText((Join-Path $launcherData 'launcher.json')) | ConvertFrom-Json
  $all=@($config.worlds | Where-Object {$_ -and $_.path})
  if(!$all.Count){throw 'No saved worlds were found. Play once and close the game first.'}
  if($undo){
   $dir=[IO.Path]::GetDirectoryName($scriptFile)
   if([IO.Path]::GetDirectoryName($dir) -ne $archives){throw 'Run the undo file inside its original backup folder.'}
   Confirm-Ordinary $dir
   $info=[IO.File]::ReadAllText((Join-Path $dir 'Run.json'))|ConvertFrom-Json
   $all=@($all|Where-Object {$_.id -eq $info.id -and $_.path -eq $info.path})
   if($all.Count -ne 1){throw 'The original world is no longer registered here.'}
  }
  if($all.Count -gt 1){
   for($i=0;$i -lt $all.Count;$i++){
    Write-Host ('  '+($i+1)+'. '+$all[$i].name+'  /  '+$all[$i].releaseVersion+'  /  '+[IO.Path]::GetFileName($all[$i].path))
   }
   $number=Read-Host 'Enter a world number or press Enter to cancel'
   if($number -notmatch '^\d+$' -or [int]$number -lt 1 -or [int]$number -gt $all.Count){throw 'Cancelled. No world was changed.'}
   $selected=$all[([int]$number-1)]
  }else{$selected=$all[0]}
  $world=[IO.Path]::GetFullPath($selected.path).TrimEnd('\')
  $root=Join-Path $launcherData 'worlds'
  if([IO.Path]::GetDirectoryName($world) -ne $root -or [IO.Path]::GetFileName($world) -notmatch '^[a-f0-9-]{36}$'){throw 'This tool supports local worlds in the launcher worlds folder only.'}
  if([string]$selected.releaseVersion -ne '12.9'){throw 'This script is built for Living World 12.9. The selected world has a different release.'}
  Write-Host ('World  '+$selected.name+'   /   Living World 12.9') -ForegroundColor Cyan
  $dbPath=Join-Path $world $relDb
  $server=Join-Path $world 'server.jar'
  if(![IO.File]::Exists($dbPath)){throw 'Play the world once and exit normally before using this tool.'}
  foreach($p in @($root,$world,"$world\data","$world\data\eco",$server,$dbPath)){Confirm-Ordinary $p}
  $jarLock=Get-SourceStream $server
  $dbLock=Get-SourceStream $dbPath
  Confirm-EconomyClosed
  if((Get-StreamHash $jarLock) -ne $expectedJar){throw 'This server does not match the supported 12.9 build. The world was left alone.'}
  if([IO.Directory]::Exists($archives)){Confirm-Ordinary $archives}
  $work=Join-Path $archives ((Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[Guid]::NewGuid().ToString('N').Substring(0,8))
  $stage=Join-Path $work 'Staging.db'
  if($undo){
   if((Get-StreamHash $dbLock) -ne $info.after){throw 'This world has changed since the projection. Undo stopped to protect later saves. Your full backup is in the World subfolder.'}
   $original=Join-Path $dir ('World\'+$relDb)
   Confirm-Ordinary $original
   if((Get-LocalHash $original) -ne $info.before){throw 'The backup no longer matches its recorded hash.'}
   $before=[IO.File]::ReadAllText((Join-Path $dir 'Hashes.json'))|ConvertFrom-Json
   $map=@{}
   foreach($prop in $before.PSObject.Properties){$map[$prop.Name]=$prop.Value}
   $map[$relDb]=$info.after
   Confirm-WorldUnchanged $map
   [void][IO.Directory]::CreateDirectory($work)
   [IO.File]::Copy($original,$stage,$false)
   $expected=$info.before
  }else{
   $durationHours=Read-WorldHours ([string]$selected.name)
   if(!$durationHours){Write-Host 'Cancelled. No world was changed.';return}
   $durationLabel=Format-WorldHours $durationHours
   Write-Host ('Advancing '+$durationLabel+' using estimated play sessions. Keep the launcher closed.')
   Write-Host ('Backup and reports  '+$work)
   $map=Write-Snapshot $work
   $copy=Join-Path $work 'World'
   $pool=[IO.File]::ReadAllText("$copy\data\botdata\botnames.txt")
   $avoid=@(Get-ChildItem -LiteralPath "$copy\data\players" -Recurse -File -ErrorAction SilentlyContinue | ForEach-Object {$_.BaseName})
   $excluded=ConvertTo-Json -InputObject $avoid -Compress
   $modules=Get-WorldModules "$copy\server.jar"
   $cfg=[IO.File]::ReadAllText("$copy\worldprops\default.conf")
   $rate=1000
   if($cfg -match '(?m)^\s*xp_rates\s*=\s*true\b' -and $cfg -match '(?m)^\s*default_xp_rate\s*=\s*(\d+(?:\.\d+)?)'){
    $rate=[int][Math]::Round(1000*[double]::Parse($Matches[1],[Globalization.CultureInfo]::InvariantCulture))
   }
   [IO.File]::Copy((Join-Path $copy $relDb),$stage,$false)
   $script:reportFile=Join-Path $work 'Bot-Progress.html'
   $script:csvFile=Join-Path $work 'All-Bots.csv'
   Invoke-Projection $stage $pool $excluded $modules $simulation $rate ([string]$selected.name) $durationHours
   $expected=Get-LocalHash $stage
   $info=@{elapsedHours=$durationHours;id=$selected.id;path=$world;before=$map[$relDb];after=$expected}
   [IO.File]::WriteAllText((Join-Path $work 'Run.json'),($info | ConvertTo-Json),$utf)
   [IO.File]::WriteAllText((Join-Path $work 'Undo-Fast-Forward.cmd'),[IO.File]::ReadAllText($scriptFile).Replace('$undoMode=0','$undoMode=1'),$utf)
   [IO.File]::WriteAllText((Join-Path $work 'Restore.txt'),("Original world directory"+[Environment]::NewLine+$world+[Environment]::NewLine+[Environment]::NewLine+"Undo-Fast-Forward.cmd restores the original database if this world is unchanged since the simulation. Run it with the game closed. After any further play, keep a separate copy of your newer world. To restore this entire snapshot, close the game and launcher, move the current world folder to a safe location, then copy the World folder here to the exact original path above, including its original folder name. Restoring an older snapshot will roll back any subsequent play."),$utf)
  }
  Confirm-EconomyClosed
  Confirm-WorldUnchanged $map
  if(!$undo -and (Get-LocalHash (Join-Path $copy $relDb)) -ne $map[$relDb]){throw 'The backup was modified. Your world was left alone.'}
  if((Get-LocalHash $stage) -ne $expected){throw 'The staging database changed.'}
  $saved=Join-Path $work 'Replaced.db'
  if((Get-LocalHash $stage) -eq $map[$relDb]){throw 'No change was produced.'}
  $dbLock.Dispose();$dbLock=$null
  [IO.File]::Replace($stage,$dbPath,$saved,$true)
  $swapped=$true
  $verified=$false
  try{$verified=((Get-LocalHash $dbPath) -eq $expected -and (Get-LocalHash $saved) -eq $map[$relDb])}catch{$verified=$false}
  if(!$verified){
   [IO.File]::Replace($saved,$dbPath,(Join-Path $work 'Rejected.db'),$true)
   $swapped=$false
   throw 'Final comparison failed. The original database was restored.'
  }
  if($undo){Write-Host 'Original database restored and verified.' -ForegroundColor Green}
  else{
   Write-Host ('Advanced by '+$durationLabel+'. Save verified. You can launch Living World again.') -ForegroundColor Green
   Write-Host ('Progress report  '+$script:reportFile)
   Write-Host 'Undo-Fast-Forward.cmd works before you play again. The World folder contains the full original backup.'
  }
 } finally {
  if($null -ne $dbLock){$dbLock.Dispose()}
  if($null -ne $jarLock){$jarLock.Dispose()}
  if($null -ne $launcherLock){$launcherLock.Dispose()}
 }
 if(!$undo -and $swapped){try{Start-Process -FilePath $script:reportFile}catch{Write-Host 'Open Bot-Progress.html in your backup folder.'}}
}
function Invoke-Projection([string]$path,[string]$pool,[string]$exclude,[string]$modules,[string]$logic,[int]$rate,[string]$context,[int]$durationHours){
 $db=$null;$engine=$null
 try {
  $db=[WorldDB]::new($path)
  if($db.Get('PRAGMA journal_mode') -ne 'delete'){throw 'Close the world cleanly. The database must use the normal rollback journal.'}
  $engine=[ProgressEngine]::new()
  $engine.Set("inputState",$db.State())
  $engine.Set("stockText",$db.Stock())
  $engine.Set("poolText",$pool)
  $engine.Set("exclusions",$exclude)
  $engine.Set("uniqueWorld","w"+[Guid]::NewGuid().ToString("N"))
  $engine.Set("worldName",$context)
  [void]$engine.Run("var xpRate=$rate,elapsedHours=$durationHours;"+$modules+";"+[Environment]::NewLine+$logic)
  [void]$engine.Run("inputState=poolText=stockText=null; 'go'")
  $watch=[Diagnostics.Stopwatch]::StartNew()
  Write-Host ('Starting with '+$engine.Run("startCount")+' residents and 40 workers.')
  do {
   $status=$engine.Run("step(10)")
   Write-Host ('  '+$status+'   |   '+[math]::Round($watch.Elapsed.TotalSeconds)+'s')
  } while($engine.Run("S.seconds<stop") -eq 'true')
  $changes=$engine.Run("complete()") | ConvertFrom-Json
  Write-Host 'Saving the projection and checking the new database...'
  $db.Run('BEGIN IMMEDIATE')
  $db.Save($engine.Run("JSON.stringify(S)"))
  foreach($pair in $changes){$db.StockChange([int]$pair[0],[int]$pair[1])}
  $db.Run('COMMIT')
  $db.Dispose()
  $db=[WorldDB]::new($path)
  $engine.Set("checkText",$db.State())
  Write-Host $engine.Run("validateSaved()")
  if($engine.Run('stats.sessions') -eq '0'){Write-Host 'No residents were scheduled during this interval. The world clock still advances.' -ForegroundColor Yellow}
  if($null -ne $script:reportFile){
   [IO.File]::WriteAllText($script:reportFile,$html.Replace('__PROGRESS_DATA__',$engine.Run('reportData()')),[Text.UTF8Encoding]::new($false))
   [IO.File]::WriteAllText($script:csvFile,$engine.Run('csvData()'),[Text.UTF8Encoding]::new($true))
  }
 } finally {
  if($null -ne $engine){$engine.Dispose()}
  if($null -ne $db){$db.Dispose()}
 }
}

$engineCode=@'
using System;
using System.IO;
using System.Text;
using System.Runtime.InteropServices;

public sealed class ProgressEngine : IDisposable {
    const string JS="Chakra.dll";
    [DllImport(JS)] static extern int JsCreateRuntime(uint attrs,IntPtr callback,out IntPtr runtime);
    [DllImport(JS)] static extern int JsCreateContext(IntPtr rt,out IntPtr ctx);
    [DllImport(JS)] static extern int JsSetCurrentContext(IntPtr ctx);
    [DllImport(JS)] static extern int JsDisposeRuntime(IntPtr rt);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsRunScript(string code,UIntPtr id,string name,out IntPtr value);
    [DllImport(JS)] static extern int JsGetAndClearException(out IntPtr ex);
    [DllImport(JS)] static extern int JsConvertValueToString(IntPtr v,out IntPtr text);
    [DllImport(JS)] static extern int JsStringToPointer(IntPtr text,out IntPtr ptr,out UIntPtr length);
    [DllImport(JS)] static extern int JsGetGlobalObject(out IntPtr obj);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsGetPropertyIdFromName(string name,out IntPtr prop);
    [DllImport(JS,CharSet=CharSet.Unicode,ExactSpelling=true)] static extern int JsPointerToString(string text,UIntPtr length,out IntPtr value);
    [DllImport(JS)] static extern int JsSetProperty(IntPtr obj,IntPtr prop,IntPtr value,byte strict);
    IntPtr runtime,context;
    uint seq=0;
    static void Check(int c){if(c!=0)throw new Exception("Windows script runtime returned "+c);}
    public ProgressEngine(){
        Check(JsCreateRuntime(0,IntPtr.Zero,out runtime));
        Check(JsCreateContext(runtime,out context));
        Check(JsSetCurrentContext(context));
    }
    public void Set(string key,string value){
        IntPtr global,prop,str;
        Check(JsGetGlobalObject(out global));Check(JsGetPropertyIdFromName(key,out prop));
        Check(JsPointerToString(value,(UIntPtr)(uint)value.Length,out str));
        Check(JsSetProperty(global,prop,str,1));
    }
    static string TextOf(IntPtr value){
        IntPtr str,ptr; UIntPtr len;
        Check(JsConvertValueToString(value,out str));Check(JsStringToPointer(str,out ptr,out len));
        return Marshal.PtrToStringUni(ptr,(int)(uint)len);
    }
    public string Run(string code){
        IntPtr v;
        int c=JsRunScript(code,(UIntPtr)(++seq),"advance.js",out v);
        if(c!=0){
            if(JsGetAndClearException(out v)==0)throw new Exception(TextOf(v));
            Check(c);
        }
        return TextOf(v);
    }
    public void Dispose(){ JsSetCurrentContext(IntPtr.Zero); JsDisposeRuntime(runtime); }
}

'@

$dbCode=@'
using System;
using System.Text;
using System.IO;
using System.Runtime.InteropServices;
using System.Globalization;
using System.Collections.Generic;

// Use only the Windows system library. A staged database must already exist.
public sealed class WorldDB : IDisposable {
    const string Lib="winsqlite3.dll";
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_open_v2(byte[] file,out IntPtr db,int flags,IntPtr vfs);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_close(IntPtr db);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_prepare_v2(IntPtr db,byte[] sql,int n,out IntPtr st,IntPtr tail);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_bind_text(IntPtr st,int k,byte[] buf,int len,IntPtr lifetime);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_step(IntPtr st);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_changes(IntPtr db);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_finalize(IntPtr st);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern IntPtr sqlite3_column_text16(IntPtr st,int k);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern int sqlite3_column_bytes16(IntPtr st,int k);
    [DllImport(Lib,CallingConvention=CallingConvention.Cdecl)] static extern IntPtr sqlite3_errmsg16(IntPtr db);
    IntPtr db;
    void Check(int c){if(c!=0)throw new Exception("Database error "+c+" "+Marshal.PtrToStringUni(sqlite3_errmsg16(db)));}
    static byte[] Z(string s){return Encoding.UTF8.GetBytes(s+"\0");}
    public WorldDB(string path){
        Check(sqlite3_open_v2(Z(path),out db,2,IntPtr.Zero));
        Run("PRAGMA trusted_schema=OFF");
        if(Get("PRAGMA integrity_check")!="ok") throw new Exception("Integrity check failed.");
        if(Get("SELECT count(*) FROM sqlite_master WHERE type='trigger'")!="0")throw new Exception("Unexpected database triggers.");
        if(Get("SELECT count(*) FROM hybrid_world_v2 WHERE id=1")!="1") throw new Exception("No saved hybrid world. Start the game and save it first.");
        if(Get("SELECT count(*) FROM (SELECT item_id FROM bot_offers GROUP BY item_id HAVING count(*)<>1)")!="0") throw new Exception("Duplicate stock entries.");
        if(Get("SELECT count(*) FROM bot_offers WHERE typeof(item_id)<>'integer' OR typeof(amount)<>'integer' OR item_id<=0 OR amount<0 OR amount>2147483647")!="0")throw new Exception("Invalid stock.");
    }
    IntPtr Prepare(string code){IntPtr s;Check(sqlite3_prepare_v2(db,Z(code),-1,out s,IntPtr.Zero));return s;}
    void Exec(string sql,string json){
        IntPtr s=Prepare(sql);
        try{
            if(json!=null){
                byte[] data=new UTF8Encoding(false,true).GetBytes(json);
                Check(sqlite3_bind_text(s,1,data,data.Length,new IntPtr(-1)));
            }
            int rc=sqlite3_step(s);
            if(rc!=101)Check(rc);
            if(json!=null&&sqlite3_changes(db)!=1)throw new Exception("Missing world record.");
        }finally{sqlite3_finalize(s);}
    }
    public void Run(string sql){Exec(sql,null);}
    public string Get(string sql){
        IntPtr s=Prepare(sql);
        try{
            int rc=sqlite3_step(s);
            if(rc!=100)Check(rc);
            IntPtr p=sqlite3_column_text16(s,0);
            return Marshal.PtrToStringUni(p,sqlite3_column_bytes16(s,0)/2);
        }finally{sqlite3_finalize(s);}
    }
    public string State(){return Get("SELECT state FROM hybrid_world_v2 WHERE id=1");}
    public string Stock(){return Get("SELECT '{'||coalesce(group_concat(char(34)||item_id||char(34)||':'||amount),'')||'}' FROM bot_offers");}
    public void Save(string state){Exec("UPDATE hybrid_world_v2 SET state=? WHERE id=1",state);}
    public void StockChange(int id,int n){
        if(id<=0||n<0)throw new Exception("Bad stock adjustment");
        Run("UPDATE bot_offers SET amount="+n+" WHERE item_id="+id);
        if(sqlite3_changes(db)==0)Run("INSERT INTO bot_offers(item_id,amount) VALUES("+id+","+n+")");
        if(Get("SELECT amount FROM bot_offers WHERE item_id="+id)!=n.ToString(CultureInfo.InvariantCulture))throw new Exception("Stock readback failed.");
    }
    public void Dispose(){ if(db!=IntPtr.Zero){sqlite3_close(db);db=IntPtr.Zero;} }
}

'@

$simulation=@'
// Bot progress. Session-level projection for Living World 12.9.
var floor=Math.floor, min=Math.min,max=Math.max,abs=Math.abs,round=Math.round,DAY=86400,CAP=100000000000000;
function ok(x,msg){if(!x)throw Error(msg)}
function nat(v,lim){return typeof v==='number'&&v>=0&&v<=lim&&floor(v)===v}
function hash(s){var h=31;for(var q=0;q<s.length;q++)h=(h*31+s.charCodeAt(q))%1000003;return h}
function personality(n){return ['quiet','friendly','frugal','competitive','easygoing'][hash(n)%5]}
function mark11(){} // The complete state is serialized in a single SQLite transaction.
function lw15Enabled(){return !!S.settings.cognitive13}
function questAllows20(){return true} // initResident19 completes implemented quests for every resident.
function canPick20(r,k,t){return r.levels[k]<99}
var S=JSON.parse(inputState),last=S,age=0,dayIndex=0,start=S.seconds,duration=elapsedHours*3600,stop=start+duration,baseDay=floor(start/DAY);
var knobs=S.settings, profiles=S.ai11&&S.ai11.profiles, town=S.town, workers=S.workers, residents=[], workforce=[];
ok(S.v===2&&profiles&&S.ai11.version===12.2&&Array.isArray(town)&&Array.isArray(workers)&&workers.length===40&&knobs,'Expected a Living World 12.9 save. Start and close this world normally first.');
ok(nat(elapsedHours,555555)&&elapsedHours>0&&nat(start,2000000000-duration)&&start%6===0&&nat(S.cycles,2000000000)&&nat(S.gp,CAP)&&nat(knobs.worldTarget,20000)&&knobs.worldTarget>0,'Check the world clock, treasury and population target. Use a shorter duration if this world is near the clock limit.');
ok(S.items&&S.ledger&&S.intake13&&S.ai11.migrationDone&&nat(xpRate,1000000) && xpRate>=1,'Unrecognized world settings.');
ok(knobs.cognitive13===1&&knobs.population13===1,'This simulator requires the standard cognitive and population features enabled.');
if(!S.ai11.world16)S.ai11.world16=uniqueWorld;
var names=poolText.split(/\r?\n/),used=Object.create(null),startCount=town.length;
var seed=LWMind.hash(S.ai11.world16+'/'+start)||1731;
function rand(){seed^=seed<<13;seed^=seed>>>17;seed^=seed<<5;return seed>>>0}
function key(name){return 'p_'+String(name).toLowerCase()}
function reserve(n){if(n){used[key(n.name||n)]=true;used[key(String(n.name||n).replace(/[ _]+/g,' '))]=true}}
function reserveAll(obj){Object.keys(obj||{}).forEach(function(k){reserve(obj[k])})}
reserveAll(profiles);reserveAll(S.native);reserveAll(S.sport);reserveAll(S.lw5&&S.lw5.bots);
JSON.parse(exclusions).forEach(reserve);
var limit=min(12000,knobs.worldTarget*10);limit=max(limit,knobs.worldTarget);
var quota=max(3,min(24,Math.ceil(limit/1000)+3)),liveCount=0;
var stats={hours:0,sessions:0,work:0,contacts:0,trades:0,coins:0,xp:0,added:0,exits:0,returns:0,rests:0,blocks:0,matched:0,trained:0};
var seen=Object.create(null),budget=0,ledgerStart=S.gp,ledgerEnd=0;
var skills='Attack Defence Strength Hitpoints Ranged Prayer Magic Cooking Woodcutting Fletching Fishing Firemaking Crafting Smithing Mining Herblore Agility Thieving Slayer Farming Runecrafting Hunter Construction Summoning'.split(' ');
var levels=[0,0],sum=0;
for(var i=1;i<99;i++){sum+=floor(i+300*Math.pow(2,i/7));levels[i+1]=floor(sum/4)}
function lvl(x){var a=1,b=100;while(b-a>1){var m=(a+b)>>1;if(levels[m]<=x)a=m;else b=m}return a}
function total(list){var n=0;for(var i=0;i<list.length;i++)n+=list[i];return n}
function initial(){var lv=[];for(var i=0;i<24;i++)lv[i]=i===3?10:i===15?3:i===23?4:1;return lv}
function actor(r){var sk={getLifepoints:function(){return r.levels[3]},getMaximumLifepoints:function(){return r.levels[3]},getStaticLevel:function(i){return r.levels[i]}};
 return {getSkills:function(){return sk}}}
function register(w,fresh){
 var k=key(w.name),r=profiles[k],id=k.slice(2);
 ok(w.name&&!seen[k]&&nat(w.cash,CAP),'Duplicate or invalid resident in this save.');
 seen[k]=true;reserve(w);if(!fresh)ledgerStart+=w.cash;
 if(!r)r=profiles[k]=initialRecord(w.name,'offline');
 ok(key(r.name)===k&&Array.isArray(r.skills)&&Array.isArray(r.levels)&&r.friends&&r.traits,'Incomplete resident profile.');
 var d=w.created13===undefined?baseDay:w.created13;
 var a=w.life13||(w.life13=population13.create(id,d,13));
 ok(a.id===id&&a.version===1&&nat(a.lastDay+1,baseDay+dayIndex+1)&&nat(a.createdDay,baseDay+dayIndex)&&/^(active|inactive|retired)$/.test(a.status)&&nat(a.sessions,2147483647),'Inconsistent resident timeline.');
 var lv=initial(),xp=lv.map(function(z){return levels[z]});
 if(r.residentSaved)ok(r.skills.length===24&&r.levels.length===24,'Resident missing saved skill values.');
 if(r.skills.length){
   ok(r.skills.length===24&&r.levels.length===24,'Partial skill record.');
   for(var h=0;h<24;h++){
     var x=r.skills[h],n=r.levels[h];ok(nat(n,99)&&n>=1&&typeof x==='number'&&x>=0&&x<=200000000,'Invalid resident skill.');
     xp[h]=max(x,levels[n],xp[h]);lv[h]=lvl(xp[h]);
   }
 }
 if(a.status!=='retired')liveCount++;
 var v={w:w,r11:r,a:a,b:actor(r),fresh:fresh,base:lv,x0:xp,gp:w.cash,time:0,n:0,xp:0,met:0,ex:0,f0:Object.keys(r.friends).length,first:0,stamp:0,focus:-1,h:hash(k),hours0:0};
 residents.push(v);
}
town.forEach(function(w){register(w,false)});
function nextName(){
 while(names.length){
  var j=rand()%names.length,n=names[j].trim();names[j]=names[names.length-1];names.pop();
  if(/^[A-Za-z0-9][A-Za-z0-9 ]{0,11}$/.test(n)&&!used[key(n)]&&n.indexOf('  ')<0&&!/^(mod |admin|owner|system|null$|constructor$)/i.test(n))return n
 }
 throw Error('No unused resident names left.')
}
var entryJobs=[0,1,4,6,8,11,14,15,33,36],entrySkills=[14,14,12,10,10,0,14,8,12,19];
function intake(day,permitted){
 var a=S.intake13;if(a.day!==day){a.day=day;a.created=0}
 while(permitted-- > 0&&a.created<quota&&liveCount<limit&&town.length<20000){
  var n=nextName(),h=hash(n),j=h%10,w={name:n,job:entryJobs[j],skill:entrySkills[j],xp:0,cash:500,gear:0,game:floor(h/10)%3,trips:0,sales:0,beginner13:true,created13:day};
  town.push(w);register(w,true);stats.added++;a.created++;budget+=500
 }
}
function activate(v){
 var r=v.r11;
 if(!v.n){
  r.skills=v.x0.slice();r.levels=v.base.slice();
  r.residentSaved=true;r.persistent=true;r.role='resident';
  if(!r.individual16&&r.birth16===undefined)r.birth16=v.a.createdDay;
  if(!r.bag)r.bag=[];if(!r.gear)r.gear=[];
  if(!r.events)r.events={xp:0,skills:{},kills:0,deaths:0,resources:0};
  if(!r.events.skills)r.events.skills={};
  r.curriculum12=null;r.want12=null;
  ok(!!lw16.get(r,true),'Unrecognized cognitive record. Nothing will be applied.');
 }
}
// Contract goods are gathered and sold or purchased and consumed during a shift.
// This simulation never fills or withdraws a human player's exchange order.
var stock=JSON.parse(stockText),products={},flow=[];
var goods=[[1511,'Logs',350],[317,'Raw shrimp',220],[440,'Iron ore',270],[199,'Grimy guam',130],[1739,'Cowhide',150],[1436,'Rune essence',320],[1779,'Flax',220],[314,'Feathers',500],[227,'Vials of water',220],[221,'Eye of newt',120],[556,'Air runes',420],[453,'Coal',220],[335,'Raw trout',180],[1521,'Oak logs',250]];
goods.forEach(function(g){
 var id=g[0],p=S.items[id],n=stock[id]||0;
 ok(p&&nat(p.p,2147483647)&&p.p>0&&nat(p.base,2147483647)&&p.base>0&&Array.isArray(p.history)&&nat(n,2147483647),'Invalid exchange item '+id);
 products[id]={p:p,id:id,label:g[1],target:g[2],n0:n,n:n,start:p.p,buy:0,sell:0,put:0,take:0};flow.push(products[id])
});
var treasury0=S.gp;
function room(v,cost){
 var w=v.w,r=v.r11,extra=(w.home6&&w.home6.bank||0)+(w.bankGP||0);
 if(r){extra+=(r.vault&&r.vault[995]||0);var b=r.bag||[];for(var j=0;j<b.length;j++)if(b[j][1]===995)extra+=b[j][2]}
 return nat(w.cash+extra+cost,CAP)&&w.cash+extra+cost<=CAP-10000000000
}
function deal(v,id,sale,qty){
 if(!knobs.industry||!knobs.trade13||!id)return 0;
 var m=products[id],w=v.w,r=v.r11,p=m.p.p;
 if(sale)qty=min(qty,max(0,m.target*2-m.n),floor(max(0,S.gp-100000)/p));
 else qty=min(qty,m.n,floor(max(0,w.cash-100)/p));
 if(qty<1)return 0;
 var cost=qty*p;
 if(sale?!room(v,cost):S.gp+cost>CAP)return 0;
 if(sale){
  S.gp-=cost;w.cash+=cost;m.n+=qty;m.put+=qty;m.sell+=qty;
  S.ledger.bought+=qty;S.ledger.paid+=cost;
  if(r){r.earned+=cost;w.trips++;w.sales++;r.events.resources=(r.events.resources||0)+qty}
  else {w.funds.sell+=cost;w.units+=qty}
 }else{
  S.gp+=cost;w.cash-=cost;m.n-=qty;m.take+=qty;m.buy+=qty;
  S.ledger.sold+=qty;S.ledger.received+=cost;
  if(r)r.spent+=cost;else w.funds.buy+=cost;
 }
 v.ex++;stats.trades++;stats.coins+=cost;
 if(r&&v.deep)lw16.peerReceipt(r,sale?'sale':'purchase',id,qty);
 return qty
}
function prices(){
 flow.forEach(function(m){
  var q=m.p,bal=(m.target-m.n+m.buy-m.sell)/m.target;
  if(m.buy+m.sell){
   var adj=min(.03,max(-.03,.022*bal));q.day=q.p;
   q.p=max(1,min(2147483647,round(max(.7*q.base,min(1.45*q.base,q.p*(1+adj))))));
   q.windowBuy=m.buy;q.windowSell=m.sell;q.buy=0;q.sell=0;
   q.history.push(q.p);while(q.history.length>48)q.history.shift();
  }
  m.buy=0;m.sell=0
 })
}
// The 40 economic jobs store work XP separately from resident skills.
var jobList='Iron miner|Coal miner|Smelter|Cannon smith|Flax picker|Spinner|Lobster fisher|Cook|Shark fisher|Chef|Tanner|Hide trader|Rune trader|Law trader|Essence miner|Willow cutter|Woodcutter|Oak cutter|Maple cutter|Yew cutter|Net fisher|Shrimp cook|Bow carver|Bow stringer|Arrow smith|Shaft carver|Fletcher|Steel fletcher|Food merchant|Supply trader|Castle supplier|Castle outfitter|Poultry keeper|Water carrier|Apothecary|Reagent trader|Herb gatherer|Herbalist|Air runner|Essence trader'.split('|');
var jobBase=[36,62,51,54,12,34,53,62,82,89,23,29,57,62,47,39,12,24,51,67,8,19,44,46,42,18,29,36,32,41,32,42,8,17,26,12,27,23,45,17];
var jobOffers=[440,453,-440,-453,1779,-1779,0,0,0,0,-1739,1739,0,0,0,0,1511,1521,0,0,317,-317,0,0,0,-1511,-314,0,0,0,0,0,314,227,-227,221,199,-199,556,1436];
workers.forEach(function(w,i){
 ok(w.name&&nat(w.xp,9007199254740991)&&nat(w.cash,CAP)&&w.funds&&!seen[key(w.name)],'Invalid or overlapping worker profile.');
 reserve(w);ledgerStart+=w.cash;
 workforce.push({w:w,gp:w.cash,x0:w.xp,base:lvl(w.xp+levels[jobBase[i]]),n:0,ex:0,h:hash(w.name),job:jobList[i]})
});
function shift(day){
 if(!knobs.industry)return;
 workforce.forEach(function(v,i){
  var w=v.w,merchant=i>=28&&i<=31;
  if(i>=knobs.population||merchant&&!knobs.merchants||(day+v.h)%7===0)return;
  var n=4+rand()%14,id=jobOffers[i],units;
  if(merchant){
   // Fees and inventory held for existing orders stay with the merchant.
   w.xp+=n;
  }else{
   units=id?deal(v,abs(id),id>0,n):0;
   w.xp+=12*(units||1+rand()%5)
  }
  v.n++;stats.work++;
 })
}
// Base XP per training hour at higher levels. Session time also includes travel and breaks.
var rates=[29100,28400,30200,18500,26200,12800,29300,47500,24100,40200,19200,43100,27000,23900,20100,19200,19600,30100,14100,13800,13300,26900,33200,20100];
var input=[0,0,0,0,314,0,556,317,0,1511,0,1511,1739,440,0,199,0,0,0,0,1436,0,1521,0];
var output=[1739,1739,1739,1739,0,0,0,0,1511,0,317,0,0,0,440,0,0,0,1739,199,556,0,0,0];
var danger={0:1,1:1,2:1,4:1,6:1,18:1};
function gain(v,k,n,t){
 var r=v.r11,x=r.skills,lv=r.levels;
 if(lv[k]>=99||n<1)return;
 var amt=min(n,200000000-x[k]);x[k]+=amt;lv[k]=lvl(x[k]);
 v.xp+=amt;r.earnedXP+=amt;stats.xp+=amt;
 LW14Skills.earned(r,k,t,amt,lv[k]);progression15.earned(r,k,amt,lv[k]);
}
function session(v,t,seconds,windowStart){
 S.seconds=t;age=0;
 activate(v);
 var r=v.r11,w=v.w,lv=r.levels,ids=[],mat={},h=rand(),focus=r.interests[(h>>>8)%3];
 var hours=seconds/3600;
 v.time+=seconds;v.n++;v.stamp=t;v.sessionEnd=t+seconds;stats.sessions++;stats.hours+=hours;
 if(v.a.lastSession<windowStart)population13.markLogin(v.a,t);
 r.seen=t;
 v.deep=(v.n-1)%12===0;
 for(var j=0;j<24;j++){
  if(lv[j]<99){
   ids.push(j);
   var id=input[j];if(id&&products[id].n&&w.cash>=100+products[id].p.p)mat[j]=true
  }
 }
 if(!ids.length)return;
 var base=ids[h%ids.length],p=(h>>>16)%100;
 if(p<29)base=focus;else if(p<47)base=w.skill;else if(p<65)base=v.focus;
 if(w.cash<165&&h%3)base=[8,10,14,19][(h>>>4)%4];
 if(ids.indexOf(base)<0)base=ids[h%ids.length];
 if(v.deep){
  base=lw16.pick(v,ids,lv,base,{},mat,true);v.focus=base
 }
 var k=LW14Skills.pick(r,t,ids,lv,base,{focus:focus,safe:true,material:mat,hasQuest:questAllows20});
 if(k<0){stats.blocks++;return}
 if(v.deep)lw16.chosen(v,k);
 progression15.selected20(r,k);progression15.attempt(r,k);
 var out=output[k],need=input[k],lot=1+floor(min(7,hours*1.2)),eff=.42+((h>>>3)%32)/100;
 if(k===8&&lv[k]>=15&&h%3===0)out=1521;
 if(k===14&&lv[k]<15)out=1436;
 if(k===14&&lv[k]>=30&&h%3===0)out=453;
 if(k===10&&lv[k]>=20&&h%3===0)out=335;
 if(k===7&&lv[k]>=15&&products[335].n&&h%2)need=335;
 if(k===9&&lv[k]>=20&&h%2)need=1521;
 if(k===12&&h%2)need=1779;
 if(k===13&&lv[k]>=30&&h%2)need=453;
 if(k===15&&h%4===2)need=227;
 if(k===15&&h%4===3)need=221;
 if(k===20&&lv[k]<2)out=0;
 if(need&&!deal(v,need,false,lot)){eff*=.46;stats.blocks++} // Time spent sourcing own inputs.
 if(out&&(!need||eff>=.42))deal(v,out,true,lot);
 if((h>>>7)%13===0){
  eff*=.48;
  if(!v.deep&&v.n%4===0)lw16.receipt(v,'activity',['castle-wars','pest-novice','fishing-trawler'][v.h%3],1,0);
 }
 var n=max(1,floor(hours*eff*(xpRate/1000)*rates[k]*(.19+.81*lv[k]/99)));
 gain(v,k,n,t);
 if(danger[k])gain(v,3,floor(n/3),t);
 if(k===18)gain(v,[0,1,2,4,6][h%5],floor(n*.7),t);
 r.cash=w.cash;
 if(v.deep){
  lw16.action(r,v.b,'xp',k);cognition13.event(r,'xp',k,t);
 }
 r.targetSkill=k;r.goal='Train '+skills[k];r.plan='train';
}
function mingle(v,b,t){
 if(!b||v===b||!knobs.chat||t>=b.sessionEnd||t-b.stamp>3600)return;
 S.seconds=t;
 var kind=rand()%12?'attendance':'disagreement';
 function remember(v,b){
  bind(v.r11,b.w.name,kind==='attendance'?2:-1);
  cognition13.encounter(v.r11,b.w.name,t,'meet');
  lw16.contact(v.r11,b.w.name,kind);v.met++
 }
 remember(v,b);remember(b,v);stats.contacts++
}
function elapsed(seconds){
 var d=floor(seconds/DAY),h=floor(seconds%DAY/3600),m=floor(seconds%3600/60),s=seconds%60;
 return [(d?d+'d':''),(h?h+'h':''),(m?m+'m':''),(s?s+'s':'')].filter(Boolean).join(' ')||'0h';
}
var snapshots=[],interval=max(1,Math.ceil(duration/(14*DAY)));
function sample(t){snapshots.push([elapsed(t-start),residents.length,liveCount,stats.sessions,round(stats.xp),stats.trades,stats.contacts])}
sample(start);
function nextDay(){
 var from,until,d=baseDay+dayIndex;
 // Calendar days are split at midnight, including both partial endpoints.
 from=max(start,d*DAY);until=min(stop,(d+1)*DAY);
 var bins=[],x,j;
 for(j=0;j<24;j++)bins[j]=[];
 if(until-from>=6)intake(d,floor((until-from)/6)*2);
 var first=rand()%residents.length;
 for(j=0;j<residents.length;j++){
  var v=residents[(j+first)%residents.length],a=v.a,prev=a.status;
  if(prev==='retired'){a.lastDay=d;continue}
  population13.update(a,d,13);
  if(a.status==='retired'){liveCount--;stats.exits++;continue}
  if(a.status==='inactive'){if(prev!=='inactive')stats.rests++;continue}
  if(prev==='inactive'){a.returned14=d;stats.returns++}
  for(var q=d-1;q<=d;q++){
   var win=LW14Community.windowFor(a,q,13);if(!win)continue;
   var at=max(from,win.start),end=min(until,win.end);
   if(at>=end)continue;
   var len=end-at-max(0,min(end,win.resume)-max(at,win.pause));
   if(len<120)continue;
   bins[floor((at-d*DAY)/3600)].push({v:v,t:at,len:len,windowStart:win.start})
  }
 }
 var slots=[];
 for(var hr=0;hr<24;hr++){
  var group=bins[hr];if(!group.length)continue;
  var now=d*DAY+hr*3600;
  slots=slots.filter(function(f){return f>now});
  var roomHere=max(0,knobs.worldTarget-slots.length);
  if(group.length>roomHere)group.length=roomHere;
  group.sort(function(a,b){return a.t-b.t});
  var near=[];
  for(j=0;j<group.length;j++){
   var e=group[j],v=e.v;
   session(v,e.t,e.len,e.windowStart);slots.push(e.t+e.len);
   if(v.n%7===1&&(rand()%100)<25+v.r11.traits.social*.60){
    var side=v.h%7; mingle(v,near[side]||near[7],e.t);near[side]=v;near[7]=v
   }
  }
 }
 S.seconds=until;
 if(until===(d+1)*DAY){shift(d);prices()}
 dayIndex++;
 if(until===stop||(dayIndex%interval===0&&stop-until>=interval*DAY/2))sample(until);
}
function step(days){
 for(var k=0;k<days&&S.seconds<stop;k++)nextDay();
 return elapsed(S.seconds-start)+' / '+elapsed(duration)+'   |   '+residents.length+' residents   |   '+stats.sessions+' session segments'
}
function complete(){
 ok(S.seconds===stop,'The requested duration did not complete.');
 S.cycles+=floor(stop/60)-floor(start/60);
 residents.forEach(function(v){
  var r=v.r11,w=v.w;
  ok(nat(w.cash,CAP)&&v.a.lastDay<=floor(stop/DAY),'Invalid ending account');
  ledgerEnd+=w.cash;
  if(!v.n)return;
  var l=r.levels,ex=r.skills,extra=0;
  if(v.xp>0)stats.trained++;
  for(var i=0;i<24;i++){
   ok(ex[i]>=v.x0[i]&&ex[i]<=200000000&&l[i]===lvl(ex[i]),'XP and level mismatch');
   extra+=ex[i]-v.x0[i]
  }
  ok(abs(extra-v.xp)<.1,'Experience did not reconcile.');
  r.observedLevels=l.slice();r.hp=l[3];
  r.combat=floor((l[1]+l[3]+floor(l[5]/2)+floor(l[23]/2))*.25+.325*max(l[0]+l[2],floor(1.5*l[4]),floor(1.5*l[6])));
  r.cash=w.cash;r.persistent=true;
  ok(lw16.get(r,false)&&r.individual16.mind.now<=stop,'Invalid ending memory.');
 });
 workforce.forEach(function(v){ledgerEnd+=v.w.cash;ok(nat(v.w.cash,CAP)&&v.w.xp>=v.x0,'Invalid worker result')});
 ok(nat(ledgerStart,9007199254740991)&&ledgerStart+budget===ledgerEnd+S.gp,'GP did not balance.');
 ok(!lw16.stats.invalid&&!lw16.stats.errors,'Cognitive validation failed. No changes applied.');
 var rows=[];
 flow.forEach(function(m){
  ok(m.n===m.n0+m.put-m.take&&nat(m.n,2147483647),'Stock did not reconcile.');
  if(m.n!==m.n0)rows.push([m.id,m.n])
 });
 return JSON.stringify(rows)
}
function validateSaved(){
 var saved=JSON.parse(checkText);
 ok(saved.seconds===start+duration&&saved.cycles===S.cycles&&saved.town.length===town.length&&saved.workers.length===40&&saved.gp===S.gp,'Database readback failed.');
 var old=last;last=saved;
 residents.forEach(function(v,i){
  var w=saved.town[i],r=saved.ai11.profiles[key(w.name)];
  ok(w.name===v.w.name&&w.cash===v.w.cash&&r&&r.name===v.r11.name,'Resident reload failed.');
  if(v.n){
   ok(r.residentSaved&&r.skills.length===24&&r.levels.length===24&&lw16.get(r,false),'Cognitive reload failed.');
   for(var k=0;k<24;k++)ok(r.skills[k]===v.r11.skills[k]&&r.levels[k]===v.r11.levels[k],'XP readback failed.');
  }
 });
 last=old;checkText=null;
 return 'Verified '+town.length+' residents, 40 workers and '+lw16.stats.decisions+' cognitive plans.'
}
'ready'

;function reportData(){
 var data={world:worldName,origin:start,end:stop,elapsedHours:elapsedHours,total:town.length,first:startCount,stats:stats,rate:xpRate/1000,skills:skills,timeline:snapshots,stock:[],people:[],workers:[],treasury:[treasury0,S.gp],plan:lw16.stats.decisions};
 flow.forEach(function(m){data.stock.push([m.label,m.start,m.p.p,m.n0,m.put,m.take,m.n])});
 residents.forEach(function(v){
  var r=v.r11,lv=v.n?r.levels:v.base;
  data.people.push([v.w.name,v.fresh,v.a.status,v.a.cadence,v.a.createdDay-baseDay,round(v.time/36)/100,round(v.xp),total(v.base),total(lv),v.gp,v.w.cash,v.ex,v.met,v.f0,Object.keys(r.friends).length,v.base,lv,v.x0.map(function(x,i){return v.n?round(r.skills[i]-x):0})])
 });
 workforce.forEach(function(v,i){data.workers.push([v.w.name,v.job,v.n,v.w.xp-v.x0,v.base,lvl(v.w.xp+levels[jobBase[i]]),v.ex,v.gp,v.w.cash])});
 return JSON.stringify(data).replace(/</g,'\\u003c').replace(/>/g,'\\u003e').replace(/&/g,'\\u0026').replace(/\u2028/g,'\\u2028').replace(/\u2029/g,'\\u2029')
}
function csvData(){
 var result=[];
 function row(arr){result.push(arr.map(function(x){
  if(typeof x==='number')return String(x);
  var s=String(x);if(/^[\s]*[+\-=@\t\r]/.test(s))s="'"+s;
  return '"'+s.replace(/"/g,'""')+'"'
 }).join(','))}
 var title=['Bot','Group','Status','Schedule or job','Hours','Work shifts','XP gained','Total level before','Total level after','GP before','GP after','Market trades','Encounters','Contacts before','Contacts after','Job level before','Job level after'];
 skills.forEach(function(k){title.push(k+' before',k+' after',k+' XP gained')});row(title);
 residents.forEach(function(v){
  var r=v.r11,lv=v.n?r.levels:v.base;
  var a=[v.w.name,v.fresh?'New':'Original',v.a.status,v.a.cadence,round(v.time/36)/100,'',round(v.xp),total(v.base),total(lv),v.gp,v.w.cash,v.ex,v.met,v.f0,Object.keys(r.friends).length,'',''];
  v.base.forEach(function(n,k){a.push(n,lv[k],v.n?round(r.skills[k]-v.x0[k]):0)});row(a)
 });
 workforce.forEach(function(v,i){
  var a=[v.w.name,'Worker','Staff',v.job,'',v.n,v.w.xp-v.x0,'','',v.gp,v.w.cash,v.ex,'','','',v.base,lvl(v.w.xp+levels[jobBase[i]])];
  while(a.length<title.length)a.push('');row(a)
 });
 return result.join('\r\n')+'\r\n'
}
'ready'

'@

$html=@'
<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'">
<title>Living World | Bot progress</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#101917;color:#f3eedf;font:15px/1.5 "Segoe UI",sans-serif;font-variant-numeric:tabular-nums}
main{max-width:1180px;width:94%;margin:auto;padding:38px 0 55px}header{border-top:2px solid #d5ac6a;padding-top:17px;display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:12px}
h1,h2{font:normal clamp(32px,4vw,52px)/1.15 Georgia,serif;margin:8px 0 0}h2{font-size:29px;margin-bottom:12px}
small,.muted,p{color:#abc1b7}p{margin:8px 0 14px}small{display:block;font-size:13px}strong{color:#e9ca8e}.over{letter-spacing:2px;color:#e2bf7b;font-size:12px;font-weight:600;text-transform:uppercase}
#metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:18px;margin:28px 0 34px}#metrics>div{border-top:1px solid #40544a;padding-top:10px}
b{font-size:28px;font-weight:500;display:block;letter-spacing:-.6px}
nav,.tools,.paging{display:flex;gap:10px;align-items:center;flex-wrap:wrap}nav{border-bottom:1px solid #46554c;margin-bottom:14px;gap:16px}
button,select,input{font:inherit;color:#e6efe7;background:#1b2a25;border:1px solid #4b6356;border-radius:5px;padding:7px 12px;max-width:100%}
button,select{cursor:pointer}button:disabled{opacity:.4;cursor:default}button:hover:not(:disabled){color:#eac582;border-color:#b79863}
nav button,.name{padding:8px 0;border:0;background:none;border-radius:0;color:#b0c9bd}
nav button{border-bottom:2px solid transparent}nav .sel{color:#f6d292;border-color:#e6bd75}.name{color:#e6c282;font-weight:600;padding:0;text-align:left;text-decoration:underline;text-underline-offset:3px}
.tools{margin-bottom:15px}#search{flex:1;min-width:155px}.sheet{overflow:auto;border:1px solid #31463d;border-radius:8px}
table{border-collapse:collapse;width:100%;white-space:nowrap;text-align:right}td,th{padding:10px 14px;border-bottom:1px solid #2e4037}
tr:last-child td{border-bottom:0}th{color:#bdd0c4;font-weight:500;font-size:13px;background:#21352e}td:first-child,th:first-child{text-align:left}
tbody tr:hover{background:#1b2823}.pos{color:#8ed5af}.neg{color:#ffaf91}.paging{justify-content:flex-end;margin:14px 0}.paging span{margin-right:auto}
dialog{border:1px solid #72816e;border-radius:10px;color:inherit;background:#13221d;width:min(700px,95%);padding:22px;max-height:90vh}dialog::backdrop{background:#050b09c9}
#close{position:sticky;top:0;float:right;z-index:2}#notes{border-top:1px solid #40544a;margin-top:25px;padding-top:15px;max-width:96ch;font-size:14px}
.bar{height:5px;border-radius:2px;width:100%;background:#36473c;display:block;overflow:hidden}.bar i{display:block;height:100%;background:#d2b87c}
#mini{height:60px;display:flex;align-items:end;gap:4px;margin:4px 0}#mini i{background:#74b696;width:12px;border-radius:2px 2px 0 0}
@media(max-width:700px){#metrics{grid-template-columns:1fr 1fr}#mini{display:none}td,th{padding:9px}nav{gap:10px}body{font-size:14px}b{font-size:24px}}
</style></head>
<body><main><header><div><div class="over" id="world"></div><h1>Bot progress</h1><p id="caption"></p></div><div><div id="mini"></div><small>Residents over time</small></div></header>
<div id="metrics"></div><nav id="tabs"></nav><div id="tools" class="tools">
<input type="search" id="search" aria-label="Find a bot by name" placeholder="Find a bot by name">
<select id="group" aria-label="Filter residents"><option value="all">All residents</option><option value="old">Original residents</option><option value="new">New arrivals</option><option>active</option><option>inactive</option><option>retired</option></select>
<select id="sort" aria-label="Sort residents"><option value="xp">Most XP gained</option><option value="gain">Most levels gained</option><option value="lv">Highest total level</option><option value="cash">Largest GP gain</option><option value="soc">Most encounters</option><option value="abc">Name A to Z</option></select></div>
<p id="help"></p><div class="sheet" id="table"></div><div class="paging"><span id="count"></span><button id="prev">Previous</button><button id="next">Next</button></div>
<section id="notes"><strong>How to read the results</strong>
<p>This projection uses the world's schedules, breaks, absences and retirements. A resident can appear in the roster before their first session. New residents start with the game's initial skill minimums. The population target limits simultaneous play, so the roster can be larger.</p>
<p>Each session segment models a training focus, travel, time spent gathering supplies and occasional recreation. The cognitive planner reviews goals every 12 segments. Estimated XP uses the world's default rate, level and time spent training. The market tracks selected goods, treasury funds and bot balances. Player characters, player exchange orders, quests and minigame rewards are outside this projection. This is a session-based estimate. A short interval may contain no scheduled play. Worker shifts and market repricing run at world midnight.</p>
<p>All-Bots.csv in this folder contains every resident and economy worker. The backup is in the World subfolder.</p></section>
</main><dialog id="details"><button id="close">Close</button><div id="detail"></div></dialog>
<script>
const data=__PROGRESS_DATA__;
const $=id=>document.getElementById(id),num=x=>Math.round(x).toLocaleString('en-US'),short=x=>new Intl.NumberFormat('en-US',{notation:'compact',maximumFractionDigits:1}).format(x);
const esc=s=>String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'),chg=v=>'<span class="'+(v>0?'pos':v<0?'neg':'')+'">'+(v>0?'+':'')+num(v)+'</span>';
function grid(head,rows){return '<table><thead><tr>'+head.map(v=>'<th scope="col">'+v+'</th>').join('')+'</tr></thead><tbody>'+rows.map(r=>'<tr>'+r.map(x=>'<td>'+x+'</td>').join('')+'</tr>').join('')+'</tbody></table>'}
const stat=data.stats;
function clock(s){return 'Day '+num(Math.floor(s/86400))+' at '+[Math.floor(s/3600)%24,Math.floor(s/60)%60,s%60].map(n=>String(n).padStart(2,'0')).join(':')}
function span(h){const d=Math.floor(h/24);return [d?num(d)+' day'+(d===1?'':'s'):'',h%24?num(h%24)+' hour'+(h%24===1?'':'s'):''].filter(Boolean).join(' ')}
const played=t=>t.toLocaleString('en-US',{maximumFractionDigits:2});
$('world').textContent=data.world+'   /   '+span(data.elapsedHours)+' simulated';
$('caption').textContent=clock(data.origin)+' to '+clock(data.end)+'   /   '+data.rate+'x default XP rate';
$('mini').innerHTML=data.timeline.map(t=>'<i title="Elapsed '+t[0]+' &middot; '+num(t[1])+' residents" style="height:'+Math.max(3,t[1]*100/data.total)+'%"></i>').join('');
$('metrics').innerHTML=[['Residents',num(data.total),num(data.first)+' original &middot; '+num(stat.added)+' new'],['Resident XP gained',short(stat.xp),num(stat.trained)+' gained XP'],['Market trades',num(stat.trades),short(stat.coins)+' GP exchanged'],['Social encounters',num(stat.contacts),num(stat.returns)+' returns from breaks']].map(a=>'<div><small>'+a[0]+'</small><b>'+a[1]+'</b><small>'+a[2]+'</small></div>').join('');
let tab=0,page=0,limit=30;
const names=['Residents','Economy workers','Exchange','Timeline'];
$('tabs').innerHTML=names.map((x,i)=>'<button data-tab="'+i+'">'+x+'</button>').join('');
function show(i){
 const r=data.people[i];
 $('detail').innerHTML='<div class="over">'+(r[1]?'New arrival':'Original resident')+' &middot; '+esc(r[3])+'</div><h2>'+esc(r[0])+'</h2><p>'+played(r[5])+' hours &middot; '+num(r[6])+' XP &middot; '+num(r[12])+' encounters &middot; '+num(r[13])+' to '+num(r[14])+' saved contacts</p><p>GP '+num(r[9])+' to '+num(r[10])+' &nbsp; &middot; &nbsp; Total level '+r[7]+' to '+r[8]+'</p><div class="sheet">'+grid(['Skill','Before','After','Levels','XP gained'],data.skills.map((s,k)=>[s,r[15][k],r[16][k],chg(r[16][k]-r[15][k]),num(r[17][k])+'<span class="bar"><i style="width:'+(100*r[17][k]/Math.max(1,...r[17]))+'%"></i></span>']))+'</div>';
 $('details').showModal();$('details').scrollTop=0
}
function render(){
 const f=$('group').value,s=$('sort').value,q=$('search').value.trim().toLowerCase();
 Array.from($('tabs').children).forEach((b,i)=>b.className=i===tab?'sel':'');
 $('tools').style.display=tab<2?'flex':'none';$('group').style.display=$('sort').style.display=tab?'none':'block';
 const note=['Select a name to see all 24 skills. Levels show the starting and ending total.','Workers earn job XP separately from residents. Their levels reflect their individual professions.','Selected goods traded by bots. Treasury changed from '+num(data.treasury[0])+' to '+num(data.treasury[1])+' GP.','Cumulative results from the start of this run. Overnight sessions are split at midnight.'];
 $('help').textContent=note[tab]; let head,rows,fmt;
 if(tab===0){
 head=['Resident','Status','Hours','Levels','XP gained','GP change','Trades','Encounters'];
 rows=data.people.map((r,i)=>[r,i]).filter(([r])=>r[0].toLowerCase().includes(q)&&(f==='all'||(f==='old'&&!r[1])||(f==='new'&&r[1])||f===r[2]));
 const score=r=>s==='gain'?r[8]-r[7]:s==='cash'?r[10]-r[9]:s==='lv'?r[8]:s==='soc'?r[12]:r[6];
 rows.sort(([a],[b])=>s==='abc'?a[0].localeCompare(b[0]):score(b)-score(a));
 fmt=([r,i])=>['<button class="name" data-person="'+i+'">'+esc(r[0])+'</button><small>'+(r[1]?'New arrival':'Original')+'</small>',esc(r[2]),played(r[5]),num(r[7])+' &rarr; '+num(r[8]),num(r[6]),chg(r[10]-r[9]),num(r[11]),num(r[12])];
 }else if(tab===1){
 head=['Worker','Job','Shifts','Work XP','Job level','Trades','GP change'];
 rows=data.workers.filter(r=>r[0].toLowerCase().includes(q));fmt=r=>[esc(r[0]),esc(r[1]),num(r[2]),num(r[3]),r[4]+' &rarr; '+r[5],num(r[6]),chg(r[8]-r[7])];
 }else if(tab===2){
 head=['Item','Start GP','End GP','Start stock','Added','Used','End stock'];rows=data.stock;fmt=r=>[esc(r[0]),...r.slice(1).map(num)];
 }else{
 head=['Elapsed','Residents','Not retired','Session segments','Resident XP','Trades','Encounters'];rows=data.timeline;fmt=r=>[esc(r[0]),...r.slice(1).map(num)]
 }
 let start=page*limit;
 $('table').innerHTML=grid(head,rows.slice(start,start+limit).map(fmt));
 $('count').textContent=rows.length?num(start+1)+' to '+num(Math.min(rows.length,start+limit))+' of '+num(rows.length):'No matches';
 $('prev').disabled=page===0;$('next').disabled=start+limit>=rows.length;
}
$('tabs').onclick=e=>{if(e.target.dataset.tab!==undefined){tab=Number(e.target.dataset.tab);page=0;render()}};
$('table').onclick=e=>{if(e.target.dataset.person!==undefined)show(Number(e.target.dataset.person))};
$('close').onclick=()=>$('details').close();
['search','sort','group'].forEach(id=>$(id).oninput=()=>{page=0;render()});
$('prev').onclick=()=>{page--;render()};$('next').onclick=()=>{page++;render()};render()
</script></body></html>

'@

if(!$undo){Add-Type -TypeDefinition $engineCode;Add-Type -TypeDefinition $dbCode}
Invoke-FastForward
