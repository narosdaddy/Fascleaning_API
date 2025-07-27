# FASTCLEANING API

API REST Spring Boot pour la gestion intelligente de la collecte des déchets.

## 🚀 Technologies utilisées

- **Spring Boot 3.2.0**
- **Spring Security** avec JWT
- **Spring Data JPA**
- **H2 Database** (en mémoire pour le développement)
- **Lombok**
- **Maven**

## 📋 Prérequis

- Java 17 ou supérieur
- Maven 3.6 ou supérieur

## 🛠️ Installation et démarrage

1. **Cloner le projet**
```bash
git clone <repository-url>
cd FASTCLEANING_PROJET
```

2. **Compiler le projet**
```bash
mvn clean install
```

3. **Lancer l'application**
```bash
mvn spring-boot:run
```

L'application sera accessible sur : `http://localhost:8080/api`

## 🗄️ Base de données

### MySQL
- **Configuration** : Voir `MYSQL_SETUP.md`
- **Base de données** : `fastcleaning`
- **Utilisateur** : `root`
- **Mot de passe** : `password`
- **Port** : `3306`

## 🔐 Authentification

### Inscription
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "nouveau_utilisateur",
  "password": "motdepasse123",
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@example.com",
  "telephone": "0123456789",
  "adresse": "123 Rue Example, Ville",
  "role": "CLIENT"
}
```

### Connexion
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "nouveau_utilisateur",
  "password": "motdepasse123"
}
```

### Utilisation du token JWT
```http
GET /api/utilisateurs
Authorization: Bearer <votre_token_jwt>
```

## 👥 Rôles et permissions

### ADMIN
- Accès complet à toutes les fonctionnalités
- Gestion des utilisateurs, points de collecte, tournées
- Consultation des statistiques

### AGENT
- Gestion des collectes et tournées
- Mise à jour des niveaux de remplissage
- Consultation des points de collecte

### CLIENT
- Consultation des points de collecte
- Création de réclamations
- Consultation de ses notifications

## 📊 Entités principales

### Utilisateur
- **Rôles** : ADMIN, AGENT, CLIENT
- **Champs** : id, username, password, nom, prenom, email, telephone, adresse, role, dateCreation, derniereConnexion, actif

### PointCollecte
- **Types de déchets** : ORDURES_MENAGERES, RECYCLAGE, VERRE, ORGANIQUE, DANGEREUX
- **Champs** : id, nom, adresse, latitude, longitude, description, typeDechet, capaciteMax, niveauRemplissage, dateCreation, derniereCollecte, actif

### Tournee
- **Statuts** : PLANIFIEE, EN_COURS, TERMINEE, ANNULEE
- **Champs** : id, nom, description, agent, pointsCollecte, datePlanification, dateDebut, dateFin, statut, dateCreation, actif

### Collecte
- **Statuts** : PLANIFIEE, EN_COURS, TERMINEE, ANNULEE, PROBLEME
- **Champs** : id, pointCollecte, agent, tournee, dateCollecte, quantiteCollectee, statut, observations, niveauAvantCollecte, niveauApresCollecte, dateCreation, actif

### Notification
- **Types** : COLLECTE_PLANIFIEE, COLLECTE_TERMINEE, PROBLEME_DETECTE, TOURNEE_ASSIGNEE, RAPPEL, SYSTEME
- **Statuts** : NON_LUE, LUE, ARCHIVEE

### Reclamation
- **Types** : POINT_COLLECTE_PLEIN, COLLECTE_RETARDEE, POINT_COLLECTE_ENDOMMAGE, ODEUR, AUTRE
- **Statuts** : OUVERTE, EN_COURS, RESOLUE, FERMEE
- **Priorités** : BASSE, MOYENNE, HAUTE, URGENTE

## 🔗 Endpoints principaux

### Authentification
- `POST /api/auth/login` - Connexion
- `POST /api/auth/register` - Inscription
- `GET /api/auth/test` - Test de l'API

### Utilisateurs
- `GET /api/utilisateurs` - Liste des utilisateurs (ADMIN)
- `GET /api/utilisateurs/{id}` - Détails d'un utilisateur
- `POST /api/utilisateurs` - Créer un utilisateur (ADMIN)
- `PUT /api/utilisateurs/{id}` - Modifier un utilisateur
- `DELETE /api/utilisateurs/{id}` - Supprimer un utilisateur (ADMIN)
- `GET /api/utilisateurs/agents` - Liste des agents
- `GET /api/utilisateurs/clients` - Liste des clients

### Points de collecte
- `GET /api/points-collecte` - Liste des points de collecte
- `GET /api/points-collecte/{id}` - Détails d'un point de collecte
- `GET /api/points-collecte/type/{typeDechet}` - Points par type de déchet
- `GET /api/points-collecte/proximite` - Points par proximité
- `POST /api/points-collecte` - Créer un point de collecte (ADMIN)
- `PUT /api/points-collecte/{id}` - Modifier un point de collecte (ADMIN)
- `DELETE /api/points-collecte/{id}` - Supprimer un point de collecte (ADMIN)
- `PATCH /api/points-collecte/{id}/niveau-remplissage` - Mettre à jour le niveau (ADMIN/AGENT)

## 🔧 Configuration

### Variables d'environnement
```properties
# Base de données
spring.datasource.url=jdbc:h2:mem:fastcleaningdb
spring.datasource.username=sa
spring.datasource.password=password

# JWT
jwt.secret=fastcleaningSecretKey2024ForJWTTokenGenerationAndValidation
jwt.expiration=86400000

# Serveur
server.port=8080
server.servlet.context-path=/api
```

## 📝 Données de test

L'application inclut des données de test automatiquement chargées :

### Utilisateurs de test
- **admin** / motdepasse - ADMIN
- **agent1** / motdepasse - AGENT
- **agent2** / motdepasse - AGENT
- **client1** / motdepasse - CLIENT
- **client2** / motdepasse - CLIENT

### Points de collecte de test
- Point Collecte Centre-Ville (ORDURES_MENAGERES)
- Point Recyclage Parc (RECYCLAGE)
- Point Verre Quartier Nord (VERRE)
- Point Organique Marché (ORGANIQUE)
- Point Dangereux Zone Industrielle (DANGEREUX)

## 🧪 Tests

```bash
# Exécuter tous les tests
mvn test

# Exécuter les tests avec couverture
mvn test jacoco:report
```

## 📚 Documentation API

Une fois l'application démarrée, vous pouvez accéder à :
- **H2 Console** : `http://localhost:8080/api/h2-console`
- **Logs de l'application** : Consultez la console pour les logs détaillés

## 🔒 Sécurité

- **JWT** pour l'authentification
- **Spring Security** pour l'autorisation
- **BCrypt** pour le hachage des mots de passe
- **CORS** configuré pour les requêtes cross-origin
- **Validation** des données d'entrée

## 🚀 Déploiement

### Production
Pour le déploiement en production, modifiez la configuration de la base de données dans `application.properties` :

```properties
# Exemple avec PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/fastcleaning
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### Docker
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/fastcleaning-api-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 🤝 Contribution

1. Fork le projet
2. Créez une branche pour votre fonctionnalité
3. Committez vos changements
4. Poussez vers la branche
5. Ouvrez une Pull Request

## 📄 Licence

Ce projet est sous licence MIT.

## 📞 Support

Pour toute question ou problème, veuillez ouvrir une issue sur le repository. 