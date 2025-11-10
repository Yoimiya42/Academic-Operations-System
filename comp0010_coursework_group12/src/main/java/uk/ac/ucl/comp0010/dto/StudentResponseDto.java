package uk.ac.ucl.comp0010.dto;

import uk.ac.ucl.comp0010.model.Student;

/**
 * Data Transfer Object (DTO) for safely responding with Student data.
 * This class is used to transfer data from the Service layer to the Controller (web response).
 * It intentionally omits sensitive fields or large collections (like grades)
 * to prevent data leaks and {@code LazyInitializationException}.
 */
public class StudentResponseDto {
  private Long id;
  private String firstName;
  private String lastName;
  private String userName;
  private String email;

  /**
   * Default constructor required for JSON serialization (Jackson).
   */
  public StudentResponseDto() {
  }

  /**
   * Constructs a StudentResponseDTO from a Student entity.
   * This constructor acts as a mapper, copying only the required fields
   * from the database entity to the DTO.
   *
   * @param student the {@link Student} entity to map from
   */
  public StudentResponseDto(Student student) {
    this.id = student.getId();
    this.firstName = student.getFirstName();
    this.lastName = student.getLastName();
    this.userName = student.getUserName();
    this.email = student.getEmail();
  }

  public Long getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getUserName() {
    return userName;
  }

  public String getEmail() {
    return email;
  }
}