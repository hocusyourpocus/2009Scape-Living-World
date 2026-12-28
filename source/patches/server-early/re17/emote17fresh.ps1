param([string]$Name='clean17',[switch]$NoCheats)
$ErrorActionPreference='Stop'
$sp=Join-Path $HOME '2009scape\singleplayer'
if($Name -notmatch '^clean17[a-zA-Z0-9]*$'){throw 'test folder name'}
$dir=Join-Path $PWD ('econ\'+$Name)
if(Test-Path -LiteralPath $dir){throw 'sandbox already exists'}
New-Item -ItemType Directory -Path "$dir\data","$dir\worldprops"|Out-Null
foreach($sub in 'cache','configs','botdata','ObjectParser.xml'){Copy-Item -LiteralPath "$sp\game\data\$sub" -Destination "$dir\data" -Recurse}
foreach($sub in 'players','playerstats','logs','serverstore','eco'){New-Item -ItemType Directory -Path "$dir\data\$sub"|Out-Null}
$conf=Get-Content "$sp\game\worldprops\default.conf" -Raw
if($NoCheats){$conf=$conf.Replace('i_want_to_cheat = true','i_want_to_cheat = false')}
[IO.File]::WriteAllText("$dir\worldprops\default.conf",$conf)
Copy-Item -LiteralPath 'full16/clean.jar' -Destination "$dir/server.jar"
if((Get-FileHash "$dir/server.jar").Hash -ne 'DB550017851C6B0C610F451C8CBCD7777B15E93033E3892F7C477A958D2428EB'){throw 'clean hash'}
Write-Host $Name 'fresh profile' (Get-ChildItem "$dir/data/players","$dir/data/eco" -File).Count 'saved game files'

