# AgriSupply quick verification (read-only GET requests)
$base = "http://localhost:8081"
foreach ($path in @("/api/health", "/api/dashboard/summary", "/api/farmers",
                    "/api/fertilizers", "/api/fertilizers/low-stock", "/api/requests")) {
    try {
        $result = Invoke-RestMethod "$base$path" -TimeoutSec 5
        Write-Host "OK   $path -> $($result.message)"
        if ($path -eq "/api/dashboard/summary") { $result.data | Format-List }
    } catch {
        Write-Host "FAIL $path -> $($_.Exception.Message)"
    }
}
try {
    $page = Invoke-WebRequest "http://localhost:8000" -UseBasicParsing -TimeoutSec 5
    Write-Host "OK   frontend http://localhost:8000 -> $($page.StatusCode)"
} catch {
    Write-Host "FAIL frontend http://localhost:8000 -> $($_.Exception.Message)"
}
