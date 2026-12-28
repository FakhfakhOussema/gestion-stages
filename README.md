# Gestion des stages et du suivi des étudiants

Mini projet Spring Boot, IIT, A.U. 2026/2027.

Réalisé par Oussema Fakhfakh et Ala Elloumi.

## Lancer en développement

1. Installer le JDK 17 et démarrer MySQL (WampServer, port 3306).
2. Lancer `mvnw spring-boot:run` (Windows) ou `./mvnw spring-boot:run` (Linux, macOS).
3. Ouvrir http://localhost:8080

La base `gestion_stages` est créée automatiquement, avec un compte administrateur : `admin` / `admin`.

## Lancer avec Docker

1. Démarrer Docker Desktop.
2. Lancer `docker compose up --build`
3. Ouvrir http://localhost:8080

MySQL tourne dans son propre conteneur : WampServer n'est pas nécessaire. `docker compose down` arrête tout, `docker compose down -v` efface aussi la base.

## Lancer les tests

`mvnw test` utilise une base H2 en mémoire : MySQL n'est pas nécessaire.

## Branches

- `main` : version stable
- `develop` : version intégrée
- `feature/...` : une branche par fonctionnalité, fusionnée dans `develop` par Pull Request
