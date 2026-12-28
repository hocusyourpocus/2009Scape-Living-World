param([Parameter(Mandatory=$true)][string]$World)
# Use a small, cleanly closed local test world. The source folder is read only.
$ErrorActionPreference = 'Stop'
$fixture = (Resolve-Path -LiteralPath $World).Path
$work = Join-Path ([IO.Path]::GetTempPath()) ('lw-tests-' + [Guid]::NewGuid().ToString('N').Substring(0,8))
[void][IO.Directory]::CreateDirectory($work)
$exe = Join-Path $work 'Living-World-Fast-Forward.exe'
$tests = Join-Path $work 'Tests.exe'
Copy-Item -LiteralPath (Join-Path $PSScriptRoot '..\Living-World-Fast-Forward.exe') -Destination $exe
& "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /platform:x64 "/out:$tests" "/r:$exe" /r:System.Web.Extensions.dll (Join-Path $PSScriptRoot 'Tests.cs')
if ($LASTEXITCODE) { throw 'Test compilation failed.' }
$oldTemp = $env:TEMP
$oldTmp = $env:TMP
try {
    $env:TEMP = $env:TMP = $work
    & $tests $fixture
    if ($LASTEXITCODE) { throw 'Tests failed.' }
} finally {
    $env:TEMP = $oldTemp
    $env:TMP = $oldTmp
    Write-Host "Test copies are in $work. They may contain private save data. Remove them after inspection."
}
