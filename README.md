# EduBibliothèque — Back-end

API REST de l'application EduBibliothèque. Elle permet de créer et d'authentifier un utilisateur, puis de gérer les étudiants de la bibliothèque avec des routes CRUD sécurisées par JWT.

## Technologies

- Java 21
- Spring Boot 3.5.5
- Spring Web, Spring Data JPA et Spring Security
- MySQL et Docker Compose
- JWT (`jjwt`)
- Lombok et MapStruct
- JUnit 5, Mockito et H2 pour les tests
- JaCoCo pour la couverture de code

## Prérequis

- JDK 21
- Docker Desktop avec Docker Compose

Le Maven Wrapper est fourni avec le projet : il n'est donc pas nécessaire d'installer Maven séparément.

## Configuration

Créer un fichier `.env` à la racine du projet s'il n'existe pas, puis renseigner les variables suivantes :

```dotenv
DB_HOST=localhost
DB_PORT=3306
DB_NAME=etudiant_db
DB_USER=etudiant_db
DB_PASSWORD=mot_de_passe
JWT_SECRET=une-cle-secrete-d-au-moins-32-caracteres
JWT_EXPIRATION_MS=3600000
```

`JWT_SECRET` et `JWT_EXPIRATION_MS` sont facultatives en développement, car des valeurs par défaut sont définies dans `application.yml`. Une clé spécifique doit cependant être utilisée hors environnement local.

## Lancement

1. Démarrer Docker Desktop.
2. Depuis la racine du projet, lancer l'application :

```powershell
.\mvnw.cmd spring-boot:run
```

Spring Boot lance le conteneur MySQL décrit dans `compose.yaml`. L'API est ensuite accessible sur `http://localhost:8080`.

## API

### Routes publiques

| Méthode | Route | Description |
|---|---|---|
| `POST` | `/api/register` | Créer un utilisateur |
| `POST` | `/api/login` | S'authentifier et recevoir un token JWT |

Exemple d'inscription :

```json
{
  "firstName": "Sammy",
  "lastName": "Doo",
  "login": "sammy",
  "password": "password"
}
```

Exemple de connexion :

```json
{
  "login": "sammy",
  "password": "password"
}
```

Lorsque l'authentification réussit, `/api/login` renvoie le token JWT sous forme de texte.

### Routes étudiants protégées

| Méthode | Route | Description |
|---|---|---|
| `POST` | `/api/students` | Ajouter un étudiant |
| `GET` | `/api/students` | Consulter tous les étudiants |
| `GET` | `/api/students/{id}` | Consulter un étudiant |
| `PUT` | `/api/students/{id}` | Modifier un étudiant |
| `DELETE` | `/api/students/{id}` | Supprimer un étudiant |

Ces routes nécessitent le token obtenu à la connexion :

```http
Authorization: Bearer <token-jwt>
```

Corps attendu pour la création et la modification d'un étudiant :

```json
{
  "firstName": "Sammy",
  "lastName": "Doo",
  "email": "sammy@example.com",
  "birthDate": "2000-02-20"
}
```

La date doit respecter le format ISO `AAAA-MM-JJ` et être antérieure à la date actuelle.

## Architecture

Le projet suit une organisation en couches :

- `controller` : réception des requêtes et envoi des réponses HTTP ;
- `service` : règles métier, authentification et génération du JWT ;
- `repository` : accès aux données avec Spring Data JPA ;
- `dto` : objets échangés avec l'API ;
- `mapper` : conversion entre entités et DTO ;
- `configuration/security` : configuration Spring Security et filtre JWT.

Les entités ne sont pas exposées directement par les controllers.

## Tests et couverture

Exécuter tous les tests unitaires et d'intégration :

```powershell
.\mvnw.cmd clean test
```

Exécuter les tests, générer le rapport JaCoCo et vérifier le seuil minimal de 80 % :

```powershell
.\mvnw.cmd clean verify
```

Le rapport HTML est généré dans `target/site/jacoco/index.html`.

Les tests de services utilisent JUnit et Mockito. Les tests de controllers couvrent la chaîne HTTP jusqu'à une base H2 configurée en mode de compatibilité MySQL, ce qui permet de les exécuter sans dépendre du conteneur de développement.

