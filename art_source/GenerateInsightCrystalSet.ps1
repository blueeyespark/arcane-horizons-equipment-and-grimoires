Add-Type -AssemblyName System.Drawing

$root = Join-Path $PSScriptRoot '..\src\main\resources\assets\school_equipment_complements\textures\item'
$source = Join-Path $root 'arcane_insight_crystal.png'
$archive = Join-Path $PSScriptRoot 'texture_history\5.21-crystal-family-before'
New-Item -ItemType Directory -Path $archive -Force | Out-Null

$sets = [ordered]@{
  refined      = @('#111827','#164E63','#0891B2','#67E8F9','#ECFEFF')
  prismatic    = @('#24113A','#6D28D9','#DB2777','#22D3EE','#FFF7C2')
  ascendant    = @('#23133F','#5B21B6','#A855F7','#E879F9','#FFF1FF')
  astral       = @('#10173D','#312E81','#6366F1','#A5B4FC','#F5F3FF')
  celestial    = @('#102A43','#0369A1','#06B6D4','#BAE6FD','#FFFFFF')
  exalted      = @('#3B2106','#B45309','#F59E0B','#FDE68A','#FFFDF2')
  imperial     = @('#2E1065','#7E22CE','#C026D3','#F0ABFC','#FFF7ED')
  mythic       = @('#3F0A24','#9D174D','#E11D48','#FDA4AF','#FFF1F2')
  sovereign    = @('#172554','#1D4ED8','#7C3AED','#C4B5FD','#FFF7D6')
  transcendent = @('#052E2B','#0F766E','#14B8A6','#99F6E4','#FFFFFF')
  empyrean     = @('#3B1606','#C2410C','#F97316','#FDE047','#FFFFFF')
}

function Color([string]$hex) {
  return [System.Drawing.ColorTranslator]::FromHtml($hex)
}

function Put([System.Drawing.Bitmap]$image, [int]$x, [int]$y, [System.Drawing.Color]$color) {
  if ($x -ge 0 -and $x -lt $image.Width -and $y -ge 0 -and $y -lt $image.Height) {
    $image.SetPixel($x, $y, $color)
  }
}

function Add-Motif([System.Drawing.Bitmap]$image, [string]$name, [System.Drawing.Color[]]$palette) {
  $bright = $palette[4]; $mid = $palette[3]; $dark = $palette[1]
  switch ($name) {
    'refined' { Put $image 6 16 $mid; Put $image 25 16 $mid }
    'prismatic' { Put $image 6 14 (Color '#F472B6'); Put $image 25 17 (Color '#FDE047'); Put $image 15 1 (Color '#67E8F9') }
    'ascendant' { Put $image 5 16 $mid; Put $image 26 16 $mid; Put $image 6 15 $dark; Put $image 25 15 $dark }
    'astral' { Put $image 4 12 $bright; Put $image 27 20 $mid; Put $image 23 6 $mid }
    'celestial' { Put $image 15 0 $bright; Put $image 5 11 $mid; Put $image 26 11 $mid; Put $image 8 25 $dark; Put $image 23 25 $dark }
    'exalted' { Put $image 5 16 $bright; Put $image 26 16 $bright; Put $image 15 1 $bright; Put $image 15 30 $mid }
    'imperial' { Put $image 4 15 $mid; Put $image 27 15 $mid; Put $image 6 12 $dark; Put $image 25 12 $dark; Put $image 15 0 $bright }
    'mythic' { Put $image 4 13 $mid; Put $image 27 13 $mid; Put $image 4 19 $dark; Put $image 27 19 $dark; Put $image 15 0 $bright; Put $image 15 31 $mid }
    'sovereign' { Put $image 3 15 $bright; Put $image 28 15 $bright; Put $image 5 11 $mid; Put $image 26 11 $mid; Put $image 5 21 $dark; Put $image 26 21 $dark }
    'transcendent' { Put $image 3 12 $mid; Put $image 28 12 $mid; Put $image 3 20 $mid; Put $image 28 20 $mid; Put $image 15 0 $bright; Put $image 15 31 $bright }
    'empyrean' { Put $image 2 16 $bright; Put $image 29 16 $bright; Put $image 4 10 $mid; Put $image 27 10 $mid; Put $image 4 22 $mid; Put $image 27 22 $mid; Put $image 15 0 $bright; Put $image 15 31 $bright }
  }
}

$base = [System.Drawing.Bitmap]::FromFile($source)
foreach ($entry in $sets.GetEnumerator()) {
  $name = $entry.Key
  $target = Join-Path $root ($name + '_insight_crystal.png')
  if (Test-Path -LiteralPath $target) { Copy-Item -LiteralPath $target -Destination $archive -Force }
  $palette = @($entry.Value | ForEach-Object { Color $_ })
  $image = New-Object System.Drawing.Bitmap($base.Width, $base.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
  for ($y = 0; $y -lt $base.Height; $y++) {
    for ($x = 0; $x -lt $base.Width; $x++) {
      $pixel = $base.GetPixel($x, $y)
      if ($pixel.A -eq 0) { continue }
      $luma = (0.2126 * $pixel.R) + (0.7152 * $pixel.G) + (0.0722 * $pixel.B)
      $index = if ($luma -lt 38) { 0 } elseif ($luma -lt 78) { 1 } elseif ($luma -lt 132) { 2 } elseif ($luma -lt 205) { 3 } else { 4 }
      $chosen = $palette[$index]
      $image.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($pixel.A, $chosen.R, $chosen.G, $chosen.B))
    }
  }
  Add-Motif $image $name $palette
  $image.Save($target, [System.Drawing.Imaging.ImageFormat]::Png)
  $image.Dispose()
}
$base.Dispose()
