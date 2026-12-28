# Ligne de stage

Gestion des stages et du suivi des étudiants (mini-projet Spring, IIT 2026/2027).

Chaque stage est une ligne dont les stations sont les étapes : démarrage, cahier des charges, réalisation, rapport, soutenance.

| Acteur | Interface | Adresse |
|---|---|---|
| Administrateur pédagogique | SSR (Spring MVC et Thymeleaf) | http://localhost:8080/admin |
| Enseignant encadrant | CSR (JavaScript et `fetch`) | http://localhost:5173 |
| Étudiant stagiaire | CSR (JavaScript et `fetch`) | http://localhost:5173 |

## Lancer avec Docker

```powershell
docker compose up --build
```

## Lancer sans Docker

Il faut Java 17 et Node 22 ; la base H2 en mémoire est créée au démarrage.

```powershell
cd serveur; .\mvnw.cmd spring-boot:run
```

```powershell
cd client; npm install; npm run dev
```

Au premier démarrage, des données fictives remplissent la base ; `app.demo: false` dans `application.yml` les désactive.

## Tests

```powershell
cd serveur; .\mvnw.cmd test
```

## Architecture

```
serveur/src/main/java/tn/iit/stages
├── domaine          entités JPA, règles métier, interfaces des repositories
├── application      services (cas d'utilisation) et DTO
├── infrastructure   repositories Spring Data JPA, données de démonstration
└── presentation     ssr (contrôleurs MVC) et api (contrôleurs REST)

client/src           interface CSR : api.js (appels HTTP), vues, composants
```

Les dépendances vont toujours vers le domaine, et `ArchitectureTest` le vérifie à chaque build.

## API REST

| Verbe | URI | Rôle |
|---|---|---|
| GET | `/api/enseignants` | Lister les enseignants |
| GET | `/api/enseignants/{id}` | Consulter un enseignant |
| GET | `/api/enseignants/{id}/etudiants` | Consulter les étudiants affectés |
| GET | `/api/enseignants/{id}/stages/{stageId}` | Consulter le suivi d'un stage |
| POST | `/api/enseignants/{id}/stages/{stageId}/reunions` | Planifier une réunion |
| PUT | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Modifier une réunion |
| DELETE | `/api/enseignants/{id}/stages/{stageId}/reunions/{reunionId}` | Supprimer une réunion |
| POST | `/api/enseignants/{id}/stages/{stageId}/observations` | Ajouter une observation ou une recommandation |
| PUT | `/api/enseignants/{id}/stages/{stageId}/etapes/{etape}/validation` | Valider une étape |
| GET | `/api/etudiants` | Lister les étudiants |
| GET | `/api/etudiants/{id}/stage` | Consulter son stage |
| POST | `/api/etudiants/{id}/stage/avancements` | Déclarer son avancement |
| POST | `/api/etudiants/{id}/stage/livrables` | Déposer un livrable |

Les erreurs suivent le format `ProblemDetail` : 400 saisie invalide, 404 ressource introuvable, 409 règle métier violée.
