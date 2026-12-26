# Run only on an empty GitHub-hosted Windows runner using pwsh, without a GitHub token.
# Upgrade from public 0.2.7 with -Installer PATH, or download a new 0.2.8 with -Fresh.
[CmdletBinding(DefaultParameterSetName='Upgrade')]
param(
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-fA-F]{64}$')][string]$SetupSha256,
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-fA-F]{64}$')][string]$JarSha256,
    [Parameter(Mandatory,ParameterSetName='Upgrade')][ValidateNotNullOrEmpty()][string]$Installer,
    [Parameter(Mandatory,ParameterSetName='Fresh')][switch]$Fresh
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
if ($env:GITHUB_ACTIONS -ne 'true' -or $env:RUNNER_ENVIRONMENT -ne 'github-hosted' -or $env:RUNNER_OS -ne 'Windows' -or !$env:RUNNER_TEMP) {
    throw 'Requires a fresh GitHub-hosted Windows runner.'
}
$timer = [Diagnostics.Stopwatch]::StartNew()
$base = Join-Path $env:LOCALAPPDATA 'LivingWorldLauncher'

$data = Join-Path $base 'data'
$state = Join-Path $data 'launcher.json'

$desktop = [Environment]::GetFolderPath('Desktop')
if (!$desktop) { throw 'Windows user desktop not present.' }
$link = Join-Path $desktop 'Living World Launcher.lnk'
foreach ($path in @($base, $link, (Join-Path $env:USERPROFILE '2009scape\singleplayer\game'))) {
    if (Test-Path -LiteralPath $path) { throw 'Requires a clean profile.' }
}
function Assert-Digest([string]$File, [string]$Hash) {
    if (!(Test-Path -LiteralPath $File -PathType Leaf) -or
        (Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -ne $Hash) {
        throw ('Unexpected release file: ' + [IO.Path]::GetFileName($File))
    }
}
function Get-TestLauncher {
    Get-Process -Name javaw -ErrorAction SilentlyContinue | Where-Object { $_.Path -eq $javaw }
}
function Close-TestLauncher([Diagnostics.Process]$Window) {
    # Keep a process handle across shutdown so .NET can read the exit status of a process it did not start.
    $null = $Window.Handle
    $deadline = $timer.Elapsed.TotalSeconds + 15
    do {
        Start-Sleep -Milliseconds 250
        $Window.Refresh()
        if ($Window.HasExited) {throw "Launcher exited prematurely with status $($Window.ExitCode)"}
        if ($Window.MainWindowTitle -like "Living World*Launcher $version") { break }
    } while ($timer.Elapsed.TotalSeconds -lt $deadline)
    if ($Window.MainWindowTitle -notlike "Living World*Launcher $version") {throw "Expected a visible Living World launcher"}
    Write-Host "PASS Found the Living World $version window"
    if ($version -eq '0.2.8') { Start-Sleep -Seconds 16 } else { Start-Sleep -Seconds 2 }
    if (!$Window.CloseMainWindow()) {throw 'Windows did not accept the launcher close request.'}
    if (!$Window.WaitForExit(15000)) {throw 'Launcher process did not exit within 15 seconds.'}
    Write-Host "Launcher closed. Observed process exit code [$($Window.ExitCode)]"
    if ($null -eq $Window.ExitCode -or $Window.ExitCode -ne 0) {throw 'Unexpected launcher exit code.'}
    if (@(Get-TestLauncher).Count -ne 0) {throw 'Installed Java process left running.'}
    $lock = [IO.File]::Open((Join-Path $data 'launcher.lock'), 'Open', 'ReadWrite', 'None')
    $lock.Dispose()
    Write-Host 'PASS Clean launcher exit and exclusive lock released'
}
# Only accept the first unowned setup dialog for our process, never an error dialog.
Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
public static class LivingWorldTest {
    [DllImport("user32.dll", CharSet=CharSet.Unicode)]
    static extern IntPtr FindWindowEx(IntPtr parent, IntPtr after, string cls, string title);
    [DllImport("user32.dll")]
    static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
    [DllImport("user32.dll")]
    static extern IntPtr GetDlgItem(IntPtr h, int id);
    [DllImport("user32.dll", CharSet=CharSet.Unicode)]
    static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
    public static bool AcceptSetup(uint processId) {
        IntPtr h = IntPtr.Zero;
        while ((h = FindWindowEx(IntPtr.Zero,h,"#32770","Living World Setup")) != IntPtr.Zero) {
            uint pid;
            GetWindowThreadProcessId(h, out pid);
            if (pid != processId) continue;
            IntPtr ok = GetDlgItem(h,1);
            if (ok == IntPtr.Zero || GetDlgItem(h,2) == IntPtr.Zero) return false;
            return PostMessage(h,0x0111,(IntPtr)1,ok); // WM_COMMAND, IDOK
        }
        return false;
    }
}
'@
$dir = New-Item -ItemType Directory -Path (Join-Path $env:RUNNER_TEMP ('lw-' + [guid]::NewGuid()))
$setup = $null
$oldJar = 'aa7801f126b2c52fb8916a09caaf4ba6cc64fbfdf7c60c4759b72385b55681a9'
function Install-Launcher([string]$release, [string]$hash, [string]$jarHash, [string]$specHash, [string]$file='') {
    $script:version = $release
    $script:app = if ($release -eq '0.2.8') { Join-Path $base "app-0.2.8-r2-github-f34f62570211" } else { Join-Path $base "app-$version-github-f34f62570211" }
    $script:javaw = Join-Path $app 'runtime\bin\javaw.exe'
    if (!$file) {
        $downloadVersion=if ($release -eq '0.2.8') { '0.2.8-r2' } else { $version }
        $name = "Living-World-Setup-$downloadVersion-x64.exe"
        $exe = Join-Path $dir.FullName $name
        $url = "https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-$downloadVersion-game-12.8/$name"
        curl.exe --disable --silent --fail --retry 3 --retry-all-errors --retry-delay 4 --location --proto '=https' --proto-redir '=https' --max-time 60 --output $exe $url
        if ($LASTEXITCODE -ne 0) { throw 'Anonymous installer download failed.' }
        Assert-Digest $exe $hash
        Write-Host "PASS Anonymous public installer $version download and pinned SHA-256"
    } else {
        $exe = (Get-Item -LiteralPath $file).FullName
        Assert-Digest $exe $hash
        Write-Host "PASS Staged installer $version matches pinned SHA-256"
    }
    $script:setup = Start-Process -FilePath $exe -WorkingDirectory $dir.FullName -PassThru
    $until = $timer.Elapsed.TotalSeconds + 18
    while (![LivingWorldTest]::AcceptSetup($setup.Id)) {
        if ($setup.HasExited -or $timer.Elapsed.TotalSeconds -ge $until) {
            throw 'The Windows confirmation dialog was unavailable.'
        }
        Start-Sleep -Milliseconds 150
    }
    if (!$setup.WaitForExit(60000) -or $setup.ExitCode -ne 0) { throw 'Native Windows setup failed or stalled.' }
    Assert-Digest (Join-Path $app 'LivingWorldLauncher.jar') $jarHash
    Assert-Digest $javaw '5ab4e38aea55ce896a8a816fa9b0911af3f1b22b7b1873e21718bae616b556b0'
    Assert-Digest (Join-Path $app 'first-run\install.json') $specHash
    if (!(Test-Path -LiteralPath $link -PathType Leaf)) { throw 'Desktop shortcut missing.' }
    $shortcut = (New-Object -ComObject WScript.Shell).CreateShortcut($link)
    if ($shortcut.TargetPath -ne $javaw -or $shortcut.WorkingDirectory -ne $app -or
        $shortcut.Arguments -ne ('-jar "' + $app + '\LivingWorldLauncher.jar"')) {
        throw 'Incorrect shortcut target or arguments.'
    }
    if ($version -eq '0.2.8' -and !$Fresh) {
        $priorLink = Join-Path $app 'Previous-Launcher-Shortcut.lnk'
        if (!(Test-Path -LiteralPath $priorLink -PathType Leaf)) { throw 'Previous shortcut missing.' }
        $prior = (New-Object -ComObject WScript.Shell).CreateShortcut($priorLink)
        if ($prior.TargetPath -ne (Join-Path $base 'app-0.2.7-github-f34f62570211\runtime\bin\javaw.exe')) { throw 'Previous shortcut changed.' }
        Write-Host 'PASS The previous launcher shortcut is preserved'
    }
    Write-Host 'PASS Native setup, bundled Java 11, pinned launcher and desktop shortcut'
}
function Test-FirstWorld {
    $deadline = $timer.Elapsed.TotalSeconds + 210
    while ($true) {
        if ((Test-Path -LiteralPath $state -PathType Leaf) -and @((Get-Content -Raw -LiteralPath $state | ConvertFrom-Json).worlds).Count -gt 0) { break }
        if ($timer.Elapsed.TotalSeconds -ge $deadline) { throw 'The launcher did not install a world before timeout.' }
        Start-Sleep -Milliseconds 750
    }
    $launcher = @(Get-TestLauncher)
    if ($launcher.Count -ne 1) { throw 'Expected one launcher using the installed Java runtime.' }
    $worlds = @((Get-Content -Raw -LiteralPath $state | ConvertFrom-Json).worlds)
    if ($worlds.Count -ne 1) { throw 'Expected one new world.' }
    $world = [IO.Path]::GetFullPath($worlds[0].path)
    if ([IO.Path]::GetDirectoryName($world) -ne (Join-Path $data 'worlds')) { throw 'Unexpected world path.' }
    Assert-Digest (Join-Path $world 'client.jar') '5ab31e770e65e22776ba5329398737a69e754d0fab5a220c30f1d9533d1930e7'
    Assert-Digest (Join-Path $world 'server.jar') 'b2cc3581ace37724b2b7afdc6ea13d213e57ca71cc4018312cad492f1d473e19'
    Assert-Digest (Join-Path $world 'data\cache\main_file_cache.dat2') 'b5431211b019b9403b4cfca933f4c9635c1d5278d3730995dced0d8672b1cc91'
    foreach ($plugin in 'BasicInputQOL','EscClose','LoginTimer','MiniMenuQOL','RememberMyLogin','XPDropPlugin') {
        if (!(Test-Path -LiteralPath (Join-Path $world "plugins\$plugin\plugin.class") -PathType Leaf)) {
            throw 'A bundled plugin is missing.'
        }
    }
    if (@(Get-ChildItem -Force -LiteralPath (Join-Path $world 'data\players')).Count -ne 0) {
        throw 'The new world has unexpected player data.'
    }
    Write-Host 'PASS Verified signed base, exact client, server, cache, six plugins and empty saves'
    Close-TestLauncher $launcher[0]
}
function Wait-ForLauncher {
    $deadline = $timer.Elapsed.TotalSeconds + 20
    do {
        Start-Sleep -Milliseconds 400
        $windows = @(Get-TestLauncher)
        if ($windows.Count -gt 0) { break }
    } while ($timer.Elapsed.TotalSeconds -lt $deadline)
    if ($windows.Count -ne 1) { throw 'The launcher did not open as expected.' }
    Close-TestLauncher $windows[0]
}
function Initialize-PublicBase {
    # Verify the original game with 0.2.7's own embedded first-run key.
    $seedFile = Join-Path $dir.FullName 'BaseSeed.java'
    @'
package lw;
import java.nio.file.*;
public class BaseSeed {
  public static void main(String[] args)throws Exception {
    Core core=new Core(Path.of(args[0]));
    if(!core.list("worlds").isEmpty()) throw new IllegalStateException("Expected an isolated test profile");
    FirstRun setup=FirstRun.read(Path.of(args[1]));
    Path files=Path.of(args[2]);
    BaseGitHub.verify(files,setup.channel,setup.key);
    Path fresh=core.fresh("worlds");
    Files.createDirectories(fresh);
    FirstRun.unpack(files.resolve("game.zip"),fresh);
    core.add("Living World",fresh);
    System.out.println("PASS Authenticated public V12.8 base initialized by 0.2.7.");
  }
}
'@ | Set-Content -LiteralPath $seedFile -Encoding utf8NoBOM
    $jar = Join-Path $app 'LivingWorldLauncher.jar'
    $java = Join-Path $app 'runtime\bin\java.exe'
    javac.exe --release 11 -proc:none -encoding UTF-8 -cp $jar -d $dir.FullName $seedFile
    if ($LASTEXITCODE -ne 0) {throw 'Initial test helper compilation failed.'}
    & $java -cp "$($dir.FullName);$jar" lw.BaseSeed $data $app (Split-Path $Installer -Parent)
    if ($LASTEXITCODE -ne 0) {throw 'Initial signed seed failed.'}
}
function New-TestSaves {
    $seedFile = Join-Path $dir.FullName 'Seed.java'
    @'
package lw;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardOpenOption.CREATE_NEW;
public class Seed {
    public static void main(String[] args) throws Exception {
        Core core = new Core(Path.of(args[0]));
        if (core.list("worlds").size()!=1 || !core.list("backups").isEmpty())
            throw new AssertionError("Expected a single fresh world before seeding.");
        Map<String,Object> original=Json.obj(core.list("worlds").get(0));
        Map<String,Object> second=core.cloneWorld(original,"Second test world");
        int n=0;
        for (Map<String,Object> world:List.of(original,second)) {
            ++n;
            Path root=Core.path(world);
            Path players=Files.createDirectories(root.resolve("data/players"));
            Map<String,Object> save=Json.map("name","tester"+n,
                "inventory",List.of(Json.map("id",995,"amount",n*137)),
                "bank",List.of(Json.map("id",1511,"amount",n*23)),
                "location",List.of(3200+n,3200+n,0),"xp",n*1340,"quests",List.of(n));
            Files.writeString(players.resolve("tester"+n+".json"),Json.write(save),CREATE_NEW);
            for (String sub:List.of("serverstore","eco","botdata")) {
                Path folder=Files.createDirectories(root.resolve("data/"+sub));
                Files.writeString(folder.resolve("probe.json"),Json.write(Json.map(sub,42+n)),CREATE_NEW);
            }
            core.clientSettings(world,Json.map("fps",60+n,"rememberWindowSize",true));
            core.worldSettings(world,Map.of("default_xp_rate",n+".0"));
        }
        Files.writeString(core.home.resolve("graphics-mode.txt"),"HD_FIXED\n",CREATE_NEW);
        core.backup(original);
        System.out.println("PASS Two managed worlds with distinct synthetic saves, settings, HD and a backup");
    }
}
'@ | Set-Content -LiteralPath $seedFile -Encoding utf8NoBOM
    $jar = Join-Path $app 'LivingWorldLauncher.jar'
    $java = Join-Path $app 'runtime\bin\java.exe'
    javac.exe --release 11 -proc:none -encoding UTF-8 -cp $jar -d $dir.FullName $seedFile
    if ($LASTEXITCODE -ne 0) {throw 'Test helper compilation failed.'}
    & $java -cp "$($dir.FullName);$jar" lw.Seed $data
    if ($LASTEXITCODE -ne 0) {throw 'Creating synthetic progress failed.'}
}
function Get-ProtectedSnapshot {
    $registry = Get-Content -LiteralPath $state -Raw | ConvertFrom-Json
    $expected = if ($Fresh) {1} else {2}
    $copies = $expected - 1
    if (@($registry.worlds).Count -ne $expected -or @($registry.backups).Count -ne $copies) {
        throw 'Unexpected world or backup count.'
    }
    $result = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::Ordinal)
    $seen = [Collections.Generic.HashSet[string]]::new([StringComparer]::OrdinalIgnoreCase)
    foreach ($kind in 'worlds','backups') {
        $root = Join-Path $data $kind
        $trees = if ($kind -eq 'worlds') { $expected } else { $copies }
        if ($trees -eq 0 -and !(Test-Path -LiteralPath $root)) {continue}
        if (@(Get-ChildItem -Force -LiteralPath $root -Directory).Count -ne $trees) {
            throw 'Unexpected world or backup folder count.'
        }
        foreach ($entry in $registry.$kind) {
            $path = [IO.Path]::GetFullPath($entry.path)
            if ([IO.Path]::GetDirectoryName($path) -ne $root -or !$seen.Add($path)) {
                throw 'Unexpected managed storage location.'
            }
            $result.Add("registry/$kind/" + $entry.id, ($entry | Select-Object id,name,path,sequence,prior | ConvertTo-Json -Depth 50 -Compress))
            if (!$Fresh -and @(Get-ChildItem -Force -LiteralPath (Join-Path $path 'data\players') -Filter '*.json').Count -ne 1) {
                throw 'Expected a populated player folder in each world and backup.'
            }
        }
    }
    $roots = if ($Fresh) { @('worlds') } else { @('worlds','backups','config-backups') }
    foreach ($folder in $roots) {
        foreach ($item in (Get-ChildItem -Force -Recurse -LiteralPath (Join-Path $data $folder))) {
            $relative = [IO.Path]::GetRelativePath($data,$item.FullName)
            if ($item.PSIsContainer) { $result.Add($relative,'directory') }
            else { $result.Add($relative,(Get-FileHash -LiteralPath $item.FullName -Algorithm SHA256).Hash) }
        }
    }
    if (!$Fresh) {
        $result.Add('graphics-mode.txt',(Get-FileHash -LiteralPath (Join-Path $data 'graphics-mode.txt') -Algorithm SHA256).Hash)
        Assert-Digest (Join-Path $base 'app-0.2.7-github-f34f62570211\LivingWorldLauncher.jar') $oldJar
    }
    return ,$result
}
function Assert-Preservation {
    $after = Get-ProtectedSnapshot
    if ($before.Count -ne $after.Count) {throw 'Protected files or folders were added or lost.'}
    foreach ($key in $before.Keys) {
        if (!$after.ContainsKey($key) -or $before[$key] -cne $after[$key]) {
            throw 'A protected world, save, setting, backup or registry entry changed.'
        }
    }
    Write-Host "PASS Compared $($after.Count) protected entries including registry paths, IDs and every file SHA-256"
}
try {
    if (!$Fresh) {
        # Simulate an existing local game so old setup offers a choice and leaves the player files alone.
        $detected = Join-Path $env:USERPROFILE '2009scape\singleplayer\game'
        [System.IO.Compression.ZipFile]::ExtractToDirectory((Join-Path (Split-Path $Installer -Parent) 'game.zip'), $detected)
        Install-Launcher '0.2.7' '64e452ca523148f739199de0079b1d715be2f86280411902702c11fdf789949c' $oldJar 'dab5c83feb3fbfe85645d9f84578e7cc6270e2b64146fe41cb0a0a5d41a7b8c5'
        Wait-ForLauncher
        Initialize-PublicBase
        Start-Process -FilePath $link
        Test-FirstWorld
        New-TestSaves
        $before = Get-ProtectedSnapshot
    }
    Install-Launcher '0.2.8' $SetupSha256 $JarSha256 '89952bbc708dd08c321165d9587dcf32a87476cc3c563eee1ac70cededb1b3dc' $Installer
    if ($Fresh) {
        Test-FirstWorld
        $before = Get-ProtectedSnapshot
    } else {
        Wait-ForLauncher
        Assert-Preservation
    }
    Start-Process -FilePath $link
    Wait-ForLauncher
    Assert-Preservation
    Write-Host 'PASS Desktop shortcut reopened 0.2.8 with the same protected data'
} finally {
    if ($null -ne $setup -and !$setup.HasExited) { $setup.Kill($true) }
    if (Get-Variable -Name javaw -Scope Script -ErrorAction SilentlyContinue) {
        Get-TestLauncher | Stop-Process -Force -ErrorAction SilentlyContinue
    }
    Remove-Item -Recurse -LiteralPath $dir.FullName -Force -ErrorAction SilentlyContinue
}
