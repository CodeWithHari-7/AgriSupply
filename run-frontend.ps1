# AgriSupply frontend starter (http://localhost:8000)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
Write-Host "Serving frontend at http://localhost:8000 (Ctrl+C to stop)"
if (Get-Command py -ErrorAction SilentlyContinue) {
    py -m http.server 8000 --directory frontend
} else {
    python -m http.server 8000 --directory frontend
}
