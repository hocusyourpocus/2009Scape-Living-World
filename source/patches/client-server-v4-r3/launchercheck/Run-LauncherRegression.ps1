[CmdletBinding()]
param(
 [Parameter(Mandatory=$true)][string]$Candidate,
 [string]$Base=(Join-Path (Split-Path -Parent $PSScriptRoot) 'base'),
 [string]$JavaHome='C:\Java\jdk-11',
 [string]$Log=(Join-Path $PSScriptRoot 'launcher-g.log')
)
$ErrorActionPreference='Stop'
$root=(Resolve-Path -LiteralPath $Candidate).Path
$original=(Resolve-Path -LiteralPath $Base).Path
$jar=Join-Path $original 'launcher.jar'
$classes=Join-Path $PSScriptRoot 'classes'
$jdk=Join-Path $JavaHome 'bin'
Push-Location -LiteralPath $PSScriptRoot
try {
 New-Item -ItemType Directory -Force -Path $classes | Out-Null
 & "$jdk\javac.exe" -J-XX:ActiveProcessorCount=1 -J-XX:-UsePerfData -encoding UTF-8 -cp $jar -d $classes LauncherRegression.java
 if ($LASTEXITCODE -ne 0) { throw "Compilation failed with status $LASTEXITCODE" }
 $run = & "$jdk\java.exe" -XX:ActiveProcessorCount=1 -XX:-UsePerfData -Xmx192m '-Djava.awt.headless=true' -cp "$jar;$classes" lw.LauncherRegression $original $root
 $code=$LASTEXITCODE
 $run | Set-Content -Encoding UTF8 -LiteralPath $Log
 $run
 if ($code -ne 0) { throw "Launcher regression failed with status $code" }
} finally { Pop-Location }
