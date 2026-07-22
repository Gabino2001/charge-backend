# ---------- Étape 1 : Build ----------
FROM maven:3.9.8-eclipse-temurin-17 AS build

WORKDIR /app

# Copier le fichier Maven
COPY pom.xml .

# Télécharger les dépendances
RUN mvn dependency:go-offline

# Copier le reste du projet
COPY src ./src

# Compiler l'application
RUN mvn clean package -DskipTests

# ---------- Étape 2 : Runtime ----------
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copier le jar généré
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]