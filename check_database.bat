@echo off
echo ========================================
echo   VÉRIFICATION BASE DE DONNÉES
echo ========================================
echo.

echo 1. Test de connexion MySQL...
mysql -u root -ppassword -e "SELECT VERSION();" 2>nul
if %errorlevel% neq 0 (
    echo ❌ Impossible de se connecter à MySQL
    echo Vérifiez que MySQL est démarré
    pause
    exit /b 1
)
echo ✅ Connexion MySQL OK

echo.
echo 2. Vérification de la base de données...
mysql -u root -ppassword -e "USE fastcleaning_db; SHOW TABLES;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ Base de données 'fastcleaning_db' non trouvée
    echo Création de la base de données...
    mysql -u root -ppassword -e "CREATE DATABASE IF NOT EXISTS fastcleaning_db;"
    echo ✅ Base de données créée
) else (
    echo ✅ Base de données 'fastcleaning_db' trouvée
)

echo.
echo 3. Vérification des tables...
mysql -u root -ppassword fastcleaning_db -e "SHOW TABLES;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ Erreur lors de la vérification des tables
    pause
    exit /b 1
)

echo.
echo 4. Statistiques des données...
echo.
echo --- Utilisateurs ---
mysql -u root -ppassword fastcleaning_db -e "SELECT COUNT(*) as total, role, COUNT(*) as count FROM utilisateurs GROUP BY role;" 2>nul

echo.
echo --- Points de collecte ---
mysql -u root -ppassword fastcleaning_db -e "SELECT COUNT(*) as total FROM points_collecte;" 2>nul

echo.
echo --- Collectes ---
mysql -u root -ppassword fastcleaning_db -e "SELECT COUNT(*) as total FROM collectes;" 2>nul

echo.
echo --- Dernières collectes ---
mysql -u root -ppassword fastcleaning_db -e "SELECT c.id, c.date_creation, c.statut, pc.nom as point_collecte FROM collectes c LEFT JOIN points_collecte pc ON c.point_collecte_id = pc.id ORDER BY c.date_creation DESC LIMIT 5;" 2>nul

echo.
echo ========================================
echo   VÉRIFICATION TERMINÉE
echo ========================================
pause 