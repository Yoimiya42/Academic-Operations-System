package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Representing a module in the system.
 * Mapped to the "module" table.
 *
 * @author Tianyi
 */

@Entity
@Table(name = "module")
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "code")
public class Module {
  @Id
  @Column(name = "code", nullable = false)
  private String code;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "mnc", nullable = false)
  private Boolean mnc; // mandatory non-condonable

  @OneToMany(mappedBy = "module", fetch = FetchType.LAZY)
  private Set<Grade> grades;

  @OneToMany(mappedBy = "module", fetch = FetchType.LAZY)
  private Set<Registration> registrations;

  @Column(name = "teacher_username")
  private String teacherUsername;

  /**
   * Default constructor for JPA.
   */
  public Module() {

  }

  /**
   * Constructs a new module with specific details.
   *
   * @param name name of module.
   * @param code code of module.
   * @param mnc  flag indicating if the module is mandatory non-condonable.
   */
  public Module(String name, String code, Boolean mnc) {
    this.grades = new HashSet<>();
    this.registrations = new HashSet<>();

    this.name = name;
    this.code = code;
    this.mnc = mnc;
    this.teacherUsername = "Teacher"+code; //dummy!
  }

  // Getters and Setters
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public Boolean getMnc() {
    return mnc;
  }

  public void setMnc(Boolean mnc) {
    this.mnc = mnc;
  }

  public Set<Grade> getGrades() {
    return grades;
  }

  public Set<Registration> getRegistrations() {
    return registrations;
  }

  public String getTeacherUsername() {
    return teacherUsername;
  }

  public void setTeacherUsername(String teacherUsername) {
    this.teacherUsername = teacherUsername;
  }

  /**
   * Compares this module to another object for equality.
   * Two modules are considered equal if their codes are equal.
   *
   * @param o the object to compare with.
   * @return true if the objects are equal, false otherwise.
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Module module = (Module) o;
    return Objects.equals(code, module.code);
  }

  /*
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null) return false;
    if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
    Module module = (Module) o;
    return Objects.equals(code, module.code);
  }

   */
  @Override
  public int hashCode() {
    return Objects.hash(code);
  }

  @Override
  public String toString() {
    return "Module{" + "code='" + code + '\'' + ", name='" + name + '\'' + '}';
  }

  /**
   * Adds a grade to the student and automatically inserts the same grade
   *    into the corresponding module to maintain data consistency.
   *
   * @param grade entity Grade which would be added in this module
   */
  public void addGrade(Grade grade) {
    this.grades.add(grade);
  }
}
