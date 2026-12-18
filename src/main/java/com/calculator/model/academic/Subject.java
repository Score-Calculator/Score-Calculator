package mg.scorecalculator.model.academic;

/**
 * Matière (table subject), rattachée à une UE et à un professeur (professor_id,
 * identifiant utilisateur). Le seuil de validation est un Double. Lecture seule.
 */
public class Subject {

    private final Long id;
    private final Long teachingUnitId;
    private final Long professorId;
    private final String code;
    private final String name;
    private final Integer credits;
    private final Double passThreshold;

    public Subject(Long id, Long teachingUnitId, Long professorId, String code, String name, Integer credits, Double passThreshold) {
        this.id = id;
        this.teachingUnitId = teachingUnitId;
        this.professorId = professorId;
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.passThreshold = passThreshold; //note minimale pour valider une matière
    }

    public Long getId() {
        return id; 
    }
    public Long getTeachingUnitId() { 
        return teachingUnitId; 
    }
    public Long getProfessorId() { 
        return professorId; 
    }
    public String getCode() { 
        return code; 
    }
    public String getName() {
        return name; 
    }
    public Integer getCredits() {
        return credits; 
    }
    public Double getPassThreshold() { 
        return passThreshold; 
    }

    @Override
    public String toString() {
        return "Subject{id=" + id + ", code=" + code + ", name=" + name + ", credits=" + credits + "}";
    }
}
