[CmdletBinding()]
param(
  [string]$World=(Join-Path $PSScriptRoot '..\..\stage\231030\integrated'),
  [string]$Jdk='C:\Java\jdk-11'
)
$ErrorActionPreference='Stop'
$worldV=(Resolve-Path -LiteralPath $World).Path
$java=(Resolve-Path -LiteralPath "$Jdk\bin").Path
$cp="$worldV\client.jar;$worldV\plugins;$worldV\server.jar"
$receipt=Get-Content -LiteralPath "$worldV\V4-TESTING.txt"
$verified=foreach($archive in 'client','server'){
  $digest=(Get-FileHash -LiteralPath "$worldV\$archive.jar" -Algorithm SHA256).Hash.ToLowerInvariant()
  $line="V4 $archive $digest"
  if($receipt -cnotcontains $line){throw "Build receipt mismatch for $archive"}
  $line
}
Push-Location $PSScriptRoot
try{
  $local=(Get-Location).Path
  $bin=Join-Path $local 'bin'
  New-Item -ItemType Directory -Path $bin -Force | Out-Null
  $vm=@('-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Djava.awt.headless=true','-Xmx128m',"-Duser.home=$local","-Djava.io.tmpdir=$local")
  & "$java\javac.exe" -J-XX:ActiveProcessorCount=1 -J-XX:-UsePerfData -J-Xmx128m "-J-Duser.home=$local" "-J-Djava.io.tmpdir=$local" -encoding UTF-8 -cp $cp -d $bin GuideEligibility.java RequirementCheck.java ..\tests\rt4\V4GuideAuditTest.java ..\tests\rt4\V4SkillCache.java
  if($LASTEXITCODE -ne 0){throw 'Compilation failed'}
  foreach($name in 'GuideEligibility','RequirementCheck'){
    $verified | Set-Content -LiteralPath "$name.log" -Encoding ascii
    & "$java\java.exe" @vm -cp "$bin;$cp" "rt4.$name" "$worldV\data\cache" 2>&1 | Tee-Object -FilePath "$name.log" -Append
    if($LASTEXITCODE -ne 0){throw "$name failed"}
  }
}finally{Pop-Location}
