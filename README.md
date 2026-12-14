# Score-Calculator

Une application web qui permet à un établissement de calculer, publier et consulter les résultats des examens : par matière, par UE, par semestre et pour l'année entière, avec la décision « validé » ou « non validé ».

Développée avec **Jakarta EE (JSP + Servlets), Java, JavaScript, MySQL et Maven**. Aucun autre outil n'est utilisé.

> Date limite : **dimanche 20 décembre 2026**.

## Fonctionnalités

**Étudiants.** Ils se connectent avec leur adresse e-mail, passent des examens en ligne et consultent **uniquement leurs propres** résultats (par matière, UE, semestre et année). Ils peuvent télécharger leur relevé de notes et leur bulletin au format PDF.

**Enseignants.** Ils créent leurs matières (rattachées à une UE) avec toutes les informations académiques nécessaires, préparent les sujets d'examen avec les points attribués à chaque question et un seuil de validation, puis saisissent les notes manuellement ou les importent depuis un fichier XLSX. Ils peuvent afficher la liste des étudiants d'un niveau choisi (L2, M1, etc.) et consulter les notes **uniquement dans leurs propres matières**.

**Administrateurs.** Ils approuvent les inscriptions des enseignants, vérifient les pièces d'identité et définissent le semestre actif.

**Comptes.** La base de données reconnaît automatiquement une adresse e-mail :

1. Le compte existe déjà : la personne se connecte.
2. L'adresse figure dans le répertoire de l'établissement, mais le compte n'est pas encore activé : la personne doit simplement l'activer (identifiant et, pour les étudiants, date de naissance), puis choisir un mot de passe.
3. L'adresse est inconnue : la personne s'inscrit en tant qu'étudiant ou enseignant. Les enseignants doivent fournir leurs informations d'identité et une image de leur pièce d'identité, puis attendre l'approbation. Les étudiants mineurs doivent également fournir le numéro de série de leur acte de naissance, les informations de leur responsable légal et des photos.

## Environnement technique

| | |
|---|---|
| OS / JDK | Ubuntu 24.04, OpenJDK 21 |
| Serveur | Tomcat 10.1 (Jakarta EE : `jakarta.*`) |
| Build | Maven, un seul fichier WAR : `score-calculator.war` |
| Base de données | MySQL 8.0 |
| Vues | JSP + EL + JSTL (sans scriptlets) |
| Front-end | Classes JavaScript et CSS natifs |

## Règle principale : uniquement des instances

- Aucun type primitif ne doit être déclaré dans notre code (`int`, `long`, `double`, `boolean`, `char`). Utiliser `Integer`, `Long`, `Boolean`, `String`, `BigDecimal` et des objets.
- Aucun état ou méthode `static`, aucun `enum`, aucun singleton créé par l'équipe et aucune classe utilitaire `static`.
- Chaque DAO, service, filtre et servlet est une instance qui reçoit ses dépendances par son constructeur.
- Pas de `@WebServlet` : `AppBootstrap` crée et enregistre chaque servlet.
- Les notes sont toujours représentées par `BigDecimal` et comparées avec `compareTo`.

Le script `scripts/check-rules.sh` vérifie automatiquement ces règles à chaque pull request.

## Démarrage rapide (Ubuntu 24)

```bash
sudo apt update
sudo apt install openjdk-21-jdk maven mysql-server tomcat10 git

git clone https://github.com/Score-Calculator/score-calculator.git
cd score-calculator

# Base de données
sudo mysql < database/00_create_database.sql
sudo mysql score_calculator < database/01_schema.sql
sudo mysql score_calculator < database/02_reference_data.sql
sudo mysql score_calculator < database/03_demo_data.sql     # données fictives de démonstration

# Configuration (db.properties est ignoré par Git : ne jamais le committer)
cp src/main/resources/db.properties.example src/main/resources/db.properties
# modifier db.properties avec l'utilisateur et le mot de passe de la base

# Compilation et déploiement
mvn clean package
sudo cp target/score-calculator.war /var/lib/tomcat10/webapps/
```

Les fichiers envoyés nécessitent un dossier appartenant à Tomcat et une autorisation systemd :

```bash
sudo mkdir -p /var/lib/score-calculator/uploads
sudo chown tomcat:tomcat /var/lib/score-calculator/uploads
sudo systemctl edit tomcat10      # ajouter : [Service]  ReadWritePaths=/var/lib/score-calculator/uploads
sudo systemctl restart tomcat10
```

Ouvrir <http://localhost:8080/score-calculator/>. Les étapes détaillées sont dans [`docs/INSTALL_UBUNTU.md`](docs/INSTALL_UBUNTU.md).

## Organisation du code

```text
Browser -> Filters -> Servlets -> Services -> DAO -> MySQL
```

- **Filters :** encodage, en-têtes de sécurité, authentification, rôle et CSRF.
- **Servlets :** lisent la requête, appellent **un seul** service et choisissent une JSP. Pas de SQL ni de règles métier.
- **Services :** règles métier, vérification des droits sur les données et une transaction par appel.
- **DAO :** interface et implémentation JDBC ; utiliser uniquement `PreparedStatement`.
- **JSP :** affichage uniquement ; utiliser `<c:out>` partout et ne faire aucun calcul.

```text
src/main/java/mg/scorecalculator/   bootstrap, config, model, dao, service, security,
                                    filter, web, validation, xlsx, pdf, exception
src/main/webapp/                    vues JSP, tags, CSS, JavaScript
src/test/                           tests de calcul, de sécurité et d'import
database/                           scripts SQL, à exécuter dans l'ordre numérique
docs/                               documentation du projet
scripts/                            check-rules.sh
```

L'arborescence complète, avec le responsable de chaque fichier, se trouve dans [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## L'équipe : cinq modules

| Module | Périmètre | Responsables |
|---|---|---|
| **A** | Comptes, inscription, connexion, sécurité, filtres, validation administrative | Stella, Mialy |
| **B** | Affichage des résultats étudiants, listes d'étudiants des enseignants, PDF, mise en page commune | Iavotra, Lafatra, Tsiky |
| **C** | Choix académiques : formation, mention, parcours, niveau, UE, matières, inscription pédagogique | Brady, Rohy, Fananténana |
| **D** | Sujets d'examen, examens en ligne, saisie manuelle des notes, import XLSX | Juless, Niaina, Jonathan |
| **E** | Calculs, visibilité des semestres, base de données, build et CI (Fiaro est également responsable de la base) | Fiaro, Lewis, Herinaina |

## Règles de calcul, en bref

- La note d'une matière est une moyenne pondérée des sujets d'examen. La moyenne d'une UE est pondérée par les crédits des matières. La moyenne du semestre est pondérée par les crédits des UE. L'année correspond aux deux semestres de la paire.
- Une UE est validée à partir de 10/20 par défaut. Un semestre ou une année peut être validé par compensation si les règles l'autorisent et qu'aucune matière n'est sous la note éliminatoire.
- Une absence compte comme 0. Une note manquante donne le statut `INCOMPLETE`, jamais 0.
- Les étudiants ne voient que les notes des sujets d'examen **publiés**.
- Si le semestre actif est impair : seul ce semestre est affiché. S'il est pair : les deux semestres de la paire ainsi que le résultat annuel sont affichés.

Règles complètes : [`docs/CALCULATION_RULES.md`](docs/CALCULATION_RULES.md).

## Documentation

| Fichier | Contenu |
|---|---|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Architecture de référence, arborescence complète, base de données, routes et règles |
| [`docs/INSTALL_UBUNTU.md`](docs/INSTALL_UBUNTU.md) | Installation étape par étape |
| [`docs/CALCULATION_RULES.md`](docs/CALCULATION_RULES.md) | Règles de calcul et de visibilité avec exemples |
| [`docs/XLSX_FORMAT.md`](docs/XLSX_FORMAT.md) | Modèle d'import et messages d'erreur |
| [`docs/AUTHORIZATION_MATRIX.md`](docs/AUTHORIZATION_MATRIX.md) | Qui peut faire quoi et sur quelles données |
| [`docs/SECURITY.md`](docs/SECURITY.md) | Mots de passe, sessions, CSRF, fichiers envoyés et conservation |
| [`docs/GIT_WORKFLOW.md`](docs/GIT_WORKFLOW.md) | Branches, commits et pull requests |
| [`docs/TEST_CHECKLIST.md`](docs/TEST_CHECKLIST.md) | Liste des tests manuels, par rôle |

## Travailler sur le projet

1. Lire `docs/ARCHITECTURE.md` ainsi que la section correspondant à son module.
2. Créer une branche : `feature/<module>-<task>`, par exemple `feature/d-xlsx-import`.
3. Écrire du code fonctionnel qui respecte la règle « uniquement des instances ». Ajouter chaque classe au registre correspondant (`DaoRegistry`, `ServiceRegistry` ou `ServletRegistrar`).
4. Exécuter `mvn clean package` et `scripts/check-rules.sh`.
5. Ouvrir une pull request vers `develop`. Un membre d'**un autre** module doit l'approuver. Les messages de commit suivent par exemple le format `feat(exam): add question form`.
6. Faire au moins un commit par jour.

**Règle de modification.** Les packages, les signatures des méthodes publiques des DAO et des services, le schéma de la base de données, les routes et les chemins des vues sont figés. Toute modification nécessite une pull request qui met à jour `docs/ARCHITECTURE.md` et l'approbation de tous les modules concernés. À l'intérieur de ses propres classes, chacun reste libre.

## Rappels de sécurité

- Ne jamais committer `db.properties`, les fichiers envoyés ou de véritables pièces d'identité. Les données de démonstration sont fictives.
- Ne jamais faire confiance à un identifiant provenant de l'URL : les requêtes d'un enseignant filtrent sur `subject.professor_id`, celles d'un étudiant sur l'utilisateur de la session.
- Chaque requête POST doit contenir un jeton CSRF. Chaque valeur affichée passe par `<c:out>`.

## Calendrier

| Jour | Objectif |
|---|---|
| Lun. 14 | Installation, envoi de l'ossature avec tous les fichiers, `pom.xml`, schéma et **walking skeleton** (connexion, tableau de bord et déconnexion à travers toutes les couches) |
| Mar. 15 | Modèles, interfaces DAO, signatures des services (les contrats) |
| Mer. 16 | Comptes, activation, choix académiques, matières et DAO JDBC |
| Jeu. 17 | Sujets d'examen, saisie manuelle des notes et calcul |
| Ven. 18 | Pages de résultats, listes d'étudiants, XLSX, PDF, examen en ligne et pages d'administration |
| Sam. 19 | Fusion, exécution de `TEST_CHECKLIST.md` et corrections. Aucune nouvelle fonctionnalité après midi |
| Dim. 20 | Données de démonstration, répétition et fusion vers `main` |

## Licence

À définir par l'organisation avant la première publication publique.
