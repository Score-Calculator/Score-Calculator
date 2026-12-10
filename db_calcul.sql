-- ============================================================
--  Groupe CALCUL DES NOTES : tables nécessaires au calcul
--  À lancer APRÈS db_demo.sql (la table `matiere` doit exister).
-- ============================================================

-- 1. Crédits de chaque matière (sert de coefficient dans la moyenne)
--    À lancer UNE SEULE FOIS : si la colonne existe déjà, MySQL affiche une erreur.
ALTER TABLE `matiere`
    ADD COLUMN `credit` TINYINT UNSIGNED NOT NULL DEFAULT 1;

-- Exemple (à adapter avec les vrais crédits) :
-- UPDATE `matiere` SET `credit` = 4 WHERE `matiere` = 'Programmation';

-- 2. Moyenne de chaque étudiant, par semestre.
--    Le groupe "affichage étudiant" lit déjà cette table :
--    SELECT value FROM moyenne WHERE student_id = ? AND semester = ?
CREATE TABLE IF NOT EXISTS `moyenne` (
    `student_id`  INT UNSIGNED     NOT NULL,
    `semester`    TINYINT UNSIGNED NOT NULL,
    `value`       DECIMAL(4,2)     NOT NULL,
    `valide`      TINYINT(1)       NOT NULL,   -- 1 = semestre validé, 0 = non validé
    PRIMARY KEY (`student_id`, `semester`),
    CONSTRAINT `chk_moyenne_value` CHECK (`value` BETWEEN 0 AND 20),
    CONSTRAINT `fk_moyenne_student`
        FOREIGN KEY (`student_id`) REFERENCES `student` (`id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
