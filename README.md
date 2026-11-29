# Flight Service (Microservice 1 - Reservation de vol)

Quarkus 2.13 (Java 17) + PostgreSQL, meme style que les tutos du prof (`05-orchestration-saga/barista`).
Une seule table `vols` : `id` (UUID), `numero_vol`, `sieges_disponibles`. CRUD + pagination.

## Lancer en mode developpement (comme dans les tutos)
    docker compose up -d db pgadmin
    ./mvnw compile quarkus:dev

## Lancer tout dans Docker (service + PostgreSQL + pgAdmin)
    ./mvnw package
    docker compose up --build

- Swagger : http://localhost:8081/q/swagger-ui
- Sante   : http://localhost:8081/q/health
- pgAdmin : http://localhost:5050 (pgadmin4@pgadmin.org / azerty), nouveau serveur : hote `db`, port 5432, base flight_db, utilisateur postgres, mot de passe azerty

Remarque : `quarkus.hibernate-orm.database.generation=drop-and-create` recree la table et recharge
`import.sql` (4 vols de depart) a chaque demarrage, comme dans les tutos.

## Endpoints
| Methode | URI | Role | Succes |
|---|---|---|---|
| POST | /api/vols | Ajouter un vol | 201 + Location |
| GET | /api/vols?page=0&size=2&sort=numeroVol,asc | Lister (pagine) | 200 |
| GET | /api/vols/{volId} | Consulter | 200 |
| PUT | /api/vols/{volId} | Modifier | 200 |
| DELETE | /api/vols/{volId} | Supprimer | 204 |

Corps JSON : `{"numeroVol":"TU900","siegesDisponibles":100}`

Reponse d'une liste : `{"content":[...],"page":0,"size":2,"totalElements":4,"totalPages":2}`

Erreurs : 400 (donnees invalides, UUID mal forme, page/size/sort invalides), 404 (vol introuvable),
409 (numero de vol deja utilise), 500 (message neutre). Format commun : date, code, type, message, uri.
