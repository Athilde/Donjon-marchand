# Note de contribution — Esteban L

Projet : Le Donjon du Marchand — dépôt https://github.com/Athilde/Donjon-marchand

## 1. Ce que j'ai fait

### Environnement, Git et sécurité (chapitres 1 à 3)
- Rédaction et amélioration du `README.md` (prérequis, installation, lancement) et mise à jour du `.gitignore` (`.env`, `target/`, fichiers d'IDE)
- Génération de la clé d'API NVD et stockage dans le `.env` non versionné, avec la clé documentée sans valeur dans `.env.example` (branche `ajout-cle-api`)

### Cadrage agile (chapitre 4)
- Rédaction du backlog `docs/backlog.md` : user stories du CRUD Objet et du CRUD Commande avec critères d'acceptation au format « Étant donné / quand / alors » — PR #17 et #20
- Création du modèle d'issue `.github/ISSUE_TEMPLATE/user-story.md` (récit, critères, détails techniques, estimation, définition de terminé)
- Ajout de la notion de mise en vente (retirer / remettre un objet sans le supprimer) et priorisation MoSCoW des stories

### API REST des commandes (livrable 2) — ticket #7 , PR #21
- Entités `Purchase`, `PurchaseLine` et énumération `PurchaseStatus`
- `PurchaseRepository` et `PurchaseService` (création avec contrôle du stock, liste, détail)
- Exceptions métier : objet introuvable, commande introuvable, objet indisponible, stock insuffisant, quantité invalide
- DTO d'entrée (`CreatePurchaseRequest`, `PurchaseLineRequest`) et de sortie (`PurchaseResponse`, `PurchaseLineResponse`)
- `PurchaseController` (`POST /api/commandes`, `GET /api/commandes`, `GET /api/commandes/{id}`) et règle d'accès dans `SecurityConfiguration`

## 2. Décisions techniques et justification

- **Nom `Purchase` plutôt que `Order`** : `ORDER` est un mot réservé SQL, H2 refuse de créer une table `order`. J'ai écarté `@Table(name = "orders")`, qui crée un décalage entre la classe et la table, et `Commande`, incohérent avec le code en anglais (`Item`). L'URL reste `/api/commandes`, cohérente avec `/api/objets`.
- **Entité d'association `PurchaseLine` plutôt qu'un `@ManyToMany`** : le lien entre une commande et un objet porte des données (quantité et prix), qu'une table de liaison simple ne peut pas stocker.
- **Prix unitaire figé dans `PurchaseLine`** : copié depuis l'objet dans le constructeur, sans setter, et `nullable = false`. Une modification de prix au catalogue ne change pas le montant d'une commande passée (donnée de référence ≠ donnée historisée).
- **Cohérence de la relation bidirectionnelle** : seule `Purchase` peut créer une ligne (`addPurchaseLine(item, quantité)`), le constructeur de `PurchaseLine` n'est pas public et la liste des lignes est renvoyée en lecture seule. Une ligne ne peut donc pas exister hors de sa commande. `cascade = ALL` enregistre les lignes avec la commande : pas de repository pour les lignes.
- **Statut en énumération stockée en texte** (`@Enumerated(EnumType.STRING)`) avec `PENDING` par défaut : un ajout de statut ne décale pas les valeurs déjà en base. Date de création avec `@CreationTimestamp` et `updatable = false` : fixée par le serveur, jamais modifiable par le client.
- **Total calculé, non stocké** : somme des sous-totaux des lignes, pour éviter toute incohérence entre lignes et total.
- **Exceptions métier héritant de `RuntimeException`** plutôt que `ResponseStatusException` : le service ne dépend pas de la couche web, et `@Transactional` n'annule la transaction que sur une exception non vérifiée. Si la troisième ligne d'une commande échoue, le stock déjà décrémenté pour les deux premières est restauré.
- **DTO séparés des entités** : évite la boucle de sérialisation `Purchase` → lignes → `Purchase`, n'expose que les champs utiles et empêche le client d'envoyer un identifiant, une date, un statut ou un prix. Le DTO d'entrée est transmis au service, qui doit parcourir les lignes ; la conversion de sortie reste dans le contrôleur.
- **Rôles** : le cours ne décrit pas qui passe la commande et ne prévoit que Dragan comme utilisateur. Décision du groupe : seuls `MARCHAND` et `ADMIN` sont gérés, le marchand enregistre les commandes des aventuriers de passage, l'espace aventurier est passé en *Could have* (US-10).

## 3. Difficultés rencontrées et résolutions

- **Total de commande faux** : la première version additionnait le prix unitaire sans tenir compte de la quantité (170 po au lieu de 190 pour 1 épée à 150 et 2 potions à 20). Corrigé en sommant le sous-total de chaque ligne.
- **Mauvaise exception** : la consultation d'une commande inexistante levait « objet introuvable » (copier-coller). Remplacée par `PurchaseNotFoundException`.
- **Quantité négative** : une quantité négative augmentait le stock au lieu de le diminuer. Ajout d'une vérification de la quantité dans le service avec une exception dédiée, en attendant la validation Bean Validation des DTO (livrable 4).
- **Accesseur de record introuvable** : erreur `Cannot resolve method 'lines'`, car un record génère des accesseurs portant exactement le nom du champ (`purchaseLines()`).
- **Fichiers indexés puis modifiés (`AM`)** : vérification systématique avec `git status` avant chaque commit pour ne pas commiter une version obsolète.

## 4. Limites connues et suites

- Validation des DTO avec `spring-boot-starter-validation` et gestionnaire d'exceptions commun (`@RestControllerAdvice`) à mutualiser avec le livrable 4

## 5. Notes sur l'IA

Un assistant IA a été utilisé pour aider à une partie du développement, pour la relecture et les explications. Le code implémenté à toujours été soit écrit à la main, soit ajouté après relecture et validation humaine.