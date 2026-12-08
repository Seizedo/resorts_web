$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if (Test-Path -LiteralPath '.env') { Write-Host 'Configuration exists; leaving credentials unchanged.'; exit 0 }
function New-Secret { $bytes = New-Object byte[] 24; $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create(); try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }; return [Convert]::ToBase64String($bytes).Replace('+','x').Replace('/','y').Replace('=','') }
$dbSecret = New-Secret
$rootSecret = New-Secret
$adminSecret = New-Secret
$config = @("DB_PASSWORD=$dbSecret", "DB_ROOT_PASSWORD=$rootSecret", 'APP_ADMIN_USER=admin', "APP_ADMIN_PASSWORD=$adminSecret")
[System.IO.File]::WriteAllLines((Join-Path $PSScriptRoot '.env'), $config)
[System.IO.File]::WriteAllLines((Join-Path $PSScriptRoot 'LOCAL-ACCESS.txt'), @('Resorts Web', 'URL: http://localhost:8088', 'Login: admin', "Password: $adminSecret", 'Credentials are local; do not commit this file or .env.'))
Write-Host 'Created .env and LOCAL-ACCESS.txt. Start with: docker compose up -d --build'

