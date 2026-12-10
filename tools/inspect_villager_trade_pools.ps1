param(
    [string]$SourcesJar = 'C:\Users\YOUR_USERNAME\.gradle\caches\forge_gradle\minecraft_user_repo\net\minecraftforge\forge\1.20.1-47.4.10_mapped_official_1.20.1\forge-1.20.1-47.4.10_mapped_official_1.20.1-sources.jar'
)

# Read-only structural inspection of the exact local 1.20.1 source archive.
# Counts factory entries, not the random variants they can produce or modded
# factories added later by Forge's server-start events. Nothing is launched.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$tradeArchive = [System.IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $SourcesJar).Path)
try {
    $tradeReader = [System.IO.StreamReader]::new($tradeArchive.GetEntry('net/minecraft/world/entity/npc/VillagerTrades.java').Open())
    try { $tradeText = $tradeReader.ReadToEnd().Replace("`r", '') } finally { $tradeReader.Dispose() }
    $professionReports = @()
    foreach ($tradeLine in ($tradeText -split "`n")) {
        $professionMatch = [regex]::Match($tradeLine, '\.put\(VillagerProfession\.(\w+),')
        if (!$professionMatch.Success) { continue }
        $levelReports = @()
        foreach ($poolMatch in [regex]::Matches($tradeLine, '(\d+), new VillagerTrades\.ItemListing\[\]\{')) {
            $poolStart = $poolMatch.Index + $poolMatch.Length
            $poolDepth = 1
            $poolEnd = $poolStart
            while ($poolDepth -gt 0 -and $poolEnd -lt $tradeLine.Length) {
                if ($tradeLine[$poolEnd] -eq '{') { $poolDepth++ }
                elseif ($tradeLine[$poolEnd] -eq '}') { $poolDepth-- }
                $poolEnd++
            }
            if ($poolDepth -ne 0) { throw 'Unbalanced trade pool in source archive' }
            $poolBody = $tradeLine.Substring($poolStart, $poolEnd - $poolStart - 1)
            $factories = @([regex]::Matches($poolBody, 'new VillagerTrades\.(\w+)\(') | ForEach-Object { $_.Groups[1].Value })
            $levelReports += [pscustomobject]@{
                Level = [int]$poolMatch.Groups[1].Value
                Count = $factories.Count
                Factories = $factories
            }
        }
        if ($levelReports.Count -ne 5) { throw "Expected five pools for $($professionMatch.Groups[1].Value)" }
        $professionReports += [pscustomobject]@{
            Profession = $professionMatch.Groups[1].Value
            Counts = @($levelReports | ForEach-Object { $_.Count })
            Total = [int](($levelReports | Measure-Object -Property Count -Sum).Sum)
            Levels = $levelReports
        }
    }
    $librarianLine = ($tradeText -split "`n") | Where-Object { $_ -match '\.put\(VillagerProfession\.LIBRARIAN,' }
    [pscustomobject]@{
        Source = (Resolve-Path -LiteralPath $SourcesJar).Path
        Professions = $professionReports.Count
        LevelPools = [int](($professionReports | ForEach-Object { $_.Levels.Count } | Measure-Object -Sum).Sum)
        TotalFactories = [int](($professionReports | Measure-Object -Property Total -Sum).Sum)
        TierCounts = @($professionReports | Select-Object Profession, Counts, Total)
        LibrarianRegistration = $librarianLine.Trim()
        Note = 'Vanilla source arrays only. Forge/mod/runtime additions and generated enchantment variants are not included in these counts.'
    } | ConvertTo-Json -Depth 8
} finally { $tradeArchive.Dispose() }
