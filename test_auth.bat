@echo off
echo Testing FastCleaning Authentication...
echo.

echo 1. Testing if backend is running...
curl -s http://localhost:8080/api/auth/test
echo.
echo.

echo 2. Testing login endpoint...
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"password\"}"
echo.
echo.

echo 3. Testing with different credentials...
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"agent1\",\"password\":\"password\"}"
echo.
echo.

pause 