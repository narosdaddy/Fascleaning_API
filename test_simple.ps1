Write-Host "Test simple d'authentification..." -ForegroundColor Green

try {
    $body = @{
        username = "admin"
        password = "password"
    } | ConvertTo-Json

    Write-Host "Envoi de la requête d'authentification..." -ForegroundColor Yellow
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    
    Write-Host "✅ Succès! Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Réponse: $($response.Content)" -ForegroundColor Gray
    
} catch {
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        Write-Host "Réponse: $($_.Exception.Response.Content)" -ForegroundColor Red
    }
}

Write-Host "Test terminé." -ForegroundColor Green 