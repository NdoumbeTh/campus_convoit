# Campus Covoit' 🚗

API REST de covoiturage étudiant — EPF Africa, Master 1 Web JEE 2026

---

## Prérequis

- Java 17+
- Maven 3.8+

---

## Lancer le projet

```bash
git clone <url-du-repo>
cd campus-covoit
mvn spring-boot:run
```

L'application démarre sur **http://localhost:8080**

---

## Comptes de test (créés automatiquement au démarrage)

| Username | Mot de passe | Rôle      |
|----------|--------------|-----------|
| admin    | admin123     | ADMIN     |
| awa      | awa123       | ETUDIANT  |
| cheikh   | cheikh123    | ETUDIANT  |
| modou    | modou123     | ETUDIANT  |

---

## URLs utiles

| Interface      | URL                                      |
|----------------|------------------------------------------|
| Swagger UI     | http://localhost:8080/swagger-ui.html    |
| OpenAPI JSON   | http://localhost:8080/api-docs           |
| H2 Console     | http://localhost:8080/h2-console         |

**H2 Console** — paramètres de connexion :
- JDBC URL : `jdbc:h2:mem:covoit`
- Username : `sa`
- Password : *(vide)*

---

## Tester l'API

### Option 1 — Swagger UI
1. Ouvrir http://localhost:8080/swagger-ui.html
2. Faire `POST /auth/login` avec `awa / awa123`
3. Copier le token, cliquer **Authorize** en haut à droite
4. Tester tous les endpoints

### Option 2 — Fichier covoit.http (VS Code REST Client)
1. Installer l'extension **REST Client** dans VS Code
2. Ouvrir `covoit.http`
3. Faire les logins dans l'ordre, copier les tokens dans les variables `@tokenAwa`, etc.
4. Exécuter les requêtes une par une

---

## Endpoints de l'API

### Authentification
| Méthode | Route         | Accès   | Description                  |
|---------|---------------|---------|------------------------------|
| POST    | /auth/register | Public | Créer un compte → 201        |
| POST    | /auth/login    | Public | Connexion, retourne JWT → 200|
| GET     | /auth/moi      | JWT    | Profil courant → 200         |

### Trajets
| Méthode | Route                        | Accès       | Description             |
|---------|------------------------------|-------------|-------------------------|
| GET     | /api/trajets                 | Public      | Recherche avec filtres  |
| GET     | /api/trajets/{id}            | Public      | Détail d'un trajet      |
| POST    | /api/trajets                 | ETUDIANT    | Proposer un trajet      |
| PUT     | /api/trajets/{id}            | Conducteur  | Modifier son trajet     |
| DELETE  | /api/trajets/{id}            | Conducteur/ADMIN | Annuler un trajet  |
| GET     | /api/trajets/{id}/reservations | Conducteur | Voir ses passagers    |

### Réservations
| Méthode | Route                          | Accès          | Description          |
|---------|--------------------------------|----------------|----------------------|
| POST    | /api/trajets/{id}/reservations | ETUDIANT       | Réserver des places  |
| GET     | /api/mes-reservations          | ETUDIANT       | Mes réservations     |
| DELETE  | /api/reservations/{id}         | Passager/ADMIN | Annuler              |

### Administration
| Méthode | Route                          | Accès | Description           |
|---------|--------------------------------|-------|-----------------------|
| GET     | /api/admin/utilisateurs        | ADMIN | Lister les comptes    |
| DELETE  | /api/admin/utilisateurs/{id}   | ADMIN | Supprimer un compte   |

---

## Codes HTTP utilisés

| Code | Signification                                |
|------|----------------------------------------------|
| 200  | Succès                                       |
| 201  | Créé avec succès                             |
| 204  | Supprimé/annulé avec succès (pas de corps)   |
| 400  | Données invalides (Bean Validation)          |
| 401  | Non connecté (token absent ou expiré)        |
| 403  | Connecté mais sans le droit (ownership)      |
| 404  | Ressource introuvable                        |
| 409  | Conflit métier (trajet complet, doublon…)    |

---

## Architecture

```
src/main/java/com/covoit/
├── config/          # SecurityConfig, SwaggerConfig, DataInitializer
├── controller/      # AuthController, TrajetController, ReservationController, AdminController
├── dto/
│   ├── request/     # RegisterRequest, LoginRequest, TrajetRequest, ReservationRequest
│   └── response/    # UtilisateurResponse, TrajetResponse, ReservationResponse, AuthResponse
├── entity/          # Utilisateur, Trajet, Reservation
├── exception/       # NotFoundException, ForbiddenException, ConflictException, GlobalExceptionHandler
├── repository/      # UtilisateurRepository, TrajetRepository, ReservationRepository
├── security/        # JwtUtils, JwtAuthFilter, CustomUserDetailsService
└── service/         # AuthService, TrajetService, ReservationService, AdminService
```

---

## Note de sécurité (pour la production)

Ce projet est pédagogique. En production, il faudrait :
- Externaliser la clé JWT (`jwt.secret`) dans des variables d'environnement
- Utiliser des mots de passe forts et les stocker dans un coffre-fort (Vault)
- Activer HTTPS obligatoirement
- Remplacer H2 par PostgreSQL
- Ne pas laisser la console H2 accessible
"# campus_convoit" 
