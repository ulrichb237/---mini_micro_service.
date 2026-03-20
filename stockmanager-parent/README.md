# Stock Manager - Microservices

Un système de gestion de stock basé sur une architecture microservices avec Spring Boot.

## 🏗️ Architecture

```
┌─────────────┐     ┌───────────────┐     ┌─────────────────┐
│ API Gateway │────▶│  User Service │     │  Stock Service  │
│   (8080)    │     │    (8081)     │     │     (8082)       │
└─────────────┘     └───────────────┘     └─────────────────┘
       │                    │                      │
       └────────────────────┼──────────────────────┘
                            ▼
                   ┌─────────────────┐
                   │ Eureka Server   │
                   │    (8761)       │
                   └─────────────────┘
                            │
                   ┌─────────────────┐
                   │   PostgreSQL    │
                   │    (5432)       │
                   └─────────────────┘
```

## 🛠️ Technologies Utilisées

| Technologie | Version | Description |
|-------------|---------|-------------|
| **Java** | 17 | Langage de programmation principal |
| **Spring Boot** | 3.x | Framework Java pour les microservices |
| **Spring Cloud** | 2023.x | Microservices et découverte de services |
| **Spring Security** | 6.x | Sécurité et authentification JWT |
| **Spring Data JPA** | - | Accès aux données et ORM |
| **PostgreSQL** | 17 | Base de données relationnelle |
| **Docker** | - | Conteneurisation des services |
| **Docker Compose** | - | Orchestration des conteneurs |
| **Eureka Server** | - | Service Discovery |
| **API Gateway** | - | Point d'entrée unifié |
| **JWT** | 0.12.x | Authentification par tokens |
| **MapStruct** | - | Mapping d'objets |
| **OpenAPI/Swagger** | - | Documentation API |

## 📋 Services

### 1. API Gateway (Port 8080)
- Point d'entrée unique pour tous les clients
- Validation JWT des requêtes entrantes
- Routage vers les services backend
- **Fichier**: [`api-gateway/`](stockmanager-parent/api-gateway/)

### 2. User Service (Port 8081)
- Gestion des utilisateurs et authentification
- Génération et validation des tokens JWT
- Gestion des rôles et permissions
- **Fichier**: [`user-service/`](stockmanager-parent/user-service/)

### 3. Stock Service (Port 8082)
- Gestion des produits
- Gestion des fournisseurs
- Opérations CRUD et recherche
- **Fichier**: [`stock-service/`](stockmanager-parent/stock-service/)

### 4. Eureka Server (Port 8761)
- Découverte des services
- Enregistrement automatique des microservices
- **Fichier**: [`eureka-server/`](stockmanager-parent/eureka-server/)

## 🚀 Démarrage Rapide

### Prérequis

- Java 17+
- Maven 3.8+
- Docker et Docker Compose

### Lancement avec Docker Compose

1. **Configurer les variables d'environnement**
   ```bash
   cp .env.example .env
   # Modifier les valeurs dans .env
   ```

2. **Lancer les services**
   ```bash
   docker-compose up -d
   ```

3. **Vérifier les services**
   - Eureka Dashboard: http://localhost:8761
   - API Gateway: http://localhost:8080
   - Swagger UI (User Service): http://localhost:8081/swagger-ui.html
   - Swagger UI (Stock Service): http://localhost:8082/swagger-ui.html

### Lancement en Local (Sans Docker)

1. **Compiler le projet**
   ```bash
   cd stockmanager-parent
   ./mvnw clean install -DskipTests
   ```

2. **Lancer les services** (dans l'ordre)
   ```bash
   # Terminal 1 - Eureka Server
   cd eureka-server && ./mvnw spring-boot:run

   # Terminal 2 - User Service
   cd user-service && ./mvnw spring-boot:run

   # Terminal 3 - Stock Service
   cd stock-service && ./mvnw spring-boot:run

   # Terminal 4 - API Gateway
   cd api-gateway && ./mvnw spring-boot:run
   ```

## 🔐 Authentification

### Obtenir un Token JWT

**Requête:**
```bash
curl -X POST http://localhost:8081/api/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username": "dbuser", "password": "password"}'
```

**Réponse:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "dbuser",
  "roles": "[ROLE_USER]"
}
```

### Utiliser le Token

**Requête authentifiée:**
```bash
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer <VOTRE_TOKEN>"
```

## 📖 API Documentation

### User Service Endpoints

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| POST | `/api/authenticate` | Authentifier un utilisateur | ❌ |
| GET | `/api/users` | Lister les utilisateurs | ✅ ADMIN |
| GET | `/api/users/{id}` | Obtenir un utilisateur | ✅ ADMIN |
| POST | `/api/users` | Créer un utilisateur | ✅ ADMIN |
| PUT | `/api/users/{id}` | Modifier un utilisateur | ✅ ADMIN |
| DELETE | `/api/users/{id}` | Supprimer un utilisateur | ✅ ADMIN |

### Stock Service Endpoints

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/api/products` | Lister les produits | ✅ USER |
| GET | `/api/products/{id}` | Obtenir un produit | ✅ USER |
| POST | `/api/products` | Créer un produit | ✅ ADMIN |
| PUT | `/api/products/{id}` | Modifier un produit | ✅ ADMIN |
| DELETE | `/api/products/{id}` | Supprimer un produit | ✅ ADMIN |
| GET | `/api/products/low-stock/{threshold}` | Produits en rupture | ✅ USER |
| PUT | `/api/products/{id}/add-stock` | Ajouter du stock | ✅ ADMIN |
| PUT | `/api/products/{id}/remove-stock` | Retirer du stock | ✅ ADMIN |
| GET | `/api/suppliers` | Lister les fournisseurs | ✅ USER |
| POST | `/api/suppliers` | Créer un fournisseur | ✅ ADMIN |

## 🔧 Configuration

### Variables d'Environnement

| Variable | Description | Défaut |
|----------|-------------|--------|
| `JWT_SECRET` | Secret pour les tokens JWT | - |
| `JWT_EXPIRATION` | Expiration du token (ms) | 3600000 (1h) |
| `DB_PASSWORD` | Mot de passe PostgreSQL | - |
| `DB_NAME` | Nom de la base de données | stockmanager_db |
| `SWAGGER_ENABLED` | Activer Swagger | false |

### Profils Spring

- `dev` - Développement local
- `docker` - Exécution avec Docker

## 🧪 Tests

### Lancer les tests unitaires

```bash
# Tous les services
./mvnw test

# Service spécifique
cd user-service && ./mvnw test
cd stock-service && ./mvnw test
```

## 📁 Structure du Projet

```
stockmanager-parent/
├── .env.example              # Template des variables d'environnement
├── docker-compose.yml        # Orchestration Docker
├── pom.xml                   # Parent POM
├── README.md                 # Documentation
│
├── api-gateway/              # API Gateway Service
│   ├── src/main/java/
│   └── pom.xml
│
├── eureka-server/           # Eureka Server
│   ├── src/main/java/
│   └── pom.xml
│
├── stock-service/           # Stock Management Service
│   ├── src/main/java/
│   ├── src/test/java/
│   └── pom.xml
│
└── user-service/            # User Management Service
    ├── src/main/java/
    ├── src/test/java/
    └── pom.xml
```

## 🔒 Sécurité

### Caractéristiques de Sécurité

- ✅ Authentification JWT
- ✅ Autorisation basée sur les rôles (USER, ADMIN)
- ✅ Chiffrement des mots de passe (BCrypt)
- ✅ Validation des tokens à l'API Gateway
- ✅ Logging des événements de sécurité
- ✅ Protection contre les attaques courantes
- ✅ Configuration externalisée des secrets

### Meilleures Pratiques Implémentées

1. **Mots de passe**: BCrypt avec coût 12
2. **Tokens JWT**: Expiration courte (1h), secret sécurisé
3. **API Gateway**: Validation centralisée des tokens
4. **Rôles**: Contrôle d'accès granulaire
5. **Logging**: Traçabilité des événements de sécurité

## 🚢 Déploiement Production

### Checklist Sécurité

1. ⚠️ Modifier le `JWT_SECRET` par défaut
2. ⚠️ Configurer un mot de passe PostgreSQL fort
3. ⚠️ Désactiver Swagger (`SWAGGER_ENABLED=false`)
4. ⚠️ Activer HTTPS/TLS
5. ⚠️ Configurer un reverse proxy (Nginx)
6. ⚠️ Mettre en place un WAF
7. ⚠️ Configurer les logs centralisés
8. ⚠️ Mettre en place les sauvegardes


