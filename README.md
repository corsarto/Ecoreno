# EcoRéno

Application web interne pour suivre les demandes de rénovation énergétique des clients d'EcoRéno, de leur réception jusqu'à leur traitement. Elle remplace le tableur partagé utilisé jusqu'ici.

Ce projet est un MVP développé avec Spring Boot et PostgreSQL.

## Fonctionnalités

- Création, consultation et mise à jour des demandes de rénovation
- Suivi du cycle de vie d'une demande (workflow de statuts)
- Rattachement de chaque demande à un client et à un employé responsable
- Recherche et filtres par statut et par type de travaux
- Règles d'accès : un employé ne modifie que ses propres demandes

## Prérequis

- Java 25
- Docker (démarré)

## Installation

```bash
git clone https://github.com/corsarto/Ecoreno.git
cd Ecoreno
```

- Copier `.env.example` en `.env` puis remplacer les trois valeurs, avec au moins 32 caractères pour la clé JWT.

## Lancement

```bash
./mvnw spring-boot:run
```

- La base PostgreSQL démarre automatiquement avec Docker.
- L'application est disponible sur http://localhost:8080.
- Documentation de l'API Swagger sur http://localhost:8080/swagger-ui/index.html.

- Compte de démo Admin : `matt@ecoreno.test` / mot de passe fourni en fichier texte
- Compte de démo Employé : `john@ecoreno.test` / mot de passe fourni en fichier texte

## Tests

```bash
./mvnw test
```

## Choix techniques

- PostgreSQL avec Docker : Je développe sur la même base que pour une potentielle production et Docker permet que la base démarre pareil pour tout le monde.

- Flyway : Les tables et les données de démonstration sont créées automatiquement au démarrage, donc tout le monde a la même base.

- Thymeleaf : Le projet impose des vues Spring sans framework JavaScript.

- API REST : Un controller pour les vues, le rest controller pour les endpoints API, et un seul service pour les deux, pour ne pas répéter les règles.

- Session et JWT : Sur le site, on reste connecté à la session grâce au cookie, que le navigateur renvoie tout seul. Du côté de l'API, on génère un token de connexion pour s'identifier, et on le transmet à chaque requête.

## Limites et pistes

- Filtres : Dans le service `RenovationRequestService`, je gère les filtres avec des `if`. Si on ajoute un autre critère, il faudra encore plus de `if` pour un simple filtrage. On pourrait faire une seule requête avec des filtres optionnels.

- Liste des demandes : L'application fait des requêtes en plus pour charger les clients et les responsables, ce qui ralentira la page quand il y aura beaucoup de demandes. On pourrait tout récupérer en une seule requête (`JOIN FETCH`).

- Références : Si deux demandes sont créées en même temps, elles reçoivent le même numéro et la deuxième échoue. On pourrait laisser la base de données gérer le compteur de références.

- Documentation de l'API publique : Je l'ai rendue publique pour faciliter la lecture par quelqu'un d'autre. Elle montre seulement la structure de l'API : les endpoints demandent toujours un token. En production, je l'aurais gardée pour l'entreprise, avec une connexion pour y accéder.