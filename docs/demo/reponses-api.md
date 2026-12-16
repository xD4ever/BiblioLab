# Réponses réelles de l'API

Capturées sur l'application en fonctionnement, avec les données de `database/01-creation-et-donnees.sql`
et `database/02-authentification.sql`. Les tokens sont tronqués. Aucune de ces requêtes ne modifie la base.

## Catalogue

```http
GET /api/books
```

Réponse : **HTTP 200** — une page de 10 livres au plus, triés par `id`.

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
    },
    {
      "id": 2,
      "title": "Fondation",
      "publicationYear": 1951,
      "authorId": 2,
      "authorName": "Isaac Asimov",
      "themeId": 1,
      "themeName": "Science-fiction"
    }
  ],
  "page": {
    "size": 10,
    "number": 0,
    "totalElements": 2,
    "totalPages": 1
  }
}
```

### Deuxième page, un livre par page

```http
GET /api/books?size=1&page=1
```

Réponse : **HTTP 200**

```json
{
  "content": [
    {
      "id": 2,
      "title": "Fondation",
      "publicationYear": 1951,
      "authorId": 2,
      "authorName": "Isaac Asimov",
      "themeId": 1,
      "themeName": "Science-fiction"
    }
  ],
  "page": {
    "size": 1,
    "number": 1,
    "totalElements": 2,
    "totalPages": 2
  }
}
```

### Tri sur un champ inconnu (400)

```http
GET /api/books?sort=prix
```

Réponse : **HTTP 400**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Paramètre invalide : sort (champ inconnu : prix)",
  "timestamp": "2026-12-16T14:12:37.882314800Z"
}
```

## Auteurs

```http
GET /api/authors
```

Réponse : **HTTP 200**

```json
[
  {
    "id": 1,
    "name": "Frank Herbert",
    "bookCount": 1
  },
  {
    "id": 2,
    "name": "Isaac Asimov",
    "bookCount": 1
  }
]
```

## Connexion

```http
POST /api/auth/login
Content-Type: application/json

{"username": "admin", "password": "Admin#2026"}
```

Réponse : **HTTP 200**

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9…",
  "username": "admin",
  "role": "ADMIN"
}
```

## Livre introuvable (404)

```http
GET /api/books/99
```

Réponse : **HTTP 404**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Livre introuvable : 99",
  "timestamp": "2026-12-16T08:30:11.498047Z"
}
```

## Titre vide (400)

```http
POST /api/books
Authorization: Bearer <token admin>
Content-Type: application/json

{"title": "", "publicationYear": 1969, "authorId": 1, "themeId": 1}
```

Réponse : **HTTP 400**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "title : Le titre est obligatoire",
  "timestamp": "2026-12-16T08:30:11.503533600Z"
}
```

## Auteur inconnu (404)

```http
POST /api/books
Authorization: Bearer <token admin>
Content-Type: application/json

{"title": "Livre fantôme", "publicationYear": 2000, "authorId": 99, "themeId": 1}
```

Réponse : **HTTP 404**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Auteur introuvable : 99",
  "timestamp": "2026-12-16T08:30:11.512926Z"
}
```

## Écriture sans token (401)

```http
POST /api/books
Content-Type: application/json

{"title": "Le Messie de Dune", "publicationYear": 1969, "authorId": 1, "themeId": 1}
```

Réponse : **HTTP 401**

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentification requise",
  "timestamp": "2026-12-16T08:30:11.549308Z"
}
```

## Suppression par un USER (403)

```http
DELETE /api/books/1
Authorization: Bearer <token reader>
```

Réponse : **HTTP 403**

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Accès interdit",
  "timestamp": "2026-12-16T08:30:11.554308400Z"
}
```

## Thème déjà existant (409)

```http
POST /api/themes
Authorization: Bearer <token admin>
Content-Type: application/json

{"name": "Science-fiction"}
```

Réponse : **HTTP 409**

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Le thème existe déjà : Science-fiction",
  "timestamp": "2026-12-16T08:30:11.564709100Z"
}
```

## Mauvais mot de passe (401)

```http
POST /api/auth/login
Content-Type: application/json

{"username": "admin", "password": "mauvais"}
```

Réponse : **HTTP 401**

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Identifiants invalides",
  "timestamp": "2026-12-16T08:30:11.693049400Z"
}
```
