[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$World,
    [string]$StagedClient,
    [switch]$ClientSources,
    [string]$Jdk = 'C:\Java\jdk-11'
)
$ErrorActionPreference='Stop'
$World=(Resolve-Path -LiteralPath $World).Path
$Jdk=(Resolve-Path -LiteralPath $Jdk).Path
$jar=if($StagedClient){(Resolve-Path -LiteralPath $StagedClient).Path}else{Join-Path $World 'client.jar'}
$classpath="$jar;$World\plugins;$World\server.jar"
$cache=Join-Path $World 'data\cache'
$testHome=Join-Path $PSScriptRoot ('..\build\input-'+[guid]::NewGuid().ToString("N"))
New-Item -Path $testHome -ItemType Directory -Force | Out-Null
$testHome=(Resolve-Path -LiteralPath $testHome).Path
$vm=@('-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Djava.awt.headless=true','-Xmx128m',"-Duser.home=$testHome")
$files=@('V4InputTest','V4MenuTest','V4TabsTest','V4BankTest','V4SkillCache') | ForEach-Object {Join-Path $PSScriptRoot "rt4\$_.java"}
if($ClientSources){
    $files+=@('V4','V4Menu') | ForEach-Object {Join-Path $PSScriptRoot "..\..\src\rt4\$_.java"}
}
$testHome
Push-Location $testHome
try{
    & "$Jdk\bin\javac.exe" -encoding UTF-8 -J-XX:ActiveProcessorCount=1 -J-XX:-UsePerfData -J-Xmx128m -cp $classpath -d . @files
    if ($LASTEXITCODE -ne 0) { throw "Java test compilation failed" }
    foreach($name in 'V4MenuTest','V4InputTest','V4InputTest-restart'){
        $run=$name.Split('-')[0]
        $phase=if($name.EndsWith('-restart')){'restart'}else{'initial'}
        $output=& "$Jdk\bin\java.exe" @vm -cp ".;$classpath" "rt4.$run" $cache staged $phase 2>&1
        $result=$LASTEXITCODE
        $output | Tee-Object -FilePath (Join-Path $testHome "$name.log")
        if($result -ne 0){throw "$name failed"}
    }
}finally{
    Pop-Location
}
