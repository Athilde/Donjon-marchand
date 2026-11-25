# 1. Image de base (système ou runtime)
FROM eclipse-temurin:25-jre

# 2. Définir le répertoire de travail dans le conteneur
WORKDIR /app

# 3. Copier les fichiers de dépendances
COPY target/donjon-marchand-0.0.1-SNAPSHOT.jar app.jar

# 6. Exposer le port sur lequel l'application écoute
EXPOSE 9003

# 7. Commande pour lancer l'application au démarrage du conteneur
ENTRYPOINT ["java", "-jar", "app.jar"]