# BiblioLab

Application full-stack d'initiation : un catalogue de livres, du navigateur jusqu'à une vraie base PostgreSQL.
Chaque livre possède un titre, une année de publication, un auteur et un thème.

```
Navigateur ── Vue 3 + Vuetify ──HTTP + JSON──▶ API Spring Boot ──JPA / Hibernate──▶ PostgreSQL
```

## Le besoin

> **User story** — En tant que lecteur, je veux consulter un catalogue de livres avec leur auteur et leur thème
> afin de découvrir rapidement les ouvrages disponibles.

> **User story 2 (phase 2)** — En tant qu'administrateur, je veux me connecter avec mon identifiant afin de créer,
> modifier ou supprimer des livres, sans que les simples visiteurs puissent le faire.

Comportement attendu :

- À l'ouverture, la page affiche le titre « Catalogue BiblioLab ».
- Pendant l'appel API, un indicateur de chargement est visible.
- Quand les données arrivent, chaque livre affiche son titre, son année, son auteur et son thème.
- Si l'API est indisponible, un message d'erreur compréhensible est affiché.
- Si la liste est vide, l'écran indique qu'aucun livre n'est disponible.

Comportement attendu — phase 2 :

- Un visiteur non connecté peut toujours consulter le catalogue (lecture seule).
- Un formulaire de connexion demande identifiant et mot de passe ; un message clair s'affiche si les identifiants sont invalides.
- Après connexion, le nom de l'utilisateur est affiché avec un bouton « Se déconnecter ».
- Seul un utilisateur connecté peut créer ou modifier un livre ; seul un ADMIN peut en supprimer.
- Si le jeton a expiré, l'utilisateur est invité à se reconnecter.

Documents : [wireframe](docs/wireframe.svg) · [architecture et modèle de données](docs/architecture.md)
· [découpage Jira](docs/jira-tickets.md) · [collection Postman](docs/postman/BiblioLab.postman_collection.json)
· [réponses réelles de l'API](docs/demo/api-responses.md) · [résultat de `./mvnw test`](docs/demo/mvnw-test.txt)

## Technologies

| Partie | Technologie |
|---|---|
| Frontend | Vue 3 + Vuetify 4 (Vite), JavaScript |
| Backend | Java 25, Spring Boot 4.2, Maven (wrapper `mvnw`), Spring Data JPA / Hibernate, Lombok, springdoc (Swagger) |
| Sécurité | Spring Security, JWT (JJWT 0.13), mots de passe hachés avec BCrypt |
| Base de données | PostgreSQL |
| Tests | JUnit 5, Mockito, AssertJ, MockMvc ; Postman pour les tests manuels |
| Outils | pgAdmin, Postman, Git / GitHub (Actions), Jira (clé LIB) |

## Organisation du dépôt

```
bibliolab/
├── backend/                       projet Spring Boot (groupe fr.cours, artifact bibliolab-api)
│   └── src/main/java/fr/cours/bibliolab_api/
│       ├── configuration/         OpenApiConfiguration, SecurityConfiguration
│       ├── controller/            HelloController, BookController, ThemeController, AuthorController, AuthController
│       ├── service/               BookService, ThemeService, AuthorService, AuthService
│       ├── repository/            BookRepository, BookSpecifications, AuthorRepository, ThemeRepository, UserRepository
│       ├── entity/                Book, Author, Theme, AppUser
│       ├── dto/                   BookRequest, BookResponse, ThemeRequest/Response, AuthorRequest/Response,
│       │                          LoginRequest, LoginResponse, ApiError
│       ├── mapper/                BookMapper
│       ├── exception/             ResourceNotFoundException, DuplicateResourceException, GlobalExceptionHandler
│       └── security/              JwtService, JwtAuthenticationFilter
├── bibliolab-frontend/            projet Vue + Vuetify
│   └── src/                       App.vue, api.js, components/ (BookList, BookManager, LoginForm…), composables/usePagedBooks.js
├── database/                      01-create-and-seed.sql, 02-auth.sql, 03-sample-books.sql, verify-relations.sql
├── docs/                          wireframe, architecture, tickets Jira, collection Postman, demo/
├── .github/
│   ├── pull_request_template.md
│   └── workflows/ci.yml           ./mvnw test et npm run build à chaque Pull Request
├── .gitignore
└── README.md
```

Chaque couche a un rôle et ne fait que cela : le Controller reçoit HTTP et choisit le code de réponse,
le Service porte les règles et ne renvoie que des DTO, le Repository accède aux données,
le Mapper convertit entité → DTO, le `GlobalExceptionHandler` décide des codes d'erreur.

## Installation et lancement

### Prérequis

Node.js 24 LTS (ou 22.18+), JDK 25, PostgreSQL et pgAdmin, Git.
Vérifier dans un terminal : `node --version`, `npm --version`, `java -version`, `git --version`.

### 1. Base de données

1. Dans pgAdmin, créer une base vide nommée **`bibliolab`**.
2. Ouvrir le Query Tool sur cette base et exécuter [`database/01-create-and-seed.sql`](database/01-create-and-seed.sql).
3. Exécuter [`database/verify-relations.sql`](database/verify-relations.sql) : deux lignes attendues,
   Dune / Frank Herbert / Science-fiction et Fondation / Isaac Asimov / Science-fiction.
4. Phase 2 : exécuter [`database/02-auth.sql`](database/02-auth.sql) (table `app_user` et comptes de démonstration).
5. Facultatif : exécuter [`database/03-sample-books.sql`](database/03-sample-books.sql) pour ajouter 6 thèmes
   (Roman, Policier, Fantastique, Poésie, Théâtre, Jeunesse) et 50 livres francophones : le catalogue
   compte alors 52 livres, soit 6 pages de 10. Le script peut être relancé sans créer de doublons.

### 2. Backend

`application.properties` est versionné **sans aucune valeur** : les identifiants de la base viennent du profil `local`.

1. Copier `backend/src/main/resources/application-local.properties.example`
   en `application-local.properties` (même dossier ; ce fichier est ignoré par Git).
2. Y renseigner l'URL, l'utilisateur et le mot de passe PostgreSQL, ainsi que `JWT_SECRET` :
   une chaîne aléatoire d'au moins 32 caractères (par exemple `openssl rand -base64 48`).
3. Lancer, dans le dossier `backend/` :

   ```bash
   mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"      # Windows PowerShell
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local          # macOS / Linux
   ```

4. Vérifier :
   - <http://localhost:8080/api/hello> → `Hello BiblioLab`
   - <http://localhost:8080/api/books> → Dune et Fondation au format du contrat ci-dessous
   - <http://localhost:8080/swagger-ui.html> → documentation OpenAPI

Si le port 8080 est déjà utilisé, ajouter `server.port=8081` dans `application-local.properties`.

### 3. Frontend

Dans le dossier `bibliolab-frontend/` :

```bash
npm install
npm run dev
```

Ouvrir l'URL affichée par Vite (<http://localhost:3000>). Le catalogue appelle `http://localhost:8080/api`.
Si l'API tourne sur un autre port, créer `bibliolab-frontend/.env.local` (ignoré par Git) :

```
VITE_API_URL=http://localhost:8081/api
```

**Connexion (phase 2)** : sans être connecté, le catalogue s'affiche avec le formulaire de connexion au-dessus.
Après connexion (par exemple `reader` / `Reader#2026`), le formulaire disparaît et l'en-tête affiche
« Connecté : reader » avec un bouton « Se déconnecter ». Tous les appels passent par `src/api.js`, qui ajoute le token.

| Scénario | Résultat attendu |
|---|---|
| Ouvrir l'application sans être connecté | Le catalogue s'affiche, avec le formulaire de connexion au-dessus |
| Se connecter avec `reader` / `Reader#2026` | Le formulaire disparaît ; « Connecté : reader » et le bouton de déconnexion apparaissent |
| Se connecter avec un mauvais mot de passe | Le message « Identifiants invalides. » s'affiche |
| Actualiser la page après connexion | L'utilisateur reste connecté (le token est conservé) |
| Cliquer sur « Se déconnecter » | Le formulaire de connexion réapparaît |
| Le token expire (60 minutes) | « Votre session a expiré, reconnectez-vous. » et le formulaire réapparaît |

> **Où est stocké le token ?** Dans `localStorage` : simple, mais tout script de la page peut le lire
> (une faille XSS suffirait à le voler). C'est un compromis acceptable pour un TD ; en production,
> on privilégie souvent un cookie `HttpOnly` et des tokens à durée de vie courte.

## Contrat de l'API

`GET /api/books` renvoie **une page** de livres : les livres dans `content`, la position dans `page`.
`authorName` et `themeName` sont obtenus en reliant les tables `author` et `theme` ;
ils ne sont pas stockés dans `book`. **Ne pas renommer les champs.**

```json
{
  "content": [
    {
      "id": 1,
      "title": "Dune",
      "publicationYear": 1965,
      "authorId": 1,
      "authorName": "Frank Herbert",
      "themeId": 1,
      "themeName": "Science-fiction"
    }
  ],
  "page": { "size": 10, "number": 0, "totalElements": 2, "totalPages": 1 }
}
```

**Pagination (`Pageable` de Spring Data)** : tous les paramètres sont facultatifs et se combinent.

| Paramètre | Rôle | Par défaut |
|---|---|---|
| `page` | Numéro de page, **à partir de 0** | `0` |
| `size` | Livres par page (au plus 50 : `?size=1000` renvoie 50 livres) | `10` |
| `sort` | Tri, par exemple `sort=title` ou `sort=publicationYear,desc` ; champ inconnu → 400 | `id` |
| `themeId` | Livres d'un thème | tous |
| `search` | Texte cherché dans le titre **ou** le nom de l'auteur, sans tenir compte des majuscules | aucun |

Exemple : `GET /api/books?search=herbert&page=0&size=5&sort=title`. Les filtres s'appliquent avant
la pagination : `totalElements` compte tous les livres correspondants, pas seulement ceux de la page.
Le frontend affiche 10 livres par page avec un composant `v-pagination`.

`GET /api/authors` renvoie pour chaque auteur `{ "id": 1, "name": "Frank Herbert", "bookCount": 1 }` :
`bookCount` est compté par la base, puisque le frontend ne reçoit plus tous les livres d'un coup.

| SQL | Java / JSON |
|---|---|
| `publication_year` | `publicationYear` |
| `author_id` | `authorId` |
| `theme_id` | `themeId` |

### Routes et droits d'accès (phase 2)

| Méthode | URL | Rôle | Accès | Codes de réponse |
|---|---|---|---|---|
| GET | `/api/books` | Liste paginée (`?page`, `?size`, `?sort`, `?themeId`, `?search`) | Public | 200, 400 |
| GET | `/api/books/{id}` | Détail | Public | 200, 404 |
| POST | `/api/books` | Création | Connecté | 201, 400, 401, 404 |
| PUT | `/api/books/{id}` | Modification | Connecté | 200, 400, 401, 404 |
| DELETE | `/api/books/{id}` | Suppression | ADMIN | 204, 401, 403, 404 |
| GET | `/api/themes` | Liste des thèmes | Public | 200 |
| POST | `/api/themes` | Création | Connecté | 201, 400, 401, 409 |
| GET | `/api/authors` | Liste des auteurs, avec leur nombre de livres | Public | 200 |
| POST | `/api/authors` | Création | Connecté | 201, 400, 401 |
| POST | `/api/auth/login` | Connexion | Public | 200, 400, 401 |

**Connexion** : `POST /api/auth/login` avec `{ "username": "admin", "password": "Admin#2026" }` renvoie
`{ "token": "eyJ…", "username": "admin", "role": "ADMIN" }`. Le token s'envoie ensuite dans l'en-tête
`Authorization: Bearer <token>` ; il expire au bout de 60 minutes (`app.jwt.expiration-minutes`).
Le token est signé avec `JWT_SECRET` : HS256 exige au moins 32 caractères, et JJWT choisit automatiquement
l'algorithme HMAC le plus fort que permet la longueur du secret (HS512 à partir de 64 caractères).
Pour lire le contenu d'un token de test (nom, rôle, expiration), le coller sur jwt.io — jamais un token de production.

Comptes de démonstration (`database/02-auth.sql`, **pour le TD uniquement**, mots de passe publics) :

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `Admin#2026` | ADMIN |
| `reader` | `Reader#2026` | USER |

**Format d'erreur** (toutes les erreurs, y compris 401 et 403) :

```json
{ "status": 404, "error": "Not Found", "message": "Livre introuvable : 99", "timestamp": "2026-12-15T10:15:30Z" }
```

## Tests unitaires

Les tests unitaires vérifient chaque classe isolément, sans démarrer Spring ni la base : ils sont rapides.
Dans le dossier `backend/` :

```bash
mvnw.cmd test     # Windows
./mvnw test       # macOS / Linux
# Rapports détaillés : target/surefire-reports
```

| Classe de test | Ce qu'elle vérifie | Outils |
|---|---|---|
| `BookServiceTest` | Règles du Service : page demandée, filtres thème et recherche (jokers LIKE échappés), titre nettoyé, auteur ou livre introuvable | JUnit 5, Mockito, AssertJ |
| `ThemeServiceTest` | Création d'un thème, refus d'un doublon (`DuplicateResourceException`) | JUnit 5, Mockito |
| `BookControllerTest` | Codes HTTP, JSON du contrat (page de livres), paramètres de pagination (défauts, maximum 50, tri inconnu → 400), validation (400), erreurs 404 | MockMvc « standalone » |
| `JwtServiceTest` | Contenu du token, token expiré, signature invalide | JUnit 5, AssertJ |
| `AuthServiceTest` | Connexion réussie, mauvais mot de passe, utilisateur inconnu | JUnit 5, Mockito |

Nommage : `méthode_condition_résultat`, par exemple `findById_unknownId_throwsResourceNotFound`.
Un test doit pouvoir échouer : en retirant le `trim()` du titre dans `BookService`,
`create_validRequest_trimsTitleAndReturnsResponse` devient rouge.

## Tests manuels

Importer [`docs/postman/BiblioLab.postman_collection.json`](docs/postman/BiblioLab.postman_collection.json) dans Postman,
puis lancer **toute la collection dans l'ordre** (*Run collection*) : la connexion enregistre les tokens
(`adminToken`, `readerToken`) que les requêtes suivantes utilisent. Chaque requête vérifie automatiquement
le code HTTP et le contenu (onglet *Test Results*). La variable de collection `baseUrl` vaut `http://localhost:8080`.

| Dossier | Ce qui est vérifié |
|---|---|
| 1. Socle | `GET /api/hello`, `GET /api/books` au format du contrat |
| 2. Connexion (JWT) | Login admin et reader (200 + token), mauvais mot de passe (401), identifiant vide (400) |
| 3. CRUD et erreurs | Filtre par thème, pagination (`size=1&page=1`), recherche (`search=herbert`), tri inconnu (400), détail, 404 « Livre introuvable : 99 », création (201 + `Location`), modification, 400 (titre vide, année négative, décimale ou future, JSON mal formé), 404 auteur inconnu, 409 thème existant, suppression (204 puis 404) |
| 4. Règles d'accès | POST sans token → 401 ; DELETE avec reader → 403 ; DELETE avec admin → 204 ; token modifié → 401 ; GET sans token → 200 |

En ligne de commande : `npx newman run docs/postman/BiblioLab.postman_collection.json --env-var baseUrl=http://localhost:8080`.

## Dépannage rapide

| Symptôme | Piste de vérification |
|---|---|
| Frontend : « Impossible de charger le catalogue. » | Backend démarré ? URL de l'API correcte (`VITE_API_URL`) ? |
| `Could not resolve placeholder 'SPRING_DATASOURCE_URL'` | Lancer avec le profil `local` et vérifier `application-local.properties` |
| `password authentication failed` | Vérifier l'utilisateur et le mot de passe PostgreSQL du profil local |
| `relation … does not exist` | Le script `database/01-create-and-seed.sql` n'a pas été exécuté dans la base `bibliolab` |
| `Schema-validation: …` au démarrage | Comparer les entités (`@Column`) et le schéma SQL ; ne pas remplacer `validate` par `update` |
| `relation « app_user » inexistante` | Le script `database/02-auth.sql` n'a pas été exécuté dans la base `bibliolab` |
| `Could not resolve placeholder 'JWT_SECRET'` | Ajouter `JWT_SECRET` dans `application-local.properties` et lancer avec le profil `local` |
| `WeakKeyException` au démarrage | `JWT_SECRET` est trop court : au moins 32 caractères pour HS256 |
| 401 alors que je suis connecté | Token absent, expiré ou mal formé : vérifier l'en-tête `Authorization: Bearer <token>` (avec l'espace) |
| 403 Forbidden | Utilisateur connecté mais rôle insuffisant (USER sur un DELETE) : comportement attendu |

## Workflow Git

- `main` : versions livrées ; `develop` : intégration. Les deux sont protégées : jamais de push direct.
- Une branche courte par ticket, créée depuis `develop` : `feat/LIB-04-list-books`, `refactor/LIB-08-lombok`, `test/LIB-13-unit-tests`.
- Commits au format `type(ticket): description` : `feat(LIB-04): expose books endpoint`.
- Pull Request vers `develop` (modèle dans `.github/`), relue par au moins une personne, CI verte
  (`.github/workflows/ci.yml` : `./mvnw test` et `npm run build`) ; livraison par une PR `develop` → `main`.

Une branche par ticket, dans l'ordre du TD (voir [`docs/jira-tickets.md`](docs/jira-tickets.md)) :
`docs/LIB-01-project-documentation` → `feat/LIB-02-database` → `feat/LIB-03-spring-boot-hello`
→ `feat/LIB-04-list-books` → `feat/LIB-05-vue-booklist` → `feat/LIB-06-connect-api` → `docs/LIB-07-finalize-socle`
→ `refactor/LIB-08-lombok` → `feat/LIB-09-dto-mapper-services` → `feat/LIB-10-error-handling`
→ `feat/LIB-11-crud-api` → `feat/LIB-12-jwt-login` → `test/LIB-13-unit-tests` → `feat/LIB-14-vue-login`
→ `docs/LIB-15-finalize-phase-2`.

## Livrables (section 9 du TD)

| Livrable | Où |
|---|---|
| Lien du dépôt GitHub avec l'historique des commits | à compléter après le push |
| README avec installation, configuration et lancement | ce fichier |
| Wireframe et schéma d'architecture | [`docs/wireframe.svg`](docs/wireframe.svg), [`docs/architecture.md`](docs/architecture.md) |
| Script SQL de création et de données initiales | [`database/01-create-and-seed.sql`](database/01-create-and-seed.sql) |
| Captures d'écran du frontend | à ajouter dans `docs/demo/` (déconnecté, puis connecté) |
| Réponse JSON de l'API | [`docs/demo/api-responses.md`](docs/demo/api-responses.md) |
| Tickets Jira (LIB-01 à LIB-15) avec liens vers les PR | [`docs/jira-tickets.md`](docs/jira-tickets.md) pour créer le tableau |
| Phase 2 : script `02-auth.sql` et `application-local.properties.example` (sans secret) | [`database/02-auth.sql`](database/02-auth.sql), [`backend/src/main/resources/application-local.properties.example`](backend/src/main/resources/application-local.properties.example) |
| Phase 2 : collection Postman (login, CRUD, erreurs 400 / 401 / 403 / 404 / 409) | [`docs/postman/BiblioLab.postman_collection.json`](docs/postman/BiblioLab.postman_collection.json) |
| Phase 2 : résultat de `./mvnw test` | [`docs/demo/mvnw-test.txt`](docs/demo/mvnw-test.txt) |
| Phase 2 : captures de l'écran de connexion | à ajouter dans `docs/demo/` |
