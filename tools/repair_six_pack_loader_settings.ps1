$ErrorActionPreference = 'Stop'
# CurseForge keeps profile settings in memory and overwrites edits during its mod scans.
if (@(Get-Process -Name CurseForge -ErrorAction SilentlyContinue).Count -gt 0) { throw 'Fully exit CurseForge before applying this repair. No settings changed.' }
$base = 'C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances'
$names = @('magic play test','magic play test 2','magic play test 3','magic play test 4','magic play test 5','magic play test 6')
$loaderSources = @{'47.4.10'='magic play test';'47.4.28'='magic play test 2';'47.4.0'='magic play test 5';'47.2.20'='magic play test 6'}
$loaders = @{}
foreach ($forge in $loaderSources.Keys) {
    $path = Join-Path (Join-Path $base $loaderSources[$forge]) 'minecraftinstance.json'
    $loader = (Get-Content -LiteralPath $path -Raw | ConvertFrom-Json).baseModLoader
    if ($loader.forgeVersion -ne $forge -or $loader.name -ne "forge-$forge") { throw 'Native loader template changed' }
    $loaders[$forge]=$loader
}
$targets = foreach ($name in $names) {
    $root=Join-Path $base $name
    if ((Resolve-Path -LiteralPath $root).Path -ne $root) { throw 'Unexpected target resolution' }
    $manifest=Get-Content -LiteralPath (Join-Path $root 'ARCANE_HORIZONS_TEST_PACK.json') -Raw | ConvertFrom-Json
    $path=Join-Path $root 'minecraftinstance.json'
    $backup=Join-Path $root 'arcane-horizons-pack-backups\release-5.6.196-profile-settings.json'
    $stage=Join-Path $root 'minecraftinstance.json.ah-settings-pending'
    if ((Test-Path -LiteralPath $backup) -or (Test-Path -LiteralPath $stage)) { throw 'Repair backup or staged file already exists; inspect before repeating' }
    [PSCustomObject]@{Name=$name;Path=$path;Backup=$backup;Stage=$stage;Forge=$manifest.forge;Memory=$(if($manifest.iron -eq '3.16.3'){10240}else{8192})}
}
foreach ($t in $targets) {
    if (@(Get-Process -Name CurseForge -ErrorAction SilentlyContinue).Count -gt 0) { throw 'CurseForge reopened; stopped before changing the next profile' }
    Copy-Item -LiteralPath $t.Path -Destination $t.Backup
    $d=Get-Content -LiteralPath $t.Path -Raw | ConvertFrom-Json
    $d.baseModLoader=$loaders[$t.Forge];$d.isMemoryOverride=$true;$d.allocatedMemory=$t.Memory;$d.cachedScans=@()
    $d | ConvertTo-Json -Depth 100 | Set-Content -LiteralPath $t.Stage -Encoding UTF8
    Move-Item -LiteralPath $t.Stage -Destination $t.Path -Force
    $check=Get-Content -LiteralPath $t.Path -Raw | ConvertFrom-Json
    if ($check.baseModLoader.forgeVersion -ne $t.Forge -or -not $check.isMemoryOverride -or $check.allocatedMemory -ne $t.Memory) { throw 'Profile setting verification failed' }
    Write-Output "Verified $($t.Name): Forge $($t.Forge), $($t.Memory) MB"
}
if (@(Get-Process -Name CurseForge -ErrorAction SilentlyContinue).Count -gt 0) { throw 'CurseForge reopened during repair; verify again before reporting success' }
