$ErrorActionPreference = 'Stop'

$source = Get-Item -LiteralPath 'app\build\outputs\apk\debug\app-debug.apk'
$outputDirectory = Join-Path $PSScriptRoot '..\artifacts\hackathon'
$outputDirectory = [System.IO.Path]::GetFullPath($outputDirectory)
New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null

$apk = Join-Path $outputDirectory 'ANT-hackathon-demo.apk'
Copy-Item -LiteralPath $source.FullName -Destination $apk -Force
$hash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash.ToLowerInvariant()
$checksum = Join-Path $outputDirectory 'SHA256SUMS.txt'
Set-Content -LiteralPath $checksum -Value "$hash  ANT-hackathon-demo.apk" -NoNewline

Write-Host "Hackathon distribution APK: $apk"
Write-Host "Checksum: $checksum"
Write-Host "SHA-256: $hash"
Write-Host 'Upload both files to a GitHub Release or another public download location. Do not commit production keys or personal data.'
