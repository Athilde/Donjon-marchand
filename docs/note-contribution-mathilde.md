# Note de contribution Mathilde SIMONIN

## Contributions réalisées

Dans le projet *Donjon du Marchand*, ma contribution a porté sur la sécurité,
le backend et le frontend :

- Rédaction d'issues Git pour décrire et découper les besoins.
- Ajout de Spring Security et configuration d'utilisateurs en mémoire, dont
  Dragan avec le rôle `MARCHAND`.
- Protection d'une route de test et vérification des réponses `401`
  (utilisateur non authentifié) et `403` (rôle insuffisant).
- Vérifications manuelles de sécurité : une requête sans session est rejetée
  : `401`, une requête sans jeton CSRF est rejetée, et CORS bloque l'accès à la réponse depuis une origine non autorisée.
- Développement du catalogue d'objets : repository, service et contrôleur REST
  pour lister, créer, modifier et supprimer (`GET`, `POST`, `PUT`, `DELETE`).
- Modélisation des commandes et de leurs lignes, puis réalisation du repository, du service et du contrôleur REST. La création et la consultation renvoient la commande avec ses lignes dans le JSON.
- Mise en place d'une pipeline GitHub Actions qui lance les tests Maven à chaque pull request.
- Réalisation des pages de connexion et du catalogue avec React, chargement des objets via `fetch` et `async/await`, gestion du cookie de session et du jeton CSRF pour la connexion, et mise en forme CSS selon BEM.
- Ajout de Bean Validation aux DTO de création d'objet et de commande, d'un
  gestionnaire renvoyant les erreurs en JSON, et de tests unitaires des deux
  services avec Mockito.

## Décisions techniques et difficultés rencontrées

- **Découpage du besoin :** les issues Git rendent les tâches et leur périmètre visibles pour le groupe. Le découpage aide à transformer des fonctionnalités
  générales en changements réalisables et vérifiables.
- **Architecture en couches :** repository, service et contrôleur séparent
  persistance, règles applicatives et échanges HTTP. Cette séparation évite de
  concentrer toute la logique dans les endpoints et facilite les tests et les
  évolutions.
- **Nom `Item` :** choisi pour l'entité et le repository afin d'éviter la
  confusion entre le terme métier `Objet` et `Object`, la classe racine de Java.
- **Utilisateurs en mémoire et contrôle d'accès :** ce choix permet de tester la sécurité sans ajouter une persistance des comptes. Une difficulté était de
  différencier une absence d'authentification (`401`) d'un rôle insuffisant
  (`403`) ; les deux cas ont été vérifiés séparément sur la route protégée.
- **Commande et lignes liées :** chaque ligne référence un objet et une quantité, et est créée avec sa commande. Cette relation permet de persister l'ensemble cohérent et de construire une réponse JSON contenant le détail de la commande en un seul appel.
- **Pipeline de tests :** l'exécution Maven à chaque pull request apporte un
  contrôle régulier contre les régressions. La configuration des identifiants
  dans le workflow évite de les inscrire dans le code.
- **Validation des DTO :** les champs requis sont contrôlés à l'entrée de l'API, avant d'appeler les services, afin de rejeter les requêtes incomplètes.
- **Gestion des exceptions :** un gestionnaire commun traduit les erreurs métier et de validation en statuts HTTP et messages JSON cohérents, que le front peut afficher.
- **Tests des services :** les repositories sont mockés avec Mockito pour isoler la logique métier de la base. Chaque service est testé sur un cas nominal, une limite et une erreur.
- **React, React Router et Vite :** React facilite la création des pages en
  composants, React Router permet de passer de la connexion au catalogue sans
  recharger l'application, et Vite lance le front et prépare son build avec peu de configuration.
- **`fetch` et `async/await` :** ces outils permettent de comprendre les échanges HTTP sans ajouter de bibliothèque de requêtes.
- **Session, CORS et CSRF :** `credentials: "include"` laisse le navigateur
  transmettre le cookie de session. Comme le front et le back utilisent des
  ports différents, CORS doit autoriser leur communication avec les cookies.
  Le jeton CSRF est récupéré puis envoyé avec le `POST /login` pour protéger
  l'authentification contre les requêtes intersites non autorisées.
- **CSS BEM :** les noms de blocs, éléments et modificateurs clarifient les
  classes. La séparation entre styles communs et styles propres aux pages limite les conflits et facilite les changements.

Cette contribution couvre plusieurs étapes du projet, de la formalisation du
besoin au développement du backend et du frontend, à la sécurité et aux tests.
