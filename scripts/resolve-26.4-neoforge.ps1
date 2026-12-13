param([switch]$Refresh)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$files = @(Get-ChildItem (Join-Path $root 'targets') -Directory | Where-Object { $_.Name -match '^neoforge-26\.4\.x(-client)?$' } | ForEach-Object { Join-Path $_.FullName 'gradle.properties' })
if ($files.Count -eq 0) { throw 'No NeoForge 26.4 targets found.' }
$versions = @($files | ForEach-Object { $m = [regex]::Match([IO.File]::ReadAllText($_), '(?m)^neo_version=([^\r\n]+)'); if (-not $m.Success) { throw "Missing neo_version in $_" }; $m.Groups[1].Value.Trim() })
$pinned = @($versions | Where-Object { $_ -match '^26\.4\.0\.\d+(?:-beta)?$' } | Select-Object -Unique)
if (-not $Refresh -and $pinned.Count -gt 1) { throw 'NeoForge 26.4 targets have different pinned versions. Run Resolve-26.4-NeoForge.bat -Refresh to align them.' }
if (-not $Refresh -and $pinned.Count -eq 1) {
    $selected = $pinned[0]
} else {
    Write-Host 'Checking the official NeoForge Maven for a published Minecraft 26.4 release/beta...' -ForegroundColor Cyan
    try {
        [xml]$metadata = (Invoke-WebRequest -UseBasicParsing -Uri 'https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml' -TimeoutSec 30).Content
    } catch { throw "Cannot retrieve NeoForge Maven metadata. No dependency was changed. $($_.Exception.Message)" }
    $available = @($metadata.metadata.versioning.versions.version | ForEach-Object { [string]$_ } | Where-Object { $_ -match '^26\.4\.0\.\d+(?:-beta)?$' })
    if ($available.Count -eq 0) { throw 'No final-Minecraft 26.4 NeoForge release/beta published yet. Do not substitute 26.3 or snapshot artifacts. Retry after publication.' }
    $selected = $available | Sort-Object @{Expression={ [int]([regex]::Match($_,'^26\.4\.0\.(\d+)').Groups[1].Value) };Descending=$true}, @{Expression={ if ($_ -match '-beta$') { 0 } else { 1 } };Descending=$true} | Select-Object -First 1
}
foreach ($file in $files) {
    $text = [IO.File]::ReadAllText($file)
    $updated = [regex]::Replace($text, '(?m)^neo_version=[^\r\n]+', "neo_version=$selected")
    if ($updated -ne $text) { [IO.File]::WriteAllText($file, $updated, (New-Object System.Text.UTF8Encoding($false))) }
}
Write-Host "NeoForge 26.4 dependency: $selected" -ForegroundColor Green
