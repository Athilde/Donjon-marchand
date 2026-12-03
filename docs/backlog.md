# Backlog — Le Donjon du Marchand

Ce fichier est un récapitulatif du backlog. Chaque user story ci-dessous correspond à une issue GitHub.

- **Rôles** : `MARCHAND` (gère la boutique), `AVENTURIER` (passe des commandes)
- **Objet en vente** : un objet existe dans l'inventaire du marchand et peut être retiré puis remis en vente (champ `enVente`) sans être supprimé
- **Statuts de commande** : `EN_ATTENTE` → `PRÊTE` → `LIVRÉE`, ou `ANNULÉE`
- **Codes d'erreur communs** : `400` données invalides, `401` non connecté, `403` rôle insuffisant, `404` introuvable, `409` conflit métier

| ID | User story | Issue | Points | Assignée à |
|----|------------|-------|--------|------------|
| US-01 | Ajouter un objet à l'inventaire | # | | |
| US-02 | Consulter l'étal du marchand | # | | |
| US-03 | Modifier un objet | # | | |
| US-04 | Supprimer un objet | # | | |
| US-05 | Retirer ou remettre un objet en vente | # | | |
| US-06 | Passer une commande | # | | |
| US-07 | Consulter mes commandes | # | | |
| US-08 | Traiter une commande | # | | |
| US-09 | Annuler une commande | # | | |

---

## US-01 · Ajouter un objet à l'inventaire

**Labels** : user-story, objet

### Récit

**En tant que** Marchand
**je veux** ajouter un nouvel objet à mon inventaire (nom, description (facultative), prix en pièces d'or, stock)
**afin de** le proposer aux aventuriers qui passent dans ma boutique

### Critères d'acceptation

- [ ] **Étant donné** que je suis connecté en tant que Marchand, **quand** j'envoie « Épée runique, 150 po, stock 3 », **alors** l'objet est créé et la réponse est `201 Created` avec son identifiant
- [ ] **Étant donné** un objet envoyé sans description, **quand** je le crée, **alors** la réponse est `201 Created` et la description vaut `null`
- [ ] **Étant donné** un prix négatif, un stock négatif ou un nom vide, **quand** j'envoie l'objet, **alors** la réponse est `400 Bad Request` avec un message indiquant le champ invalide
- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** j'essaie d'ajouter un objet, **alors** la réponse est `403 Forbidden`
- [ ] **Étant donné** que je ne suis pas connecté, **quand** j'essaie d'ajouter un objet, **alors** la réponse est `401 Unauthorized`

### Détails techniques

- Endpoint : `POST /api/objets`
- Rôle requis : `MARCHAND`

## US-02 · Consulter l'étal du marchand

**Labels** : user-story, objet

### Récit

**En tant qu'** Aventurier
**je veux** voir la liste des objets en vente avec leur prix et leur stock, et le détail d'un objet
**afin de** choisir mon équipement avant de partir en quête

### Critères d'acceptation

- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** je demande la liste des objets, **alors** je reçois `200 OK` avec le nom, le prix et le stock de chaque objet **en vente** uniquement
- [ ] **Étant donné** que je suis connecté en tant que Marchand, **quand** je demande la liste des objets, **alors** je reçois tout l'inventaire, objets en vente ou non, et je peux filtrer avec `?enVente=true` ou `?enVente=false`
- [ ] **Étant donné** un objet en vente, **quand** je demande son détail par son identifiant, **alors** je reçois `200 OK` avec toutes ses informations
- [ ] **Étant donné** un objet retiré de la vente, **quand** un Aventurier demande son détail, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** un identifiant qui n'existe pas, **quand** je demande son détail, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** que je ne suis pas connecté, **quand** je demande la liste, **alors** la réponse est `401 Unauthorized`

### Détails techniques

- Endpoints : `GET /api/objets`, `GET /api/objets/{id}`
- Rôle requis : `ROLE_AVENTURIER` ou `ROLE_MARCHAND`

## US-03 · Modifier un objet

**Labels** : user-story, objet

### Récit

**En tant que** Marchand
**je veux** modifier le prix, la description ou le stock d'un objet
**afin de** suivre les arrivages et les cours du marché

### Critères d'acceptation

- [ ] **Étant donné** un objet existant, **quand** je change son prix de 150 à 120 po, **alors** la réponse est `200 OK` et la liste affiche le nouveau prix
- [ ] **Étant donné** des données invalides (prix ou stock négatif, nom vide), **quand** j'envoie la modification, **alors** la réponse est `400 Bad Request` et l'objet n'est pas modifié
- [ ] **Étant donné** un identifiant qui n'existe pas, **quand** j'envoie la modification, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** j'essaie de modifier un objet, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `PUT /api/objets/{id}`
- Rôle requis : `ROLE_MARCHAND`

## US-04 · Supprimer un objet

**Labels** : user-story, objet

### Récit

**En tant que** Marchand
**je veux** supprimer définitivement un objet de mon inventaire
**afin de** corriger un objet créé par erreur

### Critères d'acceptation

- [ ] **Étant donné** un objet qui n'a jamais été commandé, **quand** je le supprime, **alors** la réponse est `204 No Content` et il disparaît de l'inventaire
- [ ] **Étant donné** un objet présent dans au moins une commande, quel que soit son statut, **quand** je le supprime, **alors** la réponse est `409 Conflict` avec un message conseillant de le retirer de la vente (US-05), et l'objet est conservé
- [ ] **Étant donné** un identifiant qui n'existe pas, **quand** je le supprime, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** j'essaie de supprimer un objet, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `DELETE /api/objets/{id}`
- Rôle requis : `ROLE_MARCHAND`

## US-05 · Retirer ou remettre un objet en vente

**Labels** : user-story, objet

### Récit

**En tant que** Marchand
**je veux** retirer un objet de la vente puis l'y remettre plus tard, sans le supprimer
**afin d'**adapter mon étal aux saisons (pas d'Épée de feu en été, mais de retour en hiver) sans recréer mes objets

### Critères d'acceptation

- [ ] **Étant donné** une Épée de feu en vente, **quand** je la retire de la vente, **alors** la réponse est `200 OK` et elle n'apparaît plus dans l'étal des aventuriers
- [ ] **Étant donné** un objet retiré de la vente, **quand** je consulte mon inventaire, **alors** il y figure toujours avec son prix, son stock et son identifiant
- [ ] **Étant donné** un objet retiré de la vente, **quand** je le remets en vente, **alors** il réapparaît dans l'étal avec le même identifiant, le même prix et le même stock
- [ ] **Étant donné** des commandes passées sur un objet, **quand** je le retire de la vente, **alors** ces commandes et leur historique ne sont pas modifiés
- [ ] **Étant donné** un identifiant qui n'existe pas, **quand** je change son statut de vente, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** j'essaie de retirer un objet de la vente, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `PATCH /api/objets/{id}/vente`, corps `{ "enVente": false }` ou `{ "enVente": true }`
- Rôle requis : `ROLE_MARCHAND`
- Modèle : champ `boolean enVente` dans l'entité `Objet`, à `true` par défaut à la création

## US-06 · Passer une commande

**Labels** : user-story, commande

### Récit

**En tant qu'**Aventurier
**je veux** commander un ou plusieurs objets en indiquant la quantité voulue
**afin de** m'équiper avant de partir en quête

### Critères d'acceptation

- [ ] **Étant donné** une Potion de soin en stock (10 unités), **quand** j'en commande 2, **alors** la commande est créée (`201 Created`) avec le statut `EN_ATTENTE`, le total est calculé et le stock passe à 8
- [ ] **Étant donné** une quantité demandée supérieure au stock, **quand** je passe la commande, **alors** la réponse est `409 Conflict` et le stock ne change pas
- [ ] **Étant donné** une quantité nulle ou négative, **quand** je passe la commande, **alors** la réponse est `400 Bad Request`
- [ ] **Étant donné** un objet retiré de la vente, **quand** je le commande, **alors** la réponse est `409 Conflict` et aucune commande n'est créée
- [ ] **Étant donné** un objet qui n'existe pas, **quand** je le commande, **alors** la réponse est `404 Not Found`
- [ ] **Étant donné** que je suis connecté en tant que Marchand, **quand** j'essaie de passer une commande, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `POST /api/commandes`
- Rôle requis : `ROLE_AVENTURIER`

## US-07 · Consulter mes commandes

**Labels** : user-story, commande

### Récit

**En tant qu'**Aventurier
**je veux** voir l'historique et le statut de mes commandes
**afin de** savoir quand récupérer mon équipement

### Critères d'acceptation

- [ ] **Étant donné** que j'ai passé des commandes, **quand** je consulte mes commandes, **alors** je reçois `200 OK` avec, pour chacune, les objets, le total et le statut
- [ ] **Étant donné** la commande d'un autre aventurier, **quand** je demande son détail, **alors** la réponse est `403 Forbidden` (ou `404 Not Found`, à choisir en groupe)
- [ ] **Étant donné** que je suis connecté en tant que Marchand, **quand** je consulte les commandes, **alors** je vois les commandes de tous les aventuriers

### Détails techniques

- Endpoints : `GET /api/commandes`, `GET /api/commandes/{id}`
- Rôle requis : `ROLE_AVENTURIER` (ses commandes) ou `ROLE_MARCHAND` (toutes)

## US-08 · Traiter une commande

**Labels** : user-story, commande

### Récit

**En tant que** Marchand
**je veux** faire avancer le statut d'une commande de `EN_ATTENTE` à `PRÊTE` puis `LIVRÉE`
**afin d'**informer l'aventurier de l'avancement de sa commande

### Critères d'acceptation

- [ ] **Étant donné** une commande `EN_ATTENTE`, **quand** je la passe à `PRÊTE`, **alors** la réponse est `200 OK` et l'aventurier voit le nouveau statut
- [ ] **Étant donné** une commande `LIVRÉE` ou `ANNULÉE`, **quand** j'essaie de changer son statut, **alors** la réponse est `409 Conflict`
- [ ] **Étant donné** une transition qui saute une étape (`EN_ATTENTE` → `LIVRÉE`), **quand** je l'envoie, **alors** la réponse est `409 Conflict`
- [ ] **Étant donné** que je suis connecté en tant qu'Aventurier, **quand** j'essaie de changer un statut, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `PATCH /api/commandes/{id}/statut`
- Rôle requis : `ROLE_MARCHAND`

## US-09 · Annuler une commande

**Labels** : user-story, commande

### Récit

**En tant qu'**Aventurier
**je veux** annuler une commande qui n'a pas encore été préparée
**afin de** changer d'avis si ma quête est reportée

### Critères d'acceptation

- [ ] **Étant donné** une de mes commandes `EN_ATTENTE`, **quand** je l'annule, **alors** son statut passe à `ANNULÉE` et le stock des objets est restitué
- [ ] **Étant donné** une commande `PRÊTE` ou `LIVRÉE`, **quand** j'essaie de l'annuler, **alors** la réponse est `409 Conflict`
- [ ] **Étant donné** la commande d'un autre aventurier, **quand** j'essaie de l'annuler, **alors** la réponse est `403 Forbidden`

### Détails techniques

- Endpoint : `PATCH /api/commandes/{id}/annulation`
- Rôle requis : `ROLE_AVENTURIER` (propriétaire de la commande)
