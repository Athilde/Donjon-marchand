# Note de contribution Mathilde SIMONIN

## Contributions réalisées

Dans le projet *Donjon du Marchand*, ma contribution a porté sur la sécurité et le développement du backend :

- Rédaction d'issues Git pour décrire et découper les besoins.
- Ajout de Spring Security et configuration d'utilisateurs en mémoire, dont
  Dragan avec le rôle `MARCHAND`.
- Protection d'une route de test et vérification des réponses `401`
  (utilisateur non authentifié) et `403` (rôle insuffisant).
- Développement du catalogue d'objets : repository, service et contrôleur REST
  pour lister, créer, modifier et supprimer (`GET`, `POST`, `PUT`, `DELETE`).
- Modélisation des commandes et de leurs lignes, puis réalisation du repository,
  du service et du contrôleur REST. La création et la consultation renvoient la
  commande avec ses lignes dans le JSON.
- Mise en place d'une pipeline GitHub Actions qui lance les tests Maven à chaque
  pull request.

## Décisions techniques et difficultés rencontrées

- **Découpage du besoin :** les issues Git rendent les tâches et leur périmètre
  visibles pour le groupe. Le découpage aide à transformer des fonctionnalités
  générales en changements réalisables et vérifiables.
- **Architecture en couches :** repository, service et contrôleur séparent
  persistance, règles applicatives et échanges HTTP. Cette séparation évite de
  concentrer toute la logique dans les endpoints et facilite les tests et les
  évolutions.
- **Nom `Item` :** choisi pour l'entité et le repository afin d'éviter la
  confusion entre le terme métier `Objet` et `Object`, la classe racine de Java.
- **Utilisateurs en mémoire et contrôle d'accès :** ce choix permet de tester la
  sécurité sans ajouter une persistance des comptes. Une difficulté était de
  différencier une absence d'authentification (`401`) d'un rôle insuffisant
  (`403`) ; les deux cas ont été vérifiés séparément sur la route protégée.
- **Commande et lignes liées :** chaque ligne référence un objet et une quantité,
  et est créée avec sa commande. Cette relation permet de persister l'ensemble
  cohérent et de construire une réponse JSON contenant le détail de la commande
  en un seul appel.
- **Pipeline de tests :** l'exécution Maven à chaque pull request apporte un
  contrôle régulier contre les régressions. La configuration des identifiants
  dans le workflow évite de les inscrire dans le code.

Cette contribution couvre plusieurs étapes du backend, de la formalisation du
besoin aux endpoints, à la sécurité et aux tests automatisés.
