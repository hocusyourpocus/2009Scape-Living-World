[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$World,
    [string]$StagedClient,
    [string]$StagedServer,
    [switch]$ClientSources,
    [string]$Jdk = 'C:\Java\jdk-11'
)
$ErrorActionPreference='Stop'
$World=(Resolve-Path -LiteralPath $World).Path
$Jdk=(Resolve-Path -LiteralPath $Jdk).Path
$worldCache=Join-Path $World 'data\cache'
$classpath="$World\client.jar;$World\plugins;$World\server.jar"
$testHome=Join-Path $PSScriptRoot ('..\build\check-'+[guid]::NewGuid().ToString("N"))
New-Item -Path $testHome -ItemType Directory -Force | Out-Null
$testHome=(Resolve-Path $testHome).Path
$vm=@('-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Djava.awt.headless=true','-Xmx128m',"-Duser.home=$testHome")
$harness=@('V4SkillsTest','V4ChatTest','V4BankTest','V4TabsTest','V4StatBridgeTest','V4GuideAuditTest')
if($StagedClient){$harness+='V4ScaledChatTest'}
$files=@('rt4\V4SkillCache.java')+@($harness|ForEach-Object {"rt4\$_.java"})
$testArgs=@($worldCache)
if ($StagedClient) {
    $jar=(Resolve-Path -LiteralPath $StagedClient).Path
    $classpath="$jar;$World\plugins;$World\server.jar"
    $testArgs+='staged'
    if($ClientSources){$files+=@('..\src\rt4\V4Skills.java','..\src\rt4\V4Tabs.java','..\src\rt4\V4Bank.java','..\..\src\rt4\V4Text.java')}
} else {
    $files+=@('..\src\rt4\V4Skills.java','..\src\rt4\V4Tabs.java','..\src\rt4\V4Bank.java','..\..\src\rt4\V4Text.java','rt4\V4.java')
    $testArgs+='fixture'
}
if ($StagedServer) {
    $server=(Resolve-Path -LiteralPath $StagedServer).Path
    $classpath=$classpath.Replace("$World\server.jar",$server)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive=[System.IO.Compression.ZipFile]::OpenRead($server)
    try{if($null -ne $archive.GetEntry("lw4/server/ServerV4.class")){$testArgs+='formatter'}}
    finally{$archive.Dispose()}
}
$testHome
$files=@($files | ForEach-Object { (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot $_)).Path })
Push-Location $testHome
try{
    New-Item -Path 'build' -ItemType Directory -Force | Out-Null
    & "$Jdk\bin\javac.exe" -encoding UTF-8 -J-XX:ActiveProcessorCount=1 -J-XX:-UsePerfData -J-Xmx128m -cp $classpath -d . @files
    if ($LASTEXITCODE -ne 0) { throw "Java test compilation failed" }
    foreach($name in $harness){
        $output=& "$Jdk\bin\java.exe" @vm -cp ".;$classpath" "rt4.$name" @testArgs 2>&1
        $result=$LASTEXITCODE
        $output | Tee-Object -FilePath (Join-Path $testHome "$name.log")
        if($result -ne 0){throw "$name failed"}
    }
}finally{
    Pop-Location
}
