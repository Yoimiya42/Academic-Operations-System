package uk.ac.ucl.comp0010.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.core.annotation.HandleBeforeCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.stereotype.Component;
import uk.ac.ucl.comp0010.enums.ResultCode;
import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * This is a Spring Data REST event handler.
 * It is automatically invoked when SDR events occur (e.g., "BeforeCreate").
 */
@Component
@RepositoryEventHandler(Student.class)
public class StudentBeforeCreateValidator {

  @Autowired
  private StudentRepository studentRepository;

  /**
   * This method is called *Before* a Student entity is *Created*.
   *
   * @param student The student object about to be created via POST /students
   */
  @HandleBeforeCreate
  public void handleStudentBeforeCreate(Student student) {

    // check whether username empty
    if (student.getUserName() == null || student.getUserName().trim().isEmpty()) {
      throw new IllegalArgumentException("Username cannot be empty");
    }

    // check whether id is empty
    if (student.getId() == null) {
      throw new IllegalArgumentException("Student ID is required and cannot be null.");

    }

    // check whether id already exists
    if (studentRepository.existsById(student.getId())) {
      throw new IllegalArgumentException("Student ID " + student.getId() + " already exists.");

    }

    // check whether username already exists
    studentRepository.findByUserName(student.getUserName())
        .ifPresent(s -> {
          throw new ResourceAlreadyExistsException(ResultCode.RESOURCE_ALREADY_EXISTS,
              "Username already exists: "
              + student.getUserName());
        });
  }

}