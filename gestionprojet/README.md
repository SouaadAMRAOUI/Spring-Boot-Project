# Gestion de projets Agile - Étape 1 : Product Backlog

Spring Boot 3 / Java 17 / MySQL. Modèles construits avec le pattern Builder (Lombok).

## Lancer
1. Créer/avoir MySQL en marche, puis modifier `spring.datasource.password` dans `src/main/resources/application.properties`.
2. `mvn spring-boot:run` (la base `agile_db` est créée automatiquement).
3. Activer l'annotation processing de Lombok dans votre IDE.

## Endpoints
- `POST/GET /api/projets`, `GET /api/projets/{id}`
- `POST/GET/PUT/DELETE /api/product-backlogs[/{id}]`
- `POST/GET/PUT/DELETE /api/product-backlogs/{backlogId}/epics[/{epicId}]`
- `POST/GET/PUT/DELETE /api/product-backlogs/{backlogId}/user-stories[/{usId}]`
- `GET  .../user-stories?priorite=MUST_HAVE&status=TODO&epicId=1`  (filtre + tri)
- `PATCH .../user-stories/{usId}/priorite`  body: `{"priorite":"COULD_HAVE"}`

## Ordre de test (Postman)
1. POST /api/projets  `{"titre":"Gestion Agile","description":"Mini-projet","dateDebut":"2026-12-01","dateFin":"2027-03-01"}`
2. POST /api/product-backlogs  `{"nom":"Backlog Gestion Agile","projetId":1}`
3. POST /api/product-backlogs/1/epics  `{"titre":"Authentification","description":"Inscription et connexion"}`
4. POST /api/product-backlogs/1/user-stories  `{"titre":"Connexion","enTantQue":"utilisateur","jeVeux":"me connecter","afinDe":"accéder à mon espace","priorite":"MUST_HAVE","storyPoints":5,"epicId":1}`
5. GET /api/product-backlogs/1/user-stories?priorite=MUST_HAVE&epicId=1
6. PATCH /api/product-backlogs/1/user-stories/1/priorite  `{"priorite":"COULD_HAVE"}`
7. DELETE /api/product-backlogs/1/user-stories/1

## Étapes suivantes
User, Sprint, SprintBacklog, Tache, AffectationProjet, endpoints TestAcceptation, Spring Security (JWT).
