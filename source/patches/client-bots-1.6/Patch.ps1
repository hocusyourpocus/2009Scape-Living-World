#requires -Version 5.1
[CmdletBinding()]
param(
    [ValidateSet('Check','Install','Restore','RestoreWorld','Recover')][string] $Action = 'Check',
    [string] $ServerJar,
    [string] $Receipt,
    [switch] $NonInteractive
)
Set-StrictMode -Version 2
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
# Bound by the builder to paired server and client manifests. A modified manifest fails
# before any read or write to the selected game. Every payload is also checked.
$manifestHashes = @{
    # MANIFEST_SHA256
}

function Assert-PlainPath([string]$Path) {
    if ($Path -notmatch '^[A-Za-z]:\\' -or $Path.Substring(2).Contains(':')) {
        throw "Select an ordinary local drive path. Unsupported path $Path"
    }
    $p = $Path
    while ($p) {
        if (([IO.File]::GetAttributes($p) -band [IO.FileAttributes]::ReparsePoint) -ne 0) {
            throw "A symbolic link or junction was found at $p. Select a direct local path."
        }
        $p = [IO.Path]::GetDirectoryName($p)
    }
}
function Get-FileDigest([string]$Path) {
    $file = [IO.File]::OpenRead($Path)
    try { return Get-StreamDigest $file } finally { $file.Dispose() }
}
function Get-StreamDigest([IO.Stream]$Stream) {
    $Stream.Position = 0
    $sha = [Security.Cryptography.SHA256]::Create()
    try { return [BitConverter]::ToString($sha.ComputeHash($Stream)).Replace('-','') }
    finally { $sha.Dispose(); $Stream.Position = 0 }
}
function Copy-ExclusiveStream([IO.Stream]$Source,[string]$Destination) {
    $out = [IO.File]::Open($Destination, 'CreateNew', 'Write', 'None')
    try {
        $Source.Position = 0
        $Source.CopyTo($out)
        $out.Flush($true)
    } finally { $out.Dispose(); $Source.Position = 0 }
}
function Assert-GameStopped {
    # Listener and process queries can be restricted. The file lock below is mandatory.
    $listeners = @()
    try { $listeners = [Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners() } catch {}
    foreach ($ep in $listeners) {
        if ($ep.Port -eq 43595) { throw 'A local game server is listening. Shut it down normally and wait for saving to finish.' }
    }
    $javaProcesses = @(Get-Process -Name java,javaw,LivingWorldLauncher,LivingWorld -ErrorAction SilentlyContinue)
    foreach ($proc in $javaProcesses) {
        if ($proc.ProcessName -like 'LivingWorld*') { throw 'Close Living World and its launcher first.' }
        $command = ''
        try { $command = [string](Get-CimInstance Win32_Process -Filter ("ProcessId = " + $proc.Id) -ErrorAction Stop).CommandLine } catch {}
        if ($command -match 'server\.jar|client\.jar|LivingWorldLauncher|lw\.(ServerHost|Launcher)|2009scape|Living World') {
            throw "Please close the game, its launcher and server first. Java process $($proc.Id) is still running."
        }
        if (!$command -and $proc.MainWindowTitle -match 'Living World|2009scape') { throw 'Please close the game and launcher first.' }
    }
}
$shared = @{}
$combinations = @(
    # PAIRS
)

function Get-Package([string]$Folder, [string]$Release) {
    $config = Join-Path $Folder 'patch.json'
    Assert-PlainPath $config
    if ([IO.FileInfo]::new($config).Length -gt 4MB) { throw 'Oversized patch manifest.' }
    $raw = [IO.File]::ReadAllBytes($config)
    $buffer = [IO.MemoryStream]::new($raw,$false)
    try { $manifestHash = Get-StreamDigest $buffer } finally { $buffer.Dispose() }
    if ($manifestHash -ne $manifestHashes[$Release]) { throw "The patch manifest for $Release is damaged or mismatched." }
    $manifest = [Text.Encoding]::UTF8.GetString($raw) | ConvertFrom-Json
    if ([string]::IsNullOrWhiteSpace($manifest.version) -or !@($manifest.entries).Count) { throw 'Invalid patch manifest.' }
    $fp = [string]$manifest.baseFingerprint
    $result = [string]$manifest.resultFingerprint
    if ($fp -notmatch '^[0-9a-f]{64}$' -or $result -notmatch '^[0-9a-f]{64}$') { throw 'Invalid archive fingerprint.' }
    $map = [Collections.Generic.Dictionary[string,object]]::new([StringComparer]::Ordinal)
    $additions = [Collections.Generic.List[string]]::new()
    foreach ($e in $manifest.entries) {
        $name = [string]$e.name
        if ($name -cnotmatch '^[A-Za-z0-9_$-]+(/[A-Za-z0-9_$-]+)+\.(class|js|json)$' -or $map.ContainsKey($name)) {
            throw "Invalid or duplicate manifest entry $name"
        }
        if ($e.before -isnot [string] -or $e.after -isnot [string] -or $e.before -notmatch '^[A-F0-9]{64}$' -or $e.after -notmatch '^[A-F0-9]{64}$' -or $e.before -eq $e.after) {
            throw "Invalid patch fingerprint for $name"
        }
        $file = ([string]$e.payload).Replace('\','/')
        if ($file -notmatch '^files/([A-Z0-9_$.-]+/)*[A-Z0-9_$.-]+$' -or $file -match '(^|/)\.\.?(/|$)') {
            throw "Unsafe payload path for $name"
        }
        $path = [IO.Path]::GetFullPath([IO.Path]::Combine($Folder,$file))
        if (!$path.StartsWith([IO.Path]::Combine($Folder,'files\'),[StringComparison]::OrdinalIgnoreCase)) { throw 'Payload is outside the package.' }
        Assert-PlainPath $path
        $isDelta = $false
        $expected = $e.after
        if ($e.PSObject.Properties['delta']) {
            if ($e.delta -isnot [bool]) { throw "Invalid delta selector for $name" }
            $isDelta = $e.delta
        }
        if ($e.before -eq ('0'*64)) {
            if ($isDelta) { throw "Cannot apply a delta to an absent entry $name" }
            $additions.Add($name)
        } elseif (!$isDelta) { throw "Expected a delta for $name" }
        if ($isDelta) {
            if ($e.payloadHash -isnot [string] -or $e.payloadHash -notmatch '^[A-F0-9]{64}$') { throw "Missing delta checksum for $name" }
            $expected = $e.payloadHash
        }
        if ([IO.FileInfo]::new($path).Length -gt 256MB) { throw "Oversized patch data for $name" }
        $bytes = [IO.File]::ReadAllBytes($path)
        $buffer = [IO.MemoryStream]::new($bytes,$false)
        try { if ((Get-StreamDigest $buffer) -ne $expected) { throw "Patch data damaged or incomplete for $name" } }
        finally { $buffer.Dispose() }
        $changes = $null
        if ($isDelta) {
            $json = [Text.UTF8Encoding]::new($false,$true).GetString($bytes).TrimStart([char]0xFEFF)
            $delta = $json | ConvertFrom-Json
            $changes = $delta.changes
            if ($changes -isnot [Array] -or !$changes.Count -or $changes.Count -gt 100000) { throw "Invalid edits for $name" }
            # Large literals shared between versions are referenced by their complete checksum.
            foreach ($edit in $changes) {
                if ($edit[2] -cmatch '^@([A-F0-9]{64})$') {
                    $key = $Matches[1]
                    if (!$shared.ContainsKey($key)) {
                        $block = Join-Path $PSScriptRoot ('blocks\' + $key.Substring(0,20) + '.dat')
                        Assert-PlainPath $block
                        if ([IO.FileInfo]::new($block).Length -gt 16MB) { throw 'Oversized shared data.' }
                        $payload = [IO.File]::ReadAllBytes($block)
                        $probe = [IO.MemoryStream]::new($payload,$false)
                        try {
                            if ((Get-StreamDigest $probe) -ne $key) { throw 'Shared patch data damaged.' }
                        } finally { $probe.Dispose() }
                        $shared[$key] = [Convert]::ToBase64String($payload)
                    }
                    $edit[2] = $shared[$key]
                }
            }
            $bytes = $null
        }
        $map.Add($name, [pscustomobject]@{ Before=$e.before; After=$e.after; Bytes=$bytes; Changes=$changes })
    }
    if (!$map.ContainsKey('local/livingworld/Autonomy11.js') -and !$map.ContainsKey('rt4/Purse16.class')) { throw 'The patch is incomplete.' }
    return [pscustomobject]@{ Version=$manifest.version; Entries=$map; Additions=$additions; Base=$fp; Result=$result; ManifestHash=$manifestHash }
}
function Resolve-PatchDelta($Entry, $Spec) {
    # Offsets are byte ranges in the original resource, with an exclusive end.
    # Build and authenticate each complete replacement before any JAR write.
    $name = $Entry.FullName
    $original = [IO.MemoryStream]::new()
    $result = [IO.MemoryStream]::new()
    try {
        $stream = $Entry.Open()
        try { $stream.CopyTo($original) } finally { $stream.Dispose() }
        if ($original.Length -ne $Entry.Length -or (Get-StreamDigest $original) -ne $Spec.Before) { throw "Original resource changed for $name" }
        $data = $original.GetBuffer()
        $position = 0
        foreach ($op in $Spec.Changes) {
            if ($op -isnot [Array] -or $op.Length -ne 3 -or $op[2] -isnot [string] -or
                ($op[0] -isnot [int] -and $op[0] -isnot [long]) -or ($op[1] -isnot [int] -and $op[1] -isnot [long])) {
                throw "Invalid edit format for $name"
            }
            $start = $op[0]; $end = $op[1]
            if ($start -lt $position -or $end -lt $start -or $end -gt $original.Length) { throw "Overlapping or out-of-range edit for $name" }
            $insert = [Convert]::FromBase64String($op[2])
            if ([Convert]::ToBase64String($insert) -cne $op[2]) { throw "Invalid base64 in $name" }
            if ($result.Length + ($start - $position) + $insert.Length -gt 256MB) { throw "Oversized result for $name" }
            $result.Write($data,$position,($start-$position))
            $result.Write($insert,0,$insert.Length)
            $position = $end
        }
        if ($result.Length + ($original.Length - $position) -gt 256MB) { throw "Oversized result for $name" }
        $result.Write($data,$position,($original.Length-$position))
        if ((Get-StreamDigest $result) -ne $Spec.After) { throw "Rebuilt resource checksum mismatch for $name" }
        $Spec.Bytes = $result.ToArray()
    } finally { $original.Dispose(); $result.Dispose() }
}
function Get-ArchiveIdentity([IO.Stream]$Stream, $Package) {
    # Match the ordered name + NUL + SHA256 catalog for the source or the
    # entire 1.6 result, including newly appended entries where applicable.
    $Stream.Position = 0
    $zip = [IO.Compression.ZipArchive]::new($Stream,'Read',$true)
    $catalog = [IO.MemoryStream]::new()
    $sha = [Security.Cryptography.SHA256]::Create()
    $names = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    $beforeCount = 0; $afterCount = 0; [long]$total = 0
    try {
        foreach ($entry in $zip.Entries) {
            $name = $entry.FullName
            if (!$names.Add($name) -and $name -cne "META-INF/versions/9/module-info.class") { throw "Duplicate JAR entry $name" }
            if ($name -match '^META-INF/([^/]+\.(RSA|DSA|SF|EC)|SIG-[^/]+)$') { throw 'This signed JAR does not support local patches.' }
            $total += $entry.Length
            if ($total -gt 1GB -or $entry.Length -gt 256MB -or $names.Count -gt 100000) { throw 'Unexpected JAR size.' }
            $part = $entry.Open()
            try { $digest = $sha.ComputeHash($part) } finally { $part.Dispose() }
            if ($Package.Entries.ContainsKey($name)) {
                $spec = $Package.Entries[$name]
                $hex = [BitConverter]::ToString($digest).Replace('-','')
                if ($hex -eq $spec.Before -and $spec.Before -ne ('0'*64)) {
                    $beforeCount++
                    if ($null -ne $spec.Changes) { Resolve-PatchDelta $entry $spec }
                }
                elseif ($hex -eq $spec.After) {
                    $afterCount++
                } else { throw "Unsupported or modified resource ($name). No files were changed." }
            }
            $key = [Text.Encoding]::UTF8.GetBytes($name)
            $catalog.Write($key,0,$key.Length)
            $catalog.WriteByte(0)
            $catalog.Write($digest,0,$digest.Length)
        }
        if ($beforeCount -and $afterCount) { throw 'Partially patched JAR detected. No changes made.' }
        $expected = $Package.Base
        $expectedCount = $Package.Entries.Count - $Package.Additions.Count
        if ($afterCount) { $expected = $Package.Result; $expectedCount = $Package.Entries.Count }
        if ($beforeCount + $afterCount -ne $expectedCount) { throw 'This JAR is missing required entries.' }
        if ((Get-StreamDigest $catalog) -ne $expected) { throw 'This archive differs from the supported builds. No files were changed.' }
        return [pscustomobject]@{ Installed=($afterCount -gt 0); Count=$names.Count }
    } finally { $sha.Dispose(); $catalog.Dispose(); $zip.Dispose(); $Stream.Position=0 }
}
function New-StagedCopy([IO.Stream]$Original, [string]$Stage, $Package) {
    # Framework ZipArchive.Update can relabel two-byte deflated empty entries
    # as stored. Stream a fresh copy in the same order to preserve empty files.
    $Original.Position = 0
    $stream = [IO.File]::Open($Stage,'CreateNew','Write','None')
    try {
        $prior = [IO.Compression.ZipArchive]::new($Original,'Read',$true)
        try {
            $zip = [IO.Compression.ZipArchive]::new($stream,'Create',$true)
            try {
                foreach ($entry in $prior.Entries) {
                    $dest = $zip.CreateEntry($entry.FullName,[IO.Compression.CompressionLevel]::Optimal)
                    $dest.LastWriteTime = $entry.LastWriteTime
                    $out = $dest.Open()
                    try {
                        if ($Package.Entries.ContainsKey($entry.FullName)) {
                            $bytes = $Package.Entries[$entry.FullName].Bytes
                            $out.Write($bytes,0,$bytes.Length)
                        } else {
                            $part = $entry.Open()
                            try { $part.CopyTo($out) } finally { $part.Dispose() }
                        }
                    } finally { $out.Dispose() }
                }
                foreach ($newName in $Package.Additions) {
                    $dest = $zip.CreateEntry($newName,[IO.Compression.CompressionLevel]::Optimal)
                    $dest.LastWriteTime = [DateTimeOffset]::new(2026,12,26,12,0,0,[TimeSpan]::Zero)
                    $out = $dest.Open()
                    try {
                        $bytes = $Package.Entries[$newName].Bytes
                        $out.Write($bytes,0,$bytes.Length)
                    } finally { $out.Dispose() }
                }
            } finally { $zip.Dispose() }
        } finally { $prior.Dispose(); $Original.Position = 0 }
        $stream.Flush($true)
    } finally { $stream.Dispose() }
}

function Select-LWPath([string]$File, [string]$Caption) {
    if ($NonInteractive) { throw "Choose $File with an explicit path." }
    Add-Type -AssemblyName System.Windows.Forms
    $dialog=[Windows.Forms.OpenFileDialog]::new()
    try {
        $dialog.Title=$Caption
        $dialog.Filter="Living World ($File)|$File"
        $dialog.DereferenceLinks=$false
        $dialog.CheckFileExists=$true
        if ($dialog.ShowDialog() -eq 'OK') { return $dialog.FileName }
        return ''
    } finally { $dialog.Dispose() }
}
function Confirm-LWStep([string]$Description) {
    if ($NonInteractive) { return $true }
    Add-Type -AssemblyName System.Windows.Forms
    return [Windows.Forms.MessageBox]::Show($Description,'Living World 1.6 testing','YesNo','Warning','Button2') -eq 'Yes'
}
function Get-LWPath([string]$Selected) {
    return [IO.Path]::GetFullPath($ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Selected))
}
function Get-LWStream([string]$File) {
    Assert-PlainPath $File
    return [IO.File]::Open($File,'Open','Read','None')
}
function Get-LWArchive([string]$File,$Package) {
    $stream=Get-LWStream $File
    try { return Get-ArchiveIdentity $stream $Package } finally { $stream.Dispose() }
}
function Get-LWCatalog([string]$File) {
    $stream=Get-LWStream $File
    try {
        $zip=[IO.Compression.ZipArchive]::new($stream,'Read',$true)
        $buf=[IO.MemoryStream]::new()
        $sha=[Security.Cryptography.SHA256]::Create()
        try {
            [long]$total=0
            if ($zip.Entries.Count -gt 100000) { throw 'Archive too large.' }
            foreach($entry in $zip.Entries) {
                $total+=$entry.Length
                if ($total -gt 1GB -or $entry.Length -gt 256MB) { throw 'Unexpected archive size.' }
                $bytes=[Text.Encoding]::UTF8.GetBytes($entry.FullName)
                $buf.Write($bytes,0,$bytes.Length)
                $buf.WriteByte(0)
                $inside=$entry.Open()
                try { $h=$sha.ComputeHash($inside) } finally { $inside.Dispose() }
                $buf.Write($h,0,$h.Length)
            }
            return Get-StreamDigest $buf
        } finally { $sha.Dispose(); $buf.Dispose(); $zip.Dispose() }
    } finally { $stream.Dispose() }
}
function Get-LWEdition([string]$Game) {
    $server=Join-Path $Game 'server.jar'
    $client=Join-Path $Game 'client.jar'
    foreach ($file in $server,$client) {
        if (![IO.File]::Exists($file)) { throw "This needs the matching server.jar and client.jar in the same folder." }
        Assert-PlainPath $file
    }
    $s=Get-FileDigest $server
    $c=Get-FileDigest $client
    $chosen=$null
    foreach ($pair in $combinations) {
        if ($s -eq $pair.sHash -and $c -eq $pair.cHash) { $chosen=$pair; break }
    }
    if (!$chosen) {
        # The launcher or an OS ZIP library can change compression metadata.
        # Pin every ordered name and content hash before permitting a variation.
        $s=Get-LWCatalog $server
        $c=Get-LWCatalog $client
        foreach ($pair in $combinations) {
            if (($s -eq $pair.sBase -and $c -eq $pair.cBase) -or ($s -eq $pair.sNew -and $c -eq $pair.cNew)) { $chosen=$pair; break }
        }
    }
    if (!$chosen) { throw 'Unsupported or mismatched server and client. Check the edition list in INSTALL.txt. Nothing was changed.' }
    $serverPkg=Get-Package (Join-Path $PSScriptRoot $chosen.sKey) $chosen.sKey
    $clientPkg=Get-Package (Join-Path $PSScriptRoot $chosen.cKey) $chosen.cKey
    $sId=Get-LWArchive $server $serverPkg
    $cId=Get-LWArchive $client $clientPkg
    if ($sId.Installed -ne $cId.Installed) { throw 'Only one component is upgraded. Restore the full matching pair.' }
    return [pscustomobject]@{ pair=$chosen; server=$serverPkg; client=$clientPkg; installed=$sId.Installed }
}
function Write-LWArchive([string]$Original,[string]$New,$Package) {
    $source=Get-LWStream $Original
    try { New-StagedCopy $source $New $Package } finally { $source.Dispose() }
    $check=Get-LWArchive $New $Package
    if (!$check.Installed) { throw 'Staged copy failed verification.' }
}
function Get-LWTree([string]$Folder,[string]$Destination='') {
    # Walking one directory at a time prevents following reparse points. Each
    # backup covers names, empty directories and all file bytes including saves.
    Assert-PlainPath $Folder
    $pending=[Collections.Generic.Queue[string]]::new()
    $pending.Enqueue($Folder)
    $catalog=[Text.StringBuilder]::new()
    $data=[Text.StringBuilder]::new()
    [long]$size=0;[int]$count=0
    while ($pending.Count) {
        $dir=$pending.Dequeue()
        [string[]]$files=[IO.Directory]::GetFileSystemEntries($dir)
        [Array]::Sort($files, [StringComparer]::Ordinal)
        foreach ($f in $files) {
            $attributes=[IO.File]::GetAttributes($f)
            if (($attributes -band [IO.FileAttributes]::ReparsePoint) -ne 0) { throw "Move this clone to a plain folder without links or junctions. Found $f" }
            $entry=$f.Substring($Folder.Length+1)
            $binary=$entry -ieq 'server.jar' -or $entry -ieq 'client.jar'
            if ($Destination -and !$binary) { $target=[IO.Path]::Combine($Destination,$entry) }
            if (($attributes -band [IO.FileAttributes]::Directory) -ne 0) {
                $pending.Enqueue($f)
                $row='D|'+$entry
                if ($Destination) { [void][IO.Directory]::CreateDirectory($target) }
            } else {
                $handle=[IO.File]::Open($f,'Open','Read','None')
                try { $h=Get-StreamDigest $handle; $size+=$handle.Length } finally { $handle.Dispose() }
                $count++
                $row='F|'+$entry+'|'+$h
                if ($Destination -and !$binary) { [IO.File]::Copy($f,$target,$false) }
            }
            [void]$catalog.AppendLine($row)
            if (!$binary) { [void]$data.AppendLine($row) }
        }
    }
    $full=Get-LWTextHash $catalog.ToString()
    $saves=Get-LWTextHash $data.ToString()
    return [pscustomobject]@{ all=$full; data=$saves; files=$count; size=$size }
}
function Get-LWTextHash([string]$Value) {
    $h=[Security.Cryptography.SHA256]::Create()
    try { return [BitConverter]::ToString($h.ComputeHash([Text.Encoding]::UTF8.GetBytes($Value))).Replace('-','') }
    finally { $h.Dispose() }
}
function Write-LWRecord([string]$File,$Record) {
    $stream=[IO.File]::Open($File,'CreateNew','Write','None')
    try {
        $bytes=[Text.Encoding]::UTF8.GetBytes(($Record|ConvertTo-Json -Depth 6))
        $stream.Write($bytes,0,$bytes.Length)
        $stream.Flush($true)
    } finally { $stream.Dispose() }
}
function Get-LWRecord([string]$File) {
    Assert-PlainPath $File
    if ([IO.Path]::GetFileName($File) -ine 'receipt.json' -or [IO.FileInfo]::new($File).Length -gt 64KB) { throw 'Invalid recovery receipt.' }
    $folder=[IO.Directory]::GetParent($File)
    $journal=$folder.Parent
    if (!$journal.Parent -or $folder.Name -cnotmatch '^\d{8}-\d{6}-[a-f0-9]{10}$' -or !$journal.Name.EndsWith('.LW16')) { throw 'Invalid backup folder.' }
    $record=[IO.File]::ReadAllText($File) | ConvertFrom-Json
    $worldRoot=[IO.Path]::Combine($journal.Parent.FullName,$journal.Name.Substring(0,$journal.Name.Length-5))
    if ([IO.Path]::GetFullPath($worldRoot) -ine $worldRoot -or [IO.Path]::GetDirectoryName($worldRoot) -ine $journal.Parent.FullName -or $record.home -ine $worldRoot -or $record.version -ne 16 -or $record.before -notmatch '^[a-f0-9]{64}$' -or $record.after -notmatch '^[a-f0-9]{64}$') { throw 'This backup belongs to another folder.' }
    return $record
}
function Get-LWOriginal([string]$Journal,[string]$worldRoot,$Edition) {
    if (![IO.Directory]::Exists($Journal)) { throw 'No matching backup. Use the exact original test folder and its untouched sibling backup.' }
    Assert-PlainPath $Journal
    foreach ($folder in ([IO.Directory]::GetDirectories($Journal)|Sort-Object -Descending)) {
        Assert-PlainPath $folder
        $file=Join-Path $folder 'receipt.json'
        if (![IO.File]::Exists($file)) { continue }
        $record=Get-LWRecord $file
        if ($record.action -ne 'Install' -or $record.home -ine $worldRoot -or ![IO.File]::Exists((Join-Path $folder 'complete.json'))) { continue }
        $cert=Join-Path $folder 'complete.json'
        Assert-PlainPath $cert
        $token=[IO.File]::ReadAllText($cert) | ConvertFrom-Json
        if (!$token.valid -or $token.receiptHash -ne (Get-FileDigest $file)) { throw 'Installation receipt changed.' }
        if ($record.sNew -ne $Edition.pair.sNew -or $record.cNew -ne $Edition.pair.cNew) { throw 'The backup has a different edition.' }
        $before=Join-Path $folder 'before'
        Assert-PlainPath $before
        $tree=Get-LWTree $before
        if ($tree.all -ne $record.before) { throw 'Full backup checksum mismatch. Restoration stopped.' }
        $was=Get-LWEdition $before
        if ($was.installed -or $was.pair.sKey -ne $record.sKey -or $was.pair.cKey -ne $record.cKey) { throw 'Backup software pair mismatch.' }
        return [pscustomobject]@{ folder=$before; tree=$tree }
    }
    throw 'No complete matching installation backup was found.'
}
function Invoke-LWRepair {
    $selected=$Receipt
    if (!$selected) { $selected=Select-LWPath 'receipt.json' 'Select receipt.json for an interrupted operation' }
    if (!$selected) { return }
    $file=Get-LWPath $selected
    $record=Get-LWRecord $file
    $folder=[IO.Path]::GetDirectoryName($file)
    $game=[string]$record.home
    $original=Join-Path $folder 'before'
    $marker=Join-Path $folder 'complete.json'
    if ([IO.File]::Exists($marker)) { throw 'This operation already finished. Use Restore.cmd for a completed install.' }
    if (![IO.Directory]::Exists($original)) {
        if ([IO.Directory]::Exists($game) -and (Get-LWTree $game).all -eq $record.before) { Write-Host 'The previous world is intact. No repair needed.';return }
        throw 'The interrupted backup is unavailable. Do not start the world.'
    }
    if ((Get-LWTree $original).all -ne $record.before) { throw 'Backup mismatch. Nothing was moved.' }
    $old=Get-LWEdition $original
    if ($old.installed -ne ($record.action -ne 'Install')) { throw 'Original edition mismatch.' }
    $occupied=[IO.Directory]::Exists($game)
    if ($occupied) {
        $present=Get-LWTree $game
        if ($present.all -ne $record.after) { throw 'The target changed after the interruption. Keep it closed and preserve the full backup.' }
    }
    if (!(Confirm-LWStep "Return to the exact state before the interrupted operation? The staged copy will be retained separately.$([Environment]::NewLine)$game")) { return }
    Assert-GameStopped
    if ($occupied) {
        $interrupted=Join-Path $folder 'interrupted'
        if ([IO.Directory]::Exists($interrupted)) { throw 'Existing recovery data found. No changes made.' }
        [IO.Directory]::Move($game,$interrupted)
    }
    [IO.Directory]::Move($original,$game)
    if ((Get-LWTree $game).all -ne $record.before) { throw 'Post-repair verification failed. Keep the world closed.' }
    Write-Host 'Recovered the previous world and application files.'
}

function Invoke-Patch16 {
    Write-Host 'Living World  /  Cognitive Bots 1.6 private testing'
    Write-Host 'Close the game. Use only a separate testing copy. Keep the sibling .LW16 folder private.'
    if ($Action -eq 'Recover') { Invoke-LWRepair; return }
    $selected=$ServerJar
    if (!$selected) { $selected=Select-LWPath 'server.jar' 'Select server.jar inside the disposable testing world' }
    if (!$selected) { return }
    $file=Get-LWPath $selected
    if ([IO.Path]::GetFileName($file) -ine 'server.jar') { throw 'Choose server.jar.' }
    Assert-PlainPath $file
    $game=[IO.Path]::GetDirectoryName($file)
    $base=[IO.Directory]::GetParent($game)
    if (!$base -or [IO.Path]::GetPathRoot($game) -eq $game) { throw 'Choose a separate game directory.' }
    if ($game -ieq (Join-Path $env:USERPROFILE '2009scape\singleplayer\game') -or $game -match '(?i)\\[^\\]+\.LW16(\\|$)') { throw 'This is a protected location. Choose your test world.' }
    $journal=$game+'.LW16'
    if (($PSScriptRoot+'\').StartsWith($game+'\',[StringComparison]::OrdinalIgnoreCase) -or ($PSScriptRoot+'\').StartsWith($journal+'\',[StringComparison]::OrdinalIgnoreCase)) { throw 'Extract the patch outside your world and its backup.' }
    Write-Host "Selected $game"
    if ($Action -ne 'Check') { Assert-GameStopped }
    $version=Get-LWEdition $game
    if ($version.installed) {
        Write-Host 'Cognitive Bots 1.6 and matching client already installed.'
        if ($Action -eq 'Install' -or $Action -eq 'Check') { return }
    } else {
        Write-Host ('Compatible '+$version.pair.label+'.')
        if ($Action -eq 'Check') { return }
        if ($Action -ne 'Install') { throw 'This copy has no matching 1.6 installation.' }
    }
    $reason=switch($Action) {
        'Install' { 'Patch BOTH client and server? Your entire closed world will be retained as a verified backup. Use only a disposable test copy.' }
        'RestoreWorld' { 'Revert all world data to the pre-install backup and keep the 1.6 client and server? Your current copy will be archived.' }
        'Restore' { 'Return to the pre-install software AND world data? All newer 1.6 saves and balances will stay in a separate archive.' }
    }
    if (!(Confirm-LWStep ($reason+[Environment]::NewLine+$game))) { Write-Host 'Cancelled.'; return }
    $original=Get-LWTree $game
    $source=$game
    $sourceTree=$original
    if ($version.installed) {
        $prior=Get-LWOriginal $journal $game $version
        $source=$prior.folder
        $sourceTree=$prior.tree
    }
    $drive=[IO.DriveInfo]::new([IO.Path]::GetPathRoot($game))
    if ($drive.AvailableFreeSpace -lt ($sourceTree.size+128MB)) { throw 'This operation needs space for another full world copy and 128 MB of additional space.' }
    [void][IO.Directory]::CreateDirectory($journal)
    Assert-PlainPath $journal
    $id=[DateTime]::UtcNow.ToString('yyyyMMdd-HHmmss-')+[Guid]::NewGuid().ToString('N').Substring(0,10)
    $folder=[IO.Path]::Combine($journal,$id)
    if ([IO.Directory]::Exists($folder)) { throw 'Backup name already exists.' }
    $stage=Join-Path $folder 'stage'
    $before=Join-Path $folder 'before'
    $receiptFile=Join-Path $folder 'receipt.json'
    [void][IO.Directory]::CreateDirectory($stage)
    Assert-PlainPath $stage
    Write-Host 'Checking all files and preparing the full copy...'
    $copy=Get-LWTree $source $stage
    if ($copy.all -ne $sourceTree.all) { throw 'Data changed while copying. Nothing was installed.' }
    if ($Action -eq 'Install') {
        Write-LWArchive $file (Join-Path $stage 'server.jar') $version.server
        Write-LWArchive (Join-Path $game 'client.jar') (Join-Path $stage 'client.jar') $version.client
    } else {
        $app=if ($Action -eq 'RestoreWorld') { $game } else { $source }
        foreach ($name in 'client.jar','server.jar') { [IO.File]::Copy((Join-Path $app $name),(Join-Path $stage $name),$false) }
    }
    $next=Get-LWTree $stage
    if ($next.files -ne $sourceTree.files -or $next.data -ne $sourceTree.data) { throw 'Staged save data failed verification.' }
    if ($Action -eq 'Restore' -and $next.all -ne $sourceTree.all) { throw 'Staged backup does not match.' }
    if ($Action -eq 'RestoreWorld') {
        foreach ($name in 'server.jar','client.jar') {
            if ((Get-FileDigest (Join-Path $stage $name)) -ne (Get-FileDigest (Join-Path $game $name))) { throw 'Unexpected software change.' }
        }
    }
    $record=[ordered]@{
        version=16; action=$Action; home=$game; before=$original.all; after=$next.all
        files=$original.files; previousData=$original.data; installedData=$next.data
        sKey=$version.pair.sKey; cKey=$version.pair.cKey; sNew=$version.pair.sNew; cNew=$version.pair.cNew
        createdUtc=[DateTime]::UtcNow.ToString('o')
    }
    Write-LWRecord $receiptFile $record
    Write-Host "Recovery receipt $receiptFile"
    Assert-GameStopped
    if ((Get-LWTree $game).all -ne $original.all) { throw 'The selected world changed. The previous copy is untouched.' }
    # Rename full directories only. The old software cannot see a new save.
    # Never recursively delete a game, receipt or retained work directory.
    [IO.Directory]::Move($game,$before)
    try {
        if ((Get-LWTree $before).all -ne $original.all) { throw 'Original world backup did not verify.' }
        [IO.Directory]::Move($stage,$game)
        if ((Get-LWTree $game).all -ne $next.all) { throw 'Final folder verification failed.' }
        Write-LWRecord (Join-Path $folder 'complete.json') @{valid=$true; receiptHash=(Get-FileDigest $receiptFile)}
    } catch {
        $cause=$_.Exception.Message
        try {
            if ([IO.Directory]::Exists($game)) { [IO.Directory]::Move($game,(Join-Path $folder 'failed')) }
            [IO.Directory]::Move($before,$game)
            if ((Get-LWTree $game).all -ne $original.all) { throw 'The previous folder did not verify.' }
        } catch { throw "Operation failed. Keep the game closed and use Recover.cmd with $receiptFile" }
        throw "The previous world was restored automatically. $cause"
    }
    Write-Host ('Verified '+$next.files+' files. Previous complete copy in '+$before)
    switch($Action) {
        'Install' { Write-Host 'Installed Cognitive Bots 1.6 and the matching client. Keep the sibling .LW16 folder for rollback.' }
        'RestoreWorld' { Write-Host 'Pre-install world data restored with 1.6 software retained.' }
        'Restore' { Write-Host 'Prior software and world restored. Newer data remains archived.' }
    }
}
try { Invoke-Patch16 } catch {
    Write-Host ('Stopped. '+$_.Exception.Message) -ForegroundColor Red
    if ($NonInteractive) { Write-Host $_.InvocationInfo.PositionMessage }
    exit 1
}
