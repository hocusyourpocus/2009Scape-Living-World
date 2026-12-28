#requires -Version 5.1
[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$Game,
    [Parameter(Mandatory=$true)][string]$Jdk,
    [Parameter(Mandatory=$true)][ValidateSet("V3","V4R1","V4R2")][string]$Edition
)
$ErrorActionPreference='Stop'
$gameRoot=(Resolve-Path -LiteralPath $Game).ProviderPath
$jdkRoot=(Resolve-Path -LiteralPath $Jdk).ProviderPath
$jvm=Join-Path $jdkRoot 'bin\java.exe'
$compiler=Join-Path $jdkRoot 'bin\javac.exe'
$target=Join-Path ([IO.Path]::GetTempPath()) ('LivingWorld-UI-'+[guid]::NewGuid().ToString('N'))
$pair=Join-Path $target 'pair'
[void][IO.Directory]::CreateDirectory($pair)
foreach ($n in @('client.jar','server.jar')) {
    [IO.File]::Copy((Join-Path $gameRoot $n),(Join-Path $pair $n),$false)
}
$client=Join-Path $pair 'client.jar'
$cases=@('ClientChecks','ActorModel','PairCheck')
if ($Edition -ne 'V3') { $cases+='V4Display' }
$code=@($cases|ForEach-Object { Join-Path $PSScriptRoot ($_.ToString()+'.java') })
& $compiler -proc:none -encoding UTF-8 -cp $client -d $target @code
if ($LASTEXITCODE) { throw 'Java test compilation failed.' }
function Invoke-ClientTest([string]$Name,[string]$Mode) {
    & $jvm '-Xverify:all' '-XX:ActiveProcessorCount=1' '-Xmx512m' '-Djava.awt.headless=true' "-Duser.home=$target" "-Djava.io.tmpdir=$target" -cp "$target;$client" "rt4.$Name" $Mode
    if ($LASTEXITCODE) { throw "Failed $Name" }
}
Push-Location $target
try {
    Invoke-ClientTest 'ClientChecks' $Edition
    Invoke-ClientTest 'ActorModel' $Edition
    if ($Edition -ne 'V3') { Invoke-ClientTest 'V4Display' $Edition }
    Set-Location -LiteralPath $pair
    Invoke-ClientTest 'PairCheck' 'enabled'
} finally { Pop-Location }
Write-Host "Offscreen evidence and the disposable pair are in $target"