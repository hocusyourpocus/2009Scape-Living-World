$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if(Get-ChildItem Encounters -File -Recurse|Where-Object {$_.Extension -in '.jar','.class','.db','.conf','.exe'}){throw 'unwanted'}
Compress-Archive -LiteralPath Encounters -DestinationPath 2009Scape-Encounters-V9.zip -Force
Expand-Archive -LiteralPath 2009Scape-Encounters-V9.zip -DestinationPath Checked -Force
$src=@(Get-ChildItem Encounters -File -Recurse);if(@(Get-ChildItem Checked -File -Recurse).Count -ne $src.Count){throw 'count'}
foreach($f in $src){$rel=$f.FullName.Substring((Get-Location).Path.Length+1);if((Get-FileHash -LiteralPath $f.FullName).Hash -ne (Get-FileHash -LiteralPath "Checked\$rel").Hash){throw $rel}};Write-Host 'Verified archive files' $src.Count
if((Get-FileHash "$sp/game/server.jar").Hash -ne 'BA1EC23D1CB7EC8A78E6A2E70BAC0960AA1E393FBDE69E06CA6892D66E8332D2'){throw 'live changed'}
(Get-FileHash 2009Scape-Encounters-V9.zip).Hash
(Get-Item 2009Scape-Encounters-V9.zip).Length
