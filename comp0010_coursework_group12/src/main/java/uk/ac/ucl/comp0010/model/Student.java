package uk.ac.ucl.comp0010.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Represents a student in the system.
 * Mapped to the "student" table.
 *
 * @author Tianyi
 */
@Entity
@Table(name = "student")
public class Student {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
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

  /**
   * Default constructor for JPA.
   */
  public Student() {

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
    this.firstName = firstName;
    this.lastName = lastName;
    this.userName = userName;
    this.email = email;
  }

  // Getter and Setter
  public Long getId() {
    return id;
  }

  public Long getStudentId() {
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
}
