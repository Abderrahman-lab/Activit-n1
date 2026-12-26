# Activité n°1 : micro-service de gestion de comptes

Micro-service Spring Boot qui gère des comptes bancaires et les expose de trois façons : une API REST, une API Spring Data REST et une API GraphQL.

## Technologies

Java 17, Spring Boot 3.5 (Web, Data JPA, Data REST, GraphQL, Validation), H2, Lombok, springdoc-openapi 2.8.13.

## Lancer le projet

```bash
./mvnw spring-boot:run
```

L'application démarre sur le port 8081 avec quatre comptes de démonstration, enregistrés dans une base H2 en mémoire.

| Interface | Adresse |
|---|---|
| API REST | http://localhost:8081/api/comptes |
| Swagger UI | http://localhost:8081/swagger-ui.html |
| Description OpenAPI | http://localhost:8081/v3/api-docs |
| Spring Data REST | http://localhost:8081/data-rest/comptes |
| GraphiQL | http://localhost:8081/graphiql |
| Console H2 | http://localhost:8081/h2-console (URL JDBC : `jdbc:h2:mem:comptes-db`, utilisateur : `sa`) |

## Structure

```
ma.abderrahman.compteservice
├── entities      entité JPA Compte et projections
├── enums         TypeCompte (COURANT, EPARGNE)
├── repositories  CompteRepository (Spring Data)
├── dto           objets échangés avec les clients
├── mappers       conversion entité / DTO
├── service       couche métier
├── web           contrôleurs REST et GraphQL
├── exceptions    gestion des erreurs REST et GraphQL
└── config        OpenAPI, Spring Data REST, données de démonstration
```

Les contrôleurs REST et GraphQL utilisent la même couche service. Spring Data REST expose directement le repository.

## API REST

| Méthode | Chemin | Rôle |
|---|---|---|
| GET | `/api/comptes` | Lister les comptes (filtre optionnel `?type=EPARGNE`) |
| GET | `/api/comptes/{id}` | Consulter un compte |
| POST | `/api/comptes` | Créer un compte |
| PUT | `/api/comptes/{id}` | Modifier un compte |
| DELETE | `/api/comptes/{id}` | Supprimer un compte |

Exemple de corps pour la création et la modification :

```json
{
  "solde": 5000,
  "devise": "MAD",
  "type": "COURANT"
}
```

Un compte introuvable renvoie une erreur 404 et des données invalides une erreur 400.

## Spring Data REST et projections

| Projection | Champs | Exemple |
|---|---|---|
| `resume` | id, type | `/data-rest/comptes?projection=resume` |
| `solde` | solde, devise | `/data-rest/comptes?projection=solde` |

La recherche par type est disponible sur `/data-rest/comptes/search/byType?type=COURANT`.

## GraphQL

Le schéma se trouve dans `src/main/resources/graphql/schema.graphqls`.

```graphql
query {
  comptes {
    id
    solde
    type
  }
}
```

```graphql
mutation {
  addCompte(compte: { solde: 3000, devise: "MAD", type: EPARGNE }) {
    id
    solde
  }
}
```

Les autres opérations sont `compteById`, `comptesByType`, `updateCompte` et `deleteCompte`.

## Tests

```bash
./mvnw test
```

Les tests couvrent la couche DAO, la couche service, les deux API REST, la documentation OpenAPI et GraphQL.

Pour tester avec Postman, démarrer l'application puis importer `postman/compte-service.postman_collection.json`. Les requêtes d'un dossier sont à exécuter dans l'ordre.
