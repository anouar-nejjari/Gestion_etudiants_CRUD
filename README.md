# Gestion scolaire — Servlets + JSP + JDBC

Application web de gestion scolaire développée en **Java EE (Jakarta)**. Elle permet de gérer les étudiants, les classes, les filières, les enseignants, les matières et les notes, avec un CRUD complet pour chaque entité.

## Fonctionnalités

- Gestion des étudiants, classes, filières, enseignants, matières et notes
- Ajout, modification, suppression et liste pour chaque entité
- Validation des formulaires
- Liens entre entités (classe → filière, note → étudiant et matière)
- Navigation entre les pages

## Technologies

- Java 17
- Servlets et JSP (Jakarta EE)
- JDBC avec le pattern DAO (interfaces `IDao...` et implémentations `IDao...Impl`)
- Maven (packaging WAR)
- Apache Tomcat 10.1
- MySQL

## Routes

| Entité | Route |
|---|---|
| Étudiants | `/students` |
| Classes | `/classes` |
| Filières | `/filieres` |
| Enseignants | `/enseignants` |
| Matières | `/matieres` |
| Notes | `/notes` |

Exemple : `http://localhost:8080/<contexte>/students`

## Installation

1. Cloner le dépôt et créer la base de données (script SQL à fournir dans le dépôt).
2. Configurer la connexion JDBC (URL, utilisateur, mot de passe).
3. Vérifier que le **JDK 17** est utilisé par Maven, par le projet et par Tomcat.
4. Construire le projet : `mvn clean package`
5. Déployer le WAR sur Tomcat 10.1, ou utiliser la configuration *Tomcat → Deployment* d'IntelliJ avec l'artefact *war exploded*.
6. Ouvrir l'application avec le **context path** défini au déploiement.

## Remarque

Si Tomcat renvoie une erreur 404, vérifiez que l'application est bien déployée et que le context path correspond à l'URL saisie.

## Auteur

**Votre Nom** — <Votre établissement / filière>, 2026
