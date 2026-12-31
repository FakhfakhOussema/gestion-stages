# Gestion des stages et du suivi des étudiants

Application web qui permet à un établissement universitaire de gérer les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et le suivi des stages.

Réalisée par Oussema Fakhfakh et Ala Elloumi, IIT, A.U. 2026/2027.

## Fonctionnalités

- **Administrateur** : gérer les étudiants, les enseignants, les entreprises et les stages, affecter un encadrant, consulter les statistiques.
- **Enseignant** : consulter ses étudiants, gérer les réunions, ajouter des observations et des recommandations, valider les étapes.
- **Étudiant** : consulter son stage, déclarer son avancement, déposer le lien de ses livrables, lire les observations.

## Architecture 4 tiers

| Tier | Technologie | Emplacement |
| --- | --- | --- |
| Navigateur | HTML, CSS et JavaScript | Poste de l'utilisateur |
| Serveur front | Apache | Dossier `front`, port 3000 |
| Serveur back | Spring Boot avec Tomcat intégré | Dossier `back`, port 8080 |
| Base de données | MySQL | Port 3306 |

Le serveur front envoie les pages de l'enseignant et de l'étudiant (CSR). Il transmet les autres demandes au serveur back.

Le serveur back contient l'API REST, la sécurité, les services et les pages Thymeleaf de l'administrateur (SSR). Ces pages sont aussi accessibles sur le port 8080, même si le serveur front est arrêté.

## Lancer le projet avec Docker

1. Démarrer Docker Desktop.
2. Lancer la commande suivante dans le dossier du projet :

```
docker compose up --build
```

3. Ouvrir http://localhost:3000

Pour arrêter l'application : `docker compose down`. Pour effacer aussi la base de données : `docker compose down -v`.

## Comptes de démonstration

| Rôle | Login | Mot de passe |
| --- | --- | --- |
| Administrateur | `admin` | `admin` |
| Enseignant | `enseignant` | `enseignant` |
| Étudiant | `etudiant` | `etudiant` |
| Étudiant | `etudiant2` | `etudiant2` |

## Lancer le projet en développement

Il faut le JDK 17, MySQL sur le port 3306 et Docker Desktop.

1. Dans le dossier `back`, lancer le serveur back :

```
mvnw spring-boot:run
```

2. Dans un deuxième terminal, à la racine du projet, lancer le serveur front :

```
set BACKEND_URL=http://host.docker.internal:8080
docker compose up --build --no-deps front
```

3. Ouvrir http://localhost:3000

## Tests

- **Tests automatisés** : dans le dossier `back`, lancer `mvnw test`. Les 39 tests utilisent une base H2 en mémoire.
- **Tests de l'API** : importer `postman/gestion-stages.postman_collection.json` dans Postman, puis cliquer sur Run.

## Branches

- `main` : version stable
- `develop` : version intégrée
- `feature/...` : une branche par fonctionnalité
