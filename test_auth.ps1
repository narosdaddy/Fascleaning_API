Write-Host "Testing FastCleaning Authentication..." -ForegroundColor Green
Write-Host ""

# Test 1: Check if backend is running
Write-Host "1. Testing if backend is running..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/test" -Method GET -TimeoutSec 5
    Write-Host "✅ Backend is running. Response: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Backend is not accessible: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# Test 2: Test login with admin credentials
Write-Host "2. Testing login with admin credentials..." -ForegroundColor Yellow
try {
    $body = @{
        username = "admin"
        password = "password"
    } | ConvertTo-Json

    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    Write-Host "✅ Login successful. Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        Write-Host "Response: $($_.Exception.Response.Content)" -ForegroundColor Red
    }
}

Write-Host ""

# Test 3: Test login with agent credentials
Write-Host "3. Testing login with agent credentials..." -ForegroundColor Yellow
try {
    $body = @{
        username = "agent1"
        password = "password"
    } | ConvertTo-Json

    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    Write-Host "✅ Login successful. Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        Write-Host "Response: $($_.Exception.Response.Content)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Test completed." -ForegroundColor Green 