[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][string]$Candidate,
    [string]$JavaHome='C:\Java\jdk-11'
)
$ErrorActionPreference='Stop'
$root=Split-Path -Parent $PSScriptRoot
$game=(Resolve-Path -LiteralPath $Candidate).Path
$jar=Join-Path $game 'client.jar'
$server=Join-Path $game 'server.jar'
$evidence=Join-Path $root 'evidence'
$classes=Join-Path $root 'checks'
$log=Join-Path $evidence 'candidate-render.log'
$java=Join-Path $JavaHome 'bin\java.exe'
$javac=Join-Path $JavaHome 'bin\javac.exe'
$cp="$jar;$server;$classes"
New-Item -ItemType Directory -Force -Path $classes,$evidence | Out-Null
Push-Location -LiteralPath $root
try {
    $sources=@('installer\V4AtlasBuild.java','tests\CandidateScenes.java','tests\CandidateMapSweep.java','tests\RunMapTests.java','tests\MapTest.java','tests\NativeCoverage.java','tests\MapAudit.java')
    & $javac -J-XX:ActiveProcessorCount=1 -J-XX:-UsePerfData -J-Xmx192m -encoding UTF-8 -cp $cp -d $classes @sources
    if($LASTEXITCODE -ne 0){throw "Candidate map fixture compilation failed with status $LASTEXITCODE"}
    @("Candidate client SHA256 "+(Get-FileHash -LiteralPath $jar).Hash
      "Candidate server SHA256 "+(Get-FileHash -LiteralPath $server).Hash) | Set-Content -LiteralPath $log -Encoding UTF8
    $results=& $java -XX:ActiveProcessorCount=1 -XX:-UsePerfData -Xmx192m '-Djava.awt.headless=true' -cp $cp CandidateMapSweep $game $evidence
    $status=$LASTEXITCODE
    $results | Add-Content -LiteralPath $log -Encoding UTF8
    $results
    if($status -ne 0){throw "Candidate map sweep failed with status $status"}
    $floors=Import-Csv (Join-Path $evidence 'candidate-floors.csv')
    $contacts=Import-Csv (Join-Path $evidence 'candidate-entrances.csv')
    $routes=Import-Csv (Join-Path $evidence 'candidate-route-replay.csv')
    $referenceFloors=Import-Csv (Join-Path $evidence 'floors.csv')
    $referenceActions=Import-Csv (Join-Path $evidence 'links.csv')
    $referenceLadders=Import-Csv (Join-Path $evidence 'server-ladders.csv')
    function Compare-MapInventory {
        param([string[]]$Prior,[string[]]$Observed)
        $tag=[StringComparer]::Ordinal
        [Array]::Sort($Prior,$tag)
        [Array]::Sort($Observed,$tag)
        return $Prior.Length -eq $Observed.Length -and [string]::Join(";", $Prior) -ceq [string]::Join(";", $Observed)
    }
    $sameFloors=Compare-MapInventory ($referenceFloors | ForEach-Object {"$($_.region),$($_.plane)"}) ($floors | ForEach-Object {"$($_.region),$($_.plane)"})
    $sameActions=Compare-MapInventory ($referenceActions | ForEach-Object {"$($_.x),$($_.z),$($_.plane),$($_.sceneryID),$($_.option)"}) ($contacts | ForEach-Object {"$($_.x),$($_.z),$($_.plane),$($_.id),$($_.action)"})
    $sameRoutes=Compare-MapInventory ($referenceLadders | ForEach-Object {"$($_.entry),$($_.sourceX),$($_.sourceZ),$($_.sourcePlane),$($_.destinationX),$($_.destinationZ),$($_.destinationPlane)"}) ($routes | ForEach-Object {"$($_.serverEntry),$($_.fromX),$($_.fromZ),$($_.fromPlane),$($_.toX),$($_.toZ),$($_.toPlane)"})
    $summary=[ordered]@{
       client=(Get-FileHash -LiteralPath $jar).Hash
       server=(Get-FileHash -LiteralPath $server).Hash
       regionPlanes=$floors.Count
       samplesWithProjection=@($floors | Where-Object projectedAtSample -eq 'true').Count
       planesWithLocalTerrain=@($floors | Where-Object {[int]$_.visibleLocalTiles -gt 0}).Count
       planesWithVisibleTerrainButNoSample=@($floors | Where-Object {[int]$_.visibleLocalTiles -gt 0 -and $_.projectedAtSample -eq 'false'}).Count
       matchesInventoryFloors=$sameFloors
       matchesInventoryActionLocations=$sameActions
       matchesInventoryServerRoutes=$sameRoutes
       floorResults=@($floors|Group-Object classification|Select-Object Name,Count)
       actionCoordinates=$contacts.Count
       actionProjectionCount=@($contacts | Where-Object projectedOnTerrain -eq 'true').Count
       actionV4MarkerCount=@($contacts | Where-Object markerAtCoordinate -eq 'true').Count
       actionResults=@($contacts | Group-Object displayEvidence | Select-Object Name,Count)
       explicitServerEntries=$routes.Count
       controlReplays=@($routes|Where-Object controls -eq 'passed').Count
       changesOfPlane=@($routes|Where-Object planeChange -eq 'true').Count
       distantTransitions=@($routes|Where-Object distant -eq 'true').Count
       sourceV4Markers=@($routes|Where-Object sourceV4Marker -eq 'true').Count
       landingTerrain=@($routes|Where-Object landingTerrain -eq 'true').Count
       bothEndpoints=@($routes|Where-Object {$_.sourceTerrain -eq 'true' -and $_.landingTerrain -eq 'true'}).Count
       sourceNoTileWithinTwo=@($routes|Where-Object sourceNearestRadius -eq '-1').Count
       landingNoTileWithinTwo=@($routes|Where-Object landingNearestRadius -eq '-1').Count
       serverTrips=0
    }
    $summary|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $evidence 'candidate-render.json') -Encoding UTF8
    if($summary.planesWithVisibleTerrainButNoSample -ne 0){throw 'Inspect failed terrain samples'}
    if(!$sameFloors -or !$sameActions -or !$sameRoutes){throw 'Inspect differences between candidate and prior inventory'}
} finally {
    Pop-Location
}
