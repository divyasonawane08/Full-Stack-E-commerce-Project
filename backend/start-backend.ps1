param()

$ErrorActionPreference = 'Stop'

$classpath = 'target\classes;target\lib\*'
$mainClass = 'com.ecommerce.backend.ECommerceBackendApplication'

if (-not (Test-Path (Join-Path $PSScriptRoot 'target\classes'))) {
    Write-Host "Compiled classes not found: $PSScriptRoot\target\classes"
    Write-Host "Compile the backend first, then run this script again."
    exit 1
}

if (-not $env:DB_USERNAME) {
    $env:DB_USERNAME = 'root'
}

if (-not $env:DB_PASSWORD) {
    $env:DB_PASSWORD = 'root'
}

Write-Host "Starting backend with DB_USERNAME=$($env:DB_USERNAME)"

$listener = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($listener) {
    Write-Host "Stopping existing process on port 8080 (PID $($listener.OwningProcess))"
    Stop-Process -Id $listener.OwningProcess -Force
}

& java -cp $classpath $mainClass