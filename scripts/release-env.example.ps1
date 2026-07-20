# Copy to an untracked file, replace every value, then run .\scripts\verify-production.ps1.
$env:BACKEND_BASE_URL = 'https://api.your-domain.example/'
$env:PRIVACY_POLICY_URL = 'https://api.your-domain.example/legal/privacy'
$env:TERMS_URL = 'https://api.your-domain.example/legal/terms'
$env:ACCOUNT_DELETION_URL = 'https://api.your-domain.example/legal/delete-account'
$env:LEGAL_DOCUMENT_VERSION = '2026-07-18'
$env:VERSION_CODE = '1'
$env:VERSION_NAME = '1.0.0'
