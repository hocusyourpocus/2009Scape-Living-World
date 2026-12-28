param(
 [string]$Jar = (Join-Path $PSScriptRoot '..\zip25\Source\V10.6.jar'),
 [ValidateSet('Trial','Checks')][string]$Name='Trial'
)
# Isolated server checks only. Does not start or write to the user's game.
$ErrorActionPreference='Stop'
$Jar=(Resolve-Path -LiteralPath $Jar).Path
Set-Location $PSScriptRoot
& .\clone.ps1 -Name $Name
$Target = Join-Path $PSScriptRoot "$Name\game"
Copy-Item -LiteralPath $Jar -Destination "$Target\candidate.jar"
$Log = Join-Path $PSScriptRoot "$Name-final.log"
Write-Output ((Get-FileHash -LiteralPath "$Target\candidate.jar").Hash)
Push-Location -LiteralPath $Target
try {
 & ..\jre\bin\java.exe -XX:TieredStopAtLevel=1 -Xmx1800m -Xss6m '-Dfarm23=final' -cp 'candidate.jar;..' Harness *> $Log
 if ($LASTEXITCODE -ne 0) { throw "Harness failed. See $Log" }
 $Lines = Get-Content -LiteralPath $Log
 $Lines | Select-String '^(FAIL25|SUMMARY|END_OK)'
 if (!($Lines -match '^END_OK$') -or !($Lines -match '^SUMMARY 72 0$') -or ($Lines -match '^(FAIL25|ERROR)|Exception')) {
    throw "Dungeon regression failed. See $Log"
 }
} finally {
 Pop-Location
}
