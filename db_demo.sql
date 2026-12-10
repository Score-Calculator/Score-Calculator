-- ============================================================
--  project.sql
--  Database : Main
--  Tables   : mention, niveau, matiere, prof, student, enseignement, note
--
--  Columns are the ones requested, plus `semester` on note:
--    prof         = [id, password, name, mail]
--    student      = [id, password, name, mention, niveau, mail]
--    note         = [student_id, matiere, semester, value]
--    enseignement = [prof_id, mention, niveau, matiere]
--  mention / niveau / matiere are reference tables with a single
--  column each (the value itself), so that student, note and enseignement
--  can only use values that exist.
--
--  Requires : MySQL 8.0.16+ (CHECK constraints are enforced from
--             this version; older versions parse but ignore them)
--  Usage    : mysql -u root -p < project.sql
--
--  The script is safe to re-run: it never drops anything.
--  (A commented-out full reset is available at the very bottom.)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `Main`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `Main`;


-- ============================================================
--  1. REFERENCE TABLES (one column each)
-- ============================================================

-- mention : field of study, e.g. 'EGS', 'Mention Informatique et Technologie'
CREATE TABLE IF NOT EXISTS `mention` (
    `mention` VARCHAR(100) NOT NULL,
    PRIMARY KEY (`mention`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- niveau : 'L1', 'L2', 'L3', 'M1', 'M2'
CREATE TABLE IF NOT EXISTS `niveau` (
    `niveau` VARCHAR(5) NOT NULL,
    PRIMARY KEY (`niveau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- matiere : subject, e.g. 'Programmation', 'Anglais'
CREATE TABLE IF NOT EXISTS `matiere` (
    `matiere` VARCHAR(100) NOT NULL,
    PRIMARY KEY (`matiere`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
--  2. PEOPLE
-- ============================================================

-- prof : teachers  (`password` must hold a HASH, never plain text)
CREATE TABLE IF NOT EXISTS `prof` (
    `id`        INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    `password`  VARCHAR(255)  NOT NULL,
    `name`      VARCHAR(150)  NOT NULL,
    `mail`      VARCHAR(255)  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_prof_mail` (`mail`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- student : each student belongs to one mention and one niveau
CREATE TABLE IF NOT EXISTS `student` (
    `id`        INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    `password`  VARCHAR(255)  NOT NULL,
    `name`      VARCHAR(150)  NOT NULL,
    `mention`   VARCHAR(100)  NOT NULL,
    `niveau`    VARCHAR(5)    NOT NULL,
    `mail`      VARCHAR(255)  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_student_mail` (`mail`),
    CONSTRAINT `fk_student_mention`
        FOREIGN KEY (`mention`) REFERENCES `mention` (`mention`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_student_niveau`
        FOREIGN KEY (`niveau`)  REFERENCES `niveau` (`niveau`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
--  3. RELATIONSHIP TABLES
-- ============================================================

-- enseignement : "teacher prof_id teaches matiere to the students of
--          mention in niveau".  One row = one teaching assignment.
CREATE TABLE IF NOT EXISTS `enseignement` (
    `prof_id`  INT UNSIGNED  NOT NULL,
    `mention`  VARCHAR(100)  NOT NULL,
    `niveau`   VARCHAR(5)    NOT NULL,
    `matiere`  VARCHAR(100)  NOT NULL,
    PRIMARY KEY (`prof_id`, `mention`, `niveau`, `matiere`),
    CONSTRAINT `fk_enseignement_prof`
        FOREIGN KEY (`prof_id`) REFERENCES `prof` (`id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_enseignement_mention`
        FOREIGN KEY (`mention`) REFERENCES `mention` (`mention`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_enseignement_niveau`
        FOREIGN KEY (`niveau`)  REFERENCES `niveau` (`niveau`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_enseignement_matiere`
        FOREIGN KEY (`matiere`) REFERENCES `matiere` (`matiere`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- note : a student's grade (French scale 0 -> 20) in one matiere, for one
--        semester. semester: 1 = S1 ... 10 = S10 (L1 = S1-S2, L2 = S3-S4,
--        L3 = S5-S6, M1 = S7-S8, M2 = S9-S10).
--        One grade per student, per matiere and per semester.
CREATE TABLE IF NOT EXISTS `note` (
    `student_id`  INT UNSIGNED  NOT NULL,
    `matiere`     VARCHAR(100)  NOT NULL,
    `semester`    TINYINT UNSIGNED NOT NULL,         -- 1 to 10
    `value`       DECIMAL(4,2)  NOT NULL,            -- 0.00 to 20.00
    PRIMARY KEY (`student_id`, `matiere`, `semester`),
    CONSTRAINT `chk_note_semester` CHECK (`semester` BETWEEN 1 AND 10),
    CONSTRAINT `chk_note_value` CHECK (`value` BETWEEN 0 AND 20),
    CONSTRAINT `fk_note_student`
        FOREIGN KEY (`student_id`) REFERENCES `student` (`id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_note_matiere`
        FOREIGN KEY (`matiere`)    REFERENCES `matiere` (`matiere`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
--  4. PLACEHOLDER DATA  (optional)
--
--  For a CLEAN database, do ONE of the following:
--    a) delete everything between the START and END markers, or
--    b) disable the block by removing the leading "-- " from the
--       two lines marked  <== TOGGLE  (the "/*" and the "*/").
--
--  Passwords below are NOT real hashes: replace them before use.
-- ============================================================

-- ======================= SEED DATA START ====================
-- /*                                                  <== TOGGLE

INSERT INTO `mention` (`mention`) VALUES
    ('EGS'),
    ('Mention Informatique et Technologie'),
    ('Mention Droit');

INSERT INTO `niveau` (`niveau`) VALUES
    ('L1'), ('L2'), ('L3'), ('M1'), ('M2');

INSERT INTO `matiere` (`matiere`) VALUES
    ('Programmation'),
    ('Anglais'),
    ('Mathématiques'),
    ('Bases de données'),
    ('Économie générale');

INSERT INTO `prof` (`id`, `password`, `name`, `mail`) VALUES
    (1, 'PLACEHOLDER_HASH_REPLACE_ME', 'Rakoto Jean',   'rakoto.jean@example.com'),
    (2, 'PLACEHOLDER_HASH_REPLACE_ME', 'Rasoa Marie',   'rasoa.marie@example.com'),
    (3, 'PLACEHOLDER_HASH_REPLACE_ME', 'Randria Hery',  'randria.hery@example.com');

INSERT INTO `student` (`id`, `password`, `name`, `mention`, `niveau`, `mail`) VALUES
    (1, 'PLACEHOLDER_HASH_REPLACE_ME', 'Andrianina Fanja', 'Mention Informatique et Technologie', 'L1', 'andrianina.fanja@example.com'),
    (2, 'PLACEHOLDER_HASH_REPLACE_ME', 'Rabearison Tiana', 'Mention Informatique et Technologie', 'L1', 'rabearison.tiana@example.com'),
    (3, 'PLACEHOLDER_HASH_REPLACE_ME', 'Razafy Lalaina',   'EGS',                                 'L2', 'razafy.lalaina@example.com'),
    (4, 'PLACEHOLDER_HASH_REPLACE_ME', 'Ravelo Miora',     'Mention Droit',                       'L3', 'ravelo.miora@example.com');

-- (prof_id, mention, niveau, matiere)
INSERT INTO `enseignement` (`prof_id`, `mention`, `niveau`, `matiere`) VALUES
    (1, 'Mention Informatique et Technologie', 'L1', 'Programmation'),
    (1, 'Mention Informatique et Technologie', 'L1', 'Mathématiques'),
    (2, 'Mention Informatique et Technologie', 'L1', 'Anglais'),
    (2, 'EGS',                                 'L2', 'Anglais'),
    (2, 'Mention Droit',                       'L3', 'Anglais'),
    (3, 'EGS',                                 'L2', 'Économie générale');

-- (student_id, matiere, semester, value)  -- grades out of 20
INSERT INTO `note` (`student_id`, `matiere`, `semester`, `value`) VALUES
    (1, 'Programmation',      1, 15.50),
    (1, 'Anglais',            1, 12.00),
    (1, 'Anglais',            2, 13.00),   -- same subject, next semester
    (1, 'Mathématiques',      2,  9.75),
    (2, 'Programmation',      1, 11.25),
    (2, 'Anglais',            1, 14.00),
    (3, 'Anglais',            3, 13.50),
    (3, 'Économie générale',  4, 10.00),
    (4, 'Anglais',            5, 16.00);

-- */                                                  <== TOGGLE
-- ======================== SEED DATA END =====================


-- ============================================================
--  5. MIGRATION  (commented out on purpose)
--     Only for a database where `note` ALREADY EXISTS without the
--     `semester` column: CREATE TABLE IF NOT EXISTS above does not
--     modify an existing table. Uncomment and run ONCE.
--     Existing grades receive semester = 1: correct them afterwards,
--     e.g.  UPDATE `note` SET `semester` = 2 WHERE ... ;
-- ============================================================
-- ALTER TABLE `note`
--     ADD COLUMN `semester` TINYINT UNSIGNED NOT NULL DEFAULT 1 AFTER `matiere`,
--     DROP PRIMARY KEY,
--     ADD PRIMARY KEY (`student_id`, `matiere`, `semester`),
--     ADD CONSTRAINT `chk_note_semester` CHECK (`semester` BETWEEN 1 AND 10);
-- ALTER TABLE `note` ALTER COLUMN `semester` DROP DEFAULT;


-- ============================================================
--  6. FULL RESET  (commented out on purpose - DESTROYS ALL DATA)
--     Uncomment only if you want to wipe the database.
-- ============================================================
-- DROP DATABASE IF EXISTS `Main`;
