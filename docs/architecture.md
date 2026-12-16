# Architecture de BiblioLab

Le navigateur ne se connecte jamais directement à PostgreSQL : il envoie une requête HTTP à l'API.
Le backend applique les règles et utilise JPA / Hibernate pour interroger la base.

```mermaid
flowchart LR
    subgraph Navigateur
        UI["Frontend<br/>Vue 3 + Vuetify<br/>ListeLivres, FormulaireConnexion"]
    end

    subgraph API["Backend Spring Boot (bibliolab-api)"]
        direction TB
        SEC["Spring Security<br/>filtre JWT"]
        CTRL["Controller<br/>reçoit HTTP, valide, choisit le code"]
        SRV["Service<br/>règles métier, transactions"]
        MAP["Mapper<br/>entité → DTO"]
        REPO["Repository<br/>Spring Data JPA"]
        SEC --> CTRL --> SRV --> REPO
        SRV --> MAP
    end

    DB[("PostgreSQL<br/>author · theme · book · app_user")]

    UI -- "HTTP + JSON<br/>GET /api/books<br/>POST /api/auth/login<br/>Authorization: Bearer &lt;token&gt;" --> SEC
    REPO -- "JPA / Hibernate (SQL)" --> DB
```

| Élément | Technologie | Responsabilité |
|---|---|---|
| Frontend | Vue 3 + Vuetify | Affiche le catalogue et gère les états de l'écran (chargement, erreur, vide) |
| Transport | HTTP + JSON | Transporte les demandes et les réponses entre frontend et backend |
| Backend — Controller | Spring MVC | Reçoit la requête HTTP et renvoie une réponse |
| Backend — Service | Java / Spring | Porte la logique métier et prépare les données |
| Backend — Repository | Spring Data JPA | Accède aux données via JPA / Hibernate |
| Backend — DTO / Mapper | Records Java + Lombok | Définit les contrats d'entrée et de sortie de l'API et convertit entités ↔ DTO |
| Backend — Security | Spring Security + JWT | Authentifie l'utilisateur (login) et protège les routes d'écriture |
| Base de données | PostgreSQL | Stocke les auteurs, les thèmes et les livres |
| Qualité — Tests | JUnit 5 + Mockito | Vérifie Service, Controller et JWT sans base de données |
| Gestion de projet | Jira + Git / GitHub | Découpe le travail, trace les changements, organise les revues |

> Vue.js ne connaît pas les tables SQL. PostgreSQL ne connaît pas les composants Vue.
> Le contrat JSON de l'API fait le lien entre les deux.

## Modèle de données

```mermaid
erDiagram
    author ||--o{ book : "écrit"
    theme  ||--o{ book : "regroupe"
    author {
        BIGINT id PK
        VARCHAR name
    }
    theme {
        BIGINT id PK
        VARCHAR name "UNIQUE"
    }
    book {
        BIGINT id PK
        VARCHAR title
        INT publication_year
        BIGINT author_id FK
        BIGINT theme_id FK
    }
    app_user {
        BIGINT id PK
        VARCHAR username "UNIQUE"
        VARCHAR password_hash
        VARCHAR role
    }
```

`app_user` (phase 2) est indépendante des trois autres tables : aucune clé étrangère.

Convention de nommage : en SQL `publication_year`, en Java et dans le JSON `publicationYear`.
C'est le même champ avec une convention différente ; le mapping est explicite (`@Column(name = "publication_year")`).
