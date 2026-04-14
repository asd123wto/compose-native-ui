$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$resourceRoot = Join-Path $repoRoot "nativeXIcons\src\desktopMain\resources\xicons"
$workRoot = Join-Path $repoRoot "build\tmp\xicons"

$packages = @(
    @{ id = "fluent"; package = "@sicons/fluent" },
    @{ id = "ionicons4"; package = "@sicons/ionicons4" },
    @{ id = "ionicons5"; package = "@sicons/ionicons5" },
    @{ id = "antd"; package = "@sicons/antd" },
    @{ id = "material"; package = "@sicons/material" },
    @{ id = "fa"; package = "@sicons/fa" },
    @{ id = "tabler"; package = "@sicons/tabler" },
    @{ id = "carbon"; package = "@sicons/carbon" }
)

New-Item -ItemType Directory -Force -Path $resourceRoot | Out-Null
New-Item -ItemType Directory -Force -Path $workRoot | Out-Null

foreach ($item in $packages) {
    $metadataUrl = "https://registry.npmjs.org/$($item.package)/latest"
    $metadata = Invoke-WebRequest -Uri $metadataUrl -UseBasicParsing |
        Select-Object -ExpandProperty Content |
        ConvertFrom-Json

    $version = $metadata.version
    $tarball = $metadata.dist.tarball
    $tarFile = Join-Path $workRoot "$($item.id)-$version.tgz"
    $extractDir = Join-Path $workRoot "$($item.id)-$version"
    $targetDir = Join-Path $resourceRoot $item.id

    if (-not (Test-Path $tarFile)) {
        Invoke-WebRequest -Uri $tarball -OutFile $tarFile -UseBasicParsing
    }

    if (Test-Path $extractDir) {
        Remove-Item -LiteralPath $extractDir -Recurse -Force
    }
    New-Item -ItemType Directory -Force -Path $extractDir | Out-Null
    tar -xf $tarFile -C $extractDir

    if (Test-Path $targetDir) {
        Remove-Item -LiteralPath $targetDir -Recurse -Force
    }
    New-Item -ItemType Directory -Force -Path $targetDir | Out-Null

    Get-ChildItem -Path (Join-Path $extractDir "package") -Filter *.svg |
        Sort-Object Name |
        Copy-Item -Destination $targetDir
}

$manifestPath = Join-Path $resourceRoot "manifest.tsv"
$manifestLines = New-Object System.Collections.Generic.List[string]
foreach ($packDir in Get-ChildItem -Path $resourceRoot -Directory | Sort-Object Name) {
    foreach ($file in Get-ChildItem -Path $packDir.FullName -Filter *.svg | Sort-Object Name) {
        $name = [System.IO.Path]::GetFileNameWithoutExtension($file.Name)
        $resourcePath = "xicons/$($packDir.Name)/$($file.Name)"
        $manifestLines.Add("$($packDir.Name)`t$name`t$resourcePath")
    }
}

Set-Content -Path $manifestPath -Value $manifestLines -Encoding utf8
Write-Output "Imported $($manifestLines.Count) xicons into $resourceRoot"
