# Score-Calculator : Architecture

Architecture de référence du projet. Version 2 (périmètre réduit) du 14 décembre 2026. Date limite : dimanche 20 décembre 2026.

Ce document constitue le contrat entre les cinq modules. La structure (section 5) est complète : chaque fichier du projet y est répertorié avec son responsable. La règle de modification se trouve à la section 14.

## 1. Stack et règles

| Élément | Choix |
|---|---|
| OS / JDK | Ubuntu 24.04, OpenJDK 21 (`maven.compiler.release` = 21) |
| Serveur | Tomcat 10.1 (Servlet 6, JSP 3.1, `jakarta.*`) |
| Build | Maven, un seul WAR : `score-calculator.war` |
| Base de données | MySQL 8.0, utf8mb4 |
| Vues | JSP + Expression Language + JSTL, sans scriptlets |
| Front-end | Classes JavaScript simples, CSS simple |

**Dépendances autorisées :** Servlet, JSP et JSTL (Jakarta EE), ainsi que le pilote MySQL JDBC. Rien d'autre dans le WAR. La lecture des fichiers XLSX utilise les classes ZIP et XML du JDK. L'écriture des PDF est réalisée avec notre propre code. JUnit est autorisé **uniquement dans le scope des tests** (il ne doit jamais être inclus dans le package).

Si votre enseignant impose Java 17 : définissez `release` sur 17 et indiquez à Tomcat le chemin de l'installation du JDK 17 dans `JAVA_HOME`.

### La règle « instances uniquement » (à respecter absolument)

- Aucun type primitif ne doit être **déclaré** dans notre code : pas de `int`, `long`, `double`, `boolean`, `char`. Utilisez `Integer`, `Long`, `Boolean`, `String`, `BigDecimal` et des objets. Pas de `for (int i ...)` : utilisez for-each ou les streams.
- Aucun champ, aucune méthode ni classe imbriquée `static`. Pas de `enum` (ses constantes sont statiques). Aucun singleton créé par l'équipe. Aucune classe utilitaire statique.
- Les valeurs autorisées (rôles, états, types) sont regroupées dans une seule instance de `Vocabulary`, créée par `AppBootstrap` et transmise par constructeur.
- Chaque DAO, service, filtre et servlet est une instance qui reçoit ses dépendances par son constructeur.
- Pas de `@WebServlet` : `AppBootstrap` crée chaque servlet et chaque filtre avec `new`, puis enregistre l'instance dans le `ServletContext`.
- Les notes, moyennes et coefficients utilisent toujours `BigDecimal` et sont comparés avec `compareTo`. Les objets wrappers sont comparés avec `equals` ou `compareTo`, jamais avec `==`.
- Les paramètres SQL utilisent `setObject`. Les lectures utilisent `getObject(column, Integer.class)` et les méthodes similaires.
- Le JDK et les frameworks peuvent effectuer des conversions automatiques vers les types primitifs à l'intérieur de leurs méthodes. Transmettez des objets et ne stockez jamais de type primitif ni de tableau de types primitifs dans vos propres champs.
- `scripts/check-rules.sh` rejette les déclarations `static`, `enum` et les déclarations de types primitifs dans `src/main/java`. Il s'exécute dans la CI et fait partie de la checklist des PR. C'est un filet de sécurité ; les personnes chargées de la revue décident des éventuels faux positifs.

## 2. Périmètre

L'application se limite à **la saisie des notes, leur calcul et la validation des résultats**. Toutes les données qui précèdent ces étapes sont chargées dans la base de données par l'établissement.

**Dans le périmètre (ce que l'application fait)**

- Reconnaître une personne à partir de son adresse e-mail (son rôle est détecté automatiquement) et permettre aux personnes connues de se connecter.
- **Saisie des notes :** manuellement (grille) ou par importation XLSX, pour chaque sujet d'examen et chaque étudiant, puis publication du sujet.
- **Calcul et validation :** note de matière, moyenne d'UE, moyenne semestrielle, moyenne annuelle et verdict (validé ou non) à chaque niveau.
- **Affichage :** un étudiant voit uniquement ses propres résultats et télécharge son relevé de notes et son bulletin au format PDF. Un professeur liste les étudiants d'un niveau et voit les notes uniquement dans ses propres matières.
- **Inscription, uniquement pour une personne qui ne figure pas dans la base de données :** informations d'identité, images des documents, règle concernant les mineurs. Un administrateur examine le dossier.

**Hors périmètre (non développé)**

- Créer des comptes pour les personnes déjà présentes dans la base de données. Ces comptes existent ; les personnes concernées se connectent simplement.
- Créer ou modifier des examens : pas de générateur de sujets, pas de questions, pas d'examen en ligne, pas de chronomètre, pas de correction des réponses.
- Créer des matières, des UE, des inscriptions ou une partie quelconque de la structure académique dans l'application.
- Formulaires d'identification et envoi de documents pour les personnes déjà connues.
- Mots de passe, liens d'activation, réinitialisation de mot de passe.

**Données chargées par l'établissement** (scripts SQL, voir `docs/DATA_LOADING.md`) : personnes et leurs profils, structure académique (formations, mentions, parcours, niveaux, semestres, années, UE), matières avec leur professeur, crédits et seuil de validation, inscriptions, sujets d'examen (titre, type, session, date, coefficient, total des points), règles académiques et semestre actif.

Tout élément hors périmètre pourra être ajouté plus tard par une pull request qui mettra à jour ce document (section 14).

## 3. Comptes et hypothèses

À confirmer avec l'enseignant lundi.

- **Reconnaissance de l'e-mail.** Le serveur normalise l'adresse e-mail et répond avec un `EmailLookupResult` :
  1. **KNOWN** (compte `ACTIVE`) : la personne se connecte.
  2. **PENDING :** une inscription est en attente d'approbation ; la personne voit donc une page d'attente.
  3. **UNKNOWN :** la personne s'inscrit en tant qu'étudiant ou professeur. C'est la seule création de compte effectuée dans l'application.
  4. Les comptes `REJECTED` et `DISABLED` reçoivent un message neutre : « contactez l'administration ».
- **Identifiants de connexion** (sans mot de passe, puisque les comptes ne sont pas créés par les utilisateurs) : l'adresse e-mail **plus** l'identifiant institutionnel. Les étudiants fournissent leur numéro étudiant et leur date de naissance. Les professeurs fournissent leur numéro de carte d'identité. Les tentatives de connexion sont limitées par adresse e-mail et par adresse réseau ; les échecs renvoient un message générique et un nouvel identifiant de session est créé après une connexion réussie.
  - *Hypothèse à confirmer :* cette méthode est moins sûre qu'un mot de passe. Si l'enseignant exige un mot de passe, il sera réintégré par une pull request (`PasswordHasher`, une page de première connexion et deux colonnes dans `user_account`).
  - La vérification de l'e-mail indique nécessairement à un visiteur si une adresse est connue ; les tentatives sont limitées pour cette raison.
- **Inscription d'une personne inconnue**
  - Étudiant : identité (nom, prénoms, date et lieu de naissance, sexe, téléphone, adresse, numéro de carte d'identité, numéro étudiant). **Si l'étudiant est mineur :** numéro de l'acte de naissance, nom et téléphone du responsable légal, ainsi que des photos des documents.
  - Professeur : nom, prénoms, profession, numéro de carte d'identité, département, matière principale, téléphone, adresse et image de la carte d'identité.
  - Le compte est créé avec l'état `PENDING`. Un administrateur examine les documents sur `/admin/registrations` et approuve ou rejette l'inscription. Après approbation, l'établissement associe l'inscription ou les matières au compte via SQL (`docs/DATA_LOADING.md`).
- Rôles : `STUDENT`, `PROFESSOR`, `ADMIN`.
- Hiérarchie (chargée à l'avance) : formation, mention, parcours, niveau (L1 à M2), semestre (1 à 10), UE, matière, sujet d'examen.
- Les notes sont sur 20. Une note appartient à un seul sujet d'examen et à un seul étudiant ; sa source est `MANUAL` ou `XLSX`.
- La règle « un semestre impair affiche un seul semestre, un semestre pair affiche les deux » dépend du **semestre actif** dans `academic_period` (défini par SQL). Elle s'applique aux étudiants et aux professeurs (pour leurs propres matières).

## 4. Couches

```
Navigateur
  -> Filtres   (encodage, en-têtes de sécurité, authentification, rôle, CSRF)
  -> Servlets  (lisent la requête, appellent UN service, choisissent une JSP)
  -> Services  (règles métier, vérifications de propriété, une transaction par appel)
  -> DAO       (interface + implémentation JDBC, PreparedStatement uniquement)
  -> MySQL
```

Une servlet n'écrit jamais de SQL. Une JSP ne calcule jamais une note. Un DAO ne prend jamais de décision. Aucune couche n'est ignorée et aucun appel ne remonte dans le sens inverse.

## 5. Arborescence complète des fichiers

Responsables : **[A]** comptes et sécurité, **[B]** affichage étudiant, listes, PDF, **[C]** données de référence académiques (lecture seule) et chargement des données, **[D]** saisie des notes et importation XLSX, **[E]** calculs, base de données et build (Fiaro est également responsable de la base de données).

```
score-calculator/
├── .github/
│   ├── pull_request_template.md
│   └── workflows/build.yml                  [E]  (mvn clean package + scripts/check-rules.sh)
├── .gitignore
├── README.md
├── pom.xml                                  [E]
├── scripts/
│   └── check-rules.sh                       [E]  (rejette static / enum / déclarations de types primitifs)
├── database/
│   ├── 00_create_database.sql               [E]
│   ├── 01_schema.sql                        [E]
│   ├── 02_reference_data.sql                [C]  (niveaux, semestres, formations, parcours, départements, années, règles)
│   ├── 03_demo_data.sql                     [E]  (fausses personnes, matières, inscriptions, sujets, notes)
│   └── 04_admin_tasks.sql                   [E]  (modèles commentés : approuver une inscription, définir le semestre actif,
│                                                  attribuer une matière, inscrire un étudiant, ajouter un sujet d'examen)
├── docs/
│   ├── ARCHITECTURE.md
│   ├── INSTALL_UBUNTU.md
│   ├── DATA_LOADING.md                      (qui charge quoi, et dans quel ordre)
│   ├── CALCULATION_RULES.md
│   ├── XLSX_FORMAT.md
│   ├── AUTHORIZATION_MATRIX.md
│   ├── SECURITY.md
│   ├── GIT_WORKFLOW.md
│   └── TEST_CHECKLIST.md
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── application.properties
    │   │   └── db.properties.example        (db.properties est ignoré par Git)
    │   ├── java/mg/scorecalculator/
    │   │   ├── bootstrap/                   [A]
    │   │   │   ├── AppBootstrap.java        (le seul @WebListener)
    │   │   │   ├── DaoRegistry.java
    │   │   │   ├── ServiceRegistry.java
    │   │   │   ├── FilterRegistrar.java
    │   │   │   └── ServletRegistrar.java
    │   │   ├── config/                      [A]
    │   │   │   ├── AppConfig.java
    │   │   │   ├── PropertiesLoader.java
    │   │   │   ├── ConnectionFactory.java
    │   │   │   ├── TransactionWork.java
    │   │   │   └── TransactionRunner.java
    │   │   ├── model/
    │   │   │   ├── shared/
    │   │   │   │   └── Vocabulary.java      [A]
    │   │   │   ├── account/                 [A]
    │   │   │   │   ├── UserAccount.java
    │   │   │   │   ├── EmailLookupResult.java
    │   │   │   │   ├── Student.java
    │   │   │   │   ├── Professor.java
    │   │   │   │   ├── IdentityDocument.java
    │   │   │   │   └── SessionUser.java
    │   │   │   ├── academic/                [C]
    │   │   │   │   ├── Formation.java
    │   │   │   │   ├── Mention.java
    │   │   │   │   ├── Parcours.java
    │   │   │   │   ├── Level.java
    │   │   │   │   ├── Semester.java
    │   │   │   │   ├── AcademicYear.java
    │   │   │   │   ├── AcademicPeriod.java
    │   │   │   │   ├── Department.java
    │   │   │   │   ├── TeachingUnit.java
    │   │   │   │   ├── Subject.java
    │   │   │   │   └── Enrollment.java
    │   │   │   ├── exam/                    [D]
    │   │   │   │   ├── ExamSheet.java
    │   │   │   │   └── Score.java
    │   │   │   └── result/                  [E]
    │   │   │       ├── AcademicRule.java
    │   │   │       ├── SubjectResult.java
    │   │   │       ├── UnitResult.java
    │   │   │       ├── SemesterResult.java
    │   │   │       ├── YearResult.java
    │   │   │       └── Transcript.java
    │   │   ├── dao/
    │   │   │   ├── UserAccountDao.java          [A]
    │   │   │   ├── StudentDao.java              [A]
    │   │   │   ├── ProfessorDao.java            [A]
    │   │   │   ├── IdentityDocumentDao.java     [A]
    │   │   │   ├── ReferenceDao.java            [C]  (lecture seule)
    │   │   │   ├── TeachingUnitDao.java         [C]  (lecture seule)
    │   │   │   ├── SubjectDao.java              [C]  (lecture seule)
    │   │   │   ├── EnrollmentDao.java           [C]  (lecture seule)
    │   │   │   ├── ExamSheetDao.java            [D]  (lecture, publication)
    │   │   │   ├── ScoreDao.java                [D]
    │   │   │   ├── AcademicRuleDao.java         [E]
    │   │   │   ├── AuditLogDao.java             [E]
    │   │   │   └── jdbc/                        (même responsable que l'interface)
    │   │   │       ├── JdbcUserAccountDao.java
    │   │   │       ├── JdbcStudentDao.java
    │   │   │       ├── JdbcProfessorDao.java
    │   │   │       ├── JdbcIdentityDocumentDao.java
    │   │   │       ├── JdbcReferenceDao.java
    │   │   │       ├── JdbcTeachingUnitDao.java
    │   │   │       ├── JdbcSubjectDao.java
    │   │   │       ├── JdbcEnrollmentDao.java
    │   │   │       ├── JdbcExamSheetDao.java
    │   │   │       ├── JdbcScoreDao.java
    │   │   │       ├── JdbcAcademicRuleDao.java
    │   │   │       └── JdbcAuditLogDao.java
    │   │   ├── service/
    │   │   │   ├── AuthenticationService.java       [A]  (connexion avec e-mail + identifiant)
    │   │   │   ├── RegistrationService.java         [A]  (recherche d'e-mail, inscription des personnes inconnues, examen des dossiers)
    │   │   │   ├── FileStorageService.java          [A]
    │   │   │   ├── ReferenceService.java            [C]  (listes en lecture seule)
    │   │   │   ├── SubjectService.java              [C]  (lecture seule : matières d'un professeur)
    │   │   │   ├── ExamSheetService.java            [D]  (liste des sujets d'un professeur, publication)
    │   │   │   ├── ScoreEntryService.java           [D]
    │   │   │   ├── ScoreImportService.java          [D]
    │   │   │   ├── CalculationService.java          [E]
    │   │   │   ├── SemesterVisibilityService.java   [E]
    │   │   │   ├── AuditService.java                [E]
    │   │   │   ├── ResultService.java               [B]
    │   │   │   ├── ProfessorRosterService.java      [B]
    │   │   │   └── PdfExportService.java            [B]
    │   │   ├── security/                    [A]
    │   │   │   ├── CsrfTokenManager.java
    │   │   │   ├── LoginThrottle.java       (map d'instance, sans static)
    │   │   │   └── AccessPolicy.java
    │   │   ├── filter/                      [A]
    │   │   │   ├── EncodingFilter.java
    │   │   │   ├── SecurityHeadersFilter.java
    │   │   │   ├── AuthenticationFilter.java
    │   │   │   ├── RoleFilter.java
    │   │   │   └── CsrfFilter.java
    │   │   ├── web/
    │   │   │   ├── auth/                    [A]
    │   │   │   │   ├── EmailCheckServlet.java
    │   │   │   │   ├── LoginServlet.java
    │   │   │   │   ├── LogoutServlet.java
    │   │   │   │   ├── StudentRegistrationServlet.java
    │   │   │   │   ├── ProfessorRegistrationServlet.java
    │   │   │   │   └── DocumentFileServlet.java
    │   │   │   ├── admin/                   [A]
    │   │   │   │   └── RegistrationReviewServlet.java
    │   │   │   ├── reference/               [C]
    │   │   │   │   └── ReferenceJsonServlet.java
    │   │   │   ├── exam/                    [D]
    │   │   │   │   ├── ExamSheetListServlet.java
    │   │   │   │   ├── ScoreEntryServlet.java
    │   │   │   │   └── ScoreImportServlet.java
    │   │   │   ├── student/                 [B]
    │   │   │   │   ├── StudentDashboardServlet.java
    │   │   │   │   ├── StudentResultServlet.java
    │   │   │   │   ├── ScoreRecordPdfServlet.java
    │   │   │   │   └── BulletinPdfServlet.java
    │   │   │   └── professor/               [B]
    │   │   │       ├── ProfessorDashboardServlet.java
    │   │   │       └── StudentRosterServlet.java
    │   │   ├── validation/
    │   │   │   ├── ValidationResult.java        [A]
    │   │   │   ├── RegistrationValidator.java   [A]  (la règle des mineurs se trouve ici)
    │   │   │   ├── UploadValidator.java         [A]
    │   │   │   └── ScoreValidator.java          [D]
    │   │   ├── xlsx/                        [D]
    │   │   │   ├── XlsxReader.java
    │   │   │   ├── SharedStringsParser.java
    │   │   │   ├── SheetParser.java
    │   │   │   └── XlsxRow.java
    │   │   ├── pdf/                         [B]
    │   │   │   ├── PdfDocument.java
    │   │   │   ├── PdfPage.java
    │   │   │   ├── PdfTable.java
    │   │   │   ├── PdfTextEncoder.java
    │   │   │   ├── ScoreRecordPdfBuilder.java
    │   │   │   └── BulletinPdfBuilder.java
    │   │   └── exception/                   [A]
    │   │       ├── DataAccessException.java
    │   │       ├── BusinessRuleException.java
    │   │       ├── AccessDeniedException.java
    │   │       └── ImportFormatException.java
    │   └── webapp/
    │       ├── index.jsp
    │       ├── META-INF/
    │       │   └── context.xml              [A]  (cookie de session : HttpOnly, SameSite)
    │       ├── assets/
    │       │   ├── css/
    │       │   │   ├── theme.css            [B]
    │       │   │   ├── layout.css           [B]
    │       │   │   ├── tables.css           [B]
    │       │   │   └── forms.css            [A]
    │       │   ├── js/
    │       │   │   ├── app.js               [B]
    │       │   │   ├── TableFilter.js       [B]
    │       │   │   ├── FormValidator.js     [A]
    │       │   │   ├── MinorFieldsToggle.js [A]
    │       │   │   ├── CascadingSelect.js   [C]  (filtres de listes et listes d'inscription)
    │       │   │   └── ScoreGrid.js         [D]
    │       │   └── img/
    │       │       └── logo.svg
    │       └── WEB-INF/
    │           ├── web.xml
    │           ├── tags/                    [B]
    │           │   ├── layout.tag
    │           │   ├── navigation.tag
    │           │   └── alerts.tag
    │           └── views/
    │               ├── auth/                [A]
    │               │   ├── email.jsp
    │               │   ├── login.jsp
    │               │   ├── register-student.jsp
    │               │   ├── register-professor.jsp
    │               │   └── pending.jsp
    │               ├── admin/               [A]
    │               │   └── registrations.jsp
    │               ├── exam/                [D]
    │               │   ├── sheet-list.jsp
    │               │   ├── score-entry.jsp
    │               │   └── score-import.jsp
    │               ├── student/             [B]
    │               │   ├── dashboard.jsp
    │               │   └── results.jsp
    │               ├── professor/           [B]
    │               │   ├── dashboard.jsp
    │               │   └── roster.jsp
    │               └── error/               [A]
    │                   ├── 403.jsp
    │                   ├── 404.jsp
    │                   └── 500.jsp
    └── test/
        ├── java/mg/scorecalculator/
        │   ├── calculation/
        │   │   ├── CalculationServiceTest.java            [E]
        │   │   └── SemesterVisibilityServiceTest.java     [E]
        │   ├── security/AccessPolicyTest.java             [A]  (étudiant contre étudiant, professeur contre professeur)
        │   ├── validation/RegistrationValidatorTest.java  [A]  (règle des mineurs)
        │   └── xlsx/XlsxReaderTest.java                   [D]
        └── resources/fixtures/                            [D]  (valid.xlsx, duplicate-rows.xlsx, bad-mark.xlsx)
```

**Éléments supprimés par rapport à la version 1 :** le générateur d'examens (formulaire de sujet, questions, choix, `ExamSheetFormServlet`, `QuestionBuilder.js`), les examens en ligne (tentatives, réponses, chronomètre, correction), les formulaires de matières et d'inscriptions, la page d'activation de première connexion, le hachage des mots de passe et la page d'administration du semestre actif (désormais un modèle SQL).

## 6. Base de données (`database/01_schema.sql`)

```
user_account      id, email (unique), role, status (ACTIVE|PENDING|REJECTED|DISABLED), created_at
student           user_id (PK), student_number (unique), last_name, first_names, birth_date, birth_place, sex, phone,
                  address, id_card_number, birth_certificate_number, guardian_name, guardian_phone
professor         user_id (PK), last_name, first_names, profession, id_card_number (unique), department_id,
                  main_subject, phone, address
identity_document id, user_id, type (ID_CARD_FRONT|ID_CARD_BACK|BIRTH_CERTIFICATE|PHOTO), stored_name, mime_type,
                  size_bytes, uploaded_at, review_status, reviewed_by, reviewed_at
department        id, code, name
formation         id, code, name
mention           id, formation_id, code, name
parcours          id, mention_id, code, name
study_level       id, code (L1..M2), rank
semester          id, level_id, number (1..10)
academic_year     id, label, starts_on, ends_on
academic_period   id, academic_year_id, active_semester_parity, is_current
teaching_unit     id, parcours_id, semester_id, academic_year_id, code, name, credits
subject           id, teaching_unit_id, professor_id, code, name, credits, pass_threshold
enrollment        id, student_id, parcours_id, level_id, academic_year_id, status
exam_sheet        id, subject_id, title, type (CC|EXAM), session (NORMAL|RETAKE), exam_date, weight, total_marks,
                  status (OPEN|PUBLISHED), published_at
score             id, exam_sheet_id, student_id, value (DECIMAL 5,2), absent, source (MANUAL|XLSX),
                  entered_by, updated_at
academic_rule     id, academic_year_id, unit_pass, semester_pass, year_pass, eliminatory_mark, compensation
audit_log         id, user_id, action, entity, entity_id, old_value, new_value, created_at
```

**Qui écrit quoi.** L'application écrit uniquement dans : `user_account`, `student`, `professor`, `identity_document` (inscription des personnes inconnues et examen de leur dossier), `score`, `exam_sheet.status` et `published_at`, ainsi que `audit_log`. Toutes les autres tables sont en **lecture seule** pour l'application et sont remplies par les scripts de l'établissement.

**Clés uniques :** `enrollment(student_id, academic_year_id)`, `score(exam_sheet_id, student_id)`.
Toutes les relations utilisent des clés étrangères. Les contraintes `CHECK` renforcent les valeurs autorisées (rôles, états, types, sources).

## 7. Routes

| URL | Servlet | Accès |
|---|---|---|
| `/auth/email` | EmailCheckServlet | public (tentatives limitées) |
| `/auth/login`, `/auth/logout` | LoginServlet, LogoutServlet | public / connecté |
| `/auth/register/student` | StudentRegistrationServlet | public, adresse e-mail inconnue uniquement |
| `/auth/register/professor` | ProfessorRegistrationServlet | public, adresse e-mail inconnue uniquement |
| `/files/document` | DocumentFileServlet | propriétaire ou administrateur |
| `/reference` | ReferenceJsonServlet | public (listes uniquement) |
| `/admin/registrations` | RegistrationReviewServlet | administrateur |
| `/professor/dashboard` | ProfessorDashboardServlet | professeur |
| `/professor/sheets` | ExamSheetListServlet | professeur |
| `/professor/scores` | ScoreEntryServlet (grille, enregistrement, publication) | professeur |
| `/professor/scores/import` | ScoreImportServlet | professeur |
| `/professor/students` | StudentRosterServlet (filtres : niveau, parcours, année) | professeur |
| `/student/dashboard` | StudentDashboardServlet | étudiant |
| `/student/results` | StudentResultServlet | étudiant |
| `/student/record.pdf` | ScoreRecordPdfServlet | étudiant |
| `/student/bulletin.pdf` | BulletinPdfServlet | étudiant |

## 8. Assemblage des composants

```
AppBootstrap.contextInitialized
  AppConfig         <- new PropertiesLoader()
  ConnectionFactory <- new ConnectionFactory(config)
  TransactionRunner <- new TransactionRunner(connectionFactory)
  Vocabulary        <- new Vocabulary()
  DaoRegistry       <- new DaoRegistry()
  ServiceRegistry   <- new ServiceRegistry(config, vocabulary, transactionRunner, daos)
  new FilterRegistrar(context, services).register()
  new ServletRegistrar(context, services).register()
```

- Les méthodes des DAO reçoivent la `Connection` comme premier argument ; **un appel de service équivaut donc à une transaction** (`TransactionRunner`).
- `ConnectionFactory` utilise une instance de `MysqlDataSource`.
- `ServletRegistrar` définit également les limites d'envoi (`MultipartConfigElement`) pour les servlets d'inscription et d'importation.
- Ordre des filtres : `EncodingFilter`, `SecurityHeadersFilter`, `AuthenticationFilter`, `RoleFilter`, `CsrfFilter`.
- Ajouter une classe signifie ajouter une ligne dans le registre correspondant.

## 9. Règles de calcul et de visibilité (`CALCULATION_RULES.md`)

1. **Note de matière** = somme des (notes des sujets ramenées sur 20 × coefficient) divisée par la somme des coefficients. En cas de rattrapage, la meilleure note est conservée.
2. **Moyenne d'UE** = somme des (notes de matière × crédits de la matière) divisée par la somme des crédits. L'UE est validée si cette moyenne est au moins égale à `unit_pass` (10 par défaut).
3. **Moyenne semestrielle** = somme des (moyennes d'UE × crédits de l'UE) divisée par la somme des crédits.
4. **Semestre validé** si toutes les UE sont validées ou, lorsque la compensation est activée, si la moyenne est au moins égale à `semester_pass` et qu'aucune matière n'est en dessous de `eliminatory_mark` (5 par défaut).
5. **Année** = la paire de semestres (1-2, 3-4, ...), pondérée par les crédits, avec la même règle de compensation et `year_pass`.
6. **Une absence compte comme 0.** Une note **manquante** donne `INCOMPLETE`, jamais 0.
7. `BigDecimal`, échelle 2, `RoundingMode.HALF_UP`, arrondi uniquement sur la valeur finale de chaque niveau.
8. Un étudiant voit une note uniquement lorsque son sujet est `PUBLISHED`. Les moyennes sont calculées uniquement à partir des sujets publiés.
9. **Règle pair/impair**, selon le semestre actif dans `academic_period` :
   - Semestre impair actif : seul ce semestre est affiché.
   - Semestre pair actif : les deux semestres de la paire sont affichés, ainsi que le résultat annuel.
   - Cette règle s'applique aux étudiants et aux professeurs pour leurs propres matières.
10. **Liste des étudiants d'un professeur :** une inscription apparaît lorsque `enrollment.parcours_id = teaching_unit.parcours_id`, `enrollment.level_id = semester.level_id`, que l'année académique correspond **et** que `subject.professor_id` est celui du professeur connecté. Le filtre de niveau (L2, M1, ...) réduit uniquement cet ensemble ; il ne l'élargit jamais.

## 10. Saisie des notes et importation XLSX (`XLSX_FORMAT.md`)

- Un professeur choisit l'un des sujets d'examen de **ses propres** matières, saisit les notes dans la grille (ou importe un fichier), enregistre, puis **publie** le sujet. Les étudiants ne voient rien avant la publication.
- XLSX : première feuille uniquement. Ligne d'en-tête : `student_number | last_name | first_names | score | absent`.
- Tout ou rien : tout étudiant inconnu, étudiant non inscrit dans le parcours et le niveau du sujet, note en dehors de l'intervalle allant de 0 au total du sujet ou ligne en double entraîne le rejet du fichier entier ; toutes les erreurs sont indiquées avec leur numéro de ligne.
- Limites sur la taille du fichier et sur la taille après décompression. Les entités XML externes sont désactivées. Les formules ne sont jamais évaluées.
- Après publication, un sujet est en lecture seule. Une correction passe par le service et inscrit `old_value` et `new_value` dans `audit_log`.

## 11. Sécurité (non négociable)

- **Connexion :** e-mail + identifiant institutionnel (voir section 3). Limitation des tentatives par e-mail et par adresse réseau. Message d'échec générique. Nouvel identifiant de session après connexion. Délai d'expiration de 30 minutes. Les cookies sont `HttpOnly`, `Secure` sous HTTPS et `SameSite`.
- La **propriété** est vérifiée dans les services via `AccessPolicy`. Les requêtes d'un professeur filtrent toujours sur `subject.professor_id` ; celles d'un étudiant sur l'identifiant de l'utilisateur en session. Ne faites jamais confiance à un identifiant provenant d'une URL ou d'un formulaire.
- Jeton **CSRF** sur chaque POST. Pour les formulaires multipart (inscription, importation), le jeton est transmis dans l'URL de l'action, car un filtre ne peut pas lire les champs multipart sans consommer le corps de la requête.
- La **sortie** est échappée avec `<c:out>`. Aucun scriptlet.
- Les **images d'identité** (inscription de personnes inconnues uniquement) sont stockées dans `/var/lib/score-calculator/uploads`, en dehors du WAR, sous des noms aléatoires, au format JPEG ou PNG uniquement (vérification des premiers octets du fichier), avec une taille maximale de 5 Mo. Elles sont servies uniquement par `DocumentFileServlet` au propriétaire ou à un administrateur.
- Ne versionnez **jamais** `db.properties` ni de vrais documents d'identité. Les données de démonstration sont fictives.

## 12. Workflow Git

- Un seul dépôt, `score-calculator`, dans l'organisation GitHub.
- Branches : `main` (prête pour la démonstration, protégée), `develop` (intégration), `feature/<module>-<task>` (par exemple `feature/d-xlsx-import`).
- Une pull request par tâche vers `develop`, un relecteur d'un **autre** module, CI au vert.
- Messages de commit : `feat(exam): add score grid`.
- Tout le monde effectue au moins un commit par jour, avec uniquement du code fonctionnel.

## 13. Planning jusqu'à dimanche

| Jour | Objectif |
|---|---|
| Lun. 14 | Installation, envoi du squelette contenant tous les fichiers, `pom.xml`, schéma, **squelette fonctionnel** (vérification de l'e-mail, connexion, tableau de bord, déconnexion à travers toutes les couches) |
| Mar. 15 | Modèles, interfaces DAO, signatures des services (les contrats), données de démonstration chargées, `check-rules.sh` exécuté dans la CI |
| Mer. 16 | Connexion, données académiques en lecture seule, DAO JDBC, inscription des personnes inconnues |
| Jeu. 17 | Saisie et publication des notes (D), calculs et tests associés (E) |
| Ven. 18 | Pages de résultats, listes, PDF (B), importation XLSX (D), examen des dossiers par l'administration (A) |
| Sam. 19 | Fusion, exécution de `TEST_CHECKLIST.md`, corrections. Aucune nouvelle fonctionnalité après midi |
| Dim. 20 | Données de démonstration, répétition, fusion vers `main` |

En cas de retard, terminez dans cet ordre : connexion et rôles, saisie des notes, calculs, résultats étudiants ; puis PDF, importation XLSX, inscription des personnes inconnues avec examen par l'administration. L'arborescence reste identique ; les fonctionnalités inachevées restent sous forme de squelettes avec un message clair « pas encore disponible ».

## 14. Règle de modification : contrats figés, implémentations libres

- **Figés :** les packages, les signatures des méthodes publiques des interfaces DAO et des services, le schéma de la base de données, les routes et les chemins des vues.
- **Libres :** tout ce qui se trouve à l'intérieur d'une classe, les méthodes auxiliaires privées et les fichiers supplémentaires dans votre propre package (listez-les dans la PR).
- Modifier un élément figé ou réintégrer un élément hors périmètre (générateur d'examens, mots de passe, formulaires de matières) nécessite une pull request qui met à jour ce document et est approuvée par tous les modules concernés. Seul un bug avéré ou une exigence de l'enseignant peut le justifier.

## 15. Démarrer sur Ubuntu 24

```
sudo apt update
sudo apt install openjdk-21-jdk maven mysql-server tomcat10 git
sudo mysql < database/00_create_database.sql
sudo mysql score_calculator < database/01_schema.sql
sudo mysql score_calculator < database/02_reference_data.sql
sudo mysql score_calculator < database/03_demo_data.sql      # données fictives
mvn clean package
sudo cp target/score-calculator.war /var/lib/tomcat10/webapps/
```

L'envoi de fichiers (inscription de personnes inconnues) nécessite un dossier appartenant à l'utilisateur `tomcat` et une autorisation systemd ; sinon, l'opération échouera :

```
sudo mkdir -p /var/lib/score-calculator/uploads
sudo chown tomcat:tomcat /var/lib/score-calculator/uploads
sudo systemctl edit tomcat10        # ajoutez les deux lignes ci-dessous, enregistrez et quittez
#   [Service]
#   ReadWritePaths=/var/lib/score-calculator/uploads
sudo systemctl restart tomcat10
```

L'application est accessible à l'adresse `http://localhost:8080/score-calculator/`. Les détails complets se trouvent dans `INSTALL_UBUNTU.md` ; le chargement des vraies données est expliqué dans `DATA_LOADING.md`.
