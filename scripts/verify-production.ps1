$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath 'keystore.properties')) { throw 'keystore.properties is required for a signed production bundle.' }
$requiredValues = @('BACKEND_BASE_URL', 'PRIVACY_POLICY_URL', 'TERMS_URL', 'ACCOUNT_DELETION_URL', 'LEGAL_DOCUMENT_VERSION')
foreach ($name in $requiredValues) {
    $value = [Environment]::GetEnvironmentVariable($name)
    if ([string]::IsNullOrWhiteSpace($value)) { throw "$name must be set in the environment before a production build." }
    if ($value -match 'example\.(invalid|com)|unpublished') { throw "$name still contains a placeholder value." }
}
$signingValues = Get-Content -LiteralPath 'keystore.properties' | Where-Object { $_ -match '^(storeFile|storePassword|keyAlias|keyPassword)=' }
if ($signingValues.Count -ne 4) { throw 'keystore.properties must define storeFile, storePassword, keyAlias and keyPassword.' }
$gradleArguments = @(
    'clean', ':shared:allTests', ':app:testDebugUnitTest', ':app:lintRelease', ':app:bundleRelease', '--console=plain',
    "-PBACKEND_BASE_URL=$($env:BACKEND_BASE_URL)",
    "-PPRIVACY_POLICY_URL=$($env:PRIVACY_POLICY_URL)",
    "-PTERMS_URL=$($env:TERMS_URL)",
    "-PACCOUNT_DELETION_URL=$($env:ACCOUNT_DELETION_URL)",
    "-PLEGAL_DOCUMENT_VERSION=$($env:LEGAL_DOCUMENT_VERSION)"
)
if ($env:VERSION_CODE) { $gradleArguments += "-PVERSION_CODE=$($env:VERSION_CODE)" }
if ($env:VERSION_NAME) { $gradleArguments += "-PVERSION_NAME=$($env:VERSION_NAME)" }
& .\gradlew.bat @gradleArguments
if ($LASTEXITCODE -ne 0) { throw 'Production verification failed.' }
$bundle = Get-Item -LiteralPath 'app\build\outputs\bundle\release\app-release.aab'
& jarsigner -verify -strict -certs $bundle.FullName
if ($LASTEXITCODE -ne 0) { throw 'AAB signature verification failed.' }
$hash = (Get-FileHash -Algorithm SHA256 -LiteralPath $bundle.FullName).Hash
Write-Host "Signed bundle ready: $($bundle.FullName) ($($bundle.Length) bytes, SHA-256 $hash)"
