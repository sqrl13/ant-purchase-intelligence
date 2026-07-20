param(
    [switch]$SkipBackend
)

$ErrorActionPreference = 'Stop'

function Invoke-Checked {
    param([string]$FilePath, [string[]]$Arguments, [string]$FailureMessage)
    & $FilePath @Arguments
    if ($LASTEXITCODE -ne 0) { throw $FailureMessage }
}

$backendExample = Get-Content -LiteralPath 'backend\.env.example' -Raw
if ($backendExample -notmatch '(?m)^OPENAI_MODEL=gpt-5\.6$') {
    throw 'Hackathon backend template must default to OPENAI_MODEL=gpt-5.6.'
}

$forbiddenDemoBrands = 'Mercadona|Carrefour|Coca-Cola|Coca Cola|Hacendado'
$textFiles = @(
    Get-ChildItem -LiteralPath app, composeApp, backend, docs -Recurse -File -ErrorAction SilentlyContinue |
        Where-Object {
            $_.FullName -notmatch '\\(build|\.gradle|node_modules)\\' -and
            ($_.Extension -in '.kt', '.ts', '.md', '.env', '.example' -or $_.Name -eq '.env.example')
        }
) + @(Get-Item -LiteralPath README.md)
$brandMatches = $textFiles | Select-String -Pattern $forbiddenDemoBrands -CaseSensitive:$false
if ($brandMatches) {
    $locations = ($brandMatches | Select-Object -First 5 | ForEach-Object { "$($_.Path):$($_.LineNumber)" }) -join ', '
    throw "Third-party demo merchant or product names remain in submission source: $locations"
}

if ((git ls-files -- 'output/**' '.video_deps/**') -match '\S') {
    throw 'Generated or archived video artefacts must not be committed. Re-record the current APK flow and upload the final public video separately.'
}

if (-not $SkipBackend) {
    $pnpm = Get-Command pnpm.cmd -ErrorAction SilentlyContinue
    if ($null -eq $pnpm) { throw 'pnpm.cmd is required to validate backend/. Run with -SkipBackend only when the Android demo is the intended check.' }
    Push-Location backend
    try { Invoke-Checked $pnpm.Source @('run', 'check') 'Backend tests failed.' }
    finally { Pop-Location }
}

Invoke-Checked '.\gradlew.bat' @('--no-daemon', ':shared:allTests', ':app:testDebugUnitTest', ':app:lintDebug', ':app:assembleDebug', '--console=plain') 'Android hackathon validation failed.'

$apk = Get-Item -LiteralPath 'app\build\outputs\apk\debug\app-debug.apk'
$hash = (Get-FileHash -LiteralPath $apk.FullName -Algorithm SHA256).Hash
Write-Host "Hackathon APK ready: $($apk.FullName)"
Write-Host "Size: $($apk.Length) bytes"
Write-Host "SHA-256: $hash"
Write-Host 'Demo route: onboarding -> Scan -> Use prepared demo receipt -> review -> confirm -> discovery -> evidence -> prediction.'
Write-Host 'Static compliance: GPT-5.6 backend default, fictitious demo data and untracked generated-video policy passed.'
