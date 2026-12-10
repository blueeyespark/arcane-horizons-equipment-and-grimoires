$ErrorActionPreference = 'Stop'
$profiles = @('C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\magic test\mods','C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\yay  test pack\mods','C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\magic play test\mods')
$source = Join-Path $PSScriptRoot '..\build\libs\arcane_horizons_equipment_and_grimoires-5.6.160.jar'
$expectedNew = '4FE2D623CB0AF2BE8697498C27BCECB892F28028F3D67B6B0912572CB21F97D4'
$expectedOld = 'A428F3E88582190774165690C06244B6EB67026E4FB8A563802D53038F4776B2'
if ((Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash -ne $expectedNew) { throw 'Build hash changed' }
$productionMinecraft = 'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
& python (Join-Path $PSScriptRoot 'verify_production_mixins.py') $source $productionMinecraft
if ($LASTEXITCODE -ne 0) { throw 'Packaged production Mixin targets failed verification; no profile jars changed' }
$targets = foreach ($profile in $profiles) {
  $resolved = (Resolve-Path -LiteralPath $profile).Path
  if ($resolved -ne $profile) { throw 'Unexpected profile resolution' }
  $active = @(Get-ChildItem -LiteralPath $resolved -Filter 'arcane_horizons_equipment_and_grimoires-*.jar' -File)
  if ($active.Count -ne 1 -or $active[0].Name -ne 'arcane_horizons_equipment_and_grimoires-5.6.159.jar' -or (Get-FileHash -LiteralPath $active[0].FullName -Algorithm SHA256).Hash -ne $expectedOld) { throw "Unexpected active build: $profile" }
  $backupDir = Join-Path $resolved 'disabled_previous_versions'
  $backup = Join-Path $backupDir 'arcane_horizons_equipment_and_grimoires-5.6.159-before-5.6.160.jar.disabled'
  $stage = Join-Path $resolved '.arcane_horizons_5.6.160.jar.pending'
  $dest = Join-Path $resolved 'arcane_horizons_equipment_and_grimoires-5.6.160.jar'
  foreach ($path in @($backup,$stage,$dest)) { if (Test-Path -LiteralPath $path) { throw "Destination exists: $path" } }
  if (-not (Test-Path -LiteralPath $backupDir -PathType Container)) { throw "Expected backup directory absent: $backupDir" }
  [PSCustomObject]@{Root=$resolved;Old=$active[0].FullName;Backup=$backup;Stage=$stage;Dest=$dest}
}
foreach ($target in $targets) {
  Copy-Item -LiteralPath $source -Destination $target.Stage
  if ((Get-FileHash -LiteralPath $target.Stage -Algorithm SHA256).Hash -ne $expectedNew) { throw 'Staged hash mismatch' }
}
foreach ($target in $targets) {
  Move-Item -LiteralPath $target.Old -Destination $target.Backup
  try { Move-Item -LiteralPath $target.Stage -Destination $target.Dest }
  catch { Copy-Item -LiteralPath $target.Backup -Destination $target.Old; throw }
  $active = @(Get-ChildItem -LiteralPath $target.Root -Filter 'arcane_horizons_equipment_and_grimoires-*.jar' -File)
  if ($active.Count -ne 1 -or $active[0].FullName -ne $target.Dest -or (Get-FileHash -LiteralPath $target.Dest -Algorithm SHA256).Hash -ne $expectedNew -or (Get-FileHash -LiteralPath $target.Backup -Algorithm SHA256).Hash -ne $expectedOld) { throw 'Install verification failed' }
  Write-Output "Verified 5.6.160 and 5.6.159 backup: $($target.Root)"
}







