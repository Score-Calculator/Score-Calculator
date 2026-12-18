package mg.scorecalculator.model.academic;

// Département (table department). Lecture seule
public class Department {

    private final Long id;
    private final String code;
    private final String name;

    public Department(Long id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public Long getId() {
        return id;
    }
    public String getCode() {
        return code;
    }
    public String getName() { 
        return name;
    }

    @Override
    public String toString() {
        return "Department{id=" + id + ", code=" + code + ", name=" + name + "}";
    }
}
