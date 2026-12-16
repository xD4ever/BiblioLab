# BiblioLab

Application full-stack d'initiation : un catalogue de livres, du navigateur jusqu'à une vraie base PostgreSQL.
Chaque livre possède un titre, une année de publication, un auteur et un thème.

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

Wireframe : [`docs/wireframe.svg`](docs/wireframe.svg) · Architecture : [`docs/architecture.md`](docs/architecture.md)
· Tickets Jira : [`docs/jira-tickets.md`](docs/jira-tickets.md)

## Technologies

| Partie | Technologie |
|---|---|
| Frontend | Vue 3 + Vuetify (Vite) |
| Backend | Java 25, Spring Boot, Maven (wrapper `mvnw`), Spring Data JPA |
| Base de données | PostgreSQL |
| Gestion de projet | Jira (clé LIB), Git / GitHub |

## Organisation du dépôt

```
bibliolab/
├── backend/              projet Spring Boot (contenu du ZIP Initializr)
├── bibliolab-frontend/   projet Vue + Vuetify
├── database/             01-create-and-seed.sql, 02-auth.sql
├── docs/                 wireframe, schéma d'architecture, tickets
├── .github/
│   └── pull_request_template.md
├── .gitignore
└── README.md
```

## Lancement

1. **Base** : créer une base vide `bibliolab` dans PostgreSQL, puis exécuter `database/01-create-and-seed.sql`.
2. **Backend** : dans `backend/`, lancer `mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"` (Windows)
   ou `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` (macOS / Linux).
3. **Frontend** : dans `bibliolab-frontend/`, lancer `npm install` puis `npm run dev`, et ouvrir l'URL affichée par Vite.

Les détails (configuration locale, comptes, tests) sont complétés au fil des tickets.

## Workflow Git

- `main` : versions livrées ; `develop` : intégration. Les deux sont protégées : jamais de push direct.
- Une branche courte par ticket, créée depuis `develop` : `feat/LIB-04-list-books`, `fix/LIB-14-…`, `test/LIB-13-…`.
- Commits au format `type(ticket): description` : `feat(LIB-04): expose books endpoint`.
- Pull Request vers `develop` (modèle dans `.github/`), relue par au moins une personne ; livraison par une PR `develop` → `main`.
