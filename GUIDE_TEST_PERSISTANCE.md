# Guide de Test - Persistance des Données

## 🎯 Objectif
Vérifier que les collectes créées via l'interface admin sont bien sauvegardées dans la base de données MySQL et persistent après redémarrage.

## 📋 Prérequis
1. MySQL installé et démarré
2. Base de données `fastcleaning_db` créée
3. Utilisateur `root` avec mot de passe `password`
4. Java 17+ installé
5. Maven installé

## 🚀 Étapes de Test

### 1. Préparation de la Base de Données

```sql
-- Se connecter à MySQL
mysql -u root -p

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS fastcleaning_db;

-- Vérifier que la base existe
SHOW DATABASES;
```

### 2. Démarrage de l'Application

```bash
# Dans le dossier FASTCLEANING_PROJET
cd FASTCLEANING_PROJET

# Démarrer l'application
mvn spring-boot:run
```

**Vérifications à faire :**
- ✅ L'application démarre sans erreur
- ✅ Les logs montrent "Hibernate: create table..." (première fois)
- ✅ Les logs montrent "Hibernate: select..." (connexion DB OK)
- ✅ L'application est accessible sur http://localhost:8080/api

### 3. Test de l'Interface Admin

1. **Démarrer l'interface admin :**
   ```bash
   cd FASTCLEANING_ADMIN
   npm install
   npm run dev
   ```

2. **Se connecter avec un compte ADMIN :**
   - Aller sur http://localhost:5173
   - Se connecter avec un compte admin

3. **Créer une nouvelle collecte :**
   - Aller dans "Collectes"
   - Cliquer sur "Nouvelle collecte"
   - Remplir le formulaire :
     - Point de collecte : sélectionner un point existant
     - Agent : sélectionner un agent existant
     - Date : aujourd'hui
     - Niveau avant collecte : 80
     - Statut : Planifiée
   - Cliquer sur "Sauvegarder"

### 4. Vérification de la Sauvegarde

#### A. Dans les Logs de l'Application
Chercher dans les logs Spring Boot :
```
=== DÉBUT CRÉATION COLLECTE (CONTROLLER) ===
=== DÉBUT CRÉATION COLLECTE ===
✅ Collecte sauvegardée avec succès! ID: [ID]
```

#### B. Dans la Base de Données
```sql
-- Se connecter à la base
mysql -u root -ppassword fastcleaning_db

-- Vérifier que la collecte a été créée
SELECT 
    c.id,
    c.date_creation,
    c.statut,
    pc.nom as point_collecte,
    u.nom as agent_nom
FROM collectes c
LEFT JOIN points_collecte pc ON c.point_collecte_id = pc.id
LEFT JOIN utilisateurs u ON c.agent_id = u.id
ORDER BY c.date_creation DESC
LIMIT 5;
```

#### C. Dans l'Interface Admin
- ✅ La collecte apparaît dans la liste
- ✅ Le message "Collecte créée avec succès !" s'affiche
- ✅ Les statistiques se mettent à jour

### 5. Test de Persistance

#### A. Redémarrage de l'Application
1. Arrêter l'application (Ctrl+C)
2. Redémarrer : `mvn spring-boot:run`
3. Vérifier que les logs montrent "Hibernate: select..." (pas de création de tables)

#### B. Vérification des Données
1. Se reconnecter à l'interface admin
2. Aller dans "Collectes"
3. ✅ La collecte créée précédemment est toujours là
4. ✅ Les données sont identiques

#### C. Vérification en Base
```sql
-- Vérifier que les données persistent
SELECT COUNT(*) as nb_collectes FROM collectes;
SELECT 
    c.id,
    c.date_creation,
    c.statut,
    pc.nom as point_collecte
FROM collectes c
LEFT JOIN points_collecte pc ON c.point_collecte_id = pc.id
ORDER BY c.date_creation DESC;
```

## 🔧 Dépannage

### Problème : "MySQL n'est pas installé"
```bash
# Installer MySQL (Windows)
# Télécharger depuis https://dev.mysql.com/downloads/mysql/

# Installer MySQL (Ubuntu/Debian)
sudo apt update
sudo apt install mysql-server

# Installer MySQL (macOS)
brew install mysql
```

### Problème : "Access denied for user 'root'"
```sql
-- Se connecter en tant qu'administrateur MySQL
mysql -u root -p

-- Créer/modifier l'utilisateur root
ALTER USER 'root'@'localhost' IDENTIFIED BY 'password';
FLUSH PRIVILEGES;
```

### Problème : "Database 'fastcleaning_db' doesn't exist"
```sql
CREATE DATABASE fastcleaning_db;
```

### Problème : "Port 8080 already in use"
```bash
# Trouver le processus qui utilise le port
netstat -ano | findstr :8080

# Tuer le processus
taskkill /PID [PID] /F
```

### Problème : "No agents found"
```sql
-- Vérifier qu'il y a des utilisateurs avec le rôle AGENT
SELECT id, username, nom, prenom, role 
FROM utilisateurs 
WHERE role = 'AGENT';

-- Si aucun agent, en créer un
INSERT INTO utilisateurs (username, password, nom, prenom, email, role) 
VALUES ('agent1', '$2a$10$...', 'Dupont', 'Jean', 'jean.dupont@example.com', 'AGENT');
```

## 📊 Résultats Attendus

### ✅ Succès
- Les collectes sont créées sans erreur
- Les données sont visibles dans l'interface admin
- Les données persistent après redémarrage
- Les logs montrent des messages de succès

### ❌ Échec
- Erreurs dans les logs
- Données qui disparaissent après redémarrage
- Messages d'erreur dans l'interface
- Impossible de créer des collectes

## 📞 Support

Si vous rencontrez des problèmes :
1. Vérifiez les logs de l'application Spring Boot
2. Vérifiez les logs de l'interface admin (Console du navigateur)
3. Vérifiez la connexion à la base de données
4. Consultez ce guide de dépannage 