package mg.scorecalculator.model.academic;

/**
 * Période académique (table academic_period) : indique la parité du semestre actif
 * (impair ou pair) pour une année. Fixée par SQL. Lecture seule.
 * La valeur exacte de la parité vient de Vocabulary ; ce modèle ne la contraint pas.
 */
public class AcademicPeriod {

    private final Long id;
    private final Long academicYearId;
    private final String activeSemesterParity; //basiquement un string ecrit décrivant la parité (EVEN et ODD par exemple) normalement indiqué dans le Vocabulary de module-A
    //ce dernier est utile si on veut que l'étudiant ne puisse pas voir la semestre pair si son semestre actuel est impair par exemple
    private final Boolean current; //indique si la période est en cours; une seule semestre ne peut avoir qu'un "current = true"

    public AcademicPeriod(Long id, Long academicYearId, String activeSemesterParity, Boolean current) {
        this.id = id;
        this.academicYearId = academicYearId;
        this.activeSemesterParity = activeSemesterParity;
        this.current = current;
    }

    public Long getId() {
        return id;
    }
    public Long getAcademicYearId() {
        return academicYearId; 
    }
    public String getActiveSemesterParity() {
        return activeSemesterParity; 
    }
    /** Colonne is_current. */
    public Boolean getCurrent() { return current; }

    @Override
    public String toString() {
        return "AcademicPeriod{id=" + id + ", academicYearId=" + academicYearId + ", parity=" + activeSemesterParity + ", current=" + current + "}";
    }
}
