$ErrorActionPreference = 'Stop'
$profiles = @('C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\magic test\mods','C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\yay  test pack\mods','C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\magic play test\mods')
$source = Join-Path $PSScriptRoot '..\build\libs\arcane_horizons_equipment_and_grimoires-5.6.148.jar'
$expectedNew = '8A39DB5F5405566C4BA044797054E4F231F9046D64AFDBAD87F4F98B4AA69A8F'
$expectedOld = '1B5C1F5928A0C411A4DA61DB29C4BFAFF021808EB519DF0EAF73E5F286F126C0'
if ((Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash -ne $expectedNew) { throw 'Build hash changed' }
$targets = foreach ($profile in $profiles) {
  $resolved = (Resolve-Path -LiteralPath $profile).Path
  if ($resolved -ne $profile) { throw 'Unexpected profile resolution' }
  $active = @(Get-ChildItem -LiteralPath $resolved -Filter 'arcane_horizons_equipment_and_grimoires-*.jar' -File)
  if ($active.Count -ne 1 -or $active[0].Name -ne 'arcane_horizons_equipment_and_grimoires-5.6.147.jar' -or (Get-FileHash -LiteralPath $active[0].FullName -Algorithm SHA256).Hash -ne $expectedOld) { throw "Unexpected active build: $profile" }
  $backupDir = Join-Path $resolved 'disabled_previous_versions'
  $backup = Join-Path $backupDir 'arcane_horizons_equipment_and_grimoires-5.6.147-before-5.6.148.jar.disabled'
  $stage = Join-Path $resolved '.arcane_horizons_5.6.148.jar.pending'
  $dest = Join-Path $resolved 'arcane_horizons_equipment_and_grimoires-5.6.148.jar'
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
  Write-Output "Verified 5.6.148 and 5.6.147 backup: $($target.Root)"
}







