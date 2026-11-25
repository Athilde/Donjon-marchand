# Le Donjon du Marchand

Ce projet est réalisé avec Spring Boot en JAVA 25 et un conteneur Docker pour le back

## Prérequis

- Java Eclipse Temurin 25
- Docker Desktop
- Maven

## Installation

Dans le dossier back, réaliser les commandes suivantes :

```mvn package```
```docker build -f ./back/Dockerfile -t donjon-marchand ./back```
```docker run```

Récupérer le fichier .env.example et faite une copie à la racine du projet en l'appelant .env et remplissez le.