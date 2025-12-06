package uk.ac.ucl.comp0010.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a student in the system.
 * Mapped to the "student" table.
 *
 * @author Tianyi
 */
@Entity
@Table(name = "student")
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "id")
public class Student {
  @Id
  // @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /*
    student given id
    @Column(name = "student_id", unique = true, nullable = false)
   private Long studentId;
  */

  @Column(name = "first_name", nullable = false)
  private String firstName;

  @Column(name = "last_name", nullable = false)
  private String lastName;

  @Column(name = "username", nullable = false)
  private String userName;

  @Column(name = "email", nullable = false)
  private String email;

  @OneToOne
  @JoinColumn(name = "user_id")
  private User user;

  @OneToMany(
      mappedBy = "student",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY
  )
  // set is to prevent duplicates, all grades are different
  private Set<Grade> grades;

  @OneToMany(
      mappedBy = "student",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY
  )
  private Set<Registration> registrations;

  /**
   * Default constructor for JPA.
   */
  public Student() {
    this.grades = new HashSet<>();
    this.registrations = new HashSet<>();
  }

  /**
   * Constructs a new Student.
   *
   * @param firstName the student's first name.
   * @param lastName  the student's last name.
   * @param userName  the student's unique username.
   * @param email     the student's email address.
   */
  public Student(String firstName, String lastName, String userName, String email) {
    this();

    this.firstName = firstName;
    this.lastName = lastName;
    this.userName = userName;
    this.email = email;
  }

  /**
   * Another constructor to create a new Student with existing or manually assigned id.
   * Used in Service layer when converting from a DTO.
   *
   * @param id        the student's id
   * @param firstName the student's first name.
   * @param lastName  the student's last name.
   * @param userName  the student's unique username.
   * @param email     the student's email address.
   */
  public Student(Long id, String firstName, String lastName, String userName, String email) {
    this(firstName, lastName, userName, email);
    this.id = id;
  }

  // Getter and Setter
  public Long getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public Set<Grade> getGrades() {
    return grades;
  }

  public Set<Registration> getRegistrations() {
    return registrations;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public User getUser() {
    return user;
  }

  /**
   * Compares this student to another object for equality.
   * Two students are equal if their usernames are equal.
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
    Student student = (Student) o;
    return Objects.equals(userName, student.userName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(userName);
  }

  @Override
  public String toString() {
    return "Student{"
        + "id=" + id
        + ", username='"
        + userName + '\''
        + '}';
  }

  /**
   * Adds a new grade for this student.
   * This method manages the bidirectional relationship.
   * Meanwhile, also add the grade for corresponding module.
   *
   * @param score  the numerical score.
   * @param module the module for which the grade is given.
   */
  public void addGrade(Integer score, Module module) {
    Grade grade = new Grade(score, module);
    grade.setStudent(this);
    this.grades.add(grade);

    if (module != null) {
      module.addGrade(grade);
    }
  }

  public void addGrade(Grade grade) {
    grade.setStudent(this);
    this.grades.add(grade);
  }

  public void removeGrade(Grade grade) {
    grades.remove(grade);
    grade.setStudent(null);
  }

  /**
   * Registers this student for a module.
   * This method manages the bidirectional relationship.
   *
   * @param module           the module to register for.
   * @param registrationDate the date of registration.
   * @param status           the initial status of the registration.
   */
  public void registerModule(Module module, LocalDate registrationDate, String status) {
    Registration registration = new Registration(module, registrationDate, status);
    registration.setStudent(this);
    this.registrations.add(registration);
  }

  public void removeRegistration(Registration registration) {
    registrations.remove(registration);
    registration.setStudent(null);
  }

  /**
   * Retrieves a specific grade for this student based on the module.
   * Compares by module ID if available, otherwise falls back to module code.
   *
   * @param module the module to find the grade for.
   * @return the Grade object if found, or null otherwise.
   */

  public Grade getGrade(Module module) {
    if (module == null) {
      return null;
    }

    String moduleCode = module.getCode();

    for (Grade grade : grades) {
      Module m = grade.getModule();
      if (m == null) {
        continue;
      }

      // if both have id, compare id
      if (moduleCode != null && m.getCode() != null) {
        if (moduleCode.equals(m.getCode())) {
          return grade;
        }
      }
    }
    return null;
  }
}

