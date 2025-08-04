Write-Host "🔍 Test détaillé de l'authentification FastCleaning" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""

# Test 1: Vérifier si le backend est accessible
Write-Host "1. Test de connectivité du backend..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/test" -Method GET -TimeoutSec 5
    Write-Host "✅ Backend accessible. Response: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Backend non accessible: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   Vérifiez que le backend est démarré sur le port 8080" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Test 2: Test avec des identifiants valides
Write-Host "2. Test d'authentification avec admin/password..." -ForegroundColor Yellow
try {
    $body = @{
        username = "admin"
        password = "password"
    } | ConvertTo-Json

    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    Write-Host "✅ Authentification réussie!" -ForegroundColor Green
    Write-Host "   Status Code: $($response.StatusCode)" -ForegroundColor Gray
    Write-Host "   Response: $($response.Content)" -ForegroundColor Gray
    
    # Parser la réponse JSON
    $jsonResponse = $response.Content | ConvertFrom-Json
    if ($jsonResponse.token) {
        Write-Host "   ✅ Token JWT reçu" -ForegroundColor Green
    }
    if ($jsonResponse.user) {
        Write-Host "   ✅ Données utilisateur reçues" -ForegroundColor Green
        Write-Host "   Utilisateur: $($jsonResponse.user.username) (Role: $($jsonResponse.user.role))" -ForegroundColor Gray
    }
} catch {
    Write-Host "❌ Échec de l'authentification: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "   Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        Write-Host "   Response: $($_.Exception.Response.Content)" -ForegroundColor Red
    }
}

Write-Host ""

# Test 3: Test avec des identifiants invalides
Write-Host "3. Test avec des identifiants invalides..." -ForegroundColor Yellow
try {
    $body = @{
        username = "admin"
        password = "wrongpassword"
    } | ConvertTo-Json

    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    Write-Host "⚠️  Authentification réussie avec mauvais mot de passe (problème!)" -ForegroundColor Yellow
} catch {
    Write-Host "✅ Authentification correctement refusée avec mauvais mot de passe" -ForegroundColor Green
    if ($_.Exception.Response) {
        Write-Host "   Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Gray
        Write-Host "   Response: $($_.Exception.Response.Content)" -ForegroundColor Gray
    }
}

Write-Host ""

# Test 4: Test avec un utilisateur inexistant
Write-Host "4. Test avec un utilisateur inexistant..." -ForegroundColor Yellow
try {
    $body = @{
        username = "nonexistent"
        password = "password"
    } | ConvertTo-Json

    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers @{"Content-Type"="application/json"} -Body $body -TimeoutSec 10
    Write-Host "⚠️  Authentification réussie avec utilisateur inexistant (problème!)" -ForegroundColor Yellow
} catch {
    Write-Host "✅ Authentification correctement refusée avec utilisateur inexistant" -ForegroundColor Green
    if ($_.Exception.Response) {
        Write-Host "   Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Gray
        Write-Host "   Response: $($_.Exception.Response.Content)" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "🎯 Résumé du test d'authentification" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "Si le test 2 a réussi, l'authentification fonctionne correctement." -ForegroundColor White
Write-Host "Vous pouvez maintenant vous connecter au frontend avec admin/password." -ForegroundColor White
Write-Host "" 