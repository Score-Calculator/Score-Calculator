# Architecture de la base de données : `Main`

Définie dans [`project.sql`](./project.sql). Cible : **MySQL 8.0.16+** (InnoDB, `utf8mb4`).

## 1. Vue d'ensemble

Les enseignants (`prof`) enseignent des matières (`matiere`) à des groupes d'étudiants (`student`). Un groupe correspond à un domaine d'études (`mention`) à un niveau donné (`niveau`). Les étudiants reçoivent des notes (`note`) dans les matières.

Les quatre tables principales contiennent les colonnes du cahier des charges, plus la colonne `semester` ajoutée à `note` :

| Table     | Colonnes                                            |
|-----------|-----------------------------------------------------|
| `prof`    | `id`, `password`, `name`, `mail`                    |
| `student` | `id`, `password`, `name`, `mention`, `niveau`, `mail` |
| `note`    | `student_id`, `matiere`, `semester`, `value`        |
| `enseignement`   | `prof_id`, `mention`, `niveau`, `matiere`           |

`mention`, `niveau` et `matiere` sont des **tables de référence à une seule colonne**, portant le nom de la table. Elles contiennent la liste des valeurs autorisées : ainsi, `student`, `note` et `enseignement` ne peuvent pas contenir une mention, un niveau ou une matière qui n'existe pas. Aucune autre colonne n'a été ajoutée.

## 2. Diagramme entité-relation

```mermaid
erDiagram
    mention ||--o{ student : "appartient à"
    niveau  ||--o{ student : "étudie en"
    prof    ||--o{ enseignement   : "enseigne"
    mention ||--o{ enseignement   : "pour"
    niveau  ||--o{ enseignement   : "pour"
    matiere ||--o{ enseignement   : "matière"
    student ||--o{ note    : "reçoit"
    matiere ||--o{ note    : "notée en"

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
    enseignement   { int prof_id PK,FK
              varchar mention PK,FK
              varchar niveau PK,FK
              varchar matiere PK,FK }
    note    { int student_id PK,FK
              varchar matiere PK,FK
              tinyint semester PK
              decimal value }
```

## 3. Ordre de création

1. `mention`, `niveau`, `matiere` (aucune dépendance)
2. `prof`, `student`
3. `enseignement`, `note`

## 4. Référence des tables

### 4.1 `mention`

| Colonne   | Type           | Null | Clé | Description |
|-----------|----------------|------|-----|-------------|
| `mention` | `VARCHAR(100)` | NON  | PK  | Domaine d'études, p. ex. `EGS`, `Mention Informatique et Technologie` |

### 4.2 `niveau`

| Colonne  | Type         | Null | Clé | Description |
|----------|--------------|------|-----|-------------|
| `niveau` | `VARCHAR(5)` | NON  | PK  | Code du niveau : `L1`, `L2`, `L3`, `M1`, `M2` (Licence 1 à Master 2) |

### 4.3 `matiere` *(français : « subject », c'est-à-dire la matière)*

| Colonne   | Type           | Null | Clé | Description |
|-----------|----------------|------|-----|-------------|
| `matiere` | `VARCHAR(100)` | NON  | PK  | Matière, p. ex. `Programmation`, `Anglais` |

### 4.4 `prof` *(enseignant)*

| Colonne    | Type | Null | Clé | Description |
|------------|------|------|-----|-------------|
| `id`       | `INT UNSIGNED` AUTO_INCREMENT | NON | PK | Identifiant de l'enseignant |
| `password` | `VARCHAR(255)` | NON | | **Hash du mot de passe** (bcrypt/argon2), jamais en clair. 255 caractères suffisent pour n'importe quel hash moderne |
| `name`     | `VARCHAR(150)` | NON | | Nom complet |
| `mail`     | `VARCHAR(255)` | NON | UNIQUE | Adresse e-mail, unique afin de pouvoir servir d'identifiant de connexion |

### 4.5 `student` *(étudiant)*

| Colonne    | Type | Null | Clé | Description |
|------------|------|------|-----|-------------|
| `id`       | `INT UNSIGNED` AUTO_INCREMENT | NON | PK | Identifiant de l'étudiant |
| `password` | `VARCHAR(255)` | NON | | Hash du mot de passe |
| `name`     | `VARCHAR(150)` | NON | | Nom complet |
| `mention`  | `VARCHAR(100)` | NON | FK -> `mention.mention` | Domaine d'études dans lequel l'étudiant est inscrit |
| `niveau`   | `VARCHAR(5)`   | NON | FK -> `niveau.niveau`   | Niveau actuel (L1 à M2) |
| `mail`     | `VARCHAR(255)` | NON | UNIQUE | Adresse e-mail |

### 4.6 `enseignement`

Une ligne signifie : *l'enseignant `prof_id` enseigne la `matiere` aux étudiants de la `mention` au `niveau` indiqué.*

| Colonne   | Type | Null | Clé | Description |
|-----------|------|------|-----|-------------|
| `prof_id` | `INT UNSIGNED` | NON | PK, FK -> `prof.id` | L'enseignant |
| `mention` | `VARCHAR(100)` | NON | PK, FK -> `mention.mention` | Domaine d'études concerné |
| `niveau`  | `VARCHAR(5)`   | NON | PK, FK -> `niveau.niveau`   | Niveau concerné |
| `matiere` | `VARCHAR(100)` | NON | PK, FK -> `matiere.matiere` | Matière enseignée |

La clé primaire est la combinaison des quatre colonnes : la même affectation ne peut pas être insérée deux fois, un enseignant peut avoir plusieurs affectations, et une classe peut avoir plusieurs enseignants.

### 4.7 `note` *(français : « grade », c'est-à-dire la note)*

| Colonne      | Type | Null | Clé | Description |
|--------------|------|------|-----|-------------|
| `student_id` | `INT UNSIGNED` | NON | PK, FK -> `student.id`      | L'étudiant |
| `matiere`    | `VARCHAR(100)` | NON | PK, FK -> `matiere.matiere` | La matière |
| `semester`   | `TINYINT UNSIGNED` | NON | PK | Semestre : `1` à `10` (`1` = S1, … , `10` = S10) |
| `value`      | `DECIMAL(4,2)` | NON | | Note sur l'échelle française : `0.00` à `20.00` |

`DECIMAL(4,2)` est exact (pas d'arrondi à virgule flottante du type `14.499999`), accepte des valeurs comme `14.50` et `9.75`, et `CHECK (value BETWEEN 0 AND 20)` rejette tout ce qui sort de l'intervalle français.

`semester` est un nombre de 1 à 10, vérifié par `CHECK (semester BETWEEN 1 AND 10)`. Il suit la numérotation habituelle : L1 = S1 et S2, L2 = S3 et S4, L3 = S5 et S6, M1 = S7 et S8, M2 = S9 et S10. La clé primaire `(student_id, matiere, semester)` autorise une seule note par étudiant, par matière et par semestre. Une même matière peut donc être notée dans plusieurs semestres (p. ex. `Anglais` en S1 puis en S2).

Le schéma ne vérifie pas que le semestre correspond au niveau de l'étudiant : une note de S5 pour un étudiant de L1 est acceptée (voir l'amélioration 4).

## 5. Relations et actions référentielles

| Colonne enfant | Parent | ON DELETE | ON UPDATE | Justification |
|----------------|--------|-----------|-----------|---------------|
| `student.mention` | `mention.mention` | RESTRICT | CASCADE | Impossible de supprimer une mention qui a encore des étudiants |
| `student.niveau`  | `niveau.niveau`   | RESTRICT | CASCADE | Idem |
| `enseignement.prof_id`   | `prof.id`         | **CASCADE** | CASCADE | Supprimer un enseignant supprime ses affectations |
| `enseignement.mention`   | `mention.mention` | RESTRICT | CASCADE | Protège les données de référence |
| `enseignement.niveau`    | `niveau.niveau`   | RESTRICT | CASCADE | Protège les données de référence |
| `enseignement.matiere`   | `matiere.matiere` | RESTRICT | CASCADE | Protège les données de référence |
| `note.student_id` | `student.id`      | **CASCADE** | CASCADE | Supprimer un étudiant supprime ses notes |
| `note.matiere`    | `matiere.matiere` | RESTRICT | CASCADE | Impossible de supprimer une matière qui a des notes |

`ON UPDATE CASCADE` signifie que renommer une mention ou une matière dans sa table de référence (p. ex. pour corriger une faute de frappe) met automatiquement à jour toutes les lignes qui l'utilisent.

## 6. Choix techniques

- **Moteur `InnoDB`** : nécessaire pour les clés étrangères et les transactions.
- **Jeu de caractères `utf8mb4` / `utf8mb4_unicode_ci`** : Unicode complet, accents français corrects (`Mathématiques`, `Économie`).
- **Clés naturelles** pour `mention`, `niveau`, `matiere` : le texte lui-même sert de clé, ce qui limite le schéma aux colonnes demandées. Le revers est que le texte est répété dans `student`, `note` et `enseignement` (voir l'amélioration 6).
- **`value` est entre accents graves (backticks)** dans le script, car `VALUE` est un mot-clé MySQL.
- **Langue** : les noms suivent le cahier des charges (français : `matiere`, `niveau`, `note`, `prof` ; anglais : `student`, `name`, `mail`, `password`).

## 7. Données d'exemple

La section 4 de `project.sql` insère des lignes d'exemple (3 mentions, 5 niveaux, 5 matières, 3 enseignants, 4 étudiants, 6 affectations d'enseignement, 9 notes). Les mots de passe sont la chaîne factice `PLACEHOLDER_HASH_REPLACE_ME` et **non** de vrais hashs.

Pour obtenir une base vide, vous pouvez soit :

1. supprimer tout ce qui se trouve entre `SEED DATA START` et `SEED DATA END`, soit
2. retirer le `-- ` initial des deux lignes marquées `<== TOGGLE`, ce qui transforme le bloc en commentaire `/* ... */`.

**Base déjà créée avec l'ancienne version de `note` (sans `semester`)** : `CREATE TABLE IF NOT EXISTS` ne modifie pas une table existante. Il faut exécuter une seule fois la migration de la section 5 de `project.sql` (commentée par défaut), qui ajoute la colonne et remplace la clé primaire par `(student_id, matiere, semester)`. Les notes déjà présentes reçoivent `semester = 1` : corrigez-les ensuite avec des `UPDATE`.

## 8. Améliorations possibles (non implémentées)

Ces améliorations ajouteraient des colonnes ou des tables au-delà du cahier des charges ; aucune n'est donc présente dans le script.

1. **Hasher correctement les mots de passe** dans l'application (bcrypt, argon2id). Ne jamais stocker de mot de passe en clair.
2. **Autoriser plusieurs notes par matière et par semestre.** La clé actuelle n'autorise qu'une note par étudiant, par matière et par semestre. Les examens, le contrôle continu et les rattrapages nécessitent des colonnes supplémentaires (un type, un coefficient, une date) pour calculer une *moyenne* pondérée.
3. **Ajouter l'année universitaire.** La mention et le niveau d'un étudiant changent chaque année, et seuls les actuels sont stockés. Une table `inscription` `(student, mention, niveau, année)` permettrait de conserver l'historique.
4. **Définir une table de curriculum** `(mention, niveau, semester, matiere)` afin qu'un étudiant ne puisse pas recevoir de note dans une matière ou un semestre qui ne fait pas partie de sa mention/son niveau, ce que le schéma actuel ne permet pas de garantir.
5. **Fusionner les identifiants de `prof` et `student`** dans une seule table `user` avec une colonne `role` : un seul système de connexion et des e-mails uniques pour les deux populations.
6. **Utiliser des identifiants numériques pour les tables de référence** (`id` + `name`) au lieu de clés textuelles. Les clés étrangères sont plus petites et plus rapides, et renommer une valeur ne touche qu'une seule ligne.
7. **Ajouter un numéro d'étudiant universitaire** (`matricule`) et des colonnes d'audit (`created_at`, `is_active`).
8. **Créer des vues** telles que `v_student_average` pour simplifier les requêtes de l'application.
