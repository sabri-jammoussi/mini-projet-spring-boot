# Ligne de stage

Application web de gestion des stages et du suivi des étudiants.
Mini-projet du module Framework Spring, Institut International de Technologie, 2026/2027.

Chaque stage est représenté comme une ligne de transport. Ses cinq stations sont les étapes à franchir, dans l'ordre : démarrage, cahier des charges, réalisation, rapport, soutenance.

![Fiche de suivi d'un stage, vue par l'encadrant](docs/captures/suivi-encadrant.png)

## Fonctionnalités

| Acteur | Ce qu'il peut faire | Interface |
|---|---|---|
| Administrateur pédagogique | Gérer les étudiants, les enseignants, les entreprises et les stages ; affecter un encadrant ; consulter les statistiques | SSR, pages Thymeleaf |
| Enseignant encadrant | Consulter ses étudiants, gérer les réunions tant que le stage n'est pas terminé, ajouter des observations et des recommandations, valider les étapes | CSR, client JavaScript |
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
| Administrateur | http://localhost:5173/admin |
| Encadrant et étudiant | http://localhost:5173 |

Chaque espace demande une connexion. Un enseignant voit ses étudiants, un étudiant voit son stage, et personne n'ouvre l'espace d'un autre.

Les comptes fictifs des enseignants et des étudiants ont tous le mot de passe `stage2026` :

| Profil | E-mail |
|---|---|
| Enseignant | `mohamed.zayeni@iit.example` |
| Étudiant avec un stage | `sabri.jammoussi@iit.example` |
| Étudiant sans stage | `taha.ayedi@iit.example` |

L'administrateur choisit ou change un mot de passe dans la fiche de la personne. Un navigateur garde une seule connexion à la fois : pour comparer deux profils, ouvrir le second dans une fenêtre privée.

Toute l'application se trouve à une seule adresse. Le client sert l'interface CSR et relaie `/api` et les pages SSR de l'administration vers Spring Boot : Vite s'en charge en développement, nginx avec Docker.

Le port 5173 doit être libre, ainsi que le port 8080 sans Docker. Au premier démarrage, des données fictives remplissent la base.

## Technologies

| Rôle | Choix |
|---|---|
| Serveur | Java 17, Spring Boot 4.1, Spring MVC, Thymeleaf |
| Persistance | Spring Data JPA, Hibernate, PostgreSQL 17 (H2 en développement) |
| Validation | Bean Validation |
| Sécurité | Spring Security, sessions et protection CSRF, mots de passe hachés avec BCrypt |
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
| POST | `/api/connexion` | Se connecter avec `email` et `motDePasse` (formulaire) |
| POST | `/api/deconnexion` | Se déconnecter |
| GET | `/api/session` | Consulter son compte : profil, identifiant et nom |
| GET | `/api/enseignants/{id}` | Consulter un enseignant |
| GET | `/api/enseignants/{id}/etudiants` | Consulter les étudiants affectés |
| GET | `/api/enseignants/{id}/stages/{stageId}` | Consulter le suivi d'un stage |
| POST | `/api/enseignants/{id}/stages/{stageId}/reunions` | Planifier une réunion |
| PUT | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Modifier une réunion |
| DELETE | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Annuler une réunion |
| POST | `/api/enseignants/{id}/stages/{stageId}/observations` | Ajouter une observation ou une recommandation |
| PUT | `/api/enseignants/{id}/stages/{stageId}/etapes/{etape}/validation` | Valider une étape |
| GET | `/api/etudiants/{id}/stage` | Consulter son stage |
| POST | `/api/etudiants/{id}/stage/avancements` | Déclarer son avancement |
| POST | `/api/etudiants/{id}/stage/livrables` | Déposer un livrable |

L'`{id}` doit être celui de la personne connectée. Toute écriture renvoie dans l'en-tête `X-XSRF-TOKEN` la valeur du cookie `XSRF-TOKEN`.

Les erreurs suivent le format `ProblemDetail` : 400 pour une saisie invalide, 401 sans connexion, 403 pour l'espace d'une autre personne, 404 pour une ressource introuvable, 409 pour une règle métier violée.

## Tests

Depuis `gestion-stages/serveur` :

```powershell
.\mvnw.cmd test
```

Les 48 tests couvrent l'architecture, les règles métier, la persistance, les connexions, l'accès de chacun à son seul espace, les pages SSR et l'API REST.

## Configuration

| Réglage | Où | Valeur par défaut |
|---|---|---|
| Mot de passe de la base | Variable `DB_PASSWORD`, lue par Docker Compose | `stages`, pour une démonstration seulement |
| Compte administrateur | `app.admin.email` et `app.admin.password-hash` (empreinte BCrypt) dans `application.yml` | Un seul compte |
| Données fictives | `app.demo` dans `application.yml` | `true` |
| Mot de passe des comptes fictifs | `app.demo-password` dans `application.yml` | `stage2026`, pour une démonstration seulement |
| Adresse du client | `app.client-url` dans `application.yml` | `http://localhost:5173` |

## Limite connue

Un enseignant ou un étudiant ne change pas lui-même son mot de passe : il le demande à l'administrateur.
