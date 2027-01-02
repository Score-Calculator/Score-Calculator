# Score-Calculator : Architecture

Architecture de référence du projet. Version 3 (périmètre réduit, connexion par numéro d'immatriculation) du 14 décembre 2026. Date limite : dimanche 20 décembre 2026.

Ce document est le contrat entre les cinq modules. La structure (section 5) est complète : chaque fichier du projet y figure avec son responsable. La règle de modification est à la section 14.

## 1. Pile technique et règles

| Élément | Choix |
|---|---|
| OS / JDK | Ubuntu 24.04, OpenJDK 21 (`maven.compiler.release` = 21) |
| Serveur | Tomcat 10.1 (Servlet 6, JSP 3.1, `jakarta.*`) |
| Build | Maven, un seul WAR : `score-calculator.war` |
| Base de données | MySQL 8.0, utf8mb4 |
| Vues | JSP + Expression Language + JSTL, sans scriptlets |
| Front end | Classes JavaScript pures, CSS pur |

**Dépendances autorisées :** Servlet, JSP et JSTL (Jakarta EE) plus le pilote JDBC MySQL. Rien d'autre dans le WAR. La lecture XLSX utilise les classes ZIP et XML du JDK. L'écriture PDF est notre propre code. JUnit est autorisé **en portée test uniquement** (jamais empaqueté).

Si l'enseignant impose Java 17 : mettre `release` à 17 et faire pointer `JAVA_HOME` de Tomcat vers le JDK 17.

### La règle « instances uniquement » (capitale)

- Aucun type primitif n'est **déclaré** dans notre code : pas de `int`, `long`, `double`, `boolean`, `char`. On utilise `Integer`, `Long`, `Double`, `Boolean`, `String` et des objets. Pas de `for (int i ...)` : for-each ou streams.
- Aucun champ, méthode ou classe imbriquée `static`. Pas de `enum` (ses constantes sont statiques). Pas de singleton écrit par nous. Pas de classe utilitaire statique.
- Les valeurs autorisées (rôles, statuts, types) vivent dans une seule instance de `Vocabulary`, créée par `AppBootstrap` et transmise par constructeur.
- Chaque DAO, service, filtre et servlet est une instance qui reçoit ses dépendances par son constructeur.
- Pas de `@WebServlet` : `AppBootstrap` crée chaque servlet et chaque filtre avec `new` et enregistre l'instance dans le `ServletContext`.
- Les notes, moyennes et coefficients sont des `Double` (une note vaut au plus 20, avec 2 décimales). Le calcul arrondit la valeur finale de chaque niveau à 2 décimales et **ne compare que des valeurs arrondies** avec `compareTo` ; les tests aux limites (9,99, 9,995, 10,00) sont obligatoires. Les objets wrappers se comparent avec `equals` ou `compareTo`, jamais avec `==`.
- Les paramètres SQL utilisent `setObject`. Les lectures utilisent `getObject(colonne, Integer.class)` et équivalents.
- Les signatures du JDK et des frameworks peuvent dé-boxer en interne. On passe des objets et on ne stocke jamais de primitif ni de tableau de primitifs dans nos propres champs.
- `scripts/check-rules.sh` rejette `static`, `enum` et les déclarations de primitifs dans `src/main/java`. Il s'exécute dans la CI et fait partie de la checklist des PR. C'est un filet de sécurité : les relecteurs tranchent les faux positifs.

## 2. Périmètre

L'application se limite à la **saisie des notes, au calcul des notes et à la validation**. Tout ce qui est en amont est chargé dans la base par l'établissement.

**Dans le périmètre (ce que fait l'application)**

- Laisser les personnes connues se connecter avec leur **numéro d'immatriculation (matricule) et un mot de passe**. Le rôle (étudiant ou professeur) est détecté automatiquement à partir du numéro.
- **Saisie des notes :** à la main (grille) ou par import XLSX, par feuille d'examen et par étudiant, puis publication de la feuille.
- **Calcul et validation :** note de matière, moyenne d'UE, moyenne de semestre, moyenne annuelle, et verdict (validé ou non) à chaque niveau.
- **Affichage :** un étudiant voit uniquement ses propres résultats et télécharge son relevé de notes et son bulletin en PDF. Un professeur liste les étudiants d'un niveau et ne voit les notes que dans ses propres matières. Un professeur qui enseigne plusieurs matières ou mentions choisit d'abord celle sur laquelle il travaille.
- **Inscription, uniquement pour une personne absente de la base :** informations d'identité, images de documents, règle des mineurs. Un administrateur la vérifie.

**Hors périmètre (non développé)**

- Créer des comptes pour des personnes déjà dans la base. Elles existent ; elles se connectent seulement.
- Créer ou modifier des examens : pas de constructeur d'examen, pas de questions, pas d'examen en ligne, pas de minuteur, pas de correction de réponses.
- Créer des matières, des UE, des inscriptions pédagogiques ou toute partie de la structure académique dans l'application.
- Formulaires d'identification et dépôt de documents pour les personnes connues.
- Réinitialisation du mot de passe, et toute modification des informations personnelles (les personnes présentes dans la base ne peuvent pas modifier leur profil).

**Chargé par l'établissement** (scripts SQL, voir `docs/DATA_LOADING.md`) : les personnes, leurs numéros d'immatriculation et leurs profils, la structure académique (formations, mentions, parcours, niveaux, semestres, années, UE), les matières avec leur professeur, leurs crédits et leur seuil de validation, les inscriptions pédagogiques, les feuilles d'examen (titre, type, session, date, coefficient, total de points), les règles académiques et le semestre actif.

Tout ce qui est hors périmètre peut être réintroduit plus tard par une pull request qui met à jour ce document (section 14).

## 3. Comptes et hypothèses

À confirmer avec l'enseignant lundi.

- **Connexion :** numéro d'immatriculation + mot de passe. Il n'y a pas de connexion par e-mail. Le rôle (étudiant ou professeur) est détecté à partir du numéro dans la base. Dès que le numéro et le mot de passe sont corrects, la personne entre : rien n'est créé et aucune information n'est modifiée. Un e-mail, s'il est stocké, ne sert que de contact.
- La connexion est limitée en fréquence par numéro d'immatriculation et par adresse. Un échec donne un seul message générique. Un nouvel identifiant de session est créé après un succès.
- **Les comptes des personnes connues** sont chargés par l'établissement (statut `INACTIVE` jusqu'à la première connexion).
- **Première connexion (activation) : décision D1 pour l'équipe, à trancher d'ici mardi.**
  - *Option A (par défaut) :* `/auth/activate`. La personne donne son numéro d'immatriculation et une preuve (étudiants : date de naissance ; professeurs : numéro de carte d'identité) et choisit un mot de passe. Le compte passe à `ACTIVE`. Cela ne crée aucun compte et ne modifie aucune information : cela fixe seulement le mot de passe.
  - *Option B :* l'établissement charge les comptes déjà `ACTIVE` avec un mot de passe haché (les données de démonstration font ainsi). Dans ce cas `ActivationServlet.java` et `activate.jsp` sont supprimés par une pull request avant mardi soir.
- **Inscription d'une personne inconnue** (la seule création de compte de l'application). La page de connexion y renvoie. Elle est refusée si le numéro d'immatriculation existe déjà dans la base.
  - Étudiant : numéro d'immatriculation, identité (noms, date et lieu de naissance, sexe, téléphone, adresse, numéro de carte d'identité) et un mot de passe choisi. **S'il est mineur :** numéro de l'acte de naissance, nom et téléphone du responsable légal, et photos à téléverser.
  - Professeur : numéro d'immatriculation, noms, profession, numéro de carte d'identité, département, matière principale, téléphone, adresse, image de la carte d'identité, et un mot de passe choisi.
  - Le compte est créé `PENDING`. Un administrateur examine les documents sur `/admin/registrations` et approuve ou rejette. Après approbation, l'établissement rattache l'inscription pédagogique ou les matières par SQL (`docs/DATA_LOADING.md`).
- Rôles : `STUDENT`, `PROFESSOR`, `ADMIN`.
- Hiérarchie (chargée) : formation, mention, parcours, niveau (L1 à M2), semestre (1 à 10), UE, matière, feuille d'examen.
- Les notes sont sur 20 et sont des valeurs `Double`. Une note appartient à une feuille d'examen et à un étudiant ; sa source est `MANUAL` ou `XLSX`.
- **Résultats de l'étudiant et semestre actif.** Le semestre actif (impair ou pair) est fixé par SQL dans `academic_period`.
  - Semestre impair actif : l'étudiant voit uniquement le relevé de ce semestre.
  - Semestre pair actif : l'étudiant **choisit** entre le semestre impair de la paire (par exemple S1) et le semestre pair (S2). Le verdict de l'année apparaît sur la vue du semestre pair, car il a besoin des deux.
  - Le serveur vérifie le semestre choisi par rapport à la liste autorisée ; la valeur envoyée par le navigateur n'est jamais crue.
- **Travail du professeur.** Un professeur ne travaille que sur ce que la base lui attribue (`subject.professor_id`). Rien n'est créé : les matières, mentions et feuilles d'examen sont chargées. Quand un professeur enseigne plusieurs matières ou plusieurs mentions, le tableau de bord demande d'abord laquelle remplir ; s'il n'en a qu'une, elle s'ouvre directement.

## 4. Couches

```
Navigateur
  -> Filtres    (encodage, en-têtes de sécurité, authentification, rôle, CSRF)
  -> Servlets   (lisent la requête, appellent UN service, choisissent une JSP)
  -> Services   (règles métier, contrôle de propriété, une transaction par appel)
  -> DAO        (interface + implémentation JDBC, PreparedStatement uniquement)
  -> MySQL
```

Une servlet n'écrit jamais de SQL. Une JSP ne calcule jamais de note. Un DAO ne prend jamais de décision. Aucune couche n'est sautée et rien n'appelle en sens inverse.

## 5. Arborescence complète

Responsables : **[A]** comptes et sécurité, **[B]** affichage étudiant, listes, PDF, **[C]** données académiques de référence (lecture seule) et chargement des données, **[D]** saisie des notes et import XLSX, **[E]** calcul, base de données, build (Fiaro est aussi responsable de la base).

```
score-calculator/
├── .github/
│   ├── pull_request_template.md
│   └── workflows/build.yml                  [E]  (mvn clean package + scripts/check-rules.sh)
├── .gitignore
├── README.md
├── pom.xml                                  [E]
├── scripts/
│   └── check-rules.sh                       [E]  (rejette static / enum / déclarations de primitifs)
├── database/
│   ├── 00_create_database.sql               [E]
│   ├── 01_schema.sql                        [E]
│   ├── 02_reference_data.sql                [C]  (niveaux, semestres, formations, parcours, départements, années, règles)
│   ├── 03_demo_data.sql                     [E]  (fausses personnes, matières, inscriptions, feuilles, notes)
│   └── 04_admin_tasks.sql                   [E]  (modèles commentés : approuver une inscription, fixer le semestre
│                                                  actif, attribuer une matière, inscrire un étudiant, ajouter une feuille)
├── docs/
│   ├── ARCHITECTURE.md
│   ├── INSTALL_UBUNTU.md
│   ├── DATA_LOADING.md                      (qui charge quoi, dans quel ordre)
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
    │   │   └── db.properties.example        (db.properties est ignoré par git)
    │   ├── java/com/scorecalculator/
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
    │   │   │   ├── AuthenticationService.java       [A]  (connexion, activation à la première connexion)
    │   │   │   ├── RegistrationService.java         [A]  (inscription des inconnus, validation)
    │   │   │   ├── FileStorageService.java          [A]
    │   │   │   ├── ReferenceService.java            [C]  (listes en lecture seule)
    │   │   │   ├── SubjectService.java              [C]  (lecture seule : matières et mentions d'un professeur)
    │   │   │   ├── ExamSheetService.java            [D]  (liste les feuilles d'un professeur, publication)
    │   │   │   ├── ScoreEntryService.java           [D]
    │   │   │   ├── ScoreImportService.java          [D]
    │   │   │   ├── CalculationService.java          [E]
    │   │   │   ├── SemesterVisibilityService.java   [E]  (quels semestres un étudiant peut choisir)
    │   │   │   ├── AuditService.java                [E]
    │   │   │   ├── ResultService.java               [B]
    │   │   │   ├── ProfessorRosterService.java      [B]
    │   │   │   └── PdfExportService.java            [B]
    │   │   ├── security/                    [A]
    │   │   │   ├── PasswordHasher.java      (PBKDF2WithHmacSHA256)
    │   │   │   ├── CsrfTokenManager.java
    │   │   │   ├── LoginThrottle.java       (map d'instance, pas de static)
    │   │   │   └── AccessPolicy.java
    │   │   ├── filter/                      [A]
    │   │   │   ├── EncodingFilter.java
    │   │   │   ├── SecurityHeadersFilter.java
    │   │   │   ├── AuthenticationFilter.java
    │   │   │   ├── RoleFilter.java
    │   │   │   └── CsrfFilter.java
    │   │   ├── web/
    │   │   │   ├── auth/                    [A]
    │   │   │   │   ├── LoginServlet.java
    │   │   │   │   ├── ActivationServlet.java    (décision D1, voir section 3)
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
    │   │   │   ├── RegistrationValidator.java   [A]  (la règle des mineurs est ici)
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
    │       │   │   ├── CascadingSelect.js   [C]  (filtres des listes et listes d'inscription)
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
    │               │   ├── login.jsp
    │               │   ├── activate.jsp         (décision D1)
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
        │   │   ├── CalculationServiceTest.java            [E]  (limites 9,99 / 9,995 / 10,00)
        │   │   └── SemesterVisibilityServiceTest.java     [E]
        │   ├── security/AuthenticationServiceTest.java    [A]  (connexion, limitation, activation)
        │   ├── security/AccessPolicyTest.java             [A]  (étudiant vs étudiant, professeur vs professeur)
        │   ├── validation/RegistrationValidatorTest.java  [A]  (règle des mineurs)
        │   └── xlsx/XlsxReaderTest.java                   [D]
        └── resources/fixtures/                            [D]  (valid.xlsx, duplicate-rows.xlsx, bad-mark.xlsx)
```

**Ce qui a été retiré par rapport à la version 1 :** le constructeur d'examen (formulaire de feuille, questions, choix, `ExamSheetFormServlet`, `QuestionBuilder.js`), les examens en ligne (tentatives, réponses, minuteur, correction), les formulaires de matières et d'inscriptions pédagogiques, la connexion par e-mail, et la page admin du semestre actif (devenue un modèle SQL).

## 6. Base de données (`database/01_schema.sql`)

```
user_account      id, registration_number (unique), email (contact, facultatif), role, password_hash, salt,
                  status (ACTIVE|INACTIVE|PENDING|REJECTED|DISABLED), created_at
student           user_id (PK), last_name, first_names, birth_date, birth_place, sex, phone,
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

**Qui écrit quoi.** L'application **écrit** uniquement : `user_account`, `student`, `professor`, `identity_document` (inscription des inconnus et leur validation), le hachage du mot de passe à la première connexion (décision D1), `score`, `exam_sheet.status` et `published_at`, et `audit_log`. Toutes les autres tables sont en **lecture seule** pour l'application et sont remplies par les scripts de l'établissement.

**Clés uniques :** `user_account(registration_number)`, `enrollment(student_id, academic_year_id)`, `score(exam_sheet_id, student_id)`.
Toutes les relations sont des clés étrangères. Des contraintes `CHECK` protègent les valeurs autorisées (rôles, statuts, types, sources). Les notes sont stockées en `DECIMAL(5,2)` (exact) et lues dans un `Double`.

## 7. Routes

| URL | Servlet | Accès |
|---|---|---|
| `/auth/login`, `/auth/logout` | LoginServlet, LogoutServlet | public (limité en fréquence) / connecté |
| `/auth/activate` | ActivationServlet (décision D1) | public (première connexion) |
| `/auth/register/student` | StudentRegistrationServlet | public, numéro d'immatriculation inconnu uniquement |
| `/auth/register/professor` | ProfessorRegistrationServlet | public, numéro d'immatriculation inconnu uniquement |
| `/files/document` | DocumentFileServlet | propriétaire ou admin |
| `/reference` | ReferenceJsonServlet | public (listes uniquement) |
| `/admin/registrations` | RegistrationReviewServlet | admin |
| `/professor/dashboard` | ProfessorDashboardServlet | professeur |
| `/professor/sheets` | ExamSheetListServlet (choisir d'abord la matière ou la mention s'il y en a plusieurs) | professeur |
| `/professor/scores` | ScoreEntryServlet (grille, enregistrer, publier) | professeur |
| `/professor/scores/import` | ScoreImportServlet | professeur |
| `/professor/students` | StudentRosterServlet (filtres : niveau, parcours, année) | professeur |
| `/student/dashboard` | StudentDashboardServlet | étudiant |
| `/student/results` | StudentResultServlet (choix du semestre) | étudiant |
| `/student/record.pdf` | ScoreRecordPdfServlet | étudiant |
| `/student/bulletin.pdf` | BulletinPdfServlet | étudiant |

## 8. Câblage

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

- Les méthodes DAO reçoivent la `Connection` en premier argument : **un appel de service égale une transaction** (`TransactionRunner`).
- `ConnectionFactory` utilise une instance de `MysqlDataSource`.
- `ServletRegistrar` fixe aussi les limites de téléversement (`MultipartConfigElement`) sur les servlets d'inscription et d'import.
- Ordre des filtres : `EncodingFilter`, `SecurityHeadersFilter`, `AuthenticationFilter`, `RoleFilter`, `CsrfFilter`.
- Ajouter une classe, c'est ajouter une ligne dans le registre correspondant.

## 9. Règles de calcul et de visibilité (`CALCULATION_RULES.md`)

1. **Note de matière** = somme de (note de la feuille ramenée sur 20 x coefficient) divisée par la somme des coefficients. Pour un rattrapage, on garde la meilleure note.
2. **Moyenne d'UE** = somme de (note de matière x crédits de la matière) divisée par la somme des crédits. Validée si elle atteint `unit_pass` (10 par défaut).
3. **Moyenne de semestre** = somme de (moyenne d'UE x crédits de l'UE) divisée par la somme des crédits.
4. **Semestre validé** si toutes les UE sont validées, ou, quand la compensation est active, si la moyenne atteint `semester_pass` et qu'aucune matière n'est sous `eliminatory_mark` (5 par défaut).
5. **Année** = la paire de semestres (1-2, 3-4, ...), pondérée par les crédits, avec la même règle de compensation et `year_pass`.
6. **Un absent compte 0.** Une note **manquante** donne `INCOMPLETE`, jamais 0.
7. Les notes et moyennes sont des `Double`. La valeur finale de chaque niveau est arrondie à 2 décimales, à la hausse à partir de 5, avec une petite correction pour que 9,995 devienne 10,00 et non 9,99. Seules les valeurs arrondies sont comparées aux seuils. Les tests aux limites sont dans `CalculationServiceTest`.
8. Un étudiant ne voit une note que si sa feuille est `PUBLISHED`. Les moyennes ne sont calculées qu'à partir de feuilles publiées.
9. **Règle pair/impair (résultats de l'étudiant)**, selon le semestre actif dans `academic_period` :
   - Semestre impair actif : seul le relevé de ce semestre est disponible.
   - Semestre pair actif : l'étudiant choisit entre le semestre impair de la paire et le semestre pair. Le résultat de l'année est affiché sur la vue du semestre pair.
   - Le semestre choisi est vérifié côté serveur (`SemesterVisibilityService`). Un professeur voit le semestre de la matière qu'il a sélectionnée.
10. **Liste du professeur :** une inscription apparaît quand `enrollment.parcours_id = teaching_unit.parcours_id`, `enrollment.level_id = semester.level_id`, l'année académique correspond, **et** `subject.professor_id` est le professeur connecté. Le filtre de niveau (L2, M1, ...) ne fait que restreindre cet ensemble ; il ne l'élargit jamais.

## 10. Saisie des notes et import XLSX (`XLSX_FORMAT.md`)

- Un professeur ne travaille que sur ce que la base lui attribue. S'il a plusieurs matières ou mentions, il choisit d'abord laquelle remplir. Il choisit une des feuilles d'examen de **cette** matière, saisit les notes dans la grille (ou importe un fichier), enregistre, puis **publie** la feuille. Les étudiants ne voient rien avant la publication.
- XLSX : première feuille uniquement. Ligne d'en-tête : `registration_number | last_name | first_names | score | absent`.
- Tout ou rien : un étudiant inconnu, un étudiant non inscrit dans le parcours et le niveau de la feuille, une note hors de 0 à total de la feuille, ou une ligne en double fait rejeter tout le fichier et liste chaque erreur avec son numéro de ligne.
- Limites sur la taille du fichier et sur la taille décompressée. Entités XML externes désactivées. Les formules ne sont jamais évaluées.
- Après publication, une feuille est en lecture seule. Une correction passe par le service et écrit `old_value` et `new_value` dans `audit_log`.

## 11. Sécurité (non négociable)

- **Connexion :** numéro d'immatriculation + mot de passe (PBKDF2WithHmacSHA256, sel par utilisateur ; voir section 3). Limitation par numéro d'immatriculation et par adresse. Message d'échec générique. Nouvel identifiant de session après la connexion. Expiration à 30 minutes. Les cookies sont `HttpOnly`, `Secure` sous HTTPS, et `SameSite`.
- **La propriété** est vérifiée dans les services via `AccessPolicy`. Les requêtes d'un professeur filtrent toujours sur `subject.professor_id` ; celles d'un étudiant sur l'identifiant de l'utilisateur en session. Ne jamais croire un identifiant venant de l'URL ou d'un formulaire.
- **CSRF :** jeton sur chaque POST. Sur les formulaires multipart (inscription, import), le jeton voyage dans l'URL de l'action, car un filtre ne peut pas lire les champs multipart sans consommer le corps de la requête.
- **Sortie :** échappée avec `<c:out>`. Pas de scriptlets.
- **Images d'identité** (inscription des inconnus uniquement) : stockées dans `/var/lib/score-calculator/uploads`, hors du WAR, sous des noms aléatoires, JPEG ou PNG uniquement (vérifiés sur les premiers octets du fichier), 5 Mo maximum. Elles ne sont servies que par `DocumentFileServlet`, au propriétaire ou à un admin.
- **Ne jamais commiter** `db.properties` ni de vrais documents d'identité. Les données de démonstration sont fausses.

## 12. Workflow Git

- Un seul dépôt, `score-calculator`, dans l'organisation GitHub.
- Branches : `main` (prête pour la démo, protégée), `develop` (intégration), `feature/<module>-<tâche>` (par exemple `feature/d-xlsx-import`).
- Une pull request par tâche vers `develop`, un relecteur d'**un autre** module, CI au vert.
- Messages de commit : `feat(exam): add score grid`.
- Chacun commite au moins une fois par jour, du code qui fonctionne uniquement.

## 13. Plan jusqu'à dimanche

| Jour | Objectif |
|---|---|
| Lun 14 | Installation, dépôt du squelette avec tous les fichiers, `pom.xml`, schéma, **squelette fonctionnel** (connexion, tableau de bord, déconnexion à travers toutes les couches) |
| Mar 15 | Modèles, interfaces DAO, signatures des services (les contrats), données de démonstration chargées, `check-rules.sh` actif dans la CI, **décision D1** |
| Mer 16 | Connexion, données académiques en lecture seule, DAO JDBC, inscription des inconnus |
| Jeu 17 | Saisie et publication des notes (D), calcul et ses tests (E) |
| Ven 18 | Pages de résultats, listes, PDF (B), import XLSX (D), validation des inscriptions par l'admin (A) |
| Sam 19 | Fusion, exécution de `TEST_CHECKLIST.md`, corrections. Aucune nouvelle fonctionnalité après midi |
| Dim 20 | Données de démo, répétition, fusion dans `main` |

Si vous prenez du retard, terminez dans cet ordre : connexion et rôles, saisie des notes, calcul, résultats étudiants ; puis PDF, import XLSX, inscription des inconnus avec validation admin. L'arborescence ne change pas ; les fonctionnalités inachevées restent des squelettes qui affichent un message clair « pas encore disponible ».

## 14. Règle de modification : contrats figés, implémentations libres

- **Figés :** les packages, les signatures publiques des interfaces DAO et des services, le schéma de la base, les routes et les chemins des vues.
- **Libres :** tout ce qui est à l'intérieur d'une classe, les méthodes privées, et les fichiers supplémentaires dans votre propre package (à lister dans la PR).
- Modifier un élément figé, ou réintroduire quelque chose de hors périmètre (constructeur d'examen, formulaires de matières, modification de profil), exige une pull request qui met à jour ce document et reçoit l'accord de tous les modules concernés. Seul un bug avéré ou une exigence de l'enseignant le justifie.

## 15. Démarrer sous Ubuntu 24

```
sudo apt update
sudo apt install openjdk-21-jdk maven mysql-server tomcat10 git
sudo mysql < database/00_create_database.sql
sudo mysql score_calculator < database/01_schema.sql
sudo mysql score_calculator < database/02_reference_data.sql
sudo mysql score_calculator < database/03_demo_data.sql      # fausses données
mvn clean package
sudo cp target/score-calculator.war /var/lib/tomcat10/webapps/
```

Les téléversements (inscription des inconnus) demandent un dossier appartenant à l'utilisateur `tomcat` et une autorisation systemd, sinon ils échouent :

```
sudo mkdir -p /var/lib/score-calculator/uploads
sudo chown tomcat:tomcat /var/lib/score-calculator/uploads
sudo systemctl edit tomcat10        # ajouter les deux lignes ci-dessous, enregistrer, quitter
#   [Service]
#   ReadWritePaths=/var/lib/score-calculator/uploads
sudo systemctl restart tomcat10
```

L'application tourne sur `http://localhost:8080/score-calculator/`. Les détails complets sont dans `INSTALL_UBUNTU.md` ; le chargement des vraies données est expliqué dans `DATA_LOADING.md`.
