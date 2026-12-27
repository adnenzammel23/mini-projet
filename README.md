# Gestion des stages — Spring Boot

Projet de mini-projet d’Architectures logicielles évoluées (IIT, 2026–2027).

## Architecture convenue

Application unique en couches : `web.mvc` et `web.api` dépendent de `service`, qui dépend de `repository`, qui accède à `domain`. Les interfaces web n’embarquent pas de règles métier. SSR Thymeleaf et API REST/CSR partagent les mêmes services.

Paquetage racine : `tn.iit.stages`.

| Paquetage | Contenu / responsable |
| --- | --- |
| `domain` | Entités JPA et énumérations — Adnen |
| `repository` | Interfaces Spring Data JPA — Adnen |
| `service` et `service.impl` | Contrats et règles métier — Adnen |
| `web.mvc` | Contrôleurs MVC et formulaires — Youssef |
| `web.api` | API REST, DTO et mappers — Aziz |
| `config` | Sécurité et données de démonstration — Adnen |
| `frontend/` | CSR React/Vite — Aziz |
| `src/main/resources/templates` et `static` | SSR Thymeleaf — Youssef |

## Contrat de services commun

Les contrôleurs doivent appeler les interfaces de `tn.iit.stages.service`, jamais les repositories directement. `trouver(id)` renvoie un `Optional`. Une ressource absente lève `RessourceIntrouvable`; une règle refusée lève `RegleMetierViolee`. Les exceptions d’accès dédiées seront utilisées avec la configuration de sécurité.

- `EtudiantService`, `EnseignantService`, `EntrepriseService` : `lister`, `trouver`, `creer`, `modifier`, `supprimer`.
- `StageService` : liste filtrée par statut, création et modification, affectation d’encadrant, stages par enseignant/étudiant.
- `SuiviService` : réunions, observations, avancement/validation d’étapes et livrables.
- `StatistiqueService.calculer()` : volumes par statut, entreprise et enseignant.

À la création d’un stage, les cinq étapes types sont ajoutées automatiquement. Les dates de fin doivent être après les dates de début et un étudiant ne peut pas avoir deux stages `EN_COURS`. Les suppressions d’un enseignant ou d’une entreprise rattachés à un stage sont refusées. Les relations JPA sont `LAZY`; les éléments enfants du stage sont supprimés en cascade avec le stage.

## Migration et démarrage avec Docker Compose

La migration Flyway `V1__create_schema.sql` crée les tables et leurs relations au premier démarrage de l’application. Hibernate vérifie ensuite que le schéma correspond aux entités. Le seeder Spring idempotent complète les données existantes jusqu’à 20 administrateurs, 20 enseignants, 30 étudiants, 20 entreprises et 30 stages. Chaque stage possède 5 étapes, 2 réunions, 2 observations et 2 livrables liés.

Prérequis : Docker Compose. Depuis la racine du dépôt :

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

L’application écoute sur le port `8080`, MySQL sur `3306` et phpMyAdmin sur [http://localhost:8081](http://localhost:8081). Dans phpMyAdmin, utilisez l’hôte `db` et les identifiants MySQL de `.env`.

Tous les comptes créés par le seeder utilisent le mot de passe temporaire `StageDemo2027!` : `admin@iit.tn` et `admin2@iit.tn` à `admin20@iit.tn`, `enseignant1@iit.tn` à `enseignant20@iit.tn`, et `etudiant1@iit.tn` à `etudiant30@iit.tn`. Chaque compte possède son rôle correspondant. Ces identifiants sont réservés à la démonstration locale.

Commandes pratiques :

```powershell
docker compose logs -f app       # suivre migration et démarrage
docker compose                 # état des conteneurs
docker compose down              # arrêter sans supprimer les données
docker compose down -v           # supprimer aussi la base; le prochain démarrage rejoue V1 et le seeder
```

Pour lancer l’application depuis un IDE et voir les données dans MySQL, démarrez d’abord la base puis lancez `GestionStagesApplication` :

```powershell
docker compose up -d db phpmyadmin
```

Spring Boot se connecte alors par défaut à `jdbc:mysql://localhost:3306/stages`; Flyway crée les tables et le seeder insère les comptes. Les valeurs par défaut sont `stages` / `change-me-local`. Si `.env` contient d’autres valeurs, renseignez les trois variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` et `SPRING_DATASOURCE_PASSWORD` dans la configuration de lancement de l’IDE; Spring ne charge pas `.env` tout seul. H2 reste disponible explicitement avec le profil `h2` (`SPRING_PROFILES_ACTIVE=h2`).

## API REST et application CSR

Avec Docker, tout le site passe par Nginx (service `web`) : la CSR sur [http://localhost:8082/app/](http://localhost:8082/app/), les pages Thymeleaf et l’API sur la même adresse. Une seule connexion est donc valable partout.

En développement, avec Node.js 22.12 ou plus récent et l’application Spring démarrée sur le port 8080 :

```powershell
cd frontend
npm install
npm run dev        # http://localhost:5173/app/
```

| Méthode | Endpoint | Rôle |
| --- | --- | --- |
| POST | `/api/login` (champs `username`, `password`), `/api/logout` | tous |
| GET | `/api/moi` | connecté |
| GET | `/api/mon-stage`, `/api/mon-stage/livrables`, `/api/mon-stage/observations`, `/api/mon-stage/reunions` | étudiant |
| PATCH | `/api/etapes/{id}/avancement` | étudiant |
| POST | `/api/mon-stage/livrables` | étudiant |
| DELETE | `/api/livrables/{id}` | étudiant |
| GET | `/api/stages?statut=`, `/api/statistiques` | admin |

Lpses erreurs sont au format `ProblemDetail` : 400 (avec `erreurs` par champ), 401, 403, 404, 409. Pour POST, PATCH et DELETE, renvoyer la valeur du cookie `XSRF-TOKEN` dans l’en-tête `X-XSRF-TOKEN`.

La sécurité de `/api/**` est dans `web.api.ApiSecurityConfig` ; le reste du site garde `config.SecurityConfig`. Tests de l’API : `mvn test` (profil H2).

## Branches d’équipe

- `main` : versions stables.
- `develop` : intégration par Pull Request.
- Adnen : `feature/metier-entites`, Youssef : `feature/ssr-...`, Aziz : `feature/api-...`.

Avant une Pull Request, mettre à jour sa branche depuis `develop` et lancer les vérifications du projet.
