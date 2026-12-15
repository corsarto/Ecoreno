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
- Docker(démarré)

## Installation

```bash
git clone https://github.com/corsarto/Ecoreno.git
cd Ecoreno
```

## Lancement

```bash
./mvnw spring-boot:run
```

- La base PostgreSQL démarre automatiquement avec Docker.
- L'application est disponible sur http://localhost:8080.

- Compte de démo Admin : `matt@ecoreno.test` / `myPassword`
- Compte de démo Employe : `john@ecoreno.test` / `myPassword`

## Tests

```bash
./mvnw test
```