# Ecoreno

Application interne de suivi des demandes de rénovation énergétique
(isolation, chauffage, ventilation, menuiseries). Les employés gèrent des
clients et des demandes de rénovation qui suivent un workflow de statuts. C'est un exercice de formation en développement full-stack orienté sur le back-end et Java.

## Stack
- Java 25, Spring Boot 4.2, Maven 
- Spring MVC + Thymeleaf (interface web) et API REST JSON sous `/api/**`
- Spring Data JPA + PostgreSQL 18, migrations Flyway
- Spring Security : session + formulaire pour le web, JWT (OAuth2 Resource Server, HS256) pour l'API
- JUnit 5, Mockito, AssertJ, MockMvc, spring-security-test

## Commandes
- Lancer l'app : `./mvnw spring-boot:run`
  (Docker requis : Postgres démarre automatiquement via `compose.yaml`)
- Tous les tests : `./mvnw test` 
- Nécessite un JDK 25 : avec une version inférieure, la compilation échoue

## Architecture
- Organisation par couche : `controller`, `service`, `repository`, `model`, `dto`, `exception`, `configuration`
- Controllers fins : la logique métier et les contrôles de droits vont dans les services
- Controllers REST préfixés `Api*`, les autres renvoient des vues Thymeleaf
- L'API ne renvoie jamais d'entité JPA : toujours un DTO (`record`)

## Conventions
- Code en anglais ; URLs, messages et textes affichés en français
- Injection par constructeur, pas de Lombok
- Montants en `BigDecimal`
- Enums persistés en `STRING`, avec un libellé français pour l'affichage
- Erreurs API : une exception métier par cas, gérée dans `ApiExceptionHandler`, réponse JSON `ErrorResponse`

## Règles métier
- Les transitions de statut d'une demande sont définies dans l'enum `Status` : toujours passer par elles
- Les droits (responsable, ADMIN) sont vérifiés dans les services

## Sécurité
- Nouvelle route publique = à déclarer explicitement dans `SecurityConfig`
- Pas de secret en dur : variables d'environnement

## Base de données
- Schéma géré uniquement par Flyway (`ddl-auto=validate`)
- Ne jamais modifier une migration existante : en créer une nouvelle
- Ajouter une valeur à un enum implique une migration (contraintes `CHECK` en base)

## Tests
- Services : tests unitaires avec Mockito
- Controllers : `@WebMvcTest` + MockMvc, en important la config de sécurité
- Nouvelle fonctionnalité = tests du cas nominal et des cas d'erreur
- `./mvnw test` doit passer avant de considérer une tâche terminée

## Git
- Travail sur une branche que tu créer en plus 
- Commits en anglais, à l'impératif, petits et ciblés

## À ne pas faire
- Ajouter une dépendance dans `pom.xml` sans le demander
- Modifier `mvnw`, `mvnw.cmd` ou `.mvn/`
- Committer ou pousser sans qu'on le demande
- Mettre de la logique métier ou des contrôles de droits dans les controllers