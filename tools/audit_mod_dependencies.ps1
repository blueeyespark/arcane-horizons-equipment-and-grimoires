param(
    [Parameter(Mandatory = $true)]
    [string]$ModsDirectory
)

Add-Type -AssemblyName System.IO.Compression.FileSystem

$provided = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
$required = [System.Collections.Generic.List[object]]::new()
$scanErrors = [System.Collections.Generic.List[string]]::new()
$scanStats = @{ Nested = 0; Top = 0 }

function Read-ModArchive($archive, [string]$label, [int]$depth) {
        $entry = $archive.GetEntry('META-INF/mods.toml')
        if ($null -ne $entry) {
        $reader = [System.IO.StreamReader]::new($entry.Open())
        try { $text = $reader.ReadToEnd() } finally { $reader.Dispose() }

        [regex]::Matches($text, '(?ms)^\s*\[\[mods\]\][^\r\n]*\r?\n.*?(?=^\s*\[\[|\z)') | ForEach-Object {
            $id = [regex]::Match($_.Value, '(?m)^\s*modId\s*=\s*"([^"]+)"').Groups[1].Value
            if (-not [string]::IsNullOrWhiteSpace($id)) {
                [void]$provided.Add($id)
            }
        }

        $blocks = [regex]::Matches($text, '(?ms)^\s*\[\[dependencies\.[^\]]+\]\][^\r\n]*\r?\n.*?(?=^\s*\[\[|\z)')
        foreach ($dependencyBlock in $blocks) {
            $block = $dependencyBlock.Value
            $id = [regex]::Match($block, '(?m)^\s*modId\s*=\s*"([^"]+)"').Groups[1].Value
            $mandatory = [regex]::Match($block, '(?m)^\s*mandatory\s*=\s*(true|false)').Groups[1].Value
            if ($mandatory -eq 'true' -and $id -notin @('minecraft', 'forge')) {
                $required.Add([pscustomobject]@{ Jar = $label; Dependency = $id })
            }
        }
        }
        # Only declared Forge Jar-in-Jar dependencies count, not arbitrary embedded jars.
        $metadata = $archive.GetEntry('META-INF/jarjar/metadata.json')
        if ($null -eq $metadata) { return }
        if ($depth -ge 8) { $scanErrors.Add("Nested dependency depth exceeded: $label"); return }
        $reader = [System.IO.StreamReader]::new($metadata.Open())
        try { $manifest = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
        foreach ($nested in $manifest.jars) {
            $path = [string]$nested.path
            $embedded = $archive.GetEntry($path)
            if ($null -eq $embedded -or $embedded.Length -gt 134217728) { $scanErrors.Add("Missing/oversized declared jar: $label -> $path"); continue }
            $memory = [System.IO.MemoryStream]::new()
            $stream = $embedded.Open()
            try { $stream.CopyTo($memory) } finally { $stream.Dispose() }
            $memory.Position = 0
            try {
                $inner = [System.IO.Compression.ZipArchive]::new($memory, [System.IO.Compression.ZipArchiveMode]::Read, $true)
                try { $scanStats.Nested++; Read-ModArchive $inner "$label -> $path" ($depth + 1) } finally { $inner.Dispose() }
            } finally { $memory.Dispose() }
        }
}

Get-ChildItem -LiteralPath $ModsDirectory -File -Filter '*.jar' | ForEach-Object {
    $jar = $_
    $archive = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
    try {
        $scanStats.Top++
        Read-ModArchive $archive $jar.Name 0
    } catch {
        $scanErrors.Add("$($jar.Name): $($_.Exception.Message)")
    } finally {
        $archive.Dispose()
    }
}

$missing = $required | Where-Object { -not $provided.Contains($_.Dependency) } | Sort-Object Dependency, Jar -Unique
Write-Output "Scanned $($scanStats.Top) top-level jars and $($scanStats.Nested) declared nested jars; $($provided.Count) supplied mod IDs; $($required.Count) mandatory declarations. ID presence only, not version/load/gameplay certification."
if ($scanErrors.Count -gt 0) { $scanErrors | Write-Output; exit 2 }
if ($missing) {
    $missing | Format-Table -AutoSize
    exit 1
}

Write-Output "Dependency audit passed: $($provided.Count) mod IDs supplied; $($required.Count) mandatory dependency declarations satisfied."
