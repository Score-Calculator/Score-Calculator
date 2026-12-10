# Score-Calculator

Projet Java de gestion des notes des étudiants et des professeurs.

## Technologies du dépôt

- Java 17 + Maven
- JSP + Jakarta Servlets
- MySQL (voir `db_demo.sql`)
- Architecture de la base: dans `db_architecture.md`

## Pipeline expliqué

```text
Navigateur
    │
    │ L’utilisateur remplit un formulaire
    v
JSP
    │
    │ Affichage de formulaire et de résultats
    v
Servlet
    │
    │ Reçoit la demande, vérifie la session
    v
DAO
    │
    │ Prépare et exécute les requêtes SQL
    v
MySQL
    │
    │ Renvoie les données
    v
DAO => Servlet => JSP => Navigateur
