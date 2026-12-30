# Gestion des stages et du suivi des étudiants

Mini projet Spring Boot, IIT, A.U. 2026/2027.

Réalisé par Oussema Fakhfakh et Ala Elloumi.

## Architecture : 4 tiers

| Tier | Rôle | Où |
| --- | --- | --- |
| 1. Navigateur | Affiche les pages et exécute le JavaScript | Poste de l'utilisateur |
| 2. Serveur front | Apache : HTML, CSS et JavaScript | dossier `front/`, port 3000 |
| 3. Serveur back | Spring Boot et son Tomcat intégré : API REST, sécurité, métier, interface Thymeleaf de l'administrateur (SSR) | dossier `back/`, port 8080 |
| 4. Base de données | MySQL | port 3306 |

Adresse normale : http://localhost:3000. Le front transmet au back tout ce qui n'est pas un de ses fichiers : `/api`, `/login`, `/logout`, `/admin` et `/ssr`.

Le back a aussi sa propre interface : http://localhost:8080 ouvre la connexion et l'espace administrateur en Thymeleaf, même si le front est arrêté.

Pour le vérifier : `docker compose stop front`, ouvrir http://localhost:8080 avec `admin` / `admin`, puis `docker compose start front`.

## Lancer tout le projet avec Docker

1. Démarrer Docker Desktop.
2. Lancer `docker compose up --build`
3. Ouvrir http://localhost:3000

`docker compose down` arrête tout, `docker compose down -v` efface aussi la base.
Compte administrateur : `admin` / `admin`.

## Lancer le back et le front séparément (développement)

1. Back : installer le JDK 17, démarrer MySQL (WampServer, port 3306), puis dans le dossier `back` lancer `mvnw spring-boot:run`.
2. Front : dans un deuxième terminal (invite de commandes), à la racine du projet :

```
set BACKEND_URL=http://host.docker.internal:8080
docker compose up --build --no-deps front
```

3. Ouvrir http://localhost:3000, ou http://localhost:8080 pour le back seul.

## Lancer les tests

Dans le dossier `back`, `mvnw test` utilise une base H2 en mémoire : MySQL n'est pas nécessaire.

## Tester l'API avec Postman

Importer `postman/gestion-stages.postman_collection.json` dans Postman, puis cliquer sur Run. Le mode d'emploi est dans la description de la collection.

## Branches

- `main` : version stable
- `develop` : version intégrée
- `feature/...` : une branche par fonctionnalité, fusionnée dans `develop` par Pull Request
