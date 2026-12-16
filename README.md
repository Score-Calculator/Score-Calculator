# Score-Calculator

Une application web de **saisie des notes, de calcul des notes et de validation** : par matière, par UE, par semestre et pour l'année entière, avec le verdict *validé* ou *non validé*.

Construite avec **Jakarta EE (JSP + Servlets), Java, JavaScript, MySQL et Maven**. Rien d'autre.

> Date limite : **dimanche 20 décembre 2026**.

## Ce que fait l'application

**Connexion.** Tout le monde se connecte avec son **numéro d'immatriculation (matricule) et un mot de passe**. La base de données détecte automatiquement si le numéro appartient à un étudiant ou à un professeur. Dès que le numéro et le mot de passe sont corrects, la personne entre. Rien n'est créé et aucune information personnelle ne peut être modifiée.

**Les étudiants** voient uniquement leurs propres résultats (par matière, UE, semestre et année) et téléchargent leur relevé de notes et leur bulletin en PDF.

- Si le semestre actif est impair, l'étudiant voit le relevé de ce semestre uniquement.
- S'il est pair, l'étudiant choisit entre le semestre impair de la paire (par exemple S1) et le semestre pair (S2). Le verdict de l'année apparaît sur la vue du semestre pair.

**Les professeurs** ne créent rien. Leurs matières, mentions et feuilles d'examen sont déjà dans la base, et ils ne travaillent que sur ce qui leur est attribué. S'ils enseignent plusieurs matières ou mentions, ils choisissent d'abord laquelle remplir. Ils saisissent les notes à la main (une grille) ou les importent depuis un fichier XLSX, puis publient la feuille. Ils peuvent lister les étudiants d'un niveau (L2, M1, ...) et ne voient les notes que dans leurs propres matières.

**Les administrateurs** approuvent les inscriptions des personnes qui n'étaient pas dans la base.

**L'inscription** n'existe que pour une personne **absente** de la base : informations d'identité et images de documents (carte d'identité pour un professeur). Un étudiant mineur doit aussi fournir le numéro de l'acte de naissance et les coordonnées de son responsable légal, et téléverser des photos. Le compte reste `PENDING` jusqu'à l'approbation d'un administrateur.

### Hors du projet

Créer des comptes pour des personnes déjà dans la base, créer ou modifier des examens (pas de questions, pas d'examen en ligne), créer des matières ou des inscriptions pédagogiques, et modifier les informations personnelles. Tout cela est chargé par l'établissement (voir [`docs/DATA_LOADING.md`](docs/DATA_LOADING.md)).

## Pile technique

| | |
|---|---|
| OS / JDK | Ubuntu 24.04, OpenJDK 21 |
| Serveur | Tomcat 10.1 (Jakarta EE : `jakarta.*`) |
| Build | Maven, un seul WAR : `score-calculator.war` |
| Base de données | MySQL 8.0 |
| Vues | JSP + EL + JSTL (sans scriptlets) |
| Front end | Classes JavaScript pures et CSS |

## La règle capitale : instances uniquement

- Aucun primitif déclaré dans notre code (`int`, `long`, `double`, `boolean`, `char`). On utilise `Integer`, `Long`, `Double`, `Boolean`, `String` et des objets.
- Aucun état ni méthode `static`, aucun `enum`, aucun singleton écrit par nous, aucune classe utilitaire statique.
- Chaque DAO, service, filtre et servlet est une instance qui reçoit ses dépendances par son constructeur.
- Pas de `@WebServlet` : `AppBootstrap` crée et enregistre chaque servlet.
- Les notes et moyennes sont des `Double`. La valeur finale de chaque niveau est **arrondie à 2 décimales avant d'être comparée** à un seuil, avec `compareTo`. Les cas limites (9,99, 9,995, 10,00) sont couverts par des tests.

`scripts/check-rules.sh` vérifie ces règles automatiquement à chaque pull request.

## Démarrage rapide (Ubuntu 24)

```bash
sudo apt update
sudo apt install openjdk-21-jdk maven mysql-server tomcat10 git

git clone https://github.com/Score-Calculator/score-calculator.git
cd score-calculator

# base de données
sudo mysql < database/00_create_database.sql
sudo mysql score_calculator < database/01_schema.sql
sudo mysql score_calculator < database/02_reference_data.sql
sudo mysql score_calculator < database/03_demo_data.sql     # fausses données de démonstration

# configuration (db.properties est ignoré par git : ne jamais le commiter)
cp src/main/resources/db.properties.example src/main/resources/db.properties
# modifier db.properties avec l'utilisateur et le mot de passe de la base

# build et déploiement
mvn clean package
sudo cp target/score-calculator.war /var/lib/tomcat10/webapps/
```

L'inscription des inconnus téléverse des images. Il faut un dossier appartenant à Tomcat et une autorisation systemd :

```bash
sudo mkdir -p /var/lib/score-calculator/uploads
sudo chown tomcat:tomcat /var/lib/score-calculator/uploads
sudo systemctl edit tomcat10      # ajouter : [Service]  ReadWritePaths=/var/lib/score-calculator/uploads
sudo systemctl restart tomcat10
```

Ouvrir <http://localhost:8080/score-calculator/>. Détails pas à pas : [`docs/INSTALL_UBUNTU.md`](docs/INSTALL_UBUNTU.md).

## Organisation du code

```
Navigateur -> Filtres -> Servlets -> Services -> DAO -> MySQL
```

- **Filtres :** encodage, en-têtes de sécurité, authentification, rôle, CSRF.
- **Servlets :** lisent la requête, appellent **un** service, choisissent une JSP. Pas de SQL, pas de règles.
- **Services :** règles métier, contrôle de propriété, une transaction par appel.
- **DAO :** interface + implémentation JDBC, `PreparedStatement` uniquement. La plupart des DAO sont en lecture seule, car les données sont chargées par l'établissement.
- **JSP :** affichage uniquement, `<c:out>` partout, aucun calcul.

```
src/main/java/mg/scorecalculator/   bootstrap, config, model, dao, service, security,
                                    filter, web, validation, xlsx, pdf, exception
src/main/webapp/                    vues JSP, tags, CSS, JavaScript
src/test/                           tests de calcul, de connexion, de sécurité et d'import
database/                           scripts SQL, à exécuter dans l'ordre numérique
docs/                               la connaissance écrite du projet
scripts/                            check-rules.sh
```

L'arborescence complète, avec le responsable de chaque fichier, est dans [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## L'équipe : cinq modules

| Module | Périmètre | Responsables |
|---|---|---|
| **A** | Connexion, inscription des inconnus, validation par l'admin, sécurité, filtres | Stella, Mialy |
| **B** | Résultats des étudiants, listes des professeurs, PDF, mise en page commune | Iavotra, Lafatra, Tsiky |
| **C** | Données académiques de référence (lecture seule) : formations, parcours, niveaux, UE, matières, inscriptions ; scripts de données de référence et guide de chargement | Brady, Rohy, Fananténana |
| **D** | Saisie des notes (grille), import XLSX, publication des feuilles d'examen | Juless, Niaina, Jonathan |
| **E** | Calcul, règle du choix de semestre, base de données, build, CI (Fiaro est aussi responsable de la base) | Fiaro, Lewis, Herinaina |

## Règles de calcul, en bref

- Note de matière = moyenne pondérée de ses feuilles. Moyenne d'UE = pondérée par les crédits des matières. Moyenne de semestre = pondérée par les crédits des UE. Année = les deux semestres de la paire.
- Une UE est validée à 10/20 par défaut. Un semestre ou une année peut être validé par compensation si les règles le permettent et qu'aucune matière n'est sous la note éliminatoire.
- Un étudiant absent compte 0. Une note manquante donne `INCOMPLETE`, jamais 0.
- Les étudiants ne voient que les notes des feuilles d'examen **publiées**.

Règles complètes : [`docs/CALCULATION_RULES.md`](docs/CALCULATION_RULES.md).

## Décision ouverte

**D1, première connexion.** Option A (par défaut) : une personne dont le compte est chargé fixe son mot de passe une fois, avec son numéro d'immatriculation et une preuve (date de naissance pour les étudiants, numéro de carte d'identité pour les professeurs). Option B : l'établissement charge des comptes qui ont déjà un mot de passe, et la page d'activation est supprimée. L'équipe décide d'ici mardi. Voir `docs/ARCHITECTURE.md`, section 3.

## Documentation

| Fichier | Contenu |
|---|---|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Architecture de référence, arborescence complète, base de données, routes, règles |
| [`docs/INSTALL_UBUNTU.md`](docs/INSTALL_UBUNTU.md) | Installation pas à pas |
| [`docs/DATA_LOADING.md`](docs/DATA_LOADING.md) | Ce que l'établissement charge dans la base, et dans quel ordre |
| [`docs/CALCULATION_RULES.md`](docs/CALCULATION_RULES.md) | Règles de calcul et de semestre avec exemples |
| [`docs/XLSX_FORMAT.md`](docs/XLSX_FORMAT.md) | Modèle d'import et messages d'erreur |
| [`docs/AUTHORIZATION_MATRIX.md`](docs/AUTHORIZATION_MATRIX.md) | Qui peut faire quoi sur quelles données |
| [`docs/SECURITY.md`](docs/SECURITY.md) | Mots de passe, sessions, CSRF, téléversements, conservation |
| [`docs/GIT_WORKFLOW.md`](docs/GIT_WORKFLOW.md) | Branches, commits, pull requests |
| [`docs/TEST_CHECKLIST.md`](docs/TEST_CHECKLIST.md) | Liste de tests manuels, rôle par rôle |

## Travailler sur le projet

1. Lire `docs/ARCHITECTURE.md` et la section de votre module.
2. Créer une branche : `feature/<module>-<tâche>`, par exemple `feature/d-xlsx-import`.
3. Écrire du code qui fonctionne et respecte la règle des instances. Ajouter votre classe au registre correspondant (`DaoRegistry`, `ServiceRegistry` ou `ServletRegistrar`).
4. Lancer `mvn clean package` et `scripts/check-rules.sh`.
5. Ouvrir une pull request vers `develop`. Un relecteur d'**un autre** module doit l'approuver. Les messages de commit ressemblent à `feat(exam): add score grid`.
6. Commiter au moins une fois par jour.

**Règle de modification.** Les packages, les signatures publiques des DAO et des services, le schéma de la base, les routes et les chemins des vues sont figés. En changer un, ou réintroduire quelque chose de hors périmètre, demande une pull request qui met à jour `docs/ARCHITECTURE.md` et l'accord de tous les modules concernés. À l'intérieur de vos propres classes, vous êtes libres.

## Rappels de sécurité

- Ne jamais commiter `db.properties`, des fichiers téléversés ni de vrais documents d'identité. Les données de démonstration sont fausses.
- Ne jamais croire un identifiant venant de l'URL : les requêtes d'un professeur filtrent sur `subject.professor_id`, celles d'un étudiant sur l'utilisateur de la session. Le semestre demandé par un étudiant est vérifié côté serveur.
- Chaque POST porte un jeton CSRF. Chaque valeur affichée passe par `<c:out>`.

## Calendrier

| Jour | Objectif |
|---|---|
| Lun 14 | Installation, squelette avec tous les fichiers, `pom.xml`, schéma, squelette fonctionnel |
| Mar 15 | Modèles, interfaces DAO, signatures des services (les contrats), données de démo, décision D1 |
| Mer 16 | Connexion, données académiques en lecture seule, DAO JDBC, inscription des inconnus |
| Jeu 17 | Saisie et publication des notes, calcul et ses tests |
| Ven 18 | Pages de résultats, listes, PDF, import XLSX, validation par l'admin |
| Sam 19 | Fusion, checklist de tests, corrections. Aucune nouvelle fonctionnalité après midi |
| Dim 20 | Données de démo, répétition, fusion dans `main` |

## Licence

À décider par l'organisation avant la première publication.
