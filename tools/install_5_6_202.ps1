$ErrorActionPreference = 'Stop'
$project = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$validation = Get-Content -LiteralPath (Join-Path $project 'build\tester-handoff-5.6.202\VALIDATION.json') -Raw | ConvertFrom-Json
$source = Join-Path $project 'build\libs\arcane_horizons_equipment_and_grimoires-5.6.202.jar'
$oldHash = '48CD00E8F790BDFE9F953FA889F645E42662F1F325B63C9B78DB5F1BBBCFCFA4'
$newHash = $validation.sha256
if ((Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash -ne $newHash) { throw 'New package hash mismatch' }
$profiles = @('magic test','yay  test pack','magic play test','magic play test 2','magic play test 3','magic play test 4')
$base = 'C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances'
$targets = foreach ($name in $profiles) {
    $root = Join-Path (Join-Path $base $name) 'mods'
    if ((Resolve-Path -LiteralPath $root).Path -ne $root) { throw 'Unexpected resolved target' }
    $old = Join-Path $root 'arcane_horizons_equipment_and_grimoires-5.6.201.jar'
    $active = @(Get-ChildItem -LiteralPath $root -Filter 'arcane_horizons_equipment_and_grimoires-*.jar' -File)
    if ($active.Count -ne 1 -or $active[0].FullName -ne $old -or (Get-FileHash -LiteralPath $old -Algorithm SHA256).Hash -ne $oldHash) { throw "Unexpected current build: $name" }
    $backupDir = Join-Path $root 'disabled_previous_versions'
    $backup = Join-Path $backupDir 'arcane_horizons_equipment_and_grimoires-5.6.201-before-5.6.202.jar.disabled'
    $stage = Join-Path $root '.arcane_horizons_5.6.202.jar.pending'
    $dest = Join-Path $root 'arcane_horizons_equipment_and_grimoires-5.6.202.jar'
    foreach ($path in @($backup,$stage,$dest)) { if (Test-Path -LiteralPath $path) { throw "Destination already exists: $path" } }
    [PSCustomObject]@{ Name=$name; Root=$root; Old=$old; BackupDir=$backupDir; Backup=$backup; Stage=$stage; Dest=$dest }
}
foreach ($t in $targets) {
    if (-not (Test-Path -LiteralPath $t.BackupDir)) { New-Item -ItemType Directory -Path $t.BackupDir | Out-Null }
    Copy-Item -LiteralPath $source -Destination $t.Stage
    if ((Get-FileHash -LiteralPath $t.Stage -Algorithm SHA256).Hash -ne $newHash) { throw 'Staged copy hash mismatch' }
}
foreach ($t in $targets) {
    Move-Item -LiteralPath $t.Old -Destination $t.Backup
    try { Move-Item -LiteralPath $t.Stage -Destination $t.Dest }
    catch { Copy-Item -LiteralPath $t.Backup -Destination $t.Old; throw }
    $active = @(Get-ChildItem -LiteralPath $t.Root -Filter 'arcane_horizons_equipment_and_grimoires-*.jar' -File)
    if ($active.Count -ne 1 -or $active[0].FullName -ne $t.Dest -or (Get-FileHash -LiteralPath $t.Dest -Algorithm SHA256).Hash -ne $newHash -or (Get-FileHash -LiteralPath $t.Backup -Algorithm SHA256).Hash -ne $oldHash) { throw 'Final install integrity failure' }
    Write-Output "Verified 5.6.202 and 5.6.201 backup: $($t.Name)"
}
