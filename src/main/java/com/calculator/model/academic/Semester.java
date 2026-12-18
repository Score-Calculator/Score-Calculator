package mg.scorecalculator.model.academic;

// Semestre (table semester) : numéro de 1 à 10, rattaché à un niveau. Lecture seule
public class Semester {

    private final Long id;
    private final Long levelId;
    private final Integer number;

    public Semester(Long id, Long levelId, Integer number) {
        this.id = id;
        this.levelId = levelId;
        this.number = number;
    }

    public Long getId() {
        return id;
    }
    public Long getLevelId() {
        return levelId;
    }
    public Integer getNumber() {
        return number;
    }

    @Override
    public String toString() {
        return "Semester{id=" + id + ", levelId=" + levelId + ", number=" + number + "}";
    }
}
