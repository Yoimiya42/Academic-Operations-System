package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a new student's registration for a module.
 * Mapped to the "registration" table.
 *
 * @author Tianyi
 */
@Entity
@Table(name = "registration", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "module_id"})
})
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "id")
public class Registration {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Composition: one registration belongs to one student
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "student_id", nullable = false)
  @JsonIgnore
  private Student student;

  // Aggregation: one registration connect to one module
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "module_code", referencedColumnName = "code", nullable = false)
  private Module module;

  @Column(name = "registration_data", nullable = false)
  private LocalDate registrationDate;

  @Column(name = "status", nullable = false)
  private String status;

  /**
   * Default constructor for JPA.
   */
  public Registration() {

  }

  /**
   * Constructs a new Registration.
   * Note: The student is set separately, often by the owning Student entity.
   *
   * @param module           the module being registered for.
   * @param registrationDate the date of registration.
   * @param status           the status of the registration (e.g., "Active", "Withdrawn").
   */
  public Registration(Module module, LocalDate registrationDate, String status) {
    this.module = module;
    this.registrationDate = registrationDate;
    this.status = status;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public Module getModule() {
    return module;
  }

  public Student getStudent() {
    return student;
  }

  // package-private
  void setStudent(Student student) {
    this.student = student;
  }

  public LocalDate getRegistrationDate() {
    return registrationDate;
  }

  public String getStatus() {
    return  status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  /**
   * Compares this registration to another object for equality.
   * Two registrations are equal if they are for the same student and the same module.
   *
   * @param o the object to compare with.
   * @return true if the objects are equal, false otherwise.
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Registration)) {
      return false;
    }
    Registration that = (Registration) o;
    return Objects.equals(student, that.student)
        && Objects.equals(module, that.module);
  }

  @Override
  public int hashCode() {
    return Objects.hash(student, module);
  }
}
