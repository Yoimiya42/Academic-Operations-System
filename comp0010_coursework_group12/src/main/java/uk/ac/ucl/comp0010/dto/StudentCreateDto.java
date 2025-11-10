package uk.ac.ucl.comp0010.dto;

/**
 * Data Transfer Object (DTO) for creating a new Student.
 * This class is used to transfer data from the Controller layer (web request)
 * to the Service layer
 * without exposing the internal {@link uk.ac.ucl.comp0010.model.Student} entity.
 * It contains all necessary fields to construct a new Student.
 */
public class StudentCreateDto {
  private Long id;
  private String firstName;
  private String lastName;
  private String userName;
  private String email;

  /**
   * Default constructor required for JSON deserialization (Jackson).
   */
  public StudentCreateDto() {

  }

  /**
   * Constructs a new StudentCreateDTO with all fields.
   *
   * @param id the unique ID for the student (manually assigned)
   * @param firstName the student's first name
   * @param lastName the student's last name
   * @param userName the student's unique username
   * @param email the student's email address
   */
  public StudentCreateDto(Long id, String firstName, String lastName,
      String userName, String email) {
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.userName = userName;
    this.email = email;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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
}
