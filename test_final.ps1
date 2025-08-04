Write-Host "Test final d'authentification..." -ForegroundColor Green

try {
    $body = @{
        username = "admin"
        password = "password"
    } | ConvertTo-Json

    Write-Host "Envoi de la requête..." -ForegroundColor Yellow
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    
    Write-Host "✅ SUCCÈS! Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Réponse: $($response.Content)" -ForegroundColor Gray
    
    # Parser la réponse
    $json = $response.Content | ConvertFrom-Json
    if ($json.token) {
        Write-Host "✅ Token JWT reçu!" -ForegroundColor Green
    }
    if ($json.user) {
        Write-Host "✅ Utilisateur: $($json.user.username) (Role: $($json.user.role))" -ForegroundColor Green
    }
    
} catch {
    Write-Host "❌ ÉCHEC: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        Write-Host "Réponse: $($_.Exception.Response.Content)" -ForegroundColor Red
    }
}

Write-Host "Test terminé." -ForegroundColor Green 