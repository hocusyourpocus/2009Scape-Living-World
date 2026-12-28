[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][string]$GameRoot,
    [Parameter(Mandatory = $true)][string]$ServerJar,
    [Parameter(Mandatory = $true)][string]$ClientJar,
    [Parameter(Mandatory = $true)][string]$JavaHome
)
$ErrorActionPreference = 'Stop'
$mapRoot = Split-Path -Parent $PSScriptRoot
$game = (Resolve-Path -LiteralPath $GameRoot).Path
$server = (Resolve-Path -LiteralPath $ServerJar).Path
$client = (Resolve-Path -LiteralPath $ClientJar).Path
$java = Join-Path $JavaHome 'bin\java.exe'
$javac = Join-Path $JavaHome 'bin\javac.exe'
$build = Join-Path $mapRoot 'test-build'
$evidence = Join-Path $mapRoot 'evidence'
New-Item -ItemType Directory -Force -Path $build,$evidence | Out-Null
$vm = @('-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Xmx256m','-Djava.awt.headless=true')
$compiler = @('-J-XX:ActiveProcessorCount=1','-J-XX:-UsePerfData','-encoding','UTF-8','-d',$build)
$cp = "$client;$server;$build"
function Invoke-MapTestStep {
    param([string]$Executable,[string[]]$Arguments,[string]$Log)
    $result = & $Executable @Arguments 2>&1
    if($Log) {
        $result | Set-Content -Encoding UTF8 -LiteralPath (Join-Path $evidence $Log)
    }
    $result
    if ($LASTEXITCODE -ne 0) { throw "Map test command exited $LASTEXITCODE" }
}
Push-Location -LiteralPath $mapRoot
try {
    Invoke-MapTestStep $javac ($compiler + @('-cp',$server,'installer\V4AtlasBuild.java'))
    Invoke-MapTestStep $java ($vm + @('-cp',"$server;$build",'V4AtlasBuild',$game,(Join-Path $build 'rt4\v4-atlas.bin'))) 'atlas-build.log'
    $sources = @('tests\stubs\rt4\V4.java','src\rt4\V4Map.java','tests\MapTest.java','tests\NativeCoverage.java','tests\RunMapTests.java','tests\MapAudit.java','tests\InterfaceAudit.java','tests\RouteAudit.java')
    Invoke-MapTestStep $javac ($compiler + @('-cp',$cp) + $sources)
    Invoke-MapTestStep $java ($vm + @('-cp',$cp,'NativeCoverage',$game)) 'native-index.log'
    Invoke-MapTestStep $java ($vm + @('-cp',$cp,'RunMapTests',$game)) 'map-tests.log'
    Invoke-MapTestStep $java ($vm + @('-cp',$cp,'MapAudit',$game,$evidence,$server)) 'inventory.log'
    Invoke-MapTestStep $java ($vm + @('-cp',$cp,'RouteAudit',$game,$evidence,(Join-Path $build 'rt4\v4-atlas.bin'))) 'route-review.log'
} finally {
    Pop-Location
}
