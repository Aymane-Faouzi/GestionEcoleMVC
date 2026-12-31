# EduGestion | Gestion scolaire MVC

Application web pédagogique de gestion d'école, développée en Java EE (Jakarta EE). Un espace adapté à chacun des trois rôles, avec des règles métier côté serveur et une interface responsive en français.

## Fonctionnalités

| Espace | Fonctionnalités |
| --- | --- |
| Administration | Gestion des classes, étudiants, enseignants, modules et notes ; planification des cours et limite horaire hebdomadaire configurable. |
| Enseignant | Consultation de ses modules et classes, saisie des notes, emploi du temps personnel. |
| Étudiant | Consultation des notes et de la moyenne pondérée ; relevé de notes et attestation scolaire imprimables en A4. |

- Authentification, sessions et autorisations par rôle.
- Mots de passe hachés avec PBKDF2 et sel ; contrôle des dépendances avant suppression.
- Stabilité du planning : conflits de créneaux et dépassements de charge horaire refusés.
- Interface HTML/CSS/JavaScript, sans dépendance front-end à installer.

## Aperçu de l'application

Captures réalisées sur une base de démonstration locale contenant uniquement des données fictives.

### Connexion
![Interface de connexion](docs/screenshots/01-connexion.jpg)

### Administration, CRUD et planning
![Tableau de bord administrateur](docs/screenshots/02-administration.jpg)
![Gestion des étudiants](docs/screenshots/04-etudiants.jpg)
![Planning et limite hebdomadaire](docs/screenshots/03-planning.jpg)

### Enseignant et étudiant
![Espace enseignant](docs/screenshots/05-enseignant.jpg)
![Espace étudiant](docs/screenshots/06-espace-etudiant.jpg)

### Documents imprimables
![Relevé de notes](docs/screenshots/07-releve-notes.jpg)
![Attestation scolaire](docs/screenshots/08-attestation.jpg)

## Technologies

Java 21, Jakarta Servlet 6, JSP, Hibernate ORM 6.6 (mappings XML), MariaDB/MySQL, Maven, Apache Tomcat 10.1, HTML, CSS et JavaScript. Tests JUnit 5 et H2.

## Architecture

```text
src/main/java/
  entities/     Entités et relations
  dao/          Accès aux données (CRUD générique Hibernate)
  metier/       Services et règles métier
  mvc/          Contrôleurs Servlet, modèles de vue
  securite/     Sessions, rôles et hachage des mots de passe
src/main/resources/   Configuration Hibernate et mappings XML
src/main/webapp/      JSP, CSS et JavaScript
src/test/java/        Tests automatisés (base H2)
```

Flux MVC : formulaire JSP → Servlet → service métier → DAO Hibernate → MariaDB → modèle de vue → JSP.

## Installation locale

**Prérequis :** JDK 21, Maven 3.9, MariaDB (ou XAMPP), Apache Tomcat 10.1, Eclipse IDE for Enterprise Java and Web Developers pour l'import graphique.

1. Cloner le dépôt.
2. Démarrer MariaDB et exécuter `database.sql` pour créer une base vide de démonstration.
3. Configurer la connexion avec les variables d'environnement ci-dessous ; ne jamais committer de mot de passe réel. Les paramètres locaux par défaut correspondent à XAMPP (localhost, port 3306).
4. Exécuter `mvn clean test` puis `mvn package`.
5. Déployer `target/GestionEcoleMVC.war` dans Tomcat 10.1, ou importer le projet Maven dans Eclipse et utiliser **Run As → Run on Server**.
6. Ouvrir [http://localhost:8080/GestionEcoleMVC/](http://localhost:8080/GestionEcoleMVC/).

Hibernate initialise les tables et, en mode démonstration sur une base vide, des comptes et données fictifs.

### Configuration

| Variable | Exemple local |
| --- | --- |
| ECOLE_DB_URL | jdbc:mariadb://localhost:3306/ecole_tp2 |
| ECOLE_DB_USER | Utilisateur MariaDB local |
| ECOLE_DB_PASSWORD | Mot de passe local (non compris dans ce dépôt) |
| ECOLE_DEMO | true (démonstration locale) ou false |
| ECOLE_ADMIN_PASSWORD | Mot de passe administrateur personnel hors démonstration |

Les comptes fictifs de démonstration sont définis dans le code d'initialisation et ne doivent servir que sur localhost. Pour un environnement hors démonstration, configurez ECOLE_DEMO=false et ECOLE_ADMIN_PASSWORD avant le premier démarrage, utilisez un compte de base de données dédié et une configuration adaptée. Ce projet académique n'est pas destiné à un déploiement public en l'état. Aucun export de données personnelles, fichier de sauvegarde ni identifiant privé n'est inclus.

## Tests

```bash
mvn test
```

Les tests automatisés utilisent H2 et couvrent les règles métier, la protection des documents étudiants et la planification hebdomadaire.

## Auteur

Aymane Faouzi — projet académique de gestion d'école, cycle d'ingénieur en informatique.