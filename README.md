# Le Donjon du Marchand

Application de boutique avec un backend REST en Java 25 / Spring Boot et un frontend React.

Les DTO de création du backend sont validés avec Bean Validation. Les erreurs API
sont renvoyées en JSON avec un champ `message`.

## Prérequis

- Java 25
- Docker
- Node.js 20.19+ ou 22.12+

## Configuration

Depuis la racine du projet, copiez le fichier d'exemple et définissez les mots de passe :

```sh
cp .env.example .env
```

Renseignez `USER_SECRET`, `PASSWORD_SECRET` et `DRAGAN_PASSWORD` dans `.env`. La clé `NVD_API_KEY` sert aux analyses de dépendances.

## Lancer le projet

### Backend

Dans un premier terminal, depuis la racine :

```sh
cd back
./mvnw clean package
cd ..
docker build -f back/Dockerfile -t donjon-marchand back
docker run --rm --name donjon-marchand --env-file .env -p 9003:9003 donjon-marchand
```

L'API est disponible sur `http://localhost:9003`.

### Frontend

Dans un second terminal, depuis la racine :

```sh
cd front
npm ci
npm run dev
```

Le front est disponible sur `http://localhost:5500`.

## Technologies du frontend

- **React** : création des pages et de l'interface.
- **React Router** : navigation entre la connexion (`/` ou `/login`) et le catalogue (`/catalog`).
- **Vite** : serveur de développement et création du build de production (`npm run build`).
- **BEM** : convention de nommage des classes CSS, organisée en blocs, éléments et modificateurs.
- **Session et CSRF** : le navigateur transmet le cookie de session grâce à `credentials: "include"`. `apiFetch` demande un jeton CSRF et l'ajoute à chaque requête qui modifie des données.