package mg.scorecalculator.model.exam;

import java.time.LocalDateTime;

public class Score {

  private final Long id;
  private final Long examSheetId;
  private final Long studentId;
  private final Double value;
  private final Boolean absent;
  private final String source;
  private final Long enteredBy;
  private final LocalDateTime updatedAt;

  public Score(
      Long id,
      Long examSheetId,
      Long studentId,
      Double value,
      Boolean absent,
      String source,
      Long enteredBy,
      LocalDateTime updatedAt) {
    this.id = id;
    this.examSheetId = examSheetId;
    this.studentId = studentId;
    this.value = value;
    this.absent = absent == null ? Boolean.FALSE : absent;
    this.source = source;
    this.enteredBy = enteredBy;
    this.updatedAt = updatedAt;
  }

  public Long getId() {
    return id;
  }

  public Long getExamSheetId() {
    return examSheetId;
  }

  public Long getStudentId() {
    return studentId;
  }

  public Double getValue() {
    return value;
  }

  public Boolean getAbsent() {
    return absent;
  }

  public String getSource() {
    return source;
  }

  public Long getEnteredBy() {
    return enteredBy;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public Boolean hasValue() {
    return value != null;
  }
}