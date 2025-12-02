package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;


/**
 * Representing a student's grade for a specific module.
 * Mapped to the "grade" table.
 *
 * @author Tianyi
 */

@Entity
@Table(name = "grade", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "module_id"})
})
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "id")
public class Grade {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY) // main key, generated in repo
  private Long id;

  @Column(name = "score", nullable = false)
  @NotNull
  @Min(0)
  @Max(100)
  private Integer score;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "student_id", nullable = false) // create a col to store student.id
  private Student student;

  // create a col to store module.id
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "module_code", referencedColumnName = "code", nullable = false)
  private Module module;

  /**
   * Default constructor for JPA.
   */
  public Grade() {

  }

  /**
   * Constructs a new grade.
   * Note: the student is set separately, often by the owning Student entity.
   *
   * @param score the numerical score received.
   * @param module the module for which the grade was awarded.
   */
  public Grade(Integer score, Module module) {
    this.score = score;
    this.module = module;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public Integer getScore() {
    return score;
  }

  public void setScore(Integer score) {
    this.score = score;
  }

  public Student getStudent() {
    return student;
  }

  void setStudent(Student student) {
    this.student = student;
  }

  public Module getModule() {
    return module;
  }

  /**
   * Compare this grade to another object for equality.
   * Two grades are equal if they are for the same student and same module.
   *
   * @param o the object to compare with
   * @return true if object is equal
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    Grade grade = (Grade) o;

    return Objects.equals(student, grade.student)
        && Objects.equals(module, grade.module);
  }

  /**
   * Generates a hash code for this grade.
   * Based on same fileds are equals(): student and module.
   *
   * @return hashcode
   */
  @Override
  public int hashCode() {
    return Objects.hash(student, module);
  }


}
