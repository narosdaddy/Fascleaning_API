# Guide de Démarrage - FastCleaning

## 🚀 Démarrage de l'application

### 1. Vérifier MySQL
```bash
# Vérifier que MySQL est démarré
mysql -u root -p

# Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS fastcleaning_db;
USE fastcleaning_db;
```

### 2. Vérifier la configuration
- Le fichier `application.properties` doit avoir :
  - `spring.jpa.hibernate.ddl-auto=update` ✅
  - `spring.datasource.password=password` ✅
  - `spring.sql.init.mode=never` ✅

### 3. Démarrer l'application Spring Boot
```bash
cd FASTCLEANING_PROJET
mvn spring-boot:run
```

### 4. Vérifier les logs
Regardez les logs pour voir :
- ✅ "Hibernate: create table..." (création des tables)
- ✅ "Started FastCleaningApplication" (application démarrée)
- ✅ Pas d'erreurs de connexion MySQL

### 5. Tester l'API
```bash
# Test de santé
curl http://localhost:8080/api/actuator/health

# Test de connexion
curl http://localhost:8080/api/collectes
```

## 🔧 Dépannage

### Problème : "Access denied for user 'root'"
**Solution :** Vérifiez le mot de passe MySQL dans `application.properties`

### Problème : "Database 'fastcleaning_db' doesn't exist"
**Solution :** Créez la base de données :
```sql
CREATE DATABASE fastcleaning_db;
```

### Problème : Tables vides après redémarrage
**Solution :** Vérifiez que `ddl-auto=update` et non `create-drop`

### Problème : Erreur de connexion
**Solution :** Vérifiez que MySQL est démarré sur le port 3306

## 📊 Vérification des données

### 1. Vérifier les utilisateurs
```sql
USE fastcleaning_db;
SELECT * FROM utilisateurs WHERE role = 'AGENT';
```

### 2. Vérifier les points de collecte
```sql
SELECT * FROM points_collecte WHERE actif = true;
```

### 3. Vérifier les collectes
```sql
SELECT 
    c.id,
    c.date_creation,
    c.statut,
    pc.nom as point_collecte,
    u.nom as agent
FROM collectes c
LEFT JOIN points_collecte pc ON c.point_collecte_id = pc.id
LEFT JOIN utilisateurs u ON c.agent_id = u.id
ORDER BY c.date_creation DESC;
```

## 🎯 Test de persistance

1. **Créer une collecte** via l'interface admin
2. **Vérifier en base** que la collecte existe
3. **Redémarrer l'application**
4. **Vérifier** que la collecte est toujours là

## 📝 Logs importants

Cherchez ces messages dans les logs :
- `✅ Collecte sauvegardée avec succès! ID: X`
- `Hibernate: insert into collectes`
- Pas d'erreurs `SQLException` ou `Connection refused` 