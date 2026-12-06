# Note de contribution Mathilde SIMONIN

## Contributions réalisées

Dans le projet *Donjon du Marchand*, ma contribution a porté sur la sécurité,
le backend et le frontend :

- Rédaction d'issues Git pour décrire et découper les besoins.
- Ajout de Spring Security et configuration d'utilisateurs en mémoire, dont
  Dragan avec le rôle `MARCHAND`. [Issue 4](https://github.com/Athilde/Donjon-marchand/issues/4). [Pull Request 13](https://github.com/Athilde/Donjon-marchand/pull/13)
- Protection d'une route de test et vérification des réponses `401`
  (utilisateur non authentifié) et `403` (rôle insuffisant).
- Modélisation de l'entité `Item` (nom, description, prix, stock et disponibilité), puis développement du catalogue avec repository, service et contrôleur REST pour lister, créer, modifier et supprimer (`GET`, `POST`, `PUT`, `DELETE`). [Issue 6](https://github.com/Athilde/Donjon-marchand/issues/6) [Pull Request 19](https://github.com/Athilde/Donjon-marchand/pull/19)
- Écriture de tests unitaires pour `ItemService` et `PurchaseService`, avec Mockito. [Issue 10](https://github.com/Athilde/Donjon-marchand/issues/10) [Pull Request 34](https://github.com/Athilde/Donjon-marchand/pull/34)
- Mise en place d'une pipeline GitHub Actions qui lance les tests Maven à chaque pull request. [Issue 15](https://github.com/Athilde/Donjon-marchand/issues/15)[Pull request 16](https://github.com/Athilde/Donjon-marchand/pull/16)
- Réalisation des pages de connexion et du catalogue avec React, chargement des objets via `fetch` et `async/await`, gestion du cookie de session et du jeton CSRF pour la connexion, et mise en forme CSS selon BEM. [Issue 8 : front](https://github.com/Athilde/Donjon-marchand/issues/8) [Pull Request 29 : front](https://github.com/Athilde/Donjon-marchand/pull/29)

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
- **Modélisation de `PurchaseLine` (ligne de commande) :** chaque ligne relie
  une commande à un objet et conserve la quantité ainsi que le prix unitaire au moment de l'achat. Le détail et le prix de la commande restent ainsi cohérents même si le prix de l'objet change ensuite.
- **Pipeline de tests :** l'exécution Maven à chaque pull request apporte un
  contrôle régulier contre les régressions. La configuration des identifiants
  dans le workflow évite de les inscrire dans le code.
- **Tests unitaires avec Mockito :** les repositories sont simulés pour isoler
  la logique des services et tester leurs cas nominaux, limites et erreurs sans
  dépendre d'une base de données.
- **React et Vite :** React facilite la création des pages en
  composants et Vite lance le front et prépare son build avec peu de configuration.
- **`fetch` et `async/await` :** ces outils permettent de comprendre les échanges HTTP sans ajouter de bibliothèque de requêtes.
- **Authentification entre le front et l'API :** pour le parcours React, les
  identifiants sont envoyés à `/login` et Spring Security gère une session,
  transmise ensuite par cookie. Ce choix évite de stocker un jeton
  d'authentification côté front ; les routes restent protégées par rôle.
- **Session, CORS et CSRF :** `credentials: "include"` laisse le navigateur
  transmettre le cookie de session. Comme le front et le back utilisent des
  ports différents, CORS doit autoriser leur communication avec les cookies.
  Le jeton CSRF est récupéré puis envoyé avec le `POST /login` pour protéger
  l'authentification contre les requêtes intersites non autorisées.
- **Stratégie de validation :** Bean Validation contrôle les DTO de création à
  l'entrée de l'API, avant l'appel aux services. Le gestionnaire d'exceptions
  transforme les erreurs en réponses JSON compréhensibles par le front. [Issue 9](https://github.com/Athilde/Donjon-marchand/issues/9) [Pull Request 33](https://github.com/Athilde/Donjon-marchand/pull/33)
- **CSS BEM :** les noms de blocs, éléments et modificateurs clarifient les
  classes. La séparation entre styles communs et styles propres aux pages limite
  les conflits et facilite les changements.

Cette contribution couvre plusieurs étapes du projet, de la formalisation du
besoin au développement du backend et du frontend, à la sécurité et aux tests.
