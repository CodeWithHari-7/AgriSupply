# AgriSupply backend starter (http://localhost:8081)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$mysql = Get-Service MySQL84 -ErrorAction SilentlyContinue
if ($mysql -and $mysql.Status -ne "Running") {
    Write-Host "Starting MySQL84 service..."
    Start-Service MySQL84
}

if (-not $env:DB_PASSWORD) {
    $secure = Read-Host "Enter MySQL password (input hidden)" -AsSecureString
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
}

Set-Location "$PSScriptRoot\backend"
Write-Host "Starting AgriSupply backend on http://localhost:8081 ..."
.\mvnw.cmd spring-boot:run
