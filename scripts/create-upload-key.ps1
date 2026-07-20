param(
  [Parameter(Mandatory=$true)][string]$KeystorePath,
  [Parameter(Mandatory=$true)][string]$DistinguishedName
)
$ErrorActionPreference = 'Stop'
if (Test-Path -LiteralPath $KeystorePath) { throw "Refusing to overwrite existing keystore: $KeystorePath" }
$parent = Split-Path -Parent $KeystorePath
if ($parent) { New-Item -ItemType Directory -Force -Path $parent | Out-Null }
& keytool -genkeypair -v -keystore $KeystorePath -alias ant-upload -keyalg RSA -keysize 4096 -validity 10000 -dname $DistinguishedName
if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
Write-Host "Keystore created. Back it up offline, enroll in Play App Signing, and create keystore.properties from the example."
