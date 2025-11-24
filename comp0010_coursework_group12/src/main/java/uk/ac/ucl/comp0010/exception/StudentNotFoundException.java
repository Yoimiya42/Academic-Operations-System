package uk.ac.ucl.comp0010.exception;

import uk.ac.ucl.comp0010.enums.ResultCode;

/**
 * Thrown when a student cannot be found.
 */
public class StudentNotFoundException extends ResourceNotFoundException {

  public StudentNotFoundException(Long studentId) {
    super(ResultCode.STUDENT_NOT_FOUND, "Student " + studentId + " not found.");
  }
}
