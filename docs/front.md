# Documentation du front

## Connexion

- Adresse: `/login`
- Gabarit: `login.html`
- Rôle: Permet de se connecter à l'application pour pouvoir accéder à toutes ses fonctionnalités.
- Actions possibles: Remplis les champs `Email` et `Mot de passe` et appuie sur le bouton `Se connecter`. Si identifiants valides redirection sur la page de liste de demande sinon message d'erreur `Email ou mot de passe incorrect.`.

## Liste des demandes

- Adresse: `/`
- Gabarit: `renovationRequests.html`
- Rôle: Afficher toute la liste des demandes enregistrées en base de données et permettre de la filtrer.
- Actions possibles: Filtrer la liste selon le type de rénovation ou le statut, accéder au détail d'une demande en cliquant sur une référence et ouvrir la page de création en cliquant sur le bouton `Créer une nouvelle demande`.

## Création d'une demande

- Adresse: `/demandes/nouvelle`
- Gabarit: `newRenovationRequest.html`
- Rôle: Créer une nouvelle demande de rénovation.
- Actions possibles: Pour créer une nouvelle demande, on doit choisir le client concerné dans une liste déroulante, le type de rénovation sur le même principe, et enfin remplir une description. On peut enregistrer cette demande avec le bouton `Créer` ou revenir à la liste avec le bouton `Retour à la liste`, sans rien enregistrer.

## Détails d'une demande

- Adresse: `/demandes/{id}`
- Gabarit: `renovationRequestById.html`
- Rôle: Afficher les détails d'une demande de rénovation et pouvoir la modifier si on est l'employé responsable de cette demande ou l'admin. 
- Actions possibles: On peut retourner à la liste avec le bouton `Retour à la liste`. On peut aussi modifier le statut, la description, le montant estimé et, si on est l'admin, réassigner la demande à un autre employé. Pour finir, on enregistre les modifications avec le bouton `Enregistrer`.