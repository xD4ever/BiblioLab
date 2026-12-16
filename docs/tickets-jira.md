# Découpage Jira — projet BiblioLab (clé LIB)

Projet Jira : modèle Scrum ou Kanban, nommé **BiblioLab**, clé **LIB**.
Colonnes du tableau : **À faire → En cours → En revue → Terminé**.

> Jira numérote `LIB-1`, `LIB-2`… sans zéro initial. Le TD écrit `LIB-01` pour la lisibilité :
> utilisez toujours la clé réellement affichée par Jira dans les branches, commits et PR.

| Colonne | Quand y déplacer le ticket ? | Lien avec Git |
|---|---|---|
| À faire | Titre, critères et estimation renseignés | Pas encore de branche |
| En cours | Le travail commence | Branche créée depuis `develop` |
| En revue | La Pull Request est ouverte vers `develop` | La clé du ticket figure dans le titre de la PR |
| Terminé | PR approuvée et fusionnée, critères vérifiés | Branche supprimée après le merge |

## Epic « Socle BiblioLab » (LIB-01 à LIB-07)

| Ticket | Travail | Critère d'acceptation | Branche |
|---|---|---|---|
| LIB-01 | Initialiser le dépôt et documenter le besoin | README, architecture et wireframe présents | `docs/LIB-01-project-documentation` |
| LIB-02 | Créer les tables et les données SQL | Le SELECT avec JOIN retourne Dune et Fondation | `feat/LIB-02-database` |
| LIB-03 | Générer Spring Boot Maven et créer /api/hello | GET /api/hello retourne 200 et « Hello BiblioLab » | `feat/LIB-03-spring-boot-hello` |
| LIB-04 | Mapper les entités et exposer GET /api/books | L'API renvoie les deux livres avec auteur et thème | `feat/LIB-04-list-books` |
| LIB-05 | Initialiser Vue + Vuetify et créer ListeLivres | La page affiche les données d'un tableau local | `feat/LIB-05-vue-booklist` |
| LIB-06 | Connecter le frontend à l'API | La page affiche les données SQL et gère chargement / erreur | `feat/LIB-06-connect-api` |
| LIB-07 | Finaliser les tests et la documentation | README à jour, PR relue, application démontrable | `docs/LIB-07-finalize-socle` |

## Epic « Phase 2 — aller plus loin » (LIB-08 à LIB-15)

| Ticket | Travail | Critère d'acceptation | Branche |
|---|---|---|---|
| LIB-08 | Configurer Lombok et refactorer entités et injection (étape I) | `./mvnw clean compile` OK ; aucun getter/setter écrit à la main ; injection par constructeur | `refactor/LIB-08-lombok` |
| LIB-09 | Compléter repositories, DTO, mapper et services (étapes J et K) | Le Service ne renvoie que des DTO ; aucune entité JPA dans les réponses | `feat/LIB-09-dto-mapper-services` |
| LIB-10 | Centraliser la gestion des erreurs (étape K) | 404, 400 et 409 renvoient le JSON d'erreur du contrat | `feat/LIB-10-error-handling` |
| LIB-11 | Exposer le CRUD /api/books et /api/themes (étape L) | Les routes du tableau de l'étape L répondent avec les bons codes HTTP | `feat/LIB-11-crud-api` |
| LIB-12 | Authentification JWT : login, filtre, règles d'accès (étape M) | POST sans token → 401 ; DELETE avec reader → 403 ; DELETE avec admin → 204 | `feat/LIB-12-jwt-login` |
| LIB-13 | Tests unitaires Service, Controller, JWT et Auth (étape N) | `./mvnw test` : tous les tests passent | `test/LIB-13-unit-tests` |
| LIB-14 | Écran de connexion Vue (étape O) | Connexion, affichage de l'utilisateur, déconnexion, message d'erreur clair | `feat/LIB-14-vue-login` |
| LIB-15 | Finaliser la phase 2 : documentation et démonstration | README à jour, PR develop → main relue, scénarios démontrés | `docs/LIB-15-finalize-phase-2` |

## Modèle de ticket

```
Titre : Exposer GET /api/books
Type : Story      Epic : Socle BiblioLab      Estimation : 3

Description
En tant que développeur frontend, je veux appeler GET /api/books
afin d'afficher le catalogue de livres.

Critères d'acceptation
- Étant donné 2 livres en base, quand j'appelle GET /api/books,
  alors je reçois 200 et 2 objets conformes au contrat JSON.
- Étant donné une base indisponible, alors je reçois une erreur lisible
  (pas de trace Java dans la réponse).

Definition of Done  [ ] Tests passent  [ ] PR relue  [ ] README à jour  [ ] Critères vérifiés
```
