# 🐬 Configuration MySQL pour FASTCLEANING API

## 📋 Prérequis

- Windows 10/11
- Java 17 ou supérieur
- Maven 3.6 ou supérieur
- MySQL Server 8.0 ou supérieur

## 🚀 Installation de MySQL

### Option 1 : Installation via Installateur Windows

1. **Télécharger MySQL**
   - Allez sur : https://dev.mysql.com/downloads/installer/
   - Téléchargez "MySQL Installer for Windows"

2. **Installer MySQL**
   ```bash
   # Exécutez l'installateur téléchargé
   # Choisissez "Developer Default" ou "Server only"
   ```

3. **Configuration lors de l'installation**
   - **Port** : 3306 (par défaut)
   - **Mot de passe root** : `password` (ou votre choix)
   - **Configuration** : Development Computer

### Option 2 : Installation via Chocolatey (si installé)

```bash
choco install mysql
```

### Option 3 : Installation via Docker

```bash
# Créer un conteneur MySQL
docker run --name fastcleaning-mysql \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=fastcleaning \
  -p 3306:3306 \
  -d mysql:8.0
```

## 🗄️ Création de la base de données

### Méthode 1 : Via MySQL Workbench (Interface graphique)

1. **Ouvrir MySQL Workbench**
   - Lancez MySQL Workbench depuis le menu Démarrer
   - Connectez-vous avec l'utilisateur root et votre mot de passe

2. **Créer la base de données**
   ```sql
   CREATE DATABASE fastcleaning;
   USE fastcleaning;
   ```

### Méthode 2 : Via ligne de commande

```bash
# Ouvrir MySQL Command Line Client
mysql -u root -p

# Dans MySQL, taper :
CREATE DATABASE fastcleaning;
USE fastcleaning;

# Vérifier que la base existe :
SHOW DATABASES;

# Quitter MySQL :
EXIT;
```

### Méthode 3 : Via script SQL

```bash
# Créer un fichier create_db.sql
echo "CREATE DATABASE fastcleaning;" > create_db.sql

# Exécuter le script
mysql -u root -p < create_db.sql
```

## ⚙️ Configuration de l'API

### 1. Modifier les paramètres de connexion

Éditez le fichier `src/main/resources/application.properties` :

```properties
# Ajustez ces valeurs selon votre configuration
spring.datasource.url=jdbc:mysql://localhost:3306/fastcleaning?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe
```

### 2. Lancer l'API

```bash
# Méthode 1 : Via Maven
mvn spring-boot:run

# Méthode 2 : Via ligne de commande
java -jar target/fastcleaning-api-0.0.1-SNAPSHOT.jar

# Méthode 3 : Via IDE
# Lancez directement la classe FastCleaningApplication
```

## 🔧 Vérification de la connexion

### 1. Tester la connexion MySQL

```bash
# Se connecter à la base de données
mysql -u root -p fastcleaning

# Lister les tables (après le premier démarrage de l'API)
SHOW TABLES;

# Voir la structure d'une table
DESCRIBE utilisateurs;

# Quitter
EXIT;
```

### 2. Tester l'API

```bash
# Test de santé
curl http://localhost:8080/api/test/health

# Connexion avec un utilisateur de test
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

## 🛠️ Dépannage

### Problème de connexion

```bash
# Vérifier que MySQL est démarré
# Windows : Services → MySQL80 → Démarré

# Vérifier le port
netstat -an | findstr 3306

# Tester la connexion
mysql -u root -p -h localhost -P 3306
```

### Problème d'authentification

```bash
# Se connecter en tant que root
mysql -u root -p

# Créer un utilisateur dédié (optionnel)
CREATE USER 'fastcleaning'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON fastcleaning.* TO 'fastcleaning'@'localhost';
FLUSH PRIVILEGES;
```

### Problème de permissions

```bash
# Se connecter en tant que root
mysql -u root -p

# Donner les permissions
GRANT ALL PRIVILEGES ON fastcleaning.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

### Problème de timezone

```bash
# Dans MySQL, vérifier le timezone
SELECT @@global.time_zone, @@session.time_zone;

# Si nécessaire, définir le timezone
SET GLOBAL time_zone = '+00:00';
SET time_zone = '+00:00';
```

## 📊 Outils de gestion

### MySQL Workbench (Interface graphique)
- **Fonctionnalités** : Gestion des bases, requêtes, monitoring, modélisation
- **Inclus** avec l'installation MySQL

### phpMyAdmin (Alternative web)
- **Installation** : Via XAMPP ou WAMP
- **URL** : http://localhost/phpmyadmin
- **Configuration** :
  - Host: localhost
  - Port: 3306
  - Username: root
  - Password: votre_mot_de_passe

### DBeaver (Alternative gratuite)
- **Téléchargement** : https://dbeaver.io/
- **Configuration** :
  - Host: localhost
  - Port: 3306
  - Database: fastcleaning
  - Username: root
  - Password: votre_mot_de_passe

## 🔄 Migration depuis H2

Si vous aviez des données dans H2 et voulez les migrer :

```bash
# 1. Exporter les données H2
# 2. Convertir le format SQL si nécessaire
# 3. Importer dans MySQL
mysql -u root -p fastcleaning < data_export.sql
```

## 📝 Notes importantes

- **Sauvegarde** : Configurez des sauvegardes automatiques avec `mysqldump`
- **Performance** : Ajustez les paramètres MySQL selon vos besoins
- **Sécurité** : Changez le mot de passe root en production
- **Monitoring** : Utilisez MySQL Workbench ou d'autres outils pour surveiller les performances
- **Charset** : MySQL utilise UTF-8 par défaut, compatible avec les accents français

## 🔧 Commandes utiles MySQL

```sql
-- Voir toutes les bases de données
SHOW DATABASES;

-- Utiliser une base de données
USE fastcleaning;

-- Voir toutes les tables
SHOW TABLES;

-- Voir la structure d'une table
DESCRIBE utilisateurs;

-- Voir les données d'une table
SELECT * FROM utilisateurs LIMIT 10;

-- Voir les utilisateurs MySQL
SELECT User, Host FROM mysql.user;

-- Voir les permissions d'un utilisateur
SHOW GRANTS FOR 'root'@'localhost';
``` 