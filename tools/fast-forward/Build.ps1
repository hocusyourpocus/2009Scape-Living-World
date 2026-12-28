# Windows x64, .NET 8 SDK and Windows .NET Framework 4.8. No package restore.
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath $PSScriptRoot
try {
    $sdk = @(& dotnet --list-sdks | Where-Object { $_ -match '^8\.0\.\d+ ' })[-1]
    if ($sdk -notmatch '^(8\.0\.\d+) \[(.+)\]') { throw 'Install the .NET 8 SDK first.' }
    $csc = Join-Path $Matches[2] "$($Matches[1])\Roslyn\bincore\csc.dll"
    $lib = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319"
    $refs = 'mscorlib','System','System.Core','System.Web.Extensions','System.IO.Compression','System.Windows.Forms','System.Drawing'
    $refs = @($refs | ForEach-Object { "/reference:$lib\$_.dll" })
    $target = '..\Living-World-Fast-Forward.exe'
    & dotnet $csc /nologo /noconfig /nostdlib+ /deterministic+ /langversion:7.3 /optimize+ /debug- /warnaserror+ /platform:x64 /target:winexe "/out:$target" /win32manifest:app.manifest /win32icon:Clock.ico /resource:Simulation.js,Simulation.js /resource:Report.html,Report.html @refs FastForward.cs Projection.cs ProgressEngine.cs WorldDB.cs Window.cs
    if ($LASTEXITCODE) { throw 'Build failed.' }
    Get-FileHash -LiteralPath $target -Algorithm SHA256
} finally { Pop-Location }
