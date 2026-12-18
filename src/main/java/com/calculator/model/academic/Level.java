package mg.scorecalculator.model.academic;

// Niveau d'étude (table study_level) : L1 à M2, avec son rang. Lecture seule
public class Level {

    private final Long id;
    private final String code;
    private final Integer rank;

    public Level(Long id, String code, Integer rank) {
        this.id = id;
        this.code = code;
        this.rank = rank;
    }

    public Long getId() {
        return id;
    }
    public String getCode() {
        return code;
    }
    public Integer getRank() {
        return rank;
    }

    @Override
    public String toString() {
        return "Level{id=" + id + ", code=" + code + ", rank=" + rank + "}";
    }
}
