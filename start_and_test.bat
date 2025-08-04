@echo off
echo Starting FastCleaning Backend...
echo.

echo 1. Starting the backend...
start "FastCleaning Backend" cmd /k "mvn spring-boot:run"

echo 2. Waiting for backend to start...
timeout /t 30 /nobreak > nul

echo 3. Testing authentication...
echo.

echo Testing auth test endpoint...
curl -s http://localhost:8080/api/auth/test
echo.
echo.

echo Testing login with admin credentials...
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"password\"}"
echo.
echo.

echo Backend should now be running on http://localhost:8080
echo Frontend should be accessible on http://localhost:3000
echo.
echo You can now try to login with:
echo - Username: admin
echo - Password: password
echo.
pause 