# Architecture technique : application de gestion des résultats d'examens

> Document de conception. Aucune ligne de code applicatif n'a été écrite : ce fichier fixe les décisions techniques, leur justification et l'ordre de réalisation.
>
> **Légende.** Chaque décision est marquée **[Certain]** (imposée par le cahier des charges ou par le schéma réel) ou **[Hypothèse Hn]** (choix raisonnable à valider). Les hypothèses sont récapitulées en [Annexe A](#annexe-a--hypothèses-et-points-à-clarifier).

## Sommaire

1. [Project Overview](#1-project-overview)
2. [Technical Stack](#2-technical-stack)
3. [System Architecture](#3-system-architecture)
4. [Database Architecture](#4-database-architecture)
5. [Authentication & Authorization](#5-authentication--authorization)
6. [Application Workflows](#6-application-workflows)
7. [Backend Architecture](#7-backend-architecture)
8. [Frontend Architecture](#8-frontend-architecture)
9. [API Design](#9-api-design)
10. [Security Considerations](#10-security-considerations)
11. [Error Handling & Validation](#11-error-handling--validation)
12. [Project Structure](#12-project-structure)
13. [Testing Strategy](#13-testing-strategy)
14. [Implementation Roadmap](#14-implementation-roadmap)
- [Annexe A : hypothèses et points à clarifier](#annexe-a--hypothèses-et-points-à-clarifier)

---

## 1. Project Overview

### 1.1 Objectif

Application web de **saisie et de consultation des résultats d'examens universitaires**, destinée notamment à l'Université d'Antananarivo. **[Certain]**

| Utilisateur | Peut | Ne peut pas |
|-------------|------|-------------|
| **Professeur** | Voir les étudiants des groupes (mention + niveau) et matières qui lui sont attribués ; saisir et modifier les notes d'examen et le statut V/NV | Accéder à une matière ou un groupe non attribué ; consulter ou saisir pour un autre professeur |
| **Étudiant** | Consulter ses propres résultats (lecture seule) | Modifier quoi que ce soit ; voir les résultats d'un autre étudiant |

### 1.2 Périmètre

**Dans le périmètre** : page de connexion, espace professeur (sélection mention/niveau/semestre/matière, liste des étudiants, saisie, enregistrement), espace étudiant (résultats par semestre), déconnexion, gestion des erreurs et des sessions.

**Hors périmètre** (le cahier des charges ne les demande pas, donc non conçus) : inscription ou création de comptes, réinitialisation de mot de passe, gestion des étudiants/professeurs/matières, calcul de moyennes ou de mentions, export PDF, notifications, tableau de bord administrateur.

### 1.3 Principes directeurs

1. **Réutiliser l'existant** : la base de données (comptes, affectations) est la source de vérité ; on ne duplique rien.
2. **Simplicité** : un seul déploiement, trois pages, une poignée de routes. Pas de framework applicatif ni de couche d'abstraction sans besoin démontré.
3. **Le serveur décide** : rôle, droits et validité des données sont toujours vérifiés côté serveur. Le navigateur n'est qu'une interface.
4. **Intégrité avant confort** : enregistrement atomique (tout ou rien), aucune suppression de données, traçabilité des modifications de notes.

### 1.4 Lecture critique du cahier des charges

Les points suivants **ne sont pas couverts** par le schéma ni par le cahier des charges ; ils sont traités en [Annexe A](#annexe-a--hypothèses-et-points-à-clarifier) et ne sont pas inventés :

- la **signification exacte de V/NV** et son lien éventuel avec la note (aucune colonne ni règle documentée) ;
- l'absence de **semestre dans l'affectation** (`class`) : le lien niveau ↔ semestre est une hypothèse ;
- des **identifiants `prof.id` et `student.id` qui se recoupent** (deux numérotations indépendantes), alors que la page de connexion n'a qu'un champ ID ;
- le **format des mots de passe déjà présents** dans la base.

---

## 2. Technical Stack

> **Contraintes imposées [Certain].** L'application est une **Dynamic Web Application Java avec JSP**, **sans Maven**. La base MySQL `Main` existe déjà. **Aucun code applicatif ni fichier de build n'existait** : seuls le schéma (`project.sql`) et sa documentation étaient disponibles. Le reste de la pile est donc une proposition **[Hypothèse H1]** qui respecte ces contraintes.

| Couche | Choix | Justification |
|--------|-------|---------------|
| Base de données | **MySQL 8.0.16+**, InnoDB, `utf8mb4_unicode_ci` **[Certain]** | Déjà en place. 8.0.16 est requis pour que les `CHECK` (note 0-20, semestre 1-10) soient appliqués |
| Langage | **Java 17 (LTS) ou plus récent** **[H1]** | Tomcat 10.1 exige Java 11 au minimum ; 17 est un plancher raisonnable et stable |
| Conteneur | **Apache Tomcat 10.1** : Servlet 6.0, JSP 3.1, EL 5.0 **[H1]** | Conteneur simple, sessions HTTP intégrées, cookies sécurisés, filtres. Tomcat 10+ utilise l'espace de noms **`jakarta.*`** : tous les imports sont `jakarta.servlet.*`, jamais `javax.servlet.*` |
| Vues | **JSP + JSTL 3.0** (`jakarta.tags.core`, `jakarta.tags.fmt`, `jakarta.tags.functions`) et **fichiers de balises** (`.tag`) pour la mise en page | Technologie imposée ; JSTL évite les scriptlets Java dans les pages ; `<c:out>` échappe le HTML |
| Contrôleurs | **Servlets** (une par écran) et **filtres** | 3 écrans : un framework MVC n'apporterait que de la dépendance |
| Accès aux données | **JDBC + `PreparedStatement`**, pool de Tomcat exposé en **JNDI** (`jdbc/NotesDB`), pilote **mysql-connector-j** | Le schéma compte 7 tables et ~6 requêtes : un ORM serait du surdimensionnement. Les requêtes paramétrées règlent l'injection SQL. Le pool est fourni par Tomcat : aucune bibliothèque de plus |
| Hachage des mots de passe | **bcrypt**, bibliothèque `at.favre.lib:bcrypt` (2 JAR) **[H5]** | Le champ `password` est défini comme un hash (255 caractères) ; bcrypt est répandu et suffisant |
| Journalisation | **`java.util.logging`** (JDK) | Aucune dépendance ; Tomcat l'achemine vers ses propres journaux |
| Frontend | HTML + CSS + **un seul fichier JavaScript natif**, sans build | Les menus en cascade et la validation de confort ne justifient aucun framework. Tout le contrôle reste côté serveur |
| Build et dépendances | **Projet « Dynamic Web Project »** (Eclipse) ou IntelliJ + Smart Tomcat, JAR copiés à la main, **sans Maven** **[Certain]** | La disposition `src/main/java` + `src/main/webapp` convient aux deux IDE. Le WAR s'exporte depuis l'IDE ou par un petit script `javac` + `jar` (§12) |
| Tests | **JUnit 5** (JAR « console standalone »), MySQL de test jetable, `java.net.http.HttpClient` du JDK | Sans Maven, un seul JAR de test suffit ; tester contre un vrai MySQL valide aussi les contraintes `CHECK` |

### 2.1 Dépendances à installer à la main

Sans Maven, chaque JAR est copié manuellement, sa **version est notée** dans `docs/DEPENDENCIES.md` avec son empreinte SHA-256 (§10). Règle : on ne copie **jamais** dans `WEB-INF/lib` ce que Tomcat fournit déjà (API Servlet, JSP, EL), au risque de conflits de chargement.

| JAR | Destination | Rôle |
|-----|-------------|------|
| `jakarta.servlet.jsp.jstl-api` 3.0.x et `jakarta.servlet.jsp.jstl` 3.0.x (implémentation) | `WEB-INF/lib` | JSTL (Tomcat ne l'inclut pas) |
| `bcrypt` (at.favre.lib) et `bytes` (sa dépendance) | `WEB-INF/lib` | Vérification des mots de passe |
| `mysql-connector-j` 8.x ou plus récent | **`$CATALINA_BASE/lib`** (pas `WEB-INF/lib`) | Pilote du pool JNDI : un pool géré par Tomcat doit voir le pilote au niveau du serveur |
| `junit-platform-console-standalone` 1.10+ | `lib-test/` (jamais déployé) | Exécution des tests |

> Si Tomcat 9 ou antérieur était utilisé à la place **[H1]**, tout `jakarta.*` devient `javax.*`, la déclaration JSTL change (`http://java.sun.com/jsp/jstl/core`) et les JAR JSTL sont ceux de la branche 1.2. C'est le seul changement de fond.

**Alternatives écartées** : un framework (Spring MVC, Struts) ou un ORM (Hibernate) : surdimensionnés pour 3 écrans et 7 tables, et difficiles à gérer sans outil de dépendances. Une API JSON avec client riche : ajouterait une bibliothèque JSON, un jeton d'API et une seconde surface d'attaque, sans bénéfice pour trois écrans.

---

## 3. System Architecture

### 3.1 Vue d'ensemble

Application **monolithique en trois couches**, déployée sous la forme d'un unique WAR sur Tomcat, derrière un reverse proxy HTTPS. Le serveur **génère les pages HTML** (JSP) ; le navigateur n'exécute qu'un peu de JavaScript de confort.

```mermaid
flowchart LR
    subgraph Client["Navigateur"]
        P1["Pages HTML générées par les JSP, avec un peu de JavaScript de confort"]
    end

    RP["Reverse proxy HTTPS"]

    subgraph Server["Tomcat 10.1 : un seul WAR"]
        F["Filtres : en-têtes de sécurité, CSRF, accès par rôle"]
        C["Servlets : contrôleurs de pages"]
        V["JSP + JSTL : vues sous WEB-INF"]
        S["Services : règles métier et autorisation"]
        D["DAO : SQL paramétré"]
        F --> C
        C --> S --> D
        C -->|forward| V
    end

    DB[("MySQL 8 : base Main")]

    P1 -->|HTTPS| RP --> F
    V -->|HTML| P1
    D -->|JDBC, pool JNDI| DB
```

### 3.2 Responsabilités

| Composant | Responsabilité | Ne fait **pas** |
|-----------|----------------|-----------------|
| **Filtres** | En-têtes de sécurité, identifiant de requête, vérification CSRF, exigence de session et contrôle du rôle par préfixe d'URL, journalisation des accès refusés | Aucune logique métier |
| **Servlets** (contrôleurs) | Lire les paramètres HTTP, appeler un service, placer le résultat dans des attributs de requête, puis `forward` vers une JSP ou `redirect` | Pas de SQL, pas de règle métier |
| **Services** | Règles métier : authentification, résolution du rôle, droits du professeur sur un groupe, validation des notes, transaction d'enregistrement, politique niveau ↔ semestre | Pas de HTTP, pas de JDBC direct |
| **DAO** | Exécuter les requêtes SQL, mapper les résultats en JavaBeans | Pas de décision d'autorisation |
| **JSP / balises** | Afficher les données reçues, échapper le HTML, construire les formulaires | Ni SQL, ni scriptlet Java, ni décision de droit |
| **JavaScript** | Menus en cascade, validation de confort, suivi des modifications | Ne décide **jamais** d'un droit ni d'un rôle |
| **Base de données** | Intégrité (clés, contraintes `CHECK`), stockage | Aucune logique applicative |

### 3.3 Choix structurants

- **Rendu côté serveur (JSP)** plutôt qu'une API JSON consommée par un client riche : c'est la technologie imposée, et elle réduit la surface d'attaque (pas de jeton d'API, pas de CORS, pas de sérialisation JSON) tout en gardant toute la décision côté serveur. **[Certain pour la techno]**
- **JSP placées sous `WEB-INF/views/`** : elles ne sont jamais atteignables directement par une URL ; seules les servlets y font un `forward`. Sans cela, n'importe qui pourrait appeler une JSP en contournant le contrôleur et ses vérifications.
- **Session côté serveur** (`HttpSession`) plutôt que des jetons JWT : une seule application, aucun besoin de jetons portables ; la session est révocable à la déconnexion et plus simple à sécuriser.
- **Même origine** pour tout (pages, CSS, JS) : pas de CORS, cookie `SameSite=Strict` utilisable.
- **Post/Redirect/Get** après chaque enregistrement : un rafraîchissement de la page ne renvoie pas les notes une seconde fois.
- **Pas de cache applicatif, pas de file de messages, pas de microservices** : le volume (un groupe = quelques dizaines à quelques centaines de lignes) ne le justifie pas.

---

## 4. Database Architecture

> Schéma analysé : base `Main`, définie dans `project.sql` (MySQL 8.0.16+). **[Hypothèse H2]** : c'est bien le schéma de la base de l'université. Si la base réelle diffère, cette section est à rejouer avant tout développement.

### 4.1 Tables utiles au projet

| Table | Colonnes réelles | Rôle dans l'application |
|-------|------------------|--------------------------|
| `prof` | `id`, `password`, `name`, `mail` | Authentification et identité du professeur |
| `student` | `id`, `password`, `name`, `mention`, `niveau`, `mail` | Authentification, identité, **groupe d'appartenance** (mention + niveau) |
| `class` | `prof_id`, `mention`, `niveau`, `matiere` (clé primaire = les 4 colonnes) | **Affectations** : le professeur enseigne la matière au groupe (mention, niveau) |
| `note` | `student_id`, `matiere`, `semester`, `value` (clé primaire = `student_id`, `matiere`, `semester`) | Les notes. `value` : `DECIMAL(4,2)` avec `CHECK` 0-20. `semester` : 1 à 10 |
| `mention`, `niveau`, `matiere` | une colonne chacune (la valeur elle-même) | Listes de valeurs autorisées (clés étrangères) ; alimentent les menus déroulants |

Relations utilisées (toutes réelles) : `student.mention/niveau → mention/niveau`, `class.prof_id → prof.id`, `class.mention/niveau/matiere → tables de référence`, `note.student_id → student.id` (CASCADE), `note.matiere → matiere.matiere`.

> **Nom de table `class`.** Le renommage en `enseignement` est à l'étude. Toutes les requêtes SQL étant regroupées dans les DAO (§7), un renommage ne toucherait que `AssignmentDao`. Par prudence, aucun nom de classe Java ne s'appelle `Class` ; le DAO s'appelle `AssignmentDao`.

### 4.2 Diagramme entité-relation

Les colonnes marquées « extension » n'existent **pas encore** : voir §4.4.

```mermaid
erDiagram
    mention ||--o{ student : "appartient à"
    niveau  ||--o{ student : "étudie en"
    prof    ||--o{ CLASS_T   : "enseigne"
    mention ||--o{ CLASS_T   : "pour"
    niveau  ||--o{ CLASS_T   : "pour"
    matiere ||--o{ CLASS_T   : "matière"
    student ||--o{ note    : "reçoit"
    matiere ||--o{ note    : "notée en"
    prof    |o--o{ note    : "dernière modification"

    mention { varchar mention PK }
    niveau  { varchar niveau PK }
    matiere { varchar matiere PK }
    prof    { int id PK
              varchar password
              varchar name
              varchar mail UK }
    student { int id PK
              varchar password
              varchar name
              varchar mention FK
              varchar niveau FK
              varchar mail UK }
    CLASS_T["class"] { int prof_id PK,FK
              varchar mention PK,FK
              varchar niveau PK,FK
              varchar matiere PK,FK }
    note    { int student_id PK,FK
              varchar matiere PK,FK
              tinyint semester PK
              decimal value
              enum statut "extension E1"
              timestamp updated_at "extension E2"
              int updated_by FK "extension E2" }
```

### 4.3 Comment chaque besoin est servi

| Besoin | Requête (résumé) | Remarque |
|--------|------------------|----------|
| Authentifier un utilisateur | `SELECT id, password, name FROM prof WHERE id = ?` puis idem sur `student` | Voir §5 : l'ID n'est pas unique entre les deux tables |
| Menus du professeur | `SELECT mention, niveau, matiere FROM class WHERE prof_id = ?` | Une seule requête ; l'arbre mention → niveau → matière est construit en mémoire. Les semestres sont déduits du niveau (§4.5) |
| Droit sur un groupe | `SELECT 1 FROM class WHERE prof_id = ? AND mention = ? AND niveau = ? AND matiere = ?` | **Préalable obligatoire** à toute lecture ou écriture de notes |
| Liste des étudiants + notes | `student LEFT JOIN note` sur `matiere` et `semester` (requête en §7.5) | `LEFT JOIN` : un étudiant sans note apparaît quand même |
| Enregistrer les notes | `INSERT ... ON DUPLICATE KEY UPDATE` sur la clé `(student_id, matiere, semester)` | Création **et** modification en une seule instruction |
| Résultats d'un étudiant | `note JOIN student` filtré par `student_id` de la **session** | Jamais un identifiant venant de la requête |

### 4.4 Extensions proposées (additives, non destructives)

Aucune colonne ni table existante n'est modifiée, renommée ou supprimée. Les extensions ci-dessous ne font qu'**ajouter** des colonnes nullables ou à valeur par défaut ; les données existantes sont intactes.

**E1 : `note.statut` (V/NV) — nécessaire si V/NV doit être stocké [Hypothèse H4].**
Aucune colonne actuelle ne peut contenir un statut V/NV. Si V/NV est une décision du professeur indépendante de la note (c'est ce que suggère une case à cocher), il faut le stocker. Si au contraire V/NV est **calculé** à partir de la note avec un seuil, E1 n'est pas nécessaire (voir Annexe A, H4).

**E2 : traçabilité `note.updated_at` et `note.updated_by` — recommandé.**
Permet de savoir qui a modifié une note et quand, ce qui répond directement à l'exigence de protection contre les modifications non autorisées. Coût : deux colonnes.

**E3 : index `student (mention, niveau)` — optionnel.**
La requête de liste filtre sur ces deux colonnes ; chacune a déjà un index de clé étrangère. Un index composite n'est utile qu'avec un grand nombre d'étudiants.

Script proposé (à placer dans `sql/migrations/001_note_statut_audit.sql`, **non exécuté** par ce document) :

```sql
USE `Main`;

ALTER TABLE `note`
    ADD COLUMN `statut`     ENUM('V','NV') NULL AFTER `value`,
    ADD COLUMN `updated_at` TIMESTAMP NOT NULL
                DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD COLUMN `updated_by` INT UNSIGNED NULL,
    ADD CONSTRAINT `fk_note_updated_by`
        FOREIGN KEY (`updated_by`) REFERENCES `prof` (`id`)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- Optionnel (E3)
CREATE INDEX `idx_student_groupe` ON `student` (`mention`, `niveau`);
```

Conséquences à connaître : les notes déjà présentes auront `statut = NULL` (« non renseigné ») et `updated_at` égal à la date de migration ; `ON DELETE SET NULL` conserve la note si un professeur est supprimé.

**Ce qui n'est volontairement pas créé** : aucune table de sessions (gérées par Tomcat), aucune table de tentatives de connexion (compteur en mémoire, §5.5), aucune table d'historique complet des notes (hors périmètre).

### 4.5 Politique niveau ↔ semestre [Hypothèse H3]

`class` n'a pas de colonne semestre : un professeur est affecté à une matière pour un groupe, pas pour un semestre. Le semestre n'est donc **pas** restreint par l'affectation. Il est restreint par le **niveau** du groupe, selon la numérotation habituelle :

| Niveau | L1 | L2 | L3 | M1 | M2 |
|--------|----|----|----|----|----|
| Semestres autorisés | 1, 2 | 3, 4 | 5, 6 | 7, 8 | 9, 10 |

Règle : pour le niveau d'indice *n* (L1 = 1 … M2 = 5), les semestres valides sont `2n - 1` et `2n`. Elle est codée à **un seul endroit** (`SemesterPolicy`) et utilisée par les servlets et les services (liste des semestres proposés, validation à l'écriture) et par la page étudiant (déduire le niveau d'une note à partir de son semestre).

### 4.6 Compte applicatif de base de données

Principe du moindre privilège : l'application ne se connecte **pas** en `root`, et ne dispose d'aucun `DELETE` ni d'aucun droit DDL.

```sql
CREATE USER 'notes_app'@'localhost' IDENTIFIED BY '<secret long, hors dépôt>';
GRANT SELECT ON `Main`.`prof`     TO 'notes_app'@'localhost';
GRANT SELECT ON `Main`.`student`  TO 'notes_app'@'localhost';
GRANT SELECT ON `Main`.`class`    TO 'notes_app'@'localhost';
GRANT SELECT ON `Main`.`mention`  TO 'notes_app'@'localhost';
GRANT SELECT ON `Main`.`niveau`   TO 'notes_app'@'localhost';
GRANT SELECT ON `Main`.`matiere`  TO 'notes_app'@'localhost';
GRANT SELECT, INSERT, UPDATE ON `Main`.`note` TO 'notes_app'@'localhost';
```

Le mot de passe de ce compte n'apparaît que dans la configuration JNDI de Tomcat (§7.7), hors dépôt, jamais dans le code.

---

## 5. Authentication & Authorization

### 5.1 Principe

Pas d'inscription. L'application **authentifie contre les comptes existants** (`prof`, `student`). Le formulaire n'a que deux champs : **ID** et **mot de passe**. Le rôle n'est jamais déduit du format de l'ID : il est établi côté serveur, selon la table dans laquelle le couple (ID, mot de passe) est vérifié. **[Certain]**

### 5.2 Problème des identifiants qui se recoupent [Hypothèse H8]

Dans le schéma, `prof.id` et `student.id` sont deux séquences `AUTO_INCREMENT` indépendantes : l'ID `1` existe dans **les deux** tables. L'ID seul ne désigne donc pas un compte. Sans règle supplémentaire, le rôle serait ambigu.

**Décision par défaut** : le serveur cherche l'ID dans **les deux** tables, vérifie le mot de passe contre **chaque** hash trouvé, puis :

| Résultat | Action |
|----------|--------|
| Exactement un hash correspond | Connexion réussie, rôle = la table concernée |
| Aucun hash ne correspond (ou ID inconnu) | Échec, message générique |
| Les deux correspondent (même mot de passe pour deux personnes) | **Refus**, journalisé comme anomalie ; l'utilisateur voit le message générique |

C'est fonctionnel mais fragile : un mot de passe identique pour un professeur et un étudiant de même ID bloque les deux. **Recommandation** : obtenir de l'université des identifiants disjoints (par exemple préfixe `P`/`E`, ou numéros d'étudiant distincts), ou accepter l'e-mail (`UNIQUE` dans les deux tables, mais pas entre elles) avec la même règle. À trancher avant le développement (Annexe A, H8).

### 5.3 Algorithme de connexion

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant F as Filtres
    participant L as LoginServlet
    participant A as AuthService
    participant D as DAO
    participant DB as MySQL

    U->>F: GET /login
    F->>L: Requête publique
    L-->>U: Formulaire ID et mot de passe, session anonyme et jeton CSRF
    U->>F: POST /login avec jeton CSRF
    F->>L: CSRF valide
    L->>A: authenticate(id, password)
    A->>A: Vérifie le verrouillage (ID + IP)
    alt Trop d'échecs récents
        A-->>L: Verrouillé
        L-->>U: 429 page de connexion avec message
    else Autorisé
        A->>D: findProfById(id) et findStudentById(id)
        D->>DB: SELECT sur prof et student
        DB-->>D: 0, 1 ou 2 lignes
        A->>A: Vérifie le hash de chaque ligne (hash factice si aucune)
        alt Exactement un compte valide
            A-->>L: Utilisateur et rôle
            L->>L: changeSessionId, stocke userId et rôle, nouveau jeton CSRF
            L-->>U: 303 vers /prof/notes ou /student/results
        else Échec ou ambiguïté
            A->>A: Incrémente le compteur d'échecs
            A-->>L: Échec
            L-->>U: 401 page de connexion, message générique
        end
    end
```

Détails importants :

- **Même message, même délai** pour « ID inconnu » et « mauvais mot de passe » : quand aucun compte n'est trouvé, on vérifie quand même un **hash factice** pour que le temps de réponse ne révèle pas l'existence d'un ID.
- **Nouvelle session à la connexion** (`request.changeSessionId()`) : empêche la fixation de session.
- Le **format du hash** est reconnu par son préfixe (`$2a$`, `$2b$`, `$2y$` : bcrypt). Tout autre contenu est **refusé** et journalisé, jamais comparé en clair **[Hypothèse H5]**. Argon2id n'est pas pris en charge (il exigerait une bibliothèque de plus). Si la base contient des mots de passe en clair ou faiblement hachés (MD5, SHA1), un plan de migration est nécessaire avant la mise en production (Annexe A, H5).
- Si le coût de bcrypt enregistré est inférieur au coût cible (12), le hash est **recalculé après une connexion réussie** (nécessite le droit `UPDATE` sur la colonne `password`, à n'accorder que si cette option est retenue).

### 5.4 Sessions

| Paramètre | Valeur | Raison |
|-----------|--------|--------|
| Stockage | `HttpSession` Tomcat (mémoire) | Un seul serveur ; pas de table de sessions |
| Contenu | `userId`, `role`, `displayName`, `csrfToken` | Rien d'autre : jamais le mot de passe, jamais de notes |
| Expiration | **30 minutes d'inactivité** | Équilibre sécurité / saisie longue d'une liste ; paramétrable |
| Cookie | `HttpOnly`, `Secure`, `SameSite=Strict`, nom neutre (réglés dans `web.xml` et `META-INF/context.xml`) | Inaccessible au JavaScript, jamais en HTTP clair, non envoyé depuis un autre site |
| Déconnexion | `POST /logout` (avec `_csrf`) → `session.invalidate()`, puis `303` vers `/login` | Révocation immédiate |
| Après déconnexion | `Cache-Control: no-store` sur toutes les pages authentifiées | Le bouton « retour » n'affiche pas de notes en cache |

**Maintien pendant la saisie.** Une longue saisie de notes ne génère aucune requête et pourrait laisser expirer la session. Tant que l'utilisateur interagit avec la page professeur, le JavaScript appelle `GET /session/ping` toutes les 5 minutes (réponse `204`, session prolongée). Sans interaction, aucun ping : l'expiration d'inactivité reste effective.

Les sessions sont perdues au redémarrage du serveur (acceptable : l'utilisateur se reconnecte). Un déploiement sur plusieurs serveurs nécessiterait des sessions partagées ; ce n'est pas prévu.

### 5.5 Protection contre le brute force

Compteur **en mémoire** (`LoginThrottle`) indexé par `ID + adresse IP` : après **5 échecs en 15 minutes**, les tentatives suivantes reçoivent `429` avec `Retry-After`. Remis à zéro après une connexion réussie. Limites assumées : réinitialisé au redémarrage, non partagé entre serveurs ; suffisant pour une instance unique. Derrière un reverse proxy, l'IP réelle n'est lue depuis `X-Forwarded-For` que si le proxy est déclaré de confiance (`RemoteIpValve`).

### 5.6 Matrice d'autorisation

| Ressource | Anonyme | Étudiant | Professeur |
|-----------|:-------:|:--------:|:----------:|
| `GET/POST /login`, `/assets/**` | ✔ | ✔ | ✔ |
| `GET /` | redirigé vers `/login` | redirigé vers son espace | redirigé vers son espace |
| `POST /logout`, `GET /session/ping` | ✘ (302 vers `/login`) | ✔ | ✔ |
| `/prof/**` (`GET`, `POST`) | ✘ (302 vers `/login`) | ✘ (403) | ✔ |
| `/student/**` | ✘ (302 vers `/login`) | ✔ | ✘ (403) |
| Toute autre URL | ✘ | ✘ | ✘ (refus par défaut) |

### 5.7 Autorisation au niveau des données

Le contrôle par rôle ne suffit pas : un professeur ne doit pas accéder aux groupes d'un collègue. Ces contrôles sont **dans les services**, jamais seulement dans le frontend :

| Règle | Vérification |
|-------|--------------|
| **P1** Le professeur n'agit que sur ses affectations | `class` contient `(prof_id de la session, mention, niveau, matiere)` |
| **P2** Le semestre est cohérent avec le niveau | `SemesterPolicy.isValid(niveau, semester)` |
| **P3** Tout étudiant visé appartient au groupe demandé | chaque identifiant d'étudiant du formulaire (`note_<id>`) est présent dans `student` avec la `mention` et le `niveau` du contexte |
| **S1** L'étudiant ne voit que ses notes | `student_id` = identifiant **de la session** ; le paramètre est ignoré s'il est fourni |

Toute violation de P1 ou P3 lors d'un `POST` renvoie `403` **sans écriture** et est journalisée comme tentative non autorisée. Pour un `GET`, un contexte non attribué est simplement remplacé par une valeur permise (§6.2) : aucune donnée n'est exposée.

---

## 6. Application Workflows

### 6.1 Connexion et redirection

Voir §5.3. Après succès, le serveur répond `303` vers l'espace du rôle (`/prof/notes` ou `/student/results`). `GET /` fait la même redirection pour un utilisateur déjà connecté, ou renvoie vers `/login`. La redirection n'est qu'une commodité : les filtres refusent de toute façon l'accès à la mauvaise zone.

### 6.2 Professeur : afficher la liste d'une matière

```mermaid
sequenceDiagram
    actor P as Professeur
    participant F as Filtres
    participant S as ProfNotesServlet
    participant G as GradeService
    participant DB as MySQL
    participant V as notes.jsp

    P->>F: GET /prof/notes avec ou sans paramètres
    F->>S: Session et rôle PROF valides
    S->>G: loadPage(profId, contexte demandé)
    G->>DB: SELECT sur class WHERE prof_id = session
    DB-->>G: Affectations
    G->>G: Résout le contexte (valeurs par défaut, semestres du niveau)
    G->>DB: student LEFT JOIN note
    DB-->>G: Étudiants avec note et statut éventuels
    G-->>S: Modèle de page
    S->>V: forward
    V-->>P: HTML : menus et tableau préremplis
```

**Résolution du contexte** (`GET`, volontairement tolérante) : les champs sont résolus **dans l'ordre** mention → niveau → semestre → matière. Chaque champ prend la valeur demandée si elle est valide compte tenu des champs précédents, sinon la **première valeur valide**. Quand rien n'est demandé, on obtient la première affectation par ordre alphabétique et le premier semestre du niveau (H3). Une valeur demandée mais non attribuée est donc remplacée, jamais servie : aucune donnée n'est exposée. Seule l'**écriture** (`POST`) est stricte (§6.3).

**Cohérence des menus** : le choix d'une mention filtre les niveaux, celui d'un niveau filtre les semestres et les matières. Avec JavaScript, la cascade est instantanée (les affectations sont déjà dans la page, voir §8.4) et recharge la liste dès qu'un choix complet est fait. Sans JavaScript, le bouton « Afficher » soumet le formulaire et le serveur applique la règle ci-dessus.

### 6.3 Professeur : enregistrer les notes

```mermaid
sequenceDiagram
    actor P as Professeur
    participant F as Filtres
    participant S as ProfNotesServlet
    participant G as GradeService
    participant DB as MySQL

    P->>F: POST /prof/notes avec jeton CSRF
    F->>F: Session, rôle, CSRF
    F->>S: Requête autorisée
    S->>G: save(profId, contexte, lignes)
    G->>DB: Vérifie P1 puis charge les étudiants du groupe
    G->>G: Vérifie P2, P3 et chaque valeur
    alt Violation de P1 ou P3
        G-->>S: Tentative non autorisée
        S-->>P: 403, journalisé, rien n'est écrit
    else Valeur invalide (R1, R4, format)
        G-->>S: Erreurs par ligne
        S-->>P: 422 même page, saisie conservée, erreurs en rouge
    else Tout est valide
        G->>DB: BEGIN
        G->>DB: INSERT ... ON DUPLICATE KEY UPDATE (lignes modifiées)
        alt Erreur SQL
            G->>DB: ROLLBACK
            G-->>S: Erreur technique
            S-->>P: 500 page d'erreur, rien n'est enregistré
        else Succès
            G->>DB: COMMIT
            G-->>S: n notes enregistrées
            S-->>P: 303 vers GET /prof/notes avec message de confirmation
        end
    end
```

Règle de fond : **tout ou rien**. Si une seule ligne est invalide, aucune ligne n'est enregistrée, **toutes** les erreurs sont renvoyées en une fois et la page est ré-affichée avec la saisie du professeur (rien à retaper). La validation du navigateur n'est qu'un confort : le serveur revalide tout.

Le serveur ne réécrit que les lignes dont la note ou le statut a **réellement changé** par rapport à la base (R9) : enregistrer une liste sans y toucher ne modifie rien et n'altère pas `updated_by` d'un autre professeur.

### 6.4 Étudiant : consulter ses résultats

```mermaid
sequenceDiagram
    actor E as Étudiant
    participant F as Filtres
    participant S as StudentResultsServlet
    participant R as StudentResultService
    participant DB as MySQL
    participant V as results.jsp

    E->>F: GET /student/results
    F->>S: Session et rôle STUDENT valides
    S->>R: load(studentId de la session)
    R->>DB: note JOIN student WHERE student_id = session
    DB-->>R: Notes
    R->>R: Groupe par semestre, déduit le niveau
    R-->>S: Modèle de page
    S->>V: forward
    V-->>E: Tableaux par semestre, lecture seule
```

### 6.5 Cas d'erreur transversaux

| Situation | Comportement |
|-----------|--------------|
| Session expirée **pendant la saisie** | Prévenue par un **ping** toutes les 5 minutes tant que le professeur interagit avec la page (§5.4). Si la session expire quand même (ordinateur en veille, réseau coupé), le `POST` est redirigé vers `/login?expired=1` avec « Votre session a expiré » ; **la saisie non enregistrée est perdue** (limite connue, Annexe A) |
| Étudiant qui tape `/prof/notes` | `403`, page d'erreur claire |
| Professeur qui modifie un paramètre pour viser un groupe d'un collègue | `GET` : remplacé par une valeur permise (rien d'exposé) ; `POST` : `403` journalisé |
| Deux professeurs enseignent la même matière au même groupe et enregistrent en même temps | **Dernière écriture gagnante** ; `updated_by` / `updated_at` (E2) permettent de retrouver l'auteur. Pas de verrouillage optimiste (H7) |
| Retour arrière du navigateur après déconnexion | Aucune note affichée (`Cache-Control: no-store`) ; redirection vers la connexion |
| Base de données indisponible | `503` avec message neutre ; détail dans les journaux uniquement |
| Professeur sans aucune affectation | Page d'information « Aucune matière ne vous est attribuée », sans menus ni tableau |

---

## 7. Backend Architecture

### 7.1 Organisation en couches

```
web (filtres, servlets)  →  service  →  dao  →  MySQL
        │                      │
        └── forward → JSP      └── model (JavaBeans)
```

Dépendances **à sens unique** : `web` connaît `service` ; `service` connaît `dao` ; jamais l'inverse. Aucune interface « pour le principe » : une interface n'est créée que si deux implémentations existent réellement (ce qui n'est pas le cas ici). La logique à tester seule (§13) est regroupée dans des classes **sans accès à la base** (`SemesterPolicy`, `GradeParser`, `PasswordHasher`, `LoginThrottle`) : pas besoin de simulacres.

Les objets lus par les JSP sont de **simples JavaBeans** (constructeur vide ou complet, accesseurs `getX`) : c'est ce que le langage d'expression des JSP lit sans surprise.

### 7.2 Composants

| Composant | Couche | Rôle |
|-----------|--------|------|
| `SecurityHeadersFilter` | web | CSP, `nosniff`, `Referrer-Policy`, `Cache-Control: no-store` ; attribue un **identifiant de requête** repris dans les journaux |
| `CsrfFilter` | web | Sur tout `POST` : compare le champ `_csrf` au jeton de session |
| `AccessFilter` | web | Exige une session ; applique la matrice §5.6 par préfixe d'URL (`/prof/*`, `/student/*`) ; refus par défaut pour toute URL non listée |
| `HomeServlet` | web | `GET /` : redirection selon le rôle |
| `LoginServlet` | web | `GET`/`POST /login` |
| `LogoutServlet` | web | `POST /logout` |
| `SessionPingServlet` | web | `GET /session/ping` : `204`, prolonge la session |
| `ProfNotesServlet` | web | `GET`/`POST /prof/notes` |
| `StudentResultsServlet` | web | `GET /student/results` |
| `AuthService` | service | Algorithme §5.3, résolution du rôle |
| `LoginThrottle` | service | Limitation des tentatives (§5.5) |
| `GradeService` | service | Résolution du contexte, liste, validation, règles P1 à P3, transaction d'enregistrement |
| `StudentResultService` | service | Lecture et regroupement des résultats |
| `SemesterPolicy` | service | Règle niveau ↔ semestre (§4.5) |
| `GradeParser` | service | Analyse et validation d'une valeur de note |
| `PasswordHasher` | service | Détection du format, vérification |
| `ProfDao`, `StudentDao`, `AssignmentDao`, `GradeDao` | dao | Requêtes SQL (uniquement `PreparedStatement`) |
| `DataSourceProvider` | config | Récupère le `DataSource` JNDI `java:comp/env/jdbc/NotesDB` |
| `AppException` et dérivées | error | `ValidationException`, `ForbiddenException`, `AuthenticationException`, `DataAccessException` (non contrôlées) |
| `SessionUser` | web | Utilisateur de la session (`id`, rôle, nom) et accès sûr à celle-ci |

**Déclaration** : les **filtres sont déclarés dans `web.xml`**, car seul `web.xml` garantit leur **ordre** (en-têtes → CSRF → accès) ; les servlets utilisent `@WebServlet`.

### 7.3 Contrat entre servlets et JSP

Chaque servlet place **un seul objet de page** dans un attribut de requête, puis fait le `forward`. La JSP ne lit rien d'autre (sauf le contexte de l'application).

| Vue | Attribut | Contenu |
|-----|----------|---------|
| `login.jsp` | `error`, `expired`, `throttled` | Message à afficher (aucune donnée d'utilisateur) |
| `prof/notes.jsp` | `page` (`ProfNotesPage`) | Contexte résolu (mention, niveau, semestre, matière) ; options de chaque menu ; arbre des affectations (pour la cascade) ; `rows` (étudiant, note, statut, erreur éventuelle, saisie à conserver) ; compteurs ; message de confirmation |
| `student/results.jsp` | `page` (`StudentResultsPage`) | Identité de l'étudiant ; liste de semestres, chacun avec son niveau déduit et ses lignes (matière, note, statut) |
| `error/*.jsp` | `requestId`, message | Message neutre et identifiant de support |

Le message de confirmation (« *n* notes enregistrées ») passe par un **attribut de session à lecture unique** (« flash ») : il est lu puis supprimé au premier affichage, ce qui évite de transporter un texte dans l'URL.

### 7.4 Règles métier

| # | Règle |
|---|-------|
| R1 | Une note est un `DECIMAL(4,2)` compris entre 0,00 et 20,00 inclus (miroir du `CHECK` de la base) |
| R2 | Une note par (étudiant, matière, semestre) ; enregistrer à nouveau **remplace** la valeur |
| R3 | Un champ de note vide n'enregistre rien et **ne supprime pas** une note existante (H6) |
| R4 | Le semestre doit appartenir au niveau du groupe (§4.5) |
| R5 | Le professeur doit être affecté à (mention, niveau, matière) via `class` |
| R6 | Tout étudiant du formulaire doit appartenir à la mention et au niveau du contexte |
| R7 | L'enregistrement est atomique : une transaction, tout ou rien |
| R8 | Le statut V/NV suit la décision du professeur (H4) ; sa relation avec la note n'est **pas** inventée ici. Case cochée = `V`, décochée = `NV` |
| R9 | Seules les lignes dont la note ou le statut diffère de la base sont écrites ; le nombre annoncé à l'utilisateur est celui des lignes **modifiées** |

### 7.5 Requêtes principales (référence)

Liste des étudiants et de leurs notes (après vérification de P1 et P2) :

```sql
SELECT s.id, s.name, s.mail, n.value, n.statut
FROM student s
LEFT JOIN note n
       ON n.student_id = s.id AND n.matiere = ? AND n.semester = ?
WHERE s.mention = ? AND s.niveau = ?
ORDER BY s.name;
```

Enregistrement (un lot dans une transaction ; l'alias de ligne exige MySQL 8.0.19, sinon utiliser `VALUES(col)`) :

```sql
INSERT INTO note (student_id, matiere, semester, value, statut, updated_by)
VALUES (?, ?, ?, ?, ?, ?) AS new
ON DUPLICATE KEY UPDATE
    value = new.value, statut = new.statut, updated_by = new.updated_by;
```

Le contrôle **P3** n'a pas besoin d'une requête de plus : la liste ci-dessus charge déjà les étudiants du groupe ; chaque identifiant reçu dans le formulaire doit s'y trouver. Cette même liste fournit l'état actuel des notes pour le calcul de R9.

Résultats d'un étudiant :

```sql
SELECT semester, matiere, value, statut
FROM note
WHERE student_id = ?          -- toujours l'identifiant de la session
ORDER BY semester, matiere;
```

Toutes les valeurs passent par des paramètres `?` ; aucune concaténation de chaîne dans une requête.

### 7.6 Transactions et accès à la base

- Connexion obtenue du pool JNDI, **toujours restituée** (`try-with-resources`).
- Écriture : `autoCommit=false`, `commit` à la fin, `rollback` sur toute exception.
- Niveau d'isolation par défaut de MySQL (REPEATABLE READ) suffisant : chaque ligne est écrite par clé primaire.
- Taille du formulaire bornée par le groupe lui-même ; un plafond de **500 étudiants par groupe traité** est appliqué par sécurité.

### 7.7 Configuration

| Paramètre | Où | Secret ? |
|-----------|----|----------|
| URL, utilisateur et mot de passe de la base | `<Resource>` JNDI dans la configuration **de Tomcat** (`conf/Catalina/localhost/<application>.xml`), hors du dépôt | **Oui** |
| Durée de session, nom et attributs du cookie | `web.xml` (session) et `META-INF/context.xml` (`SameSite`) | Non |
| Seuils de verrouillage, coût bcrypt cible | `<context-param>` dans `web.xml` | Non |

Un fichier modèle `config/notes.xml.example` (sans mot de passe) documente le `<Resource>` ; aucun secret n'est versionné.

---

## 8. Frontend Architecture

### 8.1 Principes

- **Les JSP ne font que présenter.** Pas de scriptlet (`<% %>`) : `web.xml` déclare `<scripting-invalid>true</scripting-invalid>`, ce qui fait échouer la compilation de toute page qui en contiendrait.
- **Échappement systématique** : toute donnée venant de la base (noms, e-mails, valeurs saisies) est affichée avec `<c:out>` ou `${fn:escapeXml(...)}`. L'expression nue `${...}` n'échappe **pas** en JSP : elle est interdite pour les données.
- **Pas de JavaScript ni de CSS en ligne** : la CSP les interdit. Tout est dans `assets/` ; les données utiles au script passent par des attributs `data-*` (échappés comme le reste), jamais par du JavaScript généré.
- **Pas de logique d'autorisation côté client** : l'interface masque ce qui est interdit par confort, le serveur l'interdit réellement.
- **Application utilisable sans JavaScript** pour l'essentiel : le formulaire de menus se soumet par un bouton, la saisie se soumet par **Save**. Le JavaScript ajoute le confort (cascade instantanée, validation, avertissements).
- Polices **auto-hébergées** ou pile système : la CSP interdit les ressources externes. (La maquette utilise Inter via Google Fonts uniquement pour l'aperçu.)

### 8.2 Pages

| Page (route) | Vue | Contenu |
|--------------|-----|---------|
| `/login` | `WEB-INF/views/login.jsp` | Champs ID et mot de passe, messages d'erreur |
| `/prof/notes` | `WEB-INF/views/prof/notes.jsp` | Menus, tableau de saisie, bouton **Save** |
| `/student/results` | `WEB-INF/views/student/results.jsp` | Résultats par semestre, lecture seule |
| (erreurs) | `WEB-INF/views/error/error.jsp`, `403.jsp`, `404.jsp` | Messages neutres, identifiant de support |

### 8.3 Fichiers de balises

| Balise (`WEB-INF/tags/`) | Rôle |
|--------------------------|------|
| `layout.tag` | Squelette commun : `<head>` (CSS), en-tête (titre, nom et rôle de l'utilisateur, bouton **Déconnexion** sous forme de `POST`), zone `<main>`, pied de page |
| `banner.tag` | Bandeau de confirmation, d'erreur ou d'information (`role="status"`) |
| `csrf.tag` | Champ caché `_csrf` à placer dans **chaque** formulaire `POST` |

### 8.4 JavaScript : `assets/js/prof-notes.js`

Un seul fichier, chargé uniquement par la page professeur, organisé en petites fonctions :

| Fonction | Rôle |
|----------|------|
| Cascade des menus | Lit la liste des affectations placée dans la page (`<ul hidden>` d'éléments `data-mention`, `data-niveau`, `data-matiere`, `data-semesters`) et filtre les menus dépendants ; soumet le formulaire de contexte (`GET`) quand le choix est complet |
| Validation de confort | Vérifie le format de chaque note à la saisie (`12.5` et `12,5` acceptés, 0-20, 2 décimales) et marque le champ en erreur |
| Suivi des modifications | Détecte les lignes modifiées, met à jour « *n* modifications non enregistrées », demande confirmation avant de changer de menu, avertit à la fermeture de l'onglet (`beforeunload`) |
| Maintien de session | `fetch('/session/ping')` toutes les 5 minutes **si** l'utilisateur a interagi depuis le dernier ping |
| Protection du bouton | Désactive **Save** après le premier clic (évite la double soumission) |
| Clavier | **Entrée** passe à la note de l'étudiant suivant |

Le script construit les options de menus avec `createElement`/`textContent` : jamais d'`innerHTML` avec des données.

### 8.5 Comportements de l'espace professeur

La maquette interactive fournie avec ce document illustre l'écran cible (§8.8).

| Élément | Comportement |
|---------|--------------|
| Menus **Mention, Niveau, Semestre, Matière** | Préremplis avec les valeurs par défaut (H3 : premier semestre du niveau) ; n'offrent que les valeurs issues des affectations du professeur |
| Changement de menu | Recharge la liste ; si des modifications ne sont pas enregistrées : confirmation avant |
| Tableau | Une ligne par étudiant : ID, nom, e-mail, case **V/NV**, champ de note |
| Champ de note | Accepte `12.5` et `12,5` (la virgule est normalisée) ; erreur en ligne si hors de 0-20 ou plus de 2 décimales |
| Case V/NV | Coché = V, décoché = NV ; **aucune règle automatique** tant que H4 n'est pas tranchée |
| Pied de tableau | « *n* notes saisies sur *N* » et « Modifications non enregistrées » |
| **Save** | Envoie tout le formulaire ; confirmation (« *n* notes enregistrées ») ou, en cas d'échec, page ré-affichée avec la saisie conservée et les champs en erreur en rouge |
| Liste vide | « Aucun étudiant inscrit pour ce groupe. » |

### 8.6 Espace étudiant

En-tête (nom, mention, niveau actuel), puis un bloc par **semestre** (du plus récent au plus ancien) listant matière, note /20 et statut V/NV s'il existe. Le niveau d'un semestre est déduit de `SemesterPolicy`, ce qui évite d'afficher le niveau **actuel** à côté de notes d'une année passée. Aucun contrôle de saisie, aucun formulaire. Un étudiant sans note voit « Aucun résultat disponible pour le moment ».

### 8.7 Accessibilité et usage

Libellés `<label>` sur tous les champs, zones cliquables de 44 px minimum, contraste suffisant, états d'erreur annoncés (`role="status"`), mise en page qui se replie sur téléphone (tableau défilant horizontalement).

### 8.8 De la maquette aux JSP

La maquette fournie est en HTML/CSS statique avec des données d'exemple. Elle se transpose ainsi :

| Dans la maquette | Dans l'application |
|------------------|--------------------|
| En-tête (titre, nom, rôle, Déconnexion) | `layout.tag` |
| Menus déroulants | `<select>` générés par `<c:forEach>` depuis `page.options` ; option choisie marquée `selected` |
| Lignes du tableau | `<c:forEach items="${page.rows}">` avec `<c:out>` pour chaque valeur |
| Bandeaux de message | `banner.tag` |
| Styles | `assets/css/app.css` (le style en ligne de la maquette y est regroupé) |
| Comportements simulés | `assets/js/prof-notes.js` |

---

## 9. API Design

L'application **n'expose pas d'API JSON** : le serveur renvoie des pages HTML. Ce chapitre décrit donc les **routes**, leurs paramètres, leurs réponses et leurs règles d'accès. Une API JSON ne serait justifiée que par un futur client mobile ou externe, ce que le cahier des charges ne demande pas.

### 9.1 Conventions

- Authentification par cookie de session ; tout `POST` porte un champ `_csrf`.
- Un `GET` ne modifie jamais rien.
- Après un `POST` réussi : `303` vers un `GET` (Post/Redirect/Get).
- Formulaires en `application/x-www-form-urlencoded`, encodage **UTF-8**.

### 9.2 Routes

| Méthode et route | Rôle requis | Description |
|------------------|-------------|-------------|
| `GET /` | aucun | Redirige selon le rôle, ou vers `/login` |
| `GET /login` | aucun | Formulaire de connexion (crée la session anonyme et son jeton CSRF) |
| `POST /login` | aucun | Authentifie, ouvre la session |
| `POST /logout` | connecté | Ferme la session |
| `GET /session/ping` | connecté | Prolonge la session (`204`) |
| `GET /prof/notes` | professeur | Page de saisie pour un contexte |
| `POST /prof/notes` | professeur | Enregistre les notes (atomique) |
| `GET /student/results` | étudiant | Résultats de l'étudiant connecté |
| `GET /assets/**` | aucun | CSS, JavaScript, polices |

### 9.3 Détail

**`POST /login`** : champs `id`, `password`, `_csrf`.
Réponses : `303` vers l'espace du rôle ; `400` (champ manquant ou ID non numérique) ; `401` (identifiants incorrects, message générique) ; `429` (verrouillage temporaire). Dans les trois cas d'erreur, la page de connexion est ré-affichée avec le message, **sans** réafficher le mot de passe.

**`GET /prof/notes`** : paramètres facultatifs `mention`, `niveau`, `semester`, `matiere` (résolution tolérante, §6.2).
Réponses : `200` page complète ; `200` page « aucune affectation » si le professeur n'a aucune matière.

**`POST /prof/notes`** : champs du formulaire :

| Champ | Contenu |
|-------|---------|
| `_csrf` | Jeton de session |
| `mention`, `niveau`, `semester`, `matiere` | Contexte **strict** : doit correspondre à une affectation (P1) et à un semestre valide (P2) |
| `note_<idÉtudiant>` | Note saisie (`12.5`, `12,5`) ; vide = ligne ignorée (R3) |
| `v_<idÉtudiant>` | Présent (valeur `V`) si la case est cochée ; absent = `NV` |

Exemple (corps décodé, lisible) :

```
_csrf=b1f0…&mention=Mention Informatique et Technologie&niveau=L1&semester=1&matiere=Anglais
&note_1=12,5&v_1=V&note_2=14&v_2=V&note_3=
```

Réponses :

| Code | Cas | Résultat |
|------|-----|----------|
| `303` | Tout est valide | Redirection vers `GET /prof/notes?...` (même contexte) avec confirmation « *n* notes enregistrées » |
| `422` | Valeur invalide (R1, R4, format, doublon) | Même page ré-affichée, saisie conservée, erreurs par ligne, **rien d'écrit** |
| `403` | Contexte non attribué (P1), étudiant hors du groupe (P3), jeton CSRF invalide | Page d'accès interdit, journalisé, **rien d'écrit** |
| `400` | Paramètre de contexte manquant ou mal formé | Page d'erreur |
| `500` / `503` | Erreur SQL (rollback) ou base indisponible | Page d'erreur neutre avec identifiant de support |

**`GET /student/results`** : aucun paramètre d'identité ; l'étudiant est celui de la session. Un paramètre `studentId` éventuel est ignoré. Réponse : `200`.

### 9.4 Codes HTTP

| Code | Usage |
|------|-------|
| `200` | Page affichée |
| `204` | Ping de session |
| `303` | Redirection après `POST` réussi, ou après connexion |
| `302` | Redirection d'un utilisateur non connecté vers `/login` |
| `400` | Requête mal formée |
| `401` | Identifiants incorrects (page de connexion ré-affichée) |
| `403` | Authentifié mais non autorisé (mauvais rôle, groupe non attribué, jeton CSRF invalide) |
| `404` | Route inconnue |
| `422` | Données bien formées mais invalides (saisie de notes) |
| `429` | Trop de tentatives de connexion |
| `500` / `503` | Erreur interne / base indisponible |

---

## 10. Security Considerations

| Risque | Mesure |
|--------|--------|
| **Injection SQL** | `PreparedStatement` partout ; aucune concaténation ; compte de base à droits minimaux (§4.6) |
| **Mots de passe** | Jamais en clair ni journalisés ; vérification par hash bcrypt ; hash factice pour égaliser les temps ; formats non reconnus refusés |
| **Brute force / énumération** | Verrouillage temporaire après 5 échecs ; message identique pour ID inconnu et mauvais mot de passe |
| **Vol ou fixation de session** | Cookie `HttpOnly` + `Secure` + `SameSite=Strict` ; nouvel ID de session à la connexion ; expiration à 30 min d'inactivité ; invalidation à la déconnexion |
| **CSRF** | `SameSite=Strict` **plus** champ `_csrf` obligatoire sur tout `POST` (connexion, déconnexion, enregistrement) ; les `GET` ne modifient jamais rien |
| **XSS** | `<c:out>` / `fn:escapeXml` pour **toute** donnée affichée ; scriptlets interdits (`scripting-invalid`) ; CSP stricte (pas de script ni de style en ligne) ; JavaScript sans `innerHTML` sur des données |
| **Accès direct à une JSP** | Toutes les JSP sous `WEB-INF/views/` : atteignables uniquement par `forward` depuis une servlet |
| **Clickjacking** | `Content-Security-Policy: frame-ancestors 'none'` |
| **Escalade horizontale (IDOR)** | Règles P1, P3, S1 (§5.7) : chaque identifiant reçu est revérifié côté serveur ; l'identité vient toujours de la session, jamais d'un paramètre |
| **Escalade verticale** | Filtre de rôle par préfixe d'URL, refus par défaut ; rôle issu de la table réelle |
| **Modification non autorisée des notes** | Droit P1 vérifié avant toute écriture, ordre de contrôle fixe, transaction, `updated_by`/`updated_at` (E2), journal d'audit des écritures |
| **Fuite de données** | `Cache-Control: no-store` sur les pages authentifiées ; pas de notes dans les URL ; pas de trace de pile ni de version du serveur dans les pages d'erreur |
| **Transport** | HTTPS obligatoire (terminaison TLS sur le reverse proxy) ; en-tête HSTS |
| **Configuration Tomcat** | Applications `manager`, `host-manager`, `examples`, `docs` **retirées** en production ; listage de répertoires désactivé ; `ErrorReportValve` avec `showReport="false"` et `showServerInfo="false"` ; mises à jour de sécurité de Tomcat suivies |
| **Déni de service** | Pool de connexions borné ; verrouillage de connexion ; plafond de lignes traitées par enregistrement |
| **Journaux** | Jamais de mot de passe, jeton ou hash ; l'ID, le rôle, l'IP, l'identifiant de requête et l'action suffisent |
| **Dépendances (sans Maven)** | Chaque JAR est téléchargé depuis la source officielle, sa version et son **SHA-256** sont notés dans `docs/DEPENDENCIES.md` ; revue à chaque mise à jour ; aucun JAR inconnu dans `WEB-INF/lib` |

**En-têtes envoyés par `SecurityHeadersFilter`** :
`Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, `Cache-Control: no-store` (pages authentifiées), `Strict-Transport-Security` (via le proxy).

---

## 11. Error Handling & Validation

### 11.1 Principe

Il n'y a pas de format JSON : chaque erreur aboutit à **une page lisible** ou à un **message dans la page courante**. Les erreurs de saisie sont rattachées à la ligne concernée ; les erreurs techniques ne montrent jamais de détail.

| Famille | Exemple | Présentation |
|---------|---------|--------------|
| Validation de saisie | Note à 21 | Page ré-affichée (`422`), message sous le champ, champ en rouge, saisie conservée |
| Authentification | Mauvais mot de passe | Page de connexion ré-affichée (`401`), message générique |
| Autorisation | Groupe non attribué | Page « accès interdit » (`403`) |
| Technique | Erreur SQL | Page d'erreur neutre (`500`) avec identifiant de support |

### 11.2 Règles de validation (côté serveur, toujours)

| Donnée | Règle | Réaction |
|--------|-------|----------|
| ID de connexion | Obligatoire, entier positif, longueur bornée | `400` |
| Mot de passe | Obligatoire, longueur maximale bornée (72 octets pour bcrypt) | `400` |
| `mention`, `niveau`, `matiere` (`POST`) | Doivent être des valeurs existantes **et** couvertes par une affectation du professeur | `403` |
| `semester` | Entier ; valide pour le niveau (§4.5) | `422` (ou `400` si non numérique) |
| `value` | Texte `^\d{1,2}([.,]\d{1,2})?$`, converti en `BigDecimal`, 0 ≤ v ≤ 20 ; la virgule est acceptée et normalisée | `422` (`INVALID_FORMAT`, `OUT_OF_RANGE`) |
| `v_<id>` | Absent ou `V` ; toute autre valeur est refusée | `422` |
| Identifiant d'étudiant (`note_<id>`) | Entier, appartenant au groupe (P3), sans doublon | `403` / `422` |
| Taille du groupe | ≤ 500 étudiants | `413` |

### 11.3 Cas de saisie

| Cas | Traitement |
|-----|------------|
| Champ de note vide | Ligne ignorée (R3) ; ce n'est pas une erreur |
| Valeur non numérique, négative, > 20, > 2 décimales | Erreur sur la ligne ; **tout le lot est refusé** |
| Statut renseigné sans note | **À clarifier (H4)** : `value` est `NOT NULL`, donc un statut seul ne peut pas être stocké ; une case cochée sans note est signalée « Saisissez une note » |
| Note déjà enregistrée, modifiée | Remplacée (R2) |
| Note déjà enregistrée, champ vidé | Inchangée (R3) ; l'interface le signale |
| Ligne identique à la base | Ignorée (R9) |

### 11.4 Gestion côté serveur

- Les exceptions métier héritent de `AppException`. Les servlets les laissent remonter : `web.xml` déclare des `<error-page>` par **code** (`403`, `404`, `500`) et par **type d'exception**, qui affichent la page d'erreur correspondante.
- Les erreurs de validation de saisie ne sont **pas** des exceptions : `GradeService` renvoie un résultat contenant les erreurs par ligne, que la servlet transmet à la JSP.
- Toute exception inattendue : journalisation complète (avec l'identifiant de requête), page `500` neutre qui n'affiche que cet identifiant pour le support.
- Les erreurs de base de données ne sont **jamais** montrées telles quelles.
- Les messages utilisateur sont des **textes fixes** (jamais composés à partir de la saisie sans échappement).

### 11.5 Retours à l'utilisateur

| Événement | Message affiché |
|-----------|-----------------|
| Connexion refusée | « Identifiant ou mot de passe incorrect. » |
| Trop de tentatives | « Trop de tentatives. Réessayez dans *n* minutes. » |
| Session expirée | « Votre session a expiré. Reconnectez-vous. » |
| Accès interdit | « Vous n'avez pas accès à cette page. » avec lien de retour |
| Enregistrement réussi | « *n* notes enregistrées. » |
| Enregistrement refusé | « *k* lignes invalides : aucune note n'a été enregistrée. » + champs en rouge |
| Erreur serveur | « Une erreur est survenue. Réessayez ou contactez le support (réf. *xxxx*). » |
| Liste vide | « Aucun étudiant inscrit pour ce groupe. » |
| Aucune affectation | « Aucune matière ne vous est attribuée. » |

---

## 12. Project Structure

Proposition **[H1]** : projet « Dynamic Web Project », **sans Maven**. Le nom de paquet est indicatif.

```
notes-app/
├── README.md                                 Installation, configuration, lancement
├── docs/
│   ├── architecture.md                       Ce document
│   └── DEPENDENCIES.md                       Chaque JAR : nom, version, source, SHA-256
├── sql/
│   ├── project.sql                           Schéma existant de la base Main (référence)
│   └── migrations/
│       └── 001_note_statut_audit.sql         Extensions E1 à E3 (§4.4)
├── config/
│   └── notes.xml.example                     Modèle du <Resource> JNDI (sans mot de passe)
├── lib-test/                                 JAR de test (JUnit), jamais déployés
├── scripts/
│   ├── build-war.sh                          Compilation javac + création du WAR (optionnel)
│   └── run-tests.sh                          Compile et lance les tests
├── src/
│   ├── main/
│   │   ├── java/mg/univ/notes/
│   │   │   ├── config/                       DataSourceProvider
│   │   │   ├── web/
│   │   │   │   ├── filter/                   SecurityHeadersFilter, CsrfFilter, AccessFilter
│   │   │   │   ├── servlet/                  HomeServlet, LoginServlet, LogoutServlet,
│   │   │   │   │                             SessionPingServlet, ProfNotesServlet,
│   │   │   │   │                             StudentResultsServlet
│   │   │   │   ├── page/                     ProfNotesPage, StudentResultsPage (modèles de vue)
│   │   │   │   └── SessionUser.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── LoginThrottle.java
│   │   │   │   ├── GradeService.java
│   │   │   │   ├── StudentResultService.java
│   │   │   │   ├── SemesterPolicy.java
│   │   │   │   ├── GradeParser.java
│   │   │   │   └── PasswordHasher.java
│   │   │   ├── dao/                          ProfDao, StudentDao, AssignmentDao, GradeDao
│   │   │   ├── model/                        Prof, Student, Assignment, GradeRow (JavaBeans)
│   │   │   └── error/                        AppException, ValidationException, ForbiddenException, …
│   │   └── webapp/
│   │       ├── META-INF/context.xml          Cookie de session : SameSite=Strict
│   │       ├── WEB-INF/
│   │       │   ├── web.xml                   Filtres (ordre), session, pages d'erreur, scripting-invalid
│   │       │   ├── lib/                      JAR déployés : JSTL, bcrypt, bytes (voir §2.1)
│   │       │   ├── tags/                     layout.tag, banner.tag, csrf.tag
│   │       │   └── views/
│   │       │       ├── login.jsp
│   │       │       ├── prof/notes.jsp
│   │       │       ├── student/results.jsp
│   │       │       └── error/                error.jsp, 403.jsp, 404.jsp
│   │       └── assets/
│   │           ├── css/app.css
│   │           ├── fonts/                    Polices auto-hébergées
│   │           └── js/prof-notes.js
│   └── test/
│       ├── java/mg/univ/notes/               Tests unitaires et d'intégration
│       └── resources/                        Jeu de données de test
└── .classpath, .project, .settings/          Fichiers Eclipse (versionnés si l'équipe utilise Eclipse)
```

| Dossier | Rôle |
|---------|------|
| `sql/` | Source de vérité du schéma et des évolutions, versionnée avec le code |
| `web/` | Tout ce qui touche HTTP, rien de métier |
| `service/` | Toute la logique métier et d'autorisation, testable sans serveur |
| `dao/` | Tout le SQL, seul endroit à modifier si une table est renommée (la table `class` est lue par `AssignmentDao`) |
| `webapp/WEB-INF/views` | Les vues, non atteignables directement |
| `webapp/assets` | Les ressources publiques (CSS, JavaScript, polices) |
| `lib-test/` | JAR utilisés **uniquement** pour les tests, hors du WAR |

**Construire le WAR sans Maven** : depuis l'IDE (Eclipse : *Export → WAR file*), ou avec `scripts/build-war.sh`, qui compile `src/main/java` avec `javac` contre les JAR de Tomcat (`servlet-api.jar`, `jsp-api.jar`) et ceux de `WEB-INF/lib`, copie les classes dans `WEB-INF/classes`, puis crée le WAR avec `jar`. Le WAR obtenu ne contient ni `lib-test/`, ni `sql/`, ni `config/`.

---

## 13. Testing Strategy

### 13.1 Niveaux

| Niveau | Cible | Outils |
|--------|-------|--------|
| **Unitaire** | `SemesterPolicy`, `GradeParser`, `PasswordHasher`, `LoginThrottle` (classes sans base) | JUnit 5 |
| **Intégration (base)** | DAO, `GradeService` et transactions contre un **vrai MySQL 8** chargé avec `project.sql` et les migrations ; vérifie aussi les contraintes `CHECK`, R9 et le `ROLLBACK` | JUnit 5 + base de test `Main_test` (conteneur ou installation locale, jetable) |
| **Intégration (HTTP)** | Application déployée sur un Tomcat de test : sessions, CSRF, codes de réponse, matrice d'autorisation | JUnit 5 + `java.net.http.HttpClient` avec `CookieManager` |
| **Scénarios fonctionnels** | Parcours complets dans le navigateur | Liste de vérification manuelle (ou Playwright si l'équipe le souhaite) |

Les tests se lancent depuis l'IDE (JUnit 5 est intégré à Eclipse et à IntelliJ) ou par `scripts/run-tests.sh` avec le JAR `junit-platform-console-standalone` placé dans `lib-test/`.

### 13.2 Cas unitaires essentiels

- `SemesterPolicy` : L1 → {1,2} … M2 → {9,10} ; S3 refusé pour L1 ; niveau inconnu refusé.
- `GradeParser` : `12`, `12.5`, `12,5`, `0`, `20`, `20.00` acceptés ; `20.01`, `-1`, `12.555`, `abc`, `""`, `1e1`, `  ` rejetés.
- `PasswordHasher` : bcrypt valide/invalide ; chaîne en clair **refusée** ; hash tronqué refusé ; préfixe inconnu refusé.
- `LoginThrottle` : verrouillage au 5ᵉ échec, déblocage après la fenêtre, remise à zéro après un succès.

### 13.3 Tests d'autorisation (les plus importants)

| Test | Résultat attendu |
|------|------------------|
| `/prof/notes` sans session | `302` vers `/login` |
| Étudiant sur `/prof/notes` | `403` |
| Professeur sur `/student/results` | `403` |
| Appel direct d'une JSP (`/WEB-INF/views/...`, `/views/prof/notes.jsp`) | `404`, jamais le contenu |
| `POST /prof/notes` sur une matière **non attribuée** | `403`, **aucune ligne écrite** |
| `POST /prof/notes` sur le groupe d'un collègue | `403` |
| `POST` avec un `note_<id>` d'un étudiant hors du groupe | `403`, aucune ligne écrite (même si les autres sont valides) |
| `GET /prof/notes` avec un contexte non attribué | `200` avec un contexte permis ; aucune donnée du groupe visé |
| `POST` sans `_csrf` / avec un mauvais jeton (y compris `/login` et `/logout`) | `403` |
| Étudiant avec `?studentId=…` d'un autre étudiant | Paramètre ignoré, seules ses notes sont affichées |
| Session invalidée puis réutilisation du cookie | `302` vers `/login?expired=1` |

### 13.4 Scénarios fonctionnels

1. **Connexion professeur** : ID + mot de passe valides → espace professeur, menus préremplis.
2. **Connexion étudiant** : → espace étudiant en lecture seule, aucun champ éditable.
3. **Connexion refusée** : mauvais mot de passe puis ID inconnu → même message ; 5 échecs → message de verrouillage.
4. **Saisie complète** : choisir un groupe, saisir 3 notes, **Save** → message de confirmation ; recharger → notes présentes.
5. **Modification** : changer une note déjà enregistrée, **Save** → nouvelle valeur ; `updated_by` mis à jour **uniquement** pour cette ligne.
6. **Saisie invalide** : une note à 21 et une valide → **aucune** note enregistrée, erreur sur la ligne 21, **saisie conservée**.
7. **Virgule décimale** : `12,5` enregistré comme `12.50`.
8. **Session** : pendant une saisie de plus de 30 minutes avec interaction, la session est maintenue (ping) ; session invalidée à la main puis **Save** → redirection vers la connexion avec message.
9. **Changement de contexte** avec modifications en cours → confirmation demandée.
10. **Étudiant sans note** : message « Aucun résultat disponible » plutôt qu'un tableau vide.
11. **Même matière, deux semestres** : une note en S1 et une en S2 coexistent.
12. **Déconnexion** : le bouton « retour » n'affiche plus de notes.
13. **Sans JavaScript** : menus et enregistrement fonctionnent avec les boutons « Afficher » et **Save**.
14. **Double clic sur Save** : un seul enregistrement.

### 13.5 Tests de sécurité

Tentatives d'injection SQL dans l'ID de connexion et dans `matiere`/`mention` ; injection de balises HTML (`<script>`, guillemets) dans un nom d'étudiant et dans une valeur de note (doivent s'afficher comme texte) ; vérification des en-têtes de sécurité et des attributs du cookie ; contrôle que ni mot de passe ni hash n'apparaît dans les journaux ni dans les pages ; absence de trace de pile et de version Tomcat dans les pages d'erreur.

### 13.6 Données de test

Reprendre le jeu d'exemple de `project.sql` (3 mentions, 5 niveaux, 5 matières, 3 professeurs, 4 étudiants) complété de hashs **réels** générés pour les tests, avec au moins : deux professeurs sur une même matière, un ID commun à un professeur et un étudiant (cas H8), et un étudiant sans note.

---

## 14. Implementation Roadmap

| Étape | Contenu | Dépend de | Taille |
|-------|---------|-----------|--------|
| **0. Clarifications** | Trancher H2, H4, H5, H8 (bloquantes), puis H1, H3, H6, H7 | n/a | S |
| **1. Base de données** | Valider le schéma réel ; migration 001 ; compte `notes_app` ; jeu de test | 0 | S |
| **2. Squelette** | Projet Dynamic Web, JAR dans `WEB-INF/lib` et `DEPENDENCIES.md`, pilote dans Tomcat, `<Resource>` JNDI, `web.xml`, filtre d'en-têtes de sécurité, `layout.tag`, pages d'erreur, premier `forward` de test | 1 | S |
| **3. Authentification (serveur)** | `PasswordHasher`, `LoginThrottle`, `AuthService`, `LoginServlet`/`LogoutServlet`, session et cookie, `CsrfFilter`, `AccessFilter` + tests §13.2 et §13.3 | 2 | M |
| **4. Page de connexion** | `login.jsp`, redirection par rôle (`HomeServlet`), messages d'erreur | 3 | S |
| **5. Lecture côté professeur** | `SemesterPolicy`, `GradeService` (lecture), `ProfNotesServlet` (`GET`), `notes.jsp` en lecture seule | 3 | M |
| **6. Écriture côté professeur** | `GradeParser`, règles R1 à R9 (P1 à P3), transaction, `POST /prof/notes`, tests d'atomicité et d'autorisation | 5 | M |
| **7. Interface professeur** | `app.css`, `prof-notes.js` : menus en cascade, case V/NV, validation, ping, **Save** (maquette fournie) | 5, 6 | M |
| **8. Espace étudiant** | `StudentResultService`, `StudentResultsServlet`, `results.jsp` | 3 | S |
| **9. Durcissement** | Revue de la liste §10, CSP effective, vérification des journaux, configuration Tomcat de production, tests de sécurité §13.5, polices auto-hébergées | 4, 7, 8 | M |
| **10. Recette et déploiement** | Scénarios §13.4, WAR, TLS et reverse proxy, sauvegarde de la base avant migration, documentation d'exploitation | 9 | M |

```mermaid
flowchart LR
    E0["0. Clarifications"] --> E1["1. Base de données"] --> E2["2. Squelette"] --> E3["3. Authentification"]
    E3 --> E4["4. Page de connexion"]
    E3 --> E5["5. Lecture professeur"] --> E6["6. Écriture professeur"] --> E7["7. Interface professeur"]
    E5 --> E7
    E3 --> E8["8. Espace étudiant"]
    E4 & E7 & E8 --> E9["9. Durcissement"] --> E10["10. Recette et déploiement"]
```

Ordre recommandé : l'authentification et l'autorisation sont construites **avant** toute fonctionnalité, parce que chaque page ultérieure en dépend. L'écriture (étape 6) arrive après la lecture (5) pour valider d'abord que les droits P1/P2 sont corrects sur des opérations sans effet de bord. Les étapes 7 et 8 peuvent être menées en parallèle une fois les servlets prêtes ; l'interface professeur (7) ajoute du confort à une page **déjà fonctionnelle sans JavaScript**.

---

## Annexe A : hypothèses et points à clarifier

Ces points ne sont **pas** documentés dans le cahier des charges ni dans le schéma. Plutôt que d'inventer des règles, l'architecture retient une valeur par défaut, isolée dans le code pour être facile à changer.

| # | Point | Pourquoi c'est important | Décision par défaut | Impact si faux |
|---|-------|--------------------------|----------------------|----------------|
| **H1** | Versions de Java et de Tomcat, bibliothèques (la technologie JSP/Java **sans Maven** est, elle, imposée) | Aucun code applicatif n'existait ; les versions sont choisies, pas constatées | Java 17+, Tomcat 10.1 (`jakarta.*`), JSTL 3.0, JDBC, bcrypt | Si Tomcat 9 : `jakarta.*` devient `javax.*` et les JAR JSTL changent (§2.1) ; le reste est inchangé |
| **H2** | Le schéma de `project.sql` est celui de la base réelle de l'université | Tout le document repose dessus | Oui | Refaire la section 4 avant de coder |
| **H3** | Lien niveau ↔ semestre (L1 = S1-S2 …) et absence de « semestre courant » | `class` n'a pas de semestre ; sans cette règle, rien n'interdit une note de S5 à un L1 | Règle `2n-1` / `2n` ; semestre par défaut = premier du niveau | Adapter `SemesterPolicy` ; ou ajouter une table de programme |
| **H4** | Sens de V/NV, lien avec la note, seuil de validation éventuel (10/20 ?) | Aucune colonne ni règle ; `value` est `NOT NULL` | Colonne `statut` (E1) saisie par le professeur, **aucun calcul automatique** ; un statut sans note est refusé | Si V/NV est calculé : supprimer E1 et la case ; si un statut sans note est possible (absent) : rendre `value` nullable |
| **H5** | Format des mots de passe déjà en base | Détermine la vérification et la sécurité | bcrypt (`$2a$`, `$2b$`, `$2y$`) ; tout le reste est refusé (argon2id exigerait une bibliothèque de plus) | Si clair, MD5, SHA1 ou argon2id : migration, ou ajout d'une bibliothèque, avant la mise en production |
| **H6** | Effacer une note déjà saisie ; visibilité immédiate pour l'étudiant | Pas de statut « publié » dans le schéma | Un champ vidé ne supprime rien ; une note enregistrée est **visible immédiatement** par l'étudiant | Ajouter un droit `DELETE` et/ou un état « publié » |
| **H7** | Période de modification et concurrence | Rien n'empêche de modifier une note longtemps après l'examen | Modification libre ; dernière écriture gagnante ; traçabilité par E2 | Ajouter une date de clôture et/ou un verrouillage optimiste |
| **H8** | Identifiants qui se recoupent entre `prof` et `student` | Un ID seul n'identifie pas un compte | Recherche dans les deux tables ; refus si les deux hashs correspondent | Obtenir des identifiants disjoints (préfixes) ou un autre identifiant de connexion |

**Autres limites connues**

- La mention d'un étudiant n'est pas historisée : un changement de mention fait apparaître ses anciennes notes sous la nouvelle mention. Le niveau, lui, est déduit du semestre de chaque note.
- Seule la note d'**examen** est modélisée (une note par matière et semestre) : pas de contrôle continu, de coefficients ni de moyennes.
- Une saisie non enregistrée est **perdue** si la session expire malgré le ping (ordinateur en veille, réseau coupé), car la page est générée par le serveur.
- La case V/NV ne distingue pas « non renseigné » de NV : toute ligne enregistrée reçoit `V` ou `NV` (H4).
- Les sessions sont en mémoire : un redémarrage du serveur déconnecte les utilisateurs ; plusieurs serveurs exigeraient des sessions partagées.
- Le compteur anti-brute-force est en mémoire : il est remis à zéro au redémarrage.
