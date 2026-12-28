# Ligne de stage

Application web de gestion des stages et du suivi des étudiants.
Mini-projet du module Framework Spring, Institut International de Technologie, 2026/2027.

Chaque stage est représenté comme une ligne de transport. Ses cinq stations sont les étapes à franchir, dans l'ordre : démarrage, cahier des charges, réalisation, rapport, soutenance.

![Fiche de suivi d'un stage, vue par l'encadrant](docs/captures/suivi-encadrant.png)

## Fonctionnalités

| Acteur | Ce qu'il peut faire | Interface |
|---|---|---|
| Administrateur pédagogique | Gérer les étudiants, les enseignants, les entreprises et les stages ; affecter un encadrant ; consulter les statistiques | SSR, pages Thymeleaf |
| Enseignant encadrant | Consulter ses étudiants, gérer les réunions, ajouter des observations et des recommandations, valider les étapes | CSR, client JavaScript |
| Étudiant stagiaire | Consulter son stage et les observations, déclarer son avancement, déposer ses livrables | CSR, client JavaScript |

![Tableau de bord de l'administrateur](docs/captures/tableau-de-bord.png)

Les stages, les entreprises et les adresses e-mail visibles sur ces captures sont fictifs.

## Démarrage rapide

```powershell
git clone https://github.com/sabri-jammoussi/mini-projet-spring-boot.git
cd mini-projet-spring-boot/gestion-stages
```

### Avec Docker

```powershell
docker compose up --build
```

Docker lance trois conteneurs : le client, le serveur et la base PostgreSQL.

### Sans Docker

Il faut Java 17 et Node 22. Le serveur utilise alors une base H2 en mémoire, vidée à chaque arrêt.

Dans un premier terminal, depuis `gestion-stages` :

```powershell
cd serveur
.\mvnw.cmd spring-boot:run
```

Dans un second terminal, aussi depuis `gestion-stages` :

```powershell
cd client
npm install
npm run dev
```

Sous Linux ou macOS, remplacer `.\mvnw.cmd` par `./mvnw`.

### Ouvrir l'application

| Espace | Adresse |
|---|---|
| Administrateur (connexion demandée) | http://localhost:5173/admin |
| Encadrant et étudiant | http://localhost:5173 |

Pour ouvrir un espace, chercher par exemple « Zayeni » côté encadrant ou « Sabri » côté étudiant.

Toute l'application se trouve à une seule adresse. Le client sert l'interface CSR et relaie `/api` et les pages SSR de l'administration vers Spring Boot : Vite s'en charge en développement, nginx avec Docker.

Le port 5173 doit être libre, ainsi que le port 8080 sans Docker. Au premier démarrage, des données fictives remplissent la base.

## Technologies

| Rôle | Choix |
|---|---|
| Serveur | Java 17, Spring Boot 4.1, Spring MVC, Thymeleaf |
| Persistance | Spring Data JPA, Hibernate, PostgreSQL 17 (H2 en développement) |
| Validation | Bean Validation |
| Sécurité | Spring Security, mot de passe haché avec BCrypt |
| Client | JavaScript sans framework, `fetch`, Vite |
| Tests | JUnit, MockMvc, ArchUnit |
| Déploiement | Docker Compose, nginx |

## Architecture

Le serveur suit une architecture en couches dont toutes les dépendances vont vers le domaine.

```mermaid
flowchart TD
    P["presentation<br/>contrôleurs SSR et REST"] --> A["application<br/>services et DTO"]
    A --> D["domaine<br/>entités, règles métier, interfaces des repositories"]
    I["infrastructure<br/>Spring Data JPA"] --> D
    P -. "exceptions et énumérations" .-> D
```

- Le domaine ne dépend pas de Spring et ne connaît aucune autre couche.
- La présentation échange des DTO et ne manipule jamais une entité.
- `ArchitectureTest` vérifie ces règles à chaque exécution des tests.

```
.
├── docs/captures            captures d'écran
└── gestion-stages
    ├── docker-compose.yml
    ├── serveur              Spring Boot : domaine, application, infrastructure, presentation
    └── client               interface CSR : appels HTTP, vues, composants
```

## API REST

| Verbe | URI | Rôle |
|---|---|---|
| GET | `/api/enseignants?recherche=` | Chercher un enseignant par son nom, ou tous les lister sans paramètre |
| GET | `/api/enseignants/{id}` | Consulter un enseignant |
| GET | `/api/enseignants/{id}/etudiants` | Consulter les étudiants affectés |
| GET | `/api/enseignants/{id}/stages/{stageId}` | Consulter le suivi d'un stage |
| POST | `/api/enseignants/{id}/stages/{stageId}/reunions` | Planifier une réunion |
| PUT | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Modifier une réunion |
| DELETE | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Annuler une réunion |
| POST | `/api/enseignants/{id}/stages/{stageId}/observations` | Ajouter une observation ou une recommandation |
| PUT | `/api/enseignants/{id}/stages/{stageId}/etapes/{etape}/validation` | Valider une étape |
| GET | `/api/etudiants?recherche=` | Chercher un étudiant par son nom ou son matricule, ou tous les lister sans paramètre |
| GET | `/api/etudiants/{id}/stage` | Consulter son stage |
| POST | `/api/etudiants/{id}/stage/avancements` | Déclarer son avancement |
| POST | `/api/etudiants/{id}/stage/livrables` | Déposer un livrable |

Les erreurs suivent le format `ProblemDetail` : 400 pour une saisie invalide, 404 pour une ressource introuvable, 409 pour une règle métier violée.

## Tests

Depuis `gestion-stages/serveur` :

```powershell
.\mvnw.cmd test
```

Les 39 tests couvrent l'architecture, les règles métier, la persistance, la connexion, les pages SSR et l'API REST.

## Configuration

| Réglage | Où | Valeur par défaut |
|---|---|---|
| Mot de passe de la base | Variable `DB_PASSWORD`, lue par Docker Compose | `stages`, pour une démonstration seulement |
| Compte administrateur | `app.admin.email` et `app.admin.password-hash` (empreinte BCrypt) dans `application.yml` | Un seul compte |
| Données fictives | `app.demo` dans `application.yml` | `true` |
| Adresse du client | `app.client-url` dans `application.yml` | `http://localhost:5173` |

## Limite connue

Seul l'espace d'administration est protégé par une connexion. Les encadrants et les étudiants ouvrent leur espace en cherchant leur nom, et l'API REST reste ouverte, car le sujet ne demande pas d'authentification.
